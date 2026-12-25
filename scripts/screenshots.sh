#!/usr/bin/env bash
# Puts the widgets of the Daybook sample on the home screen of a running phone emulator, checks that a task can be
# ticked off there, and captures README screenshots of the home screen and of the app.
set -euo pipefail
source "$(dirname "$0")/screenshot-lib.sh"

# find_text <text>: prints the middle of the first thing on the screen with exactly this text.
find_text() {
  adb shell rm -f /sdcard/window.xml
  adb shell uiautomator dump /sdcard/window.xml > /dev/null 2>&1 || return 1
  adb exec-out cat /sdcard/window.xml | python3 -c '
import re, sys, xml.etree.ElementTree as tree
for node in tree.fromstring(sys.stdin.buffer.read()).iter("node"):
    if node.get("text") == sys.argv[1]:
        left, top, right, bottom = map(int, re.findall(r"\d+", node.get("bounds")))
        print((left + right) // 2, (top + bottom) // 2)
        sys.exit()
sys.exit(1)' "$1"
}

# wait_for_text <text>: the same, but gives it time to appear.
wait_for_text() {
  local place
  for _ in $(seq 1 20); do
    if place="$(find_text "$1")"; then
      echo "$place"
      return 0
    fi
    sleep 1
  done
  echo "\"$1\" did not appear. This is on the screen:" >&2
  show_screen problem >&2
  adb logcat -d -t 500 "AndroidRuntime:E" "GlanceAppWidget:*" "*:S" >&2 || true
  exit 1
}

tap_text() {
  local place
  place="$(wait_for_text "$1")"
  # shellcheck disable=SC2086
  adb shell input tap $place
  sleep 2
}

# Not a restart of the app: Android 15 turns off the widgets of an app that was stopped by force.
add_widget() {
  adb shell am start -W -f 0x10008000 -n "$PKG/.MainActivity" --es add "$1" > /dev/null
  tap_text "Add to home screen"
  echo "Added $1"
}

install_sample
set_night_mode light
fresh_launch
wait_for_scene gallery
capture app-gallery "Daybook"

for widget in rings stat heatmap actions agenda checklist; do
  add_widget "$widget"
done

adb shell input keyevent KEYCODE_HOME
sleep 5
export FRONT=launcher

# go_to_page <text>: swipes through the home screen from its first page until the text is there.
go_to_page() {
  adb shell input keyevent KEYCODE_HOME
  sleep 2
  for page in 1 2 3 4 5; do
    if find_text "$1" > /dev/null; then
      echo "\"$1\" is on page $page"
      return 0
    fi
    adb shell input swipe 900 1200 100 1200 200
    sleep 2
  done
  echo "\"$1\" is on no page of the home screen." >&2
  adb shell input keyevent KEYCODE_HOME
  sleep 2
  for page in 1 2 3 4; do
    show_screen "page-$page" >&2
    adb shell input swipe 900 1200 100 1200 200
    sleep 2
  done
  exit 1
}

go_to_page "24 day streak"
capture home-goals "24 day streak"
go_to_page "2 of 6"
capture home-today "2 of 6"

# The widget has to change without the app.
tap_text "Send the invoice"
wait_for_text "3 of 6" > /dev/null
echo "A task can be ticked off on the home screen"

set_night_mode dark
sleep 5
capture home-today-dark "3 of 6"
