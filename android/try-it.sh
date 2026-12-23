#!/bin/bash
# Opens the app on a pretend phone, taps through it and takes pictures.
set -x
mkdir -p shots; s() { adb exec-out screencap -p > shots/$1.png; }
A=com.tomsadira.deepdown
adb install app-debug.apk && adb logcat -c
adb shell am start -W -n $A/.MainActivity; sleep 8; s 1-home
read W H < <(adb shell wm size | grep -oE '[0-9]+x[0-9]+' | tail -1 | tr x ' ')
t() { adb shell input tap $((W*$1/100)) $((H*$2/100)); sleep 2; }
t 25 32; s 2-sad
t 25 62; s 3-next
t 25 55; s 4-deeper
t 50 92; s 5-more
adb shell input keyevent BACK; sleep 2; s 6-back
adb shell am force-stop $A; adb shell am start -W -n $A/.MainActivity; sleep 6
t 75 93; s 7-share; t 25 40; sleep 2; s 8-share-sheet
adb logcat -d | grep -E "AndroidRuntime|chromium|deepdown" > shots/log.txt
adb shell dumpsys package $A | grep -i -A8 permission > shots/permissions.txt
adb shell pidof $A && ! grep -q "FATAL EXCEPTION" shots/log.txt
