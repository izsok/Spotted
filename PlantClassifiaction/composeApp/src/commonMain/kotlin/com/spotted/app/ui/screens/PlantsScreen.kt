package com.spotted.app.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.spotted.app.data.PlantCatalog
import com.spotted.app.data.PlantCondition
import com.spotted.app.data.PlantInfo
import com.spotted.app.data.Severity
import com.spotted.app.theme.SpottedColors
import com.spotted.app.ui.components.ChevronDirection
import com.spotted.app.ui.components.ChevronGlyph
import com.spotted.app.ui.components.Pill
import com.spotted.app.ui.components.PlantIllustration
import com.spotted.app.ui.components.SpottedCard

@Composable
fun PlantsScreen(modifier: Modifier = Modifier) {
    Column(
        modifier.fillMaxSize().verticalScroll(rememberScrollState()).statusBarsPadding().padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text("Plants", style = MaterialTheme.typography.headlineLarge, color = SpottedColors.TextPrimary)
            Text("Care basics and signs to watch for", style = MaterialTheme.typography.bodyLarge, color = SpottedColors.TextSecondary)
        }
        PlantCatalog.forEachIndexed { index, plant ->
            PlantCard(plant, initiallyExpanded = index == 0)
        }
    }
}

@Composable
private fun PlantCard(plant: PlantInfo, initiallyExpanded: Boolean) {
    var expanded by rememberSaveable(plant.type.name) { mutableStateOf(initiallyExpanded) }
    val chevronRotation by animateFloatAsState(if (expanded) 180f else 0f)

    SpottedCard(onClick = { expanded = !expanded }, modifier = Modifier.fillMaxWidth().animateContentSize()) {
        Column(Modifier.padding(18.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                Box(Modifier.size(72.dp).background(SpottedColors.SurfaceTint, RoundedCornerShape(20.dp)).padding(8.dp)) {
                    PlantIllustration(plant.type, Modifier.fillMaxSize(), cut = SpottedColors.SurfaceTint)
                }
                Column(Modifier.weight(1f)) {
                    Text(plant.shortName, style = MaterialTheme.typography.titleLarge, color = SpottedColors.TextPrimary)
                    Text(plant.commonName, style = MaterialTheme.typography.bodyMedium, color = SpottedColors.TextSecondary)
                    Text(plant.scientificName, style = MaterialTheme.typography.labelMedium, color = SpottedColors.PrimaryDeep)
                }
                ChevronGlyph(SpottedColors.TextSecondary, Modifier.size(20.dp).rotate(chevronRotation), ChevronDirection.Down)
            }

            AnimatedVisibility(expanded) {
                Column(Modifier.padding(top = 16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Text(plant.summary, style = MaterialTheme.typography.bodyLarge, color = SpottedColors.TextPrimary)

                    SectionTitle("Care")
                    Column(
                        Modifier.fillMaxWidth().background(SpottedColors.Background, RoundedCornerShape(16.dp)).padding(horizontal = 14.dp),
                    ) {
                        plant.careTips.forEachIndexed { i, tip ->
                            if (i > 0) HorizontalDivider(color = SpottedColors.Border)
                            Row(Modifier.padding(vertical = 10.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                Text(tip.label, Modifier.weight(0.28f), style = MaterialTheme.typography.labelLarge, color = SpottedColors.PrimaryDeep)
                                Text(tip.detail, Modifier.weight(0.72f), style = MaterialTheme.typography.bodyMedium, color = SpottedColors.TextPrimary)
                            }
                        }
                    }

                    SectionTitle("What to look for")
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        plant.conditions.forEach { ConditionRow(it) }
                    }
                }
            }
        }
    }
}

@Composable
private fun SectionTitle(text: String) =
    Text(text, style = MaterialTheme.typography.titleMedium, color = SpottedColors.TextPrimary)

@Composable
private fun ConditionRow(condition: PlantCondition) {
    val (bg, fg, label) = when (condition.severity) {
        Severity.Healthy -> Triple(SpottedColors.SurfaceTint, SpottedColors.PrimaryDeep, "Healthy")
        Severity.Mild -> Triple(SpottedColors.WarningSoft, Color(0xFF9A6B2F), "Watch")
        Severity.Serious -> Triple(SpottedColors.DangerSoft, Color(0xFFA2493C), "Act soon")
    }
    Column(
        Modifier.fillMaxWidth().background(SpottedColors.Background, RoundedCornerShape(16.dp)).padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
            Text(condition.name, style = MaterialTheme.typography.titleMedium, color = SpottedColors.TextPrimary)
            Pill(label, bg, fg)
        }
        Text(condition.description, style = MaterialTheme.typography.bodyMedium, color = SpottedColors.TextSecondary)
    }
}
