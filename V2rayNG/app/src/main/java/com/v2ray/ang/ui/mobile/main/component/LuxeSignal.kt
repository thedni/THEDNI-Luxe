package com.v2ray.ang.ui.mobile.main.component

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import android.os.SystemClock
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import kotlinx.coroutines.delay
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.v2ray.ang.R

private val UploadBlue = Color(0xFF9DB4FF)
private const val MIN_PING_SCALE = 150f
private const val MIN_SPEED_SCALE = 100f

/** Last [limit] values, newest last. */
internal fun List<Float>.tail(limit: Int): List<Float> = if (size <= limit) this else subList(size - limit, size)

/** Axis top: the data maximum rounded up to a multiple of [step], never below [floor]. */
internal fun chartScale(values: List<Float>, floor: Float, step: Float): Float {
    val peak = values.maxOrNull() ?: 0f
    return maxOf(floor, kotlin.math.ceil(peak / step) * step)
}

private fun DrawScope.chartPath(values: List<Float>, count: Int, top: Float, close: Boolean): Path {
    val path = Path()
    if (values.isEmpty()) return path
    val stepX = if (count > 1) size.width / (count - 1) else 0f
    val startX = size.width - stepX * (values.size - 1)
    var prevX = 0f
    var prevY = 0f
    values.forEachIndexed { i, v ->
        val x = startX + stepX * i
        val y = size.height - (v / top).coerceIn(0f, 1f) * size.height
        if (i == 0) {
            path.moveTo(x, y)
        } else {
            val mid = (prevX + x) / 2
            path.cubicTo(mid, prevY, mid, y, x, y)
        }
        prevX = x
        prevY = y
    }
    if (close) {
        path.lineTo(size.width, size.height)
        path.lineTo(startX, size.height)
        path.close()
    }
    return path
}

private fun DrawScope.grid() {
    for (i in 0..3) {
        val y = size.height * i / 3f
        drawLine(Color.White.copy(alpha = 0.1f), Offset(0f, y), Offset(size.width, y), 1f)
    }
}

@Composable
private fun Card(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    val shape = RoundedCornerShape(26.dp)
    Column(
        modifier
            .fillMaxWidth()
            .clip(shape)
            .background(Color.White.copy(alpha = 0.06f))
            .border(1.dp, Color.White.copy(alpha = 0.14f), shape)
            .padding(16.dp)
    ) { content() }
}

/** Live ping and speed charts. The data comes from real tests and the app's own traffic counters. */
@Composable
internal fun LuxeSignal(
    isRunning: Boolean,
    pings: List<Float>,
    down: List<Float>,
    up: List<Float>,
    connectedSince: Long,
    modifier: Modifier = Modifier
) {
    var now by remember { mutableLongStateOf(SystemClock.elapsedRealtime()) }
    LaunchedEffect(connectedSince) {
        while (true) {
            now = SystemClock.elapsedRealtime()
            delay(1_000)
        }
    }
    val pingScale = chartScale(pings, MIN_PING_SCALE, 50f)
    val speedScale = chartScale(down + up, MIN_SPEED_SCALE, 100f)
    val pingAlt = stringResource(R.string.luxe_ping_chart)
    val speedAlt = stringResource(R.string.luxe_speed_chart)
    val unit = stringResource(R.string.luxe_ping_unit)
    Column(
        modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text(stringResource(R.string.luxe_signal_title), fontSize = 22.sp, fontWeight = FontWeight.ExtraBold)
        if (!isRunning) {
            Text(stringResource(R.string.luxe_not_connected_hint), color = Color(0xFFB7B3C4))
        }
        Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                if (isRunning && connectedSince > 0) formatDuration(now - connectedSince) else "--:--:--",
                fontSize = 44.sp,
                fontWeight = FontWeight.Light,
                letterSpacing = 3.sp
            )
            Text(stringResource(R.string.luxe_connected_time), color = Color(0xFFB7B3C4), fontSize = 12.sp)
        }
        Card {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.SpaceBetween) {
                Text(stringResource(R.string.luxe_ping), color = Color(0xFFB7B3C4), fontSize = 13.sp)
                Text("${pings.lastOrNull()?.toInt() ?: "-"} $unit", color = LuxeMint, fontSize = 30.sp, fontWeight = FontWeight.ExtraBold)
            }
            Row(Modifier.fillMaxWidth().padding(top = 8.dp)) {
                Column(Modifier.height(150.dp), verticalArrangement = Arrangement.SpaceBetween) {
                    Text("${pingScale.toInt()}", fontSize = 10.sp, color = Color(0xFF9DB0AB))
                    Text("0", fontSize = 10.sp, color = Color(0xFF9DB0AB))
                }
                Canvas(
                    Modifier
                        .weight(1f)
                        .padding(start = 8.dp)
                        .height(150.dp)
                        .semantics { contentDescription = pingAlt }
                ) {
                    grid()
                    val data = pings.tail(MAX_SAMPLES)
                    drawPath(chartPath(data, MAX_SAMPLES, pingScale, true), LuxeMint.copy(alpha = 0.14f))
                    drawPath(chartPath(data, MAX_SAMPLES, pingScale, false), LuxeMint, style = Stroke(width = 3f))
                }
            }
            Row(Modifier.fillMaxWidth().padding(top = 6.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                val min = pings.minOrNull()?.toInt()?.toString() ?: "-"
                val max = pings.maxOrNull()?.toInt()?.toString() ?: "-"
                val avg = if (pings.isEmpty()) "-" else pings.average().toInt().toString()
                Text("${stringResource(R.string.luxe_min)} $min", fontSize = 12.sp, color = Color(0xFFB7B3C4))
                Text("${stringResource(R.string.luxe_avg)} $avg", fontSize = 12.sp, color = Color(0xFFB7B3C4))
                Text("${stringResource(R.string.luxe_max)} $max", fontSize = 12.sp, color = Color(0xFFB7B3C4))
            }
        }
        Card {
            val speedUnit = stringResource(R.string.luxe_speed_unit)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("${stringResource(R.string.luxe_download)} ${down.lastOrNull()?.toInt() ?: 0}", color = LuxeMint, fontSize = 13.sp)
                Text("${stringResource(R.string.luxe_upload)} ${up.lastOrNull()?.toInt() ?: 0}", color = UploadBlue, fontSize = 13.sp)
                Text(speedUnit, color = Color(0xFFB7B3C4), fontSize = 13.sp)
            }
            Canvas(
                Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp)
                    .height(110.dp)
                    .semantics { contentDescription = speedAlt }
            ) {
                grid()
                drawPath(chartPath(down.tail(MAX_SAMPLES), MAX_SAMPLES, speedScale, false), LuxeMint, style = Stroke(width = 3f))
                drawPath(
                    chartPath(up.tail(MAX_SAMPLES), MAX_SAMPLES, speedScale, false), UploadBlue,
                    style = Stroke(width = 3f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(14f, 8f)))
                )
            }
        }
    }
}

internal const val MAX_SAMPLES = 60

/** Elapsed time as HH:MM:SS. */
internal fun formatDuration(millis: Long): String {
    val total = (millis / 1000).coerceAtLeast(0)
    return "%02d:%02d:%02d".format(total / 3600, total % 3600 / 60, total % 60)
}
