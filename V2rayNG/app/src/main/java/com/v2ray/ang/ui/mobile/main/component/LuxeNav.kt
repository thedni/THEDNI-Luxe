package com.v2ray.ang.ui.mobile.main.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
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

internal enum class LuxeTab { Home, Servers, Signal, Map, Settings }

/**
 * Home, Servers, Signal, Map and Settings switch the page. The centre button opens a menu with the
 * two ways to add a config: from a QR code or from the clipboard.
 */
@Composable
internal fun LuxeBottomNav(
    selected: LuxeTab,
    onSelect: (LuxeTab) -> Unit,
    onImport: (MainAction) -> Unit
) {
    var showMenu by remember { mutableStateOf(false) }
    val shape = RoundedCornerShape(28.dp)
    Row(
        Modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(horizontal = 10.dp, vertical = 8.dp)
            .clip(shape)
            .background(Color(0xFF0C0C10))
            .border(1.dp, LuxeGold.copy(alpha = 0.35f), shape)
            .padding(horizontal = 4.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        NavItem(R.drawable.ic_luxe_home, stringResource(R.string.luxe_nav_home), selected == LuxeTab.Home, modifier = Modifier.weight(1f)) { onSelect(LuxeTab.Home) }
        NavItem(R.drawable.ic_luxe_servers, stringResource(R.string.luxe_nav_servers), selected == LuxeTab.Servers, modifier = Modifier.weight(1f)) { onSelect(LuxeTab.Servers) }
        Box(Modifier.weight(1f)) {
            NavItem(R.drawable.ic_luxe_add, stringResource(R.string.luxe_nav_add), showMenu, big = true, modifier = Modifier.fillMaxWidth()) {
                showMenu = true
            }
            DropdownMenu(
                expanded = showMenu,
                onDismissRequest = { showMenu = false },
                containerColor = MaterialTheme.colorScheme.surface
            ) {
                DropdownMenuItem(
                    text = { Text(stringResource(R.string.luxe_import_qr)) },
                    onClick = { showMenu = false; onImport(MainAction.ImportQRcode) }
                )
                DropdownMenuItem(
                    text = { Text(stringResource(R.string.luxe_import_clipboard)) },
                    onClick = { showMenu = false; onImport(MainAction.ImportClipboard) }
                )
            }
        }
        NavItem(R.drawable.ic_luxe_signal, stringResource(R.string.luxe_nav_signal), selected == LuxeTab.Signal, modifier = Modifier.weight(1f)) { onSelect(LuxeTab.Signal) }
        NavItem(R.drawable.ic_luxe_map, stringResource(R.string.luxe_nav_map), selected == LuxeTab.Map, modifier = Modifier.weight(1f)) { onSelect(LuxeTab.Map) }
        NavItem(R.drawable.ic_luxe_settings, stringResource(R.string.luxe_nav_settings), selected == LuxeTab.Settings, modifier = Modifier.weight(1f)) { onSelect(LuxeTab.Settings) }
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
            fontSize = 10.sp,
            fontWeight = if (active) FontWeight.Bold else FontWeight.Normal,
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
