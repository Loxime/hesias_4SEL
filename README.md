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
| Local, 1 thread | 4 min 20|
| Local, 2 threads | 2 min 12|
| Local, 4 threads | Non mesurée |
| Local, 6 threads | Non mesurée |
| Grid Chrome, 4 threads | 1 min 52 s (Maven `clean test`, conteneur Java 25) |
| Grid Firefox, 4 threads | 3 min 55 s (Maven `clean test`, conteneur Java 25) |
| CI local / Grid Chrome / Grid Firefox | 5m 37s|

Après correction, trois exécutions consécutives sur la Grid Chrome à quatre
threads ont réussi (61 tests chacune), avec réinitialisation de la base de test
avant chaque exécution : 1 min 55 s, 1 min 41 s et 1 min 40 s.

Les mesures et la comparaison des gains restent à relever sur une même machine,
avec la base de test remise à zéro avant chaque exécution ; les durées CI doivent
être lues dans GitHub Actions après publication.

## Tests de charge avec Gatling

Gatling mesure des échanges HTTP : il simule des utilisateurs sans ouvrir de
navigateur. La simulation Java se trouve dans `gatling/src/test/java` et ses
dépendances sont isolées dans `gatling/pom.xml`.

Prérequis : Docker Compose et `make`. Aucun Java ni Maven local n'est requis.

```bash
make gatling
```

Cette commande démarre une application et une base MariaDB dédiées, attend que
l'application réponde, puis lance la simulation dans un troisième conteneur.
Le premier lancement télécharge les images et les dépendances Maven. La base
temporaire est initialisée avec `db_moment-jeux.sql` ; elle est supprimée lorsque
son conteneur est arrêté. Les services n'ouvrent aucun port sur l'hôte.

La simulation vérifie pour chaque utilisateur l'inscription, la protection du
catalogue, une connexion invalide, puis une connexion valide avec extraction du
jeton CSRF et le compte de test `jacklynhyde`. Elle parcourt le catalogue, les
résultats de recherche et l'absence de résultat, un filtre, un tri, la deuxième
page et une fiche de jeu. Chaque utilisateur possède sa propre session HTTP.
Une requête en échec fait échouer la simulation. Le 95e percentile
des temps de réponse doit aussi rester inférieur ou égal à 5 000 ms par défaut :
c'est un seuil de démonstration, à adapter après mesure dans un environnement
représentatif.

Par défaut, 5 utilisateurs démarrent progressivement sur 10 secondes. Pour
essayer une autre charge, utiliser des entiers strictement positifs :

```bash
GATLING_USERS=20 GATLING_RAMP_SECONDS=30 make gatling
```

Le seuil p95 peut être adapté avec `GATLING_MAX_P95_MS=3000 make gatling`.

Le rapport HTML est créé dans un sous-dossier horodaté de `gatling/target/gatling/` :
ouvrir son fichier `index.html`. Il présente notamment le nombre de requêtes,
les échecs, les temps de réponse et les percentiles. Les pauses du parcours
représentent une courte réflexion de l'utilisateur ; elles ne sont pas incluses
dans les temps de réponse HTTP. Une exécution réussie vérifie le parcours mais ne
démontre pas une capacité de production : comparer les mesures dans des
conditions identiques avant de définir des seuils de performance.

Pour arrêter les services dédiés après les essais :

```bash
make gatling-down
```

Le cache Maven reste dans `.docker/gatling-m2` et les rapports restent dans
`gatling/target/gatling/` pour les exécutions suivantes. La commande d'arrêt ne
modifie ni la base ni les conteneurs utilisés par Selenium.

En CI, le job Gatling exécute la charge par défaut et conserve le rapport HTML
complet dans l'artefact GitHub Actions `gatling-report`. Le rapport Allure
présente le résultat du job dans la suite « Performance », avec un lien vers
l'exécution CI et ses artefacts. Dans ses étapes, le résultat distingue le
nombre de requêtes, les erreurs, le débit et les temps de réponse. Les étapes
des erreurs et du p95 indiquent si les seuils sont respectés ; sa durée comprend le démarrage
des services et ne correspond donc pas à la seule durée de simulation. La
publication Allure sur GitHub Pages reste
réservée à la branche `main` ; sur les autres branches, le rapport Gatling est
accessible depuis les artefacts de l'exécution, ainsi que le rapport Allure
dans l'artefact `allure-report`.

## Accessibilité avec axe-core

Le test Selenium `AccessibilityTest` audite l'inscription, la connexion et son
message d'erreur, l'accueil authentifié, le catalogue, un filtre, une fiche de
jeu et le formulaire d'avis ouvert avec la bibliothèque officielle axe-core. Chaque
étape Allure indique le nombre de règles réussies, de violations et de règles
nécessitant une vérification manuelle. Chaque violation détaille sa règle, sa
gravité et le nombre d'éléments concernés. Aucun HTML de
page ni contenu de formulaire n'est publié dans le rapport public.

Le test échoue si axe-core détecte une violation. Le rapport est néanmoins
généré et publié. Un audit automatisé ne remplace pas les vérifications
manuelles de l'accessibilité.

L'audit génère également un rapport HTML distinct dans
`target/axe-core-report/index.html`, y compris si des violations sont détectées.
Il présente les règles par page sans inclure le HTML des pages, les sélecteurs
des éléments ou les données saisies. En CI, il est conservé dans l'artefact
`axe-core-java-report`. Sur `main`, il est publié à côté d'Allure sous
`axe-core-report/index.html` et accessible depuis le test d'accessibilité dans
Allure. Si le parcours s'arrête avant la fin, le rapport indique les états
effectivement audités et signale qu'il est incomplet.

## Tests de mutation avec PITest

PITest modifie temporairement des instructions en mémoire, puis relance les
tests qui couvrent ces instructions. Un mutant « tué » a été détecté par un
test ; un mutant « survivant » ne l'a pas été. Un mutant « sans couverture »
se trouve sur une partie du code non exécutée par les tests sélectionnés.

```bash
make pitest
```

La commande utilise le conteneur Maven Java 25 et le cache Maven partagé avec
Gatling. Elle lance d'abord les tests unitaires, puis l'analyse PITest. Le
rapport détaillé se trouve dans `target/pit-reports/index.html`. Le périmètre
initial est limité aux classes `Slugger` et `JspUtils` et à leurs tests
unitaires ; le score ne représente donc pas l'ensemble du projet. Les tests
Selenium ne sont pas rejoués pour chaque mutant.

En CI, l'artefact `pitest-report` conserve le rapport complet. La suite « Tests
de mutation » d'Allure indique les nombres de mutants tués, survivants, sans
couverture et en dépassement de délai, ainsi que les erreurs d'analyse. Aucun
seuil de score n'est fixé pour cette première mesure : les résultats servent à
identifier les tests à renforcer avant de définir un objectif adapté. Une
exécution échoue si les tests unitaires ou l'analyse PITest échouent.
