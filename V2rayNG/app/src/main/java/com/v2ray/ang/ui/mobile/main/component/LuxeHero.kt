package com.v2ray.ang.ui.mobile.main.component

import android.app.Activity
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import com.v2ray.ang.R
import com.v2ray.ang.handler.AppLocaleManager
import com.v2ray.ang.handler.MmkvManager
import com.v2ray.ang.ui.mobile.compose.LocalDarkTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import java.util.Locale

internal val LuxeGold = Color(0xFFE8C98A)
internal val LuxeMint = Color(0xFF7EF5CC)
private val LuxeBlack = Color(0xFF020204)
private val LuxePanel = Color(0xFF121218)
private val LuxeText = Color(0xFFF5F3EE)
private val LuxeMuted = Color(0xFFB7B3C4)
private val DEFAULT_AURA = Color(0xFF4C6FB8)
private const val CONNECT_FEEDBACK_MILLIS = 6_000L

private val LuxeColors = darkColorScheme(
    primary = LuxeGold,
    onPrimary = Color(0xFF17120A),
    secondary = LuxeGold,
    onSecondary = Color(0xFF17120A),
    secondaryContainer = Color(0xFF3A301C),
    onSecondaryContainer = Color(0xFFF6E2B3),
    tertiary = LuxeMint,
    background = LuxeBlack,
    onBackground = LuxeText,
    surface = LuxePanel,
    onSurface = LuxeText,
    surfaceVariant = Color(0xFF25252E),
    onSurfaceVariant = LuxeMuted,
    surfaceContainerLowest = LuxeBlack,
    surfaceContainerLow = Color(0xFF0D0D12),
    surfaceContainer = LuxePanel,
    surfaceContainerHigh = Color(0xFF1A1A22),
    surfaceContainerHighest = Color(0xFF23232C),
    outline = Color(0xFF8A8474),
    outlineVariant = Color(0xFF3D3A33),
)

/** Always-dark gold theme of the phone home screen. */
@Composable
fun LuxeTheme(content: @Composable () -> Unit) {
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val activity = view.context as? Activity ?: return@SideEffect
            WindowCompat.getInsetsController(activity.window, view).apply {
                isAppearanceLightStatusBars = false
                isAppearanceLightNavigationBars = false
            }
        }
    }
    CompositionLocalProvider(LocalDarkTheme provides true, LocalContentColor provides LuxeText) {
        MaterialTheme(colorScheme = LuxeColors, content = content)
    }
}

private fun auraColor(code: String?): Color = when (code) {
    "FI" -> Color(0xFF1FE0A0)
    "CA" -> Color(0xFFFF4050)
    "DE" -> Color(0xFFE0A020)
    "NL" -> Color(0xFFFF8A2A)
    "FR" -> Color(0xFF4A6CFF)
    "TR" -> Color(0xFFFF3B4E)
    "US" -> Color(0xFF3E6BFF)
    "GB" -> Color(0xFF8A6CFF)
    else -> DEFAULT_AURA
}

private fun flagDrawable(code: String?): Int? = when (code) {
    "FI" -> R.drawable.flag_fi
    "CA" -> R.drawable.flag_ca
    "DE" -> R.drawable.flag_de
    "NL" -> R.drawable.flag_nl
    "FR" -> R.drawable.flag_fr
    "TR" -> R.drawable.flag_tr
    "US" -> R.drawable.flag_us
    "GB" -> R.drawable.flag_gb
    else -> null
}

/** Name of the selected server, taken from the visible rows or read from storage off the main thread. */
@Composable
internal fun rememberServerName(guid: String?, rows: List<ServerRowUiModel>): String? {
    val name by produceState<String?>(null, guid, rows) {
        value = if (guid.isNullOrEmpty()) {
            null
        } else {
            rows.firstOrNull { it.guid == guid }?.remarks
                ?: withContext(Dispatchers.IO) { MmkvManager.decodeServerConfig(guid)?.remarks }
        }
    }
    return name
}

