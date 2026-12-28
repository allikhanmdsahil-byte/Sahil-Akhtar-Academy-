package com.example.data.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

enum class AcademyRole {
    UNASSIGNED, STUDENT, ADMIN, SUPER_ADMIN;
    companion object {
        fun safeParse(raw: String?): AcademyRole =
            entries.firstOrNull { it.name == raw } ?: UNASSIGNED
    }
}

enum class PaymentStatus {
    AWAITING_PAYMENT, SUBMITTED, UNDER_VERIFICATION, APPROVED, REJECTED, INFO_REQUIRED;
    companion object {
        fun safeParse(raw: String?): PaymentStatus =
            entries.firstOrNull { it.name == raw } ?: AWAITING_PAYMENT
    }
}

enum class AdminPermission(val key: String, val label: String) {
    MANAGE_STUDENTS("MANAGE_STUDENTS", "Students & Enrollments"),
    MANAGE_COURSES("MANAGE_COURSES", "Courses & Assignments"),
    REVIEW_ASSIGNMENTS("REVIEW_ASSIGNMENTS", "Evaluations & Points"),
    MANAGE_SESSIONS("MANAGE_SESSIONS", "Live Sessions"),
    MODERATE_COMMUNITY("MODERATE_COMMUNITY", "Community & Announcements"),
    MANAGE_SUPPORT("MANAGE_SUPPORT", "Support Tickets")
}

