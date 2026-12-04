# Rapport — GitHub Actions et publication

## Rôle

GitHub Actions exécute automatiquement les vérifications et conserve leurs
rapports. Le workflow du projet est défini dans
[`.github/workflows/tests-selenium.yml`](../.github/workflows/tests-selenium.yml).

## Déclenchement et jobs

Le workflow démarre sur un push de `main` ou par lancement manuel
`workflow_dispatch`. Un push sur `maxime-falchero` seul ne le déclenche donc pas
automatiquement.

| Job | Fonction |
| --- | --- |
| `pitest` | Lance les tests unitaires et PITest, puis archive sa synthèse et son rapport. |
| `gatling` | Lance la simulation de charge et archive ses résultats. |
| `grid` | Exécute les tests Selenium sur une matrice Chrome et Firefox. |
| `test` | Exécute Selenium sur Chrome local, récupère les synthèses et génère Allure. Il attend les jobs Gatling et PITest. |
| `deploy` | Déploie l'artefact GitHub Pages lorsque le rapport est prêt. |

Les jobs Grid sont indépendants du job principal et conservent leurs résultats
Allure bruts dans `allure-grid-chrome` et `allure-grid-firefox`. Edge existe
dans la configuration locale de la Grid, sans job dédié dans cette matrice.
La génération du rapport principal est prévue après un succès **ou** un échec
de l'étape Selenium, sous réserve que les étapes nécessaires aient pu démarrer.

## Rapports et publication

L'exécution conserve notamment les artefacts `gatling-report`, `pitest-report`,
`axe-core-java-report` et `allure-report`. Les synthèses Gatling et PITest sont
ajoutées au rapport Allure principal ; leurs rapports HTML détaillés restent
dans leurs artefacts respectifs.

Le rapport axe-core Java est produit par le test d'accessibilité ; il est
archivé séparément et inclus dans le site publié avec Allure sur `main`.

Sur `main`, le workflow récupère l'historique depuis `gh-pages`, prépare et
archive le rapport, puis le déploie sur
[GitHub Pages](https://loxime.github.io/hesias_4SEL/). Les lancements sur une
autre branche peuvent produire des artefacts, mais ne publient pas sur Pages.
Les étapes conditionnelles ignorées sur ces branches sont donc attendues.

## Points à retenir

Le statut d'un job reflète son exécution ; un rapport public disponible ne veut
pas forcément dire que toute la CI est verte. Les tests Selenium du workflow
utilisent Java 25 installé sur le runner GitHub, tandis que PITest et Gatling
utilisent les conteneurs définis pour ces commandes. Le détail des étapes et
leur conclusion restent consultables dans chaque exécution Actions.
