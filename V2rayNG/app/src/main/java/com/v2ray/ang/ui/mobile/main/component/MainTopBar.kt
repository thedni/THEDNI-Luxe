package com.v2ray.ang.ui.mobile.main.component

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.v2ray.ang.R

/** Brand name in spaced gold capitals and the language switch. */
@Composable
fun MainTopBar(isLoading: Boolean) {
    Column(Modifier.windowInsetsPadding(WindowInsets.statusBars)) {
        Row(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                stringResource(R.string.app_name),
                color = LuxeGold,
                fontSize = 18.sp,
                fontWeight = FontWeight.Medium,
                letterSpacing = 7.sp
            )
            LuxeLanguageButton()
        }
        AnimatedVisibility(visible = isLoading, enter = expandVertically(), exit = shrinkVertically()) {
            LinearProgressIndicator(Modifier.fillMaxWidth(), color = LuxeGold)
        }
    }
}
