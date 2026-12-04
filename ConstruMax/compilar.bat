@echo off
REM ============================================================
REM  ConstruMax - COMPILAR (Windows)
REM  Gera as classes em "out" e o arquivo executavel ConstruMax.jar
REM  Requisito: JDK 11 ou superior instalado (comando "javac" no PATH)
REM ============================================================
chcp 65001 >nul
cd /d "%~dp0"

where javac >nul 2>nul
if errorlevel 1 (
    echo [ERRO] O comando "javac" nao foi encontrado.
    echo Instale o JDK 11 ou superior ^(https://adoptium.net^) e reabra este terminal.
    pause
    exit /b 1
)

if exist out rmdir /s /q out
mkdir out

REM Lista todos os arquivos .java em fontes.txt e compila de uma vez
dir /s /b src\*.java > fontes.txt
javac -encoding UTF-8 --release 11 -d out @fontes.txt
if errorlevel 1 (
    echo [ERRO] Falha na compilacao. Veja as mensagens acima.
    del fontes.txt
    pause
    exit /b 1
)
del fontes.txt

REM Empacota num .jar executavel (duplo clique tambem funciona)
jar cfe ConstruMax.jar construmax.Main -C out .
echo.
echo [OK] Compilado com sucesso. Para abrir o sistema execute: executar.bat
pause
