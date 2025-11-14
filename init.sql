-- Bu fayl docker-compose içində db-init servisi tərəfindən çağırılır.
-- 10.10.20.15 üzərində Postgres-ə qoşulur və:
--   1) jamal user-i yaranır (yoxdursa)
--   2) Pgsql DB yaranır (yoxdursa, owner = jamal)
--   3) att-project-data.sql backup faylı həmin DB-yə import olunur.

DO $$
BEGIN
  IF NOT EXISTS (SELECT FROM pg_roles WHERE rolname = 'jamal') THEN
CREATE ROLE jamal LOGIN PASSWORD 'Rt)368pX6@1t{uy}';
END IF;
END$$;

DO $$
BEGIN
  IF NOT EXISTS (SELECT FROM pg_database WHERE datname = 'Pgsql') THEN
    CREATE DATABASE "Pgsql" OWNER jamal;
END IF;
END$$;

\c Pgsql

\i /init/att-project-data.sql
