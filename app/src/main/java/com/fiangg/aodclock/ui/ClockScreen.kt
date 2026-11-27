package com.fiangg.aodclock.ui

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay

@Composable
fun ClockScreen(use24h: Boolean, onExit: () -> Unit) {
    val now by rememberNow()
    val font = rememberClockFont()
    val colors = MaterialTheme.colorScheme

    var showHint by remember { mutableStateOf(true) }
    LaunchedEffect(Unit) {
        delay(4_000L)
        showHint = false
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onExit,
            ),
    ) {
        val landscape = maxWidth > maxHeight
        val clockSize = if (landscape) {
            minOf(maxHeight * 0.50f, maxWidth * 0.28f)
        } else {
            minOf(maxWidth * 0.62f, maxHeight * 0.28f)
        }

        // Burn-in protection: drift a few dp every minute.
        val driftX by animateDpAsState(
            targetValue = 6.dp * ((now.minute % 7) - 3),
            animationSpec = spring(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = Spring.StiffnessVeryLow),
            label = "driftX",
        )
        val driftY by animateDpAsState(
            targetValue = 8.dp * ((now.minute % 5) - 2),
            animationSpec = spring(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = Spring.StiffnessVeryLow),
            label = "driftY",
        )

        Column(
            modifier = Modifier
                .align(Alignment.Center)
                .offset(x = driftX, y = driftY),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            ExpressiveClock(
                time = now,
                use24h = use24h,
                fontFamily = font,
                hourColor = colors.primaryContainer,
                onHourColor = colors.onPrimaryContainer,
                minuteColor = colors.tertiaryContainer,
                onMinuteColor = colors.onTertiaryContainer,
                size = clockSize,
                horizontal = landscape,
            )
            Text(
                text = dateLabel(now, use24h),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = colors.onSurfaceVariant,
            )
        }

        if (showHint) {
            Text(
                text = "Tap anywhere to exit",
                style = MaterialTheme.typography.bodyMedium,
                color = colors.onSurfaceVariant,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .padding(24.dp),
            )
        }
    }
}
