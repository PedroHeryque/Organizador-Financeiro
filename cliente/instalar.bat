@echo off
setlocal
cd /d "%~dp0"

echo ==================================================
echo   GERENCIADOR DE FINANCAS - INSTALACAO
echo ==================================================

where docker >nul 2>nul
if errorlevel 1 (
  echo [ERRO] Docker nao encontrado.
  echo Instale o Docker Desktop: https://docs.docker.com/get-docker/
  pause
  exit /b 1
)

docker info >nul 2>nul
if errorlevel 1 (
  echo [ERRO] Docker esta instalado, mas nao esta rodando.
  echo Abra o Docker Desktop e rode este arquivo de novo.
  pause
  exit /b 1
)

if not exist .env (
  copy .env.example .env >nul
  echo [AVISO] Criei o arquivo .env com senhas de exemplo.
  echo Abra o arquivo .env no Bloco de Notas, troque as senhas e rode de novo.
  notepad .env
  pause
  exit /b 0
)

findstr /c:"TROQUE_AQUI" .env >nul 2>nul
if not errorlevel 1 (
  echo [AVISO] O arquivo .env ainda tem as senhas de exemplo.
  echo Abra o arquivo .env no Bloco de Notas, troque as senhas e rode de novo.
  notepad .env
  pause
  exit /b 0
)

if not exist imagens\imagens.tar.gz (
  echo [ERRO] Faltando o arquivo imagens\imagens.tar.gz
  pause
  exit /b 1
)

echo ^> Carregando as imagens (pode demorar)...
docker load -i imagens\imagens.tar.gz
if errorlevel 1 (
  echo [ERRO] Falha ao carregar as imagens.
  pause
  exit /b 1
)

echo ^> Checando se o Docker enxerga esta pasta...
docker run --rm -v "%CD%\frontend":/checagem nginx:alpine true >nul 2>nul
if errorlevel 1 (
  echo.
  echo [ERRO] O Docker nao tem permissao para usar esta pasta.
  echo.
  echo Abra o Docker Desktop e va em Settings ^> Resources ^> File Sharing.
  echo Adicione a pasta onde este pacote esta e clique em Apply ^& Restart.
  echo.
  echo Pasta deste pacote:
  echo     %CD%
  echo.
  echo Depois rode este arquivo de novo.
  pause
  exit /b 1
)

echo ^> Subindo os containers...
docker compose up -d
if errorlevel 1 (
  echo [ERRO] Falha ao subir os containers.
  pause
  exit /b 1
)

echo.
echo Aguardando a API...
timeout /t 25 /nobreak >nul

echo.
echo ==================================================
echo   INSTALACAO CONCLUIDA
echo.
echo   Abra no navegador:   http://127.0.0.1:5500
echo   Login e senha:       arquivo .env
echo ==================================================
echo.
echo Se a pagina nao abrir, rode isto no Prompt de Comando
echo dentro desta pasta e me mande a saida:
echo.
echo    docker compose logs --tail=40 app
echo.
pause
