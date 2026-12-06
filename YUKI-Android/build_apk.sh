#!/usr/bin/env bash
set -euo pipefail

echo "=== YUKI Android APK Builder ==="
if [ -z "${ANDROID_HOME:-}" ] && [ -z "${ANDROID_SDK_ROOT:-}" ]; then
  echo "ERROR: ANDROID_HOME or ANDROID_SDK_ROOT is not set."
  echo "Please install Android Studio / Android SDK (API 35) and export ANDROID_HOME."
  exit 1
fi

if [ ! -f "./gradlew" ]; then
  echo "Generating Gradle wrapper..."
  gradle wrapper --gradle-version 8.10.2
fi

chmod +x ./gradlew
echo "Running unit tests..."
./gradlew testDebugUnitTest

echo "Building Debug APK..."
./gradlew assembleDebug

APK_PATH="app/build/outputs/apk/debug/app-debug.apk"
if [ -f "$APK_PATH" ]; then
  echo "SUCCESS: APK built at $APK_PATH"
else
  echo "Build finished. Check app/build/outputs/apk/ for output."
fi
