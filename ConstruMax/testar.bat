@echo off
REM ============================================================
REM  ConstruMax - TESTE AUTOMATICO DAS REGRAS DE NEGOCIO (sem interface grafica)
REM  Usa a pasta temporaria "dados_teste": NAO altera seus dados reais.
REM ============================================================
chcp 65001 >nul
cd /d "%~dp0"
if not exist out\construmax\TesteConsole.class (
    echo Execute primeiro: compilar.bat
    pause
    exit /b 1
)
java -Dfile.encoding=UTF-8 -cp out construmax.TesteConsole
pause