@Keep
@IgnoreExtraProperties
data class PlatformOwner(
    @DocumentId val id: String = "",
    val ownerUid: String = "",
    val ownerEmail: String = "",
    val securityPinHash: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class UserAccount(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "",
    val username: String = "",
    val role: String = "UNASSIGNED",
    val paymentStatus: String = "AWAITING_PAYMENT",
    val profileCompleted: Boolean = false,
    val suspended: Boolean = false,
    val language: String = "en",
    val totalPoints: Long = 0L,
    val performanceScore: Long = 0L,
    val learningProgress: Long = 0L,
    val streakDays: Long = 0L,
    val batchName: String = "",
    val programTitle: String = "",
    val mentorshipStartAt: Timestamp? = null,
    val mentorshipEndsAt: Timestamp? = null,
    val privacyAccepted: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val parsedRole: AcademyRole get() = AcademyRole.safeParse(role)
    val parsedPaymentStatus: PaymentStatus get() = PaymentStatus.safeParse(paymentStatus)
}

@Keep
@IgnoreExtraProperties
data class UserPrivateInfo(
    @DocumentId val id: String = "",
    val userId: String = "",
    val email: String = "",
    val mobile: String = "",
    val gender: String = "",
    val dob: String = "",
    val country: String = "",
    val bio: String = "",
    val learningGoal: String = "",
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class AdminRecord(
    @DocumentId val id: String = "",
    val adminUid: String = "",
    val displayName: String = "",
    val email: String = "",
    val active: Boolean = true,
    val permissions: List<String> = emptyList(),
    val responsibilities: String = "",
    val assignedBy: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class InstructorRecord(
    @DocumentId val id: String = "",
    val name: String = "",
    val specialty: String = "",
    val email: String = "",
    val commissionPercent: Long = 20L,
    val totalEarningsInr: Long = 0L,
    val totalPayoutInr: Long = 0L,
    val assignedStudentsCount: Long = 0L,
    val active: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class PaymentRequest(
    @DocumentId val id: String = "",
    val userId: String = "",
    val fullName: String = "",
    val email: String = "",
    val mobile: String = "",
    val programName: String = "",
    val amountInr: Long = 0L,
    val transactionId: String = "",
    val normalizedTxId: String = "",
    val paymentMethod: String = "",
    val status: String = "SUBMITTED",
    val assignedRole: String = "NONE",
    val adminNote: String = "",
    val verifiedBy: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val parsedStatus: PaymentStatus get() = PaymentStatus.safeParse(status)
}

@Keep
@IgnoreExtraProperties
data class Course(
    @DocumentId val id: String = "",
    val title: String = "",
    val category: String = "",
    val description: String = "",
    val instructorName: String = "",
    val priceInr: Long = 0L,
    val durationHours: Long = 10L,
    val lessonsCount: Long = 12L,
    val published: Boolean = true,
    val thumbnailKey: String = "engineering",
    val batchName: String = "Batch 2026-A",
    val syllabusSummary: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class Enrollment(
    @DocumentId val id: String = "",
    val userId: String = "",
    val courseId: String = "",
    val courseTitle: String = "",
    val lifetimeContentAccess: Boolean = true,
    val mentorshipStartAt: Timestamp? = null,
    val mentorshipEndsAt: Timestamp? = null,
    val progressPercent: Long = 0L,
    val completedLessons: Long = 0L,
    val totalLessons: Long = 12L,
    val grantedBy: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class Assignment(
    @DocumentId val id: String = "",
    val courseId: String = "",
    val courseTitle: String = "",
    val title: String = "",
    val instructions: String = "",
    val rubric: String = "",
    val submissionType: String = "Text / Link / File Reference",
    val maxScore: Long = 100L,
    val dueDateLabel: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class Submission(
    @DocumentId val id: String = "",
    val userId: String = "",
    val studentName: String = "",
    val assignmentId: String = "",
    val assignmentTitle: String = "",
    val courseId: String = "",
    val contentText: String = "",
    val resourceLink: String = "",
    val attachmentLabel: String = "",
    val status: String = "SUBMITTED",
    val aiScore: Long = 0L,
    val aiStrengths: String = "",
    val aiWeaknesses: String = "",
    val aiSuggestions: String = "",
    val aiLimitations: String = "",
    val finalScore: Long = 0L,
    val reviewerNote: String = "",
    val appealReason: String = "",
    val reviewedBy: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class PointsLedgerEntry(
    @DocumentId val id: String = "",
    val userId: String = "",
    val points: Long = 0L,
    val reason: String = "",
    val sourceType: String = "",
    val awardedBy: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class LeaderboardEntry(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "",
    val username: String = "",
    val courseCategory: String = "",
    val batchName: String = "",
    val totalPoints: Long = 0L,
    val weeklyPoints: Long = 0L,
    val monthlyPoints: Long = 0L,
    val performanceScore: Long = 0L,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class LiveSession(
    @DocumentId val id: String = "",
    val title: String = "",
    val hostName: String = "",
    val courseCategory: String = "",
    val batchName: String = "",
    val scheduleLabel: String = "",
    val meetingNote: String = "",
    val status: String = "UPCOMING",
    val attendeeCount: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class Certificate(
    @DocumentId val id: String = "",
    val userId: String = "",
    val studentName: String = "",
    val courseId: String = "",
    val courseTitle: String = "",
    val certificateCode: String = "",
    val issueDateLabel: String = "",
    val revoked: Boolean = false,
    val issuedBy: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CommunityPost(
    @DocumentId val id: String = "",
    val authorId: String = "",
    val authorName: String = "",
    val authorRole: String = "",
    val title: String = "",
    val body: String = "",
    val category: String = "",
    val likesCount: Long = 0L,
    val reported: Boolean = false,
    val hidden: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class SupportTicket(
    @DocumentId val id: String = "",
    val userId: String = "",
    val studentName: String = "",
    val subject: String = "",
    val message: String = "",
    val status: String = "OPEN",
    val reply: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class Announcement(
    @DocumentId val id: String = "",
    val title: String = "",
    val body: String = "",
    val audience: String = "All Students",
    val authorName: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class AuditLog(
    @DocumentId val id: String = "",
    val actorUid: String = "",
    val actorRole: String = "",
    val action: String = "",
    val targetId: String = "",
    val details: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class TodoItem(
    @DocumentId val id: String = "",
    val title: String = "",
    val completed: Boolean = false,
    val dueLabel: String = "Today",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class NotificationItem(
    @DocumentId val id: String = "",
    val title: String = "",
    val message: String = "",
    val category: String = "SYSTEM",
    val readFlag: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class LessonProgress(
    @DocumentId val id: String = "",
    val courseId: String = "",
    val lessonId: String = "",
    val completed: Boolean = false,
    val positionSeconds: Long = 0L,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

data class QuizQuestion(
    val id: String,
    val prompt: String,
    val options: List<String>,
    val correctIndex: Int
)

val SampleCurriculumModules = listOf(
    "Module 1: Digital Architecture Foundations" to listOf(
        "1.1 Platform Design & Scalability Principles" to 720L,
        "1.2 User Journeys, Roles & Trust Boundaries" to 960L,
        "1.3 Hands-On Workspace Setup" to 840L
    ),
    "Module 2: Execution & Product Delivery" to listOf(
        "2.1 Building Conversion-Ready Workflows" to 1080L,
        "2.2 Analytics, Funnels & Metrics Hygiene" to 900L,
        "2.3 Security & Content Protection Basics" to 780L
    ),
    "Module 3: Capstone & Career Mastery" to listOf(
        "3.1 Portfolio Project Specification" to 660L,
        "3.2 Peer Critique & AI Rubric Walkthrough" to 840L
    )
)

val AcademyQuizBank = listOf(
    QuizQuestion(
        id = "q1",
        prompt = "Which metric measures demonstrated skill mastery rather than simply completing video lessons?",
        options = listOf("Lesson Watch Count", "Verified Performance Score", "Login Streak", "Course Price"),
        correctIndex = 1
    ),
    QuizQuestion(
        id = "q2",
        prompt = "What happens after a student's 6-month mentorship support window expires?",
        options = listOf(
            "All purchased courses are deleted",
            "Lifetime access to purchased course content remains active",
            "Account becomes suspended automatically",
            "Earned certificates are revoked"
        ),
        correctIndex = 1
    ),
    QuizQuestion(
        id = "q3",
        prompt = "Who holds exclusive authority to verify manual payments and assign Student or Admin roles?",
        options = listOf("Any student", "The WhatsApp group", "The exclusive Super Admin", "Automated client button"),
        correctIndex = 2
    ),
    QuizQuestion(
        id = "q4",
        prompt = "Which Android safeguard blocks standard screenshots and screen recording on paid lessons?",
        options = listOf("FLAG_SECURE", "ALLOW_BACKUP", "EXPORTED_TRUE", "NO_TITLE"),
        correctIndex = 0
    )
)
