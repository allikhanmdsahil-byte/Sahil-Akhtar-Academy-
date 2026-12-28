package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Leaderboard
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.core.AcademyStrings
import com.example.core.AppLanguage
import com.example.core.ProtectedContentEffect
import com.example.core.maskEmail
import com.example.data.model.AcademyQuizBank
import com.example.data.model.Announcement
import com.example.data.model.Assignment
import com.example.data.model.Certificate
import com.example.data.model.CommunityPost
import com.example.data.model.Course
import com.example.data.model.Enrollment
import com.example.data.model.LeaderboardEntry
import com.example.data.model.LessonProgress
import com.example.data.model.LiveSession
import com.example.data.model.NotificationItem
import com.example.data.model.PointsLedgerEntry
import com.example.data.model.SampleCurriculumModules
import com.example.data.model.Submission
import com.example.data.model.SupportTicket
import com.example.data.model.TodoItem
import com.example.data.model.UserAccount
import com.example.data.model.UserPrivateInfo
import com.example.ui.AiEvalState
import com.example.ui.components.AcademyArtwork
import com.example.ui.components.BannerNotification
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.MetricCard
import com.example.ui.components.ProgressLabeledBar
import com.example.ui.components.ProtectedLessonPlayerCard
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusPill
import com.example.ui.theme.GoldLight
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.NavyDeep
import com.example.ui.theme.NavyMidnight
import com.example.ui.theme.StatusApproved
import com.example.ui.theme.StatusError
import com.example.ui.theme.StatusPending
import com.example.ui.theme.TealPrimary
import java.text.SimpleDateFormat
import java.util.Locale

private enum class StudentTab { HOME, LEARN, TASKS, RANKS, MORE }

