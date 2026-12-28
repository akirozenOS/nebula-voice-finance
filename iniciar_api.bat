@echo off
setlocal
cd /d "%~dp0"

echo ========================================
echo          NEBULA - API JAVA
echo ========================================

where java >nul 2>nul
if errorlevel 1 (
    echo ERRO: Java nao encontrado. Instale o JDK 21 e configure o PATH.
    pause
    exit /b 1
)

java -version 2>&1 | findstr /C:"21." >nul
if errorlevel 1 (
    echo AVISO: o projeto foi configurado para Java 21. Verifique sua versao com java -version.
)

where gradle >nul 2>nul
if errorlevel 1 (
    echo ERRO: Gradle nao encontrado.
    echo Abra esta pasta no IntelliJ IDEA e importe como projeto Gradle,
    echo ou instale Gradle 8.14.3 ou superior compativel com Java 21.
    pause
    exit /b 1
)

gradle bootRun
if errorlevel 1 (
    echo.
    echo A API nao iniciou. Confira a mensagem de erro acima.
)
pause
