package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Block
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.core.AppLanguage
import com.example.core.EXCLUSIVE_OWNER_EMAIL
import com.example.core.PreferencesManager
import com.example.core.configureAppCheck
import com.example.core.performSignOut
import com.example.core.stringsFor
import com.example.data.model.AcademyRole
import com.example.data.repository.AcademyRepository
import com.example.data.repository.AiEvaluationRepository
import com.example.ui.AcademyViewModel
import com.example.ui.BootState
import com.example.ui.screens.AdminScreen
import com.example.ui.screens.AuthWelcomeScreen
import com.example.ui.screens.OnboardingScreen
import com.example.ui.screens.PaymentGateScreen
import com.example.ui.screens.StudentDashboardScreen
import com.example.ui.screens.SuperAdminScreen
import com.example.ui.theme.SahilAkhtarAcademyTheme
import com.example.ui.theme.StatusError
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // STEP 1: Configure Firebase App Check with launch intent BEFORE Compose UI, ViewModels, or Firebase ops
        configureAppCheck(this, intent)

        // STEP 2: Enable Edge-to-Edge display
        enableEdgeToEdge()

        setContent {
            SahilAkhtarAcademyTheme {
                AcademyRoot()
            }
        }
    }
}

@Composable
private fun AcademyRoot() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val prefs = remember(context) { PreferencesManager(context.applicationContext) }
    val language by prefs.languageFlow.collectAsStateWithLifecycle(initialValue = AppLanguage.EN)
    val strings = remember(language) { stringsFor(language) }
    val layoutDir = if (language.isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr

    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }
    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth -> currentUser = auth.currentUser }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    CompositionLocalProvider(LocalLayoutDirection provides layoutDir) {
        Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
            val user = currentUser
            if (user == null) {
                AuthWelcomeScreen(
                    language = language,
                    strings = strings,
                    onLanguageChange = { lang -> scope.launch { prefs.setLanguage(lang) } },
                    onAuthSuccess = { currentUser = Firebase.auth.currentUser }
                )
            } else {
                val uid = user.uid
                val email = user.email.orEmpty()
                val isOwner = email.equals(EXCLUSIVE_OWNER_EMAIL, ignoreCase = true) && user.isEmailVerified
                key(uid) {
                    AuthenticatedAcademyHost(
                        uid = uid,
                        email = email,
                        isVerifiedOwner = isOwner,
                        language = language,
                        strings = strings,
                        onLanguageChange = { lang -> scope.launch { prefs.setLanguage(lang) } }
                    )
                }
            }
        }
    }
}

