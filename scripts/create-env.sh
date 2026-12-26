#!/usr/bin/env bash
# Prépare un environnement : un namespace et le mot de passe de sa base.
# Usage : ./scripts/create-env.sh test
set -euo pipefail

ENVIRONMENT="${1:?Usage : create-env.sh <test|prod>}"
case "$ENVIRONMENT" in test|prod) ;; *) echo "Environnement inconnu : $ENVIRONMENT"; exit 1 ;; esac

NAMESPACE="minibank-$ENVIRONMENT"
# --context : on vise toujours le cluster local, jamais un autre par erreur
KUBECTL=(kubectl --context kind-minibank)

"${KUBECTL[@]}" get namespace "$NAMESPACE" >/dev/null 2>&1 \
  || "${KUBECTL[@]}" create namespace "$NAMESPACE"

if "${KUBECTL[@]}" -n "$NAMESPACE" get secret minibank-db >/dev/null 2>&1; then
  echo "Le secret existe déjà dans $NAMESPACE, je n'y touche pas."
else
  "${KUBECTL[@]}" -n "$NAMESPACE" create secret generic minibank-db \
    --from-literal=username=minibank \
    --from-literal=password="$(openssl rand -hex 16)"
fi

echo "Environnement $ENVIRONMENT prêt."
