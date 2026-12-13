#!/usr/bin/env bash
set -euo pipefail

APP_NAME="PharmaFlow"
JAR_NAME="pharmaflow"
APP_VERSION="${APP_VERSION:-1.0.0}"
MAIN_CLASS="pharmaflow.Main"
MYSQL_JAR="lib/mysql-connector-j-26.10.0.jar"
MODULES="java.base,java.desktop,java.sql,java.naming,java.management,java.security.jgss,jdk.unsupported"

cd "$(dirname "$0")"

rm -rf build dist
mkdir -p build/classes build/input build/output dist

find src -name "*.java" > build/sources.txt
javac -encoding UTF-8 -d build/classes -cp "$MYSQL_JAR" @build/sources.txt

jar --create --file "build/input/$JAR_NAME.jar" --main-class "$MAIN_CLASS" -C build/classes .
cp "$MYSQL_JAR" build/input/

jlink --add-modules "$MODULES" --output build/runtime \
  --strip-debug --no-header-files --no-man-pages

jpackage --type app-image \
  --input build/input \
  --main-jar "$JAR_NAME.jar" \
  --name "$APP_NAME" \
  --app-version "$APP_VERSION" \
  --runtime-image build/runtime \
  --dest build/output

# .app bundles can't hold extra folders cleanly, so ship SQL/README beside it
mkdir -p build/output/pkg
mv "build/output/$APP_NAME.app" build/output/pkg/
cp -R SQL README.md build/output/pkg/
ditto -c -k --keepParent build/output/pkg "dist/$APP_NAME-$APP_VERSION-macos.zip"
echo "Done: dist/$APP_NAME-$APP_VERSION-macos.zip"
