package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Print
import androidx.compose.material3.Divider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.engine.ScholarshipMatchingEngine
import com.example.model.BillCalculationResult
import com.example.model.StudentProfile
import com.example.ui.theme.MoneyGreen
import com.example.ui.theme.POSBezel
import com.example.ui.theme.POSChassisDark
import com.example.ui.theme.POSScreenGreen
import com.example.ui.theme.POSScreenGreenText
import com.example.ui.theme.ReceiptBorder
import com.example.ui.theme.ReceiptPaper
import com.example.ui.theme.ReceiptText
import com.example.ui.theme.SoftBlack
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun POSMachineReceipt(
    student: StudentProfile,
    billResult: BillCalculationResult,
    onPrintingFinished: () -> Unit,
    modifier: Modifier = Modifier
) {
    // Printing stages:
    // 0: Header & Student info
    // 1: Fee breakdown
    // 2: Total academic fees
    // 3..N: Each scholarship deduction line
    // N+1: Final amount to pay & disclaimers
    val totalDeductionSteps = billResult.matchedSchemes.size
    var currentPrintStep by remember { mutableIntStateOf(0) }
    var displayedBalance by remember { mutableIntStateOf(billResult.totalAcademicFees) }

    val receiptSlideProgress = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        receiptSlideProgress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 600, easing = FastOutSlowInEasing)
        )
        // Step 0: Header (200ms)
        delay(300)
        currentPrintStep = 1

        // Step 1: Fee breakdown (500ms)
        delay(600)
        currentPrintStep = 2

        // Step 2: Total fees (500ms)
        delay(600)
        currentPrintStep = 3

        // Step 3+: Each deduction line one by one
        var runningBal = billResult.totalAcademicFees
        for (i in billResult.matchedSchemes.indices) {
            delay(700)
            runningBal -= billResult.matchedSchemes[i].estimatedAmount
            displayedBalance = maxOf(0, runningBal)
            currentPrintStep = 4 + i
        }

        delay(600)
        currentPrintStep = 100 // Final amount & completion
        onPrintingFinished()
    }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .fillMaxWidth()
            .testTag("pos_machine_container")
    ) {
        // --- 1. Realistic POS Machine Header & Terminal Housing ---
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
                .background(POSChassisDark)
                .border(2.dp, POSBezel, RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
                .padding(16.dp)
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                // POS Brand & Status LED
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(10.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF22C55E))
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "SM-POS v2.4",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = Color(0xFF94A3B8),
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.sp
                            )
                        )
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Print,
                            contentDescription = "Printing",
                            tint = if (currentPrintStep >= 100) Color(0xFF22C55E) else POSScreenGreenText,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (currentPrintStep >= 100) "RECEIPT PRINTED" else "PRINTING BILL...",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = if (currentPrintStep >= 100) Color(0xFF22C55E) else POSScreenGreenText,
                                fontWeight = FontWeight.SemiBold
                            )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Terminal LCD Status Screen
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(POSScreenGreen)
                        .border(1.dp, Color(0xFF14532D), RoundedCornerShape(8.dp))
                        .padding(horizontal = 14.dp, vertical = 10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "RUNNING BALANCE",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = Color(0xFF86EFAC),
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                            Text(
                                text = "₹${ScholarshipMatchingEngine.formatInr(displayedBalance)}",
                                style = MaterialTheme.typography.titleLarge.copy(
                                    color = POSScreenGreenText,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontFamily = FontFamily.Monospace
                                )
                            )
                        }

                        if (billResult.totalEstimatedSavings > 0) {
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = "TOTAL SAVINGS",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        color = Color(0xFF86EFAC),
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                )
                                Text(
                                    text = "-₹${ScholarshipMatchingEngine.formatInr(billResult.totalEstimatedSavings)}",
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        color = Color(0xFFFDE047),
                                        fontWeight = FontWeight.Bold,
                                        fontFamily = FontFamily.Monospace
                                    )
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Receipt Dispenser Mouth / Tear Slot
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(Color(0xFF020617))
                )
            }
        }

        // --- 2. Printable Paper Receipt Emerging from POS Machine ---
        Box(
            modifier = Modifier
                .fillMaxWidth(0.96f)
                .shadow(12.dp, RoundedCornerShape(bottomStart = 8.dp, bottomEnd = 8.dp))
                .background(ReceiptPaper)
                .border(1.dp, ReceiptBorder, RoundedCornerShape(bottomStart = 8.dp, bottomEnd = 8.dp))
                .padding(horizontal = 20.dp, vertical = 20.dp)
                .testTag("printable_bill_receipt")
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                // Receipt Header
                Text(
                    text = "SCHOLARMATCH OFFICIAL FEE BILL",
                    style = MaterialTheme.typography.titleMedium.copy(
                        color = ReceiptText,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace,
                        letterSpacing = 0.5.sp
                    ),
                    textAlign = TextAlign.Center
                )
                Text(
                    text = "ESTIMATED TUITION & SCHOLARSHIP STATEMENT",
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = Color(0xFF64748B),
                        fontFamily = FontFamily.Monospace
                    ),
                    textAlign = TextAlign.Center
                )

                val dateStr = remember {
                    SimpleDateFormat("dd-MMM-yyyy • HH:mm:ss", Locale.ENGLISH).format(Date())
                }
                Text(
                    text = dateStr,
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = Color(0xFF94A3B8),
                        fontFamily = FontFamily.Monospace,
                        fontSize = 10.sp
                    ),
                    modifier = Modifier.padding(top = 2.dp)
                )

                ReceiptDottedDivider()

                // Student Details (PRD Section 7.2)
                ReceiptSectionHeader(title = "STUDENT & COLLEGE DETAILS")
                ReceiptRow(label = "STUDENT NAME", value = student.fullName.ifBlank { "Student Candidate" })
                ReceiptRow(label = "COLLEGE", value = student.collegeName)
                ReceiptRow(label = "COURSE", value = student.courseName)
                ReceiptRow(label = "YEAR OF STUDY", value = student.yearOfStudy)
                ReceiptRow(label = "CATEGORY", value = student.category)

                ReceiptDottedDivider()

                // Fee Breakdown (PRD Section 7.2)
                AnimatedVisibility(
                    visible = currentPrintStep >= 1,
                    enter = expandVertically() + fadeIn()
                ) {
                    Column {
                        ReceiptSectionHeader(title = "COLLEGE ACADEMIC FEES BREAKDOWN")
                        ReceiptRow(
                            label = "Tuition Fee",
                            value = "₹${ScholarshipMatchingEngine.formatInr(billResult.academicFeeBreakdown.tuitionFee)}"
                        )
                        ReceiptRow(
                            label = "Examination Fee",
                            value = "₹${ScholarshipMatchingEngine.formatInr(billResult.academicFeeBreakdown.examFee)}"
                        )
                        ReceiptRow(
                            label = "Other Academic Fees",
                            value = "₹${ScholarshipMatchingEngine.formatInr(billResult.academicFeeBreakdown.otherFees)}"
                        )
                        if (billResult.academicFeeBreakdown.lastVerifiedDate.isNotBlank()) {
                            Text(
                                text = "* College fees verified as of: ${billResult.academicFeeBreakdown.lastVerifiedDate}",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = Color(0xFF64748B),
                                    fontSize = 10.sp,
                                    fontFamily = FontFamily.Monospace
                                ),
                                modifier = Modifier.padding(vertical = 2.dp)
                            )
                        }
                    }
                }

                // TOTAL ACADEMIC FEES (PRD Section 7.2)
                AnimatedVisibility(
                    visible = currentPrintStep >= 2,
                    enter = expandVertically() + fadeIn()
                ) {
                    Column {
                        ReceiptDottedDivider()
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Color(0xFFF1F5F9))
                                .padding(vertical = 6.dp, horizontal = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "TOTAL ACADEMIC FEES",
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = FontFamily.Monospace,
                                    color = SoftBlack
                                )
                            )
                            Text(
                                text = "₹${ScholarshipMatchingEngine.formatInr(billResult.totalAcademicFees)}",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = FontFamily.Monospace,
                                    color = SoftBlack
                                )
                            )
                        }

                        // Explicit notice that hostel fee is separate (PRD Principle 3)
                        Text(
                            text = billResult.hostelFeeSeparateNotice,
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = Color(0xFFB45309),
                                fontWeight = FontWeight.Medium,
                                fontSize = 10.sp,
                                fontFamily = FontFamily.Monospace
                            ),
                            modifier = Modifier.padding(top = 4.dp, bottom = 4.dp)
                        )
                    }
                }

                // Scholarship Deductions (PRD Section 7.3)
                if (billResult.matchedSchemes.isNotEmpty()) {
                    AnimatedVisibility(
                        visible = currentPrintStep >= 3,
                        enter = expandVertically() + fadeIn()
                    ) {
                        Column {
                            ReceiptDottedDivider()
                            ReceiptSectionHeader(title = "MATCHED SCHOLARSHIP DEDUCTIONS")

                            for (i in billResult.matchedSchemes.indices) {
                                val item = billResult.matchedSchemes[i]
                                val isVisible = currentPrintStep >= 4 + i
                                AnimatedVisibility(
                                    visible = isVisible,
                                    enter = expandVertically() + fadeIn()
                                ) {
                                    Column(modifier = Modifier.padding(vertical = 4.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.Top
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = item.scheme.name,
                                                    style = MaterialTheme.typography.bodySmall.copy(
                                                        fontWeight = FontWeight.SemiBold,
                                                        color = SoftBlack,
                                                        fontFamily = FontFamily.Monospace
                                                    )
                                                )
                                                Text(
                                                    text = "Provider: ${item.scheme.provider}",
                                                    style = MaterialTheme.typography.labelSmall.copy(
                                                        color = Color(0xFF64748B),
                                                        fontSize = 10.sp,
                                                        fontFamily = FontFamily.Monospace
                                                    )
                                                )
                                            }
                                            Text(
                                                text = "-₹${ScholarshipMatchingEngine.formatInr(item.estimatedAmount)}",
                                                style = MaterialTheme.typography.bodyMedium.copy(
                                                    fontWeight = FontWeight.Bold,
                                                    color = MoneyGreen,
                                                    fontFamily = FontFamily.Monospace
                                                )
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                } else {
                    AnimatedVisibility(visible = currentPrintStep >= 3) {
                        Column {
                            ReceiptDottedDivider()
                            Text(
                                text = "No scholarship schemes matched current criteria.",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    color = Color(0xFF64748B),
                                    fontFamily = FontFamily.Monospace
                                ),
                                modifier = Modifier.padding(vertical = 6.dp)
                            )
                        }
                    }
                }

                // Final Amount To Pay (PRD Section 7.4)
                AnimatedVisibility(
                    visible = currentPrintStep >= 100,
                    enter = expandVertically() + fadeIn()
                ) {
                    Column {
                        ReceiptDottedDivider()

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color(0xFFFEF3C7))
                                .padding(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = "AMOUNT TO PAY",
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            fontWeight = FontWeight.ExtraBold,
                                            fontFamily = FontFamily.Monospace,
                                            color = Color(0xFF78350F),
                                            letterSpacing = 0.5.sp
                                        )
                                    )
                                    if (billResult.totalEstimatedSavings > 0) {
                                        Text(
                                            text = "Net after scholarship savings",
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                color = Color(0xFF92400E),
                                                fontSize = 10.sp
                                            )
                                        )
                                    }
                                }

                                Text(
                                    text = "₹${ScholarshipMatchingEngine.formatInr(billResult.finalAmountToPay)}",
                                    style = MaterialTheme.typography.headlineMedium.copy(
                                        fontWeight = FontWeight.ExtraBold,
                                        fontFamily = FontFamily.Monospace,
                                        color = if (billResult.finalAmountToPay == 0) MoneyGreen else Color(0xFF92400E)
                                    ),
                                    modifier = Modifier.testTag("final_amount_to_pay_text")
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        // PRD Section 7.6 Required Disclaimers on Bill Screen
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Color(0xFFF8FAFC))
                                .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(6.dp))
                                .padding(10.dp)
                        ) {
                            Column {
                                Text(
                                    text = "DISCLAIMER NOTICE:",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF475569),
                                        fontFamily = FontFamily.Monospace
                                    )
                                )
                                Text(
                                    text = "• Estimated. Actual scholarship amounts and timing depend on the scheme and may be paid to you later.",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        color = Color(0xFF475569),
                                        fontSize = 10.sp,
                                        lineHeight = 14.sp
                                    )
                                )
                                Text(
                                    text = "• Rules and amounts change every year. Confirm on the official portal before applying.",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        color = Color(0xFF475569),
                                        fontSize = 10.sp,
                                        lineHeight = 14.sp
                                    ),
                                    modifier = Modifier.padding(top = 2.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        // Simulated Barcode Pattern at bottom of receipt
                        SimulatedBarcode(modifier = Modifier.fillMaxWidth().height(28.dp))
                        Text(
                            text = "* THANK YOU FOR USING SCHOLARMATCH *",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = Color(0xFF94A3B8),
                                fontFamily = FontFamily.Monospace,
                                fontSize = 9.sp
                            ),
                            modifier = Modifier.padding(top = 6.dp)
                        )
                    }
                }
            }
        }

        // Serrated Paper Edge Effect at Bottom
        SerratedEdge(
            modifier = Modifier
                .fillMaxWidth(0.96f)
                .height(10.dp)
        )
    }
}

