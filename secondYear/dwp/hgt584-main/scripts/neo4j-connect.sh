#!/usr/bin/env bash
# Opens a cypher-shell session with credentials pre-filled.
# Usage: ./scripts/neo4j-connect.sh
#        ./scripts/neo4j-connect.sh -f path/to/file.cypher
cypher-shell -a bolt://localhost:7687 -u neo4j -p neo4jpassword "$@"
