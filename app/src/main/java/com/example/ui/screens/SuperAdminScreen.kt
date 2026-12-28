package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.core.AcademyStrings
import com.example.core.AppLanguage
import com.example.core.ProtectedContentEffect
import com.example.data.model.AcademyRole
import com.example.data.model.AdminPermission
import com.example.data.model.AdminRecord
import com.example.data.model.Announcement
import com.example.data.model.Assignment
import com.example.data.model.AuditLog
import com.example.data.model.CommunityPost
import com.example.data.model.Course
import com.example.data.model.InstructorRecord
import com.example.data.model.LeaderboardEntry
import com.example.data.model.LiveSession
import com.example.data.model.PaymentRequest
import com.example.data.model.PlatformOwner
import com.example.data.model.Submission
import com.example.data.model.SupportTicket
import com.example.data.model.UserAccount
import com.example.ui.components.BannerNotification
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.LanguageSelectorRow
import com.example.ui.components.MetricCard
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusPill
import com.example.ui.components.SuperAdminReAuthDialog
import com.example.ui.theme.GoldLight
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.NavyDeep
import com.example.ui.theme.NavyMidnight
import com.example.ui.theme.StatusApproved
import com.example.ui.theme.StatusError
import com.example.ui.theme.StatusPending
import com.example.ui.theme.TealPrimary

private enum class SuperAdminSection(val label: String) {
    PAYMENTS("Payments"),
    STUDENTS("Students"),
    ADMINS("Admins"),
    COURSES("Courses"),
    EVALUATIONS("Evaluations"),
    INSTRUCTORS("Instructors"),
    SESSIONS("Sessions"),
    RANKINGS("Rankings"),
    COMMUNITY("Community"),
    SECURITY("Security")
}

