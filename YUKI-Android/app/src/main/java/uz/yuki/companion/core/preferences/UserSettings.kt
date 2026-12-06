package uz.yuki.companion.core.preferences

data class UserSettings(
    val userNickname: String = "Do'stim",
    val overlayEnabled: Boolean = false,
    val overlayMinimized: Boolean = false,
    val overlayX: Int = 120,
    val overlayY: Int = 360,
    val characterScale: Float = 1.0f,
    val characterAlpha: Float = 1.0f,
    val targetFps: Int = 30,
    val idleFps: Int = 12,
    val batterySaverMode: Boolean = false,
    val activityFrequency: Float = 0.6f, // 0.0 (calm) .. 1.0 (lively)
    val idleDurationSeconds: Int = 10,
    val sleepModeEnabled: Boolean = false,
    val dndEnabled: Boolean = false,
    val edgeHidingEnabled: Boolean = true,
    val gestureSensitivity: Float = 0.7f,
    val audioMuted: Boolean = false,
    val sfxVolume: Float = 0.65f,
    val ttsEnabled: Boolean = false,
    val ttsVolume: Float = 0.8f
)
