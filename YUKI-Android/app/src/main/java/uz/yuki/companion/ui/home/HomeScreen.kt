package uz.yuki.companion.ui.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.launch
import uz.yuki.companion.YukiApplication
import uz.yuki.companion.character.animation.YukiAnimation
import uz.yuki.companion.core.common.BatteryOptimizationHelper
import uz.yuki.companion.dialogue.engine.DialogueCategory
import uz.yuki.companion.overlay.service.YukiOverlayService
import uz.yuki.companion.personality.mood.InteractionEvent
import uz.yuki.companion.ui.navigation.YukiRoute
import uz.yuki.companion.ui.theme.FrostCard
import uz.yuki.companion.ui.theme.WinterBackground
import uz.yuki.companion.ui.theme.WinterPalette
import uz.yuki.companion.ui.theme.YukiPreviewCanvas

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HomeScreen(
    app: YukiApplication,
    onNavigate: (YukiRoute) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val settings by app.currentSettings.collectAsStateWithLifecycle()
    val emotion by app.emotionEngine.state.collectAsStateWithLifecycle()
    val activityLabel by app.currentActivityLabel.collectAsStateWithLifecycle()
    val canOverlay = BatteryOptimizationHelper.canDrawOverlays(context)
    var quickMessage by remember { mutableStateOf("Salom! Bugun kayfiyatingiz qalay?") }

    WinterBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = "YUKI — Virtual Hamroh",
                style = MaterialTheme.typography.headlineMedium
            )

            FrostCard {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    YukiPreviewCanvas(
                        animationController = app.animationController,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(250.dp),
                        animateLocally = !settings.overlayEnabled
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "\"$quickMessage\"",
                        style = MaterialTheme.typography.bodyMedium,
                        color = WinterPalette.IceBluePrimary
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("Kayfiyat", style = MaterialTheme.typography.labelMedium)
                            Text(emotion.dominantMood().labelUz, style = MaterialTheme.typography.titleMedium)
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("Holat", style = MaterialTheme.typography.labelMedium)
                            Text(activityLabel, style = MaterialTheme.typography.titleMedium)
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("Overlay", style = MaterialTheme.typography.labelMedium)
                            Text(
                                if (settings.overlayEnabled) "Faol" else "O'chiq",
                                style = MaterialTheme.typography.titleMedium,
                                color = if (settings.overlayEnabled) WinterPalette.IceBluePrimary else WinterPalette.SlateMuted
                            )
                        }
                    }
                }
            }

            FrostCard {
                Text("Tezkor boshqaruv", style = MaterialTheme.typography.titleMedium)
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        modifier = Modifier.weight(1f),
                        onClick = {
                            if (!canOverlay) {
                                onNavigate(YukiRoute.Permissions)
                            } else {
                                scope.launch {
                                    val next = !settings.overlayEnabled
                                    app.preferences.setOverlayEnabled(next)
                                    if (next) {
                                        YukiOverlayService.start(context)
                                    } else {
                                        YukiOverlayService.stop(context)
                                    }
                                }
                            }
                        }
                    ) {
                        Text(if (settings.overlayEnabled) "Yashirish" else "Ekranga chiqarish")
                    }

                    FilledTonalButton(
                        modifier = Modifier.weight(1f),
                        onClick = {
                            app.audioManager.playTouchSfx()
                            app.emotionEngine.onEvent(InteractionEvent.TAP_HEAD)
                            app.animationController.playAnimation(YukiAnimation.HAPPY_REACTION)
                            val reply = app.dialogueEngine.quickReaction(
                                DialogueCategory.GREETINGS,
                                app.emotionEngine.state.value,
                                settings.userNickname
                            )
                            quickMessage = reply.text
                            app.audioManager.speak(reply.text)
                        }
                    ) {
                        Text("Salomlashish")
                    }
                }

                if (!canOverlay) {
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedButton(
                        modifier = Modifier.fillMaxWidth(),
                        onClick = { onNavigate(YukiRoute.Permissions) }
                    ) {
                        Text("Overlay ruxsatini yoqish kerak")
                    }
                }
            }

            FrostCard {
                Text("Bo'limlar", style = MaterialTheme.typography.titleMedium)
                Spacer(modifier = Modifier.height(8.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(
                        YukiRoute.Dialogue,
                        YukiRoute.Character,
                        YukiRoute.Personality,
                        YukiRoute.Memory,
                        YukiRoute.Appearance,
                        YukiRoute.Behavior,
                        YukiRoute.Settings,
                        YukiRoute.Permissions,
                        YukiRoute.About
                    ).forEach { route ->
                        AssistChip(
                            onClick = { onNavigate(route) },
                            label = { Text(route.titleUz) }
                        )
                    }
                }
            }
        }
    }
}
