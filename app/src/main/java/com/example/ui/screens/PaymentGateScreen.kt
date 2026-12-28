package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.HourglassTop
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.core.AcademyStrings
import com.example.core.AppLanguage
import com.example.data.model.PaymentRequest
import com.example.data.model.PaymentStatus
import com.example.ui.components.BannerNotification
import com.example.ui.components.LanguageSelectorRow
import com.example.ui.components.StatusPill
import com.example.ui.theme.GoldLight
import com.example.ui.theme.NavyDeep
import com.example.ui.theme.StatusApproved
import com.example.ui.theme.StatusError
import com.example.ui.theme.StatusPending
import com.example.ui.theme.TealPrimary
import java.text.SimpleDateFormat
import java.util.Locale

private val AcademyPrograms = listOf(
    "Full-Stack Digital Product Mastery" to 14999L,
    "Growth Strategy & Performance Marketing" to 9999L,
    "One-Time Mentorship Program" to 19999L
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PaymentGateScreen(
    userDisplayName: String,
    userEmail: String,
    existingRequests: List<PaymentRequest>,
    language: AppLanguage,
    strings: AcademyStrings,
    busy: Boolean,
    statusBanner: String?,
    errorBanner: String?,
    onDismissBanner: () -> Unit,
    onLanguageChange: (AppLanguage) -> Unit,
    onSubmitPayment: (fullName: String, mobile: String, programName: String, amountInr: Long, txId: String, method: String) -> Unit,
    onResubmitPayment: (requestId: String, txId: String, mobile: String, method: String) -> Unit,
    onSignOut: () -> Unit
) {
    val latest = existingRequests.firstOrNull()
    val dateFmt = remember { SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.US) }

    var fullName by remember(userDisplayName) { mutableStateOf(userDisplayName) }
    var mobile by remember(latest?.mobile) { mutableStateOf(latest?.mobile.orEmpty()) }
    var selectedProgram by remember { mutableStateOf(AcademyPrograms.first()) }
    var programMenuOpen by remember { mutableStateOf(false) }
    var txId by remember { mutableStateOf("") }
    var method by remember { mutableStateOf("UPI / Bank Transfer") }
    var formError by remember { mutableStateOf<String?>(null) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Top bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(strings.appTitle, style = MaterialTheme.typography.headlineMedium, color = GoldLight)
                    Text(userEmail, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                IconButton(onClick = onSignOut, modifier = Modifier.testTag("sign_out_button")) {
                    Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = "Sign out", tint = GoldLight)
                }
            }

            LanguageSelectorRow(selected = language, onSelect = onLanguageChange)
            BannerNotification(statusMessage = statusBanner, errorMessage = errorBanner, onDismiss = onDismissBanner)

            // Locked Notice Card
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = NavyDeep,
                border = BorderStroke(1.dp, GoldLight.copy(alpha = 0.25f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Surface(color = GoldLight.copy(alpha = 0.2f), shape = CircleShape, modifier = Modifier.size(40.dp)) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Default.Lock, contentDescription = null, tint = GoldLight, modifier = Modifier.size(20.dp))
                        }
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text("Account Access Locked", style = MaterialTheme.typography.titleMedium, color = GoldLight)
                        Text(
                            strings.lockedAccessNotice,
                            style = MaterialTheme.typography.bodySmall,
                            color = androidx.compose.ui.graphics.Color.White.copy(alpha = 0.85f)
                        )
                    }
                }
            }

            if (latest != null && latest.parsedStatus != PaymentStatus.REJECTED && latest.parsedStatus != PaymentStatus.INFO_REQUIRED) {
                // Waiting for Approval Screen
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                Icon(
                                    if (latest.parsedStatus == PaymentStatus.APPROVED) Icons.Default.CheckCircle else Icons.Default.HourglassTop,
                                    contentDescription = null,
                                    tint = if (latest.parsedStatus == PaymentStatus.APPROVED) StatusApproved else StatusPending,
                                    modifier = Modifier.size(28.dp)
                                )
                                Text(strings.waitingApprovalTitle, style = MaterialTheme.typography.titleLarge)
                            }
                            StatusPill(
                                label = latest.status,
                                tone = latest.status.lowercase()
                            )
                        }

                        Text(
                            strings.waitingApprovalDesc,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        Surface(
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                InfoLine("Transaction ID", latest.normalizedTxId)
                                InfoLine("Program", latest.programName)
                                InfoLine("Amount", "₹${latest.amountInr}")
                                InfoLine("Submitted On", latest.createdAt?.toDate()?.let { dateFmt.format(it) } ?: "Just now")
                                InfoLine("Status", latest.status.replace("_", " "))
                                if (latest.adminNote.isNotBlank()) {
                                    InfoLine("Super Admin Note", latest.adminNote)
                                }
                            }
                        }

                        Surface(
                            color = TealPrimary.copy(alpha = 0.1f),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Icon(Icons.Default.Info, contentDescription = null, tint = TealPrimary, modifier = Modifier.size(18.dp))
                                Text(
                                    "Important: External communication never counts as payment approval. Only verification inside the Super Admin dashboard unlocks your account. Approval may take 1–2 days.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
            } else {
                // Submission or Resubmission Form
                if (latest?.parsedStatus == PaymentStatus.INFO_REQUIRED || latest?.parsedStatus == PaymentStatus.REJECTED) {
                    Surface(
                        color = if (latest.parsedStatus == PaymentStatus.REJECTED) StatusError.copy(alpha = 0.1f) else StatusPending.copy(alpha = 0.12f),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = if (latest.parsedStatus == PaymentStatus.REJECTED) "Previous Payment Rejected" else "Additional Information Required",
                                style = MaterialTheme.typography.titleMedium,
                                color = if (latest.parsedStatus == PaymentStatus.REJECTED) StatusError else StatusPending
                            )
                            Text(
                                text = latest.adminNote.ifBlank { "Please verify your Transaction ID and resubmit accurate details." },
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                }

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Default.ReceiptLong, contentDescription = null, tint = GoldLight)
                            Text(strings.paymentTitle, style = MaterialTheme.typography.titleLarge)
                        }

                        Text(
                            "1. Complete payment as instructed by our academy team.\n2. Enter your exact Bank / UPI Transaction ID below.\n3. Wait for Super Admin verification (1–2 days) before dashboard unlocks.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        OutlinedTextField(
                            value = fullName,
                            onValueChange = { fullName = it },
                            label = { Text("Full Name") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth().testTag("payment_fullname_input")
                        )

                        OutlinedTextField(
                            value = mobile,
                            onValueChange = { mobile = it },
                            label = { Text("Mobile Number") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth().testTag("payment_mobile_input")
                        )

                        ExposedDropdownMenuBox(
                            expanded = programMenuOpen,
                            onExpandedChange = { programMenuOpen = it }
                        ) {
                            OutlinedTextField(
                                value = "${selectedProgram.first} — ₹${selectedProgram.second}",
                                onValueChange = {},
                                readOnly = true,
                                label = { Text("Program Purchased") },
                                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = programMenuOpen) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                            )
                            ExposedDropdownMenu(
                                expanded = programMenuOpen,
                                onDismissRequest = { programMenuOpen = false }
                            ) {
                                AcademyPrograms.forEach { prog ->
                                    DropdownMenuItem(
                                        text = { Text("${prog.first} — ₹${prog.second}") },
                                        onClick = {
                                            selectedProgram = prog
                                            programMenuOpen = false
                                        }
                                    )
                                }
                            }
                        }

                        OutlinedTextField(
                            value = method,
                            onValueChange = { method = it },
                            label = { Text("Payment Method (e.g., UPI, NEFT, IMPS)") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )

                        OutlinedTextField(
                            value = txId,
                            onValueChange = { txId = it },
                            label = { Text("Transaction ID / UTR Number") },
                            supportingText = { Text("Duplicate Transaction IDs are automatically blocked at the database layer.") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth().testTag("payment_tx_input")
                        )

                        if (!formError.isNullOrBlank()) {
                            Text(formError!!, color = StatusError, style = MaterialTheme.typography.bodySmall)
                        }

                        Button(
                            onClick = {
                                if (fullName.trim().length < 2) {
                                    formError = "Enter your full name."
                                } else if (mobile.trim().length < 6) {
                                    formError = "Enter a valid mobile number."
                                } else if (txId.trim().length < 6) {
                                    formError = "Enter a valid Transaction ID (min 6 characters)."
                                } else {
                                    formError = null
                                    if (latest?.parsedStatus == PaymentStatus.INFO_REQUIRED) {
                                        onResubmitPayment(latest.id, txId, mobile, method)
                                    } else {
                                        onSubmitPayment(fullName, mobile, selectedProgram.first, selectedProgram.second, txId, method)
                                    }
                                }
                            },
                            enabled = !busy,
                            colors = ButtonDefaults.buttonColors(containerColor = GoldLight, contentColor = MaterialTheme.colorScheme.onPrimary),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("submit_payment_button")
                        ) {
                            if (busy) {
                                CircularProgressIndicator(color = MaterialTheme.colorScheme.onPrimary, strokeWidth = 2.dp, modifier = Modifier.size(20.dp))
                            } else {
                                Text(strings.submitTransactionId, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

@Composable
private fun InfoLine(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(
            value,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}
