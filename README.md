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

   Ça lance MariaDB (port local 3307) et phpMyAdmin (http://localhost:8100). Au premier démarrage, le fichier `db_moment-jeux.sql` est importé automatiquement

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

### Jour 4 : parallélisme et Selenium Grid

JUnit exécute les méthodes et les classes sur quatre threads par défaut. Chaque
méthode reçoit sa propre instance de test et son navigateur ; Spring partage le
contexte applicatif. Les verrous de ressources protègent les listes et comptes
partagés pendant les modifications. Les tests utilisent des UUID et nettoient
leurs propres données.
Pour une mesure avec un autre nombre de threads, passer à Maven les propriétés
`-Djunit.jupiter.execution.parallel.config.fixed.parallelism=N` et
`-Djunit.jupiter.execution.parallel.config.fixed.max-pool-size=N`. Pour la
référence séquentielle, utiliser `-Djunit.jupiter.execution.parallel.enabled=false`.

Lors de la première exécution Grid, `testRefuseReview` échouait en réappliquant
un filtre déjà actif : l'URL attendue ne correspondait plus à l'URL affichée.
Le scénario revient maintenant à l'accueil avant de filtrer à nouveau. Une
exécution ultérieure a subi des délais d'attente de sessions WebDriver ; elle
ne constitue pas une mesure de stabilité.
Sur Firefox, deux tests du pied de page lisaient le nouvel onglet avant que sa
navigation soit terminée. Le Page Object attend désormais l'URL de destination.
Une relance Chrome a aussi révélé une lecture trop précoce de l'URL après un
échec de connexion ; le Page Object attend maintenant la redirection d'erreur.

La Grid fonctionne indépendamment de la base :

```bash
make up
make db-test
make grid-up
GRID_URL=http://localhost:4444 BASE_URL=http://host.docker.internal:8082 BROWSER=chrome HEADLESS=true \
  ./mvnw -B -ntp '-Dtest=fr.kevin.moment_jeux.selenium.tests.*Test' test
make grid-down
```

La console de la Grid est accessible sur http://localhost:4444. Remplacer
`chrome` par `firefox` pour l'autre navigateur. Sans `GRID_URL`, le navigateur
est lancé localement. `BASE_URL` vaut par défaut `http://localhost:8082`.
Le fichier `environment.properties` du rapport Allure indique automatiquement
le navigateur, sa version et la Grid utilisée.

Chaque nœud offre quatre sessions. Si elles sont toutes occupées, la Grid place
les demandes supplémentaires en file d'attente jusqu'à la libération d'une
session. Augmenter les places d'un nœud consomme davantage de ressources sur le
même conteneur ; ajouter des nœuds permet aussi de répartir cette charge.

| Exécution | Durée |
|-----------|-------|
| Local, 1 thread | Non mesurée |
| Local, 2 threads | Non mesurée |
| Local, 4 threads | Non mesurée |
| Local, 6 threads | Non mesurée |
| Grid Chrome, 4 threads | 1 min 52 s (Maven `clean test`, conteneur Java 25) |
| Grid Firefox, 4 threads | 3 min 55 s (Maven `clean test`, conteneur Java 25) |
| CI local / Grid Chrome / Grid Firefox | Non mesurée |

Après correction, trois exécutions consécutives sur la Grid Chrome à quatre
threads ont réussi (61 tests chacune), avec réinitialisation de la base de test
avant chaque exécution : 1 min 55 s, 1 min 41 s et 1 min 40 s.

Les mesures et la comparaison des gains restent à relever sur une même machine,
avec la base de test remise à zéro avant chaque exécution ; les durées CI doivent
être lues dans GitHub Actions après publication.
