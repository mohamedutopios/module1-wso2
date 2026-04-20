#!/bin/bash
set -e

echo "╔════════════════════════════════════════════════════════════╗"
echo "║  UtopiosBank — 5 microservices + WSO2 APIM 4.3             ║"
echo "║  Stack professionnelle pour démos formation                ║"
echo "╚════════════════════════════════════════════════════════════╝"
echo ""

# === Prérequis ===
command -v docker >/dev/null || { echo "❌ Docker manquant"; exit 1; }

if ! docker info >/dev/null 2>&1; then
  # Détecter l'OS pour un message adapté
  if [[ "$OSTYPE" == "linux-gnu"* ]]; then
    echo "❌ Docker daemon inaccessible"
    echo "   Démarrer le service : sudo systemctl start docker"
    echo "   Ou permissions user : sudo usermod -aG docker \$USER && newgrp docker"
  else
    echo "❌ Docker Desktop pas lancé"
  fi
  exit 1
fi

# Détecter docker compose v1 vs v2
if docker compose version >/dev/null 2>&1; then
  DC="docker compose"
elif command -v docker-compose >/dev/null 2>&1; then
  DC="docker-compose"
else
  echo "❌ Ni 'docker compose' (v2) ni 'docker-compose' (v1) disponible"
  echo "   Installer le plugin : https://docs.docker.com/compose/install/linux/"
  exit 1
fi

echo "✅ Docker OK ($DC)"
echo ""

echo "=== Build des 5 microservices backend (5-10 min au premier lancement) ==="
$DC build

echo ""
echo "=== Démarrage de la stack ==="
$DC up -d

echo ""
echo "=== Attente des services (timeout ~12 min) ==="
for i in $(seq 1 50); do
  W=$(docker inspect --format='{{.State.Health.Status}}' wso2am 2>/dev/null || echo "starting")
  ACC=$(docker inspect --format='{{.State.Health.Status}}' accounts-api 2>/dev/null || echo "starting")
  TX=$(docker inspect --format='{{.State.Health.Status}}' transactions-api 2>/dev/null || echo "starting")
  CUST=$(docker inspect --format='{{.State.Health.Status}}' customers-api 2>/dev/null || echo "starting")
  CS=$(docker inspect --format='{{.State.Health.Status}}' credit-scoring-api 2>/dev/null || echo "starting")
  NOTIF=$(docker inspect --format='{{.State.Health.Status}}' notifications-api 2>/dev/null || echo "starting")
  printf "  [%02d/50] WSO2:%s Acc:%s Tx:%s Cust:%s Credit:%s Notif:%s\n" $i $W $ACC $TX $CUST $CS $NOTIF
  if [ "$W" = "healthy" ] && [ "$ACC" = "healthy" ] && [ "$TX" = "healthy" ] && \
     [ "$CUST" = "healthy" ] && [ "$CS" = "healthy" ] && [ "$NOTIF" = "healthy" ]; then
    echo "  ✅ Tout est prêt"
    break
  fi
  sleep 15
done

echo ""
echo "╔════════════════════════════════════════════════════════════╗"
echo "║                   ✅ Stack démarrée                        ║"
echo "╚════════════════════════════════════════════════════════════╝"
# ... (reste inchangé)