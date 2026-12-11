#!/usr/bin/env bash
# build.sh — build the standalone Wattpad MIDlet (CLDC 1.1 / MIDP 2.0).

set -euo pipefail

SCRIPT_DIR="$(cd "$(dirname "$0")" && pwd)"
cd "$SCRIPT_DIR"

BUILD_DIR="build/standalone"
COMPILED_DIR="$BUILD_DIR/compiled"
DIST_DIR="dist"
VERSION="${VERSION:-1.0.0}"

RUN_JAVA="${RUN_JAVA:-$(command -v java)}"
PROGUARD_JAR="lib/proguard-ant.jar"
BOOTCP="lib/cldc_1.1.jar:lib/midp_2.0.jar:lib/jsr75_1.0.jar"

find_jdk8() {
  if [ -n "${JAVA8_HOME:-}" ] && [ -x "$JAVA8_HOME/bin/javac" ]; then
    echo "$JAVA8_HOME"
    return 0
  fi
  local p
  p="$(/usr/libexec/java_home -v 1.8 2>/dev/null || true)"
  if [ -n "$p" ] && [ -x "$p/bin/javac" ]; then
    echo "$p"
    return 0
  fi
  for cand in /usr/lib/jvm/java-8-openjdk-amd64 /usr/lib/jvm/java-8-openjdk /usr/lib/jvm/jdk1.8*; do
    if [ -x "$cand/bin/javac" ]; then
      echo "$cand"
      return 0
    fi
  done
  return 1
}

JDK8="$(find_jdk8 || true)"
if [ -z "$JDK8" ]; then
  echo "✗ JDK 8 not found. Set JAVA8_HOME to a JDK 8 installation." >&2
  exit 1
fi
JAVAC="$JDK8/bin/javac"
JAR="$JDK8/bin/jar"

echo "• JDK 8 : $JDK8 ($("$JAVAC" -version 2>&1))"
echo "• Build : Wattpad $VERSION"
echo

rm -rf "$BUILD_DIR"
mkdir -p "$COMPILED_DIR" "$DIST_DIR"

SOURCES_LIST="$BUILD_DIR/sources.txt"
find src -name '*.java' | sort > "$SOURCES_LIST"
echo "• Compile ($(wc -l < "$SOURCES_LIST") sources, -source/-target 1.3 for CLDC 1.1)"
"$JAVAC" -source 1.3 -target 1.3 -encoding UTF-8 \
  -bootclasspath "$BOOTCP" \
  -classpath "$BOOTCP" \
  -d "$COMPILED_DIR" \
  @"$SOURCES_LIST"

MANIFEST="$BUILD_DIR/manifest.mf"
cat > "$MANIFEST" <<MF
Manifest-Version: 1.0
MIDlet-1: Wattpad, /wattpad.png, wattpad.WattpadMIDlet
MIDlet-Name: Wattpad
MIDlet-Vendor: mr Lima
MIDlet-Version: ${VERSION}
MIDlet-Description: Read Wattpad stories on J2ME phones
MicroEdition-Profile: MIDP-2.0
MicroEdition-Configuration: CLDC-1.1
MIDlet-Jar-URL: Wattpad.jar
MF

echo "• Package jar"
JAR_CONTENTS="$BUILD_DIR/jar"
rm -rf "$JAR_CONTENTS"
mkdir -p "$JAR_CONTENTS"
cp -R "$COMPILED_DIR"/. "$JAR_CONTENTS"/
if [ -d res ]; then
  cp -R res/. "$JAR_CONTENTS"/
fi
RAW_JAR="$BUILD_DIR/Wattpad-raw.jar"
"$JAR" cfm "$RAW_JAR" "$MANIFEST" -C "$JAR_CONTENTS" .

echo "• ProGuard (shrink + preverify)"
"$RUN_JAVA" -cp "$PROGUARD_JAR" proguard.ProGuard \
  -injars "$RAW_JAR" \
  -outjars "$DIST_DIR/Wattpad.jar" \
  -libraryjars "$BOOTCP" \
  -microedition \
  @midlets.pro \
  -keep "public class wattpad.WattpadMIDlet { public <init>(); }" \
  -printmapping "$BUILD_DIR/mapping.txt" \
  -printseeds "$BUILD_DIR/seeds.txt" \
  > "$BUILD_DIR/proguard.log" 2>&1 || { cat "$BUILD_DIR/proguard.log"; exit 1; }

JAR_SIZE=$(wc -c < "$DIST_DIR/Wattpad.jar" | tr -d ' ')
cat > "$DIST_DIR/Wattpad.jad" <<JAD
MIDlet-1: Wattpad, /wattpad.png, wattpad.WattpadMIDlet
MIDlet-Name: Wattpad
MIDlet-Vendor: mr Lima
MIDlet-Version: ${VERSION}
MIDlet-Description: Read Wattpad stories on J2ME phones
MIDlet-Jar-URL: Wattpad.jar
MIDlet-Jar-Size: ${JAR_SIZE}
MicroEdition-Profile: MIDP-2.0
MicroEdition-Configuration: CLDC-1.1
JAD
echo "• Write dist/Wattpad.jad"
(cd "$DIST_DIR" && sha256sum Wattpad.jar Wattpad.jad > SHA256SUMS)
echo
echo "✓ Done. dist/Wattpad.jar ($JAR_SIZE bytes)"