/** Drawn flag where one is bundled, the emoji flag for every other country, a globe if unknown. */
@Composable
private fun Flag(code: String?, emojiSize: Int, modifier: Modifier = Modifier) {
    val drawable = flagDrawable(code)
    Box(modifier.clearAndSetSemantics {}, contentAlignment = Alignment.Center) {
        if (drawable != null) {
            Image(
                painter = painterResource(drawable),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Text(
                text = code?.let(::flagEmoji) ?: "\uD83C\uDF10",
                fontSize = emojiSize.sp,
                maxLines = 1,
                softWrap = false
            )
        }
    }
}

/** Slowly waving flag of the current country with its coloured aura, behind the whole screen. */
@Composable
internal fun LuxeBackdrop(code: String?) {
    val aura = auraColor(code)
    val transition = rememberInfiniteTransition(label = "backdrop")
    val wave by transition.animateFloat(
        initialValue = -1f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(7000), RepeatMode.Reverse),
        label = "wave"
    )
    Box(
        Modifier
            .fillMaxSize()
            .background(LuxeBlack)
    ) {
        if (code != null) {
            Flag(
                code = code,
                emojiSize = 200,
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        scaleX = 1.6f + 0.05f * wave
                        scaleY = 1.4f
                        translationX = 24f * wave
                        rotationZ = 2f * wave
                    }
                    // Blur needs Android 12; older versions show the same faint flag unblurred.
                    .blur(3.dp)
                    .alpha(0.5f)
            )
        }
        Box(
            Modifier
                .fillMaxSize()
                .graphicsLayer { alpha = 0.8f + 0.2f * wave }
                .background(Brush.radialGradient(listOf(aura.copy(alpha = 0.55f), Color.Transparent)))
        )
        Box(
            Modifier
                .fillMaxSize()
                .background(Brush.verticalGradient(listOf(LuxeBlack.copy(alpha = 0.1f), LuxeBlack.copy(alpha = 0.8f))))
        )
    }
}

