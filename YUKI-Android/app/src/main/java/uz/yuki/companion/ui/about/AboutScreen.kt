package uz.yuki.companion.ui.about

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import uz.yuki.companion.BuildConfig
import uz.yuki.companion.character.live2d.CubismSdkBridge
import uz.yuki.companion.ui.theme.FrostCard
import uz.yuki.companion.ui.theme.WinterBackground

@Composable
fun AboutScreen() {
    val context = LocalContext.current
    val sdkStatus = CubismSdkBridge.inspectStatus(context)

    WinterBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("YUKI Haqida", style = MaterialTheme.typography.headlineMedium)

            FrostCard {
                Text("YUKI — Mustaqil Virtual Hamroh", style = MaterialTheme.typography.titleMedium)
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    "Versiya: ${BuildConfig.VERSION_NAME}\n" +
                        "Til: O'zbekcha (100% oflayn)\n" +
                        "Maxfiylik: Barcha xotira va suhbatlar faqat qurilmangizda (Room + DataStore) saqlanadi.",
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            FrostCard {
                Text("Live2D Cubism SDK Holati", style = MaterialTheme.typography.titleMedium)
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    "Cubism Java SDK: ${if (sdkStatus.sdkClassesPresent) "Mavjud" else "Kutilmoqda"}\n" +
                        "Native Core (.so): ${if (sdkStatus.nativeLibraryPresent) "Yuklangan" else "Kutilmoqda"}\n" +
                        "Model (yuki.moc3): ${if (sdkStatus.moc3AssetPresent) "Topildi" else "Kutilmoqda (Placeholder rig faol)"}",
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }
    }
}
