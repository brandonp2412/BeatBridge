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

mkdir -p artifacts/e2e artifacts/screenshots artifacts/listing-screenshots
adb shell rm -rf /sdcard/Android/data/com.beatbridge/files/screenshots
adb shell am instrument -w \
  com.beatbridge.test/androidx.test.runner.AndroidJUnitRunner \
  | tee artifacts/e2e/instrumentation.log

grep -Eq '^OK \([0-9]+ tests?\)' artifacts/e2e/instrumentation.log
adb pull /sdcard/Android/data/com.beatbridge/files/screenshots/. artifacts/screenshots/

for screenshot in \
  01_empty_state.png \
  02_devices_found.png \
  03_device_selected.png \
  04_full_list.png \
  05_any_device.png \
  06_launch_delay.png \
  07_global_apps.png \
  08_language_picker.png \
  09_per_device_apps.png \
  10_ask_on_connection.png \
  11_equalizer.png \
  12_whats_new.png; do
  test -s "artifacts/screenshots/$screenshot"
done

for screenshot in 01_empty_state 02_devices_found 03_device_selected 04_full_list; do
  cp "artifacts/screenshots/$screenshot.png" artifacts/listing-screenshots/
done
