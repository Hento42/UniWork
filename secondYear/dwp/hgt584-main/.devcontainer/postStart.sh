#!/usr/bin/env bash
set -euo pipefail

echo "==> Ensuring PostgreSQL is running"
sudo service postgresql status >/dev/null 2>&1 || sudo service postgresql start

echo "==> Ensuring Neo4j is running"
sudo runuser -u neo4j -- neo4j status >/dev/null 2>&1 || { sudo runuser -u neo4j -- neo4j start; sleep 5; }
