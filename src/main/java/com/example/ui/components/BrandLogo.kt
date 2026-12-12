package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.NavyPrimary
import com.example.ui.theme.RiskHighRed
import com.example.ui.theme.SurfaceWhite

@Composable
fun BrandShieldLogo(
    modifier: Modifier = Modifier,
    size: Dp = 84.dp,
    badgeBackground: Color = SurfaceWhite,
    shieldColor: Color = NavyPrimary,
    checkColor: Color = SurfaceWhite,
    accentColor: Color = RiskHighRed
) {
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(badgeBackground)
            .semantics { contentDescription = "Is It Chrue? shield and checkmark logo" },
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(size * 0.66f)) {
            val w = this.size.width
            val h = this.size.height

            val shieldPath = Path().apply {
                moveTo(w * 0.50f, h * 0.05f)
                lineTo(w * 0.88f, h * 0.20f)
                lineTo(w * 0.88f, h * 0.52f)
                cubicTo(w * 0.88f, h * 0.74f, w * 0.70f, h * 0.88f, w * 0.50f, h * 0.96f)
                cubicTo(w * 0.30f, h * 0.88f, w * 0.12f, h * 0.74f, w * 0.12f, h * 0.52f)
                lineTo(w * 0.12f, h * 0.20f)
                close()
            }
            drawPath(path = shieldPath, color = shieldColor)

            val checkPath = Path().apply {
                moveTo(w * 0.31f, h * 0.51f)
                lineTo(w * 0.45f, h * 0.65f)
                lineTo(w * 0.70f, h * 0.36f)
            }
            drawPath(
                path = checkPath,
                color = checkColor,
                style = Stroke(
                    width = w * 0.11f,
                    cap = StrokeCap.Round,
                    join = StrokeJoin.Round
                )
            )

            val flagPath = Path().apply {
                moveTo(w * 0.64f, h * 0.29f)
                lineTo(w * 0.80f, h * 0.34f)
                lineTo(w * 0.68f, h * 0.45f)
                close()
            }
            drawPath(path = flagPath, color = accentColor)
        }
    }
}
