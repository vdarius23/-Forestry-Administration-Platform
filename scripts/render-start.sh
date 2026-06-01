#!/usr/bin/env sh
set -eu

if [ -n "${DATABASE_URL:-}" ] && [ -n "${RENDER_DATABASE_NAME:-}" ] && [ -z "${SPRING_DATASOURCE_URL:-}" ]; then
  db_uri="${DATABASE_URL#postgresql://}"
  db_uri="${db_uri#postgres://}"
  host_port_and_db="${db_uri#*@}"
  host_port="${host_port_and_db%%/*}"
  export SPRING_DATASOURCE_URL="jdbc:postgresql://${host_port}/${RENDER_DATABASE_NAME}"
fi

exec java ${JAVA_OPTS:-} -jar /app/app.jar
