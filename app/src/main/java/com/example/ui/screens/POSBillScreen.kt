package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Celebration
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.BillCalculationResult
import com.example.model.StudentProfile
import com.example.ui.components.CelebrationOverlay
import com.example.ui.components.MandatoryDisclaimerCard
import com.example.ui.components.POSMachineReceipt
import com.example.ui.theme.CobaltBlue
import com.example.ui.theme.PureWhite
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun POSBillScreen(
    student: StudentProfile,
    billResult: BillCalculationResult,
    onBack: () -> Unit,
    onExploreSchemes: () -> Unit
) {
    BackHandler { onBack() }

    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    // Celebration state: triggers ONLY when savings > 0 and after printing concludes (PRD Section 7.5)
    var showCelebration by remember { mutableStateOf(false) }
    var hasCelebrated by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Interactive POS Fee Bill",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    if (billResult.totalEstimatedSavings > 0) {
                        IconButton(onClick = { showCelebration = true }) {
                            Icon(
                                imageVector = Icons.Default.Celebration,
                                contentDescription = "Replay Savings Celebration",
                                tint = Color(0xFFEAB308)
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = PureWhite)
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = Color(0xFF0B132B) // Sleek dark stage for POS Terminal contrast
    ) { innerPadding ->
        Box(modifier = Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 12.dp)
                    .testTag("pos_bill_screen_root"),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // POS Terminal with Emerging Receipt
                POSMachineReceipt(
                    student = student,
                    billResult = billResult,
                    onPrintingFinished = {
                        // PRD Section 7.5: Only trigger celebration when savings > 0
                        if (billResult.totalEstimatedSavings > 0 && !hasCelebrated) {
                            showCelebration = true
                            hasCelebrated = true
                        }
                    }
                )

                Spacer(modifier = Modifier.height(24.dp))

                // Bottom Action Buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedButton(
                        onClick = onBack,
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = PureWhite),
                        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF64748B))
                    ) {
                        Text("Back to Results")
                    }

                    Button(
                        onClick = onExploreSchemes,
                        modifier = Modifier
                            .weight(1.3f)
                            .height(50.dp)
                            .testTag("explore_schemes_from_bill_button"),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = CobaltBlue)
                    ) {
                        Icon(imageVector = Icons.Default.List, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Explore Schemes", fontWeight = FontWeight.Bold)
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Mandatory Global Disclaimer Card (PRD Section 11)
                MandatoryDisclaimerCard(includeEstimateNotice = true)

                Spacer(modifier = Modifier.height(24.dp))
            }

            // Full-screen Celebration overlay when savings > 0
            if (showCelebration) {
                CelebrationOverlay(
                    savedAmount = billResult.totalEstimatedSavings,
                    onDismiss = { showCelebration = false }
                )
            }
        }
    }
}
