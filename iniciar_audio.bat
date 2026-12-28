@echo off
setlocal
cd /d "%~dp0audio-service"

echo ========================================
echo       NEBULA - SERVICO DE AUDIO
echo ========================================

where py >nul 2>nul
if errorlevel 1 (
    echo ERRO: Python Launcher nao encontrado.
    echo Instale Python 3.11 e marque Add Python to PATH.
    pause
    exit /b 1
)

if not exist .venv (
    py -3.11 -m venv .venv
    if errorlevel 1 (
        echo ERRO: nao foi possivel criar o ambiente Python 3.11.
        pause
        exit /b 1
    )
)

call .venv\Scripts\activate.bat
python -m pip install --upgrade pip
if errorlevel 1 goto erro
pip install -r requirements.txt
if errorlevel 1 goto erro
python -m uvicorn app.main:app --host 127.0.0.1 --port 8001
if errorlevel 1 goto erro
goto fim

:erro
echo.
echo O servico de audio encontrou um erro. Confira a mensagem acima.
pause
:fim
