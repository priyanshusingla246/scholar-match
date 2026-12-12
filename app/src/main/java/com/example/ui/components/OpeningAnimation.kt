package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.CobaltBlue
import com.example.ui.theme.GoldCoin
import com.example.ui.theme.MoneyGreen
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SkyBlue
import com.example.ui.theme.SoftBlack
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

// PRD Section 3 Requirement: Configurable variable at top of the code
const val COMPANY_NAME = "ScholarMatch Technologies"

@Composable
fun OpeningAnimation(
    onFinished: () -> Unit
) {
    // Stages: 1 = Inbound Strokes, 2 = S Emblem Formation, 3 = Wordmark Slide, 4 = Company Name Enter, 5 = Fade out
    var currentStage by remember { mutableIntStateOf(1) }

    val strokeProgress = remember { Animatable(0f) }
    val emblemAlpha = remember { Animatable(0f) }
    val wordmarkSlide = remember { Animatable(0f) }
    val companyNameSlide = remember { Animatable(1f) }
    val companyAlpha = remember { Animatable(0f) }
    val totalFadeOut = remember { Animatable(1f) }

    LaunchedEffect(Unit) {
        // Stage 1: Curved strokes enter (0 to 1s)
        currentStage = 1
        strokeProgress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 900, easing = FastOutSlowInEasing)
        )

        // Stage 2: S Emblem connects and blooms (1s to 2s)
        currentStage = 2
        emblemAlpha.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 800, easing = FastOutSlowInEasing)
        )

        // Stage 3: Wordmark slides to left (2s to 2.8s)
        currentStage = 3
        launch {
            wordmarkSlide.animateTo(
                targetValue = -30f,
                animationSpec = tween(durationMillis = 700, easing = FastOutSlowInEasing)
            )
        }

        // Stage 4: Company name enters from the right (2.8s to 3.5s)
        currentStage = 4
        launch {
            companyAlpha.animateTo(1f, tween(400))
        }
        companyNameSlide.animateTo(
            targetValue = 0f,
            animationSpec = tween(durationMillis = 700, easing = FastOutSlowInEasing)
        )

        delay(400)

        // Stage 5: Fade to home (3.5s to 4s)
        currentStage = 5
        totalFadeOut.animateTo(
            targetValue = 0f,
            animationSpec = tween(durationMillis = 500, easing = LinearEasing)
        )
        onFinished()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(PureWhite)
            .alpha(totalFadeOut.value)
            .testTag("opening_animation_screen")
    ) {
        // Skip Button visible throughout animation (PRD Section 3)
        Button(
            onClick = onFinished,
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFFF1F5F9),
                contentColor = SoftBlack
            ),
            shape = RoundedCornerShape(20.dp),
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(top = 48.dp, end = 24.dp)
                .testTag("skip_animation_button")
        ) {
            Text(
                text = "Skip",
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold)
            )
        }

        // Animated Center Stage
        Box(
            modifier = Modifier.align(Alignment.Center),
            contentAlignment = Alignment.Center
        ) {
            // Stage 1 & 2: Dynamic curved strokes moving from Top, Bottom, Left, Right
            if (currentStage <= 2) {
                Canvas(
                    modifier = Modifier.size(260.dp)
                ) {
                    val p = strokeProgress.value
                    val center = Offset(size.width / 2, size.height / 2)

                    // Stroke 1: Cobalt Blue entering from top
                    val path1 = Path().apply {
                        moveTo(center.x, 0f + (center.y * 0.4f) * (1f - p))
                        cubicTo(
                            center.x - 60f * p, center.y * 0.3f,
                            center.x + 80f * p, center.y * 0.7f,
                            center.x, center.y
                        )
                    }
                    drawPath(
                        path = path1,
                        color = CobaltBlue,
                        style = Stroke(width = 16f, cap = StrokeCap.Round)
                    )

                    // Stroke 2: Money Green entering from right
                    val path2 = Path().apply {
                        moveTo(size.width - (size.width * 0.4f) * (1f - p), center.y * 0.4f)
                        cubicTo(
                            center.x + 70f * p, center.y * 0.5f,
                            center.x + 40f * p, center.y * 0.9f,
                            center.x, center.y
                        )
                    }
                    drawPath(
                        path = path2,
                        color = MoneyGreen,
                        style = Stroke(width = 14f, cap = StrokeCap.Round)
                    )

                    // Stroke 3: Sky Blue entering from left
                    val path3 = Path().apply {
                        moveTo(0f + (size.width * 0.4f) * (1f - p), center.y * 0.8f)
                        cubicTo(
                            center.x - 70f * p, center.y * 0.6f,
                            center.x - 20f * p, center.y * 1.1f,
                            center.x, center.y
                        )
                    }
                    drawPath(
                        path = path3,
                        color = SkyBlue,
                        style = Stroke(width = 16f, cap = StrokeCap.Round)
                    )

                    // Stroke 4: Gold Coin entering from bottom
                    val path4 = Path().apply {
                        moveTo(center.x, size.height - (center.y * 0.4f) * (1f - p))
                        cubicTo(
                            center.x + 30f * p, center.y * 1.3f,
                            center.x - 50f * p, center.y * 1.1f,
                            center.x, center.y
                        )
                    }
                    drawPath(
                        path = path4,
                        color = GoldCoin,
                        style = Stroke(width = 14f, cap = StrokeCap.Round)
                    )
                }
            }

            // Stage 2, 3, 4: Connected S Emblem & Full ScholarMatch wordmark
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.alpha(emblemAlpha.value)
            ) {
                // Emblem Icon
                Image(
                    painter = painterResource(id = R.drawable.scholar_match_emblem),
                    contentDescription = "ScholarMatch Abstract S Emblem",
                    modifier = Modifier.size(140.dp)
                )

                Spacer(modifier = Modifier.height(24.dp))

                // Stage 3 & 4: Wordmark and Company Name layout
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.offset {
                        IntOffset(x = wordmarkSlide.value.dp.roundToPx(), y = 0)
                    }
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "Scholar",
                                style = MaterialTheme.typography.headlineLarge.copy(
                                    fontWeight = FontWeight.ExtraBold,
                                    color = SoftBlack,
                                    fontSize = 32.sp
                                )
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Match",
                                style = MaterialTheme.typography.headlineLarge.copy(
                                    fontWeight = FontWeight.ExtraBold,
                                    color = MoneyGreen,
                                    fontSize = 32.sp
                                )
                            )
                        }

                        Text(
                            text = "Smart Scholarship & Fee Bill Engine",
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = Color(0xFF64748B),
                                fontWeight = FontWeight.Medium
                            )
                        )
                    }

                    // Stage 4: Company Name enters from the right
                    if (currentStage >= 3) {
                        Spacer(modifier = Modifier.width(16.dp))
                        Box(
                            modifier = Modifier
                                .width(2.dp)
                                .height(36.dp)
                                .background(Color(0xFFCBD5E1))
                                .alpha(companyAlpha.value)
                        )
                        Spacer(modifier = Modifier.width(16.dp))
                        Column(
                            modifier = Modifier
                                .offset {
                                    IntOffset(
                                        x = (companyNameSlide.value * 80).dp.roundToPx(),
                                        y = 0
                                    )
                                }
                                .alpha(companyAlpha.value)
                        ) {
                            Text(
                                text = "POWERED BY",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = CobaltBlue,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 1.2.sp
                                )
                            )
                            Text(
                                text = COMPANY_NAME,
                                style = MaterialTheme.typography.titleMedium.copy(
                                    color = SoftBlack,
                                    fontWeight = FontWeight.SemiBold
                                )
                            )
                        }
                    }
                }
            }
        }
    }
}
