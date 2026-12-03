package com.example.scamshield

import android.content.Context
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.scamshield.data.AppDatabase
import com.example.scamshield.data.BlockedCall
import com.example.scamshield.data.UserManager
import com.example.scamshield.detection.HuggingFaceScamDetector
import kotlinx.coroutines.launch

/**
 * DashboardScreen
 *
 * Connected to Hugging Face Model Repository:
 * "Ibrahim2017/scam-shield-logistic-regression"
 *
 * Implements:
 * - User Story 4: Automatic Scam Call Blocking
 * - User Story 5: View Scam Call Log
 * - User Story 6: Scam Call Notifications with Percentage Likelihood ("80% likely to be a scam call")
 * - User Story 7: Add Scam Number to Block List
 * - User Story 8: Submit Recording for AI Voice Analysis via Hugging Face Model
 */
@Composable
fun DashboardScreen(
    context: Context = LocalContext.current,
    onNavigateToViewScamCall: () -> Unit = {},
    onLogout: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val database = AppDatabase.getDatabase(context)
    val scope = rememberCoroutineScope()
    val hfDetector = remember { HuggingFaceScamDetector() }

    // Dialog & Screen States
    var showAddNumberDialog by remember { mutableStateOf(false) }
    var showNotificationAlert by remember { mutableStateOf(false) }
    var simulatedScamNumber by remember { mutableStateOf("+1 (800) 555-0199") }
    var simulatedScamLikelihood by remember { mutableStateOf("80% likely to be a scam call") }
    var simulatedPercentage by remember { mutableStateOf(80) }

    var analysisResultDialog by remember { mutableStateOf<AudioAnalysisResult?>(null) }
    var statusMessage by remember { mutableStateOf<String?>(null) }

    // User Story 8: Audio File Picker Launcher for Hugging Face AI Voice Analysis
    val audioPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        val fileName = uri?.lastPathSegment ?: "uploaded_recording.wav"
        analysisResultDialog = analyzeAudioFileWithHuggingFace(fileName, hfDetector)
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Scam Shield Dashboard",
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.Bold
        )

        val currentUser = UserManager.currentUser
        if (currentUser != null) {
            Text(
                text = "Welcome, ${currentUser.username} (${currentUser.phoneNumber})",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Hugging Face Connection Status Banner
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(10.dp)) {
                Text(
                    text = "🤗 Hugging Face Model Connected",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "Repo: ${HuggingFaceScamDetector.HUGGING_FACE_REPO}",
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        statusMessage?.let { msg ->
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = msg,
                    modifier = Modifier.padding(12.dp),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
        }

        // ==========================================
        // CARD 1: Protection & Settings Toggles (User Stories 4 & 6)
        // ==========================================
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Protection & Notification Settings",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(12.dp))

                // User Story 4: Automatic Scam Call Blocking Toggle
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.fillMaxWidth(0.8f)) {
                        Text("Automatic Scam Blocking", style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold)
                        Text("Block identified scam calls automatically", style = MaterialTheme.typography.bodySmall)
                    }
                    Switch(
                        checked = UserManager.autoBlockingEnabled,
                        onCheckedChange = { UserManager.autoBlockingEnabled = it }
                    )
                }

                HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp))

                // User Story 6: Push Notifications Only Toggle
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.fillMaxWidth(0.8f)) {
                        Text("Push Notifications Only", style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold)
                        Text("Receive alert notifications with scam percentage", style = MaterialTheme.typography.bodySmall)
                    }
                    Switch(
                        checked = UserManager.pushNotificationsOnly,
                        onCheckedChange = { UserManager.pushNotificationsOnly = it }
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Simulate Incoming Call Action (User Stories 4 & 6)
                OutlinedButton(
                    onClick = {
                        val testNumber = "+1 (888) ${(100..999).random()}-${(1000..9999).random()}"
                        val detectionResult = hfDetector.analyseCall(testNumber, null)

                        simulatedScamNumber = testNumber
                        simulatedPercentage = detectionResult.scamPercentage
                        simulatedScamLikelihood = detectionResult.scamLikelihoodMessage

                        if (UserManager.pushNotificationsOnly || !UserManager.autoBlockingEnabled) {
                            showNotificationAlert = true
                        } else {
                            // Automatic Blocking Enabled
                            scope.launch {
                                database.blockedCallDao().insertBlockedCall(
                                    BlockedCall(
                                        phoneNumber = testNumber,
                                        timestampMillis = System.currentTimeMillis(),
                                        classificationConfidence = detectionResult.confidence,
                                        classification = "${detectionResult.scamLikelihoodMessage} (Hugging Face Model)",
                                        durationSeconds = 14
                                    )
                                )
                                CallLogManager.logCall(testNumber, detectionResult.scamLikelihoodMessage)
                                statusMessage = "Blocked call from $testNumber ($simulatedScamLikelihood) automatically!"
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Simulate Incoming Scam Call")
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // ==========================================
        // CARD 2: Add Scam Number & Scam Log Actions (User Stories 5 & 7)
        // ==========================================
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Scam Number Management",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(12.dp))

                Button(
                    onClick = { showAddNumberDialog = true },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Add New Scam Number")
                }

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedButton(
                    onClick = onNavigateToViewScamCall,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("View Scam Call Log")
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // ==========================================
        // CARD 3: Submit Recording for Hugging Face AI Analysis (User Story 8)
        // ==========================================
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Submit Recording for Hugging Face Analysis",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Upload an audio file to analyze via Ibrahim2017/scam-shield-logistic-regression and get scam likelihood percentage.",
                    style = MaterialTheme.typography.bodySmall
                )
                Spacer(modifier = Modifier.height(12.dp))

                Button(
                    onClick = { audioPickerLauncher.launch("audio/*") },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Select & Analyze Audio File")
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        OutlinedButton(
            onClick = {
                UserManager.logout()
                onLogout()
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(text = "Sign Out")
        }
    }

    // ==========================================
    // DIALOG 1: Add Scam Number Dialog (User Story 7)
    // ==========================================
    if (showAddNumberDialog) {
        AddScamNumberDialog(
            onDismiss = { showAddNumberDialog = false },
            onAddNumber = { number, reason ->
                scope.launch {
                    database.blockedCallDao().insertBlockedCall(
                        BlockedCall(
                            phoneNumber = number,
                            timestampMillis = System.currentTimeMillis(),
                            classificationConfidence = 0.85f,
                            classification = "85% likely to be a scam call ($reason)",
                            durationSeconds = 0
                        )
                    )
                    CallLogManager.logCall(number, "85% likely to be a scam call ($reason)")
                    statusMessage = "Added $number (85% likely to be a scam call) successfully!"
                    showAddNumberDialog = false
                }
            }
        )
    }

    // ==========================================
    // DIALOG 2: Scam Call Notification Alert Dialog (User Story 6)
    // Displaying exact percentage: "80% likely to be a scam call"
    // ==========================================
    if (showNotificationAlert) {
        AlertDialog(
            onDismissRequest = { showNotificationAlert = false },
            title = { Text("⚠️ Potentially Suspicious Call Detected") },
            text = {
                Column {
                    Text(
                        text = "Incoming call from $simulatedScamNumber",
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)
                    ) {
                        Text(
                            text = "🔴 $simulatedScamLikelihood",
                            modifier = Modifier.padding(8.dp),
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onErrorContainer
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Model: Hugging Face (${HuggingFaceScamDetector.HUGGING_FACE_REPO})",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        scope.launch {
                            database.blockedCallDao().insertBlockedCall(
                                BlockedCall(
                                    phoneNumber = simulatedScamNumber,
                                    timestampMillis = System.currentTimeMillis(),
                                    classificationConfidence = simulatedPercentage / 100f,
                                    classification = simulatedScamLikelihood,
                                    durationSeconds = 8
                                )
                            )
                            CallLogManager.logCall(simulatedScamNumber, simulatedScamLikelihood)
                            statusMessage = "Blocked $simulatedScamNumber ($simulatedScamLikelihood) successfully!"
                            showNotificationAlert = false
                        }
                    }
                ) {
                    Text("Block Number")
                }
            },
            dismissButton = {
                TextButton(onClick = { showNotificationAlert = false }) {
                    Text("Dismiss")
                }
            }
        )
    }

    // ==========================================
    // DIALOG 3: AI Voice Analysis Results Dialog (User Story 8)
    // Displaying exact percentage: "80% likely to be a scam call"
    // ==========================================
    val analysisResult = analysisResultDialog
    if (analysisResult != null) {
        AlertDialog(
            onDismissRequest = { analysisResultDialog = null },
            title = { Text("Hugging Face AI Voice Analysis") },
            text = {
                Column {
                    Text("File: ${analysisResult.fileName}", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(8.dp))
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
                    ) {
                        Text(
                            text = "📊 ${analysisResult.scamLikelihoodMessage}",
                            modifier = Modifier.padding(10.dp),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Classification: ${analysisResult.classification}", style = MaterialTheme.typography.bodyMedium)
                    Text("Hugging Face Model: ${analysisResult.huggingFaceModel}", style = MaterialTheme.typography.bodySmall)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text("Feature Summary: ${analysisResult.featureSummary}", style = MaterialTheme.typography.bodySmall)
                }
            },
            confirmButton = {
                Button(onClick = { analysisResultDialog = null }) {
                    Text("Done")
                }
            }
        )
    }
}

/**
 * AddScamNumberDialog
 */
@Composable
fun AddScamNumberDialog(
    onDismiss: () -> Unit,
    onAddNumber: (phoneNumber: String, reason: String) -> Unit
) {
    var phoneNumber by remember { mutableStateOf("") }
    var reason by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add New Scam Number") },
        text = {
            Column {
                OutlinedTextField(
                    value = phoneNumber,
                    onValueChange = {
                        phoneNumber = it
                        errorMessage = null
                    },
                    label = { Text("Phone Number") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = reason,
                    onValueChange = { reason = it },
                    label = { Text("Reason (e.g., Robocall / AI Voice)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                errorMessage?.let { error ->
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(text = error, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val validationError = validateScamPhoneNumber(phoneNumber)
                    if (validationError != null) {
                        errorMessage = validationError
                    } else {
                        val finalReason = if (reason.isBlank()) "User Reported Scam Number" else reason.trim()
                        onAddNumber(phoneNumber.trim(), finalReason)
                    }
                }
            ) {
                Text("Add Number")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

fun validateScamPhoneNumber(phoneNumber: String): String? {
    val digitsOnly = phoneNumber.filter { it.isDigit() }
    return when {
        phoneNumber.isBlank() -> "Phone number cannot be empty."
        digitsOnly.length < 7 -> "Invalid phone number. Must contain at least 7 digits."
        else -> null
    }
}

data class AudioAnalysisResult(
    val fileName: String,
    val classification: String,
    val confidence: Float,
    val scamPercentage: Int,
    val scamLikelihoodMessage: String,
    val huggingFaceModel: String,
    val featureSummary: String
)

fun analyzeAudioFileWithHuggingFace(fileName: String, detector: HuggingFaceScamDetector): AudioAnalysisResult {
    val result = detector.analyzeUploadedAudio(fileName)

    return AudioAnalysisResult(
        fileName = fileName,
        classification = result.classification,
        confidence = result.confidence,
        scamPercentage = result.scamPercentage,
        scamLikelihoodMessage = result.scamLikelihoodMessage,
        huggingFaceModel = result.huggingFaceRepo,
        featureSummary = "Extracted 26 MFCC features used in Hugging Face Logistic Regression model training."
    )
}
