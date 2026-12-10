#!/bin/sh
set -eu
create_database() {
  psql -v ON_ERROR_STOP=1 --username "$POSTGRES_USER" --dbname "$POSTGRES_DB" --set=app_user="$1" --set=app_password="$2" --set=app_db="$3" <<'SQL'
CREATE USER :"app_user" WITH PASSWORD :'app_password';
CREATE DATABASE :"app_db" OWNER :"app_user";
REVOKE ALL ON DATABASE :"app_db" FROM PUBLIC;
GRANT CONNECT ON DATABASE :"app_db" TO :"app_user";
SQL
}
create_database identidad_app "$IDENTIDAD_DB_PASSWORD" identidad_db
create_database expedientes_app "$EXPEDIENTES_DB_PASSWORD" expedientes_db
create_database evaluacion_app "$EVALUACION_DB_PASSWORD" evaluacion_db
create_database notificaciones_app "$NOTIFICACIONES_DB_PASSWORD" notificaciones_db
create_database asistenciaia_app "$ASISTENCIA_IA_DB_PASSWORD" asistencia_ia_db
