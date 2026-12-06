package uz.yuki.companion.ui.settings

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
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import uz.yuki.companion.ui.theme.WinterPalette
import kotlin.math.roundToInt

@Composable
fun SettingsScreen(app: YukiApplication) {
    val scope = rememberCoroutineScope()
    val settings by app.currentSettings.collectAsStateWithLifecycle()

    fun saveAudio(
        muted: Boolean = settings.audioMuted,
        sfx: Float = settings.sfxVolume,
        tts: Boolean = settings.ttsEnabled,
        ttsVol: Float = settings.ttsVolume
    ) {
        scope.launch {
            app.preferences.updateAudio(muted, sfx, tts, ttsVol)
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
            Text("Audio va Umumiy Sozlamalar", style = MaterialTheme.typography.headlineMedium)

            FrostCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Ovozni o'chirish (Mute)", style = MaterialTheme.typography.titleMedium)
                        Text("Ilova tovushsiz ham to'liq ishlaydi", style = MaterialTheme.typography.labelMedium)
                    }
                    Switch(checked = settings.audioMuted, onCheckedChange = { saveAudio(muted = it) })
                }

                Spacer(modifier = Modifier.height(10.dp))
                Text("Effektlar ovozi (SFX): ${(settings.sfxVolume * 100).roundToInt()}%", style = MaterialTheme.typography.titleMedium)
                Slider(
                    value = settings.sfxVolume,
                    onValueChange = { saveAudio(sfx = it) },
                    enabled = !settings.audioMuted
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Ovozli o'qish (Android TTS)", style = MaterialTheme.typography.titleMedium)
                        Text("Javoblarni ovozda o'qib berish", style = MaterialTheme.typography.labelMedium)
                    }
                    Switch(
                        checked = settings.ttsEnabled,
                        onCheckedChange = { saveAudio(tts = it) },
                        enabled = !settings.audioMuted
                    )
                }

                Text("TTS ovoz balandligi: ${(settings.ttsVolume * 100).roundToInt()}%", style = MaterialTheme.typography.titleMedium)
                Slider(
                    value = settings.ttsVolume,
                    onValueChange = { saveAudio(ttsVol = it) },
                    enabled = !settings.audioMuted && settings.ttsEnabled
                )
            }

            FrostCard {
                Text("Sozlamalarni tiklash", style = MaterialTheme.typography.titleMedium)
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedButton(
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = WinterPalette.ErrorRose),
                    onClick = { scope.launch { app.preferences.resetAll() } }
                ) {
                    Text("Boshlang'ich holatga qaytarish")
                }
            }
        }
    }
}
