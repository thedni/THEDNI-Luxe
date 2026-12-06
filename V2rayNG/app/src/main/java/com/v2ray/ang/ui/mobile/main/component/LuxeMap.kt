package com.v2ray.ang.ui.mobile.main.component

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.border
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.Alignment
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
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
private val ZONES = mapOf(
    "IR" to "Asia/Tehran", "FI" to "Europe/Helsinki", "CA" to "America/Toronto", "DE" to "Europe/Berlin", "NL" to "Europe/Amsterdam",
    "FR" to "Europe/Paris", "TR" to "Europe/Istanbul", "US" to "America/New_York", "GB" to "Europe/London", "AE" to "Asia/Dubai",
    "JP" to "Asia/Tokyo", "SG" to "Asia/Singapore", "SE" to "Europe/Stockholm", "CH" to "Europe/Zurich", "RU" to "Europe/Moscow",
    "IT" to "Europe/Rome", "ES" to "Europe/Madrid", "AT" to "Europe/Vienna", "PL" to "Europe/Warsaw", "IN" to "Asia/Kolkata",
    "HK" to "Asia/Hong_Kong", "AU" to "Australia/Sydney",
)
private val TRAFFIC = Regex("""(\d+(?:\.\d+)?)\s?(TB|GB|MB|KB)""", RegexOption.IGNORE_CASE)

/** The used-traffic figure subscription providers write into the config name, such as "85.63 GB". */
internal fun trafficFromRemarks(remarks: String): String? = TRAFFIC.find(remarks)?.value

internal fun formatCoords(lon: Double, lat: Double): String =
    "%.1f° %s · %.1f° %s".format(Math.abs(lat), if (lat >= 0) "N" else "S", Math.abs(lon), if (lon >= 0) "E" else "W")

private val HOME = COORDS.getValue("IR")
private const val ZOOM = 1.25f
private const val BASE_SCALE = 1.35f
private const val ZOOM_DELAY_MILLIS = 3_200L
private val Gold = Color(0xFFE8C98A)

