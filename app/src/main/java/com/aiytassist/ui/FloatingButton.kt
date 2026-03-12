package com.aiytassist.ui

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material3.Icon
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.aiytassist.ui.theme.AccentCyan
import com.aiytassist.ui.theme.AccentPink
import com.aiytassist.ui.theme.PurpleDark
import com.aiytassist.ui.theme.PurplePrimary

/**
 * Animated floating action button with gradient border and pulse effect.
 */
@Composable
fun FloatingButton(hasContext: Boolean) {
    val infiniteTransition = rememberInfiniteTransition(label = "fab_pulse")

    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.08f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = EaseInOutCubic),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse"
    )

    val gradientAngle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(3000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "gradient_rotation"
    )

    val borderColors = if (hasContext) {
        listOf(AccentCyan, PurplePrimary, AccentPink, AccentCyan)
    } else {
        listOf(PurplePrimary, PurpleDark, PurplePrimary, PurpleDark)
    }

    Box(
        modifier = Modifier
            .size(56.dp)
            .scale(pulseScale)
            .shadow(8.dp, CircleShape)
            .clip(CircleShape)
            .background(
                Brush.sweepGradient(
                    colors = borderColors
                )
            )
            .padding(3.dp)
            .clip(CircleShape)
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        PurpleDark,
                        PurplePrimary
                    )
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = Icons.Filled.AutoAwesome,
            contentDescription = "AI Assistant",
            tint = Color.White,
            modifier = Modifier.size(28.dp)
        )
    }
}
