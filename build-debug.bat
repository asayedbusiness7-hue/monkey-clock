@echo off
setlocal
echo Building Monkey O'Clock debug APK...
call gradlew.bat assembleDebug
if errorlevel 1 (
    echo Build failed!
    exit /b 1
)
if exist "app\build\outputs\apk\debug\app-debug.apk" (
    copy /Y "app\build\outputs\apk\debug\app-debug.apk" "debug-file.apk" >nul
    echo Success! Created debug-file.apk
) else (
    echo Could not find app\build\outputs\apk\debug\app-debug.apk
    exit /b 1
)
endlocal