@Composable
private fun AuthenticatedAcademyHost(
    uid: String,
    email: String,
    isVerifiedOwner: Boolean,
    language: AppLanguage,
    strings: com.example.core.AcademyStrings,
    onLanguageChange: (AppLanguage) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val viewModel: AcademyViewModel = viewModel(
        key = uid,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) { "APPLICATION_KEY missing" }
                val databaseId = app.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(databaseId)
                AcademyViewModel(
                    repository = AcademyRepository(db),
                    aiRepository = AiEvaluationRepository(),
                    currentUserId = uid,
                    currentUserEmail = email,
                    isVerifiedOwner = isVerifiedOwner
                )
            }
        }
    )

    val bootState by viewModel.bootState.collectAsStateWithLifecycle()
    val account by viewModel.userAccount.collectAsStateWithLifecycle()
    val privateInfo by viewModel.privateInfo.collectAsStateWithLifecycle()
    val platformOwner by viewModel.platformOwner.collectAsStateWithLifecycle()
    val myAdminRecord by viewModel.myAdminRecord.collectAsStateWithLifecycle()
    val myPayments by viewModel.myPaymentRequests.collectAsStateWithLifecycle()
    val allPayments by viewModel.allPaymentRequests.collectAsStateWithLifecycle()
    val allUsers by viewModel.allUsers.collectAsStateWithLifecycle()
    val allAdmins by viewModel.allAdmins.collectAsStateWithLifecycle()
    val instructors by viewModel.instructors.collectAsStateWithLifecycle()
    val courses by viewModel.courses.collectAsStateWithLifecycle()
    val myEnrollments by viewModel.myEnrollments.collectAsStateWithLifecycle()
    val assignments by viewModel.assignments.collectAsStateWithLifecycle()
    val mySubmissions by viewModel.mySubmissions.collectAsStateWithLifecycle()
    val allSubmissions by viewModel.allSubmissions.collectAsStateWithLifecycle()
    val pointsLedger by viewModel.pointsLedger.collectAsStateWithLifecycle()
    val leaderboard by viewModel.leaderboard.collectAsStateWithLifecycle()
    val liveSessions by viewModel.liveSessions.collectAsStateWithLifecycle()
    val myCertificates by viewModel.myCertificates.collectAsStateWithLifecycle()
    val posts by viewModel.communityPosts.collectAsStateWithLifecycle()
    val myTickets by viewModel.mySupportTickets.collectAsStateWithLifecycle()
    val allTickets by viewModel.allSupportTickets.collectAsStateWithLifecycle()
    val announcements by viewModel.announcements.collectAsStateWithLifecycle()
    val auditLogs by viewModel.auditLogs.collectAsStateWithLifecycle()
    val todos by viewModel.todos.collectAsStateWithLifecycle()
    val notifications by viewModel.notifications.collectAsStateWithLifecycle()
    val lessonProgress by viewModel.lessonProgress.collectAsStateWithLifecycle()
    val studentPreviewMode by viewModel.studentPreviewMode.collectAsStateWithLifecycle()
    val statusBanner by viewModel.statusBanner.collectAsStateWithLifecycle()
    val errorBanner by viewModel.errorBanner.collectAsStateWithLifecycle()
    val busy by viewModel.busy.collectAsStateWithLifecycle()
    val aiEvalState by viewModel.aiEvalState.collectAsStateWithLifecycle()

    val doSignOut: () -> Unit = {
        performSignOut(credentialManager, scope)
    }

    val handleLanguageChange: (AppLanguage) -> Unit = { lang ->
        onLanguageChange(lang)
        viewModel.syncLanguageToProfile(lang.code)
    }

    when (val state = bootState) {
        BootState.Loading -> {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    CircularProgressIndicator()
                    Text("Preparing your secure workspace...", style = MaterialTheme.typography.bodyMedium)
                }
            }
        }
        is BootState.Error -> {
            Box(modifier = Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Unable to load account", style = MaterialTheme.typography.titleLarge, color = StatusError)
                    Text(state.message, style = MaterialTheme.typography.bodyMedium)
                    Button(onClick = { viewModel.bootstrap() }) { Text("Retry") }
                    Button(onClick = doSignOut) { Text("Sign Out") }
                }
            }
        }
        BootState.Ready -> {
            val acc = account
            val role = acc?.parsedRole ?: AcademyRole.UNASSIGNED
            val isSuperAdmin = isVerifiedOwner || role == AcademyRole.SUPER_ADMIN

            when {
                // Suspended account gate
                acc?.suspended == true && !isSuperAdmin -> {
                    Box(modifier = Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Icon(Icons.Default.Block, contentDescription = null, tint = StatusError, modifier = Modifier.size(48.dp))
                            Text("Account Suspended", style = MaterialTheme.typography.headlineMedium, color = StatusError)
                            Text("Your account has been suspended by the Super Admin.", style = MaterialTheme.typography.bodyMedium)
                            Spacer(modifier = Modifier.height(8.dp))
                            Button(onClick = doSignOut) { Text("Sign Out") }
                        }
                    }
                }
                // Exclusive Super Admin — Student Preview Mode
                isSuperAdmin && studentPreviewMode -> {
                    StudentDashboardScreen(
                        account = acc,
                        privateInfo = privateInfo,
                        userEmail = email,
                        courses = courses,
                        enrollments = myEnrollments,
                        lessonProgress = lessonProgress,
                        assignments = assignments,
                        submissions = mySubmissions,
                        pointsLedger = pointsLedger,
                        leaderboard = leaderboard,
                        liveSessions = liveSessions,
                        certificates = myCertificates,
                        posts = posts,
                        tickets = myTickets,
                        announcements = announcements,
                        todos = todos,
                        notifications = notifications,
                        aiEvalState = aiEvalState,
                        language = language,
                        strings = strings,
                        statusBanner = statusBanner,
                        errorBanner = errorBanner,
                        isPreviewMode = true,
                        onExitPreview = { viewModel.setStudentPreviewMode(false) },
                        onDismissBanner = viewModel::clearMessages,
                        onLanguageChange = handleLanguageChange,
                        onToggleLesson = viewModel::toggleLesson,
                        onSubmitAssignment = viewModel::submitAssignmentWithAi,
                        onResetAiState = viewModel::resetAiEvalState,
                        onRequestAppeal = viewModel::requestAppeal,
                        onMarkAttendance = viewModel::markAttendance,
                        onAddTodo = viewModel::addTodo,
                        onToggleTodo = viewModel::toggleTodo,
                        onDeleteTodo = viewModel::deleteTodo,
                        onCreatePost = viewModel::createCommunityPost,
                        onLikePost = viewModel::likePost,
                        onReportPost = viewModel::reportPost,
                        onCreateTicket = viewModel::createSupportTicket,
                        onMarkNotificationRead = viewModel::markNotificationRead,
                        onSignOut = doSignOut
                    )
                }
                // Exclusive Super Admin Dashboard
                isSuperAdmin -> {
                    SuperAdminScreen(
                        ownerEmail = email,
                        platformOwner = platformOwner,
                        paymentRequests = allPayments,
                        users = allUsers,
                        admins = allAdmins,
                        courses = courses,
                        assignments = assignments,
                        submissions = allSubmissions,
                        instructors = instructors,
                        liveSessions = liveSessions,
                        leaderboard = leaderboard,
                        posts = posts,
                        tickets = allTickets,
                        announcements = announcements,
                        auditLogs = auditLogs,
                        language = language,
                        strings = strings,
                        statusBanner = statusBanner,
                        errorBanner = errorBanner,
                        onDismissBanner = viewModel::clearMessages,
                        onLanguageChange = handleLanguageChange,
                        onEnterPreview = { viewModel.setStudentPreviewMode(true) },
                        onVerifyPin = viewModel::verifySuperAdminPin,
                        onUpdatePin = viewModel::updateSuperAdminPin,
                        onInitializeCatalog = viewModel::initializeCatalog,
                        onVerifyPayment = viewModel::verifyPayment,
                        onSetUserSuspended = viewModel::setUserSuspended,
                        onEnrollStudent = viewModel::enrollStudent,
                        onAwardPoints = viewModel::awardPointsManual,
                        onIssueCertificate = viewModel::issueCertificate,
                        onUpdateAdminPerms = viewModel::updateAdminPermissions,
                        onCreateCourse = viewModel::createCourse,
                        onToggleCoursePublished = viewModel::toggleCoursePublished,
                        onCreateAssignment = viewModel::createAssignment,
                        onApproveSubmission = viewModel::approveSubmission,
                        onCreateInstructor = viewModel::createInstructor,
                        onCreateLiveSession = viewModel::createLiveSession,
                        onModeratePost = viewModel::moderatePost,
                        onReplyTicket = viewModel::replySupportTicket,
                        onCreateAnnouncement = viewModel::createAnnouncement,
                        onSignOutConfirmed = doSignOut
                    )
                }
                // Unapproved / Waiting for Payment Verification Gate
                role == AcademyRole.UNASSIGNED -> {
                    PaymentGateScreen(
                        userDisplayName = acc?.displayName.orEmpty(),
                        userEmail = email,
                        existingRequests = myPayments,
                        language = language,
                        strings = strings,
                        busy = busy,
                        statusBanner = statusBanner,
                        errorBanner = errorBanner,
                        onDismissBanner = viewModel::clearMessages,
                        onLanguageChange = handleLanguageChange,
                        onSubmitPayment = viewModel::submitPaymentRequest,
                        onResubmitPayment = viewModel::resubmitPaymentInfo,
                        onSignOut = doSignOut
                    )
                }
                // Mandatory First-Time Profile Setup (Dashboard stays locked until completed)
                acc?.profileCompleted != true -> {
                    OnboardingScreen(
                        roleLabel = role.name,
                        initialName = acc?.displayName.orEmpty(),
                        email = email,
                        language = language,
                        strings = strings,
                        busy = busy,
                        statusBanner = statusBanner,
                        errorBanner = errorBanner,
                        onDismissBanner = viewModel::clearMessages,
                        onLanguageChange = handleLanguageChange,
                        onComplete = viewModel::completeOnboarding
                    )
                }
                // Scoped Admin Dashboard
                role == AcademyRole.ADMIN -> {
                    AdminScreen(
                        account = acc,
                        adminRecord = myAdminRecord,
                        users = allUsers,
                        submissions = allSubmissions,
                        liveSessions = liveSessions,
                        tickets = allTickets,
                        statusBanner = statusBanner,
                        errorBanner = errorBanner,
                        onDismissBanner = viewModel::clearMessages,
                        onApproveSubmission = viewModel::approveSubmission,
                        onCreateLiveSession = viewModel::createLiveSession,
                        onReplyTicket = viewModel::replySupportTicket,
                        onSignOut = doSignOut
                    )
                }
                // Approved Student Dashboard
                else -> {
                    StudentDashboardScreen(
                        account = acc,
                        privateInfo = privateInfo,
                        userEmail = email,
                        courses = courses,
                        enrollments = myEnrollments,
                        lessonProgress = lessonProgress,
                        assignments = assignments,
                        submissions = mySubmissions,
                        pointsLedger = pointsLedger,
                        leaderboard = leaderboard,
                        liveSessions = liveSessions,
                        certificates = myCertificates,
                        posts = posts,
                        tickets = myTickets,
                        announcements = announcements,
                        todos = todos,
                        notifications = notifications,
                        aiEvalState = aiEvalState,
                        language = language,
                        strings = strings,
                        statusBanner = statusBanner,
                        errorBanner = errorBanner,
                        isPreviewMode = false,
                        onExitPreview = {},
                        onDismissBanner = viewModel::clearMessages,
                        onLanguageChange = handleLanguageChange,
                        onToggleLesson = viewModel::toggleLesson,
                        onSubmitAssignment = viewModel::submitAssignmentWithAi,
                        onResetAiState = viewModel::resetAiEvalState,
                        onRequestAppeal = viewModel::requestAppeal,
                        onMarkAttendance = viewModel::markAttendance,
                        onAddTodo = viewModel::addTodo,
                        onToggleTodo = viewModel::toggleTodo,
                        onDeleteTodo = viewModel::deleteTodo,
                        onCreatePost = viewModel::createCommunityPost,
                        onLikePost = viewModel::likePost,
                        onReportPost = viewModel::reportPost,
                        onCreateTicket = viewModel::createSupportTicket,
                        onMarkNotificationRead = viewModel::markNotificationRead,
                        onSignOut = doSignOut
                    )
                }
            }
        }
    }
}
