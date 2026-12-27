#!/usr/bin/env bash
# Reproduces the Movauncher rebrand of commit fb91ba5 on the runner.
# Binary files are never touched: sed runs only on files git reports as text.
set -euo pipefail

# 1. Move package directories: .../org/arkikeskus/launcher -> .../org/w0rd3r/movauncher
find . -path ./.git -prune -o -type d -path '*/org/arkikeskus/launcher' -print | while read -r d; do
  base="${d%/org/arkikeskus/launcher}"
  mkdir -p "$base/org/w0rd3r"
  git mv "$d" "$base/org/w0rd3r/movauncher"
  rmdir -p "$base/org/arkikeskus" 2>/dev/null || true
done

# 2. Text replacements in tracked text files, licence files excluded
git ls-files -z | xargs -0 grep -lI -e arkikeskus -e 'ARK-Launcher' -- 2>/dev/null \
  | grep -vE '(^|/)(LICENSE|NOTICE)$' | while read -r f; do
  sed -i -e 's/org\.arkikeskus\.launcher/org.w0rd3r.movauncher/g' \
         -e 's/arkikeskus/movauncher/g' "$f"
done

# 3. Visible app name only, repository links stay as they are
git ls-files -z -- 'app/src/main/res/values*/strings.xml' | xargs -0 sed -i 's/>ARK-Launcher</>Movauncher</g'
sed -i 's/"ARK-Launcher /"Movauncher /' app/build.gradle.kts

git add -A
