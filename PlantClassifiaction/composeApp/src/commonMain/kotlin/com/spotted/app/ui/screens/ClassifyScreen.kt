package com.spotted.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.spotted.app.data.PlantType
import com.spotted.app.data.classifiablePlants
import com.spotted.app.theme.SpottedColors
import com.spotted.app.ui.components.ChevronDirection
import com.spotted.app.ui.components.ChevronGlyph
import com.spotted.app.ui.components.PlantIllustration
import com.spotted.app.ui.components.SpottedCard

@Composable
fun ClassifyScreen(onPlantSelected: (PlantType) -> Unit, modifier: Modifier = Modifier) {
    Column(
        modifier.fillMaxSize().verticalScroll(rememberScrollState()).statusBarsPadding().padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text("Classify", style = MaterialTheme.typography.headlineLarge, color = SpottedColors.TextPrimary)
            Text("Which plant are you checking today?", style = MaterialTheme.typography.bodyLarge, color = SpottedColors.TextSecondary)
        }

        classifiablePlants.forEach { plant ->
            SpottedCard(onClick = { onPlantSelected(plant.type) }, modifier = Modifier.fillMaxWidth()) {
                Row(
                    Modifier.padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(18.dp),
                ) {
                    Box(Modifier.size(96.dp).background(SpottedColors.SurfaceTint, RoundedCornerShape(22.dp)).padding(10.dp)) {
                        PlantIllustration(plant.type, Modifier.fillMaxSize(), cut = SpottedColors.SurfaceTint)
                    }
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(plant.commonName, style = MaterialTheme.typography.titleLarge, color = SpottedColors.TextPrimary)
                        Text(plant.scientificName, style = MaterialTheme.typography.bodyMedium, color = SpottedColors.TextSecondary)
                        Text("Tap to open camera", style = MaterialTheme.typography.labelMedium, color = SpottedColors.PrimaryDeep)
                    }
                    ChevronGlyph(SpottedColors.TextSecondary, Modifier.size(18.dp), ChevronDirection.Right)
                }
            }
        }
    }
}
