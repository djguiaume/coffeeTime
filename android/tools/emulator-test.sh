#!/bin/bash
# Installs the app on a running, rooted emulator and plays one coffee break on it (OnThePhoneTest). Pictures go to build/shots.
set -eu
cd "$(dirname "$0")/.."
for try in 1 2 3 4 5; do adb wait-for-device; adb root && break; sleep 5; done   # just after starting, the phone may still hang up
sleep 3; adb wait-for-device
until adb shell service check package | grep -q ": found"; do sleep 2; done
adb install -r app/build/outputs/apk/debug/app-debug.apk
adb install -r app/build/outputs/apk/androidTest/debug/app-debug-androidTest.apk
adb shell "settings put global auto_time 0; settings put global auto_time_zone 0; setprop persist.sys.timezone Europe/Paris; mkdir -p /data/local/tmp/shots; chmod 777 /data/local/tmp/shots; wm dismiss-keyguard; input keyevent HOME"
adb logcat -c
adb shell "date 101312402026.00" # Tuesday 13 October 2026, 12:40
adb shell am instrument -w io.github.djguiaume.coffeetime.test.test/androidx.test.runner.AndroidJUnitRunner | tee build/instrument.txt
rm -rf build/shots; adb pull /data/local/tmp/shots build/shots
adb logcat -d > build/logcat.txt
if ! grep -q "^OK (" build/instrument.txt; then
  echo "::error::$(grep -m1 -A1 -E "Error|Exception" build/instrument.txt | tr '\n' ' ') $(grep -oE "OnThePhoneTest.kt:[0-9]+" build/instrument.txt | tr '\n' ' ')"
  exit 1
fi
