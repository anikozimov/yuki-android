package uz.yuki.companion.personality.behavior

import uz.yuki.companion.core.common.TimeProvider
import uz.yuki.companion.core.preferences.UserSettings
import uz.yuki.companion.personality.mood.EmotionState
import kotlin.random.Random

/**
 * Weighted random autonomous behavior engine with cooldowns,
 * idle duration gating, sleep mode, and DND respect.
 */
class BehaviorEngine(
    private val timeProvider: TimeProvider,
    private val random: Random = Random.Default
) {
    private val lastExecutedMillis = mutableMapOf<BehaviorAction, Long>()
    private var lastDecisionMillis: Long = 0L

    fun decideNext(
        emotion: EmotionState,
        settings: UserSettings,
        currentAction: BehaviorAction
    ): BehaviorDecision? {
        val now = timeProvider.nowMillis()

        // Sleep mode or DND forces calm/sleep behavior
        if (settings.sleepModeEnabled) {
            return if (currentAction != BehaviorAction.SLEEP) {
                record(BehaviorAction.SLEEP, now)
                BehaviorDecision(BehaviorAction.SLEEP)
            } else null
        }

        if (settings.dndEnabled) {
            return if (currentAction != BehaviorAction.SIT_DOWN && currentAction != BehaviorAction.IDLE) {
                record(BehaviorAction.SIT_DOWN, now)
                BehaviorDecision(BehaviorAction.SIT_DOWN)
            } else null
        }

        // Respect configured idle duration & activity frequency
        val freqMultiplier = (1.6f - settings.activityFrequency).coerceIn(0.5f, 1.8f)
        val minIntervalMs = (settings.idleDurationSeconds * 1000L * freqMultiplier).toLong()
        if (now - lastDecisionMillis < minIntervalMs) {
            return null
        }

        // Build weighted candidates
        val candidates = mutableListOf<Pair<BehaviorAction, Float>>()

        fun addIfReady(action: BehaviorAction, baseWeight: Float) {
            val last = lastExecutedMillis[action] ?: 0L
            if (now - last >= action.cooldownMillis) {
                candidates.add(action to baseWeight.coerceAtLeast(0.1f))
            }
        }

        if (emotion.energy < 24f) {
            addIfReady(BehaviorAction.SLEEP, 7.0f)
            addIfReady(BehaviorAction.SIT_DOWN, 3.0f)
        } else {
            addIfReady(BehaviorAction.IDLE, 2.5f)
            addIfReady(BehaviorAction.LOOK_AROUND, 2.2f + (emotion.boredom / 50f))
            addIfReady(BehaviorAction.WALK_ACROSS, 1.8f * settings.activityFrequency + 0.5f)
            addIfReady(BehaviorAction.SIT_DOWN, 1.6f + (100f - emotion.energy) / 60f)
            addIfReady(BehaviorAction.PLAYFUL_MOVE, 1.2f + (emotion.happiness / 55f))
            addIfReady(BehaviorAction.APPROACH_CENTER, 1.0f + (emotion.affection / 65f))
            addIfReady(BehaviorAction.WAVE_GREET, 0.9f + (emotion.affection / 80f))
            if (settings.edgeHidingEnabled) {
                addIfReady(BehaviorAction.PEEK_EDGE, 1.1f + (emotion.irritation / 70f))
            }
        }

        if (candidates.isEmpty()) return null

        val chosen = weightedPick(candidates)
        record(chosen, now)

        val targetNormX = when (chosen) {
            BehaviorAction.WALK_ACROSS -> random.nextFloat() * 0.7f + 0.15f
            BehaviorAction.PEEK_EDGE -> if (random.nextBoolean()) 0.02f else 0.98f
            BehaviorAction.APPROACH_CENTER -> 0.42f + random.nextFloat() * 0.16f
            else -> null
        }

        return BehaviorDecision(action = chosen, targetNormX = targetNormX)
    }

    private fun weightedPick(items: List<Pair<BehaviorAction, Float>>): BehaviorAction {
        val total = items.sumOf { it.second.toDouble() }.toFloat()
        var r = random.nextFloat() * total
        for ((action, weight) in items) {
            r -= weight
            if (r <= 0f) return action
        }
        return items.last().first
    }

    private fun record(action: BehaviorAction, now: Long) {
        lastExecutedMillis[action] = now
        lastDecisionMillis = now
    }
}
