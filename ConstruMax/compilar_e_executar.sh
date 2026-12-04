#!/usr/bin/env bash
# ============================================================
#  ConstruMax - COMPILAR E EXECUTAR (Linux / macOS)
#  Uso:
#     ./compilar_e_executar.sh          compila e abre o sistema
#     ./compilar_e_executar.sh testar   compila e roda o teste automatico (sem janela)
#  Requisito: JDK 11 ou superior (comandos javac e java no PATH)
# ============================================================
set -e
cd "$(dirname "$0")"

if ! command -v javac >/dev/null 2>&1; then
    echo "[ERRO] 'javac' não encontrado. Instale o JDK 11+ (ex.: sudo apt install default-jdk)."
    exit 1
fi

rm -rf out
mkdir out
javac -encoding UTF-8 --release 11 -d out $(find src -name "*.java")
jar cfe ConstruMax.jar construmax.Main -C out .
echo "[OK] Compilado."

if [ "$1" = "testar" ]; then
    java -Dfile.encoding=UTF-8 -cp out construmax.TesteConsole
else
    java -Dfile.encoding=UTF-8 -jar ConstruMax.jar
fi
