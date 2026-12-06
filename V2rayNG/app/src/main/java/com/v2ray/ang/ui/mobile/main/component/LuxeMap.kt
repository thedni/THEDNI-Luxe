package com.v2ray.ang.ui.mobile.main.component

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.imageResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.v2ray.ang.R
import kotlinx.coroutines.delay
import java.util.Locale
import kotlin.math.max
import kotlin.math.min

/** Longitude and latitude of a capital or main hub per country; a server in another country shows no pin. */
private val COORDS: Map<String, Pair<Double, Double>> = mapOf(
    "IR" to (51.4 to 35.7), "FI" to (24.9 to 60.2), "CA" to (-79.4 to 43.7), "DE" to (8.7 to 50.1),
    "NL" to (4.9 to 52.4), "FR" to (2.35 to 48.9), "TR" to (29.0 to 41.0), "US" to (-74.0 to 40.7),
    "GB" to (-0.1 to 51.5), "AE" to (55.3 to 25.2), "JP" to (139.7 to 35.7), "SG" to (103.8 to 1.35),
    "SE" to (18.0 to 59.3), "CH" to (8.5 to 47.4), "RU" to (37.6 to 55.8), "IT" to (9.2 to 45.5),
    "ES" to (-3.7 to 40.4), "AT" to (16.4 to 48.2), "PL" to (21.0 to 52.2), "IN" to (72.9 to 19.1),
    "HK" to (114.2 to 22.3), "AU" to (151.2 to -33.9),
)
private val HOME = COORDS.getValue("IR")
private const val ZOOM = 1.25f
private const val BASE_SCALE = 1.35f
private const val ZOOM_DELAY_MILLIS = 3_200L
private val Gold = Color(0xFFE8C98A)

@Composable
internal fun LuxeMap(countryCode: String?, modifier: Modifier = Modifier) {
    val dest = countryCode?.takeIf { it != "IR" }?.let { COORDS[it] }
    val world = ImageBitmap.imageResource(R.drawable.world_map)
    var zoomed by remember(countryCode) { mutableStateOf(false) }
    LaunchedEffect(countryCode) {
        if (dest != null) {
            delay(ZOOM_DELAY_MILLIS)
            zoomed = true
        }
    }
    val zoom by animateFloatAsState(if (zoomed) ZOOM else 1f, tween(1800), label = "zoom")
    val locale: Locale = Locale.getDefault()
    val name = countryCode?.let { Locale.Builder().setRegion(it).build().getDisplayCountry(locale) }
    val alt = stringResource(R.string.luxe_map_alt)
    Column(
        modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(stringResource(R.string.luxe_map_title), fontSize = 22.sp, fontWeight = FontWeight.ExtraBold)
        val shape = RoundedCornerShape(26.dp)
        BoxWithConstraints(
            Modifier
                .fillMaxWidth()
                .height(340.dp)
                .clip(shape)
                .border(1.dp, Color.White.copy(alpha = 0.2f), shape)
                .semantics { contentDescription = alt }
        ) {
            val w = constraints.maxWidth.toFloat()
            val h = constraints.maxHeight.toFloat()
            // The whole height shows pole to pole; the width is a window centred between the two ends.
            val mapH = h * BASE_SCALE
            val mapW = mapH * 2f
            val centerLon = (if (dest != null) (HOME.first + dest.first) / 2 else HOME.first).toFloat()
            val centerLat = (if (dest != null) (HOME.second + dest.second) / 2 else HOME.second).toFloat()
            val offX = (w / 2 - (centerLon + 180) / 360 * mapW).coerceIn(min(0f, w - mapW), max(0f, w - mapW))
            val offY = (h / 2 - (90 - centerLat) / 180 * mapH).coerceIn(min(0f, h - mapH), max(0f, h - mapH))
            fun point(c: Pair<Double, Double>) = Offset(
                offX + ((c.first + 180) / 360 * mapW).toFloat(),
                offY + ((90 - c.second) / 180 * mapH).toFloat()
            )
            val from = point(HOME)
            val to = dest?.let(::point)
            val origin = to ?: from
            Canvas(
                Modifier
                    .fillMaxWidth()
                    .height(340.dp)
                    .graphicsLayer {
                        scaleX = zoom
                        scaleY = zoom
                        transformOrigin = TransformOrigin(
                            ((from.x + origin.x) / 2 / w).coerceIn(0f, 1f),
                            ((from.y + origin.y) / 2 / h).coerceIn(0f, 1f)
                        )
                    }
            ) {
                drawImage(
                    world,
                    dstOffset = IntOffset(offX.toInt(), offY.toInt()),
                    dstSize = IntSize(mapW.toInt(), mapH.toInt())
                )
                if (to != null) {
                    val path = Path().apply {
                        moveTo(from.x, from.y)
                        val mid = Offset((from.x + to.x) / 2, min(from.y, to.y) - 0.18f * size.height)
                        quadraticTo(mid.x, mid.y, to.x, to.y)
                    }
                    drawPath(
                        path, Gold,
                        style = Stroke(width = 4f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(16f, 12f)))
                    )
                    drawCircle(Color.White, 9f, to)
                    drawCircle(Gold, 6f, to)
                }
                drawCircle(Color.White, 9f, from)
                drawCircle(Color(0xFF7EF5CC), 6f, from)
            }
        }
        Text(stringResource(R.string.luxe_map_from), color = Color(0xFFB7B3C4), fontSize = 13.sp)
        if (name != null && dest != null) {
            Text(
                "${flagEmoji(countryCode)} ${stringResource(R.string.luxe_map_to, name)}",
                fontSize = 16.sp, fontWeight = FontWeight.Bold
            )
        }
        Text(stringResource(R.string.luxe_map_credit), color = Color(0xFF8A8474), fontSize = 11.sp)
    }
}
