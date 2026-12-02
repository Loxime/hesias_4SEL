# Moment Jeux

Moment jeux est l'application qui servira pour la rédaction des tests Selenium durant cette semaine.

Site communautaire autour des jeux vidéo : les joueurs consultent un catalogue de jeux et publient des avis, les modérateurs ajoutent des jeux et valident les avis.

Stack : Java 25, Spring Boot 4 (Spring MVC, Spring Data JPA, Spring Security), vues en JSP, base MariaDB.

## Fonctionnalités

- inscription et connexion (toutes les pages demandent d'être connecté, sauf login et inscription)
- liste des jeux avec recherche, filtres, tri et pagination
- fiche d'un jeu et publication d'un avis (note + commentaire)
- page profil d'un joueur avec ses avis
- côté modérateur : ajout d'un jeu, upload de son image, modération des avis, export Excel des avis

## Entités

Les utilisateurs sont stockés dans une seule table `user`, la colonne `type` fait la différence entre les deux rôles :

- **User** (abstraite) : pseudo, email, mot de passe, uuid
  - **Gamer** : date de naissance, écrit des avis
  - **Moderator** : numéro de téléphone, ajoute des jeux et modère les avis

- **Game** : nom, description, date de sortie, image. Un jeu a un genre, une classification, un modèle économique, un éditeur et le modérateur qui l'a ajouté. Il est disponible sur une ou plusieurs plateformes
- **Review** : note, commentaire, date de création. Un avis est écrit par un Gamer sur un Game. Tant que `moderatedAt` est vide, il n'est pas encore validé

Tables de référence (un nom + un slug) :

- **Genre** : RPG, FPS, etc.
- **Platform** : PC, PS5, Switch… (relation many-to-many avec Game)
- **Publisher** : l'éditeur
- **Classification** : la classification PEGI
- **BusinessModel** : Free-to-Play, Pay-to-Play…

```
Gamer 1 ── n Review n ── 1 Game n ── n Platform
                            │
                            ├── n..1 Genre
                            ├── n..1 Classification
                            ├── n..1 BusinessModel
                            ├── n..1 Publisher
                            └── n..1 Moderator
```

## Lancer le projet

Prérequis : Java 25, Docker et `make`

1. Démarrer la base :

   ```bash
   make start
   ```

   Ça lance MariaDB (port 3306) et phpMyAdmin (http://localhost:8080). Au premier démarrage, le fichier `db_moment-jeux.sql` est importé automatiquement

2. Lancer l'application :

   ```bash
   ./mvnw spring-boot:run
   ```

   Elle est accessible sur http://localhost:8081

3. Avec la migration des tests lancés via SpringBoot (profil de test), il faut lancer les tests via la commande maven (compatibilité entre windows et wsl)

```bash
./mvnw test 
```



### Comptes de test

Tous les comptes du jeu de données ont le même mot de passe : `123`.

Voici deux comptes :

| Rôle       | Pseudo        |
|------------|---------------|
| Modérateur | `admin`       |
| Joueur     | `jacklynhyde` |

### Commandes utiles

Pour lancer la suite Selenium personnelle sous WSL2, sélectionne un JDK 25 avec
`JAVA_HOME` et lance `make test`. La commande démarre MariaDB, recrée
`db_momentjeux_test` puis lance les tests. Spring démarre l’application sur le
port 8082 avec le profil `test`.

Chrome s’ouvre par défaut. Utilise `HEADLESS=true make test` pour lancer les
mêmes scénarios sans fenêtre. Si Chrome ou ChromeDriver se trouvent hors des
emplacements détectés par Selenium, indique le binaire avec
`SELENIUM_CHROME_BINARY` et le pilote avec la propriété Java
`webdriver.chrome.driver`.

`make allure-report` génère le rapport statique après les tests. Le rapport
public est consultable sur GitHub Pages.

| Commande       | Rôle                                                  |
|----------------|-------------------------------------------------------|
| `make up`      | démarre les conteneurs                                |
| `make down`    | arrête et supprime les conteneurs                     |
| `make logs`    | affiche les logs                                      |
| `make db`      | réimporte le dump SQL dans la base existante          |
| `make reset`   | supprime les données et repart d'une base propre      |
