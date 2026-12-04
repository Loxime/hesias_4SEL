# Rapport — PITest

## Rôle

PITest évalue la capacité des tests à détecter des modifications du code. Il
génère de petites mutations du bytecode, puis exécute les tests concernés contre
ces variantes. Une mutation détectée montre qu'au moins un test a réagi à cette
modification.

## Implémentation

Le plugin Maven `org.pitest:pitest-maven` version `1.30.1` est configuré dans
[`pom.xml`](../pom.xml), avec le plugin JUnit 5 `1.2.3`. L'analyse utilise deux
threads et produit des rapports HTML et XML.

Le périmètre initial est volontairement limité à `Slugger` et `JspUtils`. Les
tests correspondants sont dans
[`unit`](../src/test/java/fr/kevin/moment_jeux/unit). Ils vérifient notamment la
normalisation des chaînes, les limites des classes de note, les extraits de
texte et la génération d'URL de filtre. Les tests Selenium ne sont pas relancés
pour chaque mutant.

## Exécution

```bash
make pitest
```

La commande lance les tests unitaires sélectionnés puis PITest dans un
conteneur Maven Java 25. Elle réutilise le cache `.docker/gatling-m2` ; elle n'a
pas besoin de démarrer la base de données ou les navigateurs. Le rapport HTML
est écrit dans `target/pit-reports/index.html` et le rapport XML dans le même
dossier.

En CI, le rapport complet est conservé dans l'artefact `pitest-report`. Le
script [`pitest_summary.py`](../.github/scripts/pitest_summary.py) construit
une synthèse numérique pour la suite Allure « Tests de mutation » ; le lien dans
Allure renvoie vers l'exécution CI et ses artefacts.

## Interprétation

- **Tué** : un test a détecté la mutation.
- **Survivant** : les tests exécutés ne l'ont pas détectée.
- **Sans couverture** : aucun test sélectionné n'a exercé le code muté.
- **Dépassement de délai** : le test du mutant a dépassé le temps autorisé ; ce
  résultat doit être interprété avec son contexte.
- **Erreur d'analyse** : PITest n'a pas pu évaluer correctement le mutant.

La [CI du commit `8524ed4`](https://github.com/Loxime/hesias_4SEL/actions/runs/47311244970)
a rapporté 37 mutations, dont 26 détectées, 1 survivante et 10 sans couverture.
Ces chiffres concernent les deux classes sélectionnées, pas tout le projet.

Aucun seuil de score n'est actuellement imposé. Un mutant survivant peut
révéler un test à compléter, mais certaines mutations peuvent aussi être
équivalentes au comportement d'origine. Il faut examiner les cas avant de
conclure et avant de choisir un objectif chiffré.
