# Rapport — Docker Compose

## Rôle

Docker Compose décrit les services utilisés pour les tests. Les images et leurs
versions sont définies dans les fichiers du projet, afin de retrouver un
environnement comparable sans installer ces services globalement.

## Services du projet

[`compose.yaml`](../compose.yaml) définit MariaDB `13.0.2` et phpMyAdmin
`5.2.3`. MariaDB utilise le répertoire local `.docker/mariadb` pour ses données
et importe le dump SQL lors de l'initialisation. Les ports de la base et de
phpMyAdmin sont liés à `127.0.0.1`, respectivement `3307` et `8100`.

[`grid.yaml`](../grid.yaml) définit le hub Selenium et ses nœuds Chrome,
Firefox et Edge. Le hub expose son port sur `127.0.0.1:4444`. Les détails de
l'exécution navigateur sont dans [Selenium et Grid](selenium-grid.md).

[`gatling-compose.yaml`](../gatling-compose.yaml) définit un environnement
séparé pour Gatling : base MariaDB temporaire en `tmpfs`, application et
conteneur Maven/Gatling. Les conteneurs Java utilisent l'image
`maven:3.9.16-eclipse-temurin-25` et l'identité utilisateur transmise par le
`Makefile`. La commande PITest réutilise cette image Maven et le cache local
`.docker/gatling-m2`, sans démarrer ses dépendances.

## Commandes existantes

```bash
make up            # MariaDB et phpMyAdmin
make grid-up       # hub et navigateurs Selenium
make gatling       # environnement dédié et simulation HTTP
make gatling-down  # arrêt de l'environnement Gatling
make pitest        # tests unitaires et analyse de mutations
make ps            # état des services Compose principaux
```

`make grid-down` arrête les conteneurs de la Grid. `make down` arrête ceux du
fichier Compose principal. La cible `make test` démarre des services, recrée
la base `db_momentjeux_test` et lance Maven sur l'hôte ; elle ne place donc pas
actuellement toute la suite Selenium dans un conteneur Java.

La cible `make reset` supprime les données locales MariaDB et utilise
`docker compose down -v`. Elle n'est pas nécessaire pour les commandes ci-dessus
et ne doit être utilisée qu'en connaissance de son effet sur les données.

## Limites

Les performances relevées dépendent des ressources de la machine hôte. Les
conteneurs Gatling sont isolés de la base habituelle ; la base temporaire est
perdue à l'arrêt de son conteneur. Le cache Maven et les rapports restent sur le
disque du projet pour être réutilisés ou consultés.
