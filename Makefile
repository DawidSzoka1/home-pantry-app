EMULATOR_PATH := $(HOME)/Android/Sdk/emulator/emulator
AVD_NAME := Pixel_9
SHELL := /usr/bin/zsh
BACKEND_DIR := backend
VENV := .venv/bin/activate

.PHONY: help run-all stop-all update-db reset-db seed \
        install install-dev lint format check test test-cov \
        shell logs pre-commit clean

# ============ HELP ============
help:
	@echo "Available commands:"
	@echo ""
	@echo "  Setup:"
	@echo "    install        - Install production dependencies"
	@echo "    install-dev    - Install dev dependencies (pytest, ruff, etc.)"
	@echo "    pre-commit     - Install pre-commit hooks"
	@echo ""
	@echo "  Run:"
	@echo "    run-all        - Start docker, django server, and emulator"
	@echo "    run-backend    - Start only docker and django server"
	@echo "    stop-all       - Stop all services"
	@echo ""
	@echo "  Database:"
	@echo "    update-db      - Run makemigrations and migrate"
	@echo "    reset-db       - Drop and recreate database"
	@echo "    seed           - Populate database with test data"
	@echo ""
	@echo "  Code Quality:"
	@echo "    lint           - Run ruff linter"
	@echo "    format         - Format code with ruff"
	@echo "    check          - Run all checks (lint + format check)"
	@echo "    mypy           - Run type checking"
	@echo ""
	@echo "  Testing:"
	@echo "    test           - Run pytest"
	@echo "    test-cov       - Run pytest with coverage"
	@echo "    test-fast      - Run pytest without slow tests"
	@echo ""
	@echo "  Utils:"
	@echo "    shell          - Open Django shell"
	@echo "    logs           - Show docker logs"
	@echo "    clean          - Remove __pycache__ and .pyc files"

# ============ SETUP ============
install:
	cd $(BACKEND_DIR) && source $(VENV) && pip install -e .

install-dev:
	cd $(BACKEND_DIR) && source $(VENV) && pip install -e ".[dev]"

pre-commit:
	cd $(BACKEND_DIR) && source $(VENV) && pre-commit install && pre-commit install --hook-type commit-msg

# ============ RUN ============
run-all:
	@echo "Uruchamiam dockera z baza i keycloakiem"
	sudo docker-compose --env-file=dev-docker.env up -d
	@echo "Uruchamiam serwer django"
	cd $(BACKEND_DIR) && source $(VENV) && python manage.py runserver 0.0.0.0:8000 & echo $$! > .django.pid
	@echo "Uruchamiam emulator androida..."
	$(EMULATOR_PATH) -avd $(AVD_NAME) -verbose -no-snapshot > /dev/null 2>&1 & echo $$! > .emulator.pid

run-backend:
	@echo "Uruchamiam dockera z baza i keycloakiem"
	sudo docker-compose --env-file=dev-docker.env up -d
	@echo "Uruchamiam serwer django"
	cd $(BACKEND_DIR) && source $(VENV) && python manage.py runserver 0.0.0.0:8000 & echo $$! > .django.pid

stop-all:
	sudo docker-compose down
	chmod 777 kill-django.sh && ./kill-django.sh
	chmod 777 kill-emulator.sh && ./kill-emulator.sh

# ============ DATABASE ============
update-db:
	cd $(BACKEND_DIR) && source $(VENV) && python manage.py makemigrations && python manage.py migrate

reset-db:
	sudo docker exec pantry-postgres psql -U postgres -c "SELECT pg_terminate_backend(pid) FROM pg_stat_activity WHERE datname='pantry-backend' and pid <> pg_backend_pid();" || true
	sudo docker exec pantry-postgres psql -U postgres -c "DROP DATABASE IF EXISTS \"pantry-backend\";"
	sudo docker exec pantry-postgres psql -U postgres -c "CREATE DATABASE \"pantry-backend\";"
	sudo docker exec pantry-postgres psql -U postgres -c "CREATE USER myapp WITH ENCRYPTED PASSWORD 'supersekret';" || true
	sudo docker exec pantry-postgres psql -U postgres -c "GRANT ALL PRIVILEGES ON DATABASE \"pantry-backend\" TO myapp;"
	sudo docker exec pantry-postgres psql -U postgres -d "pantry-backend" -c "ALTER SCHEMA public OWNER TO myapp; GRANT ALL ON SCHEMA public TO myapp;"
	@$(MAKE) update-db

seed:
	cd $(BACKEND_DIR) && source $(VENV) && python manage.py seed

# ============ CODE QUALITY ============
lint:
	cd $(BACKEND_DIR) && source $(VENV) && ruff check .

format:
	cd $(BACKEND_DIR) && source $(VENV) && ruff check --fix . && ruff format .

check:
	cd $(BACKEND_DIR) && source $(VENV) && ruff check . && ruff format --check .

mypy:
	cd $(BACKEND_DIR) && source $(VENV) && mypy .

# ============ TESTING ============
test:
	cd $(BACKEND_DIR) && source $(VENV) && pytest

test-cov:
	cd $(BACKEND_DIR) && source $(VENV) && pytest --cov=. --cov-report=term-missing --cov-report=html

test-fast:
	cd $(BACKEND_DIR) && source $(VENV) && pytest -m "not slow"

# ============ UTILS ============
shell:
	cd $(BACKEND_DIR) && source $(VENV) && python manage.py shell

logs:
	sudo docker-compose --env-file=dev-docker.env logs -f

clean:
	find . -type d -name "__pycache__" -exec rm -rf {} + 2>/dev/null || true
	find . -type f -name "*.pyc" -delete 2>/dev/null || true
	find . -type f -name "*.pyo" -delete 2>/dev/null || true
	find . -type d -name ".pytest_cache" -exec rm -rf {} + 2>/dev/null || true
	find . -type d -name ".ruff_cache" -exec rm -rf {} + 2>/dev/null || true
	find . -type d -name "htmlcov" -exec rm -rf {} + 2>/dev/null || true
