#!/usr/bin/env bash
# Déploie une version de l'image dans un environnement.
# Usage : ./scripts/deploy.sh test v1
set -euo pipefail

ENVIRONMENT="${1:?Usage : deploy.sh <test|prod> <tag>}"
TAG="${2:?Usage : deploy.sh <test|prod> <tag>}"
case "$ENVIRONMENT" in test|prod) ;; *) echo "Environnement inconnu : $ENVIRONMENT"; exit 1 ;; esac

cd "$(dirname "$0")/.."
KUBECTL=(kubectl --context kind-minibank)

# 1. Générer le YAML de l'environnement  2. y mettre le bon tag  3. l'envoyer au cluster
"${KUBECTL[@]}" kustomize "k8s/overlays/$ENVIRONMENT" \
  | sed "s|image: minibank:dev|image: minibank:$TAG|" \
  | "${KUBECTL[@]}" apply -f -

# Attendre que la nouvelle version soit vraiment prête, sinon échouer
"${KUBECTL[@]}" -n "minibank-$ENVIRONMENT" rollout status deployment/minibank --timeout=300s
echo "minibank:$TAG est en ligne dans l'environnement $ENVIRONMENT."
