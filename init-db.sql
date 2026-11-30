CREATE DATABASE "pantry-backend";

CREATE USER myapp WITH ENCRYPTED PASSWORD 'supersekret';

GRANT ALL PRIVILEGES ON DATABASE "pantry-backend" TO myapp;

-- PostgreSQL 15+: zwykły użytkownik nie może już tworzyć tabel w schemacie public,
-- więc baza aplikacji należy do myapp (wtedy ma też pełne prawa do public).
ALTER DATABASE "pantry-backend" OWNER TO myapp;

-- pytest (pytest-django) tworzy na czas testów osobną bazę test_pantry-backend.
ALTER USER myapp CREATEDB;
