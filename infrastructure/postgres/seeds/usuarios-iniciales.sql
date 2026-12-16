-- Ejecutar mediante scripts/cargar-usuarios.ps1 después de las migraciones de Identidad.
-- El listado se recibe en base64 y la contraseña desde el entorno, nunca como argumento.
\set ON_ERROR_STOP on
\if :{?usuarios_b64}
\else
  \echo 'Usa scripts/cargar-usuarios.ps1 para cargar el listado de usuarios.'
  \quit 1
\endif
\getenv seed_password PRACTIA_SEED_PASSWORD
SELECT to_regclass('public.usuario') IS NOT NULL AND to_regclass('public.escuela_acceso') IS NOT NULL AS esquema_listo \gset
\if :esquema_listo
\else
  \echo 'Primero ejecuta las migraciones de identidad-service con Docker Compose.'
  \quit 1
\endif

BEGIN;
CREATE EXTENSION IF NOT EXISTS pgcrypto WITH SCHEMA public;
\if :validar
  -- La validación usa una copia temporal del destino, con sus restricciones e índices.
  CREATE TEMP TABLE usuario (LIKE public.usuario INCLUDING ALL) ON COMMIT DROP;
  INSERT INTO pg_temp.usuario SELECT * FROM public.usuario;
\endif

CREATE TEMP TABLE carga_config ON COMMIT DROP AS SELECT :'seed_password'::text AS password;
CREATE TEMP TABLE carga_usuario ON COMMIT DROP AS
SELECT * FROM jsonb_to_recordset(convert_from(decode(:'usuarios_b64','base64'),'UTF8')::jsonb->'usuarios')
AS u(id uuid,email text,nombre text,rol text,escuela_id uuid,activo boolean);

