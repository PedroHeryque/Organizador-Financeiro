#!/usr/bin/env bash
# Gerenciador de Financas - instalacao no PC do cliente (Linux e macOS)
set -u
cd "$(dirname "$0")"

V=$'\033[32m'; R=$'\033[31m'; A=$'\033[33m'; Z=$'\033[0m'

echo "=================================================="
echo "  GERENCIADOR DE FINANCAS - INSTALACAO"
echo "=================================================="

# 1) Docker instalado e rodando?
if ! command -v docker >/dev/null 2>&1; then
  echo "${R}[ERRO] Docker nao encontrado.${Z}"
  echo "Instale em: https://docs.docker.com/get-docker/"
  exit 1
fi
if ! docker info >/dev/null 2>&1; then
  echo "${R}[ERRO] Docker esta instalado, mas nao esta rodando.${Z}"
  echo "Inicie o Docker e rode este script de novo."
  exit 1
fi

# 2) Arquivo .env com as senhas
if [ ! -f .env ]; then
  cp .env.example .env
  echo "${A}[AVISO] Criei o arquivo .env com senhas de exemplo.${Z}"
  echo "Abra o .env em um editor, troque as senhas e rode este script de novo."
  exit 0
fi
if grep -q "TROQUE_AQUI" .env; then
  echo "${A}[AVISO] O arquivo .env ainda tem as senhas de exemplo.${Z}"
  echo "Abra o .env em um editor, troque as senhas e rode este script de novo."
  exit 0
fi

# 3) Portas 8080 e 5500 livres?
for P in 8080 5500; do
  ocupada=0
  if command -v ss >/dev/null 2>&1 && ss -ltn 2>/dev/null | grep -q ":$P "; then ocupada=1; fi
  if command -v lsof >/dev/null 2>&1 && lsof -i ":$P" -sTCP:LISTEN >/dev/null 2>&1; then ocupada=1; fi
  if [ "$ocupada" = "1" ]; then
    echo "${A}[AVISO] A porta $P ja esta em uso nesta maquina.${Z}"
    echo "        Feche o programa que usa essa porta antes de continuar."
  fi
done

# 4) Imagens compiladas
if [ ! -f imagens/imagens.tar.gz ]; then
  echo "${R}[ERRO] Faltando imagens/imagens.tar.gz${Z}"
  exit 1
fi
echo "-> Carregando as imagens (pode demorar)..."
if ! docker load -i imagens/imagens.tar.gz; then
  echo "${R}[ERRO] Falha ao carregar as imagens.${Z}"
  exit 1
fi

# 4.5) O Docker consegue montar esta pasta?
# O Docker Desktop so permite montar arquivos de pastas autorizadas
# (Windows e macOS: Settings > Resources > File Sharing). Se esta pasta
# estiver fora da lista, o container da tela nao sobe e aparece
# "mounts denied".
echo "-> Checando se o Docker enxerga esta pasta..."
if ! docker run --rm -v "$(pwd)/frontend":/checagem nginx:alpine true >/dev/null 2>&1; then
  echo "${R}[ERRO] O Docker nao tem permissao para usar esta pasta.${Z}"
  echo
  echo "Abra o Docker Desktop e va em:"
  echo "     Settings  >  Resources  >  File Sharing"
  echo "Adicione a pasta onde este pacote esta e clique em Apply & Restart."
  echo
  echo "Caminho desta pasta:"
  echo "     $(pwd)"
  echo
  echo "Depois rode este script de novo."
  exit 1
fi

# 5) Sobe os containers
echo "-> Subindo os containers..."
if ! docker compose up -d; then
  echo "${R}[ERRO] Falha ao subir os containers.${Z}"
  exit 1
fi

# 6) Espera a API responder
echo "-> Aguardando a API..."
OK=0
if command -v curl >/dev/null 2>&1; then
  for _ in $(seq 1 40); do
    code=$(curl -s -o /dev/null -w '%{http_code}' --max-time 3 http://127.0.0.1:8080/pessoas 2>/dev/null)
    if [ "$code" = "401" ] || [ "$code" = "200" ]; then OK=1; break; fi
    sleep 3
  done
fi

echo
echo "=================================================="
if [ "$OK" = "1" ]; then
  echo "${V}INSTALACAO CONCLUIDA${Z}"
  echo "  Abra no navegador:  http://127.0.0.1:5500"
  echo "  Login e senha:      arquivo .env"
else
  echo "${A}Containers iniciados.${Z}"
  echo "Abra http://127.0.0.1:5500 e confira. Se nao carregar, rode:"
  echo "  docker compose logs --tail=40 app"
  echo "  docker compose logs --tail=20 frontend"
fi
echo "=================================================="
