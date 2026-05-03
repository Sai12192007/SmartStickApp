package com.example.smartstickassistant.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.smartstickassistant.ui.MainViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    viewModel: MainViewModel,
    onNavigateBack: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Settings") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .padding(16.dp)
                .fillMaxSize()
        ) {
            Text("Voice Speed", style = MaterialTheme.typography.titleMedium)
            Slider(
                value = viewModel.ttsSpeed.value,
                onValueChange = { viewModel.ttsSpeed.value = it },
                valueRange = 0.5f..2.0f,
                modifier = Modifier.fillMaxWidth()
            )
            Text("Speed: ${String.format("%.1f", viewModel.ttsSpeed.value)}x")

            Spacer(modifier = Modifier.height(24.dp))

            Text("Smart Stick Connection", style = MaterialTheme.typography.titleMedium)
            TextField(
                value = viewModel.stickIp.value,
                onValueChange = { viewModel.stickIp.value = it },
                label = { Text("IP Address") },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(8.dp))
            TextField(
                value = viewModel.stickPort.value.toString(),
                onValueChange = { viewModel.stickPort.value = it.toIntOrNull() ?: 5000 },
                label = { Text("Port") },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(16.dp))
            Button(
                onClick = { viewModel.connectToStick() },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Test Connection")
            }
        }
    }
}
