package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.engine.ScholarshipMatchingEngine
import com.example.ui.theme.GoldCoin
import com.example.ui.theme.MoneyGreen
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SoftBlack
import kotlinx.coroutines.delay
import kotlin.random.Random

private data class RupeeParticle(
    val initialX: Float,
    val speedY: Float,
    val isCoin: Boolean,
    val size: Float,
    val angleDrift: Float
)

@Composable
fun CelebrationOverlay(
    savedAmount: Int,
    onDismiss: () -> Unit
) {
    if (savedAmount <= 0) return

    val progress = remember { Animatable(0f) }
    val bannerScale = remember { Animatable(0.6f) }
    val overlayAlpha = remember { Animatable(1f) }

    // Seeded particle set
    val particles = remember {
        val random = Random(42)
        List(40) {
            RupeeParticle(
                initialX = random.nextFloat(),
                speedY = 0.5f + random.nextFloat() * 0.8f,
                isCoin = random.nextBoolean(),
                size = 18f + random.nextFloat() * 16f,
                angleDrift = (random.nextFloat() - 0.5f) * 200f
            )
        }
    }

    LaunchedEffect(Unit) {
        bannerScale.animateTo(1f, tween(350))
        progress.animateTo(1f, tween(durationMillis = 3000, easing = LinearEasing))
        overlayAlpha.animateTo(0f, tween(300))
        delay(100)
        onDismiss()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.45f * overlayAlpha.value))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onDismiss
            )
            .alpha(overlayAlpha.value)
            .testTag("celebration_overlay")
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val p = progress.value
            val h = size.height
            val w = size.width

            for (particle in particles) {
                val currentY = (p * particle.speedY * (h + 300f)) - 100f
                val currentX = (particle.initialX * w) + (p * particle.angleDrift)

                if (particle.isCoin) {
                    // Gold Rupee Coin
                    drawCircle(
                        color = GoldCoin,
                        radius = particle.size,
                        center = Offset(currentX, currentY)
                    )
                    drawCircle(
                        color = Color(0xFFD97706),
                        radius = particle.size,
                        center = Offset(currentX, currentY),
                        style = Stroke(width = 3f)
                    )
                } else {
                    // Green Rupee Currency Note
                    drawRoundRect(
                        color = MoneyGreen,
                        topLeft = Offset(currentX - particle.size * 1.5f, currentY - particle.size),
                        size = Size(particle.size * 3f, particle.size * 1.6f),
                        cornerRadius = CornerRadius(6f, 6f)
                    )
                    drawRoundRect(
                        color = Color(0xFF14532D),
                        topLeft = Offset(currentX - particle.size * 1.5f, currentY - particle.size),
                        size = Size(particle.size * 3f, particle.size * 1.6f),
                        cornerRadius = CornerRadius(6f, 6f),
                        style = Stroke(width = 2.5f)
                    )
                }
            }
        }

        // Celebratory Dialog Banner
        Card(
            modifier = Modifier
                .align(Alignment.Center)
                .padding(horizontal = 28.dp)
                .shadow(16.dp, RoundedCornerShape(24.dp)),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = PureWhite)
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(horizontal = 32.dp, vertical = 28.dp)
            ) {
                Text(
                    text = "🎉 SCHOLARSHIP VICTORY! 🎉",
                    style = MaterialTheme.typography.labelLarge.copy(
                        color = MoneyGreen,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.2.sp
                    )
                )

                Spacer(modifier = Modifier.height(12.dp))

                // PRD Requirement exact string
                Text(
                    text = "You saved ₹${ScholarshipMatchingEngine.formatInr(savedAmount)}!",
                    style = MaterialTheme.typography.headlineMedium.copy(
                        color = SoftBlack,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 28.sp
                    )
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Deducted directly from your estimated college fee bill",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        color = Color(0xFF64748B),
                        fontWeight = FontWeight.Medium
                    )
                )
            }
        }
    }
}
