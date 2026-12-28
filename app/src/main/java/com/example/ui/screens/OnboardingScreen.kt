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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.core.AcademyStrings
import com.example.core.AppLanguage
import com.example.ui.components.BannerNotification
import com.example.ui.components.LanguageSelectorRow
import com.example.ui.components.PolicyInfoDialog
import com.example.ui.components.StatusPill
import com.example.ui.theme.GoldLight
import com.example.ui.theme.NavyDeep
import com.example.ui.theme.StatusError

@Composable
fun OnboardingScreen(
    roleLabel: String,
    initialName: String,
    email: String,
    language: AppLanguage,
    strings: AcademyStrings,
    busy: Boolean,
    statusBanner: String?,
    errorBanner: String?,
    onDismissBanner: () -> Unit,
    onLanguageChange: (AppLanguage) -> Unit,
    onComplete: (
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
    ) -> Unit
) {
    var step by remember { mutableIntStateOf(1) }
    var fullName by remember(initialName) { mutableStateOf(initialName) }
    var username by remember { mutableStateOf("") }
    var mobile by remember { mutableStateOf("") }
    var gender by remember { mutableStateOf("Male") }
    var dob by remember { mutableStateOf("") }
    var country by remember { mutableStateOf("India") }
    var bio by remember { mutableStateOf("") }
    var learningGoal by remember { mutableStateOf("") }
    var privacyAccepted by remember { mutableStateOf(false) }
    var validationError by remember { mutableStateOf<String?>(null) }
    var activePolicy by remember { mutableStateOf<String?>(null) }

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
                .widthIn(max = 580.dp)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(strings.onboardingTitle, style = MaterialTheme.typography.headlineMedium, color = GoldLight)
                    Text("Step $step of 3 — Dashboard unlocks after completion", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                StatusPill(label = roleLabel, tone = "approved")
            }

            LinearProgressIndicator(
                progress = { step / 3f },
                color = GoldLight,
                trackColor = MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(999.dp))
            )

            BannerNotification(statusMessage = statusBanner, errorMessage = errorBanner, onDismiss = onDismissBanner)

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    when (step) {
                        1 -> {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Icon(Icons.Default.Person, contentDescription = null, tint = GoldLight)
                                Text("Identity & Contact Details", style = MaterialTheme.typography.titleLarge)
                            }
                            OutlinedTextField(
                                value = fullName,
                                onValueChange = { fullName = it },
                                label = { Text("Full Name *") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth().testTag("onb_fullname")
                            )
                            OutlinedTextField(
                                value = username,
                                onValueChange = { username = it.replace(" ", "_") },
                                label = { Text("Academy Username *") },
                                supportingText = { Text("Visible on rankings & community (no private email/mobile shown).") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth().testTag("onb_username")
                            )
                            OutlinedTextField(
                                value = email,
                                onValueChange = {},
                                readOnly = true,
                                label = { Text("Verified Email Address") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = mobile,
                                onValueChange = { mobile = it },
                                label = { Text("Mobile Number *") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth().testTag("onb_mobile")
                            )
                        }
                        2 -> {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Icon(Icons.Default.Badge, contentDescription = null, tint = GoldLight)
                                Text("Personal Profile Details", style = MaterialTheme.typography.titleLarge)
                            }
                            Text("Gender *", style = MaterialTheme.typography.labelLarge)
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                listOf("Male", "Female").forEach { option ->
                                    FilterChip(
                                        selected = gender == option,
                                        onClick = { gender = option },
                                        label = { Text(option) },
                                        modifier = Modifier.testTag("onb_gender_${option.lowercase()}")
                                    )
                                }
                            }
                            OutlinedTextField(
                                value = dob,
                                onValueChange = { dob = it },
                                label = { Text("Date of Birth (YYYY-MM-DD) *") },
                                placeholder = { Text("2001-05-14") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth().testTag("onb_dob")
                            )
                            OutlinedTextField(
                                value = country,
                                onValueChange = { country = it },
                                label = { Text("Country *") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth().testTag("onb_country")
                            )
                        }
                        else -> {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Icon(Icons.Default.CheckCircle, contentDescription = null, tint = GoldLight)
                                Text("Preferences & Consent", style = MaterialTheme.typography.titleLarge)
                            }
                            Text("Preferred Language", style = MaterialTheme.typography.labelLarge)
                            LanguageSelectorRow(selected = language, onSelect = onLanguageChange)
                            OutlinedTextField(
                                value = learningGoal,
                                onValueChange = { learningGoal = it },
                                label = { Text("Primary Learning Goal") },
                                placeholder = { Text("e.g., Launch digital agency, build Android apps") },
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = bio,
                                onValueChange = { bio = it },
                                label = { Text("Short Academy Bio") },
                                minLines = 2,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Checkbox(
                                    checked = privacyAccepted,
                                    onCheckedChange = { privacyAccepted = it },
                                    modifier = Modifier.testTag("onb_consent_checkbox")
                                )
                                Text(
                                    "I accept the Privacy Policy, Terms & Refund Policy (Lifetime Content + 6-Month Mentorship rules).",
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                TextButton(onClick = { activePolicy = "Privacy Policy" }) { Text("Privacy") }
                                TextButton(onClick = { activePolicy = "Terms & Conditions" }) { Text("Terms") }
                                TextButton(onClick = { activePolicy = "Refund Policy" }) { Text("Refund") }
                            }
                        }
                    }

                    if (!validationError.isNullOrBlank()) {
                        Text(validationError!!, color = StatusError, style = MaterialTheme.typography.bodySmall)
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        if (step > 1) {
                            OutlinedButton(
                                onClick = { step -= 1; validationError = null },
                                modifier = Modifier.weight(1f).height(48.dp)
                            ) { Text("Back") }
                        }
                        Button(
                            onClick = {
                                when (step) {
                                    1 -> {
                                        if (fullName.trim().length < 2) validationError = "Full name required."
                                        else if (username.trim().length < 3) validationError = "Username must be at least 3 chars."
                                        else if (mobile.trim().length < 6) validationError = "Valid mobile number required."
                                        else { validationError = null; step = 2 }
                                    }
                                    2 -> {
                                        if (dob.trim().length < 6) validationError = "Enter your date of birth."
                                        else if (country.trim().length < 2) validationError = "Enter your country."
                                        else { validationError = null; step = 3 }
                                    }
                                    else -> {
                                        if (!privacyAccepted) validationError = "Please accept the policies to continue."
                                        else {
                                            validationError = null
                                            onComplete(fullName, username, mobile, gender, dob, country, bio, learningGoal, language.code, true)
                                        }
                                    }
                                }
                            },
                            enabled = !busy,
                            colors = ButtonDefaults.buttonColors(containerColor = GoldLight, contentColor = MaterialTheme.colorScheme.onPrimary),
                            modifier = Modifier.weight(1f).height(48.dp).testTag("onb_next_button")
                        ) {
                            if (busy) {
                                CircularProgressIndicator(color = MaterialTheme.colorScheme.onPrimary, strokeWidth = 2.dp, modifier = Modifier.size(20.dp))
                            } else {
                                Text(if (step < 3) "Continue" else "Complete & Enter Academy", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
        }
    }

    activePolicy?.let { title ->
        PolicyInfoDialog(policyTitle = title, onDismiss = { activePolicy = null })
    }
}