@Composable
fun StudentDashboardScreen(
    account: UserAccount?,
    privateInfo: UserPrivateInfo?,
    userEmail: String,
    courses: List<Course>,
    enrollments: List<Enrollment>,
    lessonProgress: List<LessonProgress>,
    assignments: List<Assignment>,
    submissions: List<Submission>,
    pointsLedger: List<PointsLedgerEntry>,
    leaderboard: List<LeaderboardEntry>,
    liveSessions: List<LiveSession>,
    certificates: List<Certificate>,
    posts: List<CommunityPost>,
    tickets: List<SupportTicket>,
    announcements: List<Announcement>,
    todos: List<TodoItem>,
    notifications: List<NotificationItem>,
    aiEvalState: AiEvalState,
    language: AppLanguage,
    strings: AcademyStrings,
    statusBanner: String?,
    errorBanner: String?,
    isPreviewMode: Boolean,
    onExitPreview: () -> Unit,
    onDismissBanner: () -> Unit,
    onLanguageChange: (AppLanguage) -> Unit,
    onToggleLesson: (courseId: String, lessonId: String, completed: Boolean, posSeconds: Long) -> Unit,
    onSubmitAssignment: (Assignment, String, String, String) -> Unit,
    onResetAiState: () -> Unit,
    onRequestAppeal: (String, String) -> Unit,
    onMarkAttendance: (String) -> Unit,
    onAddTodo: (String, String) -> Unit,
    onToggleTodo: (String, Boolean) -> Unit,
    onDeleteTodo: (String) -> Unit,
    onCreatePost: (String, String, String) -> Unit,
    onLikePost: (String) -> Unit,
    onReportPost: (String) -> Unit,
    onCreateTicket: (String, String) -> Unit,
    onMarkNotificationRead: (String) -> Unit,
    onSignOut: () -> Unit
) {
    var activeTab by remember { mutableStateOf(StudentTab.HOME) }
    val watermarkText = remember(userEmail, account?.userId) {
        "${maskEmail(userEmail)} • ${(account?.userId ?: "SAA").take(6).uppercase()}"
    }

    // Activate FLAG_SECURE on paid learning content & certificates
    ProtectedContentEffect(enabled = activeTab == StudentTab.LEARN || activeTab == StudentTab.RANKS)

    val navItems = listOf(
        Triple(StudentTab.HOME, strings.tabHome, Icons.Default.Home),
        Triple(StudentTab.LEARN, strings.tabLearn, Icons.Default.School),
        Triple(StudentTab.TASKS, strings.tabTasks, Icons.Default.Assignment),
        Triple(StudentTab.RANKS, strings.tabRanks, Icons.Default.Leaderboard),
        Triple(StudentTab.MORE, strings.tabMore, Icons.Default.Menu)
    )

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 840.dp

        Scaffold(
            contentWindowInsets = androidx.compose.foundation.layout.WindowInsets(0, 0, 0, 0),
            bottomBar = {
                if (!useRail) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface,
                        modifier = Modifier.navigationBarsPadding()
                    ) {
                        navItems.forEach { (tab, label, icon) ->
                            NavigationBarItem(
                                selected = activeTab == tab,
                                onClick = { activeTab = tab },
                                icon = { Icon(icon, contentDescription = label) },
                                label = { Text(label, maxLines = 1) },
                                modifier = Modifier.testTag("student_nav_${tab.name.lowercase()}")
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .statusBarsPadding()
            ) {
                if (useRail) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface,
                        modifier = Modifier.fillMaxHeight()
                    ) {
                        Spacer(modifier = Modifier.height(12.dp))
                        navItems.forEach { (tab, label, icon) ->
                            NavigationRailItem(
                                selected = activeTab == tab,
                                onClick = { activeTab = tab },
                                icon = { Icon(icon, contentDescription = label) },
                                label = { Text(label) }
                            )
                        }
                    }
                }

                Column(modifier = Modifier.fillMaxSize()) {
                    if (isPreviewMode) {
                        Surface(color = GoldLight, modifier = Modifier.fillMaxWidth()) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(Icons.Default.Visibility, contentDescription = null, tint = NavyMidnight, modifier = Modifier.size(18.dp))
                                    Text(
                                        strings.previewModeBanner,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = NavyMidnight,
                                        maxLines = 2
                                    )
                                }
                                TextButton(
                                    onClick = onExitPreview,
                                    modifier = Modifier.testTag("exit_preview_button")
                                ) {
                                    Text(strings.exitPreview, color = NavyMidnight, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }

                    BannerNotification(
                        statusMessage = statusBanner,
                        errorMessage = errorBanner,
                        onDismiss = onDismissBanner
                    )

                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        item {
                            when (activeTab) {
                                StudentTab.HOME -> StudentHomeTab(
                                    account = account,
                                    enrollments = enrollments,
                                    assignments = assignments,
                                    liveSessions = liveSessions,
                                    announcements = announcements,
                                    leaderboard = leaderboard,
                                    todos = todos,
                                    strings = strings,
                                    isPreviewMode = isPreviewMode,
                                    onMarkAttendance = onMarkAttendance,
                                    onAddTodo = onAddTodo,
                                    onToggleTodo = onToggleTodo,
                                    onDeleteTodo = onDeleteTodo,
                                    onJumpToLearn = { activeTab = StudentTab.LEARN },
                                    onJumpToTasks = { activeTab = StudentTab.TASKS }
                                )
                                StudentTab.LEARN -> StudentLearnTab(
                                    courses = courses,
                                    enrollments = enrollments,
                                    lessonProgress = lessonProgress,
                                    watermarkText = watermarkText,
                                    isPreviewMode = isPreviewMode,
                                    onToggleLesson = onToggleLesson
                                )
                                StudentTab.TASKS -> StudentTasksTab(
                                    assignments = assignments,
                                    submissions = submissions,
                                    aiEvalState = aiEvalState,
                                    isPreviewMode = isPreviewMode,
                                    onSubmit = onSubmitAssignment,
                                    onResetAiState = onResetAiState,
                                    onRequestAppeal = onRequestAppeal
                                )
                                StudentTab.RANKS -> StudentRanksTab(
                                    account = account,
                                    leaderboard = leaderboard,
                                    pointsLedger = pointsLedger,
                                    certificates = certificates
                                )
                                StudentTab.MORE -> StudentMoreSection(
                                    account = account,
                                    privateInfo = privateInfo,
                                    posts = posts,
                                    tickets = tickets,
                                    notifications = notifications,
                                    language = language,
                                    isPreviewMode = isPreviewMode,
                                    onLanguageChange = onLanguageChange,
                                    onCreatePost = onCreatePost,
                                    onLikePost = onLikePost,
                                    onReportPost = onReportPost,
                                    onCreateTicket = onCreateTicket,
                                    onMarkNotificationRead = onMarkNotificationRead,
                                    onSignOut = onSignOut
                                )
                            }
                        }
                        item { Spacer(modifier = Modifier.height(16.dp)) }
                    }
                }
            }
        }
    }
}

