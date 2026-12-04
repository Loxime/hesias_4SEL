# Rapport — Gatling

## Rôle

Gatling simule des utilisateurs qui échangent des requêtes HTTP avec
l'application. Il mesure notamment le nombre de requêtes, les erreurs, le débit
et les temps de réponse. Contrairement à Selenium, il n'ouvre pas de navigateur
et ne mesure pas directement le rendu visuel ou l'exécution JavaScript côté
client.

## Implémentation

Gatling dispose de son propre module Maven : [`gatling/pom.xml`](../gatling/pom.xml)
fixe Gatling à `3.16.1` et le plugin Maven à `4.22.3`. La simulation Java se
trouve dans
[`CatalogSimulation`](../gatling/src/test/java/fr/kevin/moment_jeux/load/CatalogSimulation.java).

Chaque utilisateur virtuel vérifie le formulaire d'inscription et la protection
du catalogue, tente une connexion invalide puis se connecte avec le compte du
jeu de données. Le scénario extrait le jeton CSRF, conserve une session HTTP
par utilisateur et consulte ensuite le catalogue, la recherche, un filtre, un
tri, une deuxième page et une fiche de jeu. Il vérifie aussi une recherche sans
résultat.

Par défaut, cinq utilisateurs démarrent progressivement sur dix secondes.
L'analyse échoue si une requête échoue ou si le 95e percentile des temps de
réponse dépasse 5 000 ms. Ce seuil est une valeur de démonstration ; il doit
être adapté après mesure dans un environnement représentatif.

## Exécution

```bash
make gatling
GATLING_USERS=20 GATLING_RAMP_SECONDS=30 GATLING_MAX_P95_MS=3000 make gatling
make gatling-down
```

Les variables sont des entiers strictement positifs. Le fichier
[`gatling-compose.yaml`](../gatling-compose.yaml) démarre une application, une
base temporaire initialisée à partir du dump et un conteneur Gatling dédiés.
Ces services n'ouvrent pas de port sur l'hôte. Le premier lancement peut
télécharger les images et les dépendances Maven.

## Lecture des résultats

Le rapport complet est dans un sous-dossier horodaté de
`gatling/target/gatling/`, fichier `index.html`. Le p95 signifie que 95 % des
temps de réponse mesurés sont inférieurs ou égaux à cette valeur. Les pauses
entre les actions ne font pas partie des temps de réponse HTTP.

En CI, `gatling-report` contient le rapport complet. La suite « Performance »
d'Allure donne les comptes et les mesures principales, avec des étapes pour
les erreurs et le seuil p95. La durée affichée pour cette synthèse inclut le
démarrage des services, en plus de la simulation.

## Limites

Cette charge courte valide un parcours et fournit une première mesure ; elle ne
démontre pas une capacité de production. Les résultats dépendent notamment des
ressources disponibles, de la base et des autres processus. Pour comparer deux
mesures, conserver autant que possible le même environnement et le même profil
de charge.
