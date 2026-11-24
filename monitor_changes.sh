#!/usr/bin/env bash
# Log file changes every 30s so the reviewer sees worker edits in near-real-time.
cd /home/krishna/IMK/Projects/RupiBook || exit 1
LOG=/tmp/rupibook_changes.log
prev=$(git status --porcelain)
echo "$(date '+%H:%M:%S') initial snapshot" >> "$LOG"
while true; do
  sleep 30
  cur=$(git status --porcelain)
  if [ "$cur" != "$prev" ]; then
    diff <(echo "$prev") <(echo "$cur") | grep -E '^[<>]' | while read -r line; do
      echo "$(date '+%H:%M:%S') $line"
    done >> "$LOG"
    prev="$cur"
  fi
done
