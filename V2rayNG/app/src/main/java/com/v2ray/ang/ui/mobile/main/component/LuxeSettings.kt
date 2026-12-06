package com.v2ray.ang.ui.mobile.main.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.v2ray.ang.R
import com.v2ray.ang.handler.AppLocaleManager

/** The app's own settings: only the language. */
@Composable
internal fun LuxeSettings(modifier: Modifier = Modifier) {
    val persian = LocalConfiguration.current.locales[0].language == "fa"
    Column(
        modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text(stringResource(R.string.luxe_settings_title), fontSize = 26.sp, fontWeight = FontWeight.ExtraBold)
        Text(stringResource(R.string.luxe_language), color = Color(0xFFB7B3C4), fontSize = 13.sp)
        LanguageRow(stringResource(R.string.luxe_lang_fa), persian) { AppLocaleManager.setApplicationLanguage("fa") }
        LanguageRow(stringResource(R.string.luxe_lang_en), !persian) { AppLocaleManager.setApplicationLanguage("en") }
    }
}

@Composable
private fun LanguageRow(label: String, selected: Boolean, onClick: () -> Unit) {
    val shape = RoundedCornerShape(22.dp)
    Row(
        Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(if (selected) LuxeGold.copy(alpha = 0.13f) else Color.White.copy(alpha = 0.065f))
            .border(1.dp, if (selected) LuxeGold else Color.White.copy(alpha = 0.14f), shape)
            .selectable(selected = selected, role = Role.RadioButton, onClick = onClick)
            .padding(horizontal = 18.dp, vertical = 18.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = if (selected) LuxeGold else Color(0xFFF5F3EE))
    }
}
