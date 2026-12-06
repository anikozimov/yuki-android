package uz.yuki.companion.ui.appearance

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.launch
import uz.yuki.companion.YukiApplication
import uz.yuki.companion.ui.theme.FrostCard
import uz.yuki.companion.ui.theme.WinterBackground
import kotlin.math.roundToInt

@Composable
fun AppearanceScreen(app: YukiApplication) {
    val scope = rememberCoroutineScope()
    val settings by app.currentSettings.collectAsStateWithLifecycle()

    WinterBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("Ko'rinish va Grafika", style = MaterialTheme.typography.headlineMedium)

            FrostCard {
                Text("YUKI o'lchami: ${(settings.characterScale * 100).roundToInt()}%", style = MaterialTheme.typography.titleMedium)
                Slider(
                    value = settings.characterScale,
                    onValueChange = { scale ->
                        scope.launch {
                            app.preferences.updateAppearance(scale, settings.characterAlpha, settings.targetFps, settings.batterySaverMode)
                        }
                    },
                    valueRange = 0.6f..1.5f
                )

                Text("Shaffoflik (Opacity): ${(settings.characterAlpha * 100).roundToInt()}%", style = MaterialTheme.typography.titleMedium)
                Slider(
                    value = settings.characterAlpha,
                    onValueChange = { alpha ->
                        scope.launch {
                            app.preferences.updateAppearance(settings.characterScale, alpha, settings.targetFps, settings.batterySaverMode)
                        }
                    },
                    valueRange = 0.45f..1.0f
                )

                Text("Kadr tezligi (FPS): ${settings.targetFps} FPS", style = MaterialTheme.typography.titleMedium)
                Slider(
                    value = settings.targetFps.toFloat(),
                    onValueChange = { fps ->
                        scope.launch {
                            app.preferences.updateAppearance(settings.characterScale, settings.characterAlpha, fps.roundToInt(), settings.batterySaverMode)
                        }
                    },
                    valueRange = 15f..60f
                )
            }

            FrostCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Batareyani tejash rejimi", style = MaterialTheme.typography.titleMedium)
                        Text("Animatsiya FPS ni 12 ga tushiradi", style = MaterialTheme.typography.labelMedium)
                    }
                    Switch(
                        checked = settings.batterySaverMode,
                        onCheckedChange = { checked ->
                            scope.launch {
                                app.preferences.updateAppearance(settings.characterScale, settings.characterAlpha, settings.targetFps, checked)
                            }
                        }
                    )
                }
            }
        }
    }
}
