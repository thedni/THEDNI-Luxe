package com.v2ray.ang.ui.mobile.main.component

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.v2ray.ang.R
import com.v2ray.ang.dto.LocateTarget
import com.v2ray.ang.dto.entities.ProfileItem
import com.v2ray.ang.ui.mobile.compose.colorPingRed

/**
 * One horizontally scrolling row of small server cards with their ping. Tap selects, long press
 * opens share, edit and delete.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
internal fun ServerChipRow(
    rows: List<ServerRowUiModel>,
    selectedGuid: String?,
    locateTarget: LocateTarget?,
    onLocateHandled: () -> Unit,
    onSelect: (String) -> Unit,
    onMore: (String, ProfileItem) -> Unit,
    modifier: Modifier = Modifier
) {
    val state = rememberLazyListState()
    // Keyed on the selection only, so a ping update never pulls the row back while the user scrolls.
    LaunchedEffect(selectedGuid, rows.isNotEmpty()) {
        val index = rows.indexOfFirst { it.guid == selectedGuid }
        if (index >= 0) state.animateScrollToItem(index)
    }
    LaunchedEffect(locateTarget) {
        val target = locateTarget ?: return@LaunchedEffect
        val index = rows.indexOfFirst { it.guid == target.serverGuid }
        if (index < 0) return@LaunchedEffect
        state.scrollToItem(index)
        onLocateHandled()
    }
    LazyRow(
        state = state,
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
        horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(10.dp)
    ) {
        itemsIndexed(rows, key = { _, row -> row.guid }) { _, row ->
            val selected = row.guid == selectedGuid
            val description = if (selected) stringResource(R.string.acc_selected_server) else null
            val shape = RoundedCornerShape(22.dp)
            Column(
                Modifier
                    .width(132.dp)
                    .height(96.dp)
                    .clip(shape)
                    .background(if (selected) LuxeGold.copy(alpha = 0.16f) else Color.White.copy(alpha = 0.06f))
                    .border(1.dp, if (selected) LuxeGold else Color.White.copy(alpha = 0.16f), shape)
                    .semantics { if (description != null) stateDescription = description }
                    .combinedClickable(onClick = { onSelect(row.guid) }, onLongClick = { onMore(row.guid, row.profile) })
                    .padding(horizontal = 12.dp, vertical = 10.dp)
            ) {
                Text(
                    row.remarks,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.weight(1f))
                Text(
                    row.profile.configType.name,
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1
                )
                val delay = row.testDelayMillis
                Text(
                    when {
                        delay > 0 -> stringResource(R.string.server_test_delay_value, delay)
                        delay < 0 -> "✕"
                        else -> stringResource(R.string.luxe_no_ping)
                    },
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (delay < 0) colorPingRed else LuxeMint,
                    maxLines = 1
                )
            }
        }
    }
}