@Composable
fun SuperAdminScreen(
    ownerEmail: String,
    platformOwner: PlatformOwner?,
    paymentRequests: List<PaymentRequest>,
    users: List<UserAccount>,
    admins: List<AdminRecord>,
    courses: List<Course>,
    assignments: List<Assignment>,
    submissions: List<Submission>,
    instructors: List<InstructorRecord>,
    liveSessions: List<LiveSession>,
    leaderboard: List<LeaderboardEntry>,
    posts: List<CommunityPost>,
    tickets: List<SupportTicket>,
    announcements: List<Announcement>,
    auditLogs: List<AuditLog>,
    language: AppLanguage,
    strings: AcademyStrings,
    statusBanner: String?,
    errorBanner: String?,
    onDismissBanner: () -> Unit,
    onLanguageChange: (AppLanguage) -> Unit,
    onEnterPreview: () -> Unit,
    onVerifyPin: (String) -> Boolean,
    onUpdatePin: (String) -> Unit,
    onInitializeCatalog: () -> Unit,
    onVerifyPayment: (PaymentRequest, String, AcademyRole, List<String>, String) -> Unit,
    onSetUserSuspended: (String, Boolean) -> Unit,
    onEnrollStudent: (String, Course) -> Unit,
    onAwardPoints: (UserAccount, Long, String) -> Unit,
    onIssueCertificate: (UserAccount, String, String) -> Unit,
    onUpdateAdminPerms: (String, Boolean, List<String>) -> Unit,
    onCreateCourse: (String, String, String, String, Long, Long, Long, String) -> Unit,
    onToggleCoursePublished: (String, Boolean) -> Unit,
    onCreateAssignment: (String, String, String, String, String, Long, String) -> Unit,
    onApproveSubmission: (Submission, Long, Long, String) -> Unit,
    onCreateInstructor: (String, String, String, Long, Long, Long) -> Unit,
    onCreateLiveSession: (String, String, String, String, String, String) -> Unit,
    onModeratePost: (String, Boolean) -> Unit,
    onReplyTicket: (String, String, String) -> Unit,
    onCreateAnnouncement: (String, String, String) -> Unit,
    onSignOutConfirmed: () -> Unit
) {
    // Protect Super Admin screens with FLAG_SECURE
    ProtectedContentEffect(enabled = true)

    var section by remember { mutableStateOf(SuperAdminSection.PAYMENTS) }
    var pendingReAuthAction by remember { mutableStateOf<Pair<String, () -> Unit>?>(null) }
    var reAuthError by remember { mutableStateOf<String?>(null) }
    val hasPinSet = !platformOwner?.securityPinHash.isNullOrBlank()

    fun requireReAuth(description: String, action: () -> Unit) {
        reAuthError = null
        pendingReAuthAction = description to action
    }

    val pendingPaymentsCount = paymentRequests.count { it.status == "SUBMITTED" || it.status == "UNDER_VERIFICATION" }
    val activeStudentsCount = users.count { it.parsedRole == AcademyRole.STUDENT && !it.suspended }
    val totalVerifiedRevenue = paymentRequests.filter { it.status == "APPROVED" }.sumOf { it.amountInr }

    Scaffold(
        contentWindowInsets = androidx.compose.foundation.layout.WindowInsets(0, 0, 0, 0)
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            // Executive Super Admin Header
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Brush.horizontalGradient(listOf(NavyMidnight, NavyDeep)))
                    .padding(horizontal = 16.dp, vertical = 14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(Icons.Default.Shield, contentDescription = null, tint = GoldLight, modifier = Modifier.size(18.dp))
                            Text(strings.superAdminBadge.uppercase(), style = MaterialTheme.typography.labelSmall, color = GoldLight)
                        }
                        Text("Super Admin Command Center", style = MaterialTheme.typography.titleLarge, color = Color.White)
                        Text(ownerEmail, style = MaterialTheme.typography.bodySmall, color = Color.White.copy(alpha = 0.72f))
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = onEnterPreview,
                            modifier = Modifier.testTag("enter_student_preview_button")
                        ) {
                            Icon(Icons.Default.Visibility, contentDescription = "Preview Student UI", tint = GoldLight)
                        }
                        IconButton(
                            onClick = {
                                requireReAuth("Re-authenticate before logging out of the exclusive Super Admin session.") {
                                    onSignOutConfirmed()
                                }
                            },
                            modifier = Modifier.testTag("super_admin_logout_button")
                        ) {
                            Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = "Secure Logout", tint = Color.White)
                        }
                    }
                }
            }

            // Section Chip Navigation
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surface)
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SuperAdminSection.entries.forEach { s ->
                    val label = if (s == SuperAdminSection.PAYMENTS && pendingPaymentsCount > 0) {
                        "${s.label} ($pendingPaymentsCount)"
                    } else s.label
                    FilterChip(
                        selected = section == s,
                        onClick = { section = s },
                        label = { Text(label) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = GoldLight.copy(alpha = 0.2f),
                            selectedLabelColor = GoldLight
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = section == s,
                            selectedBorderColor = GoldLight.copy(alpha = 0.6f)
                        ),
                        modifier = Modifier.testTag("admin_tab_${s.name.lowercase()}")
                    )
                }
            }

            BannerNotification(statusMessage = statusBanner, errorMessage = errorBanner, onDismiss = onDismissBanner)

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Quick KPI Summary Row
                item {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        MetricCard("Pending", "$pendingPaymentsCount", "Payment reviews", Icons.Default.Payments, StatusPending, Modifier.weight(1f))
                        MetricCard("Students", "$activeStudentsCount", "Active accounts", Icons.Default.Groups, TealPrimary, Modifier.weight(1f))
                        MetricCard("Revenue", "₹$totalVerifiedRevenue", "Verified total", Icons.Default.Analytics, GoldPrimary, Modifier.weight(1f))
                    }
                }

                item {
                    when (section) {
                        SuperAdminSection.PAYMENTS -> PaymentsVerificationSection(
                            requests = paymentRequests,
                            onVerify = { req, status, role, perms, note ->
                                requireReAuth("Confirm manual bank verification for TX ${req.normalizedTxId} → $status ($role).") {
                                    onVerifyPayment(req, status, role, perms, note)
                                }
                            }
                        )
                        SuperAdminSection.STUDENTS -> StudentsManagementSection(
                            users = users.filter { it.parsedRole != AcademyRole.SUPER_ADMIN },
                            courses = courses,
                            onToggleSuspend = { u ->
                                requireReAuth("${if (u.suspended) "Reactivate" else "Suspend"} ${u.displayName}'s account?") {
                                    onSetUserSuspended(u.userId, !u.suspended)
                                }
                            },
                            onEnroll = onEnrollStudent,
                            onAwardPoints = onAwardPoints,
                            onIssueCert = onIssueCertificate
                        )
                        SuperAdminSection.ADMINS -> AdminsManagementSection(
                            admins = admins,
                            onUpdate = { adm, active, perms ->
                                requireReAuth("Update Admin permissions for ${adm.displayName}?") {
                                    onUpdateAdminPerms(adm.adminUid, active, perms)
                                }
                            }
                        )
                        SuperAdminSection.COURSES -> CoursesAdminSection(
                            courses = courses,
                            assignments = assignments,
                            onInitializeCatalog = onInitializeCatalog,
                            onCreateCourse = onCreateCourse,
                            onTogglePublish = onToggleCoursePublished,
                            onCreateAssignment = onCreateAssignment
                        )
                        SuperAdminSection.EVALUATIONS -> EvaluationsAdminSection(
                            submissions = submissions,
                            onApprove = onApproveSubmission
                        )
                        SuperAdminSection.INSTRUCTORS -> InstructorsFinanceSection(
                            instructors = instructors,
                            onCreate = onCreateInstructor
                        )
                        SuperAdminSection.SESSIONS -> LiveSessionsAdminSection(
                            sessions = liveSessions,
                            onCreate = onCreateLiveSession
                        )
                        SuperAdminSection.RANKINGS -> RankingsAnalyticsSection(
                            leaderboard = leaderboard,
                            users = users,
                            paymentRequests = paymentRequests
                        )
                        SuperAdminSection.COMMUNITY -> CommunitySupportAdminSection(
                            posts = posts,
                            tickets = tickets,
                            announcements = announcements,
                            onModerate = onModeratePost,
                            onReply = onReplyTicket,
                            onAnnounce = onCreateAnnouncement
                        )
                        SuperAdminSection.SECURITY -> SecuritySettingsSection(
                            ownerEmail = ownerEmail,
                            hasPinSet = hasPinSet,
                            auditLogs = auditLogs,
                            language = language,
                            onLanguageChange = onLanguageChange,
                            onEnterPreview = onEnterPreview,
                            onSetPin = { newPin ->
                                requireReAuth("Authorize updating the exclusive Super Admin security PIN.") {
                                    onUpdatePin(newPin)
                                }
                            }
                        )
                    }
                }
                item { Spacer(modifier = Modifier.height(16.dp)) }
            }
        }
    }

    pendingReAuthAction?.let { (desc, action) ->
        SuperAdminReAuthDialog(
            title = "Super Admin Re-Authentication",
            description = desc,
            hasPinSet = hasPinSet,
            errorText = reAuthError,
            onConfirm = { input ->
                if (onVerifyPin(input)) {
                    pendingReAuthAction = null
                    reAuthError = null
                    action()
                } else {
                    reAuthError = "Verification failed. Please check your PIN or confirmation."
                }
            },
            onDismiss = { pendingReAuthAction = null; reAuthError = null }
        )
    }
}

