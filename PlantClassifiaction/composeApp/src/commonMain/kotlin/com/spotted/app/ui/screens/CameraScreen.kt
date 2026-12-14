package com.spotted.app.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.spotted.app.data.PlantType
import com.spotted.app.data.plantInfo
import com.spotted.app.theme.SpottedColors
import com.spotted.app.ui.components.ChevronDirection
import com.spotted.app.ui.components.ChevronGlyph
import com.spotted.app.ui.components.PlantIllustration
import com.spotted.app.ui.components.plainClickable

/**
 * Capture screen for a selected plant.
 *
 * The viewfinder is a placeholder; a real camera preview will replace [ViewfinderPlaceholder]
 * and [onCapture] is the hook where the picture will eventually be handed to a classifier.
 */
@Composable
fun CameraScreen(
    plant: PlantType,
    onBack: () -> Unit,
    onCapture: (PlantType) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val info = plantInfo(plant)
    Column(
        modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding().padding(horizontal = 20.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        // Top bar: back + plant badge
        Box(Modifier.fillMaxWidth().height(44.dp)) {
            Row(
                Modifier.align(Alignment.CenterStart).plainClickable(onBack).padding(vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                ChevronGlyph(SpottedColors.PrimaryDeep, Modifier.size(22.dp), ChevronDirection.Left)
                Text("Classify", style = MaterialTheme.typography.bodyLarge, color = SpottedColors.PrimaryDeep)
            }
            Row(
                Modifier.align(Alignment.Center)
                    .background(SpottedColors.SurfaceTint, RoundedCornerShape(50))
                    .padding(start = 6.dp, end = 14.dp, top = 4.dp, bottom = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                PlantIllustration(plant, Modifier.size(28.dp), cut = SpottedColors.SurfaceTint)
                Text(info.commonName, style = MaterialTheme.typography.labelLarge, color = SpottedColors.TextPrimary)
            }
        }

        Spacer(Modifier.height(16.dp))

        ViewfinderPlaceholder(Modifier.weight(1f).fillMaxWidth())

        Spacer(Modifier.height(16.dp))
        Text(
            "Place a ${info.commonName.lowercase()} leaf inside the frame",
            style = MaterialTheme.typography.bodyLarge,
            color = SpottedColors.TextSecondary,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(20.dp))
        ShutterButton(onClick = { onCapture(plant) })
        Spacer(Modifier.height(12.dp))
    }
}

@Composable
private fun ViewfinderPlaceholder(modifier: Modifier = Modifier) {
    Box(
        modifier
            .background(
                Brush.verticalGradient(listOf(SpottedColors.BackgroundAlt, SpottedColors.SurfaceTint)),
                RoundedCornerShape(28.dp),
            )
            .border(1.dp, SpottedColors.Border, RoundedCornerShape(28.dp)),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(Modifier.fillMaxSize().padding(36.dp)) {
            val len = size.minDimension * 0.14f
            val sw = 5.dp.toPx()
            val c = SpottedColors.PrimaryDeep
            fun corner(x: Float, y: Float, dx: Float, dy: Float) {
                drawLine(c, Offset(x, y), Offset(x + dx, y), sw, StrokeCap.Round)
                drawLine(c, Offset(x, y), Offset(x, y + dy), sw, StrokeCap.Round)
            }
            corner(0f, 0f, len, len)
            corner(size.width, 0f, -len, len)
            corner(0f, size.height, len, -len)
            corner(size.width, size.height, -len, -len)
            drawCircle(c.copy(alpha = 0.35f), 4.dp.toPx(), center, style = Stroke(2.dp.toPx()))
        }
        Text("Camera preview", style = MaterialTheme.typography.bodyMedium, color = SpottedColors.TextSecondary.copy(alpha = 0.7f))
    }
}

/** iOS-style shutter: white ring with a green inner disc that shrinks on press. */
@Composable
private fun ShutterButton(onClick: () -> Unit) {
    var pressed by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(if (pressed) 0.86f else 1f)
    Box(
        Modifier.size(84.dp)
            .border(4.dp, SpottedColors.PrimaryDeep, CircleShape)
            .padding(7.dp)
            .scale(scale)
            .background(Brush.linearGradient(listOf(SpottedColors.Primary, SpottedColors.PrimaryDeep)), CircleShape)
            .pointerInput(Unit) {
                detectTapGestures(
                    onPress = {
                        pressed = true
                        tryAwaitRelease()
                        pressed = false
                    },
                    onTap = { onClick() },
                )
            },
        contentAlignment = Alignment.Center,
    ) {
        com.spotted.app.ui.components.CameraGlyph(Color.White, Modifier.size(30.dp), lens = SpottedColors.PrimaryDeep)
    }
}
