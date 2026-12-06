package uz.yuki.companion.ui.personality

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import uz.yuki.companion.YukiApplication
import uz.yuki.companion.personality.mood.InteractionEvent
import uz.yuki.companion.ui.theme.EmotionMeterBar
import uz.yuki.companion.ui.theme.FrostCard
import uz.yuki.companion.ui.theme.WinterBackground
import uz.yuki.companion.ui.theme.WinterPalette

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PersonalityScreen(app: YukiApplication) {
    val emotion by app.emotionEngine.state.collectAsStateWithLifecycle()

    WinterBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("Shaxsiyat va Hissiyotlar", style = MaterialTheme.typography.headlineMedium)

            FrostCard {
                Text(
                    text = "Hozirgi asosiy kayfiyat: ${emotion.dominantMood().labelUz}",
                    style = MaterialTheme.typography.titleMedium,
                    color = WinterPalette.IceBluePrimary
                )
                Spacer(modifier = Modifier.height(10.dp))
                EmotionMeterBar("Xursandchilik", emotion.happiness, WinterPalette.IceBluePrimary)
                EmotionMeterBar("Mehribonlik", emotion.affection, WinterPalette.BlushPink)
                EmotionMeterBar("Energiya", emotion.energy, Color(0xFF26A69A))
                EmotionMeterBar("Zerikish", emotion.boredom, Color(0xFFFFA726))
                EmotionMeterBar("Injiqlik / Jahl", emotion.irritation, Color(0xFFEF5350))
            }

            FrostCard {
                Text("YUKI bilan munosabatni sinash", style = MaterialTheme.typography.titleMedium)
                Spacer(modifier = Modifier.height(8.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilledTonalButton(onClick = { app.emotionEngine.onEvent(InteractionEvent.TAP_HEAD) }) {
                        Text("Boshini silash")
                    }
                    FilledTonalButton(onClick = { app.emotionEngine.onEvent(InteractionEvent.CHAT_POSITIVE) }) {
                        Text("Maqtash")
                    }
                    FilledTonalButton(onClick = { app.emotionEngine.onEvent(InteractionEvent.CHAT_TEASE) }) {
                        Text("Hazillashish")
                    }
                    FilledTonalButton(onClick = { app.emotionEngine.onEvent(InteractionEvent.SLEEP_REST) }) {
                        Text("Dam oldirish")
                    }
                }
            }
        }
    }
}
