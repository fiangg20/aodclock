package com.fiangg.aodclock.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.fiangg.aodclock.CookieShape
import kotlinx.coroutines.delay
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

/** Current time, refreshed right after every minute change. */
@Composable
fun rememberNow(): State<LocalDateTime> = produceState(initialValue = LocalDateTime.now()) {
    while (true) {
        value = LocalDateTime.now()
        delay(60_000L - (System.currentTimeMillis() % 60_000L) + 30L)
    }
}

/**
 * Roboto Flex (variable font, wide and black) when the file was downloaded by the
 * GitHub workflow into res/font/roboto_flex.ttf. Falls back to the default font.
 */
@OptIn(ExperimentalTextApi::class)
@Composable
fun rememberClockFont(): FontFamily {
    val context = LocalContext.current
    return remember {
        val id = context.resources.getIdentifier("roboto_flex", "font", context.packageName)
        if (id == 0) {
            FontFamily.Default
        } else {
            FontFamily(
                Font(
                    resId = id,
                    weight = FontWeight.Black,
                    variationSettings = FontVariation.Settings(
                        FontVariation.weight(900),
                        FontVariation.width(125f),
                    ),
                )
            )
        }
    }
}

fun dateLabel(time: LocalDateTime, use24h: Boolean): String {
    val date = time.format(DateTimeFormatter.ofPattern("EEE, d MMM", Locale.getDefault()))
    return if (use24h) date else date + " · " + (if (time.hour < 12) "AM" else "PM")
}

private fun hourText(time: LocalDateTime, use24h: Boolean): String {
    if (use24h) return "%02d".format(time.hour)
    val h = time.hour % 12
    return (if (h == 0) 12 else h).toString()
}

/**
 * Expressive clock: a slowly spinning cookie holds the hour, a pill/squircle that
 * morphs on every minute holds the minutes. Digits slide with springs.
 */
@Composable
fun ExpressiveClock(
    time: LocalDateTime,
    use24h: Boolean,
    fontFamily: FontFamily,
    hourColor: Color,
    onHourColor: Color,
    minuteColor: Color,
    onMinuteColor: Color,
    size: Dp,
    modifier: Modifier = Modifier,
    horizontal: Boolean = false,
) {
    val even = time.minute % 2 == 0

    // Cookie breathes between bumpy and almost round.
    val cookieAmplitude by animateFloatAsState(
        targetValue = if (even) 0.085f else 0.035f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioLowBouncy,
            stiffness = Spring.StiffnessVeryLow,
        ),
        label = "cookieAmplitude",
    )

    // Minute container morphs between a pill and a squircle.
    val minutePercent by animateFloatAsState(
        targetValue = if (even) 50f else 24f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow,
        ),
        label = "minuteMorph",
    )

    val spin by rememberInfiniteTransition(label = "spin").animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 90_000, easing = LinearEasing)
        ),
        label = "spinAngle",
    )

    val fontSize = with(LocalDensity.current) { (size * 0.52f).toSp() }
    val digitStyle = TextStyle(
        fontFamily = fontFamily,
        fontWeight = FontWeight.Black,
        fontSize = fontSize,
        lineHeight = fontSize,
    )

    val hourBlock: @Composable () -> Unit = {
        Box(modifier = Modifier.size(size), contentAlignment = Alignment.Center) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer { rotationZ = spin }
                    .clip(CookieShape(lobes = 9, amplitude = cookieAmplitude))
                    .background(hourColor)
            )
            AnimatedContent(
                targetState = hourText(time, use24h),
                transitionSpec = {
                    (slideInVertically { h -> h / 2 } + fadeIn()) togetherWith
                        (slideOutVertically { h -> -h / 2 } + fadeOut())
                },
                label = "hourDigits",
            ) { text ->
                Text(text = text, style = digitStyle, color = onHourColor, maxLines = 1, softWrap = false)
            }
        }
    }

    val minuteBlock: @Composable () -> Unit = {
        Box(
            modifier = Modifier
                .size(width = size, height = size * 0.8f)
                .clip(RoundedCornerShape(minutePercent.coerceIn(0f, 100f).toInt()))
                .background(minuteColor),
            contentAlignment = Alignment.Center,
        ) {
            AnimatedContent(
                targetState = "%02d".format(time.minute),
                transitionSpec = {
                    (slideInVertically { h -> h / 2 } + fadeIn()) togetherWith
                        (slideOutVertically { h -> -h / 2 } + fadeOut())
                },
                label = "minuteDigits",
            ) { text ->
                Text(text = text, style = digitStyle, color = onMinuteColor, maxLines = 1, softWrap = false)
            }
        }
    }

    if (horizontal) {
        Row(
            modifier = modifier,
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            hourBlock()
            minuteBlock()
        }
    } else {
        Column(
            modifier = modifier,
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            hourBlock()
            minuteBlock()
        }
    }
}
