#!/usr/bin/env bash
# Opens a psql session on coursedb with credentials pre-filled.
# Usage: ./scripts/psql-connect.sh
#        ./scripts/psql-connect.sh -c "SELECT * FROM books;"   (pass any psql flags)
PGPASSWORD=postgres psql -h localhost -U postgres -d coursedb "$@"
