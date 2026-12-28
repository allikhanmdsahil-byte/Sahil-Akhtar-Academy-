package com.example.data.repository

import com.example.core.EXCLUSIVE_OWNER_EMAIL
import com.example.core.OperationType
import com.example.core.handleFirestoreError
import com.example.core.normalizeTransactionId
import com.example.core.sha256Hex
import com.example.data.model.AcademyRole
import com.example.data.model.AdminRecord
import com.example.data.model.Announcement
import com.example.data.model.Assignment
import com.example.data.model.AuditLog
import com.example.data.model.Certificate
import com.example.data.model.CommunityPost
import com.example.data.model.Course
import com.example.data.model.Enrollment
import com.example.data.model.InstructorRecord
import com.example.data.model.LeaderboardEntry
import com.example.data.model.LessonProgress
import com.example.data.model.LiveSession
import com.example.data.model.NotificationItem
import com.example.data.model.PaymentRequest
import com.example.data.model.PlatformOwner
import com.example.data.model.PointsLedgerEntry
import com.example.data.model.Submission
import com.example.data.model.SupportTicket
import com.example.data.model.TodoItem
import com.example.data.model.UserAccount
import com.example.data.model.UserPrivateInfo
import com.google.firebase.Firebase
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.UUID

class AcademyRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    private val estimate = DocumentSnapshot.ServerTimestampBehavior.ESTIMATE

    private fun requireUid(): String =
        auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")

    private fun isOwnerEmail(): Boolean =
        auth.currentUser?.email.equals(EXCLUSIVE_OWNER_EMAIL, ignoreCase = true) &&
            (auth.currentUser?.isEmailVerified == true)

    private suspend fun <T> safeWrite(
        op: OperationType,
        path: String,
        block: suspend () -> T
    ): Result<T> = try {
        Result.success(block())
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, op, path)
        Result.failure(e)
    }

    // --- ACCOUNT BOOTSTRAP & EXCLUSIVE SUPER ADMIN ---
    suspend fun ensureUserAccountInitialized(): Result<UserAccount> = safeWrite(
        OperationType.WRITE,
        "users/${auth.currentUser?.uid ?: "unauthenticated"}"
    ) {
        val user = auth.currentUser ?: error("Not authenticated")
        val uid = user.uid
        val docRef = db.collection("users").document(uid)
        val snap = docRef.get().await()
        val owner = isOwnerEmail()

        if (owner) {
            val ownerRef = db.collection("platform_owner").document("primary")
            val ownerSnap = ownerRef.get().await()
            if (!ownerSnap.exists()) {
                ownerRef.set(
                    mapOf(
                        "ownerUid" to uid,
                        "ownerEmail" to EXCLUSIVE_OWNER_EMAIL,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
        }

        if (!snap.exists()) {
            val displayName = (user.displayName?.takeIf { it.isNotBlank() } ?: "Academy Member").take(100)
            val payload = mapOf(
                "userId" to uid,
                "displayName" to displayName,
                "username" to if (owner) "sahil_owner" else "",
                "role" to if (owner) "SUPER_ADMIN" else "UNASSIGNED",
                "paymentStatus" to if (owner) "APPROVED" else "AWAITING_PAYMENT",
                "profileCompleted" to owner,
                "suspended" to false,
                "language" to "en",
                "totalPoints" to 0L,
                "performanceScore" to 0L,
                "learningProgress" to 0L,
                "streakDays" to 1L,
                "privacyAccepted" to owner,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            return@safeWrite docRef.get().await().toObject(UserAccount::class.java, estimate)
                ?: UserAccount(id = uid, userId = uid, displayName = displayName, role = if (owner) "SUPER_ADMIN" else "UNASSIGNED")
        }

        snap.toObject(UserAccount::class.java, estimate)
            ?: UserAccount(id = uid, userId = uid)
    }

    fun observeUserAccount(uid: String): Flow<UserAccount?> =
        db.collection("users").document(uid).snapshots()
            .map { it.toObject(UserAccount::class.java, estimate) }

    fun observePrivateInfo(uid: String): Flow<UserPrivateInfo?> =
        db.collection("users").document(uid).collection("private_info").document("profile").snapshots()
            .map { it.toObject(UserPrivateInfo::class.java, estimate) }

    fun observePlatformOwner(): Flow<PlatformOwner?> =
        db.collection("platform_owner").document("primary").snapshots()
            .map { it.toObject(PlatformOwner::class.java, estimate) }

    fun observeAdminRecord(uid: String): Flow<AdminRecord?> =
        db.collection("admins").document(uid).snapshots()
            .map { it.toObject(AdminRecord::class.java, estimate) }

    fun observeMyPaymentRequests(uid: String): Flow<List<PaymentRequest>> =
        db.collection("payment_requests")
            .whereEqualTo("userId", uid)
            .snapshots()
            .map { snap -> snap.toObjects(PaymentRequest::class.java, estimate).sortedByDescending { it.createdAt?.seconds ?: 0L } }

    fun observeAllPaymentRequests(): Flow<List<PaymentRequest>> =
        db.collection("payment_requests")
            .snapshots()
            .map { snap -> snap.toObjects(PaymentRequest::class.java, estimate).sortedByDescending { it.createdAt?.seconds ?: 0L } }

    fun observeAllUsers(): Flow<List<UserAccount>> =
        db.collection("users")
            .snapshots()
            .map { snap -> snap.toObjects(UserAccount::class.java, estimate).sortedByDescending { it.createdAt?.seconds ?: 0L } }

    fun observeAllAdmins(): Flow<List<AdminRecord>> =
        db.collection("admins")
            .snapshots()
            .map { snap -> snap.toObjects(AdminRecord::class.java, estimate) }

    fun observeInstructors(): Flow<List<InstructorRecord>> =
        db.collection("instructors")
            .snapshots()
            .map { snap -> snap.toObjects(InstructorRecord::class.java, estimate) }

    fun observePublishedCourses(): Flow<List<Course>> =
        db.collection("courses")
            .whereEqualTo("published", true)
            .snapshots()
            .map { snap -> snap.toObjects(Course::class.java, estimate) }

    fun observeAllCoursesAdmin(): Flow<List<Course>> =
        db.collection("courses")
            .snapshots()
            .map { snap -> snap.toObjects(Course::class.java, estimate) }

    fun observeMyEnrollments(uid: String): Flow<List<Enrollment>> =
        db.collection("enrollments")
            .whereEqualTo("userId", uid)
            .snapshots()
            .map { snap -> snap.toObjects(Enrollment::class.java, estimate) }

    fun observeAllEnrollments(): Flow<List<Enrollment>> =
        db.collection("enrollments")
            .snapshots()
            .map { snap -> snap.toObjects(Enrollment::class.java, estimate) }

    fun observeAssignments(): Flow<List<Assignment>> =
        db.collection("assignments")
            .snapshots()
            .map { snap -> snap.toObjects(Assignment::class.java, estimate) }

    fun observeMySubmissions(uid: String): Flow<List<Submission>> =
        db.collection("submissions")
            .whereEqualTo("userId", uid)
            .snapshots()
            .map { snap -> snap.toObjects(Submission::class.java, estimate).sortedByDescending { it.createdAt?.seconds ?: 0L } }

    fun observeAllSubmissions(): Flow<List<Submission>> =
        db.collection("submissions")
            .snapshots()
            .map { snap -> snap.toObjects(Submission::class.java, estimate).sortedByDescending { it.createdAt?.seconds ?: 0L } }

    fun observeMyPointsLedger(uid: String): Flow<List<PointsLedgerEntry>> =
        db.collection("points_ledger")
            .whereEqualTo("userId", uid)
            .snapshots()
            .map { snap -> snap.toObjects(PointsLedgerEntry::class.java, estimate).sortedByDescending { it.createdAt?.seconds ?: 0L } }

    fun observeLeaderboard(): Flow<List<LeaderboardEntry>> =
        db.collection("leaderboard_entries")
            .snapshots()
            .map { snap -> snap.toObjects(LeaderboardEntry::class.java, estimate).sortedByDescending { it.totalPoints } }

    fun observeLiveSessions(): Flow<List<LiveSession>> =
        db.collection("live_sessions")
            .snapshots()
            .map { snap -> snap.toObjects(LiveSession::class.java, estimate) }

    fun observeMyCertificates(uid: String): Flow<List<Certificate>> =
        db.collection("certificates")
            .whereEqualTo("userId", uid)
            .snapshots()
            .map { snap -> snap.toObjects(Certificate::class.java, estimate) }

    fun observeCommunityPosts(includeHidden: Boolean = false): Flow<List<CommunityPost>> =
        (if (includeHidden) db.collection("community_posts")
        else db.collection("community_posts").whereEqualTo("hidden", false))
            .snapshots()
            .map { snap -> snap.toObjects(CommunityPost::class.java, estimate).sortedByDescending { it.createdAt?.seconds ?: 0L } }

    fun observeMySupportTickets(uid: String): Flow<List<SupportTicket>> =
        db.collection("support_tickets")
            .whereEqualTo("userId", uid)
            .snapshots()
            .map { snap -> snap.toObjects(SupportTicket::class.java, estimate).sortedByDescending { it.createdAt?.seconds ?: 0L } }

    fun observeAllSupportTickets(): Flow<List<SupportTicket>> =
        db.collection("support_tickets")
            .snapshots()
            .map { snap -> snap.toObjects(SupportTicket::class.java, estimate).sortedByDescending { it.createdAt?.seconds ?: 0L } }

    fun observeAnnouncements(): Flow<List<Announcement>> =
        db.collection("announcements")
            .snapshots()
            .map { snap -> snap.toObjects(Announcement::class.java, estimate).sortedByDescending { it.createdAt?.seconds ?: 0L } }

    fun observeAuditLogs(): Flow<List<AuditLog>> =
        db.collection("audit_logs")
            .snapshots()
            .map { snap -> snap.toObjects(AuditLog::class.java, estimate).sortedByDescending { it.createdAt?.seconds ?: 0L } }

    fun observeTodos(uid: String): Flow<List<TodoItem>> =
        db.collection("users").document(uid).collection("daily_todos")
            .snapshots()
            .map { snap -> snap.toObjects(TodoItem::class.java, estimate).sortedByDescending { it.createdAt?.seconds ?: 0L } }

    fun observeNotifications(uid: String): Flow<List<NotificationItem>> =
        db.collection("users").document(uid).collection("notifications")
            .snapshots()
            .map { snap -> snap.toObjects(NotificationItem::class.java, estimate).sortedByDescending { it.createdAt?.seconds ?: 0L } }

    fun observeLessonProgress(uid: String): Flow<List<LessonProgress>> =
        db.collection("users").document(uid).collection("lesson_progress")
            .snapshots()
            .map { snap -> snap.toObjects(LessonProgress::class.java, estimate) }

    // --- PAYMENT SUBMISSION (ATOMIC DUPLICATE TX ID GUARD) ---
    suspend fun submitPaymentRequest(
        fullName: String,
        mobile: String,
        programName: String,
        amountInr: Long,
        transactionId: String,
        paymentMethod: String
    ): Result<Unit> {
        val normalized = normalizeTransactionId(transactionId)
        val reqId = "pay_${UUID.randomUUID().toString().replace("-", "").take(12)}"
        return safeWrite(OperationType.CREATE, "payment_requests/$reqId") {
            val uid = requireUid()
            val email = auth.currentUser?.email.orEmpty()
            require(fullName.trim().length in 2..100) { "Enter a valid full name." }
            require(mobile.trim().length in 6..25) { "Enter a valid mobile number." }
            require(normalized.length in 6..64) { "Transaction ID must be at least 6 alphanumeric characters." }
            require(programName.trim().length in 2..120) { "Select a program." }

            val batch = db.batch()
            val reqRef = db.collection("payment_requests").document(reqId)
            val lockRef = db.collection("transaction_ids").document(normalized)

            val payload = mapOf(
                "userId" to uid,
                "fullName" to fullName.trim().take(100),
                "email" to email.take(160),
                "mobile" to mobile.trim().take(25),
                "programName" to programName.trim().take(120),
                "amountInr" to amountInr.coerceAtLeast(0L),
                "transactionId" to transactionId.trim().take(64),
                "normalizedTxId" to normalized,
                "paymentMethod" to paymentMethod.trim().take(60),
                "status" to "SUBMITTED",
                "assignedRole" to "NONE",
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            batch.set(lockRef, mapOf(
                "userId" to uid,
                "requestId" to reqId,
                "createdAt" to FieldValue.serverTimestamp()
            ))
            batch.set(reqRef, payload)
            batch.commit().await()

            addNotificationInternal(
                uid,
                "Payment Submitted",
                "Transaction $normalized received. Pending manual Super Admin verification (1–2 days).",
                "PAYMENT"
            )
        }
    }

    suspend fun resubmitPaymentInfo(
        requestId: String,
        newTransactionId: String,
        mobile: String,
        paymentMethod: String
    ): Result<Unit> = safeWrite(OperationType.UPDATE, "payment_requests/$requestId") {
        val uid = requireUid()
        val normalized = normalizeTransactionId(newTransactionId)
        require(normalized.length in 6..64) { "Valid Transaction ID required." }
        val reqRef = db.collection("payment_requests").document(requestId)
        val existingTxId = reqRef.get().await().getString("normalizedTxId").orEmpty()
        val batch = db.batch()
        if (normalized != existingTxId) {
            batch.set(
                db.collection("transaction_ids").document(normalized),
                mapOf("userId" to uid, "requestId" to requestId, "createdAt" to FieldValue.serverTimestamp())
            )
        }
        batch.update(
            reqRef,
            mapOf(
                "transactionId" to newTransactionId.trim().take(64),
                "normalizedTxId" to normalized,
                "mobile" to mobile.trim().take(25),
                "paymentMethod" to paymentMethod.trim().take(60),
                "status" to "SUBMITTED",
                "updatedAt" to FieldValue.serverTimestamp()
            )
        )
        batch.commit().await()
    }

    // --- SUPER ADMIN: PAYMENT VERIFICATION & ROLE ASSIGNMENT ---
    suspend fun verifyPaymentRequest(
        req: PaymentRequest,
        newStatus: String,
        assignRole: AcademyRole,
        adminPermissions: List<String>,
        note: String
    ): Result<Unit> = safeWrite(OperationType.UPDATE, "payment_requests/${req.id}") {
        val actorUid = requireUid()
        val roleString = when {
            newStatus != "APPROVED" -> "NONE"
            assignRole == AcademyRole.ADMIN -> "ADMIN"
            else -> "STUDENT"
        }
        val batch = db.batch()
        batch.update(
            db.collection("payment_requests").document(req.id),
            mapOf(
                "status" to newStatus,
                "assignedRole" to roleString,
                "adminNote" to note.trim().take(500),
                "verifiedBy" to actorUid,
                "updatedAt" to FieldValue.serverTimestamp()
            )
        )

        val userUpdate = mutableMapOf<String, Any>(
            "paymentStatus" to newStatus,
            "updatedAt" to FieldValue.serverTimestamp()
        )
        if (newStatus == "APPROVED") {
            userUpdate["role"] = roleString
            userUpdate["programTitle"] = req.programName.take(120)
            userUpdate["batchName"] = "Batch 2026-A"
            userUpdate["mentorshipStartAt"] = FieldValue.serverTimestamp()
            val sixMonthsLater = Calendar.getInstance().apply { add(Calendar.MONTH, 6) }.time
            userUpdate["mentorshipEndsAt"] = Timestamp(sixMonthsLater)
        }
        batch.update(db.collection("users").document(req.userId), userUpdate)

        if (newStatus == "APPROVED" && assignRole == AcademyRole.ADMIN) {
            batch.set(
                db.collection("admins").document(req.userId),
                mapOf(
                    "adminUid" to req.userId,
                    "displayName" to req.fullName.take(100),
                    "email" to req.email.take(160),
                    "active" to true,
                    "permissions" to adminPermissions.take(12),
                    "responsibilities" to note.ifBlank { "Assigned academy administrator" }.take(300),
                    "assignedBy" to actorUid,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
        }
        batch.commit().await()

        addNotificationInternal(
            req.userId,
            "Payment Status: ${newStatus.replace("_", " ")}",
            if (newStatus == "APPROVED") "Approved as $roleString! Complete mandatory profile setup to unlock your dashboard."
            else note.ifBlank { "Status updated by Super Admin." },
            "PAYMENT"
        )
        logAuditInternal(actorUid, "SUPER_ADMIN", "PAYMENT_$newStatus", req.id, "Assigned=$roleString TX=${req.normalizedTxId}")
    }

    // --- MANDATORY PROFILE ONBOARDING & EDITING ---
    suspend fun completeOnboardingProfile(
        fullName: String,
        username: String,
        mobile: String,
        gender: String,
        dob: String,
        country: String,
        bio: String,
        learningGoal: String,
        languageCode: String,
        privacyAccepted: Boolean
    ): Result<Unit> = safeWrite(OperationType.UPDATE, "users/${auth.currentUser?.uid}") {
        val uid = requireUid()
        val email = auth.currentUser?.email.orEmpty()
        require(fullName.trim().length in 2..100) { "Full name is required." }
        require(username.trim().length in 3..40) { "Username must be 3–40 characters." }
        require(mobile.trim().length in 6..25) { "Mobile number is required." }
        require(gender == "Male" || gender == "Female") { "Please select Male or Female." }
        require(dob.isNotBlank()) { "Date of birth is required." }
        require(country.isNotBlank()) { "Country is required." }
        require(privacyAccepted) { "Please accept Privacy Policy, Terms, and Refund Policy." }

        db.collection("users").document(uid).update(
            mapOf(
                "displayName" to fullName.trim().take(100),
                "username" to username.trim().lowercase().take(40),
                "language" to languageCode,
                "profileCompleted" to true,
                "privacyAccepted" to true,
                "updatedAt" to FieldValue.serverTimestamp()
            )
        ).await()

        val privateRef = db.collection("users").document(uid).collection("private_info").document("profile")
        val existingPrivate = privateRef.get().await()
        val privatePayload = mapOf(
            "userId" to uid,
            "email" to email.take(160),
            "mobile" to mobile.trim().take(25),
            "gender" to gender,
            "dob" to dob.trim().take(30),
            "country" to country.trim().take(80),
            "bio" to bio.trim().take(500),
            "learningGoal" to learningGoal.trim().take(240),
            "updatedAt" to FieldValue.serverTimestamp()
        )
        if (existingPrivate.exists()) {
            privateRef.update(privatePayload.filterKeys { it != "userId" }).await()
        } else {
            privateRef.set(privatePayload).await()
        }
    }

    suspend fun updateLanguagePreference(languageCode: String): Result<Unit> =
        safeWrite(OperationType.UPDATE, "users/${auth.currentUser?.uid}") {
            val uid = requireUid()
            db.collection("users").document(uid).update(
                mapOf("language" to languageCode, "updatedAt" to FieldValue.serverTimestamp())
            ).await()
        }

    // --- SUPER ADMIN: SECURITY PIN ---
    suspend fun setSuperAdminPin(pin: String): Result<Unit> =
        safeWrite(OperationType.UPDATE, "platform_owner/primary") {
            val uid = requireUid()
            require(pin.length >= 4) { "Security PIN must be at least 4 characters." }
            val hash = sha256Hex(pin)
            db.collection("platform_owner").document("primary").update(
                mapOf("securityPinHash" to hash, "updatedAt" to FieldValue.serverTimestamp())
            ).await()
            logAuditInternal(uid, "SUPER_ADMIN", "PIN_UPDATED", "primary", "Owner security re-auth PIN updated")
        }

    // --- COURSES, ENROLLMENTS & LESSONS ---
    suspend fun saveCourse(
        title: String,
        category: String,
        description: String,
        instructorName: String,
        priceInr: Long,
        durationHours: Long,
        lessonsCount: Long,
        published: Boolean,
        thumbnailKey: String
    ): Result<Unit> = safeWrite(OperationType.CREATE, "courses") {
        val uid = requireUid()
        val id = "course_${UUID.randomUUID().toString().take(10)}"
        db.collection("courses").document(id).set(
            mapOf(
                "title" to title.trim().take(120),
                "category" to category.trim().take(60),
                "description" to description.trim().take(1200),
                "instructorName" to instructorName.trim().take(100),
                "priceInr" to priceInr.coerceAtLeast(0L),
                "durationHours" to durationHours.coerceAtLeast(1L),
                "lessonsCount" to lessonsCount.coerceAtLeast(1L),
                "published" to published,
                "thumbnailKey" to thumbnailKey,
                "batchName" to "Batch 2026-A",
                "syllabusSummary" to "Modules covering Foundations, Execution & Capstone with verified mentorship.",
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
        ).await()
        logAuditInternal(uid, "ADMIN", "COURSE_CREATED", id, title.take(100))
    }

    suspend fun toggleCoursePublished(courseId: String, published: Boolean): Result<Unit> =
        safeWrite(OperationType.UPDATE, "courses/$courseId") {
            db.collection("courses").document(courseId).update(
                mapOf("published" to published, "updatedAt" to FieldValue.serverTimestamp())
            ).await()
        }

    suspend fun enrollStudent(userId: String, course: Course): Result<Unit> {
        val enrollmentId = "${userId}_${course.id}"
        return safeWrite(OperationType.CREATE, "enrollments/$enrollmentId") {
            val actorUid = requireUid()
            val sixMonthsLater = Calendar.getInstance().apply { add(Calendar.MONTH, 6) }.time
            db.collection("enrollments").document(enrollmentId).set(
                mapOf(
                    "userId" to userId,
                    "courseId" to course.id,
                    "courseTitle" to course.title.take(120),
                    "lifetimeContentAccess" to true,
                    "mentorshipStartAt" to FieldValue.serverTimestamp(),
                    "mentorshipEndsAt" to Timestamp(sixMonthsLater),
                    "progressPercent" to 0L,
                    "completedLessons" to 0L,
                    "totalLessons" to course.lessonsCount.coerceAtLeast(1L),
                    "grantedBy" to actorUid,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            addNotificationInternal(
                userId,
                "Course Unlocked: ${course.title}",
                "Lifetime content access enabled. 6-month mentorship support starts today.",
                "COURSE"
            )
            logAuditInternal(actorUid, "SUPER_ADMIN", "ENROLL_STUDENT", enrollmentId, course.title.take(100))
        }
    }

    suspend fun toggleLessonProgress(
        courseId: String,
        lessonId: String,
        completed: Boolean,
        positionSeconds: Long,
        enrollment: Enrollment?
    ): Result<Unit> = safeWrite(OperationType.WRITE, "lesson_progress") {
        val uid = requireUid()
        val progressId = "${courseId}_${lessonId}".replace(Regex("[^a-zA-Z0-9_\\-]"), "_")
        val ref = db.collection("users").document(uid).collection("lesson_progress").document(progressId)
        val snap = ref.get().await()
        if (snap.exists()) {
            ref.update(
                mapOf(
                    "completed" to completed,
                    "positionSeconds" to positionSeconds.coerceIn(0L, 86400L),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
        } else {
            ref.set(
                mapOf(
                    "courseId" to courseId,
                    "lessonId" to lessonId,
                    "completed" to completed,
                    "positionSeconds" to positionSeconds.coerceIn(0L, 86400L),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
        }

        if (enrollment != null) {
            val allProgress = db.collection("users").document(uid).collection("lesson_progress").get().await()
            val doneCount = allProgress.documents.count {
                it.getString("courseId") == courseId && it.getBoolean("completed") == true
            }.toLong()
            val total = enrollment.totalLessons.coerceAtLeast(1L)
            val pct = ((doneCount * 100L) / total).coerceIn(0L, 100L)
            db.collection("enrollments").document(enrollment.id).update(
                mapOf(
                    "completedLessons" to doneCount,
                    "progressPercent" to pct,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            db.collection("users").document(uid).update(
                mapOf("learningProgress" to pct, "updatedAt" to FieldValue.serverTimestamp())
            ).await()
        }
    }

    // --- ASSIGNMENTS & AI-EVALUATED SUBMISSIONS ---
    suspend fun createAssignment(
        courseId: String,
        courseTitle: String,
        title: String,
        instructions: String,
        rubric: String,
        maxScore: Long,
        dueDateLabel: String
    ): Result<Unit> = safeWrite(OperationType.CREATE, "assignments") {
        val id = "asg_${UUID.randomUUID().toString().take(10)}"
        db.collection("assignments").document(id).set(
            mapOf(
                "courseId" to courseId,
                "courseTitle" to courseTitle.take(120),
                "title" to title.trim().take(140),
                "instructions" to instructions.trim().take(2000),
                "rubric" to rubric.trim().take(1000),
                "submissionType" to "Text / Project Link / File Reference",
                "maxScore" to maxScore.coerceIn(1L, 1000L),
                "dueDateLabel" to dueDateLabel.trim().take(60),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
        ).await()
    }

    suspend fun createSubmission(
        assignment: Assignment,
        studentName: String,
        contentText: String,
        resourceLink: String,
        attachmentLabel: String,
        aiResult: AiEvaluationResult?
    ): Result<String> {
        val id = "sub_${UUID.randomUUID().toString().take(12)}"
        return safeWrite(OperationType.CREATE, "submissions/$id") {
            val uid = requireUid()
            require(contentText.trim().length >= 5) { "Submission text must be at least 5 characters." }
            val payload = mutableMapOf<String, Any>(
                "userId" to uid,
                "studentName" to studentName.take(100),
                "assignmentId" to assignment.id,
                "assignmentTitle" to assignment.title.take(140),
                "courseId" to assignment.courseId,
                "contentText" to contentText.trim().take(6000),
                "status" to if (aiResult != null) "AI_EVALUATED" else "SUBMITTED",
                "aiScore" to (aiResult?.preliminaryScore?.toLong() ?: 0L),
                "finalScore" to 0L,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (resourceLink.isNotBlank()) payload["resourceLink"] = resourceLink.trim().take(400)
            if (attachmentLabel.isNotBlank()) payload["attachmentLabel"] = attachmentLabel.trim().take(160)
            if (aiResult != null) {
                payload["aiStrengths"] = aiResult.strengths.take(1500)
                payload["aiWeaknesses"] = aiResult.weaknesses.take(1500)
                payload["aiSuggestions"] = aiResult.suggestions.take(1500)
                payload["aiLimitations"] = aiResult.limitations.take(500)
            }
            db.collection("submissions").document(id).set(payload).await()
            id
        }
    }

    suspend fun requestSubmissionAppeal(submissionId: String, reason: String): Result<Unit> =
        safeWrite(OperationType.UPDATE, "submissions/$submissionId") {
            db.collection("submissions").document(submissionId).update(
                mapOf(
                    "status" to "APPEAL_REQUESTED",
                    "appealReason" to reason.trim().take(600),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
        }

    suspend fun approveSubmissionScore(
        submission: Submission,
        finalScore: Long,
        awardPoints: Long,
        reviewerNote: String,
        targetUser: UserAccount?
    ): Result<Unit> = safeWrite(OperationType.UPDATE, "submissions/${submission.id}") {
        val actorUid = requireUid()
        db.collection("submissions").document(submission.id).update(
            mapOf(
                "status" to "APPROVED",
                "finalScore" to finalScore.coerceIn(0L, 1000L),
                "reviewerNote" to reviewerNote.trim().take(1000),
                "reviewedBy" to actorUid,
                "updatedAt" to FieldValue.serverTimestamp()
            )
        ).await()

        if (awardPoints > 0L) {
            awardVerifiedPoints(
                userId = submission.userId,
                displayName = targetUser?.displayName ?: submission.studentName,
                username = targetUser?.username ?: "",
                batchName = targetUser?.batchName?.ifBlank { "Batch 2026-A" } ?: "Batch 2026-A",
                points = awardPoints,
                newPerformanceScore = finalScore.coerceIn(0L, 100L),
                reason = "Approved: ${submission.assignmentTitle}",
                sourceType = "ASSIGNMENT"
            ).getOrThrow()
        }
        addNotificationInternal(
            submission.userId,
            "Evaluation Approved",
            "${submission.assignmentTitle}: Final score $finalScore. Verified points awarded: +$awardPoints.",
            "EVALUATION"
        )
    }

    // --- VERIFIED POINTS ENGINE & LEADERBOARD ---
    suspend fun awardVerifiedPoints(
        userId: String,
        displayName: String,
        username: String,
        batchName: String,
        points: Long,
        newPerformanceScore: Long?,
        reason: String,
        sourceType: String
    ): Result<Unit> = safeWrite(OperationType.CREATE, "points_ledger") {
        val actorUid = requireUid()
        val entryId = "pt_${UUID.randomUUID().toString().take(12)}"
        val userRef = db.collection("users").document(userId)
        val userSnap = userRef.get().await()
        val currentTotal = (userSnap.getLong("totalPoints") ?: 0L)
        val currentPerf = (userSnap.getLong("performanceScore") ?: 0L)
        val updatedTotal = (currentTotal + points).coerceAtLeast(0L)
        val updatedPerf = (newPerformanceScore ?: currentPerf).coerceIn(0L, 100L)

        val batch = db.batch()
        batch.set(
            db.collection("points_ledger").document(entryId),
            mapOf(
                "userId" to userId,
                "points" to points,
                "reason" to reason.trim().take(200),
                "sourceType" to sourceType.take(60),
                "awardedBy" to actorUid,
                "createdAt" to FieldValue.serverTimestamp()
            )
        )
        batch.update(
            userRef,
            mapOf(
                "totalPoints" to updatedTotal,
                "performanceScore" to updatedPerf,
                "updatedAt" to FieldValue.serverTimestamp()
            )
        )
        batch.set(
            db.collection("leaderboard_entries").document(userId),
            mapOf(
                "userId" to userId,
                "displayName" to displayName.ifBlank { "Student" }.take(100),
                "username" to username.take(40),
                "courseCategory" to "Academy",
                "batchName" to batchName.ifBlank { "Batch 2026-A" }.take(80),
                "totalPoints" to updatedTotal,
                "weeklyPoints" to updatedTotal.coerceAtMost(2000L),
                "monthlyPoints" to updatedTotal,
                "performanceScore" to updatedPerf,
                "updatedAt" to FieldValue.serverTimestamp()
            )
        )
        batch.commit().await()
        logAuditInternal(actorUid, "REVIEWER", "POINTS_AWARDED", userId, "+$points pts: $reason")
    }

    // --- STUDENT SUSPENSION & ADMIN PERMISSIONS ---
    suspend fun setUserSuspended(userId: String, suspended: Boolean): Result<Unit> =
        safeWrite(OperationType.UPDATE, "users/$userId") {
            val actorUid = requireUid()
            db.collection("users").document(userId).update(
                mapOf("suspended" to suspended, "updatedAt" to FieldValue.serverTimestamp())
            ).await()
            logAuditInternal(actorUid, "SUPER_ADMIN", if (suspended) "USER_SUSPENDED" else "USER_REACTIVATED", userId, "Account status updated")
        }

    suspend fun updateAdminRecord(adminUid: String, active: Boolean, permissions: List<String>): Result<Unit> =
        safeWrite(OperationType.UPDATE, "admins/$adminUid") {
            val actorUid = requireUid()
            db.collection("admins").document(adminUid).update(
                mapOf(
                    "active" to active,
                    "permissions" to permissions.take(12),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            logAuditInternal(actorUid, "SUPER_ADMIN", "ADMIN_PERMS_UPDATED", adminUid, "active=$active perms=$permissions")
        }

    // --- INSTRUCTORS & COMMISSIONS ---
    suspend fun saveInstructor(
        name: String,
        specialty: String,
        email: String,
        commissionPercent: Long,
        totalEarningsInr: Long,
        totalPayoutInr: Long
    ): Result<Unit> = safeWrite(OperationType.CREATE, "instructors") {
        val id = "inst_${UUID.randomUUID().toString().take(10)}"
        db.collection("instructors").document(id).set(
            mapOf(
                "name" to name.trim().take(100),
                "specialty" to specialty.trim().take(100),
                "email" to email.trim().take(160),
                "commissionPercent" to commissionPercent.coerceIn(0L, 100L),
                "totalEarningsInr" to totalEarningsInr.coerceAtLeast(0L),
                "totalPayoutInr" to totalPayoutInr.coerceAtLeast(0L),
                "assignedStudentsCount" to 0L,
                "active" to true,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
        ).await()
    }

    // --- LIVE SESSIONS ---
    suspend fun createLiveSession(
        title: String,
        hostName: String,
        courseCategory: String,
        batchName: String,
        scheduleLabel: String,
        meetingNote: String
    ): Result<Unit> = safeWrite(OperationType.CREATE, "live_sessions") {
        val id = "sess_${UUID.randomUUID().toString().take(10)}"
        db.collection("live_sessions").document(id).set(
            mapOf(
                "title" to title.trim().take(140),
                "hostName" to hostName.trim().take(100),
                "courseCategory" to courseCategory.trim().take(60),
                "batchName" to batchName.trim().take(80),
                "scheduleLabel" to scheduleLabel.trim().take(80),
                "meetingNote" to meetingNote.trim().take(500),
                "status" to "UPCOMING",
                "attendeeCount" to 0L,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
        ).await()
    }

    suspend fun markSessionAttendance(sessionId: String): Result<Unit> =
        safeWrite(OperationType.UPDATE, "live_sessions/$sessionId") {
            db.collection("live_sessions").document(sessionId).update(
                mapOf(
                    "attendeeCount" to FieldValue.increment(1L),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
        }

    // --- CERTIFICATES ---
    suspend fun issueCertificate(userId: String, studentName: String, courseId: String, courseTitle: String): Result<Unit> =
        safeWrite(OperationType.CREATE, "certificates") {
            val actorUid = requireUid()
            val id = "cert_${UUID.randomUUID().toString().take(10)}"
            val code = "SAA-${UUID.randomUUID().toString().uppercase().take(8)}"
            val dateStr = SimpleDateFormat("dd MMM yyyy", Locale.US).format(Date())
            db.collection("certificates").document(id).set(
                mapOf(
                    "userId" to userId,
                    "studentName" to studentName.take(100),
                    "courseId" to courseId,
                    "courseTitle" to courseTitle.take(120),
                    "certificateCode" to code,
                    "issueDateLabel" to dateStr,
                    "revoked" to false,
                    "issuedBy" to actorUid,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()
            addNotificationInternal(userId, "Certificate Issued", "Verified certificate $code issued for $courseTitle.", "CERTIFICATE")
            logAuditInternal(actorUid, "SUPER_ADMIN", "CERT_ISSUED", id, "$code -> $userId")
        }

    // --- COMMUNITY, SUPPORT & ANNOUNCEMENTS ---
    suspend fun createCommunityPost(authorName: String, authorRole: String, title: String, body: String, category: String): Result<Unit> =
        safeWrite(OperationType.CREATE, "community_posts") {
            val uid = requireUid()
            val id = "post_${UUID.randomUUID().toString().take(10)}"
            db.collection("community_posts").document(id).set(
                mapOf(
                    "authorId" to uid,
                    "authorName" to authorName.take(100),
                    "authorRole" to authorRole.take(40),
                    "title" to title.trim().take(140),
                    "body" to body.trim().take(2000),
                    "category" to category.take(60),
                    "likesCount" to 0L,
                    "reported" to false,
                    "hidden" to false,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
        }

    suspend fun likePost(postId: String): Result<Unit> =
        safeWrite(OperationType.UPDATE, "community_posts/$postId") {
            db.collection("community_posts").document(postId).update(
                mapOf("likesCount" to FieldValue.increment(1L), "updatedAt" to FieldValue.serverTimestamp())
            ).await()
        }

    suspend fun reportPost(postId: String): Result<Unit> =
        safeWrite(OperationType.UPDATE, "community_posts/$postId") {
            db.collection("community_posts").document(postId).update(
                mapOf("reported" to true, "updatedAt" to FieldValue.serverTimestamp())
            ).await()
        }

    suspend fun moderatePost(postId: String, hidden: Boolean, reported: Boolean): Result<Unit> =
        safeWrite(OperationType.UPDATE, "community_posts/$postId") {
            db.collection("community_posts").document(postId).update(
                mapOf("hidden" to hidden, "reported" to reported, "updatedAt" to FieldValue.serverTimestamp())
            ).await()
        }

    suspend fun createSupportTicket(studentName: String, subject: String, message: String): Result<Unit> =
        safeWrite(OperationType.CREATE, "support_tickets") {
            val uid = requireUid()
            val id = "tkt_${UUID.randomUUID().toString().take(10)}"
            db.collection("support_tickets").document(id).set(
                mapOf(
                    "userId" to uid,
                    "studentName" to studentName.take(100),
                    "subject" to subject.trim().take(120),
                    "message" to message.trim().take(2000),
                    "status" to "OPEN",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
        }

    suspend fun replySupportTicket(ticketId: String, reply: String, status: String): Result<Unit> =
        safeWrite(OperationType.UPDATE, "support_tickets/$ticketId") {
            db.collection("support_tickets").document(ticketId).update(
                mapOf("reply" to reply.trim().take(2000), "status" to status, "updatedAt" to FieldValue.serverTimestamp())
            ).await()
        }

    suspend fun createAnnouncement(authorName: String, title: String, body: String, audience: String): Result<Unit> =
        safeWrite(OperationType.CREATE, "announcements") {
            val id = "ann_${UUID.randomUUID().toString().take(10)}"
            db.collection("announcements").document(id).set(
                mapOf(
                    "title" to title.trim().take(140),
                    "body" to body.trim().take(2000),
                    "audience" to audience.take(60),
                    "authorName" to authorName.take(100),
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()
        }

    // --- STUDENT PRODUCTIVITY: TODOS & NOTIFICATIONS ---
    suspend fun addTodo(title: String, dueLabel: String): Result<Unit> =
        safeWrite(OperationType.CREATE, "daily_todos") {
            val uid = requireUid()
            val id = "td_${UUID.randomUUID().toString().take(10)}"
            db.collection("users").document(uid).collection("daily_todos").document(id).set(
                mapOf(
                    "title" to title.trim().take(160),
                    "completed" to false,
                    "dueLabel" to dueLabel.ifBlank { "Today" }.take(60),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
        }

    suspend fun toggleTodo(todoId: String, completed: Boolean): Result<Unit> =
        safeWrite(OperationType.UPDATE, "daily_todos/$todoId") {
            val uid = requireUid()
            db.collection("users").document(uid).collection("daily_todos").document(todoId).update(
                mapOf("completed" to completed, "updatedAt" to FieldValue.serverTimestamp())
            ).await()
        }

    suspend fun deleteTodo(todoId: String): Result<Unit> =
        safeWrite(OperationType.DELETE, "daily_todos/$todoId") {
            val uid = requireUid()
            db.collection("users").document(uid).collection("daily_todos").document(todoId).delete().await()
        }

    suspend fun markNotificationRead(notifId: String): Result<Unit> =
        safeWrite(OperationType.UPDATE, "notifications/$notifId") {
            val uid = requireUid()
            db.collection("users").document(uid).collection("notifications").document(notifId).update(
                mapOf("readFlag" to true)
            ).await()
        }

    // --- ONE-TIME STARTER CATALOG SETUP FOR SUPER ADMIN ---
    suspend fun initializeAcademyCatalog(): Result<Unit> = safeWrite(OperationType.WRITE, "courses") {
        val uid = requireUid()
        saveCourse(
            title = "Full-Stack Digital Product Mastery",
            category = "Engineering",
            description = "End-to-end architecture, scalable Android & web workflows, databases, and secure deployment.",
            instructorName = "Sahil Akhtar",
            priceInr = 14999L,
            durationHours = 48L,
            lessonsCount = 8L,
            published = true,
            thumbnailKey = "engineering"
        ).getOrThrow()
        saveCourse(
            title = "Growth Strategy & Performance Marketing",
            category = "Growth",
            description = "Funnels, paid acquisition analytics, content positioning, and measurable client execution.",
            instructorName = "Sahil Akhtar",
            priceInr = 9999L,
            durationHours = 32L,
            lessonsCount = 8L,
            published = true,
            thumbnailKey = "growth"
        ).getOrThrow()
        createAssignment(
            courseId = "general",
            courseTitle = "Full-Stack Digital Product Mastery",
            title = "Module 1: System Architecture Brief",
            instructions = "Write a concise architecture brief covering target users, core roles, data isolation rules, and payment verification safeguards.",
            rubric = "Clarity (25), Security & RBAC (30), Scalability (25), Practicality (20)",
            maxScore = 100L,
            dueDateLabel = "Due in 7 days"
        ).getOrThrow()
        createLiveSession(
            title = "Weekly Mentorship & Architecture Q&A",
            hostName = "Sahil Akhtar",
            courseCategory = "All Programs",
            batchName = "Batch 2026-A",
            scheduleLabel = "Saturday • 7:00 PM IST",
            meetingNote = "Protected session link is shared 15 minutes before start inside this panel."
        ).getOrThrow()
        createAnnouncement(
            authorName = "Sahil Akhtar",
            title = "Welcome to Sahil Akhtar Academy",
            body = "Reminder: Course content access is lifetime. Mentorship support runs for 6 months from your program start date. Always submit doubts through in-app Support.",
            audience = "All Students"
        ).getOrThrow()
        saveInstructor(
            name = "Sahil Akhtar",
            specialty = "Digital Product Architecture & Growth",
            email = EXCLUSIVE_OWNER_EMAIL,
            commissionPercent = 100L,
            totalEarningsInr = 0L,
            totalPayoutInr = 0L
        ).getOrThrow()
        logAuditInternal(uid, "SUPER_ADMIN", "CATALOG_INITIALIZED", "academy", "Starter courses, assignment, session, announcement, and instructor created.")
    }

    private suspend fun addNotificationInternal(uid: String, title: String, message: String, category: String) {
        try {
            val id = "ntf_${UUID.randomUUID().toString().take(10)}"
            db.collection("users").document(uid).collection("notifications").document(id).set(
                mapOf(
                    "title" to title.take(140),
                    "message" to message.take(600),
                    "category" to category.take(40),
                    "readFlag" to false,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()
        } catch (_: Exception) {
            // Non-blocking notification failure
        }
    }

    private suspend fun logAuditInternal(actorUid: String, actorRole: String, action: String, targetId: String, details: String) {
        try {
            val id = "aud_${UUID.randomUUID().toString().take(10)}"
            db.collection("audit_logs").document(id).set(
                mapOf(
                    "actorUid" to actorUid,
                    "actorRole" to actorRole.take(40),
                    "action" to action.take(100),
                    "targetId" to targetId.take(128),
                    "details" to details.take(500),
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()
        } catch (_: Exception) {
            // Non-blocking audit log failure
        }
    }
}
