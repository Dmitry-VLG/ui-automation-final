#!/usr/bin/env bash
set -euo pipefail

mkdir -p target/reports/mobile
adb devices -l
adb shell getprop ro.build.version.release
adb install -r "$RUNNER_TEMP/wikipedia.apk"
adb shell dumpsys package org.wikipedia | grep 'versionName='

appium --address 127.0.0.1 --port 4723 --log-no-colors >target/reports/mobile/appium.log 2>&1 &
appium_pid=$!
trap 'kill "$appium_pid" 2>/dev/null || true' EXIT

for _ in {1..30}; do
    if curl --silent --fail --max-time 2 http://127.0.0.1:4723/status | jq -e '.value.ready' >/dev/null; then
        mvn -B -ntp -Pmobile test
        exit 0
    fi
    if ! kill -0 "$appium_pid" 2>/dev/null; then
        break
    fi
    sleep 1
done

tail -n 40 target/reports/mobile/appium.log
echo 'Appium server did not become ready' >&2
exit 1
