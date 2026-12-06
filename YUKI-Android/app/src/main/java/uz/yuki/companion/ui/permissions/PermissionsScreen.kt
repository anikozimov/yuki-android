package uz.yuki.companion.ui.permissions

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import uz.yuki.companion.core.common.BatteryOptimizationHelper
import uz.yuki.companion.ui.theme.FrostCard
import uz.yuki.companion.ui.theme.WinterBackground
import uz.yuki.companion.ui.theme.WinterPalette

@Composable
fun PermissionsScreen() {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    var hasOverlay by remember { mutableStateOf(BatteryOptimizationHelper.canDrawOverlays(context)) }
    var hasBatteryExempt by remember { mutableStateOf(BatteryOptimizationHelper.isIgnoringBatteryOptimizations(context)) }
    var hasNotifications by remember {
        mutableStateOf(
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
            } else true
        )
    }

    val notifLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted -> hasNotifications = granted }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                hasOverlay = BatteryOptimizationHelper.canDrawOverlays(context)
                hasBatteryExempt = BatteryOptimizationHelper.isIgnoringBatteryOptimizations(context)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    WinterBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("Ruxsatlar", style = MaterialTheme.typography.headlineMedium)

            FrostCard {
                Text("1. Boshqa ilovalar ustida ko'rsatish (Overlay)", style = MaterialTheme.typography.titleMedium)
                Text(
                    text = if (hasOverlay) "Holat: Ruxsat berilgan" else "Holat: Ruxsat kerak",
                    color = if (hasOverlay) WinterPalette.IceBluePrimary else WinterPalette.ErrorRose,
                    style = MaterialTheme.typography.bodyMedium
                )
                Spacer(modifier = Modifier.height(8.dp))
                Button(
                    modifier = Modifier.fillMaxWidth(),
                    onClick = { context.startActivity(BatteryOptimizationHelper.buildOverlayPermissionIntent(context)) }
                ) {
                    Text(if (hasOverlay) "Sozlamani ochish" else "Overlay ruxsatini berish")
                }
            }

            if (BatteryOptimizationHelper.needsNotificationPermission()) {
                FrostCard {
                    Text("2. Bildirishnomalar (Foreground Service)", style = MaterialTheme.typography.titleMedium)
                    Text(
                        text = if (hasNotifications) "Holat: Ruxsat berilgan" else "Holat: Ruxsat kerak",
                        color = if (hasNotifications) WinterPalette.IceBluePrimary else WinterPalette.ErrorRose,
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Button(
                        modifier = Modifier.fillMaxWidth(),
                        onClick = {
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                notifLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                            }
                        }
                    ) {
                        Text("Bildirishnoma ruxsatini so'rash")
                    }
                }
            }

            FrostCard {
                Text("3. Batareya optimizatsiyasidan istisno (ixtiyoriy)", style = MaterialTheme.typography.titleMedium)
                Text(
                    text = if (hasBatteryExempt) "Holat: Faol (cheklovsiz)" else "Holat: Tizim cheklovi bor",
                    style = MaterialTheme.typography.bodyMedium
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedButton(
                    modifier = Modifier.fillMaxWidth(),
                    onClick = { context.startActivity(BatteryOptimizationHelper.buildBatteryOptimizationIntent(context)) }
                ) {
                    Text("Batareya sozlamasini ochish")
                }
            }
        }
    }
}
