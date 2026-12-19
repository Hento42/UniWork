#!/usr/bin/env bash
set -euo pipefail

echo "===Installing JHipster 8.7.3 (global)"
npm install -g generator-jhipster@8.7.3
npm install -g yo
npm install -g @qwen-code/qwen-code@latest || echo "WARN: Qwen Code install failed, continuing"

echo "===Starting PostgreSQL"
sudo service postgresql start

echo "===One-time PostgreSQL bootstrap (role password + course database)"
sudo runuser -u postgres -- psql -v ON_ERROR_STOP=1 <<-'SQL'
  ALTER USER postgres WITH PASSWORD 'postgres';
  SELECT 'CREATE DATABASE coursedb OWNER postgres'
  WHERE NOT EXISTS (SELECT FROM pg_database WHERE datname = 'coursedb')\gexec
SQL

echo "===Setting Neo4j initial password (must run before first start)"
sudo runuser -u neo4j -- neo4j-admin dbms set-initial-password neo4jpassword

echo "===Starting Neo4j"
sudo runuser -u neo4j -- neo4j start

echo "===make scripts executable"
sudo pwd
sudo chmod +x scripts/*.sh 

sleep 5

echo "===Toolchain + database check"
java -version
node -v
npm -v
jhipster --version
docker --version
# Add --no-pager to prevent postgres from trapping the script execution
sudo runuser -u postgres -- psql -P pager=off -c "SELECT version();"
cypher-shell -u neo4j -p neo4jpassword "RETURN 1 AS ok;" || echo "WARN: Neo4j auth check failed, see logs above"

cat <<'MSG'

===Native DB credentials for this course image:
    PostgreSQL  -> host=localhost port=5432 db=coursedb user=postgres password=postgres
    Neo4j       -> bolt://localhost:7687  user=neo4j  password=neo4jpassword

===Do NOT run:
    docker compose -f src/main/docker/postgresql.yml up -d
    docker compose -f src/main/docker/neo4j.yml up -d
    These bind the same host ports as the native services above and will fail
    with "port is already allocated". Point application-dev.yml at localhost
    using the credentials above instead.
MSG




echo "=== Ensuring 'app' directory exists ==="
mkdir -p app

echo "=== Adding JHipster root-protection guard ==="
cat << 'EOF' >> ~/.bashrc

# Prevent JHipster from running outside the designated app folder
jhipster() {
    # Check if the user is in a Codespace workspace but not inside the 'app' subdirectory
    if [[ "$PWD" == "/workspaces/"* ]] && [[ "$PWD" != *"/app"* ]]; then
        echo ""
        echo -e "\033[1;31m ERROR: JHipster should not be executed in the repository root!\033[0m"
        echo -e "To keep the repository organised, all generation and development"
        echo -e "must take place inside the dedicated \033[1;34mapp\033[0m folder."
        echo -e ""
        echo -e "Please navigate to the correct directory and try again:"
        echo -e "    \033[1;32mcd app\033[0m"
        echo ""
        return 1
    fi
    
    # Pass through to the actual global jhipster binary if validation passes
    command jhipster "$@"
}
EOF