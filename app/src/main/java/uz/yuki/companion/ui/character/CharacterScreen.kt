package uz.yuki.companion.ui.character

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import uz.yuki.companion.YukiApplication
import uz.yuki.companion.character.animation.YukiAnimation
import uz.yuki.companion.character.expressions.YukiExpression
import uz.yuki.companion.character.live2d.CubismSdkBridge
import uz.yuki.companion.ui.theme.FrostCard
import uz.yuki.companion.ui.theme.WinterBackground
import uz.yuki.companion.ui.theme.WinterPalette
import uz.yuki.companion.ui.theme.YukiPreviewCanvas

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CharacterScreen(app: YukiApplication) {
    val context = LocalContext.current
    val currentAnim by app.animationController.currentAnimation.collectAsStateWithLifecycle()
    val currentExpr by app.animationController.currentExpression.collectAsStateWithLifecycle()
    val sdkStatus = CubismSdkBridge.inspectStatus(context)

    WinterBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("Qahramon va Animatsiyalar", style = MaterialTheme.typography.headlineMedium)

            FrostCard {
                YukiPreviewCanvas(
                    animationController = app.animationController,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(230.dp)
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = if (sdkStatus.isReady) {
                        "Live2D Cubism SDK: Faol (.moc3)"
                    } else {
                        "Live2D Renderer: Vaqtinchalik protsedural rig (Cubism SDK / .moc3 kutilmoqda)"
                    },
                    style = MaterialTheme.typography.labelMedium,
                    color = WinterPalette.IceBluePrimary
                )
            }

            FrostCard {
                Text("Ifodalar (${YukiExpression.entries.size})", style = MaterialTheme.typography.titleMedium)
                Spacer(modifier = Modifier.height(8.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    YukiExpression.entries.forEach { expr ->
                        FilterChip(
                            selected = currentExpr == expr,
                            onClick = { app.animationController.setExpression(expr) },
                            label = { Text(expr.displayNameUz) }
                        )
                    }
                }
            }

            FrostCard {
                Text("Animatsiyalar (${YukiAnimation.entries.size})", style = MaterialTheme.typography.titleMedium)
                Spacer(modifier = Modifier.height(8.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    YukiAnimation.entries.forEach { anim ->
                        FilterChip(
                            selected = currentAnim == anim,
                            onClick = { app.animationController.playAnimation(anim) },
                            label = { Text(anim.displayNameUz) }
                        )
                    }
                }
            }
        }
    }
}
