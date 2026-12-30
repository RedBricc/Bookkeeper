# syntax=docker/dockerfile:1.6
ARG JAVA_VERSION=25

FROM node:22-bookworm-slim AS node
FROM eclipse-temurin:${JAVA_VERSION}-jdk AS jdk

# This PostgreSQL cluster exists only while generating the shared jOOQ sources.
FROM postgres:17 AS build
COPY --from=jdk /opt/java/openjdk /opt/java/openjdk
COPY --from=node /usr/local/bin/node /usr/local/bin/node
COPY --from=node /usr/local/lib/node_modules/npm /usr/local/lib/node_modules/npm
ENV JAVA_HOME=/opt/java/openjdk \
    PATH="/opt/java/openjdk/bin:${PATH}"
RUN ln -s /usr/local/lib/node_modules/npm/bin/npm-cli.js /usr/local/bin/npm

WORKDIR /workspace
COPY . .
RUN set -eux; \
    chmod +x gradlew; \
    su postgres -c "initdb"; \
    su postgres -c "pg_ctl -o \"-c listen_addresses='localhost'\" -w start"; \
    su postgres -c "psql -v ON_ERROR_STOP=1 -f /workspace/db-init/init_vallterra_gen.sql"; \
    ./gradlew clean :bootJar :wiki:bootJar -x test --no-daemon; \
    su postgres -c "pg_ctl -m fast stop"

FROM eclipse-temurin:${JAVA_VERSION}-jre AS base
RUN apt-get update && apt-get install -y --no-install-recommends wget && rm -rf /var/lib/apt/lists/*
WORKDIR /app
ENV SPRING_PROFILES_ACTIVE=prod
ENTRYPOINT ["java","-jar","/app/app.jar"]

FROM base AS wiki
# Match the owner of the existing Vallterra uploads volume.
RUN mkdir /app/uploads /app/sessions && chown 65532:65532 /app/uploads /app/sessions && chmod 700 /app/sessions
COPY --from=build /workspace/wiki/build/libs/wiki-*-SNAPSHOT.jar /app/app.jar
USER 65532:65532
EXPOSE 9001
HEALTHCHECK --interval=30s --retries=3 \
  CMD wget -q --spider http://127.0.0.1:9001/version || exit 1

FROM base AS runtime
COPY --from=build /workspace/build/libs/bookkeeper-*-SNAPSHOT.jar /app/app.jar
RUN useradd -r -u 10001 spring
USER spring:spring
EXPOSE 9696
HEALTHCHECK --interval=30s --retries=3 \
  CMD wget -q --spider http://127.0.0.1:9696/login || exit 1
