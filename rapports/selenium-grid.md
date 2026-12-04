# Rapport — Selenium, JUnit et Selenium Grid

## Rôle

Selenium automatise un vrai navigateur pour vérifier les parcours de Moment Jeux :
connexion, inscription, recherche, catalogue, fiches de jeu, avis, modération et
pied de page. Les tests observent les pages et les comportements ; ils ne se
limitent pas au statut HTTP.

JUnit organise et exécute les tests. Selenium Grid permet de créer les sessions
de navigateur sur des nœuds Docker plutôt que sur la machine qui lance Maven.

## Implémentation

La dépendance `selenium-java` est déclarée dans [`pom.xml`](../pom.xml) avec la
version gérée par Spring Boot. Les tests personnels sont dans
[`selenium/tests`](../src/test/java/fr/kevin/moment_jeux/selenium/tests) et les
objets représentant les pages dans
[`selenium/pages`](../src/test/java/fr/kevin/moment_jeux/selenium/pages).
Ces *Page Objects* regroupent les sélecteurs et actions, ce qui évite de les
répéter dans chaque scénario.

[`BaseTest`](../src/test/java/fr/kevin/moment_jeux/selenium/tests/BaseTest.java)
démarre Spring avec le profil `test`, crée un navigateur local ou distant et
ferme la session après le test. En cas d'échec, il tente d'ajouter une capture
d'écran aux résultats Allure. Les tests utilisent la base `db_momentjeux_test` ;
les opérations de nettoyage vérifient qu'elles ciblent bien cette base.

[`grid.yaml`](../grid.yaml) définit un hub et trois nœuds : Chrome, Firefox et
Edge, tous en image Selenium `4.54.0-20261124`. Chaque nœud accepte quatre
sessions. Le hub est accessible localement sur `127.0.0.1:4444`. La suite est
configurée pour quatre threads JUnit dans
[`junit-platform.properties`](../src/test/resources/junit-platform.properties).
Des verrous JUnit protègent notamment les données de catalogue et d'avis quand
des tests parallèles les lisent ou les modifient.

## Exécution

La commande existante suivante démarre les services nécessaires, recrée la base
de test et exécute les tests personnels :

```bash
HEADLESS=true BROWSER=chrome make test
```

Remplacer `chrome` par `firefox` ou `edge` pour une exécution Grid locale.
`make test` utilise `./mvnw` sur l'hôte : il faut donc un JDK 25 accessible
localement en plus de Docker. La cible `db-test` qu'elle appelle **supprime et
recrée** la base `db_momentjeux_test` avant d'y importer le jeu de données.

En CI, les jobs Grid utilisent Chrome et Firefox. Edge est configuré dans la
Grid, mais ne figure pas dans la matrice GitHub Actions actuelle. Le job
Selenium principal utilise Chrome local sur le runner GitHub.

## Résultats et limites

JUnit signale les réussites, échecs et éventuels tests ignorés. Les annotations
et étapes alimentent Allure ; les fichiers bruts sont dans
`target/allure-results`. Une capture est tentée en cas d'échec, mais sa
publication dans le rapport public dépend du filtrage décrit dans
[Allure](allure.md).

Ces tests vérifient les parcours automatisés choisis. Leur réussite ne garantit
pas le comportement de tous les navigateurs ni de tous les usages. Les temps
obtenus avec une Grid locale ne représentent pas nécessairement ceux d'un
environnement de production.