@Composable
private fun PaymentsVerificationSection(
    requests: List<PaymentRequest>,
    onVerify: (PaymentRequest, String, AcademyRole, List<String>, String) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        SectionHeader("Manual Payment Verification Queue", "Cross-check each Transaction ID against bank records before approving.")
        if (requests.isEmpty()) {
            EmptyStateCard(
                icon = Icons.Default.ReceiptLong,
                title = "No payment requests",
                description = "New student Transaction ID submissions will appear here immediately."
            )
        } else {
            requests.forEach { req ->
                var note by remember(req.id) { mutableStateOf(req.adminNote) }
                var assignAsAdmin by remember(req.id) { mutableStateOf(false) }
                val selectedPerms = remember(req.id) { mutableStateListOf(AdminPermission.MANAGE_SESSIONS.key, AdminPermission.MANAGE_SUPPORT.key) }

                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(req.fullName, style = MaterialTheme.typography.titleMedium)
                                Text("${req.email} • ${req.mobile}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            StatusPill(label = req.status, tone = req.status.lowercase())
                        }
                        Surface(color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f), shape = RoundedCornerShape(10.dp), modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text("TX ID: ${req.normalizedTxId}", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = GoldLight)
                                Text("${req.programName} • ₹${req.amountInr} • ${req.paymentMethod}", style = MaterialTheme.typography.bodySmall)
                            }
                        }

                        if (req.status != "APPROVED") {
                            OutlinedTextField(
                                value = note,
                                onValueChange = { note = it },
                                label = { Text("Bank Verification / Admin Note") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                                Text("Assign as Admin (instead of Student)", style = MaterialTheme.typography.bodySmall)
                                Switch(checked = assignAsAdmin, onCheckedChange = { assignAsAdmin = it })
                            }
                            if (assignAsAdmin) {
                                AdminPermission.entries.forEach { perm ->
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Checkbox(
                                            checked = perm.key in selectedPerms,
                                            onCheckedChange = { checked ->
                                                if (checked) selectedPerms.add(perm.key) else selectedPerms.remove(perm.key)
                                            }
                                        )
                                        Text(perm.label, style = MaterialTheme.typography.bodySmall)
                                    }
                                }
                            }
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(
                                    onClick = {
                                        onVerify(
                                            req,
                                            "APPROVED",
                                            if (assignAsAdmin) AcademyRole.ADMIN else AcademyRole.STUDENT,
                                            selectedPerms.toList(),
                                            note.ifBlank { "Verified against bank records" }
                                        )
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = StatusApproved),
                                    modifier = Modifier.weight(1f)
                                ) { Text("Approve") }
                                OutlinedButton(
                                    onClick = { onVerify(req, "INFO_REQUIRED", AcademyRole.UNASSIGNED, emptyList(), note.ifBlank { "Please share clearer TX ID details" }) },
                                    modifier = Modifier.weight(1f)
                                ) { Text("Need Info") }
                                TextButton(
                                    onClick = { onVerify(req, "REJECTED", AcademyRole.UNASSIGNED, emptyList(), note.ifBlank { "Transaction not found" }) }
                                ) { Text("Reject", color = StatusError) }
                            }
                        } else {
                            Text("Approved as ${req.assignedRole}. Note: ${req.adminNote}", style = MaterialTheme.typography.bodySmall, color = StatusApproved)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StudentsManagementSection(
    users: List<UserAccount>,
    courses: List<Course>,
    onToggleSuspend: (UserAccount) -> Unit,
    onEnroll: (String, Course) -> Unit,
    onAwardPoints: (UserAccount, Long, String) -> Unit,
    onIssueCert: (UserAccount, String, String) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        SectionHeader("Students & Accounts", "Manage access, course entitlements, verified points & certificates.")
        if (users.isEmpty()) {
            EmptyStateCard(icon = Icons.Default.Groups, title = "No students yet", description = "Approved students will appear here.")
        } else {
            users.forEach { u ->
                var pointsInput by remember(u.userId) { mutableStateOf("50") }
                var reasonInput by remember(u.userId) { mutableStateOf("Verified Milestone") }
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f))
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(u.displayName, style = MaterialTheme.typography.titleMedium)
                                Text("Role: ${u.role} • Pts: ${u.totalPoints} • Perf: ${u.performanceScore} • Prog: ${u.learningProgress}%", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            StatusPill(label = if (u.suspended) "SUSPENDED" else u.paymentStatus, tone = if (u.suspended) "suspended" else u.paymentStatus.lowercase())
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                            OutlinedTextField(value = pointsInput, onValueChange = { pointsInput = it.filter(Char::isDigit) }, label = { Text("Pts") }, singleLine = true, modifier = Modifier.width(80.dp))
                            OutlinedTextField(value = reasonInput, onValueChange = { reasonInput = it }, label = { Text("Reason") }, singleLine = true, modifier = Modifier.weight(1f))
                            TextButton(onClick = {
                                val pts = pointsInput.toLongOrNull() ?: 0L
                                if (pts > 0) onAwardPoints(u, pts, reasonInput)
                            }) { Text("Award") }
                        }
                        Row(modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            courses.firstOrNull()?.let { c ->
                                OutlinedButton(onClick = { onEnroll(u.userId, c) }) { Text("Enroll: ${c.category}") }
                                OutlinedButton(onClick = { onIssueCert(u, c.id, c.title) }) { Text("Issue Cert") }
                            }
                            TextButton(onClick = { onToggleSuspend(u) }) {
                                Text(if (u.suspended) "Reactivate" else "Suspend", color = if (u.suspended) StatusApproved else StatusError)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminsManagementSection(
    admins: List<AdminRecord>,
    onUpdate: (AdminRecord, Boolean, List<String>) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        SectionHeader("Administrators & Permissions", "Admins can never access Super Admin controls or create another Super Admin.")
        if (admins.isEmpty()) {
            EmptyStateCard(icon = Icons.Default.AdminPanelSettings, title = "No Admin accounts", description = "Assign an Admin role after verifying payment inside the Payments tab.")
        } else {
            admins.forEach { adm ->
                var active by remember(adm.adminUid) { mutableStateOf(adm.active) }
                val perms = remember(adm.adminUid) { mutableStateListOf(*adm.permissions.toTypedArray()) }
                Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Column {
                                Text(adm.displayName, style = MaterialTheme.typography.titleMedium)
                                Text(adm.email, style = MaterialTheme.typography.bodySmall)
                            }
                            Switch(checked = active, onCheckedChange = { active = it })
                        }
                        AdminPermission.entries.forEach { p ->
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Checkbox(
                                    checked = p.key in perms,
                                    onCheckedChange = { c -> if (c) perms.add(p.key) else perms.remove(p.key) }
                                )
                                Text(p.label, style = MaterialTheme.typography.bodySmall)
                            }
                        }
                        Button(onClick = { onUpdate(adm, active, perms.toList()) }, colors = ButtonDefaults.buttonColors(containerColor = GoldLight, contentColor = NavyMidnight)) {
                            Text("Save Admin Permissions")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CoursesAdminSection(
    courses: List<Course>,
    assignments: List<Assignment>,
    onInitializeCatalog: () -> Unit,
    onCreateCourse: (String, String, String, String, Long, Long, Long, String) -> Unit,
    onTogglePublish: (String, Boolean) -> Unit,
    onCreateAssignment: (String, String, String, String, String, Long, String) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("Engineering") }
    var price by remember { mutableStateOf("9999") }
    var asgTitle by remember { mutableStateOf("") }
    var asgInstructions by remember { mutableStateOf("") }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        SectionHeader(
            title = "Courses & Assignments",
            subtitle = "Manage catalog, publishing status, and rubric assignments.",
            trailing = {
                TextButton(onClick = onInitializeCatalog, modifier = Modifier.testTag("init_catalog_button")) {
                    Text("Seed Starter")
                }
            }
        )
        Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Add New Course", style = MaterialTheme.typography.titleMedium)
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Course Title") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = category, onValueChange = { category = it }, label = { Text("Category") }, singleLine = true, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = price, onValueChange = { price = it.filter(Char::isDigit) }, label = { Text("Price (INR)") }, singleLine = true, modifier = Modifier.weight(1f))
                }
                Button(
                    onClick = {
                        if (title.trim().length >= 2) {
                            onCreateCourse(title, category, "Structured academy program with lifetime access and 6-month mentorship.", "Sahil Akhtar", price.toLongOrNull() ?: 9999L, 36L, 8L, if (category.contains("growth", true)) "growth" else "engineering")
                            title = ""
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = GoldLight, contentColor = NavyMidnight)
                ) { Text("Create & Publish Course") }
            }
        }
        courses.forEach { c ->
            Surface(shape = RoundedCornerShape(14.dp), color = MaterialTheme.colorScheme.surface, border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))) {
                Row(modifier = Modifier.fillMaxWidth().padding(14.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(c.title, style = MaterialTheme.typography.titleMedium)
                        Text("${c.category} • ₹${c.priceInr} • ${c.lessonsCount} lessons", style = MaterialTheme.typography.bodySmall)
                    }
                    Switch(checked = c.published, onCheckedChange = { onTogglePublish(c.id, it) })
                }
            }
        }

        Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Add Assignment (${assignments.size} active)", style = MaterialTheme.typography.titleMedium)
                OutlinedTextField(value = asgTitle, onValueChange = { asgTitle = it }, label = { Text("Assignment Title") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = asgInstructions, onValueChange = { asgInstructions = it }, label = { Text("Instructions") }, minLines = 2, modifier = Modifier.fillMaxWidth())
                Button(
                    onClick = {
                        if (asgTitle.trim().length >= 2 && asgInstructions.trim().length >= 5) {
                            val c = courses.firstOrNull()
                            onCreateAssignment(c?.id ?: "general", c?.title ?: "Academy Core", asgTitle, asgInstructions, "Clarity (30), Execution (40), Depth (30)", 100L, "Due in 7 days")
                            asgTitle = ""; asgInstructions = ""
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = TealPrimary, contentColor = NavyMidnight)
                ) { Text("Create Assignment") }
            }
        }
    }
}