@Composable
private fun ReceiptRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall.copy(
                color = Color(0xFF64748B),
                fontFamily = FontFamily.Monospace,
                fontSize = 12.sp
            ),
            modifier = Modifier.weight(1f)
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall.copy(
                fontWeight = FontWeight.SemiBold,
                color = SoftBlack,
                fontFamily = FontFamily.Monospace,
                fontSize = 12.sp
            ),
            textAlign = TextAlign.End,
            modifier = Modifier.weight(1.3f)
        )
    }
}

@Composable
private fun ReceiptSectionHeader(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.labelSmall.copy(
            color = Color(0xFF475569),
            fontWeight = FontWeight.Bold,
            fontFamily = FontFamily.Monospace,
            letterSpacing = 0.5.sp
        ),
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
    )
}

@Composable
private fun ReceiptDottedDivider() {
    Text(
        text = "- - - - - - - - - - - - - - - - - - - - - - - - - - - - - -",
        color = Color(0xFFCBD5E1),
        fontFamily = FontFamily.Monospace,
        fontSize = 11.sp,
        textAlign = TextAlign.Center,
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
    )
}

@Composable
private fun SimulatedBarcode(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val totalWidth = size.width
        val barCount = 48
        val barWidth = totalWidth / (barCount * 1.6f)
        var x = 0f
        for (i in 0 until barCount) {
            val isThick = (i % 3 == 0 || i % 7 == 0)
            val currentWidth = if (isThick) barWidth * 2f else barWidth
            drawRect(
                color = Color(0xFF334155),
                topLeft = androidx.compose.ui.geometry.Offset(x, 0f),
                size = androidx.compose.ui.geometry.Size(currentWidth, size.height)
            )
            x += currentWidth + barWidth
            if (x >= totalWidth) break
        }
    }
}

@Composable
private fun SerratedEdge(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val toothWidth = 14f
        val toothHeight = size.height
        val count = (size.width / toothWidth).toInt() + 1
        val path = Path().apply {
            moveTo(0f, 0f)
            for (i in 0 until count) {
                lineTo(i * toothWidth + (toothWidth / 2), toothHeight)
                lineTo((i + 1) * toothWidth, 0f)
            }
            close()
        }
        drawPath(path = path, color = ReceiptPaper)
    }
}