DO $carga$
DECLARE r record; existente record; clave text; total integer; nuevos integer:=0; actualizados integer:=0;
BEGIN
  SELECT password INTO clave FROM carga_config;
  IF clave IS NULL OR length(clave)<12 OR octet_length(clave)>72 OR clave ~ '[[:cntrl:]]' THEN
    RAISE EXCEPTION 'DEMO_PASSWORD debe tener al menos 12 caracteres y hasta 72 bytes, sin caracteres de control.';
  END IF;
  SELECT count(*) INTO total FROM carga_usuario;
  IF total=0 THEN RAISE EXCEPTION 'El listado no contiene usuarios.'; END IF;
  IF EXISTS(SELECT 1 FROM carga_usuario WHERE id IS NULL OR email IS NULL OR email !~ '^[^ @]+@[^ @]+[.][^ @]+$' OR nombre IS NULL OR length(btrim(nombre))<2 OR rol IS NULL OR rol NOT IN('ESTUDIANTE','SECRETARIA','COMISION','DOCENTE','ADMINISTRADOR') OR escuela_id IS NULL OR activo IS NULL) THEN
    RAISE EXCEPTION 'Hay un perfil incompleto o inválido en el listado.';
  END IF;
  IF EXISTS(SELECT 1 FROM carga_usuario GROUP BY id HAVING count(*)>1) OR EXISTS(SELECT 1 FROM carga_usuario GROUP BY lower(email) HAVING count(*)>1) THEN
    RAISE EXCEPTION 'El listado contiene identificadores o correos duplicados.';
  END IF;
  IF EXISTS(SELECT 1 FROM carga_usuario s WHERE NOT EXISTS(SELECT 1 FROM escuela_acceso e WHERE e.id=s.escuela_id)) THEN
    RAISE EXCEPTION 'Falta una Escuela del listado. Crea la Escuela correspondiente antes de cargar sus usuarios.';
  END IF;
  IF EXISTS(SELECT 1 FROM carga_usuario WHERE activo AND rol IN('SECRETARIA','COMISION') GROUP BY escuela_id,rol HAVING count(*)>1) THEN
    RAISE EXCEPTION 'Solo puede haber una Secretaría y una Comisión habilitadas por Escuela.';
  END IF;
  IF EXISTS(SELECT 1 FROM usuario u JOIN carga_usuario s ON s.escuela_id=u.escuela_id AND s.rol=u.rol AND s.activo WHERE u.activo AND u.rol IN('SECRETARIA','COMISION') AND NOT EXISTS(SELECT 1 FROM carga_usuario x WHERE x.id=u.id OR lower(x.email)=lower(u.email)) AND lower(u.email) NOT IN('secretaria@practia.local','comision@practia.local')) THEN
    RAISE EXCEPTION 'Ya existe un responsable habilitado que no está en el listado. Revísalo en Gestionar usuarios antes de importar.';
  END IF;

  -- Compatibilidad con una instalación nueva que ya haya generado las cuentas demo.
  -- Solo se deshabilitan las cuentas demo conocidas que no estén en este listado.
  UPDATE usuario u SET activo=false,version_token=version_token+1
  WHERE u.activo AND u.escuela_id='00000000-0000-0000-0000-000000000001'
    AND lower(u.email) IN('estudiante@practia.local','secretaria@practia.local','comision@practia.local','docente@practia.local','administrador@practia.local')
    AND NOT EXISTS(SELECT 1 FROM carga_usuario s WHERE s.id=u.id OR lower(s.email)=lower(u.email));

  -- Primero se deshabilitan los perfiles históricos del listado para respetar la exclusividad.
  FOR r IN SELECT * FROM carga_usuario ORDER BY activo,escuela_id,rol,id LOOP
    IF (SELECT count(*) FROM usuario u WHERE u.id=r.id OR lower(u.email)=lower(r.email))>1 THEN
      RAISE EXCEPTION 'Un identificador y un correo del listado corresponden a cuentas distintas. No se aplicó la carga.';
    END IF;
    SELECT * INTO existente FROM usuario u WHERE u.id=r.id OR lower(u.email)=lower(r.email) FOR UPDATE;
    IF FOUND THEN
      IF existente.rol<>r.rol OR existente.escuela_id<>r.escuela_id THEN
        RAISE EXCEPTION 'Una cuenta existente tiene un rol o Escuela diferentes. No se trasladan cuentas con historial.';
      END IF;
      UPDATE usuario SET email=lower(btrim(r.email)),nombre=r.nombre,activo=r.activo,
        password_hash=public.crypt(clave,public.gen_salt('bf',10)),cambiar_password=true,
        version_token=version_token+1 WHERE id=existente.id;
      actualizados:=actualizados+1;
    ELSE
      INSERT INTO usuario(id,email,password_hash,nombre,rol,escuela_id,activo,version_token,cambiar_password)
      VALUES(r.id,lower(btrim(r.email)),public.crypt(clave,public.gen_salt('bf',10)),r.nombre,r.rol,r.escuela_id,r.activo,0,true);
      nuevos:=nuevos+1;
    END IF;
  END LOOP;
  IF EXISTS(SELECT 1 FROM carga_usuario s JOIN usuario u ON lower(u.email)=lower(s.email) WHERE NOT u.cambiar_password OR public.crypt(clave,u.password_hash)<>u.password_hash) THEN
    RAISE EXCEPTION 'No se pudo comprobar la contraseña inicial y el cambio obligatorio.';
  END IF;
  RAISE NOTICE 'Cuentas procesadas: %. Nuevas: %. Actualizadas: %. Cambio de contraseña obligatorio: todas.',total,nuevos,actualizados;
END;
$carga$;

SELECT s.rol,count(*) AS cuentas,count(*) FILTER(WHERE s.activo) AS habilitadas
FROM carga_usuario s GROUP BY s.rol ORDER BY s.rol;

\if :validar
  ROLLBACK;
  \echo 'Validación correcta. Las cuentas reales no se modificaron.'
\else
  COMMIT;
  \echo 'Carga terminada. Las cuentas usan DEMO_PASSWORD y deben cambiarla al ingresar.'
\endif
