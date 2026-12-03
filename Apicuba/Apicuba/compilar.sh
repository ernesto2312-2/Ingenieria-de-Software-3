#!/bin/sh
# Compila el sistema y genera Apicuba.jar (requiere JDK 8 o superior)
cd "$(dirname "$0")"
rm -rf build && mkdir -p build/classes
javac -encoding UTF-8 -source 8 -target 8 -cp lib/derby.jar -d build/classes $(find src -name "*.java") || exit 1
printf "Main-Class: apicuba.Main\nClass-Path: lib/derby.jar\n" > build/MANIFEST.MF
jar cfm Apicuba.jar build/MANIFEST.MF -C build/classes .
echo "Listo: Apicuba.jar"
