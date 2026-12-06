package com.v2ray.ang.ui.mobile.main.component

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.v2ray.ang.R
import com.v2ray.ang.dto.entities.ProfileItem

private val MediumPing = Color(0xFFFFD27A)
private val HighPing = Color(0xFFFF8A8A)

/** Green for a good ping, yellow for a medium one, red for a high one or no response. */
private fun PingLevel.color(): Color = when (this) {
    PingLevel.Good -> LuxeMint
    PingLevel.Medium -> MediumPing
    PingLevel.High, PingLevel.Failed -> HighPing
    PingLevel.Untested -> Color(0xFFB7B3C4)
}

/** All servers of every group in one tidy list. Tap selects, long press opens share, edit and delete. */
@OptIn(ExperimentalFoundationApi::class)
@Composable
internal fun LuxeServers(
    rows: List<ServerRowUiModel>,
    selectedGuid: String?,
    isTesting: Boolean,
    onSelect: (String) -> Unit,
    onMore: (String, ProfileItem) -> Unit,
    onPaste: () -> Unit,
    onScan: () -> Unit,
    onPingAll: () -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier.fillMaxWidth(),
        contentPadding = PaddingValues(horizontal = 34.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Text(stringResource(R.string.luxe_my_servers), fontSize = 26.sp, fontWeight = FontWeight.ExtraBold)
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    ActionButton(stringResource(R.string.luxe_paste_config), filled = true, Modifier.weight(1f), onPaste)
                    ActionButton(stringResource(R.string.luxe_scan_qr), filled = false, Modifier.weight(1f), onScan)
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text(stringResource(R.string.luxe_servers_count, rows.size), fontSize = 13.sp, color = Color(0xFFB7B3C4))
                    val shape = RoundedCornerShape(16.dp)
                    Text(
                        stringResource(R.string.luxe_ping_all),
                        color = if (isTesting) Color(0xFFB7B3C4) else LuxeMint,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier
                            .clip(shape)
                            .background(LuxeMint.copy(alpha = 0.1f))
                            .border(1.dp, LuxeMint.copy(alpha = 0.4f), shape)
                            .clickable(enabled = !isTesting, role = Role.Button, onClick = onPingAll)
                            .padding(horizontal = 16.dp, vertical = 12.dp)
                    )
                }
                if (rows.isEmpty()) {
                    Text(stringResource(R.string.luxe_no_servers), color = Color(0xFFB7B3C4), textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth().padding(top = 24.dp))
                }
            }
        }
        items(rows, key = { it.guid }) { row ->
            val selected = row.guid == selectedGuid
            val description = if (selected) stringResource(R.string.acc_selected_server) else null
            val shape = RoundedCornerShape(26.dp)
            val level = pingLevel(row.testDelayMillis)
            Row(
                Modifier
                    .fillMaxWidth()
                    .clip(shape)
                    .background(if (selected) LuxeGold.copy(alpha = 0.13f) else Color.White.copy(alpha = 0.065f))
                    .border(1.dp, if (selected) LuxeGold else Color.White.copy(alpha = 0.14f), shape)
                    .semantics { if (description != null) stateDescription = description }
                    .combinedClickable(onClick = { onSelect(row.guid) }, onLongClick = { onMore(row.guid, row.profile) })
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Flag(
                    code = countryCodeFromRemarks(row.remarks),
                    emojiSize = 26,
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .border(2.dp, Color.White.copy(alpha = 0.35f), CircleShape)
                )
                Column(Modifier.weight(1f)) {
                    Text(row.remarks, fontSize = 15.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(
                        if (selected) "${row.typeDescription} · ${stringResource(R.string.luxe_selected)}" else row.typeDescription,
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Text(
                    when (level) {
                        PingLevel.Untested -> stringResource(R.string.luxe_no_ping)
                        PingLevel.Failed -> stringResource(R.string.luxe_no_response)
                        else -> stringResource(R.string.server_test_delay_value, row.testDelayMillis)
                    },
                    color = level.color(),
                    fontSize = if (level == PingLevel.Failed) 13.sp else 14.sp,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
private fun ActionButton(label: String, filled: Boolean, modifier: Modifier, onClick: () -> Unit) {
    val shape = RoundedCornerShape(18.dp)
    Text(
        label,
        modifier = modifier
            .height(48.dp)
            .clip(shape)
            .background(if (filled) LuxeGold else Color.White.copy(alpha = 0.07f))
            .border(1.dp, if (filled) LuxeGold else Color.White.copy(alpha = 0.18f), shape)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(top = 13.dp),
        color = if (filled) Color(0xFF17120A) else MaterialTheme.colorScheme.onBackground,
        fontSize = 14.sp,
        fontWeight = if (filled) FontWeight.ExtraBold else FontWeight.Bold,
        textAlign = TextAlign.Center,
        maxLines = 1
    )
}
