package uz.yuki.companion.ui.behavior

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
fun BehaviorScreen(app: YukiApplication) {
    val scope = rememberCoroutineScope()
    val settings by app.currentSettings.collectAsStateWithLifecycle()

    fun save(
        freq: Float = settings.activityFrequency,
        idleSec: Int = settings.idleDurationSeconds,
        sleep: Boolean = settings.sleepModeEnabled,
        dnd: Boolean = settings.dndEnabled,
        edge: Boolean = settings.edgeHidingEnabled,
        sens: Float = settings.gestureSensitivity
    ) {
        scope.launch {
            app.preferences.updateBehavior(freq, idleSec, sleep, dnd, edge, sens)
        }
    }

    WinterBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("Mustaqil Xulq-atvor", style = MaterialTheme.typography.headlineMedium)

            FrostCard {
                Text("Faollik darajasi: ${(settings.activityFrequency * 100).roundToInt()}%", style = MaterialTheme.typography.titleMedium)
                Slider(
                    value = settings.activityFrequency,
                    onValueChange = { save(freq = it) },
                    valueRange = 0f..1f
                )

                Text("Harakatlar orasidagi tanaffus: ${settings.idleDurationSeconds} soniya", style = MaterialTheme.typography.titleMedium)
                Slider(
                    value = settings.idleDurationSeconds.toFloat(),
                    onValueChange = { save(idleSec = it.roundToInt()) },
                    valueRange = 4f..45f
                )

                Text("Tegish sezgirligi: ${(settings.gestureSensitivity * 100).roundToInt()}%", style = MaterialTheme.typography.titleMedium)
                Slider(
                    value = settings.gestureSensitivity,
                    onValueChange = { save(sens = it) },
                    valueRange = 0.2f..1.0f
                )
            }

            FrostCard {
                BehaviorSwitchRow(
                    title = "Uyqu rejimi",
                    subtitle = "YUKI tinch uxlaydi va yurmaydi",
                    checked = settings.sleepModeEnabled,
                    onCheckedChange = { save(sleep = it) }
                )
                Spacer(modifier = Modifier.height(8.dp))
                BehaviorSwitchRow(
                    title = "Bezovta qilmaslik (DND)",
                    subtitle = "YUKI o'tirgan holda jim kuzatadi",
                    checked = settings.dndEnabled,
                    onCheckedChange = { save(dnd = it) }
                )
                Spacer(modifier = Modifier.height(8.dp))
                BehaviorSwitchRow(
                    title = "Ekran chetidan mo'ralash",
                    subtitle = "Ba'zan ekran chetiga yashirinib mo'ralaydi",
                    checked = settings.edgeHidingEnabled,
                    onCheckedChange = { save(edge = it) }
                )
            }
        }
    }
}

@Composable
private fun BehaviorSwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            Text(subtitle, style = MaterialTheme.typography.labelMedium)
        }
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}
