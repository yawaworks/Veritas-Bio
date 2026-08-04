package com.veritasbio.app.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.veritasbio.app.data.ScannedMedicine
import com.veritasbio.app.viewmodel.MediScanViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    viewModel: MediScanViewModel,
    onScanClick: () -> Unit,
    onRemindersClick: () -> Unit,
    onMedicineClick: (Long) -> Unit,
    onChatClick: () -> Unit
) {
    val medicines by viewModel.medicines.collectAsState(initial = emptyList())

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Veritas Bio") })
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onScanClick,
                icon = { Icon(Icons.Default.CameraAlt, contentDescription = null) },
                text = { Text("Scan Medicine") }
            )
        }
    ) { padding ->
        Column(modifier = Modifier.padding(padding).fillMaxSize().padding(16.dp)) {

            OutlinedButton(
                onClick = onRemindersClick,
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Default.Notifications, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("View Reminders")
            }

            Spacer(Modifier.height(8.dp))

            OutlinedButton(
                onClick = onChatClick,
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Default.Chat, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Ask MediBot")
            }

            Spacer(Modifier.height(16.dp))
            Text("Your Medicines", style = MaterialTheme.typography.titleLarge)
            Spacer(Modifier.height(8.dp))

            if (medicines.isEmpty()) {
                EmptyState()
            } else {
                LazyColumn {
                    items(medicines) { medicine ->
                        MedicineRow(medicine = medicine, onClick = { onMedicineClick(medicine.id) })
                    }
                }
            }
        }
    }
}

@Composable
private fun EmptyState() {
    Column(
        modifier = Modifier.fillMaxWidth().padding(top = 48.dp),
        horizontalAlignment = androidx.compose.ui.Alignment.CenterHorizontally
    ) {
        Text(
            "No medicines scanned yet.",
            style = MaterialTheme.typography.bodyLarge
        )
        Text(
            "Tap \"Scan Medicine\" to add your first one.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun MedicineRow(medicine: ScannedMedicine, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp)
            .clickable(onClick = onClick)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(medicine.matchedName, style = MaterialTheme.typography.titleMedium)
            medicine.genericName?.let {
                Text(it, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Text(
                "Match confidence: ${(medicine.matchConfidence * 100).toInt()}%",
                style = MaterialTheme.typography.labelLarge
            )
        }
    }
}