CREATE DATABASE "pantry-backend";

CREATE USER myapp WITH ENCRYPTED PASSWORD 'supersekret';

GRANT ALL PRIVILEGES ON DATABASE "pantry-backend" TO myapp;
