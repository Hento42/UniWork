# Web Programming — Course Codespace

## Quick-start

Open a terminal in the Codespace and confirm the toolchain is ready:

```bash
java -version    # expect 21.x
node -v          # expect 22.x
jhipster --version
```

Both databases start automatically when the Codespace opens.

---

## Database credentials

| Database   | Host        | Port | Name/URI               | User     | Password       |
|------------|-------------|------|------------------------|----------|----------------|
| PostgreSQL | `localhost` | 5432 | `coursedb`             | postgres | postgres       |
| Neo4j      | `localhost` | 7474 | bolt://localhost:7687  | neo4j    | neo4jpassword  |

Quick connect shortcuts (no need to remember flags):

```bash
./scripts/psql-connect.sh      # opens psql on coursedb
./scripts/neo4j-connect.sh     # opens cypher-shell
```

---

## Forwarded ports

| Port | Service                     |
|------|-----------------------------|
| 5432 | PostgreSQL                  |
| 7474 | Neo4j Browser (HTTP)        |
| 7687 | Neo4j Bolt                  |
| 8080 | JHipster app (Spring Boot)  |
| 9000 | BrowserSync dev server      |
| 3001 | BrowserSync UI              |

Ports become clickable links in the **Ports** tab of the VS Code panel once the relevant service is running.

> **Neo4j Browser note**: when the Neo4j Browser UI opens on port 7474, the Connect screen shows `bolt://localhost:7687`. Replace `localhost` with the forwarded port URL shown in the Ports tab, otherwise the browser-side JavaScript cannot reach the Bolt endpoint.

---

## Labs

Labs are added week by week, each in its own folder under `labs/`. Read the `README.md` inside each lab folder first. Labs that need no Codespace say so at the top: edit those in your browser with github.dev (press `.` on your repository page), which does not use your Codespaces allowance.

---

## The JHipster app

`app/` holds a JHipster 8.7.3 application called `dbwp` (Java package `uk.ac.bham`): user accounts, login, admin pages and an Angular front end in English and Chinese, with no entities yet. Its settings are in `app/.yo-rc.json`. In development it uses the course PostgreSQL database `coursedb` (user `postgres`, password `postgres`): JHipster creates its tables there the first time the app starts.

Add entities from a JDL file, inside `app/`:

```bash
cd app
jhipster jdl my-model.jdl
```

Run the app for development:

```bash
cd app
./mvnw          # backend on port 8080
./npmw start    # front end with live reload on port 9000 (second terminal)
```

Run `jhipster` only inside the `app/` directory. Running it at the repo root will overwrite course files.

---

## Resetting the course database

If your schema is in an unrecoverable state during a lab:

```bash
./scripts/reset-db.sh
```

This drops and recreates an empty `coursedb`. If a lab provides `labs/*/schema.sql`, the script loads it; pass the file as an argument to choose one, for example `./scripts/reset-db.sh labs/02-sql/schema.sql`.
