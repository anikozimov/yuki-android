package uz.yuki.companion.ui.navigation

sealed class YukiRoute(val route: String, val titleUz: String) {
    data object Home : YukiRoute("home", "Bosh sahifa")
    data object Character : YukiRoute("character", "Qahramon")
    data object Personality : YukiRoute("personality", "Shaxsiyat")
    data object Dialogue : YukiRoute("dialogue", "Suhbat")
    data object Memory : YukiRoute("memory", "Xotira")
    data object Appearance : YukiRoute("appearance", "Ko'rinish")
    data object Behavior : YukiRoute("behavior", "Xulq-atvor")
    data object Settings : YukiRoute("settings", "Sozlamalar")
    data object Permissions : YukiRoute("permissions", "Ruxsatlar")
    data object About : YukiRoute("about", "Haqida")
}
