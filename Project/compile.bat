@echo off
setlocal

set "ROOT=%~dp0"
if "%ROOT:~-1%"=="\" set "ROOT=%ROOT:~0,-1%"

set "SRC=%ROOT%\src\com\mojang\rubydung\level"
set "ENV=%ROOT%\env"
set "OUT=%ROOT%\build\classes"
set "ZIP=%ROOT%\build\rd-132211.zip"

rem ---- locate the LWJGL 2.9.0 jar this version links against ----
set "LWJGL_JAR="
if defined LWJGL_JAR if exist "%LWJGL_JAR%" goto :lwjgl_found
set "LWJGL_JAR=%ROOT%\..\..\..\..\libraries\org\lwjgl\lwjgl\lwjgl\2.9.0\lwjgl-2.9.0.jar"
if exist "%LWJGL_JAR%" goto :lwjgl_found
echo [ERROR] Cannot locate lwjgl-2.9.0.jar.
echo         Set the LWJGL_JAR environment variable to its full path and retry.
exit /b 1
:lwjgl_found

rem ---- locate javac and jar ----
set "JAVAC=javac"
set "JAR=jar"
if defined JAVA_HOME (
    if exist "%JAVA_HOME%\bin\javac.exe" set "JAVAC=%JAVA_HOME%\bin\javac.exe"
    if exist "%JAVA_HOME%\bin\jar.exe"    set "JAR=%JAVA_HOME%\bin\jar.exe"
)

cd /d "%ROOT%"

if not exist "%OUT%" mkdir "%OUT%"

echo Compiling com.mojang.rubydung.level.Chunk and .Tile ...
"%JAVAC%" -g -encoding UTF-8 -source 8 -target 8 -nowarn -cp "%ENV%;%LWJGL_JAR%" -d "%OUT%" "%SRC%\Chunk.java" "%SRC%\Tile.java"
if errorlevel 1 (
    echo [ERROR] Compilation failed.
    exit /b 1
)
echo OK: "%OUT%\com\mojang\rubydung\level\Chunk.class"
echo OK: "%OUT%\com\mojang\rubydung\level\Tile.class"

if /I "%~1"=="build" (
    if not exist "%ROOT%\build" mkdir "%ROOT%\build"
    if exist "%ZIP%" del "%ZIP%"
    echo Packaging "%ZIP%" ...
    "%JAR%" cfM "%ZIP%" -C "%OUT%" com/mojang/rubydung/level/Chunk.class -C "%OUT%" com/mojang/rubydung/level/Tile.class -C "%ROOT%\src" terrain.png
    if errorlevel 1 (
        echo [ERROR] Packaging failed.
        exit /b 1
    )
    echo OK: "%ZIP%"
)

exit /b 0
