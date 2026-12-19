FROM mcr.microsoft.com/devcontainers/base:ubuntu-24.04

# Links the published image (ghcr.io/uob-dbwp/template-devcontainer) to this repository.
LABEL org.opencontainers.image.source="https://github.com/uob-dbwp/template" \
      org.opencontainers.image.description="Course dev container: Java 21, PostgreSQL 16, Neo4j 5, Node 22, Docker"

RUN apt-get update \
 && apt-get install -y --no-install-recommends openjdk-21-jdk \
 && rm -rf /var/lib/apt/lists/*

# ---- PostgreSQL (Ubuntu 24.04 ships PostgreSQL 16) ----
RUN apt-get update && apt-get install -y --no-install-recommends \
        postgresql postgresql-contrib graphviz \
    && rm -rf /var/lib/apt/lists/*

# ---- Neo4j (official repo, pinned to major version 5 for predictability) ----
RUN curl -fsSL https://debian.neo4j.com/neotechnology.gpg.key \
        | gpg --dearmor -o /usr/share/keyrings/neo4j.gpg \
    && echo "deb [signed-by=/usr/share/keyrings/neo4j.gpg] https://debian.neo4j.com stable 5" \
        > /etc/apt/sources.list.d/neo4j.list \
    && apt-get update && apt-get install -y --no-install-recommends neo4j cypher-shell \
    && rm -rf /var/lib/apt/lists/*

# Cap Neo4j memory so it doesn't over-allocate in a shared teaching container
RUN sed -i \
        -e 's/^#server.memory.heap.initial_size=.*/server.memory.heap.initial_size=512m/' \
        -e 's/^#server.memory.heap.max_size=.*/server.memory.heap.max_size=1G/' \
        -e 's/^#server.memory.pagecache.size=.*/server.memory.pagecache.size=512m/' \
        /etc/neo4j/neo4j.conf
