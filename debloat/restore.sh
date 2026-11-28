#!/usr/bin/env bash
# Undo disable.sh: enable every package in a list again (falls back to install-existing).
# Usage: TV_HOST=<tv ip> ./restore.sh debloat.txt
set -u
LIST="${1:-debloat.txt}"; ADB="${ADB:-adb}"; TV="${TV_HOST:?set TV_HOST to the TV IP}"
case "$TV" in *:*) ;; *) TV="$TV:5555";; esac
"$ADB" connect "$TV" >/dev/null 2>&1
for i in $(seq 1 15); do [ "$("$ADB" devices | awk -v t="$TV" '$1==t{print $2}')" = device ] && break; sleep 1; done
for p in $(sed -e 's/#.*//' -e 's/[[:space:]]//g' "$LIST" | grep -E '^[A-Za-z0-9_.]+$'); do
  printf '%-46s ' "$p"
  out=$("$ADB" -s "$TV" shell pm enable --user 0 "$p" 2>&1 | tr -d '\r' | tail -1)
  case "$out" in *"new state: enabled"*) echo "$out";; *) "$ADB" -s "$TV" shell cmd package install-existing --user 0 "$p" 2>&1 | tr -d '\r' | tail -1;; esac
done
