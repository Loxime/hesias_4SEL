# Rapport — Allure

## Rôle

Allure rassemble les résultats de tests dans une interface navigable. Pour chaque
test, le rapport présente son statut, ses étapes et, lorsque disponibles, des
pièces jointes ou des informations d'environnement. Dans ce projet, il réunit
également des synthèses de Gatling et de PITest.

## Implémentation

[`pom.xml`](../pom.xml) déclare l'intégration `allure-junit5` version `2.35.6`
pour les tests et le plugin Maven `allure-maven` version `3.1.0`, configuré pour
générer Allure `2.46.1`. Les annotations JUnit/Allure et les appels `Allure.step`
décrivent les parcours. `BaseTest` tente de joindre une capture du navigateur
lorsqu'un test échoue.

Les résultats bruts sont écrits dans `target/allure-results`. Le navigateur, sa
version et l'utilisation éventuelle d'une Grid sont enregistrés dans
`environment.properties`. Ces métadonnées décrivent la dernière écriture dans
ce fichier partagé pendant l'exécution ; elles ne constituent pas une mesure
individuelle par test.

Le [workflow GitHub Actions](../.github/workflows/tests-selenium.yml) prépare un
jeu de résultats destiné au rapport public : il retire ou filtre notamment les
paramètres, les liens et les diagnostics issus des résultats Selenium. Les
captures ne sont conservées que si leur empreinte figure dans la variable
`ALLURE_PUBLIC_SCREENSHOT_SHA256` et si leur format est reconnu. Les synthèses
Gatling et PITest sont produites séparément à partir de mesures, puis ajoutées à
ce jeu de résultats.

## Consultation

Le rapport publié depuis `main` est accessible sur
[GitHub Pages](https://loxime.github.io/hesias_4SEL/). Dans **Suites**, la suite
« Performance » contient la synthèse Gatling et « Tests de mutation » celle de
PITest. L'audit axe-core apparaît parmi les tests Selenium, avec une étape par
page auditée et un lien vers son rapport HTML Java distinct.

La CI conserve aussi le rapport dans l'artefact `allure-report`, y compris pour
une exécution manuelle sur une autre branche. Les rapports complets des outils
restent dans leurs propres artefacts `gatling-report` et `pitest-report`.
Le rapport axe-core Java est conservé dans `axe-core-java-report` et publié sur
`main` sous `axe-core-report/index.html` à côté d'Allure.

Pour générer un rapport local à partir de résultats existants, le plugin du
projet peut être invoqué avec `./mvnw allure:report` ; la cible existante
`make ar` lance `allure:serve`. Ces deux commandes utilisent Maven/Java sur
l'hôte dans la configuration actuelle.

## Historique et limites

Sur `main`, la CI récupère l'historique du rapport précédent depuis `gh-pages`,
génère le nouveau rapport puis l'archive et le déploie sur GitHub Pages.
Les autres branches ne publient pas sur Pages.

Allure présente les résultats produits : il ne remplace ni les rapports
complets de performance et de mutation ni une vérification manuelle de
l'accessibilité. Le filtrage public peut retirer des pièces jointes et des
détails disponibles dans les résultats locaux.