/** Flag card, country, status line and the round connect button. */
@Composable
internal fun LuxeHero(
    countryCode: String?,
    serverName: String?,
    statusText: String,
    isRunning: Boolean,
    compact: Boolean,
    onToggle: () -> Unit,
    onStatusClick: () -> Unit
) {
    var pending by remember { mutableStateOf(false) }
    LaunchedEffect(isRunning) { pending = false }
    // A refused permission or failed start sends no state change, so the feedback also times out.
    LaunchedEffect(pending) {
        if (pending) {
            delay(CONNECT_FEEDBACK_MILLIS)
            pending = false
        }
    }
    val toggle = {
        pending = !isRunning
        onToggle()
    }
    val locale: Locale = LocalConfiguration.current.locales[0]
    val countryName = countryCode?.let { Locale.Builder().setRegion(it).build().getDisplayCountry(locale) }
    val title = countryName ?: serverName ?: stringResource(R.string.value_unknown)

    if (compact) {
        Row(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            FlagCard(countryCode, 84.dp, 40.dp, 28)
            Column(Modifier.weight(1f)) {
                Text(title, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                StatusLine(statusText, isRunning, onStatusClick)
            }
            ConnectButton(isRunning, pending, 64.dp, toggle)
        }
    } else {
        Column(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            FlagCard(countryCode, 264.dp, 122.dp, 80)
            Text(
                title,
                Modifier.padding(top = 8.dp),
                fontSize = 28.sp,
                fontWeight = FontWeight.ExtraBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (countryName != null && !serverName.isNullOrBlank()) {
                Text(serverName, color = LuxeMuted, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            ConnectButton(isRunning, pending, 138.dp, toggle)
            StatusLine(statusText, isRunning, onStatusClick)
        }
    }
}

@Composable
private fun FlagCard(code: String?, width: Dp, height: Dp, emojiSize: Int) {
    val shape = RoundedCornerShape(22.dp)
    Flag(
        code = code,
        emojiSize = emojiSize,
        modifier = Modifier
            .size(width, height)
            .clip(shape)
            .background(Color.White.copy(alpha = 0.06f))
            .border(1.dp, Color.White.copy(alpha = 0.3f), shape)
    )
}

/** Tapping the status tests the current server, which also looks up the exit IP and country. */
@Composable
private fun StatusLine(text: String, isRunning: Boolean, onClick: () -> Unit) {
    TextButton(onClick = onClick) {
        Text(
            text,
            color = if (isRunning) LuxeMint else LuxeMuted,
            fontSize = 13.sp,
            textAlign = TextAlign.Center,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun ConnectButton(isRunning: Boolean, pending: Boolean, size: Dp, onClick: () -> Unit) {
    val rim: Color
    val glow: Color
    val turnMillis: Int
    when {
        pending -> {
            rim = Color(0xFFBFD8FF)
            glow = Color(0xFF5A82FF)
            turnMillis = 900
        }

        isRunning -> {
            rim = Color(0xFFA8FFE0)
            glow = Color(0xFF3CE6AF)
            turnMillis = 4000
        }

        else -> {
            rim = LuxeGold
            glow = Color(0xFFBE9650)
            turnMillis = 9000
        }
    }
    Box(Modifier.size(size + 28.dp), contentAlignment = Alignment.Center) {
        Box(
            Modifier
                .fillMaxSize()
                .background(Brush.radialGradient(listOf(glow.copy(alpha = 0.55f), Color.Transparent)))
        )
        key(turnMillis) {
            val transition = rememberInfiniteTransition(label = "ring")
            val angle by transition.animateFloat(
                initialValue = 0f,
                targetValue = 360f,
                animationSpec = infiniteRepeatable(tween(turnMillis, easing = LinearEasing)),
                label = "angle"
            )
            Box(
                Modifier
                    .size(size)
                    .graphicsLayer { rotationZ = angle }
                    .border(2.dp, Brush.sweepGradient(listOf(Color.Transparent, rim, Color.Transparent, rim, Color.Transparent)), CircleShape)
            )
        }
        Box(
            Modifier
                .size(size - 14.dp)
                .clip(CircleShape)
                .background(Brush.verticalGradient(listOf(Color(0xFF24242E), Color(0xFF07070A))))
                .border(1.dp, rim.copy(alpha = 0.7f), CircleShape)
                .clickable(role = Role.Button, onClick = onClick),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = stringResource(
                    when {
                        pending -> R.string.luxe_connecting
                        isRunning -> R.string.luxe_disconnect
                        else -> R.string.luxe_connect
                    }
                ),
                color = if (isRunning || pending) rim else LuxeText,
                fontSize = if (size >= 120.dp) 18.sp else 12.sp,
                fontWeight = FontWeight.Medium,
                textAlign = TextAlign.Center,
                maxLines = 2
            )
        }
    }
}

/** One-tap switch between Persian and English; other languages stay available in Settings. */
@Composable
internal fun LuxeLanguageButton() {
    val persian = LocalConfiguration.current.locales[0].language == "fa"
    val shape = RoundedCornerShape(22.dp)
    Box(
        Modifier
            .size(width = 56.dp, height = 44.dp)
            .clip(shape)
            .border(1.dp, LuxeGold.copy(alpha = 0.5f), shape)
            .background(Color.White.copy(alpha = 0.06f))
            .clickable(role = Role.Button) { AppLocaleManager.setApplicationLanguage(if (persian) "en" else "fa") },
        contentAlignment = Alignment.Center
    ) {
        Text(
            stringResource(if (persian) R.string.luxe_switch_to_english else R.string.luxe_switch_to_persian),
            color = LuxeGold,
            fontWeight = FontWeight.Bold
        )
    }
}
