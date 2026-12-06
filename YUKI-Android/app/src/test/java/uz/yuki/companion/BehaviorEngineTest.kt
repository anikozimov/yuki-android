package uz.yuki.companion

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test
import uz.yuki.companion.core.common.TimeProvider
import uz.yuki.companion.core.preferences.UserSettings
import uz.yuki.companion.personality.behavior.BehaviorAction
import uz.yuki.companion.personality.behavior.BehaviorEngine
import uz.yuki.companion.personality.mood.EmotionState

class BehaviorEngineTest {

    private class FakeTimeProvider(var now: Long = 100_000L) : TimeProvider {
        override fun nowMillis(): Long = now
    }

    @Test
    fun `sleep mode forces sleep action`() {
        val engine = BehaviorEngine(FakeTimeProvider())
        val decision = engine.decideNext(
            emotion = EmotionState(),
            settings = UserSettings(sleepModeEnabled = true),
            currentAction = BehaviorAction.IDLE
        )
        assertNotNull(decision)
        assertEquals(BehaviorAction.SLEEP, decision?.action)
    }

    @Test
    fun `respects idle duration interval before picking next action`() {
        val time = FakeTimeProvider(100_000L)
        val engine = BehaviorEngine(time)
        val settings = UserSettings(idleDurationSeconds = 10, activityFrequency = 0.6f)

        val first = engine.decideNext(EmotionState(), settings, BehaviorAction.IDLE)
        assertNotNull(first)

        time.now += 2_000L
        val tooSoon = engine.decideNext(EmotionState(), settings, BehaviorAction.IDLE)
        assertNull(tooSoon)

        time.now += 20_000L
        val afterCooldown = engine.decideNext(EmotionState(), settings, BehaviorAction.IDLE)
        assertNotNull(afterCooldown)
    }
}
