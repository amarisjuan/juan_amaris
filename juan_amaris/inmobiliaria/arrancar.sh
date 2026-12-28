#!/bin/sh
# El disco de Railway llega con dueño "root": se le da al usuario del portal y luego se arranca sin permisos de root.
set -e
mkdir -p "${APP_DATOS_DIR:-/datos}/db" "${APP_DATOS_DIR:-/datos}/uploads"
chown -R nidal:nidal "${APP_DATOS_DIR:-/datos}"
exec setpriv --reuid=nidal --regid=nidal --init-groups java -jar /app/portal.jar
