@echo off
setlocal
cd /d "%~dp0"

set "JAVA_EXE=java"
set "JAVAC_EXE=javac"
if exist "C:\Program Files\Java\jdk-26.0.2.1\bin\java.exe" (
    set "JAVA_EXE=C:\Program Files\Java\jdk-26.0.2.1\bin\java.exe"
    set "JAVAC_EXE=C:\Program Files\Java\jdk-26.0.2.1\bin\javac.exe"
)

if not exist "out\com\hotelreservation\Main.class" (
    echo Compiling Hotel Reservation System...
    if not exist "out" mkdir out
    powershell -NoProfile -Command "$src = Get-ChildItem -Recurse -Filter *.java src\main\java | ForEach-Object { $_.FullName }; & '%JAVAC_EXE%' --release 17 -d out $src"
    if errorlevel 1 (
        echo Compilation failed!
        pause
        exit /b 1
    )
)

echo Launching Hotel Reservation System...
"%JAVA_EXE%" -cp out com.hotelreservation.Main
endlocal
