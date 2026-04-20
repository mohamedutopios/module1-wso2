#!/bin/bash

# === Vérifier Docker ===
if ! docker info >/dev/null 2>&1; then
  if [[ "$OSTYPE" == "linux-gnu"* ]]; then
    echo "❌ Docker daemon inaccessible"
    echo "   Démarrer : sudo systemctl start docker"
  else
    echo "❌ Docker Desktop pas lancé"
  fi
  exit 1
fi

# === Détecter docker compose v1 vs v2 ===
if docker compose version >/dev/null 2>&1; then
  DC="docker compose"
elif command -v docker-compose >/dev/null 2>&1; then
  DC="docker-compose"
else
  echo "❌ Ni 'docker compose' ni 'docker-compose' disponible"
  exit 1
fi

# === Reset ou stop simple ===
if [ "$1" = "--reset" ]; then
  echo "🗑  Reset complet : conteneurs + images + volumes"
  $DC down -v
  docker rmi utopiosbank/accounts-api:1.0.0 utopiosbank/transactions-api:1.0.0 \
             utopiosbank/customers-api:1.0.0 utopiosbank/credit-scoring-api:1.0.0 \
             utopiosbank/notifications-api:1.0.0 2>/dev/null || true
  echo "✅ Reset effectué"
else
  $DC down
  echo "✅ Stack arrêtée (les images restent, prochain start sera rapide)"
fi