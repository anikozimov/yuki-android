package uz.yuki.companion

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ChatBubbleOutline
import androidx.compose.material.icons.filled.Face
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import uz.yuki.companion.ui.about.AboutScreen
import uz.yuki.companion.ui.appearance.AppearanceScreen
import uz.yuki.companion.ui.behavior.BehaviorScreen
import uz.yuki.companion.ui.character.CharacterScreen
import uz.yuki.companion.ui.dialogue.DialogueScreen
import uz.yuki.companion.ui.home.HomeScreen
import uz.yuki.companion.ui.memory.MemoryScreen
import uz.yuki.companion.ui.navigation.YukiRoute
import uz.yuki.companion.ui.permissions.PermissionsScreen
import uz.yuki.companion.ui.personality.PersonalityScreen
import uz.yuki.companion.ui.settings.SettingsScreen
import uz.yuki.companion.ui.theme.WinterPalette
import uz.yuki.companion.ui.theme.YukiWinterTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val app = application as YukiApplication
        val startTab = intent?.getStringExtra("open_tab")

        setContent {
            YukiWinterTheme {
                YukiMainScaffold(app = app, initialTab = startTab)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun YukiMainScaffold(app: YukiApplication, initialTab: String?) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: YukiRoute.Home.route

    val topTabs = listOf(
        YukiRoute.Home to Icons.Default.Home,
        YukiRoute.Dialogue to Icons.Default.ChatBubbleOutline,
        YukiRoute.Character to Icons.Default.Face,
        YukiRoute.Personality to Icons.Default.Psychology,
        YukiRoute.Settings to Icons.Default.Settings
    )
    val isTopTab = topTabs.any { it.first.route == currentRoute }

    val startDestination = if (initialTab == "dialogue") YukiRoute.Dialogue.route else YukiRoute.Home.route

    Scaffold(
        topBar = {
            if (!isTopTab) {
                TopAppBar(
                    title = { Text("YUKI") },
                    navigationIcon = {
                        IconButton(onClick = { navController.popBackStack() }) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Orqaga")
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = WinterPalette.SnowWhite
                    )
                )
            }
        },
        bottomBar = {
            NavigationBar(containerColor = WinterPalette.FrostCard) {
                topTabs.forEach { (route, icon) ->
                    NavigationBarItem(
                        selected = currentRoute == route.route,
                        onClick = {
                            navController.navigate(route.route) {
                                popUpTo(YukiRoute.Home.route) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = { Icon(icon, contentDescription = route.titleUz) },
                        label = { Text(route.titleUz) }
                    )
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = startDestination,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(YukiRoute.Home.route) {
                HomeScreen(app = app, onNavigate = { navController.navigate(it.route) })
            }
            composable(YukiRoute.Character.route) { CharacterScreen(app) }
            composable(YukiRoute.Personality.route) { PersonalityScreen(app) }
            composable(YukiRoute.Dialogue.route) { DialogueScreen(app) }
            composable(YukiRoute.Memory.route) { MemoryScreen(app) }
            composable(YukiRoute.Appearance.route) { AppearanceScreen(app) }
            composable(YukiRoute.Behavior.route) { BehaviorScreen(app) }
            composable(YukiRoute.Settings.route) { SettingsScreen(app) }
            composable(YukiRoute.Permissions.route) { PermissionsScreen() }
            composable(YukiRoute.About.route) { AboutScreen() }
        }
    }
}
