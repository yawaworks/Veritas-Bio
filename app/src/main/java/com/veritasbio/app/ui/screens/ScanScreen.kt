package com.veritasbio.app.ui.screens

import android.Manifest
import android.graphics.Bitmap
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.unit.dp
import com.veritasbio.app.viewmodel.MediScanViewModel
import com.veritasbio.app.viewmodel.ScanUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScanScreen(
    viewModel: MediScanViewModel,
    onMatched: (Long) -> Unit,
    onBack: () -> Unit
) {
    val scanState by viewModel.scanState.collectAsState()
    var capturedBitmap by remember { mutableStateOf<Bitmap?>(null) }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview()
    ) { bitmap ->
        if (bitmap != null) {
            capturedBitmap = bitmap
            viewModel.processScannedImage(bitmap)
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) cameraLauncher.launch(null)
    }

    LaunchedEffect(scanState) {
        val state = scanState
        if (state is ScanUiState.Matched) {
            onMatched(state.medicineId)
            viewModel.resetScanState()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Scan Medicine") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier.padding(padding).fillMaxSize().padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            capturedBitmap?.let { bmp ->
                Image(
                    bitmap = bmp.asImageBitmap(),
                    contentDescription = "Captured medicine package",
                    modifier = Modifier.height(220.dp)
                )
                Spacer(Modifier.height(16.dp))
            }

            when (val state = scanState) {
                is ScanUiState.Processing -> {
                    CircularProgressIndicator()
                    Spacer(Modifier.height(8.dp))
                    Text("Reading label…")
                }
                is ScanUiState.NoMatch -> {
                    Text(
                        "Couldn't confidently match this to a known medicine.",
                        style = MaterialTheme.typography.bodyLarge
                    )
                    Text(
                        "OCR read: \"${state.ocrText.take(120)}\"",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                is ScanUiState.Error -> {
                    Text(
                        "Something went wrong: ${state.message}",
                        color = MaterialTheme.colorScheme.error
                    )
                }
                else -> {
                    Text(
                        "Point your camera at the medicine package and capture a clear photo of the name and dosage.",
                        style = MaterialTheme.typography.bodyLarge,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )
                }
            }

            Spacer(Modifier.height(24.dp))

            Button(onClick = { permissionLauncher.launch(Manifest.permission.CAMERA) }) {
                Icon(Icons.Default.CameraAlt, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text(if (capturedBitmap == null) "Open Camera" else "Retake Photo")
            }
        }
    }
}
