#!/usr/bin/env bash
set -euo pipefail

# ---- Config ---------------------------------------------------------------
APP_NAME="PharmaFlow"
APP_VERSION="1.0.0"
MAIN_CLASS="pharmaflow.Main"
MYSQL_JAR="lib/mysql-connector-j-26.10.0.jar"
# Modules needed for Swing + JDBC + MySQL connector internals
MODULES="java.base,java.desktop,java.sql,java.naming,java.management,java.security.jgss,jdk.unsupported"
# ---------------------------------------------------------------------------

cd "$(dirname "$0")"

echo ">>> Cleaning..."
rm -rf build
mkdir -p build/classes build/input build/output

echo ">>> Compiling..."
find src -name "*.java" > build/sources.txt
javac -d build/classes -cp "$MYSQL_JAR" @build/sources.txt

echo ">>> Packaging runnable JAR..."
cat > build/MANIFEST.MF <<EOF
Manifest-Version: 1.0
Main-Class: ${MAIN_CLASS}
Class-Path: $(basename "$MYSQL_JAR")
EOF
jar --create \
    --file "build/input/${APP_NAME,,}.jar" \
    --manifest build/MANIFEST.MF \
    -C build/classes .

# Copy MySQL connector next to the app jar — jpackage will bundle it
cp "$MYSQL_JAR" build/input/

echo ">>> Creating minimal runtime with jlink..."
jlink \
    --add-modules "$MODULES" \
    --output build/runtime \
    --strip-debug \
    --no-header-files \
    --no-man-pages

echo ">>> Building app-image with jpackage..."
jpackage \
    --type app-image \
    --input build/input \
    --main-jar "${APP_NAME,,}.jar" \
    --name "$APP_NAME" \
    --app-version "$APP_VERSION" \
    --runtime-image build/runtime \
    --dest build/output

echo ""
echo ">>> ✅ Done. Output folder: build/output/${APP_NAME}"
case "$(uname -s)" in
    Linux*)   echo "    Run: build/output/${APP_NAME}/bin/${APP_NAME}" ;;
    Darwin*)  echo "    Run: open build/output/${APP_NAME}.app" ;;
    MINGW*|MSYS*|CYGWIN*) echo "    Run: build\\output\\${APP_NAME}\\${APP_NAME}.exe" ;;
esac
