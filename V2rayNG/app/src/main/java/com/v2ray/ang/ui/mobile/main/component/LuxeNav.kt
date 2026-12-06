package com.v2ray.ang.ui.mobile.main.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.DropdownMenu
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

/** Servers, Signal, Map switch the page; Settings opens settings; Add config opens the import menu. */
@Composable
internal fun LuxeBottomNav(
    selected: LuxeTab,
    onSelect: (LuxeTab) -> Unit,
    onSettings: () -> Unit,
    onAction: (MainAction) -> Unit
) {
    var showImport by remember { mutableStateOf(false) }
    val shape = RoundedCornerShape(28.dp)
    Row(
        Modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(horizontal = 12.dp, vertical = 8.dp)
            .clip(shape)
            .background(Color(0xFF14141A))
            .border(1.dp, Color.White.copy(alpha = 0.15f), shape)
            .padding(6.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        NavItem(stringResource(R.string.luxe_nav_servers), selected == LuxeTab.Servers) { onSelect(LuxeTab.Servers) }
        NavItem(stringResource(R.string.luxe_nav_signal), selected == LuxeTab.Signal) { onSelect(LuxeTab.Signal) }
        NavItem(stringResource(R.string.luxe_nav_map), selected == LuxeTab.Map) { onSelect(LuxeTab.Map) }
        NavItem(stringResource(R.string.luxe_nav_settings), false, onSettings)
        Box(Modifier.weight(1f)) {
            NavItem(stringResource(R.string.luxe_nav_add), false, Modifier.fillMaxWidth()) { showImport = true }
            DropdownMenu(
                expanded = showImport,
                onDismissRequest = { showImport = false },
                containerColor = MaterialTheme.colorScheme.surface
            ) {
                ImportMenuContent { action ->
                    showImport = false
                    onAction(action)
                }
            }
        }
    }
}

@Composable
private fun RowScope.NavItem(label: String, active: Boolean, onClick: () -> Unit) =
    NavItem(label, active, Modifier.weight(1f), onClick)

@Composable
private fun NavItem(label: String, active: Boolean, modifier: Modifier, onClick: () -> Unit) {
    Box(
        modifier
            .height(48.dp)
            .clip(RoundedCornerShape(22.dp))
            .background(if (active) LuxeGold.copy(alpha = 0.2f) else Color.Transparent)
            .selectable(selected = active, role = Role.Tab, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(
            label,
            color = if (active) Color(0xFFF6E2B3) else Color(0xFFC9C5D6),
            fontSize = 11.sp,
            fontWeight = if (active) FontWeight.Bold else FontWeight.Normal,
            textAlign = TextAlign.Center,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
    }
}