@Composable
private fun EvaluationsAdminSection(
    submissions: List<Submission>,
    onApprove: (Submission, Long, Long, String) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        SectionHeader("Assignments, AI Evaluations & Appeals", "Approve preliminary AI scores and award verified ledger points.")
        if (submissions.isEmpty()) {
            EmptyStateCard(icon = Icons.Default.CheckCircle, title = "No submissions awaiting review", description = "Student submissions with AI feedback appear here.")
        } else {
            submissions.forEach { sub ->
                var finalScore by remember(sub.id) { mutableStateOf(sub.aiScore.coerceAtLeast(70L).toString()) }
                var awardPts by remember(sub.id) { mutableStateOf("100") }
                var note by remember(sub.id) { mutableStateOf("") }
                Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("${sub.studentName} — ${sub.assignmentTitle}", style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                            StatusPill(label = sub.status, tone = sub.status.lowercase())
                        }
                        Text(sub.contentText, style = MaterialTheme.typography.bodySmall, maxLines = 4)
                        Text("AI Score: ${sub.aiScore} | Strengths: ${sub.aiStrengths}", style = MaterialTheme.typography.bodySmall, color = TealPrimary)
                        if (sub.appealReason.isNotBlank()) Text("Appeal: ${sub.appealReason}", style = MaterialTheme.typography.bodySmall, color = StatusError)
                        if (sub.status != "APPROVED") {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedTextField(value = finalScore, onValueChange = { finalScore = it.filter(Char::isDigit) }, label = { Text("Score") }, singleLine = true, modifier = Modifier.weight(1f))
                                OutlinedTextField(value = awardPts, onValueChange = { awardPts = it.filter(Char::isDigit) }, label = { Text("+Pts") }, singleLine = true, modifier = Modifier.weight(1f))
                            }
                            OutlinedTextField(value = note, onValueChange = { note = it }, label = { Text("Reviewer Feedback") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                            Button(
                                onClick = { onApprove(sub, finalScore.toLongOrNull() ?: 0L, awardPts.toLongOrNull() ?: 0L, note.ifBlank { "Reviewed and approved." }) },
                                colors = ButtonDefaults.buttonColors(containerColor = StatusApproved)
                            ) { Text("Approve Final Score & Award Points") }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun InstructorsFinanceSection(
    instructors: List<InstructorRecord>,
    onCreate: (String, String, String, Long, Long, Long) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var specialty by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var comm by remember { mutableStateOf("25") }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        SectionHeader("Instructors & Commissions", "Super Admin exclusively controls commission rates & payout records.")
        Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Instructor Name") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = specialty, onValueChange = { specialty = it }, label = { Text("Specialty") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = email, onValueChange = { email = it }, label = { Text("Email") }, singleLine = true, modifier = Modifier.weight(2f))
                    OutlinedTextField(value = comm, onValueChange = { comm = it.filter(Char::isDigit) }, label = { Text("Comm %") }, singleLine = true, modifier = Modifier.weight(1f))
                }
                Button(onClick = {
                    if (name.trim().length >= 2 && specialty.trim().length >= 2) {
                        onCreate(name, specialty, email, comm.toLongOrNull() ?: 20L, 0L, 0L)
                        name = ""; specialty = ""; email = ""
                    }
                }, colors = ButtonDefaults.buttonColors(containerColor = GoldLight, contentColor = NavyMidnight)) { Text("Add Instructor") }
            }
        }
        instructors.forEach { inst ->
            Surface(shape = RoundedCornerShape(14.dp), color = MaterialTheme.colorScheme.surface, border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))) {
                Row(modifier = Modifier.fillMaxWidth().padding(14.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(inst.name, style = MaterialTheme.typography.titleMedium)
                        Text("${inst.specialty} • ${inst.email}", style = MaterialTheme.typography.bodySmall)
                        Text("Commission: ${inst.commissionPercent}% • Earnings: ₹${inst.totalEarningsInr} • Paid: ₹${inst.totalPayoutInr}", style = MaterialTheme.typography.labelSmall, color = TealPrimary)
                    }
                    StatusPill(label = if (inst.active) "ACTIVE" else "INACTIVE", tone = if (inst.active) "active" else "rejected")
                }
            }
        }
    }
}

