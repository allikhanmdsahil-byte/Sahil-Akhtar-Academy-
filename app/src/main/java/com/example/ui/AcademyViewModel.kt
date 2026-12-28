package com.example.ui

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.core.EXCLUSIVE_OWNER_EMAIL
import com.example.core.friendlyFirestoreMessage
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
import com.example.data.repository.AcademyRepository
import com.example.data.repository.AiEvaluationRepository
import com.example.data.repository.AiEvaluationResult
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch

private const val VM_TAG = "AcademyViewModel"

sealed interface BootState {
    data object Loading : BootState
    data object Ready : BootState
    data class Error(val message: String) : BootState
}

sealed interface AiEvalState {
    data object Idle : AiEvalState
    data object Evaluating : AiEvalState
    data class Done(val result: AiEvaluationResult) : AiEvalState
    data class Error(val message: String) : AiEvalState
}

class AcademyViewModel(
    private val repository: AcademyRepository,
    private val aiRepository: AiEvaluationRepository,
    val currentUserId: String,
    val currentUserEmail: String,
    val isVerifiedOwner: Boolean
) : ViewModel() {

    private val _bootState = MutableStateFlow<BootState>(BootState.Loading)
    val bootState: StateFlow<BootState> = _bootState.asStateFlow()

    private val _userAccount = MutableStateFlow<UserAccount?>(null)
    val userAccount: StateFlow<UserAccount?> = _userAccount.asStateFlow()

    private val _privateInfo = MutableStateFlow<UserPrivateInfo?>(null)
    val privateInfo: StateFlow<UserPrivateInfo?> = _privateInfo.asStateFlow()

    private val _platformOwner = MutableStateFlow<PlatformOwner?>(null)
    val platformOwner: StateFlow<PlatformOwner?> = _platformOwner.asStateFlow()

    private val _myAdminRecord = MutableStateFlow<AdminRecord?>(null)
    val myAdminRecord: StateFlow<AdminRecord?> = _myAdminRecord.asStateFlow()

    private val _myPaymentRequests = MutableStateFlow<List<PaymentRequest>>(emptyList())
    val myPaymentRequests: StateFlow<List<PaymentRequest>> = _myPaymentRequests.asStateFlow()

    private val _allPaymentRequests = MutableStateFlow<List<PaymentRequest>>(emptyList())
    val allPaymentRequests: StateFlow<List<PaymentRequest>> = _allPaymentRequests.asStateFlow()

    private val _allUsers = MutableStateFlow<List<UserAccount>>(emptyList())
    val allUsers: StateFlow<List<UserAccount>> = _allUsers.asStateFlow()

    private val _allAdmins = MutableStateFlow<List<AdminRecord>>(emptyList())
    val allAdmins: StateFlow<List<AdminRecord>> = _allAdmins.asStateFlow()

    private val _instructors = MutableStateFlow<List<InstructorRecord>>(emptyList())
    val instructors: StateFlow<List<InstructorRecord>> = _instructors.asStateFlow()

    private val _courses = MutableStateFlow<List<Course>>(emptyList())
    val courses: StateFlow<List<Course>> = _courses.asStateFlow()

    private val _myEnrollments = MutableStateFlow<List<Enrollment>>(emptyList())
    val myEnrollments: StateFlow<List<Enrollment>> = _myEnrollments.asStateFlow()

    private val _allEnrollments = MutableStateFlow<List<Enrollment>>(emptyList())
    val allEnrollments: StateFlow<List<Enrollment>> = _allEnrollments.asStateFlow()

    private val _assignments = MutableStateFlow<List<Assignment>>(emptyList())
    val assignments: StateFlow<List<Assignment>> = _assignments.asStateFlow()

    private val _mySubmissions = MutableStateFlow<List<Submission>>(emptyList())
    val mySubmissions: StateFlow<List<Submission>> = _mySubmissions.asStateFlow()

    private val _allSubmissions = MutableStateFlow<List<Submission>>(emptyList())
    val allSubmissions: StateFlow<List<Submission>> = _allSubmissions.asStateFlow()

    private val _pointsLedger = MutableStateFlow<List<PointsLedgerEntry>>(emptyList())
    val pointsLedger: StateFlow<List<PointsLedgerEntry>> = _pointsLedger.asStateFlow()

    private val _leaderboard = MutableStateFlow<List<LeaderboardEntry>>(emptyList())
    val leaderboard: StateFlow<List<LeaderboardEntry>> = _leaderboard.asStateFlow()

    private val _liveSessions = MutableStateFlow<List<LiveSession>>(emptyList())
    val liveSessions: StateFlow<List<LiveSession>> = _liveSessions.asStateFlow()

    private val _myCertificates = MutableStateFlow<List<Certificate>>(emptyList())
    val myCertificates: StateFlow<List<Certificate>> = _myCertificates.asStateFlow()

    private val _communityPosts = MutableStateFlow<List<CommunityPost>>(emptyList())
    val communityPosts: StateFlow<List<CommunityPost>> = _communityPosts.asStateFlow()

    private val _mySupportTickets = MutableStateFlow<List<SupportTicket>>(emptyList())
    val mySupportTickets: StateFlow<List<SupportTicket>> = _mySupportTickets.asStateFlow()

    private val _allSupportTickets = MutableStateFlow<List<SupportTicket>>(emptyList())
    val allSupportTickets: StateFlow<List<SupportTicket>> = _allSupportTickets.asStateFlow()

    private val _announcements = MutableStateFlow<List<Announcement>>(emptyList())
    val announcements: StateFlow<List<Announcement>> = _announcements.asStateFlow()

    private val _auditLogs = MutableStateFlow<List<AuditLog>>(emptyList())
    val auditLogs: StateFlow<List<AuditLog>> = _auditLogs.asStateFlow()

    private val _todos = MutableStateFlow<List<TodoItem>>(emptyList())
    val todos: StateFlow<List<TodoItem>> = _todos.asStateFlow()

    private val _notifications = MutableStateFlow<List<NotificationItem>>(emptyList())
    val notifications: StateFlow<List<NotificationItem>> = _notifications.asStateFlow()

    private val _lessonProgress = MutableStateFlow<List<LessonProgress>>(emptyList())
    val lessonProgress: StateFlow<List<LessonProgress>> = _lessonProgress.asStateFlow()

    private val _studentPreviewMode = MutableStateFlow(false)
    val studentPreviewMode: StateFlow<Boolean> = _studentPreviewMode.asStateFlow()

    private val _statusBanner = MutableStateFlow<String?>(null)
    val statusBanner: StateFlow<String?> = _statusBanner.asStateFlow()

    private val _errorBanner = MutableStateFlow<String?>(null)
    val errorBanner: StateFlow<String?> = _errorBanner.asStateFlow()

    private val _busy = MutableStateFlow(false)
    val busy: StateFlow<Boolean> = _busy.asStateFlow()

    private val _aiEvalState = MutableStateFlow<AiEvalState>(AiEvalState.Idle)
    val aiEvalState: StateFlow<AiEvalState> = _aiEvalState.asStateFlow()

    private val activeJobs = mutableListOf<Job>()
    private var privilegedListenersStarted = false

    val effectiveIsSuperAdmin: Boolean
        get() = isVerifiedOwner || _userAccount.value?.parsedRole == AcademyRole.SUPER_ADMIN ||
            currentUserEmail.equals(EXCLUSIVE_OWNER_EMAIL, ignoreCase = true)

    init {
        bootstrap()
    }

    fun bootstrap() {
        viewModelScope.launch {
            _bootState.value = BootState.Loading
            val res = repository.ensureUserAccountInitialized()
            res.onSuccess { account ->
                _userAccount.value = account
                _bootState.value = BootState.Ready
                startCoreListeners(account)
            }.onFailure { err ->
                Log.e(VM_TAG, "Bootstrap failed", err)
                _bootState.value = BootState.Error(friendlyFirestoreMessage(err))
            }
        }
    }

    private fun <T> Flow<T>.collectSafe(label: String, onValue: (T) -> Unit) {
        val job = viewModelScope.launch {
            this@collectSafe
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    Log.w(VM_TAG, "Listener error [$label]", firestoreError ?: error)
                }
                .collect { onValue(it) }
        }
        activeJobs.add(job)
    }

    private fun startCoreListeners(initialAccount: UserAccount) {
        repository.observeUserAccount(currentUserId).collectSafe("user") { acc ->
            if (acc != null) {
                _userAccount.value = acc
                if (!privilegedListenersStarted && (acc.parsedRole == AcademyRole.SUPER_ADMIN || acc.parsedRole == AcademyRole.ADMIN || isVerifiedOwner)) {
                    startRoleListeners(acc.parsedRole)
                }
            }
        }
        repository.observePrivateInfo(currentUserId).collectSafe("privateInfo") { _privateInfo.value = it }
        repository.observeMyPaymentRequests(currentUserId).collectSafe("myPayments") { _myPaymentRequests.value = it }
        repository.observePublishedCourses().collectSafe("publishedCourses") { list ->
            if (!effectiveIsSuperAdmin && _userAccount.value?.parsedRole != AcademyRole.ADMIN) {
                _courses.value = list
            }
        }
        repository.observeMyEnrollments(currentUserId).collectSafe("myEnrollments") { _myEnrollments.value = it }
        repository.observeAssignments().collectSafe("assignments") { _assignments.value = it }
        repository.observeMySubmissions(currentUserId).collectSafe("mySubmissions") { _mySubmissions.value = it }
        repository.observeMyPointsLedger(currentUserId).collectSafe("pointsLedger") { _pointsLedger.value = it }
        repository.observeLeaderboard().collectSafe("leaderboard") { _leaderboard.value = it }
        repository.observeLiveSessions().collectSafe("liveSessions") { _liveSessions.value = it }
        repository.observeMyCertificates(currentUserId).collectSafe("myCerts") { _myCertificates.value = it }
        repository.observeCommunityPosts(includeHidden = isVerifiedOwner).collectSafe("community") { _communityPosts.value = it }
        repository.observeMySupportTickets(currentUserId).collectSafe("myTickets") { _mySupportTickets.value = it }
        repository.observeAnnouncements().collectSafe("announcements") { _announcements.value = it }
        repository.observeTodos(currentUserId).collectSafe("todos") { _todos.value = it }
        repository.observeNotifications(currentUserId).collectSafe("notifications") { _notifications.value = it }
        repository.observeLessonProgress(currentUserId).collectSafe("lessonProgress") { _lessonProgress.value = it }
        repository.observeInstructors().collectSafe("instructors") { _instructors.value = it }

        if (isVerifiedOwner || initialAccount.parsedRole == AcademyRole.SUPER_ADMIN) {
            startRoleListeners(AcademyRole.SUPER_ADMIN)
        } else if (initialAccount.parsedRole == AcademyRole.ADMIN) {
            startRoleListeners(AcademyRole.ADMIN)
        }
    }

    private fun startRoleListeners(role: AcademyRole) {
        if (privilegedListenersStarted) return
        privilegedListenersStarted = true
        if (role == AcademyRole.SUPER_ADMIN || isVerifiedOwner) {
            repository.observePlatformOwner().collectSafe("owner") { _platformOwner.value = it }
            repository.observeAllPaymentRequests().collectSafe("allPayments") { _allPaymentRequests.value = it }
            repository.observeAllUsers().collectSafe("allUsers") { _allUsers.value = it }
            repository.observeAllAdmins().collectSafe("allAdmins") { _allAdmins.value = it }
            repository.observeAllCoursesAdmin().collectSafe("allCoursesAdmin") { _courses.value = it }
            repository.observeAllEnrollments().collectSafe("allEnrollments") { _allEnrollments.value = it }
            repository.observeAllSubmissions().collectSafe("allSubmissions") { _allSubmissions.value = it }
            repository.observeAllSupportTickets().collectSafe("allTickets") { _allSupportTickets.value = it }
            repository.observeAuditLogs().collectSafe("auditLogs") { _auditLogs.value = it }
        } else if (role == AcademyRole.ADMIN) {
            var adminUsersStarted = false
            repository.observeAdminRecord(currentUserId).collectSafe("myAdmin") { record ->
                _myAdminRecord.value = record
                if (!adminUsersStarted && record?.active == true && "MANAGE_STUDENTS" in record.permissions) {
                    adminUsersStarted = true
                    repository.observeAllUsers().collectSafe("adminUsers") { _allUsers.value = it }
                }
            }
            repository.observeAllCoursesAdmin().collectSafe("adminCourses") { _courses.value = it }
            repository.observeAllEnrollments().collectSafe("adminEnrollments") { _allEnrollments.value = it }
            repository.observeAllSubmissions().collectSafe("adminSubmissions") { _allSubmissions.value = it }
            repository.observeAllSupportTickets().collectSafe("adminTickets") { _allSupportTickets.value = it }
        }
    }

    fun clearMessages() {
        _statusBanner.value = null
        _errorBanner.value = null
    }

    fun setStudentPreviewMode(enabled: Boolean) {
        if (isVerifiedOwner || _userAccount.value?.parsedRole == AcademyRole.SUPER_ADMIN) {
            _studentPreviewMode.value = enabled
        }
    }

    fun resetAiEvalState() {
        _aiEvalState.value = AiEvalState.Idle
    }

    fun verifySuperAdminPin(pinInput: String): Boolean {
        val storedHash = _platformOwner.value?.securityPinHash.orEmpty()
        return if (storedHash.isBlank()) {
            // If no PIN set yet, accept confirmation word "CONFIRM" or matching owner email prefix
            pinInput.equals("CONFIRM", ignoreCase = true) || pinInput.equals(EXCLUSIVE_OWNER_EMAIL, ignoreCase = true)
        } else {
            sha256Hex(pinInput) == storedHash
        }
    }

    private fun runAction(successMessage: String? = null, block: suspend () -> Result<Unit>) {
        viewModelScope.launch {
            _busy.value = true
            _errorBanner.value = null
            val res = block()
            _busy.value = false
            res.onSuccess {
                if (successMessage != null) _statusBanner.value = successMessage
            }.onFailure { err ->
                _errorBanner.value = friendlyFirestoreMessage(err)
            }
        }
    }

    fun submitPaymentRequest(
        fullName: String,
        mobile: String,
        programName: String,
        amountInr: Long,
        transactionId: String,
        paymentMethod: String
    ) = runAction("Transaction ID submitted. Pending manual verification.") {
        repository.submitPaymentRequest(fullName, mobile, programName, amountInr, transactionId, paymentMethod)
    }

    fun resubmitPaymentInfo(requestId: String, txId: String, mobile: String, method: String) =
        runAction("Updated payment details submitted for verification.") {
            repository.resubmitPaymentInfo(requestId, txId, mobile, method)
        }

    fun verifyPayment(
        req: PaymentRequest,
        newStatus: String,
        assignRole: AcademyRole,
        adminPermissions: List<String>,
        note: String
    ) = runAction("Payment marked as ${newStatus.replace("_", " ")}.") {
        repository.verifyPaymentRequest(req, newStatus, assignRole, adminPermissions, note)
    }

    fun completeOnboarding(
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
    ) = runAction("Profile saved. Welcome to Sahil Akhtar Academy!") {
        repository.completeOnboardingProfile(
            fullName, username, mobile, gender, dob, country, bio, learningGoal, languageCode, privacyAccepted
        )
    }

    fun syncLanguageToProfile(languageCode: String) {
        viewModelScope.launch {
            repository.updateLanguagePreference(languageCode)
        }
    }

    fun updateSuperAdminPin(newPin: String) = runAction("Super Admin security PIN updated.") {
        repository.setSuperAdminPin(newPin)
    }

    fun createCourse(
        title: String,
        category: String,
        description: String,
        instructorName: String,
        priceInr: Long,
        durationHours: Long,
        lessonsCount: Long,
        thumbnailKey: String
    ) = runAction("Course created and published.") {
        repository.saveCourse(title, category, description, instructorName, priceInr, durationHours, lessonsCount, true, thumbnailKey)
    }

    fun toggleCoursePublished(courseId: String, published: Boolean) =
        runAction(if (published) "Course published." else "Course unpublished.") {
            repository.toggleCoursePublished(courseId, published)
        }

    fun enrollStudent(userId: String, course: Course) =
        runAction("Student enrolled with Lifetime Content + 6-Month Mentorship.") {
            repository.enrollStudent(userId, course)
        }

    fun toggleLesson(courseId: String, lessonId: String, completed: Boolean, positionSeconds: Long) {
        if (_studentPreviewMode.value) {
            _statusBanner.value = "Preview Mode: Lesson changes are read-only."
            return
        }
        val enrollment = _myEnrollments.value.firstOrNull { it.courseId == courseId }
        viewModelScope.launch {
            repository.toggleLessonProgress(courseId, lessonId, completed, positionSeconds, enrollment)
        }
    }

    fun createAssignment(courseId: String, courseTitle: String, title: String, instructions: String, rubric: String, maxScore: Long, dueLabel: String) =
        runAction("Assignment created.") {
            repository.createAssignment(courseId, courseTitle, title, instructions, rubric, maxScore, dueLabel)
        }

    fun submitAssignmentWithAi(
        assignment: Assignment,
        contentText: String,
        resourceLink: String,
        attachmentLabel: String
    ) {
        if (_studentPreviewMode.value) {
            _errorBanner.value = "Preview Mode: Submissions are disabled."
            return
        }
        if (contentText.trim().length < 10) {
            _errorBanner.value = "Please enter at least 10 characters describing your solution."
            return
        }
        viewModelScope.launch {
            _aiEvalState.value = AiEvalState.Evaluating
            _errorBanner.value = null
            val aiRes = aiRepository.evaluateSubmission(
                assignmentTitle = assignment.title,
                instructions = assignment.instructions,
                rubric = assignment.rubric,
                maxScore = assignment.maxScore.toInt(),
                submissionText = contentText,
                resourceLink = resourceLink,
                attachmentLabel = attachmentLabel
            )
            val studentName = _userAccount.value?.displayName ?: "Student"
            val resultObj = aiRes.getOrNull()
            val saveRes = repository.createSubmission(
                assignment = assignment,
                studentName = studentName,
                contentText = contentText,
                resourceLink = resourceLink,
                attachmentLabel = attachmentLabel,
                aiResult = resultObj
            )
            saveRes.onSuccess {
                if (resultObj != null) {
                    _aiEvalState.value = AiEvalState.Done(resultObj)
                    _statusBanner.value = "Submission saved with AI preliminary score ${resultObj.preliminaryScore}/${assignment.maxScore}."
                } else {
                    val errMsg = aiRes.exceptionOrNull()?.localizedMessage ?: "AI evaluation unavailable."
                    _aiEvalState.value = AiEvalState.Error(errMsg)
                    _statusBanner.value = "Submission saved for manual mentor review."
                }
            }.onFailure { err ->
                _aiEvalState.value = AiEvalState.Error(friendlyFirestoreMessage(err))
                _errorBanner.value = friendlyFirestoreMessage(err)
            }
        }
    }

    fun requestAppeal(submissionId: String, reason: String) =
        runAction("Appeal submitted for mentor review.") {
            repository.requestSubmissionAppeal(submissionId, reason)
        }

    fun approveSubmission(submission: Submission, finalScore: Long, awardPoints: Long, note: String) =
        runAction("Evaluation approved & verified points awarded.") {
            val target = _allUsers.value.firstOrNull { it.userId == submission.userId }
            repository.approveSubmissionScore(submission, finalScore, awardPoints, note, target)
        }

    fun awardPointsManual(user: UserAccount, points: Long, reason: String) =
        runAction("+$points verified points added to ledger.") {
            repository.awardVerifiedPoints(
                userId = user.userId,
                displayName = user.displayName,
                username = user.username,
                batchName = user.batchName,
                points = points,
                newPerformanceScore = null,
                reason = reason,
                sourceType = "MILESTONE"
            )
        }

    fun setUserSuspended(userId: String, suspended: Boolean) =
        runAction(if (suspended) "Account suspended." else "Account reactivated.") {
            repository.setUserSuspended(userId, suspended)
        }

    fun updateAdminPermissions(adminUid: String, active: Boolean, permissions: List<String>) =
        runAction("Admin permissions updated.") {
            repository.updateAdminRecord(adminUid, active, permissions)
        }

    fun createInstructor(name: String, specialty: String, email: String, commissionPercent: Long, earnings: Long, payouts: Long) =
        runAction("Instructor added.") {
            repository.saveInstructor(name, specialty, email, commissionPercent, earnings, payouts)
        }

    fun createLiveSession(title: String, host: String, category: String, batch: String, schedule: String, note: String) =
        runAction("Live session scheduled.") {
            repository.createLiveSession(title, host, category, batch, schedule, note)
        }

    fun markAttendance(sessionId: String) =
        runAction("Attendance marked for this live session.") {
            repository.markSessionAttendance(sessionId)
        }

    fun issueCertificate(user: UserAccount, courseId: String, courseTitle: String) =
        runAction("Verified certificate issued to ${user.displayName}.") {
            repository.issueCertificate(user.userId, user.displayName, courseId, courseTitle)
        }

    fun createCommunityPost(title: String, body: String, category: String) =
        runAction("Post shared with academy community.") {
            val acc = _userAccount.value
            repository.createCommunityPost(acc?.displayName ?: "Member", acc?.role ?: "STUDENT", title, body, category)
        }

    fun likePost(postId: String) = runAction { repository.likePost(postId) }
    fun reportPost(postId: String) = runAction("Post reported for moderation.") { repository.reportPost(postId) }
    fun moderatePost(postId: String, hidden: Boolean) =
        runAction(if (hidden) "Post hidden." else "Post restored.") {
            repository.moderatePost(postId, hidden, false)
        }

    fun createSupportTicket(subject: String, message: String) =
        runAction("Support request submitted in-app.") {
            repository.createSupportTicket(_userAccount.value?.displayName ?: "Student", subject, message)
        }

    fun replySupportTicket(ticketId: String, reply: String, status: String) =
        runAction("Reply sent.") {
            repository.replySupportTicket(ticketId, reply, status)
        }

    fun createAnnouncement(title: String, body: String, audience: String) =
        runAction("Announcement published.") {
            repository.createAnnouncement(_userAccount.value?.displayName ?: "Sahil Akhtar", title, body, audience)
        }

    fun addTodo(title: String, dueLabel: String) = runAction { repository.addTodo(title, dueLabel) }
    fun toggleTodo(todoId: String, completed: Boolean) = runAction { repository.toggleTodo(todoId, completed) }
    fun deleteTodo(todoId: String) = runAction { repository.deleteTodo(todoId) }
    fun markNotificationRead(notifId: String) = runAction { repository.markNotificationRead(notifId) }

    fun initializeCatalog() = runAction("Starter academy catalog created.") {
        repository.initializeAcademyCatalog()
    }

    override fun onCleared() {
        super.onCleared()
        activeJobs.forEach { it.cancel() }
    }
}
