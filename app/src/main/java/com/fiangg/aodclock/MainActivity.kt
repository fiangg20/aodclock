package com.fiangg.aodclock

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import com.fiangg.aodclock.ui.AodClockTheme
import com.fiangg.aodclock.ui.ExpressiveClock
import com.fiangg.aodclock.ui.dateLabel
import com.fiangg.aodclock.ui.rememberClockFont
import com.fiangg.aodclock.ui.rememberNow

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val prefs = Prefs(this)
        setContent {
            AodClockTheme {
                HomeScreen(prefs)
            }
        }
    }
}

@Composable
fun HomeScreen(prefs: Prefs) {
    val context = LocalContext.current
    var aodOn by remember { mutableStateOf(AodController.isOn(context)) }
    var canWrite by remember { mutableStateOf(AodController.canWrite(context)) }
    var use24h by remember { mutableStateOf(prefs.use24h) }
    var dimClock by remember { mutableStateOf(prefs.dimClock) }
    val now by rememberNow()
    val font = rememberClockFont()
    val colors = MaterialTheme.colorScheme

    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        aodOn = AodController.isOn(context)
        canWrite = AodController.canWrite(context)
    }

    val toggleAod: () -> Unit = {
        if (canWrite) {
            val ok = AodController.setOn(context, !aodOn)
            aodOn = AodController.isOn(context)
            if (!ok) {
                Toast.makeText(context, "Could not change the setting", Toast.LENGTH_SHORT).show()
            }
        }
    }

    Surface(modifier = Modifier.fillMaxSize(), color = colors.background) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Text(
                text = "AOD Clock",
                style = MaterialTheme.typography.displaySmall,
                fontWeight = FontWeight.Black,
                color = colors.onBackground,
                modifier = Modifier.padding(start = 8.dp, top = 8.dp),
            )

            // Hero: live expressive clock
            Surface(
                shape = RoundedCornerShape(44.dp),
                color = colors.surfaceContainerHigh,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    ExpressiveClock(
                        time = now,
                        use24h = use24h,
                        fontFamily = font,
                        hourColor = colors.primaryContainer,
                        onHourColor = colors.onPrimaryContainer,
                        minuteColor = colors.tertiaryContainer,
                        onMinuteColor = colors.onTertiaryContainer,
                        size = 140.dp,
                    )
                    Text(
                        text = dateLabel(now, use24h),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = colors.onSurfaceVariant,
                    )
                }
            }

            // AOD toggle
            val aodCardColor by animateColorAsState(
                targetValue = if (aodOn && canWrite) colors.primaryContainer else colors.surfaceContainerHigh,
                label = "aodCardColor",
            )
            Surface(
                onClick = toggleAod,
                shape = RoundedCornerShape(36.dp),
                color = aodCardColor,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier
                            .size(60.dp)
                            .clip(CookieShape(lobes = 8, amplitude = 0.07f))
                            .background(colors.primary),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Bedtime,
                            contentDescription = null,
                            tint = colors.onPrimary,
                            modifier = Modifier.size(28.dp),
                        )
                    }
                    Spacer(Modifier.width(16.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Always-on display",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text = when {
                                !canWrite -> "One-time setup needed"
                                aodOn -> "On"
                                else -> "Off"
                            },
                            style = MaterialTheme.typography.bodyLarge,
                            color = colors.onSurfaceVariant,
                        )
                    }
                    Switch(
                        checked = aodOn && canWrite,
                        onCheckedChange = { toggleAod() },
                        enabled = canWrite,
                        thumbContent = if (aodOn && canWrite) {
                            {
                                Icon(
                                    imageVector = Icons.Filled.Check,
                                    contentDescription = null,
                                    modifier = Modifier.size(SwitchDefaults.IconSize),
                                )
                            }
                        } else {
                            null
                        },
                    )
                }
            }

            // One-time setup (only while the permission is missing)
            if (!canWrite) {
                Surface(
                    shape = RoundedCornerShape(32.dp),
                    color = colors.tertiaryContainer,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Text(
                            text = "One-time setup",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = colors.onTertiaryContainer,
                        )
                        Text(
                            text = "Android only lets apps flip this switch after you grant one permission over adb. " +
                                "Connect with USB or Wireless debugging and run:",
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.onTertiaryContainer,
                        )
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = colors.surface,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text(
                                text = AodController.GRANT_COMMAND,
                                style = MaterialTheme.typography.bodySmall,
                                fontFamily = FontFamily.Monospace,
                                color = colors.onSurface,
                                modifier = Modifier.padding(14.dp),
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilledTonalButton(onClick = {
                                val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                cm.setPrimaryClip(ClipData.newPlainText("adb command", AodController.GRANT_COMMAND))
                                Toast.makeText(context, "Command copied", Toast.LENGTH_SHORT).show()
                            }) {
                                Icon(Icons.Filled.ContentCopy, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(8.dp))
                                Text("Copy")
                            }
                            TextButton(onClick = {
                                context.startActivity(Intent(android.provider.Settings.ACTION_DISPLAY_SETTINGS))
                            }) {
                                Icon(Icons.Filled.Settings, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(8.dp))
                                Text("Display settings")
                            }
                        }
                    }
                }
            }

            // Clock mode
            Surface(
                shape = RoundedCornerShape(36.dp),
                color = colors.surfaceContainerHigh,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.AccessTime,
                            contentDescription = null,
                            tint = colors.primary,
                            modifier = Modifier.size(28.dp),
                        )
                        Spacer(Modifier.width(12.dp))
                        Text(
                            text = "Clock mode",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                    Text(
                        text = "Full-screen bedside clock on black. The screen stays on, the clock drifts a little every minute to protect the panel, and a tap closes it.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.onSurfaceVariant,
                    )
                    ExpressiveButton(
                        text = "Enter clock mode",
                        icon = Icons.Filled.Fullscreen,
                        onClick = { context.startActivity(Intent(context, ClockActivity::class.java)) },
                    )
                    SettingRow(
                        title = "24-hour time",
                        subtitle = "Used in the preview and clock mode",
                        checked = use24h,
                        onChange = {
                            use24h = it
                            prefs.use24h = it
                        },
                    )
                    SettingRow(
                        title = "Dim the screen",
                        subtitle = "Low brightness while in clock mode",
                        checked = dimClock,
                        onChange = {
                            dimClock = it
                            prefs.dimClock = it
                        },
                    )
                }
            }

            Text(
                text = "Tip: swipe down twice, tap the pencil in Quick Settings and drag the \"AOD\" tile in to toggle from anywhere.",
                style = MaterialTheme.typography.bodyMedium,
                color = colors.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            )
        }
    }
}

@Composable
private fun SettingRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onChange: (Boolean) -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Switch(checked = checked, onCheckedChange = onChange)
    }
}

/** Big button whose corners squish on press, with a springy return. */
@Composable
private fun ExpressiveButton(
    text: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val source = remember { MutableInteractionSource() }
    val pressed by source.collectIsPressedAsState()
    val radius by animateDpAsState(
        targetValue = if (pressed) 16.dp else 32.dp,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium,
        ),
        label = "buttonRadius",
    )
    Button(
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .height(64.dp),
        shape = RoundedCornerShape(radius),
        interactionSource = source,
    ) {
        Icon(imageVector = icon, contentDescription = null)
        Spacer(Modifier.width(10.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
        )
    }
}
