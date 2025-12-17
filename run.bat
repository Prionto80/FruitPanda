@echo off
echo ===============================
echo   Starting ShopFX Application
echo ===============================
echo.

REM === SET JAVA PATH ===
set JAVA_HOME="C:\Program Files\Java\jdk-21"
set PATH=%JAVA_HOME%\bin;%PATH%

REM === JAVAFX LIB PATH ===
set JAVAFX_LIB=lib\javafx\lib

REM === RUN APP ===
java ^
--module-path "%JAVAFX_LIB%" ^
--add-modules javafx.controls,javafx.fxml ^
-cp build ^
app.Main

pause
