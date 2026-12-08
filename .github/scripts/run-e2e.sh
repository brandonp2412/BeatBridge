#!/usr/bin/env bash
set -euo pipefail

test "$(adb shell getprop ro.kernel.qemu | tr -d '\r')" = 1 || {
  echo "Screenshot suite requires an isolated Android emulator" >&2
  exit 1
}
./gradlew assembleDebug assembleDebugAndroidTest --stacktrace

DEVICE_ABI="$(adb shell getprop ro.product.cpu.abi | tr -d '\r')"
APP_APK="app/build/outputs/apk/debug/app-${DEVICE_ABI}-debug.apk"
TEST_APK="app/build/outputs/apk/androidTest/debug/app-debug-androidTest.apk"

test -s "$APP_APK"
test -s "$TEST_APK"

adb install -t -r "$APP_APK"
adb install -t -r "$TEST_APK"
adb shell pm grant com.beatbridge android.permission.BLUETOOTH_CONNECT
adb shell pm grant com.beatbridge android.permission.POST_NOTIFICATIONS

# A slow emulator can raise "Pixel Launcher isn't responding" over the app.
adb shell settings put global hide_error_dialogs 1

OUT="${ARTIFACTS_DIR:-artifacts}"
DEVICE_SHOTS=/sdcard/Android/data/com.beatbridge/files/screenshots
rm -rf "$OUT/screenshots" "$OUT/listing-screenshots"
mkdir -p "$OUT/e2e" "$OUT/listing-screenshots"

restore_display() {
  adb shell wm size reset
  adb shell wm density reset
  adb shell cmd uimode night no
}
trap restore_display EXIT

# name:size:density
for profile in phone:1080x1920:420 sevenInch:1200x1920:320 tenInch:1600x2560:320; do
  IFS=: read -r name size density <<< "$profile"
  adb shell wm size "$size"
  adb shell wm density "$density"
  for theme in light dark; do
    night=no
    if [ "$theme" = dark ]; then night=yes; fi
    adb shell cmd uimode night "$night"

    log="$OUT/e2e/instrumentation-$theme-$name.log"
    shots="$OUT/screenshots/$theme/$name"
    mkdir -p "$shots"
    adb shell rm -rf "$DEVICE_SHOTS"
    adb shell am instrument -w \
      com.beatbridge.test/androidx.test.runner.AndroidJUnitRunner \
      | tee "$log"
    grep -Eq '^OK \([0-9]+ tests?\)' "$log"
    adb pull "$DEVICE_SHOTS/." "$shots/"
  done
done

python3 scripts/build_screenshot_gallery.py "$OUT/screenshots" "$OUT/gallery"

for screenshot in 01_empty_state 02_devices_found 03_device_selected 04_full_list; do
  cp "$OUT/screenshots/light/phone/$screenshot.png" "$OUT/listing-screenshots/"
done
