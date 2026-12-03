package com.cinenova.tv.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.tv.material3.Text
import com.cinenova.tv.ui.theme.CineNovaColors

@Composable
fun CineNovaLogoMark(
    modifier: Modifier = Modifier,
    size: Dp = 64.dp,
    animatedGlow: Boolean = false
) {
    val infiniteTransition = rememberInfiniteTransition(label = "logoGlow")
    val glowAlpha by if (animatedGlow) {
        infiniteTransition.animateFloat(
            initialValue = 0.25f,
            targetValue = 0.65f,
            animationSpec = infiniteRepeatable(
                animation = tween(1400, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "glowAlpha"
        )
    } else {
        androidx.compose.runtime.remember { androidx.compose.runtime.mutableFloatStateOf(0.35f) }
    }

    Canvas(modifier = modifier.size(size)) {
        val center = Offset(this.size.width / 2f, this.size.height / 2f)
        val radius = this.size.minDimension * 0.40f

        // Ambient radial glow
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    CineNovaColors.CrimsonPrimary.copy(alpha = glowAlpha),
                    Color.Transparent
                ),
                center = center,
                radius = radius * 1.6f
            ),
            radius = radius * 1.6f,
            center = center
        )

        // Outer aperture ring
        drawCircle(
            brush = Brush.sweepGradient(
                colors = listOf(
                    CineNovaColors.CrimsonPrimary,
                    CineNovaColors.AmberGold,
                    CineNovaColors.CrimsonDeep,
                    CineNovaColors.CrimsonPrimary
                )
            ),
            radius = radius,
            center = center,
            style = Stroke(width = this.size.minDimension * 0.085f, cap = StrokeCap.Round)
        )

        // Play prism triangle
        val prismSize = radius * 0.65f
        val path = Path().apply {
            moveTo(center.x - prismSize * 0.35f, center.y - prismSize * 0.58f)
            lineTo(center.x + prismSize * 0.72f, center.y)
            lineTo(center.x - prismSize * 0.35f, center.y + prismSize * 0.58f)
            close()
        }
        drawPath(path = path, color = CineNovaColors.TextPrimary)
    }
}

@Composable
fun CineNovaWordmark(
    modifier: Modifier = Modifier,
    logoSize: Dp = 36.dp,
    fontSize: TextUnit = 24.sp,
    animatedGlow: Boolean = false
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        CineNovaLogoMark(size = logoSize, animatedGlow = animatedGlow)
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = buildAnnotatedString {
                withStyle(
                    SpanStyle(
                        color = CineNovaColors.TextPrimary,
                        fontWeight = FontWeight.ExtraBold
                    )
                ) {
                    append("Cine")
                }
                withStyle(
                    SpanStyle(
                        color = CineNovaColors.CrimsonPrimary,
                        fontWeight = FontWeight.ExtraBold
                    )
                ) {
                    append("Nova")
                }
            },
            fontSize = fontSize,
            letterSpacing = 0.8.sp
        )
    }
}
