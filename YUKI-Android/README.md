# YUKI — Premium Live2D Android Virtual Companion

YUKI is an independent Android virtual companion application featuring a floating interactive anime character on top of other apps, an offline Uzbek dialogue engine, Room local memory, autonomous behavior, emotion modeling, and a Live2D Cubism SDK integration pipeline.

## Project Structure
- `app/src/main/java/uz/yuki/companion/core/` — Room database, DataStore preferences, battery & permission helpers
- `app/src/main/java/uz/yuki/companion/character/` — Live2D renderer abstraction (`Live2DRenderer`), `CubismSdkBridge`, `YukiAnimationController` (all 20 animations), `YukiExpression`, and `YukiProceduralPlaceholderRenderer`
- `app/src/main/java/uz/yuki/companion/overlay/` — `WindowManager` overlay, `YukiGestureDetector` (tap, double-tap, long-press, drag, head/body hit zones), and `YukiOverlayService`
- `app/src/main/java/uz/yuki/companion/personality/` — 5-parameter `EmotionEngine` and weighted `BehaviorEngine`
- `app/src/main/java/uz/yuki/companion/dialogue/` — 100% offline Uzbek intent detector & 10-category dialogue database
- `app/src/main/java/uz/yuki/companion/memory/` — Local Room + DataStore repository
- `app/src/main/java/uz/yuki/companion/ui/` — Winter Material 3 theme & all 10 screens
- `docs/character/yuki_official_design_ref.jpg` — Official YUKI character design reference sheet
- `docs/live2d/YUKI_PSD_LAYER_SPEC.md` — Full Live2D PSD/PSB layer, mesh, deformer & parameter specification
- `docs/live2d/CUBISM_SDK_INTEGRATION.md` — Official Live2D Cubism SDK for Android setup guide

## Building the APK Locally
1. Open `YUKI-Android` in **Android Studio (Ladybug+)** with Android SDK API 35 installed, or run:
   ```bash
   ./build_apk.sh
   ```
2. Output APK: `app/build/outputs/apk/debug/app-debug.apk`.
