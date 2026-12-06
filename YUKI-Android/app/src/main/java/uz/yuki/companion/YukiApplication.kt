package uz.yuki.companion

import android.app.Application
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import uz.yuki.companion.audio.YukiAudioManager
import uz.yuki.companion.character.animation.YukiAnimationController
import uz.yuki.companion.core.common.SystemTimeProvider
import uz.yuki.companion.core.database.YukiDatabase
import uz.yuki.companion.core.preferences.UserSettings
import uz.yuki.companion.core.preferences.YukiPreferencesDataStore
import uz.yuki.companion.dialogue.engine.OfflineDialogueEngine
import uz.yuki.companion.memory.data.MemoryRepository
import uz.yuki.companion.personality.behavior.BehaviorEngine
import uz.yuki.companion.personality.mood.EmotionEngine
import uz.yuki.companion.personality.mood.EmotionState

class YukiApplication : Application() {

    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    val timeProvider = SystemTimeProvider()
    lateinit var database: YukiDatabase
        private set
    lateinit var preferences: YukiPreferencesDataStore
        private set
    lateinit var memoryRepository: MemoryRepository
        private set
    lateinit var animationController: YukiAnimationController
        private set
    lateinit var emotionEngine: EmotionEngine
        private set
    lateinit var behaviorEngine: BehaviorEngine
        private set
    lateinit var dialogueEngine: OfflineDialogueEngine
        private set
    lateinit var audioManager: YukiAudioManager
        private set

    lateinit var currentSettings: StateFlow<UserSettings>
        private set

    val currentActivityLabel = MutableStateFlow("Dam olmoqda")

    override fun onCreate() {
        super.onCreate()
        database = YukiDatabase.getInstance(this)
        preferences = YukiPreferencesDataStore(this)
        memoryRepository = MemoryRepository(database.yukiDao(), preferences, timeProvider)
        animationController = YukiAnimationController()
        emotionEngine = EmotionEngine()
        behaviorEngine = BehaviorEngine(timeProvider)
        dialogueEngine = OfflineDialogueEngine()
        audioManager = YukiAudioManager(this).apply {
            setLipSyncListener { level -> animationController.setLipSyncLevel(level) }
        }

        currentSettings = preferences.settingsFlow.stateIn(
            scope = appScope,
            started = SharingStarted.Eagerly,
            initialValue = UserSettings()
        )

        appScope.launch {
            memoryRepository.loadEmotionSnapshot()?.let { snap ->
                emotionEngine.setState(
                    EmotionState(
                        happiness = snap.happiness,
                        affection = snap.affection,
                        energy = snap.energy,
                        boredom = snap.boredom,
                        irritation = snap.irritation
                    )
                )
            }
        }
    }

    override fun onTerminate() {
        audioManager.release()
        super.onTerminate()
    }
}
