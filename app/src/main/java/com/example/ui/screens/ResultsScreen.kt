package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Celebration
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.SearchOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.engine.ScholarshipMatchingEngine
import com.example.model.BillCalculationResult
import com.example.model.MatchedScheme
import com.example.model.Scheme
import com.example.ui.components.MandatoryDisclaimerCard
import com.example.ui.theme.CobaltBlue
import com.example.ui.theme.MoneyGreen
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SoftBlack

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ResultsScreen(
    billResult: BillCalculationResult,
    onBack: () -> Unit,
    onExploreScheme: (Scheme, Int) -> Unit,
    onViewBill: () -> Unit
) {
    BackHandler { onBack() }

    val matchedSchemes = billResult.matchedSchemes
    val totalSavings = billResult.totalEstimatedSavings

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Scholarship Matches",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = PureWhite)
            )
        },
        containerColor = Color(0xFFF8FAFC)
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 20.dp)
                .testTag("results_screen_root"),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Spacer(modifier = Modifier.height(4.dp))
                // Summary Card
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (matchedSchemes.isNotEmpty()) Color(0xFFF0FDF4) else Color(0xFFF1F5F9)
                    ),
                    border = androidx.compose.foundation.BorderStroke(
                        1.5.dp,
                        if (matchedSchemes.isNotEmpty()) MoneyGreen.copy(alpha = 0.3f) else Color(0xFFCBD5E1)
                    )
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(if (matchedSchemes.isNotEmpty()) MoneyGreen else Color(0xFF64748B)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = if (matchedSchemes.isNotEmpty()) Icons.Default.Celebration else Icons.Default.Info,
                                        contentDescription = null,
                                        tint = PureWhite,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = if (matchedSchemes.isNotEmpty()) "${matchedSchemes.size} Schemes Matched!" else "0 Schemes Matched",
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontWeight = FontWeight.Bold,
                                        color = SoftBlack
                                    )
                                )
                            }

                            if (totalSavings > 0) {
                                Text(
                                    text = "Save ₹${ScholarshipMatchingEngine.formatInr(totalSavings)}",
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        fontWeight = FontWeight.Bold,
                                        color = MoneyGreen
                                    )
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        Text(
                            text = if (matchedSchemes.isNotEmpty()) {
                                "Based on your academic profile, family income, and category eligibility, you likely qualify for the following government and institutional schemes:"
                            } else {
                                "No verified schemes directly matched your profile criteria. Rules change each academic session; try reviewing income caps or exploring our complete catalog."
                            },
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = Color(0xFF475569),
                                lineHeight = 16.sp
                            )
                        )

                        Spacer(modifier = Modifier.height(14.dp))

                        // Big CTA to view POS Machine Bill
                        Button(
                            onClick = onViewBill,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("view_interactive_bill_button"),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = CobaltBlue)
                        ) {
                            Icon(
                                imageVector = Icons.Default.ReceiptLong,
                                contentDescription = null,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "View Interactive POS Fee Bill",
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = PureWhite
                                )
                            )
                        }
                    }
                }
            }

            if (matchedSchemes.isEmpty()) {
                item {
                    // Empty state (PRD Section 5)
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 24.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = PureWhite)
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.padding(28.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.SearchOff,
                                contentDescription = "No Matches Found",
                                tint = Color(0xFF94A3B8),
                                modifier = Modifier.size(54.dp)
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = "No Qualifying Schemes Found",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = SoftBlack
                                )
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "ScholarMatch does not fabricate recommendations. Most central schemes require family income <= ₹4.5 Lakhs or specific reservation quotas.",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    color = Color(0xFF64748B),
                                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                                )
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            OutlinedButton(onClick = onBack) {
                                Text("Edit Form Details")
                            }
                        }
                    }
                }
            } else {
                items(matchedSchemes) { item ->
                    MatchedSchemeCard(
                        matched = item,
                        onExplore = { onExploreScheme(item.scheme, item.estimatedAmount) }
                    )
                }
            }

            item {
                Spacer(modifier = Modifier.height(8.dp))
                // Mandatory Global Disclaimer (PRD Section 11)
                MandatoryDisclaimerCard()
                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}

@Composable
private fun MatchedSchemeCard(
    matched: MatchedScheme,
    onExplore: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("matched_scheme_card_${matched.scheme.id}"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = PureWhite),
        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE2E8F0))
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = matched.scheme.name,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = SoftBlack,
                            lineHeight = 22.sp
                        )
                    )
                    Text(
                        text = "Provided by: ${matched.scheme.provider}",
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = Color(0xFF64748B),
                            fontWeight = FontWeight.Medium
                        ),
                        modifier = Modifier.padding(top = 2.dp)
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color(0xFFDCFCE7))
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = "Est. ₹${ScholarshipMatchingEngine.formatInr(matched.estimatedAmount)}",
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = FontWeight.Bold,
                            color = MoneyGreen
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Eligibility Highlight
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color(0xFFF8FAFC))
                    .padding(10.dp)
            ) {
                Text(
                    text = matched.eligibilityReason,
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = Color(0xFF334155),
                        lineHeight = 16.sp
                    )
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                Button(
                    onClick = onExplore,
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = CobaltBlue),
                    modifier = Modifier.testTag("explore_scheme_button_${matched.scheme.id}")
                ) {
                    Text(text = "Explore Scheme & Apply")
                    Spacer(modifier = Modifier.width(6.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}
