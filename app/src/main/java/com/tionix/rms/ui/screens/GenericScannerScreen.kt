package com.tionix.rms.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tionix.rms.core.common.UiState
import com.tionix.rms.core.ui.components.BarcodeInput
import com.tionix.rms.core.ui.components.PrimaryButton
import com.tionix.rms.core.ui.components.ScannerStatus
import com.tionix.rms.features.workflow.WorkflowRegistry
import com.tionix.rms.features.workflow.WorkflowViewModel
import com.tionix.rms.model.ScanStep
import com.tionix.rms.model.WorkflowType

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GenericScannerScreen(
    workflowType: WorkflowType,
    viewModel: WorkflowViewModel,
    onComplete: () -> Unit,
    onBack: () -> Unit
) {
    LaunchedEffect(workflowType) {
        viewModel.setWorkflowType(workflowType)
    }

    val uiState by viewModel.uiState.collectAsState()
    val currentStepIdx by viewModel.currentStepIndex.collectAsState()
    val isConnected by viewModel.scannerConnected.collectAsState()

    val config = remember(workflowType) {
        WorkflowRegistry.configs[workflowType]
    }

    if (config == null) return

    val currentStep = config.steps.getOrNull(currentStepIdx) ?: ScanStep.BOX_SCAN

    var simulatedBarcode by remember { mutableStateOf("") }
    var statusMessage by remember { mutableStateOf("") }
    var isError by remember { mutableStateOf(false) }

    // Scanner Sweep Line Animation
    val infiniteTransition = rememberInfiniteTransition(label = "scannerSweep")
    val sweepOffsetY by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 180f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "sweepOffset"
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(text = "RMS Workflow", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color(0xFF0B192C),
                    titleContentColor = Color.White
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(Color(0xFFF8FAFC))
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Operator / Destination Pill cards
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Card(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE2E8F0))
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text("OPERATOR", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color(0xFF64748B))
                        Spacer(modifier = Modifier.height(2.dp))
                        Text("Marcus V. Her...", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color(0xFF0F172A))
                    }
                }
                Card(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE2E8F0))
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text("DESTINATION", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color(0xFF64748B))
                        Spacer(modifier = Modifier.height(2.dp))
                        Text("Loading Dock...", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color(0xFF0F172A))
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Step status
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "CURRENT WORKFLOW: ${config.title}",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF64748B)
                )
                Text(
                    text = "Step ${currentStepIdx + 1} of ${config.steps.size}",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF1E3A8A)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Main Active Scanning Target Window (Blue box)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color(0xFF1E3A8A)),
                contentAlignment = Alignment.Center
            ) {
                // Background sweeping laser line
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(2.dp)
                        .offset(y = (sweepOffsetY - 90).dp)
                        .background(Color(0xFF10B981))
                )

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        Icons.Default.QrCodeScanner,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(56.dp)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        "Align barcode inside window to scan",
                        color = Color.White.copy(alpha = 0.8f),
                        fontSize = 13.sp
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    ScannerStatus(isConnected = isConnected)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Barcode simulator input
            BarcodeInput(
                value = simulatedBarcode,
                onValueChange = { simulatedBarcode = it },
                onScanSimulated = {
                    val success = viewModel.simulateScan(simulatedBarcode)
                    if (success) {
                        statusMessage = "Scanned: $simulatedBarcode"
                        isError = false
                        simulatedBarcode = ""
                    } else {
                        statusMessage = if (simulatedBarcode.isBlank()) "Barcode cannot be empty!" else "Duplicate or invalid scan!"
                        isError = true
                    }
                },
                label = "Scan / Enter ${currentStep.name.replace("_", " ")}"
            )

            AnimatedVisibility(
                visible = statusMessage.isNotEmpty(),
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically()
            ) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = statusMessage,
                    color = if (isError) Color.Red else Color(0xFF10B981),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Scanned data list card
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE2E8F0))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Recent Scans",
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF0F172A)
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    when (val state = uiState) {
                        is UiState.Success -> {
                            val items = state.data[currentStep] ?: emptyList()
                            if (items.isEmpty()) {
                                Box(
                                    modifier = Modifier.fillMaxSize(),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text("No items scanned yet", color = Color(0xFF64748B))
                                }
                            } else {
                                LazyColumn(
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    items(items) { item ->
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .background(Color(0xFFF8FAFC), RoundedCornerShape(10.dp))
                                                .padding(12.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(Icons.Default.CheckCircle, contentDescription = null, tint = Color(0xFF10B981))
                                            Spacer(modifier = Modifier.width(12.dp))
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(text = item, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color(0xFF0F172A))
                                                Text(text = "Timestamp: 10:45:32 AM", fontSize = 11.sp, color = Color(0xFF64748B))
                                            }
                                            Surface(
                                                color = Color(0xFFEFF6FF),
                                                shape = RoundedCornerShape(6.dp)
                                            ) {
                                                Text(
                                                    text = "SUCCESS",
                                                    color = Color(0xFF1E3A8A),
                                                    fontSize = 10.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                        else -> {
                            Box(
                                modifier = Modifier.fillMaxSize(),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("No items scanned yet", color = Color(0xFF64748B))
                            }
                        }
                    }
                }
            }

            // Bottom action row: [Cancel]  [Scan]  [Submit]
            Spacer(modifier = Modifier.height(16.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedButton(
                    onClick = onBack,
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp),
                    shape = RoundedCornerShape(12.dp),
                    border = androidx.compose.foundation.BorderStroke(1.5.dp, Color(0xFF64748B))
                ) {
                    Icon(Icons.Default.Cancel, contentDescription = null, tint = Color(0xFF64748B))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Cancel", color = Color(0xFF64748B), fontWeight = FontWeight.Bold)
                }

                val itemsForCurrentStep = if (uiState is UiState.Success) {
                    (uiState as UiState.Success<Map<ScanStep, List<String>>>).data[currentStep] ?: emptyList()
                } else {
                    emptyList()
                }

                Button(
                    onClick = {
                        viewModel.advanceStep(onComplete)
                    },
                    enabled = itemsForCurrentStep.isNotEmpty(),
                    modifier = Modifier
                        .weight(1.2f)
                        .height(52.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1E3A8A))
                ) {
                    Icon(Icons.Default.Send, contentDescription = null, tint = Color.White)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (currentStepIdx < config.steps.size - 1) "Next" else "Submit",
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }
        }
    }
}
