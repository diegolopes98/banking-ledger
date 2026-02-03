.PHONY: help setup-env setup-env-container compose-up-deps compose-up-full compose-down-deps compose-down-full migrate run build test clean

# Container runtime (docker, podman, nerdctl, etc)
# Override with: CONTAINER_RUNTIME=<container_command> make <target>
# Or set environment variable: export CONTAINER_RUNTIME=<container_command>
# Example: CONTAINER_RUNTIME=podman make compose-full
CONTAINER_RUNTIME ?= docker

help:
	@echo "Available targets:"
	@echo "  setup-env            - Copy .env.sample to .env"
	@echo "  setup-env-container  - Copy .env.container.sample to .env.container"
	@echo "  compose-up-deps      - Start compose without ledger app (postgresql + otel-lgtm)"
	@echo "  compose-up-full      - Start compose with ledger app"
	@echo "  compose-down-deps    - Stop compose without ledger app (postgresql + otel-lgtm)"
	@echo "  compose-down-full    - Stop compose with ledger app"
	@echo "  migrate			  - Migrate database schema"
	@echo "  run                  - Run the application locally with Gradle"
	@echo "  build                - Build the application"
	@echo "  test                 - Run tests with coverage"
	@echo "  clean                - Stop containers and clean build artifacts"
	@echo ""
	@echo "Container runtime: $(CONTAINER_RUNTIME)"

setup-env:
	@echo "Setting up .env file..."
	@cp -n .env.sample .env || echo ".env already exists"

setup-env-container:
	@echo "Setting up .env.container file..."
	@cp -n .env.container.sample .env.container || echo ".env.container already exists"

compose-up-deps: setup-env
	@echo "Starting postgresql and otel-lgtm containers..."
	@$(CONTAINER_RUNTIME) compose up -d postgresql otel-lgtm

compose-up-full: setup-env-container
	@echo "Starting all containers..."
	@$(CONTAINER_RUNTIME) compose up -d

compose-down-deps:
	@echo "Stopping postgresql and otel-lgtm containers..."
	@$(CONTAINER_RUNTIME) compose down postgresql otel-lgtm

compose-down-full:
	@echo "Stopping all containers..."
	@$(CONTAINER_RUNTIME) compose down

migrate: compose-up-deps
	@echo "Migrating database schema..."
	@sleep 5
	@./gradlew :infrastructure:flywayMigrate

run: compose-up-deps
	@echo "Running application locally..."
	@./gradlew :infrastructure:bootRun

build:
	@echo "Building application..."
	@./gradlew :infrastructure:build

test:
	@echo "Running tests with coverage..."
	@./gradlew clean test

clean:
	@echo "Cleaning build artifacts..."
	@./gradlew clean
