#!/usr/bin/env bash
# Drops and recreates coursedb. Loads a schema file when one is given as the
# first argument, or when exactly one lab provides labs/*/schema.sql.
# Run this when your schema is in an unrecoverable state during a lab.
# WARNING: all data in coursedb will be lost.
set -euo pipefail

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
REPO_ROOT="$(dirname "$SCRIPT_DIR")"

SCHEMA="${1:-}"
if [ -z "$SCHEMA" ]; then
  shopt -s nullglob
  schemas=("$REPO_ROOT"/labs/*/schema.sql)
  if [ "${#schemas[@]}" -eq 1 ]; then
    SCHEMA="${schemas[0]}"
  fi
fi

export PGPASSWORD=postgres
PG="psql -h localhost -U postgres"

echo "==> Dropping coursedb"
$PG -d postgres -c "DROP DATABASE IF EXISTS coursedb;"

echo "==> Recreating coursedb"
$PG -d postgres -c "CREATE DATABASE coursedb OWNER postgres;"

if [ -n "$SCHEMA" ]; then
  echo "==> Loading schema from ${SCHEMA#"$REPO_ROOT"/}"
  $PG -d coursedb -f "$SCHEMA"
else
  echo "==> No schema file: coursedb is empty"
fi

echo "==> Done. Connect with: ./scripts/psql-connect.sh"
