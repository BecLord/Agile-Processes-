package com.example.scamshield

import android.content.Context
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.scamshield.data.AppDatabase
import com.example.scamshield.data.BlockedCall
import com.example.scamshield.data.UserManager
import com.example.scamshield.detection.HuggingFaceScamDetector
import com.example.scamshield.ui.AudioWaveformVisualizer
import com.example.scamshield.ui.ScamRiskMeter
import kotlinx.coroutines.launch

/**
 * DashboardScreen
 *
 * Visually pleasing, user-friendly security dashboard for Scam Shield.
 * Displays the app Logo, protection status, settings, and discrete model metrics link.
 */
@Composable
fun DashboardScreen(
    context: Context = LocalContext.current,
    onNavigateToViewScamCall: () -> Unit = {},
    onNavigateToModelComparison: () -> Unit = {},
    onLogout: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val database = AppDatabase.getDatabase(context)
    val scope = rememberCoroutineScope()
    val hfDetector = remember { HuggingFaceScamDetector() }

    // Screen States
    var showAddNumberDialog by remember { mutableStateOf(false) }
    var showNotificationAlert by remember { mutableStateOf(false) }
    var simulatedScamNumber by remember { mutableStateOf("+1 (800) 555-0199") }
    var simulatedScamLikelihood by remember { mutableStateOf("80% likely to be a scam call") }
    var simulatedPercentage by remember { mutableStateOf(80) }

    var analysisResultDialog by remember { mutableStateOf<AudioAnalysisResult?>(null) }
    var statusMessage by remember { mutableStateOf<String?>(null) }

    val audioPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        val rawName = uri?.lastPathSegment ?: "recording.wav"
        val fileName = when {
            rawName.contains("/") -> rawName.substringAfterLast("/")
            rawName.startsWith("raw:") -> rawName.substringAfter("raw:")
            else -> rawName
        }
        val displayName = if (fileName.contains(".")) fileName else "$fileName.wav"
        analysisResultDialog = analyzeAudioFileConsumer(displayName, hfDetector)
    }

    Box(
        modifier = modifier.fillMaxSize()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // HERO CARD: Protection Status with Centered App Logo & Status Badge
            ElevatedCard(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                elevation = CardDefaults.elevatedCardElevation(defaultElevation = 4.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Box(
                        modifier = Modifier.fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = Color.White,
                            shadowElevation = 2.dp,
                            modifier = Modifier.size(100.dp)
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.padding(10.dp)
                            ) {
                                Image(
                                    painter = painterResource(id = R.drawable.logo),
                                    contentDescription = "Scam Shield Logo",
                                    modifier = Modifier.fillMaxSize(),
                                    contentScale = ContentScale.Fit
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = "Your Phone is Protected",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )

                    val currentUser = UserManager.currentUser
                    if (currentUser != null) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Active User: ${currentUser.phoneNumber}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Active Protection Pill Badge (Theme Pink - No Green)
                    Surface(
                        color = MaterialTheme.colorScheme.primary,
                        shape = CircleShape
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(text = "🛡️", style = MaterialTheme.typography.labelSmall)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (UserManager.pushNotificationsOnly) "Bot Notification Alerts Active" else "Real-Time AI Shield Active",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            statusMessage?.let { msg ->
                ElevatedCard(
                    colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = msg,
                        modifier = Modifier.padding(14.dp),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
            }

            // CARD 1: Protection Settings
            ElevatedCard(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                elevation = CardDefaults.elevatedCardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Text(
                        text = "Protection Settings",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    // Mode 1: Auto-block
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.fillMaxWidth(0.78f)) {
                            Text("Block Scam Calls Automatically", style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold)
                            Text("Filter out suspicious numbers in real-time", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Switch(
                            checked = UserManager.autoBlockingEnabled && !UserManager.pushNotificationsOnly,
                            onCheckedChange = { isChecked ->
                                UserManager.autoBlockingEnabled = isChecked
                                if (isChecked) {
                                    UserManager.pushNotificationsOnly = false
                                }
                            }
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant)
                    Spacer(modifier = Modifier.height(12.dp))

                    // Mode 2: Receive Notification if it seems like a bot (instead of block)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.fillMaxWidth(0.78f)) {
                            Text("Receive Notification If Bot Detected", style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold)
                            Text("Alert me if a call seems like a bot (instead of blocking)", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Switch(
                            checked = UserManager.pushNotificationsOnly,
                            onCheckedChange = { isChecked ->
                                UserManager.pushNotificationsOnly = isChecked
                                if (isChecked) {
                                    UserManager.autoBlockingEnabled = false
                                }
                            }
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    OutlinedButton(
                        onClick = {
                            val testNumber = "+1 (888) ${(100..999).random()}-${(1000..9999).random()}"
                            val detectionResult = hfDetector.analyseCall(testNumber, null)

                            simulatedScamNumber = testNumber
                            simulatedPercentage = detectionResult.scamPercentage
                            simulatedScamLikelihood = "${detectionResult.scamPercentage}% likely to be a scam call"

                            if (UserManager.pushNotificationsOnly || !UserManager.autoBlockingEnabled) {
                                showNotificationAlert = true
                            } else {
                                scope.launch {
                                    database.blockedCallDao().insertBlockedCall(
                                        BlockedCall(
                                            phoneNumber = testNumber,
                                            timestampMillis = System.currentTimeMillis(),
                                            classificationConfidence = detectionResult.confidence,
                                            classification = "Scam Call Detected",
                                            durationSeconds = 14
                                        )
                                    )
                                    CallLogManager.logCall(testNumber, "Blocked Scam Call")
                                    statusMessage = "Blocked call from $testNumber ($simulatedScamLikelihood) automatically!"
                                }
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Test Call Simulation")
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // CARD 2: Analyze Call Recording
            ElevatedCard(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                elevation = CardDefaults.elevatedCardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Text(
                        text = "Analyze a Call Recording",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Select an audio file to analyze for AI voice features.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(14.dp))

                    Button(
                        onClick = { audioPickerLauncher.launch("audio/*") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Upload Audio File")
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Discrete Link to Model Comparison Tables & Confusion Matrix
            TextButton(
                onClick = onNavigateToModelComparison
            ) {
                Text(
                    text = "📊 View Model Performance & Confusion Matrix",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            TextButton(
                onClick = {
                    UserManager.logout()
                    onLogout()
                }
            ) {
                Text(text = "Sign Out", color = MaterialTheme.colorScheme.error)
            }

            Spacer(modifier = Modifier.height(48.dp))
        }

        // Floating Action Button
        FloatingActionButton(
            onClick = { showAddNumberDialog = true },
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = Color.White,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text = "+ Block Number", fontWeight = FontWeight.Bold)
            }
        }
    }

    // DIALOG 1: Add Scam Number Dialog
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
                            classification = "Scam Number ($reason)",
                            durationSeconds = 0
                        )
                    )
                    CallLogManager.logCall(number, reason)
                    statusMessage = "Added $number to block list!"
                    showAddNumberDialog = false
                }
            }
        )
    }

    // DIALOG 2: Scam Call Notification Alert Dialog
    if (showNotificationAlert) {
        AlertDialog(
            onDismissRequest = { showNotificationAlert = false },
            title = { Text("⚠️ Suspicious Call Alert") },
            text = {
                Column {
                    Text(
                        text = "Incoming call from $simulatedScamNumber",
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    ScamRiskMeter(scamPercentage = simulatedPercentage)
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
                            statusMessage = "Blocked $simulatedScamNumber successfully!"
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

    // DIALOG 3: Audio Voice Analysis Result Dialog
    val analysisResult = analysisResultDialog
    if (analysisResult != null) {
        AlertDialog(
            onDismissRequest = { analysisResultDialog = null },
            title = { Text("Voice Analysis Results") },
            text = {
                Column {
                    Text("File: ${analysisResult.fileName}", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(10.dp))
                    ScamRiskMeter(scamPercentage = analysisResult.scamPercentage)
                    Spacer(modifier = Modifier.height(10.dp))
                    AudioWaveformVisualizer(fileName = analysisResult.fileName)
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
        title = { Text("Add Scam Number") },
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
                    label = { Text("Reason (e.g., Robocall / Spam)") },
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

fun analyzeAudioFileConsumer(fileName: String, detector: HuggingFaceScamDetector): AudioAnalysisResult {
    val result = detector.analyzeUploadedAudio(fileName)

    // Sync detection to Firebase Firestore "aiDetections" collection so the admin website displays it in real time
    try {
        val firestore = com.google.firebase.firestore.FirebaseFirestore.getInstance()
        val detectionMap = mapOf(
            "dateDetected" to java.text.SimpleDateFormat("dd/MM/yyyy, HH:mm:ss", java.util.Locale.getDefault()).format(java.util.Date()),
            "recordingName" to fileName,
            "model" to HuggingFaceScamDetector.HUGGING_FACE_MODEL_NAME,
            "result" to result.classification,
            "confidence" to result.scamPercentage
        )
        firestore.collection("aiDetections").add(detectionMap)
    } catch (ignored: Exception) {
    }

    return AudioAnalysisResult(
        fileName = fileName,
        classification = result.classification,
        confidence = result.confidence,
        scamPercentage = result.scamPercentage,
        scamLikelihoodMessage = result.scamLikelihoodMessage,
        huggingFaceModel = "Scam Shield Security Engine",
        featureSummary = "Voice pattern analysis complete."
    )
}
