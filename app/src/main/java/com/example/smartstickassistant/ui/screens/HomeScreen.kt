package com.example.smartstickassistant.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.smartstickassistant.ui.MainViewModel

import androidx.compose.ui.res.painterResource
import com.example.smartstickassistant.R

@Composable
fun HomeScreen(
    viewModel: MainViewModel,
    onNavigateToSettings: () -> Unit
) {
    val isDetectionActive by viewModel.isDetectionActive
    val appMode by viewModel.appMode
    val currentDetections by viewModel.currentDetections.collectAsState()
    val lastStickData by viewModel.lastStickData.collectAsState()
    val isStickConnected by viewModel.isStickConnected.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // 1. Status and Mode
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(8.dp),
            color = if (isDetectionActive) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant
        ) {
            Row(
                modifier = Modifier.padding(12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.app_logo),
                    contentDescription = null,
                    modifier = Modifier.size(44.dp),
                    tint = Color.Unspecified
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (isDetectionActive) "ACTIVE" else "STANDBY",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(text = "Mode: ${appMode.name}", fontSize = 14.sp)
                }
                if (appMode == MainViewModel.AppMode.STICK) {
                    Text(
                        text = if (isStickConnected) "Connected" else "Disconnected",
                        color = if (isStickConnected) Color.Green else Color.Red,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        // 2. Camera Preview / Visual Area
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .background(Color.Black, RoundedCornerShape(12.dp))
        ) {
            if (appMode == MainViewModel.AppMode.APP) {
                CameraView(onFrameCaptured = { bitmap, rotation ->
                    viewModel.onFrameCaptured(bitmap, rotation)
                })
            } else {
                Text(
                    "Stick Mode Active",
                    modifier = Modifier.align(Alignment.Center),
                    color = Color.White
                )
            }
        }

        // 3. Info / Log Box (Small box under camera)
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .height(100.dp),
            shape = RoundedCornerShape(8.dp),
            color = Color(0xFF1E1E1E)
        ) {
            Column(
                modifier = Modifier.padding(8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                if (appMode == MainViewModel.AppMode.APP) {
                    if (currentDetections.isEmpty()) {
                        Text("Searching for objects...", color = Color.Gray)
                    } else {
                        currentDetections.take(2).forEach { detection ->
                            Text(
                                "${detection.label.uppercase()}: ${(detection.score * 100).toInt()}%",
                                color = Color.Yellow,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                } else {
                    lastStickData?.let { data ->
                        Text(data.`object`.uppercase(), color = Color.Cyan, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                        Text(data.distance, color = Color.White)
                    } ?: Text("Waiting for stick data...", color = Color.Gray)
                }
            }
        }

        // 4. Accessible Control Buttons
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = { viewModel.toggleDetection() },
                    modifier = Modifier.weight(1f).height(80.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isDetectionActive) Color.Red else Color(0xFF4CAF50)
                    )
                ) {
                    Text(if (isDetectionActive) "STOP" else "START", fontSize = 20.sp, fontWeight = FontWeight.Bold)
                }

                Button(
                    onClick = { viewModel.setMode(if (appMode == MainViewModel.AppMode.APP) MainViewModel.AppMode.STICK else MainViewModel.AppMode.APP) },
                    modifier = Modifier.weight(1f).height(80.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("MODE", fontSize = 20.sp, fontWeight = FontWeight.Bold)
                }
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = { viewModel.sendSos() },
                    modifier = Modifier.weight(1f).height(60.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF9800))
                ) {
                    Text("SOS", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                }

                Button(
                    onClick = onNavigateToSettings,
                    modifier = Modifier.weight(1f).height(60.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("SETTINGS", fontSize = 18.sp)
                }
            }
        }
    }
}
