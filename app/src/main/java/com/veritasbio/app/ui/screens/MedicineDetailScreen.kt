package com.veritasbio.app.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.veritasbio.app.data.MedicineReminder
import com.veritasbio.app.data.ScannedMedicine
import com.veritasbio.app.viewmodel.MediScanViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MedicineDetailScreen(
    medicineId: Long,
    viewModel: MediScanViewModel,
    onAddReminder: () -> Unit,
    onBack: () -> Unit
) {
    var medicine by remember { mutableStateOf<ScannedMedicine?>(null) }

    LaunchedEffect(medicineId) {
        medicine = viewModel.getMedicineOnce(medicineId)
    }

    val reminderFlow = remember(medicineId) { viewModel.remindersForMedicine(medicineId) }
    val reminders by reminderFlow.collectAsState(initial = emptyList())

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(medicine?.matchedName ?: "Medicine") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onAddReminder,
                text = { Text("Add Reminder") },
                icon = { Icon(Icons.Default.Add, contentDescription = null) }
            )
        }
    ) { padding ->
        Column(modifier = Modifier.padding(padding).fillMaxSize().padding(16.dp)) {
            val med = medicine
            if (med == null) {
                CircularProgressIndicator()
            } else {
                Text(med.matchedName, style = MaterialTheme.typography.headlineMedium)
                med.genericName?.let {
                    Text("Generic: $it", style = MaterialTheme.typography.bodyLarge)
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    "Match confidence: ${(med.matchConfidence * 100).toInt()}%",
                    style = MaterialTheme.typography.bodyMedium
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    "Raw OCR text: \"${med.rawOcrText.take(200)}\"",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(Modifier.height(24.dp))
                Text("Reminders", style = MaterialTheme.typography.titleLarge)
                Spacer(Modifier.height(8.dp))

                if (reminders.isEmpty()) {
                    Text(
                        "No reminders set for this medicine yet.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    LazyColumn {
                        items(reminders) { reminder ->
                            ReminderRow(reminder)
                        }
                    }
                }

                Spacer(Modifier.height(24.dp))
                Text(
                    "This is where Phase 2/3 features attach: food-drug interaction " +
                        "flags and cosmetic-ingredient conflict checks for this medicine.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun ReminderRow(reminder: MedicineReminder) {
    Card(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
        Row(
            modifier = Modifier.padding(12.dp).fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(
                    "%02d:%02d".format(reminder.hourOfDay, reminder.minute),
                    style = MaterialTheme.typography.titleMedium
                )
                Text(reminder.label, style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}