@Composable
private fun StudentHomeTab(
    account: UserAccount?,
    enrollments: List<Enrollment>,
    assignments: List<Assignment>,
    liveSessions: List<LiveSession>,
    announcements: List<Announcement>,
    leaderboard: List<LeaderboardEntry>,
    todos: List<TodoItem>,
    strings: AcademyStrings,
    isPreviewMode: Boolean,
    onMarkAttendance: (String) -> Unit,
    onAddTodo: (String, String) -> Unit,
    onToggleTodo: (String, Boolean) -> Unit,
    onDeleteTodo: (String) -> Unit,
    onJumpToLearn: () -> Unit,
    onJumpToTasks: () -> Unit
) {
    var todoText by remember { mutableStateOf("") }
    val myRankIdx = leaderboard.indexOfFirst { it.userId == account?.userId }
    val rankLabel = if (myRankIdx >= 0) "#${myRankIdx + 1}" else "Unranked"
    val dateFmt = remember { SimpleDateFormat("dd MMM yyyy", Locale.US) }

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        // Editorial Hero Greeting Card
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(Brush.linearGradient(listOf(NavyMidnight, NavyDeep)))
        ) {
            AcademyArtwork(
                resId = R.drawable.img_academy_hero,
                contentDescription = "Academy Banner",
                modifier = Modifier.matchParentSize()
            )
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(Brush.horizontalGradient(listOf(NavyMidnight.copy(alpha = 0.94f), NavyDeep.copy(alpha = 0.65f))))
            )
            Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                StatusPill(label = account?.batchName?.ifBlank { "Batch 2026-A" } ?: "Batch 2026-A", tone = "gold")
                Text(
                    "${strings.welcomeBack}, ${account?.displayName?.ifBlank { "Scholar" } ?: "Scholar"}",
                    style = MaterialTheme.typography.headlineMedium,
                    color = Color.White
                )
                Text(
                    "Keep Learning Progress, Performance Score & Competitive Rank advancing separately every day.",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.82f)
                )
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.padding(top = 6.dp)) {
                    Button(
                        onClick = onJumpToLearn,
                        colors = ButtonDefaults.buttonColors(containerColor = GoldLight, contentColor = NavyMidnight)
                    ) { Text("Resume Learning", fontWeight = FontWeight.Bold) }
                    OutlinedButton(
                        onClick = onJumpToTasks,
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.5f))
                    ) { Text("${assignments.size} Tasks", color = Color.White) }
                }
            }
        }

        // Three SEPARATE Metrics (Progress vs Performance vs Rank)
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            MetricCard(
                title = strings.learningProgress,
                value = "${account?.learningProgress ?: 0}%",
                subtitle = "Lessons completed",
                icon = Icons.Default.PlayCircle,
                accent = TealPrimary,
                modifier = Modifier.weight(1f)
            )
            MetricCard(
                title = strings.performanceScore,
                value = "${account?.performanceScore ?: 0}",
                subtitle = "Skill mastery score",
                icon = Icons.Default.AutoAwesome,
                accent = GoldPrimary,
                modifier = Modifier.weight(1f)
            )
            MetricCard(
                title = strings.competitiveRank,
                value = rankLabel,
                subtitle = "${account?.totalPoints ?: 0} verified pts",
                icon = Icons.Default.EmojiEvents,
                accent = NavyDeep,
                modifier = Modifier.weight(1f)
            )
        }

        // Mentorship vs Lifetime Content Entitlement Banner
        Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f))
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Program Entitlements", style = MaterialTheme.typography.titleMedium)
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(strings.lifetimeAccess, style = MaterialTheme.typography.bodySmall)
                    StatusPill(label = "ACTIVE FOREVER", tone = "approved")
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    val endDate = account?.mentorshipEndsAt?.toDate()?.let { dateFmt.format(it) } ?: "6 months from start"
                    Text("${strings.mentorshipSixMonths}\nEnds: $endDate", style = MaterialTheme.typography.bodySmall)
                    StatusPill(label = "SEPARATE", tone = "info")
                }
                Text(
                    "When 6-month mentorship ends, lifetime access to purchased course content stays permanently active.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Streak & Productivity Heatmap
        Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f))
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Default.LocalFireDepartment, contentDescription = null, tint = GoldPrimary)
                        Text("Learning Streak: ${account?.streakDays ?: 1} day(s)", style = MaterialTheme.typography.titleMedium)
                    }
                    Icon(Icons.Default.CalendarToday, contentDescription = null, tint = TealPrimary, modifier = Modifier.size(18.dp))
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun").forEachIndexed { idx, day ->
                        val active = idx <= ((account?.streakDays ?: 1).toInt().coerceAtMost(7) - 1)
                        Surface(
                            color = if (active) TealPrimary else MaterialTheme.colorScheme.surfaceVariant,
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.weight(1f).height(34.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(day, style = MaterialTheme.typography.labelSmall, color = if (active) Color.White else MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }
        }

        // Daily To-Do
        SectionHeader("Daily To-Do", "Track focused learning actions for today.")
        if (!isPreviewMode) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                    value = todoText,
                    onValueChange = { todoText = it },
                    label = { Text("Add a study task...") },
                    singleLine = true,
                    modifier = Modifier.weight(1f).testTag("todo_input")
                )
                IconButton(
                    onClick = {
                        if (todoText.isNotBlank()) {
                            onAddTodo(todoText, "Today")
                            todoText = ""
                        }
                    },
                    modifier = Modifier.testTag("todo_add_button")
                ) {
                    Surface(color = GoldLight, shape = CircleShape, modifier = Modifier.size(40.dp)) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Default.Add, contentDescription = "Add task", tint = NavyMidnight)
                        }
                    }
                }
            }
        }
        todos.take(5).forEach { todo ->
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f))
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(
                        checked = todo.completed,
                        onCheckedChange = { if (!isPreviewMode) onToggleTodo(todo.id, it) }
                    )
                    Text(todo.title, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                    if (!isPreviewMode) {
                        IconButton(onClick = { onDeleteTodo(todo.id) }) {
                            Icon(Icons.Default.Delete, contentDescription = "Delete task", tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }
        }

        // Upcoming Live Sessions
        SectionHeader("Upcoming Live Sessions", "Scheduled mentorship classes & Q&A.")
        if (liveSessions.isEmpty()) {
            EmptyStateCard(
                icon = Icons.Default.CalendarToday,
                title = "No live sessions scheduled",
                description = "Upcoming academy sessions will appear here."
            )
        } else {
            liveSessions.forEach { session ->
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(session.title, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                            StatusPill(label = session.status, tone = if (session.status == "LIVE") "approved" else "info")
                        }
                        Text("${session.scheduleLabel} • Host: ${session.hostName}", style = MaterialTheme.typography.bodySmall, color = TealPrimary)
                        Text(session.meetingNote, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text("${session.attendeeCount} attending", style = MaterialTheme.typography.labelSmall)
                            TextButton(onClick = { if (!isPreviewMode) onMarkAttendance(session.id) }) {
                                Text("Mark Attendance")
                            }
                        }
                    }
                }
            }
        }

        // Recent Announcements
        SectionHeader("Recent Announcements")
        announcements.take(3).forEach { ann ->
            Surface(
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(ann.title, style = MaterialTheme.typography.titleMedium, color = GoldLight)
                    Text(ann.body, style = MaterialTheme.typography.bodySmall)
                    Text("— ${ann.authorName} (${ann.audience})", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }

        if (enrollments.isNotEmpty()) {
            SectionHeader("My Enrolled Courses")
            enrollments.forEach { enr ->
                Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(enr.courseTitle, style = MaterialTheme.typography.titleMedium)
                        ProgressLabeledBar(
                            label = "${enr.completedLessons}/${enr.totalLessons} lessons",
                            percent = enr.progressPercent.toInt(),
                            color = TealPrimary
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun StudentLearnTab(
    courses: List<Course>,
    enrollments: List<Enrollment>,
    lessonProgress: List<LessonProgress>,
    watermarkText: String,
    isPreviewMode: Boolean,
    onToggleLesson: (courseId: String, lessonId: String, completed: Boolean, posSeconds: Long) -> Unit
) {
    var selectedCourseId by remember { mutableStateOf(courses.firstOrNull()?.id.orEmpty()) }
    var activeLessonTitle by remember { mutableStateOf("1.1 Platform Design & Scalability Principles") }
    var activeLessonId by remember { mutableStateOf("m1_l1") }
    var activeLessonDuration by remember { mutableLongStateOf(720L) }
    var currentPos by remember { mutableLongStateOf(120L) }
    var isPlaying by remember { mutableStateOf(false) }

    // Quiz state
    var showQuiz by remember { mutableStateOf(false) }
    val selectedAnswers = remember { mutableStateMapOf<String, Int>() }
    var quizSubmitted by remember { mutableStateOf(false) }

    val activeCourse = courses.firstOrNull { it.id == selectedCourseId } ?: courses.firstOrNull()
    val enrollmentMap = remember(enrollments) { enrollments.associateBy { it.courseId } }

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        SectionHeader(
            title = "Learning Management System",
            subtitle = "Paid video content protected with FLAG_SECURE & student watermark."
        )

        if (courses.isEmpty()) {
            EmptyStateCard(
                icon = Icons.Default.School,
                title = "Course catalog is being prepared",
                description = "Courses published by the Super Admin will appear here immediately."
            )
        } else {
            // Course Selector Cards
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                courses.forEach { course ->
                    val isUnlocked = isPreviewMode || enrollmentMap.containsKey(course.id)
                    Card(
                        modifier = Modifier
                            .width(240.dp)
                            .clickable { selectedCourseId = course.id },
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(
                            if (activeCourse?.id == course.id) 2.dp else 1.dp,
                            if (activeCourse?.id == course.id) GoldLight else MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
                        )
                    ) {
                        Column {
                            AcademyArtwork(
                                resId = if (course.thumbnailKey == "growth") R.drawable.img_course_growth else R.drawable.img_course_engineering,
                                contentDescription = course.title,
                                modifier = Modifier.fillMaxWidth().aspectRatio(4f / 3f)
                            )
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text(course.category, style = MaterialTheme.typography.labelSmall, color = TealPrimary)
                                    StatusPill(label = if (isUnlocked) "UNLOCKED" else "LOCKED", tone = if (isUnlocked) "approved" else "pending")
                                }
                                Text(course.title, style = MaterialTheme.typography.titleMedium, maxLines = 2, overflow = TextOverflow.Ellipsis)
                                Text("${course.durationHours} hrs • ${course.lessonsCount} lessons • ₹${course.priceInr}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }

            // Protected Video Player for active course
            if (activeCourse != null) {
                ProtectedLessonPlayerCard(
                    lessonTitle = "${activeCourse.title} — $activeLessonTitle",
                    watermarkText = watermarkText,
                    durationSeconds = activeLessonDuration,
                    initialPositionSeconds = currentPos,
                    isPlaying = isPlaying,
                    onTogglePlay = { isPlaying = !isPlaying },
                    onSeek = { pos ->
                        currentPos = pos
                        val existing = lessonProgress.firstOrNull { it.courseId == activeCourse.id && it.lessonId == activeLessonId }
                        onToggleLesson(activeCourse.id, activeLessonId, existing?.completed ?: false, pos)
                    }
                )

                // Curriculum Modules
                SectionHeader("Course Modules & Lessons", activeCourse.instructorName)
                SampleCurriculumModules.forEachIndexed { mIdx, (moduleTitle, lessons) ->
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(moduleTitle, style = MaterialTheme.typography.titleMedium, color = GoldLight)
                            lessons.forEachIndexed { lIdx, (lessonTitle, dur) ->
                                val lessonId = "m${mIdx + 1}_l${lIdx + 1}"
                                val prog = lessonProgress.firstOrNull { it.courseId == activeCourse.id && it.lessonId == lessonId }
                                val done = prog?.completed == true
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            activeLessonId = lessonId
                                            activeLessonTitle = lessonTitle
                                            activeLessonDuration = dur
                                            currentPos = prog?.positionSeconds ?: 0L
                                        }
                                        .padding(vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    IconButton(
                                        onClick = { onToggleLesson(activeCourse.id, lessonId, !done, currentPos) }
                                    ) {
                                        Icon(
                                            if (done) Icons.Default.CheckCircle else Icons.Outlined.CheckCircle,
                                            contentDescription = "Mark complete",
                                            tint = if (done) StatusApproved else MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(lessonTitle, style = MaterialTheme.typography.bodyMedium)
                                        Text("${dur / 60} min", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                    Icon(Icons.Default.PlayCircle, contentDescription = "Play", tint = TealPrimary)
                                }
                            }
                        }
                    }
                }
            }
        }

        // Timed MCQ Quiz Module
        SectionHeader("Knowledge Check Quiz", "Objective MCQ assessment with automatic scoring.")
        OutlinedButton(
            onClick = { showQuiz = !showQuiz; quizSubmitted = false },
            modifier = Modifier.fillMaxWidth().height(48.dp)
        ) {
            Icon(Icons.Default.Quiz, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text(if (showQuiz) "Hide MCQ Quiz" else "Start Academy Mastery Quiz")
        }

        if (showQuiz) {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    AcademyQuizBank.forEachIndexed { idx, q ->
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text("${idx + 1}. ${q.prompt}", style = MaterialTheme.typography.titleMedium)
                            q.options.forEachIndexed { oIdx, opt ->
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.fillMaxWidth().clickable {
                                        if (!quizSubmitted) selectedAnswers[q.id] = oIdx
                                    }
                                ) {
                                    RadioButton(
                                        selected = selectedAnswers[q.id] == oIdx,
                                        onClick = { if (!quizSubmitted) selectedAnswers[q.id] = oIdx }
                                    )
                                    Text(opt, style = MaterialTheme.typography.bodySmall)
                                }
                            }
                        }
                    }
                    if (!quizSubmitted) {
                        Button(
                            onClick = { quizSubmitted = true },
                            colors = ButtonDefaults.buttonColors(containerColor = GoldLight, contentColor = NavyMidnight),
                            modifier = Modifier.fillMaxWidth()
                        ) { Text("Submit Quiz") }
                    } else {
                        val correct = AcademyQuizBank.count { selectedAnswers[it.id] == it.correctIndex }
                        Surface(
                            color = TealPrimary.copy(alpha = 0.12f),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                "Objective Score: $correct / ${AcademyQuizBank.size} correct. Verified points are awarded only via Super Admin review.",
                                style = MaterialTheme.typography.titleMedium,
                                color = TealPrimary,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StudentTasksTab(
    assignments: List<Assignment>,
    submissions: List<Submission>,
    aiEvalState: AiEvalState,
    isPreviewMode: Boolean,
    onSubmit: (Assignment, String, String, String) -> Unit,
    onResetAiState: () -> Unit,
    onRequestAppeal: (String, String) -> Unit
) {
    var selectedAssignmentId by remember(assignments) { mutableStateOf(assignments.firstOrNull()?.id.orEmpty()) }
    var contentText by remember { mutableStateOf("") }
    var resourceLink by remember { mutableStateOf("") }
    var attachmentLabel by remember { mutableStateOf("") }
    var appealText by remember { mutableStateOf("") }

    val selected = assignments.firstOrNull { it.id == selectedAssignmentId } ?: assignments.firstOrNull()

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        SectionHeader(
            title = "Assignments & AI Evaluation",
            subtitle = "Submission → AI Rubric Evaluation → Preliminary Score → Mentor Review → Final Score."
        )

        if (assignments.isEmpty()) {
            EmptyStateCard(
                icon = Icons.Default.Assignment,
                title = "No assignments posted yet",
                description = "Assignments published by instructors will appear here."
            )
        } else {
            Row(modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                assignments.forEach { a ->
                    FilterChip(
                        selected = selected?.id == a.id,
                        onClick = { selectedAssignmentId = a.id; onResetAiState() },
                        label = { Text(a.title, maxLines = 1) }
                    )
                }
            }

            if (selected != null) {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(selected.title, style = MaterialTheme.typography.titleLarge, modifier = Modifier.weight(1f))
                            StatusPill(label = selected.dueDateLabel, tone = "pending")
                        }
                        Text(selected.instructions, style = MaterialTheme.typography.bodyMedium)
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Text("Evaluation Rubric (Max ${selected.maxScore} pts)", style = MaterialTheme.typography.labelSmall, color = GoldLight)
                                Text(selected.rubric, style = MaterialTheme.typography.bodySmall)
                            }
                        }

                        if (!isPreviewMode) {
                            OutlinedTextField(
                                value = contentText,
                                onValueChange = { contentText = it },
                                label = { Text("Your Submission / Solution *") },
                                minLines = 4,
                                modifier = Modifier.fillMaxWidth().testTag("assignment_solution_input")
                            )
                            OutlinedTextField(
                                value = resourceLink,
                                onValueChange = { resourceLink = it },
                                label = { Text("Project Link (optional, reviewed by mentor)") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = attachmentLabel,
                                onValueChange = { attachmentLabel = it },
                                label = { Text("File / Document Reference (optional)") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Button(
                                onClick = {
                                    onSubmit(selected, contentText, resourceLink, attachmentLabel)
                                    contentText = ""
                                    resourceLink = ""
                                    attachmentLabel = ""
                                },
                                enabled = aiEvalState !is AiEvalState.Evaluating,
                                colors = ButtonDefaults.buttonColors(containerColor = GoldLight, contentColor = NavyMidnight),
                                modifier = Modifier.fillMaxWidth().height(50.dp).testTag("submit_assignment_ai_button")
                            ) {
                                if (aiEvalState is AiEvalState.Evaluating) {
                                    CircularProgressIndicator(color = NavyMidnight, strokeWidth = 2.dp, modifier = Modifier.size(20.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Evaluating with Gemini AI...")
                                } else {
                                    Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = NavyMidnight)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Submit & Run AI Evaluation", fontWeight = FontWeight.Bold)
                                }
                            }
                        }

                        when (aiEvalState) {
                            is AiEvalState.Done -> {
                                Surface(color = TealPrimary.copy(alpha = 0.1f), shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
                                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Text("Preliminary AI Score: ${aiEvalState.result.preliminaryScore} / ${selected.maxScore}", style = MaterialTheme.typography.titleMedium, color = TealPrimary)
                                        Text("Strengths: ${aiEvalState.result.strengths}", style = MaterialTheme.typography.bodySmall)
                                        Text("Gaps: ${aiEvalState.result.weaknesses}", style = MaterialTheme.typography.bodySmall)
                                        Text("Suggestions: ${aiEvalState.result.suggestions}", style = MaterialTheme.typography.bodySmall)
                                        Text("Limitations: ${aiEvalState.result.limitations}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                }
                            }
                            is AiEvalState.Error -> {
                                Text("AI Evaluation Error: ${aiEvalState.message}", style = MaterialTheme.typography.bodySmall, color = StatusError)
                            }
                            else -> Unit
                        }
                    }
                }
            }
        }

        SectionHeader("Submission History", "Mentor-approved scores unlock verified points.")
        submissions.forEach { sub ->
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(sub.assignmentTitle, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                        StatusPill(label = sub.status, tone = sub.status.lowercase())
                    }
                    Text("AI Preliminary: ${sub.aiScore} • Final Approved: ${sub.finalScore}", style = MaterialTheme.typography.labelSmall, color = TealPrimary)
                    if (sub.aiStrengths.isNotBlank()) Text("AI Strengths: ${sub.aiStrengths}", style = MaterialTheme.typography.bodySmall)
                    if (sub.reviewerNote.isNotBlank()) Text("Mentor Note: ${sub.reviewerNote}", style = MaterialTheme.typography.bodySmall, color = GoldLight, fontWeight = FontWeight.Medium)
                    if (!isPreviewMode && sub.status == "AI_EVALUATED") {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                            OutlinedTextField(
                                value = appealText,
                                onValueChange = { appealText = it },
                                label = { Text("Request re-evaluation reason") },
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                            TextButton(onClick = {
                                if (appealText.isNotBlank()) {
                                    onRequestAppeal(sub.id, appealText)
                                    appealText = ""
                                }
                            }) { Text("Appeal") }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StudentRanksTab(
    account: UserAccount?,
    leaderboard: List<LeaderboardEntry>,
    pointsLedger: List<PointsLedgerEntry>,
    certificates: List<Certificate>
) {
    var boardScope by remember { mutableStateOf("Global") }
    val sorted = remember(leaderboard, boardScope) {
        when (boardScope) {
            "Weekly" -> leaderboard.sortedByDescending { it.weeklyPoints }
            "Monthly" -> leaderboard.sortedByDescending { it.monthlyPoints }
            "Performance" -> leaderboard.sortedByDescending { it.performanceScore }
            else -> leaderboard.sortedByDescending { it.totalPoints }
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        SectionHeader("Verified Rankings & Leaderboard", "PII-free competitive standings backed by the verified points ledger.")
        Row(modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("Global", "Weekly", "Monthly", "Performance").forEach { s ->
                FilterChip(selected = boardScope == s, onClick = { boardScope = s }, label = { Text(s) })
            }
        }

        if (sorted.isEmpty()) {
            EmptyStateCard(
                icon = Icons.Default.Leaderboard,
                title = "No verified points awarded yet",
                description = "Rankings populate automatically once mentors approve assignments and milestones."
            )
        } else {
            sorted.forEachIndexed { idx, entry ->
                val isMe = entry.userId == account?.userId
                Surface(
                    color = if (isMe) GoldLight.copy(alpha = 0.22f) else MaterialTheme.colorScheme.surface,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, if (isMe) GoldPrimary else MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Surface(
                            color = when (idx) {
                                0 -> GoldPrimary
                                1 -> Color(0xFF94A3B8)
                                2 -> Color(0xFFB45309)
                                else -> MaterialTheme.colorScheme.surfaceVariant
                            },
                            shape = CircleShape,
                            modifier = Modifier.size(38.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    "#${idx + 1}",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = if (idx < 3) Color.White else MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(entry.displayName, style = MaterialTheme.typography.titleMedium)
                            Text("${entry.batchName} • Perf: ${entry.performanceScore}/100", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Text(
                            "${when (boardScope) {
                                "Weekly" -> entry.weeklyPoints
                                "Monthly" -> entry.monthlyPoints
                                "Performance" -> entry.performanceScore
                                else -> entry.totalPoints
                            }} ${if (boardScope == "Performance") "score" else "pts"}",
                            style = MaterialTheme.typography.labelLarge,
                            color = GoldLight,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        SectionHeader("Verified Points Ledger", "Immutable audit trail of awarded points.")
        pointsLedger.take(8).forEach { entry ->
            Row(
                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(entry.reason, style = MaterialTheme.typography.bodyMedium)
                    Text(entry.sourceType, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Text("+${entry.points} pts", style = MaterialTheme.typography.labelLarge, color = StatusApproved)
            }
        }

        SectionHeader("Verified Certificates", "Issued only after Super Admin verification.")
        if (certificates.isEmpty()) {
            EmptyStateCard(
                icon = Icons.Default.WorkspacePremium,
                title = "No certificates yet",
                description = "Complete courses and assignments to earn verified certificates."
            )
        } else {
            certificates.forEach { cert ->
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = NavyDeep),
                    border = BorderStroke(1.dp, GoldLight.copy(alpha = 0.35f))
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        AcademyArtwork(
                            resId = R.drawable.img_certificate_seal,
                            contentDescription = "Certificate Seal",
                            modifier = Modifier.size(64.dp).clip(CircleShape)
                        )
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text(cert.courseTitle, style = MaterialTheme.typography.titleMedium, color = Color.White)
                            Text("Awarded to ${cert.studentName}", style = MaterialTheme.typography.bodySmall, color = GoldLight)
                            Text("ID: ${cert.certificateCode} • ${cert.issueDateLabel}", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.78f))
                            StatusPill(label = if (cert.revoked) "REVOKED" else "VERIFIED", tone = if (cert.revoked) "revoked" else "approved")
                        }
                    }
                }
            }
        }
    }
}
