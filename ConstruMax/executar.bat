@echo off
REM ============================================================
REM  ConstruMax - EXECUTAR (Windows)
REM  Os dados ficam na pasta "dados" (ao lado deste arquivo).
REM ============================================================
chcp 65001 >nul
cd /d "%~dp0"

if exist ConstruMax.jar (
    java -Dfile.encoding=UTF-8 -jar ConstruMax.jar
) else if exist out\construmax\Main.class (
    java -Dfile.encoding=UTF-8 -cp out construmax.Main
) else (
    echo O sistema ainda nao foi compilado. Execute primeiro: compilar.bat
    pause
)
