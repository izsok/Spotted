package com.spotted.app.ui.screens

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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.unit.dp
import com.spotted.app.data.PlantType
import com.spotted.app.theme.SpottedColors
import com.spotted.app.ui.components.ChevronDirection
import com.spotted.app.ui.components.ChevronGlyph
import com.spotted.app.ui.components.PlantIllustration
import com.spotted.app.ui.components.SpottedCard
import com.spotted.app.ui.components.SpottedLogo
import com.spotted.app.ui.components.plainClickable

@Composable
fun HomeScreen(onStartClassify: () -> Unit, onOpenPlants: () -> Unit, modifier: Modifier = Modifier) {
    Column(
        modifier.fillMaxSize().verticalScroll(rememberScrollState()).statusBarsPadding().padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp),
    ) {
        // Header: logo + title
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            SpottedLogo(size = 56.dp)
            Column {
                Text("Spotted", style = MaterialTheme.typography.headlineLarge, color = SpottedColors.TextPrimary)
                Text("Know your plants, spot the signs", style = MaterialTheme.typography.bodyMedium, color = SpottedColors.TextSecondary)
            }
        }

        // Welcome card
        Box(
            Modifier.fillMaxWidth()
                .background(Brush.linearGradient(listOf(SpottedColors.Primary, SpottedColors.PrimaryDeep)), RoundedCornerShape(24.dp))
                .padding(22.dp),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Welcome back 🌿", style = MaterialTheme.typography.headlineMedium, color = androidx.compose.ui.graphics.Color.White)
                Text(
                    "Snap a leaf and soon we'll help you tell if your plant is thriving or needs a little care.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = androidx.compose.ui.graphics.Color.White.copy(alpha = 0.92f),
                )
                Spacer(Modifier.height(6.dp))
                Box(
                    Modifier.background(androidx.compose.ui.graphics.Color.White, RoundedCornerShape(50))
                        .plainClickable(onStartClassify)
                        .padding(horizontal = 18.dp, vertical = 10.dp),
                ) {
                    Text("Start classifying", style = MaterialTheme.typography.labelLarge, color = SpottedColors.PrimaryDeep)
                }
            }
        }

        Text("Your plant guide", style = MaterialTheme.typography.titleLarge, color = SpottedColors.TextPrimary)

        SpottedCard(onClick = onOpenPlants, color = SpottedColors.Surface, modifier = Modifier.fillMaxWidth()) {
            Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy((-14).dp)) {
                    PlantType.entries.forEach { type ->
                        Box(
                            Modifier.size(56.dp).background(SpottedColors.SurfaceTint, RoundedCornerShape(18.dp)).padding(6.dp),
                        ) { PlantIllustration(type, Modifier.fillMaxSize(), cut = SpottedColors.SurfaceTint) }
                    }
                }
                Column(Modifier.weight(1f)) {
                    Text("Read about plants", style = MaterialTheme.typography.titleMedium, color = SpottedColors.TextPrimary)
                    Text("Care tips and signs to watch for", style = MaterialTheme.typography.bodyMedium, color = SpottedColors.TextSecondary)
                }
                ChevronGlyph(SpottedColors.TextSecondary, Modifier.size(18.dp), ChevronDirection.Right)
            }
        }
    }
}
