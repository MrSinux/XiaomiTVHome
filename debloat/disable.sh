#!/usr/bin/env bash
# Disable every package in a list for user 0. Nothing is uninstalled; restore.sh undoes it.
# Usage: TV_HOST=<tv ip> ./disable.sh debloat.txt   (ADB=/path/to/adb if adb is not on PATH)
set -u
LIST="${1:-debloat.txt}"; ADB="${ADB:-adb}"; TV="${TV_HOST:?set TV_HOST to the TV IP}"
case "$TV" in *:*) ;; *) TV="$TV:5555";; esac
"$ADB" connect "$TV" >/dev/null 2>&1
for i in $(seq 1 15); do [ "$("$ADB" devices | awk -v t="$TV" '$1==t{print $2}')" = device ] && break; sleep 1; done
for p in $(sed -e 's/#.*//' -e 's/[[:space:]]//g' "$LIST" | grep -E '^[A-Za-z0-9_.]+$'); do
  printf '%-46s ' "$p"; "$ADB" -s "$TV" shell pm disable-user --user 0 "$p" 2>&1 | tr -d '\r' | tail -1
done
