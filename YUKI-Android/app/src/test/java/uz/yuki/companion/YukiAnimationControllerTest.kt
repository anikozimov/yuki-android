package uz.yuki.companion

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import uz.yuki.companion.character.animation.YukiAnimation
import uz.yuki.companion.character.animation.YukiAnimationController

class YukiAnimationControllerTest {

    @Test
    fun `all 20 animations exist and non-looping animations return to idle`() {
        assertEquals(20, YukiAnimation.entries.size)
        val controller = YukiAnimationController()
        controller.playAnimation(YukiAnimation.JUMPING)
        assertEquals(YukiAnimation.JUMPING, controller.currentAnimation.value)

        repeat(25) {
            controller.step(0.05f)
        }
        assertEquals(YukiAnimation.IDLE, controller.currentAnimation.value)
        assertTrue(controller.frame.value.breath in 0f..1f)
    }
}
