# Rapport — axe-core

## Rôle

axe-core analyse automatiquement une page Web afin de détecter certaines
violations d'accessibilité. Intégré à Selenium, il examine la page affichée par
le navigateur, y compris les états accessibles après une interaction.

## Implémentation

La dépendance officielle `com.deque.html.axe-core:selenium` version `4.12.0` est
déclarée en portée `test` dans [`pom.xml`](../pom.xml). Le test
[`AccessibilityTest`](../src/test/java/fr/kevin/moment_jeux/selenium/tests/AccessibilityTest.java)
utilise `AxeBuilder` sur la session Selenium existante.

Le parcours audite huit états :

1. formulaire d'inscription ;
2. formulaire de connexion ;
3. message après une connexion invalide ;
4. accueil authentifié ;
5. catalogue ;
6. catalogue filtré par genre ;
7. fiche d'un jeu ;
8. formulaire d'avis ouvert.

Chaque audit est une étape Allure qui indique les règles réussies, les
violations et les règles nécessitant un examen manuel. Pour chaque violation,
le rapport indique l'identifiant de la règle, son impact et le nombre d'éléments
concernés. Le test accumule les violations des différents états puis échoue si
la liste n'est pas vide. Une erreur pendant l'analyse marque l'étape comme
interrompue.

Les corrections apportées à l'interface comprennent notamment la langue du
document, une zone principale, des noms accessibles pour les liens de tri, un
ordre de tabulation naturel et des ajustements de contraste et de soulignement.

## Exécution et résultats

`AccessibilityTest` fait partie de la suite personnelle lancée par
`HEADLESS=true make test` et des jobs Selenium de la CI. Voir les prérequis et
l'effet de réinitialisation de la base dans [Selenium et Grid](selenium-grid.md).

Dans Allure, ouvrir le test « Auditer les parcours publics et le catalogue avec
axe-core » puis développer les étapes « Audit axe-core ». Les résultats
automatiques de l'audit sont visibles page par page. Les détails et captures
publiés restent soumis au filtrage du rapport public.

Un rapport HTML distinct est créé dans `target/axe-core-report/index.html`.
Il présente les règles en violation et les vérifications manuelles pour chaque
état réellement audité, y compris si le test échoue. Il indique si le parcours
est incomplet et ne contient ni HTML de page, ni sélecteurs, ni valeurs saisies.
En CI, ce rapport est archivé dans `axe-core-java-report`. Sur `main`, il est
publié à l'adresse [axe-core-report/index.html](https://loxime.github.io/hesias_4SEL/axe-core-report/index.html)
et lié depuis le test d'accessibilité d'Allure.

## Limites

Une absence de violation détectée n'est pas une certification de conformité.
Certaines règles sont signalées comme nécessitant une vérification manuelle ;
elles demandent une évaluation humaine. L'audit porte uniquement sur les huit
états atteints par le scénario, avec les données et le navigateur de
l'exécution.
