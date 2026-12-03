@echo off
REM Compila el sistema y genera Apicuba.jar (requiere JDK 8 o superior)
cd /d "%~dp0"
if exist build rmdir /s /q build
mkdir build\classes
dir /s /b src\*.java > build\fuentes.txt
javac -encoding UTF-8 -source 8 -target 8 -cp lib\derby.jar -d build\classes @build\fuentes.txt
if errorlevel 1 goto fin
(echo Main-Class: apicuba.Main& echo Class-Path: lib/derby.jar)> build\MANIFEST.MF
jar cfm Apicuba.jar build\MANIFEST.MF -C build\classes .
echo Listo: Apicuba.jar
:fin
pause
