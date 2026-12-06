package uz.yuki.companion.ui.theme

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import uz.yuki.companion.character.animation.YukiAnimationController
import uz.yuki.companion.character.renderer.YukiCharacterView

@Composable
fun WinterBackground(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        WinterPalette.SnowWhite,
                        WinterPalette.IceSurface,
                        Color(0xFFE6F2FC)
                    )
                )
            )
    ) {
        content()
    }
}

@Composable
fun FrostCard(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = WinterPalette.FrostCard.copy(alpha = 0.94f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
        border = BorderStroke(1.dp, WinterPalette.SilverBorder)
    ) {
        Column(modifier = Modifier.padding(16.dp), content = content)
    }
}

@Composable
fun YukiPreviewCanvas(
    animationController: YukiAnimationController,
    modifier: Modifier = Modifier,
    animateLocally: Boolean = true
) {
    val frame by animationController.frame.collectAsStateWithLifecycle()

    if (animateLocally) {
        LaunchedEffect(animationController) {
            var last = System.nanoTime()
            while (isActive) {
                val now = System.nanoTime()
                val dt = ((now - last) / 1_000_000_000f).coerceIn(0.01f, 0.08f)
                last = now
                animationController.step(dt)
                delay(33L)
            }
        }
    }

    AndroidView(
        modifier = modifier,
        factory = { ctx -> YukiCharacterView(ctx) },
        update = { view -> view.updateFrame(frame, 1.0f) }
    )
}

@Composable
fun EmotionMeterBar(
    label: String,
    value: Float,
    color: Color = WinterPalette.IceBluePrimary
) {
    Column(modifier = Modifier.padding(vertical = 4.dp)) {
        Text(
            text = "$label: ${value.toInt()}%",
            style = MaterialTheme.typography.bodyMedium
        )
        LinearProgressIndicator(
            progress = { (value / 100f).coerceIn(0f, 1f) },
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 4.dp)
                .clip(RoundedCornerShape(8.dp)),
            color = color,
            trackColor = WinterPalette.IceBlueContainer
        )
    }
}
