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

db:
	$(DC) exec -T mariadb mariadb -uroot -proot --init-command="SET FOREIGN_KEY_CHECKS=0" db_momentjeux < db_moment-jeux.sql

reset:
	$(DC) down -v
	rm -rf $(DATA_DIR)
	$(MAKE) up

db-test:
	$(DC) exec -T mariadb mariadb -uroot -proot -e "DROP DATABASE IF EXISTS db_momentjeux_test; CREATE DATABASE db_momentjeux_test"
	$(DC) exec -T mariadb mariadb -uroot -proot --init-command="SET FOREIGN_KEY_CHECKS=0" db_momentjeux_test < db_moment-jeux.sql

test:
	$(DC) run --rm selenium-tests

.PHONY: allure-report allure-serve
allure-report:
	./mvnw allure:report

allure-serve:
	./mvnw allure:serve -Dallure.serve.host=127.0.0.1 -Dallure.serve.port=5050
