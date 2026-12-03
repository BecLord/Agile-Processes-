package com.example.scamshield

import android.content.Context
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.scamshield.data.AdminMessage
import com.example.scamshield.data.AppDatabase
import com.example.scamshield.data.BlockedCall
import com.example.scamshield.data.UserManager
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun ContactAdminScreen(
    context: Context,
    modifier: Modifier = Modifier
) {
    val database = AppDatabase.getDatabase(context)
    val scope = rememberCoroutineScope()

    val adminMessages by database.adminMessageDao().getAllMessages().collectAsStateWithLifecycle(initialValue = emptyList())

    var selectedTab by remember { mutableIntStateOf(0) }
    var message by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var confirmationMessage by remember { mutableStateOf<String?>(null) }

    val maxMessageLength = 500

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = "Contact Admin & Inbox",
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(12.dp))

        TabRow(selectedTabIndex = selectedTab) {
            Tab(
                selected = selectedTab == 0,
                onClick = { selectedTab = 0 },
                text = { Text("Send Message") }
            )
            Tab(
                selected = selectedTab == 1,
                onClick = { selectedTab = 1 },
                text = { Text("Admin Inbox (${adminMessages.size})") }
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (selectedTab == 0) {
            // User Story #9: Send Message to Admin Form
            OutlinedTextField(
                value = message,
                onValueChange = { newMessage ->
                    if (newMessage.length <= maxMessageLength) {
                        message = newMessage
                        errorMessage = null
                    } else {
                        errorMessage = "Message cannot exceed $maxMessageLength characters."
                    }
                },
                label = { Text("Your message") },
                supportingText = { Text("${message.length}/$maxMessageLength characters") },
                isError = errorMessage != null,
                modifier = Modifier.fillMaxWidth()
            )

            errorMessage?.let { error ->
                Text(
                    text = error,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = {
                    val validationError = validateMessage(message)

                    if (validationError != null) {
                        errorMessage = validationError
                        confirmationMessage = null
                    } else {
                        val senderUsername = UserManager.currentUser?.username ?: "mobile_user"
                        scope.launch {
                            database.adminMessageDao().insertMessage(
                                AdminMessage(
                                    userId = senderUsername,
                                    message = message.trim(),
                                    timestampMillis = System.currentTimeMillis(),
                                    status = "SENT"
                                )
                            )

                            message = ""
                            confirmationMessage = "Your message has been sent to the admin!"
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Submit Message")
            }

            confirmationMessage?.let { confirmation ->
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = confirmation,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        } else {
            // User Story #9: Admin Inbox (Submitted messages visible in admin inbox)
            if (adminMessages.isEmpty()) {
                Text(
                    text = "No submitted messages in the Admin Inbox.",
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(vertical = 16.dp)
                )
            } else {
                LazyColumn(modifier = Modifier.fillMaxSize()) {
                    items(adminMessages) { msg ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 6.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = "From: ${msg.userId}",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = msg.status,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = msg.message,
                                    style = MaterialTheme.typography.bodyMedium
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = formatDateTime(msg.timestampMillis),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

fun validateMessage(message: String): String? {
    return when {
        message.isBlank() -> "Message cannot be empty."
        message.length > 500 -> "Message cannot exceed 500 characters."
        containsInappropriateContent(message) -> "Message contains inappropriate content."
        else -> null
    }
}

fun containsInappropriateContent(message: String): Boolean {
    val blockedWords = listOf("spam", "abuse", "offensive")
    return blockedWords.any { message.lowercase().contains(it) }
}

@Composable
fun ScamCallLogScreen(
    context: Context,
    modifier: Modifier = Modifier
) {
    val database = AppDatabase.getDatabase(context)
    val blockedCalls by database
        .blockedCallDao()
        .getAllBlockedCalls()
        .collectAsStateWithLifecycle(initialValue = emptyList())

    var selectedCall by remember { mutableStateOf<BlockedCall?>(null) }
    var searchQuery by remember { mutableStateOf("") }

    val filteredCalls = remember(blockedCalls, searchQuery) {
        if (searchQuery.isBlank()) {
            blockedCalls
        } else {
            blockedCalls.filter { call ->
                call.phoneNumber.contains(searchQuery, ignoreCase = true) ||
                        call.classification.contains(searchQuery, ignoreCase = true)
            }
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = "Scam Call Log",
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            label = { Text("Search by phone number or reason") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(12.dp))

        if (filteredCalls.isEmpty()) {
            Text("No blocked scam calls found.")
        } else {
            LazyColumn {
                items(filteredCalls) { call ->
                    BlockedCallItem(
                        call = call,
                        onViewDetails = { selectedCall = call }
                    )
                    HorizontalDivider()
                }
            }
        }
    }

    selectedCall?.let { call ->
        CallDetailsDialog(
            call = call,
            onDismiss = { selectedCall = null }
        )
    }
}

@Composable
fun BlockedCallItem(
    call: BlockedCall,
    onViewDetails: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
    ) {
        Text(
            text = formatPhoneNumber(call.phoneNumber),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )

        Text(
            text = formatDateTime(call.timestampMillis),
            style = MaterialTheme.typography.bodyMedium
        )

        val percent = (call.classificationConfidence * 100).toInt()
        val likelihoodMessage = "$percent% likely to be a scam call"

        Text(
            text = "🔴 $likelihoodMessage (${call.classification})",
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.error
        )

        TextButton(onClick = onViewDetails) {
            Text("View Details")
        }
    }
}

@Composable
fun CallDetailsDialog(
    call: BlockedCall,
    onDismiss: () -> Unit
) {
    val percent = (call.classificationConfidence * 100).toInt()
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Call Details") },
        text = {
            Column {
                Text("Phone Number: ${formatPhoneNumber(call.phoneNumber)}", fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(8.dp))
                com.example.scamshield.ui.ScamRiskMeter(scamPercentage = percent)
                Spacer(modifier = Modifier.height(8.dp))
                Text("Date & Time: ${formatDateTime(call.timestampMillis)}")
                Text("Classification: ${call.classification}")
                Text("Hugging Face Model: Ibrahim2017/scam-shield-logistic-regression")
                Text("Duration: ${call.durationSeconds} seconds")
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Close")
            }
        }
    )
}

fun formatPhoneNumber(phoneNumber: String): String {
    return phoneNumber
}

fun formatDateTime(timestampMillis: Long): String {
    val formatter = SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault())
    return formatter.format(Date(timestampMillis))
}
