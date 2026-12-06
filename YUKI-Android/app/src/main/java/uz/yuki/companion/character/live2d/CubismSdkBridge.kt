package uz.yuki.companion.character.live2d

import android.content.Context

/**
 * Runtime detector and integration bridge for the official Live2D Cubism SDK for Android.
 *
 * When the proprietary Cubism SDK (.aar/.jar + libLive2DCubismCore.so) and exported
 * assets/live2d/yuki/yuki.moc3 are added per docs/live2d/CUBISM_SDK_INTEGRATION.md,
 * this bridge reports availability so the app can switch to the native OpenGL ES 2.0
 * CubismRenderer without changing any higher-level animation, behavior, or overlay code.
 */
object CubismSdkBridge {

    data class SdkStatus(
        val sdkClassesPresent: Boolean,
        val nativeLibraryPresent: Boolean,
        val moc3AssetPresent: Boolean
    ) {
        val isReady: Boolean get() = sdkClassesPresent && nativeLibraryPresent && moc3AssetPresent
    }

    fun inspectStatus(context: Context): SdkStatus {
        val sdkClassesPresent = runCatching {
            Class.forName("com.live2d.sdk.cubism.framework.CubismFramework")
            true
        }.getOrDefault(false)

        val nativeLibraryPresent = runCatching {
            System.loadLibrary("Live2DCubismCore")
            true
        }.getOrDefault(false)

        val moc3AssetPresent = runCatching {
            context.assets.open("live2d/yuki/yuki.moc3").use { true }
        }.getOrDefault(false)

        return SdkStatus(
            sdkClassesPresent = sdkClassesPresent,
            nativeLibraryPresent = nativeLibraryPresent,
            moc3AssetPresent = moc3AssetPresent
        )
    }
}
