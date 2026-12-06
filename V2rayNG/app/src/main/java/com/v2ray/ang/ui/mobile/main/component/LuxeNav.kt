package com.v2ray.ang.ui.mobile.main.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.v2ray.ang.R
import com.v2ray.ang.ui.mobile.main.MainAction

internal enum class LuxeTab { Servers, Signal, Map }

/**
 * Servers, Signal and Map switch the page, Settings opens the menu drawer, and the centre button
 * opens one menu with everything for adding configs plus the former three-dot actions.
 */
@Composable
internal fun LuxeBottomNav(
    selected: LuxeTab,
    onSelect: (LuxeTab) -> Unit,
    onSettings: () -> Unit,
    onImport: (MainAction) -> Unit,
    onMore: (MainMoreMenuAction) -> Unit
) {
    var showMenu by remember { mutableStateOf(false) }
    val shape = RoundedCornerShape(28.dp)
    Row(
        Modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(horizontal = 14.dp, vertical = 8.dp)
            .clip(shape)
            .background(Color(0xFF0C0C10))
            .border(1.dp, LuxeGold.copy(alpha = 0.35f), shape)
            .padding(horizontal = 6.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        NavItem(R.drawable.ic_luxe_servers, stringResource(R.string.luxe_nav_servers), selected == LuxeTab.Servers, modifier = Modifier.weight(1f)) { onSelect(LuxeTab.Servers) }
        NavItem(R.drawable.ic_luxe_signal, stringResource(R.string.luxe_nav_signal), selected == LuxeTab.Signal, modifier = Modifier.weight(1f)) { onSelect(LuxeTab.Signal) }
        Box(Modifier.weight(1f)) {
            NavItem(R.drawable.ic_luxe_add, stringResource(R.string.luxe_nav_add), showMenu, big = true, modifier = Modifier.fillMaxWidth()) {
                showMenu = true
            }
            val menuScroll = rememberScrollState()
            DropdownMenu(
                expanded = showMenu,
                onDismissRequest = { showMenu = false },
                scrollState = menuScroll,
                containerColor = MaterialTheme.colorScheme.surface,
                modifier = Modifier.height(480.dp)
            ) {
                ImportMenuContent { action ->
                    showMenu = false
                    onImport(action)
                }
                HorizontalDivider()
                MoreMenuContent { action ->
                    showMenu = false
                    onMore(action)
                }
            }
        }
        NavItem(R.drawable.ic_luxe_map, stringResource(R.string.luxe_nav_map), selected == LuxeTab.Map, modifier = Modifier.weight(1f)) { onSelect(LuxeTab.Map) }
        NavItem(R.drawable.ic_luxe_settings, stringResource(R.string.luxe_nav_settings), false, modifier = Modifier.weight(1f), onClick = onSettings)
    }
}

@Composable
private fun NavItem(icon: Int, label: String, active: Boolean, big: Boolean = false, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Column(
        modifier
            .clip(RoundedCornerShape(18.dp))
            .selectable(selected = active, role = Role.Tab, onClick = onClick)
            .padding(vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        val tint = if (active) LuxeGold else Color(0xFFD7D3E0)
        Icon(painterResource(icon), contentDescription = null, tint = tint, modifier = Modifier.size(if (big) 30.dp else 24.dp))
        Text(
            label,
            color = tint,
            fontSize = 11.sp,
            fontWeight = if (active) FontWeight.Bold else FontWeight.Normal,
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