@Composable
private fun LiveSessionsAdminSection(
    sessions: List<LiveSession>,
    onCreate: (String, String, String, String, String, String) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var schedule by remember { mutableStateOf("Sunday • 7:00 PM IST") }
    var note by remember { mutableStateOf("Meeting access enabled 15 minutes before start.") }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        SectionHeader("Live Sessions Management")
        Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Session Title") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = schedule, onValueChange = { schedule = it }, label = { Text("Schedule") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = note, onValueChange = { note = it }, label = { Text("Details / Meeting Info") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Button(onClick = {
                    if (title.trim().length >= 2) {
                        onCreate(title, "Sahil Akhtar", "All Programs", "Batch 2026-A", schedule, note)
                        title = ""
                    }
                }, colors = ButtonDefaults.buttonColors(containerColor = GoldLight, contentColor = NavyMidnight)) { Text("Schedule Session") }
            }
        }
        sessions.forEach { s ->
            Surface(shape = RoundedCornerShape(14.dp), color = MaterialTheme.colorScheme.surface) {
                Row(modifier = Modifier.fillMaxWidth().padding(14.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(s.title, style = MaterialTheme.typography.titleMedium)
                        Text("${s.scheduleLabel} • ${s.attendeeCount} attendees", style = MaterialTheme.typography.bodySmall)
                    }
                    StatusPill(label = s.status, tone = "info")
                }
            }
        }
    }
}

