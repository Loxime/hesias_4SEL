export HOST_UID := $(shell id -u)
export HOST_GID := $(shell id -g)

DC       = docker compose
DATA_DIR = .docker/mariadb

$(DATA_DIR):
	mkdir -p $(DATA_DIR)

build: $(DATA_DIR)
	$(DC) pull
	$(DC) build

up: $(DATA_DIR)
	$(DC) up -d --wait

start: build up db

down:
	$(DC) down

stop:
	$(DC) stop

restart: down up

ps:
	$(DC) ps

logs:
	$(DC) logs -f

grid-up:
	$(DC) -f grid.yaml up -d

grid-down:
	$(DC) -f grid.yaml down

db:
	$(DC) exec -T mariadb mariadb -uroot -proot --init-command="SET FOREIGN_KEY_CHECKS=0" db_momentjeux < db_moment-jeux.sql

reset:
	$(DC) down -v
	rm -rf $(DATA_DIR)
	$(MAKE) up

db-test:
	$(DC) exec -T mariadb mariadb -uroot -proot -e "DROP DATABASE IF EXISTS db_momentjeux_test; CREATE DATABASE db_momentjeux_test"
	$(DC) exec -T mariadb mariadb -uroot -proot --init-command="SET FOREIGN_KEY_CHECKS=0" db_momentjeux_test < db_moment-jeux.sql

BROWSER ?= chrome
export BROWSER

.PHONY: test
test: up grid-up
	$(MAKE) db-test
	GRID_URL=http://localhost:4444 BASE_URL=http://host.docker.internal:8082 HEADLESS=true ./mvnw -B -ntp clean test '-Dtest=fr.kevin.moment_jeux.selenium.tests.*Test'

ar:
	JAVA_TOOL_OPTIONS="-Djava.net.preferIPv4Stack=true" ./mvnw allure:serve

GATLING_DC = docker compose -p momentjeux-gatling -f gatling-compose.yaml

.PHONY: gatling gatling-down
gatling:
	mkdir -p .docker/gatling-m2
	$(GATLING_DC) up -d --wait --wait-timeout 600 app
	$(GATLING_DC) run --rm --no-deps gatling

gatling-down:
	$(GATLING_DC) down

.PHONY: pitest
pitest:
	mkdir -p .docker/gatling-m2
	$(GATLING_DC) run --rm --no-deps -w /workspace gatling mvn -B -ntp -Dmaven.repo.local=/workspace/.docker/gatling-m2 '-Dtest=fr.kevin.moment_jeux.unit.*Test' test org.pitest:pitest-maven:mutationCoverage
