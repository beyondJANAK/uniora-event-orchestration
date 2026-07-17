#!/usr/bin/env bash
# ════════════════════════════════════════════════════════════════════════════
#  Backend deploy script (this repo ONLY — the frontend repo has its own).
#
#  Pulls the latest backend code from GitHub, builds the jars, and (re)deploys
#  the backend stack (infra + services + gateway) with docker compose.
#  Idempotent — only changed containers are rebuilt/restarted.
#
#  Expected on the VM (see deploy/README.md):
#    /opt/uniora/uniora-event-orchestration       (this repo)
#    /opt/uniora/uniora-event-orchestration/.env  (secrets, NOT in git)
#
#  Usage:  deploy/deploy.sh            # deploys origin/staging
#          DEPLOY_BRANCH=dev deploy/deploy.sh
# ════════════════════════════════════════════════════════════════════════════
set -euo pipefail

BRANCH="${DEPLOY_BRANCH:-staging}"
BACKEND_DIR="${UNIORA_BACKEND_DIR:-/opt/uniora/uniora-event-orchestration}"

log() { echo "[backend-deploy $(date +%H:%M:%S)] $*"; }

log "Pulling backend @ origin/$BRANCH"
git -C "$BACKEND_DIR" fetch origin
git -C "$BACKEND_DIR" reset --hard "origin/$BRANCH"

if [[ ! -f "$BACKEND_DIR/.env" ]]; then
  log "ERROR: $BACKEND_DIR/.env is missing — create it first (see deploy/README.md)"
  exit 1
fi

log "Building jars (mvn package)"
cd "$BACKEND_DIR"
mvn -q -DskipTests package

log "Deploying backend stack (infra + services + gateway)"
docker compose up -d --build

log "Pruning dangling images"
docker image prune -f >/dev/null

log "Done. Backend containers:"
docker compose ps --format 'table {{.Name}}\t{{.Status}}'
