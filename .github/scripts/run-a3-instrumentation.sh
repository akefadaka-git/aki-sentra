#!/usr/bin/env bash
# Run the complete instrumentation gate in one persistent Bash process.
# android-emulator-runner invokes each script line separately, so the workflow
# deliberately calls this file with one command rather than embedding a block.
set -euo pipefail

DIAG_DIR="app/build/diagnostics"
mkdir -p "$DIAG_DIR"
: > "$DIAG_DIR/instrumentation-console.log"
: > "$DIAG_DIR/emulator-readiness.log"

collect_diagnostics() {
  adb devices -l > "$DIAG_DIR/emulator-devices.txt" 2>&1 || true
  adb logcat -d -v threadtime > "$DIAG_DIR/emulator-logcat.txt" 2>&1 || true
  adb shell dumpsys activity activities > "$DIAG_DIR/emulator-activities.txt" 2>&1 || true
  adb shell dumpsys package com.aki.sentra > "$DIAG_DIR/emulator-package.txt" 2>&1 || true
}
trap collect_diagnostics EXIT

# The emulator action executes its script as one command. Keep SDK validation
# in this Bash process so command substitutions and conditionals cannot split.
if [ -n "${EXPECTED_API_LEVEL:-}" ]; then
  ACTUAL_API_LEVEL="$(adb shell getprop ro.build.version.sdk | tr -d '\r\n')"
  printf 'Detected emulator SDK: [%s]\n' "$ACTUAL_API_LEVEL" | tee -a "$DIAG_DIR/emulator-readiness.log"
  if [ "$ACTUAL_API_LEVEL" != "$EXPECTED_API_LEVEL" ]; then
    echo "::error::Expected Android API $EXPECTED_API_LEVEL, detected [$ACTUAL_API_LEVEL]"
    adb shell getprop ro.build.version.release || true
    adb shell getprop ro.build.version.codename || true
    adb shell getprop ro.build.version.sdk || true
    exit 71
  fi
  printf 'Verified emulator runtime API level: %s\n' "$ACTUAL_API_LEVEL" | tee -a "$DIAG_DIR/emulator-readiness.log"
fi

check_service() {
  local service_result
  service_result="$(adb shell service check "$1" 2>&1)" || return 1
  case "$service_result" in
    *found*) return 0 ;;
    *) return 1 ;;
  esac
}

# Verify boot completion and Binder services before Gradle installs or launches
# the instrumentation APK. The emulator action's boot wait alone is insufficient.
READY=0
attempt=0
while [ "$attempt" -lt 120 ]; do
  device_state="$(adb get-state 2>/dev/null || true)"
  boot_complete="$(adb shell getprop sys.boot_completed 2>/dev/null | tr -d '\r' || true)"
  if [ "$device_state" = "device" ] &&
     [ "$boot_complete" = "1" ] &&
     check_service package &&
     check_service activity &&
     check_service settings &&
     adb shell cmd package list packages >/dev/null 2>&1 &&
     adb shell dumpsys activity activities >/dev/null 2>&1; then
    READY=1
    printf 'Emulator ready after %s checks; boot_completed=%s\n' "$attempt" "$boot_complete" | tee -a "$DIAG_DIR/emulator-readiness.log"
    break
  fi
  printf 'Readiness check %s/120: device=%s boot_completed=%s\n' "$((attempt + 1))" "$device_state" "$boot_complete" >> "$DIAG_DIR/emulator-readiness.log"
  attempt=$((attempt + 1))
  sleep 5
done

if [ "$READY" -ne 1 ]; then
  echo "Emulator did not reach a healthy state: required package/activity/settings services were not responsive." | tee -a "$DIAG_DIR/emulator-readiness.log"
  exit 70
fi

if gradle --no-daemon :app:connectedDebugAndroidTest > "$DIAG_DIR/instrumentation-console.log" 2>&1; then
  TEST_STATUS=0
else
  TEST_STATUS=$?
fi
cat "$DIAG_DIR/instrumentation-console.log"
exit "$TEST_STATUS"
