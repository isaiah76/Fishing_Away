#!/usr/bin/env bash
set -euo pipefail

# --- paths you already gave ---
PACKR="/home/isaiah/Downloads/packr-all-4.0.0.jar"
WINJRE="/home/isaiah/Downloads/jdk-17.0.17+10-jre"
OUTDIR="release/windows"
# -----------------------------

echo
echo "1) Build core and lwjgl3 (shadowJar), extract natives and collect runtime jars..."
./gradlew clean :core:classes :lwjgl3:shadowJar :lwjgl3:extractNatives :lwjgl3:collectAllRuntimeDeps --no-daemon --console=plain

# find shadow/fat jar produced
newest_jar="$(find lwjgl3/build/libs -maxdepth 1 -type f -name '*.jar' -print0 2>/dev/null | xargs -0 ls -1t 2>/dev/null | head -n1 || true)"
if [ -z "$newest_jar" ]; then
  echo "ERROR: no jar produced in lwjgl3/build/libs. Check the gradle output above."
  exit 1
fi
echo "Using jar: $newest_jar"

echo
echo "2) Quick check: does the jar include libGDX classes?"
if unzip -l "$newest_jar" | grep -q "com/badlogic/gdx/ApplicationListener.class"; then
  echo "OK: jar contains libGDX classes."
else
  echo "WARNING: jar does NOT contain libGDX classes (com/badlogic/gdx)."
  echo "If missing, check lwjgl3/build.gradle shadowJar 'from { configurations.runtimeClasspath ... }' is present."
  echo "You can inspect full jar contents: unzip -l $newest_jar | sed -n '1,200p'"
  # continue anyway so you can see Packr output
fi

echo
echo "3) Prepare release folder"
rm -rf "$OUTDIR"
mkdir -p "$OUTDIR"
cp -- "$newest_jar" "$OUTDIR/game.jar"
cp -r -- assets "$OUTDIR/assets"
[ -f lwjgl3/icons/logo.png ] && cp -n lwjgl3/icons/logo.png "$OUTDIR/logo.png" || true

# make sure natives folder exists
NATIVES_DIR="lwjgl3/build/natives"
if [ ! -d "$NATIVES_DIR" ] || [ -z "$(ls -A "$NATIVES_DIR" 2>/dev/null || true)" ]; then
  echo "Note: natives folder is empty or missing: $NATIVES_DIR"
  echo "The extractNatives task should have placed DLLs there. If empty, we'll try to extract from Gradle cache..."
  # try a fallback extraction (search for lwjgl native jars in gradle cache)
  mkdir -p "$NATIVES_DIR"
  echo "Searching Gradle cache for '*natives*windows*x64*.jar' to extract .dll files (may take a moment)..."
  find ~/.gradle -type f -iname "*natives*windows*x64*.jar" -print0 2>/dev/null \
    | xargs -0 -I{} unzip -j -o {} '*.dll' -d "$NATIVES_DIR" 2>/dev/null || true
  echo "Fallback extraction done. Files now in: $NATIVES_DIR"
fi

echo
echo "4) Run Packr to create the Windows exe (output -> $OUTDIR/out)"
# ensure out is clean
rm -rf "$OUTDIR/out"
if [ ! -f "$PACKR" ]; then
  echo "ERROR: packr.jar not found at: $PACKR"
  exit 1
fi
if [ ! -d "$WINJRE" ]; then
  echo "ERROR: Windows JRE folder not found at: $WINJRE"
  exit 1
fi

# packr: include both assets and natives (so dlls are next to exe)
java -jar "$PACKR" \
  --platform windows64 \
  --jdk "$WINJRE" \
  --output "$OUTDIR/out" \
  --executable FishingAway \
  --classpath "$OUTDIR/game.jar" \
  --mainclass io.github.fishing_away.lwjgl3.Lwjgl3Launcher \
  --resources "$OUTDIR/assets" "$NATIVES_DIR" \
  --icon "$OUTDIR/logo.png"

echo
echo "DONE. Check: $OUTDIR/out/FishingAway.exe"
echo "If it fails with UnsatisfiedLinkError, post the full error here and I'll show how to add any missing DLLs."
