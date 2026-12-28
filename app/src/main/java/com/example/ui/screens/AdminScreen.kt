package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.core.ProtectedContentEffect
import com.example.data.model.AdminPermission
import com.example.data.model.AdminRecord
import com.example.data.model.LiveSession
import com.example.data.model.Submission
import com.example.data.model.SupportTicket
import com.example.data.model.UserAccount
import com.example.ui.components.BannerNotification
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusPill
import com.example.ui.theme.GoldLight
import com.example.ui.theme.NavyDeep
import com.example.ui.theme.StatusApproved
import com.example.ui.theme.TealPrimary

@Composable
fun AdminScreen(
    account: UserAccount?,
    adminRecord: AdminRecord?,
    users: List<UserAccount>,
    submissions: List<Submission>,
    liveSessions: List<LiveSession>,
    tickets: List<SupportTicket>,
    statusBanner: String?,
    errorBanner: String?,
    onDismissBanner: () -> Unit,
    onApproveSubmission: (Submission, Long, Long, String) -> Unit,
    onCreateLiveSession: (String, String, String, String, String, String) -> Unit,
    onReplyTicket: (String, String, String) -> Unit,
    onSignOut: () -> Unit
) {
    ProtectedContentEffect(enabled = true)
    val perms = adminRecord?.permissions.orEmpty()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        Surface(color = NavyDeep, modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Admin Workspace", style = MaterialTheme.typography.titleLarge, color = Color.White)
                    Text(
                        "${account?.displayName.orEmpty()} • Scoped Permissions Only",
                        style = MaterialTheme.typography.bodySmall,
                        color = GoldLight
                    )
                }
                IconButton(onClick = onSignOut, modifier = Modifier.testTag("admin_sign_out_button")) {
                    Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = "Sign out", tint = Color.White)
                }
            }
        }

        BannerNotification(statusMessage = statusBanner, errorMessage = errorBanner, onDismiss = onDismissBanner)

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("Assigned Responsibilities", style = MaterialTheme.typography.titleMedium)
                        Text(
                            if (perms.isEmpty()) "No modules assigned yet. Contact the Super Admin."
                            else perms.joinToString(" • "),
                            style = MaterialTheme.typography.bodySmall,
                            color = TealPrimary
                        )
                        Text(
                            "Note: Super Admin ownership settings, payment approvals, and role elevations are strictly restricted.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            if (perms.isEmpty() || adminRecord?.active == false) {
                item {
                    EmptyStateCard(
                        icon = Icons.Default.AdminPanelSettings,
                        title = if (adminRecord?.active == false) "Admin Account Inactive" else "Awaiting Permission Grants",
                        description = "Your workspace displays only modules explicitly granted by the Super Admin."
                    )
                }
            }

            if (AdminPermission.MANAGE_STUDENTS.key in perms) {
                item {
                    SectionHeader("Assigned Students (${users.size})")
                    users.forEach { u ->
                        Surface(shape = RoundedCornerShape(12.dp), color = MaterialTheme.colorScheme.surface, modifier = Modifier.padding(vertical = 3.dp)) {
                            Row(modifier = Modifier.fillMaxWidth().padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(u.displayName, style = MaterialTheme.typography.titleMedium)
                                StatusPill(label = "Prog ${u.learningProgress}%", tone = "info")
                            }
                        }
                    }
                }
            }

            if (AdminPermission.REVIEW_ASSIGNMENTS.key in perms) {
                item {
                    SectionHeader("Assignment Evaluations (${submissions.size})")
                    submissions.filter { it.status != "APPROVED" }.forEach { sub ->
                        var note by remember(sub.id) { mutableStateOf("") }
                        Card(shape = RoundedCornerShape(14.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), modifier = Modifier.padding(vertical = 4.dp)) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text("${sub.studentName} — ${sub.assignmentTitle}", style = MaterialTheme.typography.titleMedium)
                                Text("AI Score: ${sub.aiScore}", style = MaterialTheme.typography.labelSmall, color = TealPrimary)
                                OutlinedTextField(value = note, onValueChange = { note = it }, label = { Text("Mentor Note") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                                Button(
                                    onClick = { onApproveSubmission(sub, sub.aiScore.coerceAtLeast(70L), 100L, note.ifBlank { "Approved by Admin reviewer" }) },
                                    colors = ButtonDefaults.buttonColors(containerColor = StatusApproved)
                                ) { Text("Approve Score") }
                            }
                        }
                    }
                }
            }

            if (AdminPermission.MANAGE_SESSIONS.key in perms) {
                item {
                    var sessTitle by remember { mutableStateOf("") }
                    var schedule by remember { mutableStateOf("Sat • 6:00 PM IST") }
                    SectionHeader("Live Sessions (${liveSessions.size})")
                    Card(shape = RoundedCornerShape(14.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(value = sessTitle, onValueChange = { sessTitle = it }, label = { Text("Session Title") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                            OutlinedTextField(value = schedule, onValueChange = { schedule = it }, label = { Text("Schedule") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                            Button(onClick = {
                                if (sessTitle.trim().length >= 2) {
                                    onCreateLiveSession(sessTitle, account?.displayName ?: "Admin", "Mentorship", "Batch 2026-A", schedule, "Protected session")
                                    sessTitle = ""
                                }
                            }, colors = ButtonDefaults.buttonColors(containerColor = GoldLight, contentColor = MaterialTheme.colorScheme.onPrimary)) { Text("Schedule") }
                        }
                    }
                }
            }

            if (AdminPermission.MANAGE_SUPPORT.key in perms) {
                item {
                    SectionHeader("Support Tickets (${tickets.size})")
                    tickets.forEach { t ->
                        var reply by remember(t.id) { mutableStateOf(t.reply) }
                        Card(shape = RoundedCornerShape(14.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), modifier = Modifier.padding(vertical = 4.dp)) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text("${t.studentName}: ${t.subject}", style = MaterialTheme.typography.titleMedium)
                                Text(t.message, style = MaterialTheme.typography.bodySmall)
                                OutlinedTextField(value = reply, onValueChange = { reply = it }, label = { Text("Reply") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                                Button(onClick = { onReplyTicket(t.id, reply, "RESOLVED") }, colors = ButtonDefaults.buttonColors(containerColor = TealPrimary, contentColor = MaterialTheme.colorScheme.onPrimary)) { Text("Reply & Resolve") }
                            }
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }
}
