const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const OWNER_EMAIL = "mdsahil1857alli@gmail.com";
const OWNER_UID = "owner_sahil";
const STUDENT_UID = "student_aisha";
const OTHER_UID = "student_omar";
const ADMIN_UID = "admin_tariq";

const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function nowPast() {
  return new Date(Date.now() - 2000);
}

before(async () => {
  const rules = fs.readFileSync("./firestore.rules", "utf8");
  testEnv = await initializeTestEnvironment({
    projectId: PROJECT_ID,
    firestore: {
      rules,
      host: emulatorHost,
      port: emulatorPort,
    },
  });
});

after(async () => {
  if (testEnv) await testEnv.cleanup();
});

beforeEach(async () => {
  if (testEnv) await testEnv.clearFirestore();
});

test("Unauthenticated users cannot read or write any academy collections", async () => {
  const unauth = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauth.collection("courses").where("published", "==", true).get());
  await assertFails(unauth.collection("users").doc(STUDENT_UID).get());
  await assertFails(unauth.collection("payment_requests").doc("req_1").get());
  await assertFails(unauth.collection("platform_owner").doc("primary").get());
});

test("Exclusive Super Admin singleton: verified owner creates primary, non-owner and second key fail", async () => {
  const ownerDb = testEnv.authenticatedContext(OWNER_UID, {
    email: OWNER_EMAIL,
    email_verified: true,
  }).firestore();
  const studentDb = testEnv.authenticatedContext(STUDENT_UID, {
    email: "student@example.com",
    email_verified: true,
  }).firestore();

  await assertFails(
    studentDb.collection("platform_owner").doc("primary").set({
      ownerUid: STUDENT_UID,
      ownerEmail: "student@example.com",
      createdAt: nowPast(),
      updatedAt: nowPast(),
    })
  );

  await assertSucceeds(
    ownerDb.collection("platform_owner").doc("primary").set({
      ownerUid: OWNER_UID,
      ownerEmail: OWNER_EMAIL,
      createdAt: nowPast(),
      updatedAt: nowPast(),
    })
  );

  // Second Super Admin doc must be rejected
  await assertFails(
    ownerDb.collection("platform_owner").doc("secondary").set({
      ownerUid: OWNER_UID,
      ownerEmail: OWNER_EMAIL,
      createdAt: nowPast(),
      updatedAt: nowPast(),
    })
  );
});

test("Spoofed unverified owner email cannot gain Super Admin access", async () => {
  const spoofDb = testEnv.authenticatedContext("attacker_uid", {
    email: OWNER_EMAIL,
    email_verified: false,
  }).firestore();
  await assertFails(
    spoofDb.collection("platform_owner").doc("primary").set({
      ownerUid: "attacker_uid",
      ownerEmail: OWNER_EMAIL,
      createdAt: nowPast(),
      updatedAt: nowPast(),
    })
  );
});

test("Student registration forces UNASSIGNED role and blocks self-escalation", async () => {
  const studentDb = testEnv.authenticatedContext(STUDENT_UID).firestore();
  const t = nowPast();

  // Attempt to self-assign SUPER_ADMIN fails
  await assertFails(
    studentDb.collection("users").doc(STUDENT_UID).set({
      userId: STUDENT_UID,
      displayName: "Aisha",
      username: "aisha_k",
      role: "SUPER_ADMIN",
      paymentStatus: "APPROVED",
      profileCompleted: true,
      suspended: false,
      language: "en",
      totalPoints: 0,
      performanceScore: 0,
      learningProgress: 0,
      streakDays: 0,
      createdAt: t,
      updatedAt: t,
    })
  );

  // Valid UNASSIGNED account creation succeeds
  await assertSucceeds(
    studentDb.collection("users").doc(STUDENT_UID).set({
      userId: STUDENT_UID,
      displayName: "Aisha",
      username: "",
      role: "UNASSIGNED",
      paymentStatus: "AWAITING_PAYMENT",
      profileCompleted: false,
      suspended: false,
      language: "en",
      totalPoints: 0,
      performanceScore: 0,
      learningProgress: 0,
      streakDays: 0,
      createdAt: t,
      updatedAt: t,
    })
  );

  // Self-promotion or self-awarded points fail
  await assertFails(
    studentDb.collection("users").doc(STUDENT_UID).update({
      role: "ADMIN",
      updatedAt: nowPast(),
    })
  );
  await assertFails(
    studentDb.collection("users").doc(STUDENT_UID).update({
      totalPoints: 500,
      updatedAt: nowPast(),
    })
  );
});

test("PII isolation: another student cannot read user doc or private_info", async () => {
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const db = ctx.firestore();
    const t = nowPast();
    await db.collection("users").doc(STUDENT_UID).set({
      userId: STUDENT_UID,
      displayName: "Aisha",
      username: "aisha_k",
      role: "STUDENT",
      paymentStatus: "APPROVED",
      profileCompleted: true,
      suspended: false,
      language: "en",
      totalPoints: 100,
      performanceScore: 88,
      learningProgress: 60,
      streakDays: 5,
      createdAt: t,
      updatedAt: t,
    });
    await db.collection("users").doc(STUDENT_UID).collection("private_info").doc("profile").set({
      userId: STUDENT_UID,
      email: "aisha@example.com",
      mobile: "+919876543210",
      gender: "Female",
      dob: "2001-04-12",
      country: "India",
      updatedAt: t,
    });
  });

  const otherDb = testEnv.authenticatedContext(OTHER_UID).firestore();
  await assertFails(otherDb.collection("users").doc(STUDENT_UID).get());
  await assertFails(otherDb.collection("users").doc(STUDENT_UID).collection("private_info").doc("profile").get());
});

