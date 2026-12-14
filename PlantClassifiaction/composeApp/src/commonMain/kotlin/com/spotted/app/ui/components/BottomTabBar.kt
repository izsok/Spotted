package com.spotted.app.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.RowScope
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.spotted.app.theme.SpottedColors

enum class Tab(val label: String) { Home("Home"), Classify("Classify"), Plants("Plants") }

/** iOS-style translucent tab bar with a hairline top border. */
@Composable
fun BottomTabBar(selected: Tab, onSelect: (Tab) -> Unit, modifier: Modifier = Modifier) {
    Column(modifier.background(Color.White.copy(alpha = 0.94f))) {
        HorizontalDivider(color = SpottedColors.Border)
        Row(
            Modifier.fillMaxWidth().navigationBarsPadding().padding(top = 8.dp, bottom = 6.dp),
            horizontalArrangement = Arrangement.SpaceAround,
        ) {
            Tab.entries.forEach { tab ->
                TabItem(tab, tab == selected) { onSelect(tab) }
            }
        }
    }
}

@Composable
private fun RowScope.TabItem(tab: Tab, selected: Boolean, onClick: () -> Unit) {
    val tint by animateColorAsState(if (selected) SpottedColors.PrimaryDeep else SpottedColors.TextSecondary.copy(alpha = 0.7f))
    Column(
        Modifier.weight(1f).plainClickable(onClick),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(3.dp),
    ) {
        val iconModifier = Modifier.size(26.dp)
        when (tab) {
            Tab.Home -> HomeGlyph(tint, iconModifier)
            Tab.Classify -> ScanGlyph(tint, iconModifier)
            Tab.Plants -> PlantsGlyph(tint, iconModifier)
        }
        Text(tab.label, style = MaterialTheme.typography.labelMedium, color = tint)
    }
}
