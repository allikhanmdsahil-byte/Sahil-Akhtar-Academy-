package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.SupportAgent
import androidx.compose.material.icons.filled.ThumbUp
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Policy
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.core.AppLanguage
import com.example.data.model.CommunityPost
import com.example.data.model.NotificationItem
import com.example.data.model.SupportTicket
import com.example.data.model.UserAccount
import com.example.data.model.UserPrivateInfo
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.LanguageSelectorRow
import com.example.ui.components.PolicyInfoDialog
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusPill
import com.example.ui.theme.NavyDeep
import com.example.ui.theme.StatusError
import com.example.ui.theme.TealPrimary

@Composable
fun StudentMoreSection(
    account: UserAccount?,
    privateInfo: UserPrivateInfo?,
    posts: List<CommunityPost>,
    tickets: List<SupportTicket>,
    notifications: List<NotificationItem>,
    language: AppLanguage,
    isPreviewMode: Boolean,
    onLanguageChange: (AppLanguage) -> Unit,
    onCreatePost: (title: String, body: String, category: String) -> Unit,
    onLikePost: (String) -> Unit,
    onReportPost: (String) -> Unit,
    onCreateTicket: (subject: String, message: String) -> Unit,
    onMarkNotificationRead: (String) -> Unit,
    onSignOut: () -> Unit
) {
    var subTab by remember { mutableStateOf("Community") }
    var postTitle by remember { mutableStateOf("") }
    var postBody by remember { mutableStateOf("") }
    var ticketSubject by remember { mutableStateOf("") }
    var ticketBody by remember { mutableStateOf("") }
    var activePolicy by remember { mutableStateOf<String?>(null) }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("Community", "Support", "Alerts", "Account").forEach { item ->
                FilterChip(
                    selected = subTab == item,
                    onClick = { subTab = item },
                    label = { Text(item) },
                    modifier = Modifier.testTag("more_chip_${item.lowercase()}")
                )
            }
        }

        when (subTab) {
            "Community" -> {
                SectionHeader("Academy Community", "Share wins, ask learning questions, and support peers.")
                if (!isPreviewMode) {
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f))
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = postTitle,
                                onValueChange = { postTitle = it },
                                label = { Text("Post Title") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = postBody,
                                onValueChange = { postBody = it },
                                label = { Text("Share an insight or achievement...") },
                                minLines = 2,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Button(
                                onClick = {
                                    if (postTitle.trim().length >= 2 && postBody.trim().length >= 2) {
                                        onCreatePost(postTitle, postBody, "Achievement")
                                        postTitle = ""
                                        postBody = ""
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary, contentColor = MaterialTheme.colorScheme.onPrimary),
                                modifier = Modifier.align(Alignment.End).testTag("create_post_button")
                            ) { Text("Publish Post") }
                        }
                    }
                }
                if (posts.isEmpty()) {
                    EmptyStateCard(
                        icon = Icons.Default.Forum,
                        title = "No posts yet",
                        description = "Start the conversation with your batch peers."
                    )
                } else {
                    posts.forEach { post ->
                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(post.title, style = MaterialTheme.typography.titleMedium)
                                        Text(
                                            "${post.authorName} • ${post.authorRole}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    StatusPill(label = post.category, tone = "info")
                                }
                                Text(post.body, style = MaterialTheme.typography.bodyMedium)
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    TextButton(onClick = { if (!isPreviewMode) onLikePost(post.id) }) {
                                        Icon(Icons.Default.ThumbUp, contentDescription = "Like", modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("${post.likesCount}")
                                    }
                                    TextButton(onClick = { if (!isPreviewMode) onReportPost(post.id) }) {
                                        Icon(Icons.Default.Flag, contentDescription = "Report", modifier = Modifier.size(16.dp), tint = StatusError)
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(if (post.reported) "Reported" else "Report", color = StatusError)
                                    }
                                }
                            }
                        }
                    }
                }
            }
            "Support" -> {
                SectionHeader("In-App Support & Doubts", "Submit doubts directly inside the academy. Track replies securely.")
                Surface(
                    color = TealPrimary.copy(alpha = 0.1f),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        "Support requests submitted here are reviewed inside Sahil Akhtar Academy. No external group links are integrated.",
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(12.dp)
                    )
                }
                if (!isPreviewMode) {
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f))
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = ticketSubject,
                                onValueChange = { ticketSubject = it },
                                label = { Text("Subject / Topic") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = ticketBody,
                                onValueChange = { ticketBody = it },
                                label = { Text("Describe your doubt or request") },
                                minLines = 3,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Button(
                                onClick = {
                                    if (ticketSubject.trim().length >= 2 && ticketBody.trim().length >= 5) {
                                        onCreateTicket(ticketSubject, ticketBody)
                                        ticketSubject = ""
                                        ticketBody = ""
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary, contentColor = MaterialTheme.colorScheme.onPrimary),
                                modifier = Modifier.align(Alignment.End).testTag("create_ticket_button")
                            ) { Text("Raise Support Ticket") }
                        }
                    }
                }
                if (tickets.isEmpty()) {
                    EmptyStateCard(
                        icon = Icons.Default.SupportAgent,
                        title = "No support tickets",
                        description = "Questions and billing requests you raise will appear here."
                    )
                } else {
                    tickets.forEach { t ->
                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text(t.subject, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                                    StatusPill(label = t.status, tone = t.status.lowercase())
                                }
                                Text(t.message, style = MaterialTheme.typography.bodyMedium)
                                if (t.reply.isNotBlank()) {
                                    Surface(
                                        color = TealPrimary.copy(alpha = 0.08f),
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Column(modifier = Modifier.padding(10.dp)) {
                                            Text("Academy Reply:", style = MaterialTheme.typography.labelSmall, color = TealPrimary, fontWeight = FontWeight.Bold)
                                            Text(t.reply, style = MaterialTheme.typography.bodySmall)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
            "Alerts" -> {
                SectionHeader("Notifications", "Status updates, evaluations, and certificate alerts.")
                if (notifications.isEmpty()) {
                    EmptyStateCard(
                        icon = Icons.Default.Notifications,
                        title = "All caught up",
                        description = "Payment and evaluation notifications will appear here."
                    )
                } else {
                    notifications.forEach { n ->
                        Card(
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = if (n.readFlag) MaterialTheme.colorScheme.surface
                                else MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f)
                            ),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f))
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(n.title, style = MaterialTheme.typography.titleMedium)
                                    Text(n.message, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                if (!n.readFlag && !isPreviewMode) {
                                    TextButton(onClick = { onMarkNotificationRead(n.id) }) { Text("Read") }
                                }
                            }
                        }
                    }
                }
            }
            else -> {
                SectionHeader("Account & Privacy", "Manage language, profile details, and compliance policies.")
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f))
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(account?.displayName ?: "Academy Student", style = MaterialTheme.typography.titleLarge)
                        Text("@${account?.username?.ifBlank { "student" }} • ${account?.batchName?.ifBlank { "Batch 2026-A" }}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        privateInfo?.let { info ->
                            Text("Email: ${info.email}", style = MaterialTheme.typography.bodySmall)
                            Text("Mobile: ${info.mobile}", style = MaterialTheme.typography.bodySmall)
                            Text("Country: ${info.country} • Gender: ${info.gender}", style = MaterialTheme.typography.bodySmall)
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text("App Language", style = MaterialTheme.typography.labelLarge)
                        LanguageSelectorRow(selected = language, onSelect = onLanguageChange)
                    }
                }

                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f))
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        listOf("Privacy Policy", "Terms & Conditions", "Refund Policy", "Content Protection Notice").forEach { title ->
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Icon(Icons.Outlined.Policy, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                                    Text(title, style = MaterialTheme.typography.bodyMedium)
                                }
                                TextButton(onClick = { activePolicy = title }) { Text("View") }
                            }
                        }
                        if (!isPreviewMode) {
                            TextButton(
                                onClick = {
                                    onCreateTicket(
                                        "Account Deletion / Data Export Request",
                                        "I am requesting data export or account deletion under privacy compliance."
                                    )
                                }
                            ) {
                                Icon(Icons.Outlined.DeleteOutline, contentDescription = null, tint = StatusError, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Request Account Deletion / Data Export", color = StatusError)
                            }
                        }
                    }
                }

                if (!isPreviewMode) {
                    OutlinedButton(
                        onClick = onSignOut,
                        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("student_sign_out_button")
                    ) {
                        Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Sign Out")
                    }
                }
            }
        }
    }

    activePolicy?.let { title ->
        PolicyInfoDialog(policyTitle = title, onDismiss = { activePolicy = null })
    }
}