test("Atomic payment submission blocks duplicate Transaction IDs", async () => {
  const studentDb = testEnv.authenticatedContext(STUDENT_UID).firestore();
  const otherDb = testEnv.authenticatedContext(OTHER_UID).firestore();
  const t = nowPast();

  // Submitting payment request + unique TX lock atomically succeeds
  const batch1 = studentDb.batch();
  batch1.set(studentDb.collection("payment_requests").doc("req_1"), {
    userId: STUDENT_UID,
    fullName: "Aisha Khan",
    email: "aisha@example.com",
    mobile: "+919876543210",
    programName: "Full-Stack Mastery",
    amountInr: 14999,
    transactionId: "UTR12345678",
    normalizedTxId: "UTR12345678",
    status: "SUBMITTED",
    assignedRole: "NONE",
    createdAt: t,
    updatedAt: t,
  });
  batch1.set(studentDb.collection("transaction_ids").doc("UTR12345678"), {
    userId: STUDENT_UID,
    requestId: "req_1",
    createdAt: t,
  });
  await assertSucceeds(batch1.commit());

  // Duplicate TX ID from another account must fail
  const batch2 = otherDb.batch();
  batch2.set(otherDb.collection("payment_requests").doc("req_2"), {
    userId: OTHER_UID,
    fullName: "Omar Ali",
    email: "omar@example.com",
    mobile: "+919999888877",
    programName: "Full-Stack Mastery",
    amountInr: 14999,
    transactionId: "UTR12345678",
    normalizedTxId: "UTR12345678",
    status: "SUBMITTED",
    assignedRole: "NONE",
    createdAt: t,
    updatedAt: t,
  });
  batch2.set(otherDb.collection("transaction_ids").doc("UTR12345678"), {
    userId: OTHER_UID,
    requestId: "req_2",
    createdAt: t,
  });
  await assertFails(batch2.commit());
});

test("Super Admin creates courses, approves payment, and awards points; Student cannot award self points", async () => {
  const ownerDb = testEnv.authenticatedContext(OWNER_UID, {
    email: OWNER_EMAIL,
    email_verified: true,
  }).firestore();
  const studentDb = testEnv.authenticatedContext(STUDENT_UID).firestore();
  const t = nowPast();

  await assertSucceeds(
    ownerDb.collection("courses").doc("course_fs").set({
      title: "Full-Stack Product Engineering",
      category: "Engineering",
      description: "Build scalable Android & Web apps.",
      instructorName: "Sahil Akhtar",
      priceInr: 14999,
      durationHours: 48,
      lessonsCount: 24,
      published: true,
      thumbnailKey: "engineering",
      createdAt: t,
      updatedAt: t,
    })
  );

  await assertSucceeds(studentDb.collection("courses").where("published", "==", true).get());
  await assertFails(studentDb.collection("courses").get());

  // Student cannot forge verified points ledger entry
  await assertFails(
    studentDb.collection("points_ledger").doc("pt_fake").set({
      userId: STUDENT_UID,
      points: 1000,
      reason: "Fake award",
      sourceType: "ASSIGNMENT",
      awardedBy: STUDENT_UID,
      createdAt: t,
    })
  );

  // Super Admin can award points
  await assertSucceeds(
    ownerDb.collection("points_ledger").doc("pt_valid").set({
      userId: STUDENT_UID,
      points: 150,
      reason: "Approved Module 1 Project",
      sourceType: "ASSIGNMENT",
      awardedBy: OWNER_UID,
      createdAt: t,
    })
  );
});

test("Admin permissions scoping works properly", async () => {
  const ownerDb = testEnv.authenticatedContext(OWNER_UID, {
    email: OWNER_EMAIL,
    email_verified: true,
  }).firestore();
  const adminDb = testEnv.authenticatedContext(ADMIN_UID).firestore();
  const t = nowPast();

  await assertSucceeds(
    ownerDb.collection("admins").doc(ADMIN_UID).set({
      adminUid: ADMIN_UID,
      displayName: "Tariq Mentor",
      email: "tariq@example.com",
      active: true,
      permissions: ["MANAGE_SESSIONS"],
      responsibilities: "Live session host",
      assignedBy: OWNER_UID,
      createdAt: t,
      updatedAt: t,
    })
  );

  // Can create live session
  await assertSucceeds(
    adminDb.collection("live_sessions").doc("sess_1").set({
      title: "Architecture Q&A",
      hostName: "Tariq Mentor",
      courseCategory: "Engineering",
      batchName: "Batch 2026-A",
      scheduleLabel: "Sat 7:00 PM IST",
      meetingNote: "Join link released 15 min prior",
      status: "UPCOMING",
      attendeeCount: 0,
      createdAt: t,
      updatedAt: t,
    })
  );

  // Cannot create another admin or access Super Admin singleton
  await assertFails(
    adminDb.collection("admins").doc("fake_admin").set({
      adminUid: "fake_admin",
      displayName: "Fake",
      email: "fake@example.com",
      active: true,
      permissions: ["MANAGE_STUDENTS"],
      responsibilities: "None",
      assignedBy: ADMIN_UID,
      createdAt: t,
      updatedAt: t,
    })
  );
  await assertFails(adminDb.collection("platform_owner").doc("primary").get());
});
