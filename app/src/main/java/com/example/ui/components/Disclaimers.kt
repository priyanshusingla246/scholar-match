package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.CobaltBlue

const val MANDATORY_RULES_DISCLAIMER =
    "Rules and amounts change every year. Confirm on the official portal before applying."

const val MANDATORY_ESTIMATE_DISCLAIMER =
    "Estimated. Actual scholarship amounts and timing depend on the scheme and may be paid to you later."

@Composable
fun MandatoryDisclaimerCard(
    modifier: Modifier = Modifier,
    includeEstimateNotice: Boolean = false
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(Color(0xFFEFF6FF))
            .padding(14.dp)
            .testTag("mandatory_disclaimer_card")
    ) {
        Row(verticalAlignment = Alignment.Top) {
            Icon(
                imageVector = Icons.Default.Info,
                contentDescription = "Official Disclaimer",
                tint = CobaltBlue,
                modifier = Modifier
                    .size(20.dp)
                    .padding(top = 2.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Column {
                Text(
                    text = MANDATORY_RULES_DISCLAIMER,
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = Color(0xFF1E3A8A),
                        fontWeight = FontWeight.Medium,
                        lineHeight = 18.sp
                    )
                )
                if (includeEstimateNotice) {
                    Text(
                        text = MANDATORY_ESTIMATE_DISCLAIMER,
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = Color(0xFF1E3A8A),
                            fontWeight = FontWeight.Normal,
                            lineHeight = 18.sp
                        ),
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
            }
        }
    }
}
