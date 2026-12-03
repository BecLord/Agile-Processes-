package com.example.scamshield

import android.content.Context
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.scamshield.data.AppDatabase
import com.example.scamshield.data.BlockedCall
import com.example.scamshield.ui.ScamRiskMeter
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * ScamCallLogScreen
 *
 * Dedicated screen for displaying blocked scam calls, call details, filter options,
 * and quick scam number registration.
 */
@Composable
fun ScamCallLogScreen(
    context: Context = LocalContext.current,
    onNavigateToCallDetails: (BlockedCall) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val database = AppDatabase.getDatabase(context)
    val scope = rememberCoroutineScope()

    val dbCalls by database
        .blockedCallDao()
        .getAllBlockedCalls()
        .collectAsState(initial = emptyList())

    // Combine Room DB calls with in-memory CallLogManager sample entries
    val allCalls = remember(dbCalls) {
        val sampleItems = CallLogManager.scamCalls.toList()
        val convertedMemoryCalls = sampleItems.mapIndexed { index, memoryItem ->
            BlockedCall(
                id = (1000 + index).toLong(),
                phoneNumber = memoryItem.phoneNumber,
                timestampMillis = System.currentTimeMillis() - (index * 3600000L),
                classificationConfidence = 0.85f,
                classification = memoryItem.reason,
                durationSeconds = 12
            )
        }
        (dbCalls + convertedMemoryCalls).distinctBy { it.phoneNumber }
    }

    var selectedCall by remember { mutableStateOf<BlockedCall?>(null) }
    var searchQuery by remember { mutableStateOf("") }
    var selectedFilter by remember { mutableStateOf("All") } // "All", "AI Scams", "High Risk"
    var showAddNumberDialog by remember { mutableStateOf(false) }

    val filteredCalls = remember(allCalls, searchQuery, selectedFilter) {
        allCalls.filter { call ->
            val matchesQuery = searchQuery.isBlank() ||
                    call.phoneNumber.contains(searchQuery, ignoreCase = true) ||
                    call.classification.contains(searchQuery, ignoreCase = true)

            val matchesFilter = when (selectedFilter) {
                "AI Scams" -> call.classification.contains("AI", ignoreCase = true) || call.classification.contains("Bot", ignoreCase = true)
                "High Risk" -> (call.classificationConfidence * 100) >= 70
                else -> true
            }

            matchesQuery && matchesFilter
        }
    }

    Box(
        modifier = modifier.fillMaxSize()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {
            Text(
                text = "🚨 Past Scam Calls",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Quick Stats Summary Row
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceAround
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(text = "${allCalls.size}", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                        Text(text = "Total Blocked", style = MaterialTheme.typography.labelSmall)
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "${allCalls.count { (it.classificationConfidence * 100) >= 70 }}",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.error
                        )
                        Text(text = "High Risk Scams", style = MaterialTheme.typography.labelSmall)
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Search Bar
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                label = { Text("Search by number or reason...") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Filter Chips Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf("All", "AI Scams", "High Risk").forEach { filter ->
                    FilterChip(
                        selected = selectedFilter == filter,
                        onClick = { selectedFilter = filter },
                        label = { Text(filter) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            if (filteredCalls.isEmpty()) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "No past scam calls found.",
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Button(onClick = {
                            val sampleNumber = "+1 (800) 555-0199"
                            scope.launch {
                                database.blockedCallDao().insertBlockedCall(
                                    BlockedCall(
                                        phoneNumber = sampleNumber,
                                        timestampMillis = System.currentTimeMillis(),
                                        classificationConfidence = 0.85f,
                                        classification = "AI Voice Scam Call",
                                        durationSeconds = 18
                                    )
                                )
                                CallLogManager.logCall(sampleNumber, "AI Voice Scam Call")
                            }
                        }) {
                            Text("Add Sample Scam Call")
                        }
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(filteredCalls) { call ->
                        Card(
                            onClick = { selectedCall = call },
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f))
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = call.phoneNumber,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = formatCallTime(call.timestampMillis),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }

                                Spacer(modifier = Modifier.height(8.dp))

                                val percent = (call.classificationConfidence * 100).toInt()
                                ScamRiskMeter(scamPercentage = percent)
                            }
                        }
                    }
                }
            }
        }

        FloatingActionButton(
            onClick = { showAddNumberDialog = true },
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = androidx.compose.ui.graphics.Color.White,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp)
        ) {
            Text(text = "+ Block Number", modifier = Modifier.padding(horizontal = 16.dp), fontWeight = FontWeight.Bold)
        }
    }

    // Call Details Dialog
    selectedCall?.let { call ->
        CallLogDetailsModal(
            call = call,
            onInspectDetails = { inspectCall ->
                selectedCall = null
                onNavigateToCallDetails(inspectCall)
            },
            onDismiss = { selectedCall = null }
        )
    }

    // Add Scam Number Dialog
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
                            classification = "Manual Block ($reason)",
                            durationSeconds = 0
                        )
                    )
                    CallLogManager.logCall(number, reason)
                    showAddNumberDialog = false
                }
            }
        )
    }
}

@Composable
fun CallLogDetailsModal(
    call: BlockedCall,
    onInspectDetails: (BlockedCall) -> Unit = {},
    onDismiss: () -> Unit
) {
    val percent = (call.classificationConfidence * 100).toInt()
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Past Scam Call Details") },
        text = {
            Column {
                Text("Phone Number: ${call.phoneNumber}", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                Spacer(modifier = Modifier.height(8.dp))
                ScamRiskMeter(scamPercentage = percent)
                Spacer(modifier = Modifier.height(8.dp))
                Text("Date & Time: ${formatCallTime(call.timestampMillis)}")
                Text("Classification: ${call.classification}")
                Text("Call Duration: ${call.durationSeconds} seconds")
            }
        },
        confirmButton = {
            Button(onClick = {
                onDismiss()
                onInspectDetails(call)
            }) {
                Text("Inspect Waveform")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Close")
            }
        }
    )
}

fun formatCallTime(timestampMillis: Long): String {
    val formatter = SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault())
    return formatter.format(Date(timestampMillis))
}