@Composable
private fun RankingsAnalyticsSection(
    leaderboard: List<LeaderboardEntry>,
    users: List<UserAccount>,
    paymentRequests: List<PaymentRequest>
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        SectionHeader("Rankings & Platform Analytics")
        Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Total Registered Accounts: ${users.size}", style = MaterialTheme.typography.titleMedium)
                Text("Approved Payments: ${paymentRequests.count { it.status == "APPROVED" }}", style = MaterialTheme.typography.bodyMedium)
                Text("Rejected / Info Required: ${paymentRequests.count { it.status == "REJECTED" || it.status == "INFO_REQUIRED" }}", style = MaterialTheme.typography.bodyMedium)
                Text("Ranked Students on Board: ${leaderboard.size}", style = MaterialTheme.typography.bodyMedium)
            }
        }
        leaderboard.take(10).forEachIndexed { i, entry ->
            Row(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("#${i + 1} ${entry.displayName} (${entry.batchName})", style = MaterialTheme.typography.bodyMedium)
                Text("${entry.totalPoints} pts • Perf ${entry.performanceScore}", style = MaterialTheme.typography.labelSmall, color = TealPrimary)
            }
        }
    }
}

@Composable
private fun CommunitySupportAdminSection(
    posts: List<CommunityPost>,
    tickets: List<SupportTicket>,
    announcements: List<Announcement>,
    onModerate: (String, Boolean) -> Unit,
    onReply: (String, String, String) -> Unit,
    onAnnounce: (String, String, String) -> Unit
) {
    var annTitle by remember { mutableStateOf("") }
    var annBody by remember { mutableStateOf("") }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        SectionHeader("Announcements (${announcements.size})")
        Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = annTitle, onValueChange = { annTitle = it }, label = { Text("Announcement Title") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = annBody, onValueChange = { annBody = it }, label = { Text("Message") }, minLines = 2, modifier = Modifier.fillMaxWidth())
                Button(onClick = {
                    if (annTitle.trim().length >= 2 && annBody.trim().length >= 2) {
                        onAnnounce(annTitle, annBody, "All Students")
                        annTitle = ""; annBody = ""
                    }
                }, colors = ButtonDefaults.buttonColors(containerColor = GoldLight, contentColor = NavyMidnight)) { Text("Publish Announcement") }
            }
        }

        SectionHeader("Support Tickets (${tickets.size})")
        tickets.forEach { t ->
            var reply by remember(t.id) { mutableStateOf(t.reply) }
            Card(shape = RoundedCornerShape(14.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("${t.studentName}: ${t.subject}", style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                        StatusPill(label = t.status, tone = t.status.lowercase())
                    }
                    Text(t.message, style = MaterialTheme.typography.bodySmall)
                    OutlinedTextField(value = reply, onValueChange = { reply = it }, label = { Text("Reply") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    Button(onClick = { onReply(t.id, reply, "RESOLVED") }, colors = ButtonDefaults.buttonColors(containerColor = TealPrimary, contentColor = NavyMidnight)) {
                        Text("Send Reply & Resolve")
                    }
                }
            }
        }

        SectionHeader("Community Moderation (${posts.size})")
        posts.forEach { p ->
            Surface(shape = RoundedCornerShape(12.dp), color = MaterialTheme.colorScheme.surface) {
                Row(modifier = Modifier.fillMaxWidth().padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(p.title, style = MaterialTheme.typography.titleMedium)
                        Text("${p.authorName} ${if (p.reported) "• REPORTED" else ""}", style = MaterialTheme.typography.bodySmall, color = if (p.reported) StatusError else MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    TextButton(onClick = { onModerate(p.id, !p.hidden) }) {
                        Text(if (p.hidden) "Restore" else "Hide", color = StatusError)
                    }
                }
            }
        }
    }
}

@Composable
private fun SecuritySettingsSection(
    ownerEmail: String,
    hasPinSet: Boolean,
    auditLogs: List<AuditLog>,
    language: AppLanguage,
    onLanguageChange: (AppLanguage) -> Unit,
    onEnterPreview: () -> Unit,
    onSetPin: (String) -> Unit
) {
    var newPin by remember { mutableStateOf("") }
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        SectionHeader("Platform Security & Exclusive Ownership")
        Card(shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = NavyDeep), border = BorderStroke(1.dp, GoldLight.copy(alpha = 0.35f))) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Singleton Super Admin Lock Active", style = MaterialTheme.typography.titleMedium, color = GoldLight)
                Text("Owner Email: $ownerEmail", style = MaterialTheme.typography.bodySmall, color = Color.White)
                Text("Database-level unique restriction ensures only ONE Super Admin can exist on /platform_owner/primary.", style = MaterialTheme.typography.bodySmall, color = Color.White.copy(alpha = 0.78f))
                Spacer(modifier = Modifier.height(6.dp))
                Button(onClick = onEnterPreview, colors = ButtonDefaults.buttonColors(containerColor = GoldLight, contentColor = NavyMidnight)) {
                    Icon(Icons.Default.Visibility, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Open Student Preview Mode", fontWeight = FontWeight.Bold)
                }
            }
        }

        Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(if (hasPinSet) "Update Super Admin Re-Auth PIN" else "Set Super Admin Re-Auth PIN", style = MaterialTheme.typography.titleMedium)
                OutlinedTextField(value = newPin, onValueChange = { newPin = it }, label = { Text("New PIN (min 4 chars)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Button(onClick = { if (newPin.length >= 4) { onSetPin(newPin); newPin = "" } }, colors = ButtonDefaults.buttonColors(containerColor = GoldLight, contentColor = NavyMidnight)) {
                    Icon(Icons.Default.Security, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Save Security PIN")
                }
            }
        }

        Text("Platform Language", style = MaterialTheme.typography.titleMedium)
        LanguageSelectorRow(selected = language, onSelect = onLanguageChange)

        SectionHeader("Audit History (${auditLogs.size})")
        auditLogs.take(15).forEach { log ->
            Surface(shape = RoundedCornerShape(10.dp), color = MaterialTheme.colorScheme.surface, border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f))) {
                Column(modifier = Modifier.fillMaxWidth().padding(10.dp)) {
                    Text("${log.action} • ${log.actorRole}", style = MaterialTheme.typography.labelSmall, color = GoldLight, fontWeight = FontWeight.Bold)
                    Text(log.details, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}