@Composable
internal fun LuxeMap(
    connectedCountry: String?,
    isRunning: Boolean,
    serverAddress: String?,
    serverPort: String?,
    protocol: String?,
    traffic: String?,
    onHome: () -> Unit,
    modifier: Modifier = Modifier
) {
    var preview by remember { mutableStateOf<String?>(null) }
    val countryCode = preview ?: connectedCountry
    val isServerCountry = preview == null || preview == connectedCountry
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
    var now by remember { mutableStateOf(java.time.Instant.now()) }
    LaunchedEffect(Unit) { while (true) { now = java.time.Instant.now(); delay(1_000) } }
    val localTime = ZONES[countryCode]?.let {
        java.time.ZonedDateTime.ofInstant(now, java.time.ZoneId.of(it)).format(java.time.format.DateTimeFormatter.ofPattern("HH:mm:ss"))
    }
    val coords = countryCode?.let { COORDS[it] }
    Column(
        modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            if (name != null && isRunning && isServerCountry) stringResource(R.string.luxe_map_you_are_in, name)
            else stringResource(R.string.luxe_map_not_connected),
            fontSize = 22.sp, fontWeight = FontWeight.ExtraBold
        )
        val shape = RoundedCornerShape(26.dp)
        Box(Modifier.fillMaxWidth()) {
            MapPicture(world, dest, zoom, alt, shape)
            if (coords != null) {
                Text(
                    formatCoords(coords.first, coords.second),
                    fontSize = 12.sp,
                    modifier = Modifier.align(Alignment.BottomStart).padding(12.dp).clip(RoundedCornerShape(16.dp)).background(Color.Black.copy(alpha = 0.6f)).padding(horizontal = 12.dp, vertical = 8.dp)
                )
            }
            Text(
                stringResource(R.string.luxe_map_credit),
                fontSize = 10.sp,
                modifier = Modifier.align(Alignment.BottomEnd).padding(12.dp).clip(RoundedCornerShape(16.dp)).background(Color.Black.copy(alpha = 0.6f)).padding(horizontal = 10.dp, vertical = 6.dp)
            )
        }
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(COORDS.keys.filter { it != "IR" }.toList(), key = { it }) { code ->
                val on = code == countryCode
                val chip = RoundedCornerShape(20.dp)
                Text(
                    Locale.Builder().setRegion(code).build().getDisplayCountry(locale),
                    fontSize = 13.sp,
                    color = if (on) Gold else Color(0xFFF5F3EE),
                    modifier = Modifier
                        .clip(chip)
                        .background(if (on) Gold.copy(alpha = 0.14f) else Color.White.copy(alpha = 0.06f))
                        .border(1.dp, if (on) Gold else Color.White.copy(alpha = 0.16f), chip)
                        .clickable { preview = code }
                        .padding(horizontal = 16.dp, vertical = 10.dp)
                )
            }
        }
        val outline = RoundedCornerShape(20.dp)
        Text(
            stringResource(if (zoomed) R.string.luxe_map_full_route else R.string.luxe_map_zoom_in),
            color = Gold, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth().clip(outline).border(1.dp, Gold.copy(alpha = 0.6f), outline)
                .clickable { zoomed = !zoomed }.padding(vertical = 14.dp)
        )
        val card = RoundedCornerShape(26.dp)
        Column(
            Modifier.fillMaxWidth().clip(card).background(Color.White.copy(alpha = 0.06f)).border(1.dp, Color.White.copy(alpha = 0.16f), card).padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                Flag(code = countryCode, emojiSize = 26, modifier = Modifier.size(54.dp).clip(CircleShape).border(2.dp, Color.White.copy(alpha = 0.35f), CircleShape))
                Column(Modifier.weight(1f)) {
                    Text(name ?: "—", fontSize = 18.sp, fontWeight = FontWeight.ExtraBold)
                    Text(stringResource(R.string.luxe_map_origin), fontSize = 12.sp, color = Color(0xFFB7B3C4))
                }
                if (localTime != null) {
                    Column(horizontalAlignment = Alignment.End) {
                        Text(localTime, fontSize = 20.sp, fontWeight = FontWeight.Light)
                        Text(stringResource(R.string.luxe_map_local_time), fontSize = 11.sp, color = Color(0xFFB7B3C4))
                    }
                }
            }
            if (isServerCountry) {
                InfoRow(stringResource(R.string.luxe_map_ip), serverAddress)
                InfoRow(stringResource(R.string.luxe_map_port), serverPort)
                InfoRow(stringResource(R.string.luxe_map_protocol), protocol)
                InfoRow(stringResource(R.string.luxe_map_traffic), traffic)
            }
            val fill = RoundedCornerShape(20.dp)
            Text(
                stringResource(R.string.luxe_map_back_home),
                color = Color(0xFF17120A), fontWeight = FontWeight.ExtraBold, textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth().clip(fill).background(Gold).clickable(onClick = onHome).padding(vertical = 16.dp)
            )
        }
    }
}

@Composable
private fun InfoRow(label: String, value: String?) {
    if (value.isNullOrBlank()) return
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, fontSize = 13.sp, color = Color(0xFFB7B3C4))
        Text(value, fontSize = 14.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.padding(start = 16.dp))
    }
}

@Composable
private fun MapPicture(world: ImageBitmap, dest: Pair<Double, Double>?, zoom: Float, alt: String, shape: RoundedCornerShape) {
    run {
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
                    drawCircle(Gold.copy(alpha = 0.18f), 46f, to)
                    drawCircle(Gold.copy(alpha = 0.7f), 46f, to, style = Stroke(width = 3f))
                    drawCircle(Color.White, 9f, to)
                    drawCircle(Gold, 6f, to)
                }
                drawCircle(Color.White, 9f, from)
                drawCircle(Color(0xFF7EF5CC), 6f, from)
            }
        }
    }
}
