# Official Live2D Cubism SDK for Android Integration Guide

YUKI uses a clean renderer abstraction (`uz.yuki.companion.character.live2d.Live2DRenderer`) so the entire Android application, overlay, animation controller, physics, expressions, autonomous behavior, and Uzbek dialogue engine compile and run out of the box with `YukiProceduralPlaceholderRenderer`.

To enable the **official Live2D Cubism Core native rendering** with your exported `.moc3` model:

## Step 1: Download the Official SDK
1. Visit Live2D's official developer portal: `https://www.live2d.com/en/sdk/download/native/` or `https://www.live2d.com/en/sdk/download/java/`.
2. Accept the Live2D Cubism SDK License Agreement and download **Cubism SDK for Java (Android)** (or Cubism SDK for Native Android).

## Step 2: Add SDK Binaries to the Project
1. Copy the Cubism SDK `.aar` / `.jar` into:
   `YUKI-Android/app/libs/`
   (`app/build.gradle.kts` already includes `implementation(fileTree(mapOf("dir" to "libs", "include" to listOf("*.jar", "*.aar"))))`).
2. Copy the native shared libraries (`libLive2DCubismCore.so`) for `arm64-v8a`, `armeabi-v7a`, and `x86_64` into:
   `YUKI-Android/app/src/main/jniLibs/<abi>/libLive2DCubismCore.so`

## Step 3: Export YUKI's Cubism Model
1. Rig the PSD described in `docs/live2d/YUKI_PSD_LAYER_SPEC.md` inside **Live2D Cubism Editor**.
2. Export for Runtime (`Ctrl+Shift+E`) into `YUKI-Android/app/src/main/assets/live2d/yuki/`:
   - `yuki.moc3`
   - `textures/texture_00.png`
   - `yuki.model3.json` (template already provided)
   - `yuki.physics3.json` (template already provided)
   - `expressions/*.exp3.json` (templates already provided)
   - `motions/*.motion3.json`

## Step 4: Wire `CubismSdkBridge`
1. Open `uz.yuki.companion.character.live2d.CubismSdkBridge.kt`.
2. Initialize `CubismFramework.startUp(...)` and `CubismFramework.initialize()` in `initializeFramework()`.
3. Implement `CubismSdkRenderer` (wrapping `CubismUserModel` + `CubismRendererAndroid` / `CubismRenderer_OpenGLES2`) and return it from `Live2DRendererFactory.create(context)` when `CubismSdkBridge.isSdkAvailable(context)` is `true`.

## Licensing Note
Live2D Cubism Core is proprietary software owned by Live2D Inc. Do not redistribute `libLive2DCubismCore.so` without complying with Live2D's SDK license terms.
