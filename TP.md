# TP Moment Jeux


## Sommaire


- [Jour 1 : premiers tests Selenium](#jour-1--premiers-tests-selenium)
  - [Partie 1 : Premiers pas](#partie-1--premiers-pas)
  - [Partie 2 : Localiser les éléments](#partie-2--localiser-les-éléments)
  - [Partie 3 : Interagir avec la page](#partie-3--interagir-avec-la-page)
  - [Partie 4 : Les attentes](#partie-4--les-attentes)
  - [Partie 5 : Erreurs et debug](#partie-5--erreurs-et-debug)
  - [Partie 6 : Pour aller plus loin](#partie-6--pour-aller-plus-loin)
- [Jour 2 : Page Object Model](#jour-2--page-object-model)
  - [Partie 1 : Mise en place du POM](#partie-1--mise-en-place-du-pom)
  - [Partie 2 : Connexion et inscription](#partie-2--connexion-et-inscription)
  - [Partie 3 : Les composants communs](#partie-3--les-composants-communs)
  - [Partie 4 : Les jeux](#partie-4--les-jeux)
  - [Partie 5 : Modération et profil](#partie-5--modération-et-profil)
  - [Partie 6 : Faire le ménage](#partie-6--faire-le-ménage)
  - [Partie 7 : Nouveaux tests](#partie-7--nouveaux-tests)
- [Jour 3 : rapports avec Allure et CI/CD](#jour-3--rapports-avec-allure-et-cicd)
  - [Partie 1 : Installer Allure](#partie-1--installer-allure)
  - [Partie 2 : Annoter les tests](#partie-2--annoter-les-tests)
  - [Partie 3 : Les étapes](#partie-3--les-étapes)
  - [Partie 4 : Capture en cas d'échec](#partie-4--capture-en-cas-déchec)
  - [Partie 5 : La CI](#partie-5--la-ci)
- [Jour 4 : tests en parallèle et Selenium Grid](#jour-4--tests-en-parallèle-et-selenium-grid)
  - [Partie 1 : Le parallèle en local](#partie-1--le-parallèle-en-local)
  - [Partie 2 : Selenium Grid avec Docker](#partie-2--selenium-grid-avec-docker)
  - [Partie 3 : Firefox](#partie-3--firefox)
  - [Partie 4 : La Grid dans la CI](#partie-4--la-grid-dans-la-ci)
  - [Partie 5 : Nouveaux tests](#partie-5--nouveaux-tests)


## Jour 1 : premiers tests Selenium


### Contexte


Vous allez écrire vos premiers tests Selenium sur l'application Moment Jeux. Toute la journée, vous écrivez les tests directement dans les classes de test : l'objectif est de prendre en main WebDriver, les locators, les interactions et les attentes.

Avant de commencer :
- lancez l'application en suivant le `README.md`
- connectez-vous une première fois à la main avec `admin` / `123`, puis avec `jacklynhyde` / `123`, et faites le tour des pages
- gardez les DevTools (F12) ouverts : vous en aurez besoin pour trouver vos sélecteurs

À créer dans `src/test/` :
- Dossier `fr.kevin.moment_jeux.selenium`
- C'est ici que vous écrirez votre code Selenium

Certains tests ajoutent des données (comptes, commentaires). Si la base devient incohérente, `make db` la remet dans son état d'origine.

Lancez vos tests depuis IntelliJ ou avec `mvn test`


###  Partie 1 : Premiers pas


#### Exercice 1.1 : Créer `BaseTest.java`


- **Consigne** : Créer une classe abstraite `BaseTest`
- **Rôle** : Classe parente de toutes les classes de test, elle gère l'ouverture et la fermeture du navigateur

| Méthode      | Annotation    | Rôle                                                       |
|--------------|---------------|------------------------------------------------------------|
| `setUp()`    | `@BeforeEach` | Ouvre un Chrome neuf, maximise la fenêtre et configure une attente implicite de 5 secondes |
| `tearDown()` | `@AfterEach`  | Ferme le navigateur (attention au cas où le driver est null) |

- Attributs de la classe :
  - `protected static final String BASE_URL` : `http://localhost:8081`
  - `protected WebDriver driver`

L'attente implicite s'applique à chaque `findElement()` : si l'élément n'est pas encore dans la page, Selenium réessaie jusqu'à 5 secondes avant de lever une `NoSuchElementException`.


#### Exercice 1.2 : Premier test


- **Consigne** : Créer une classe `LoginTest` qui hérite de `BaseTest`, et un test `testLoginPageIsDisplayed()`

Ce que doit faire le test :
- Ouvrir la page `/login`
- Vérifier que le titre de la page est "Se connecter"


#### Exercice 1.3 : Page protégée


- **Consigne** : Créer un test `testGamesPageRedirectsToLogin()` dans `LoginTest`

Ce que doit faire le test :
- Ouvrir la page `/jeu` sans être connecté
- Vérifier que l'URL courante se termine par `/login`


#### Exercice 1.4 : Naviguer dans l'historique


- **Consigne** : Créer un test `testNavigateBackToLogin()` dans `LoginTest`

Ce que doit faire le test :
- Ouvrir `/login`, puis `/inscription`
- Revenir en arrière et vérifier qu'on est de nouveau sur `/login`
- Avancer et vérifier qu'on est sur `/inscription`


###  Partie 2 : Localiser les éléments


Vous pouvez tester vos selecteurs dans la console des DevTools (`$$()` pour le CSS, `$x()` pour le XPath) et vérifiez qu'il ne trouve qu'un seul élément, et qu'il soit le bon.


#### Exercice 2.1 : Les éléments de la page de connexion


- **Consigne** : Créer un test `testLoginFormElements()` dans `LoginTest`

Ce que doit faire le test :
- Ouvrir `/login`
- Vérifier que le champ pseudo est affiché, et que son placeholder est "Pseudo ou email"
- Vérifier que le champ mot de passe est de type `password`
- Vérifier que le `h1` contient "Se connecter"
- Vérifier la présence du lien "S'inscrire"


#### Exercice 2.2 : Un sélecteur par élément


- **Consigne** : Sans écrire de test, trouvez un sélecteur CSS **et** un sélecteur XPath pour chacun des éléments suivants, conservez ces sélecteurs dans un fichier à part.

Connecté avec `admin` :
- le lien du pseudo de l'utilisateur connecté, en haut à droite
- le bouton de déconnexion
- la barre de recherche
- le lien "Les jeux" du fil d'Ariane, sur la page d'accueil
- le lien "Télécharger export Excel"

Sur la page `/jeu` :
- toutes les cartes de jeu
- le nom du premier jeu affiché
- l'icône "+" pour ajouter un jeu
- le texte "page 1 sur 4"

Sur la fiche d'un jeu :
- l'éditeur du jeu
- le titre "Commentaires"
- la liste des plateformes


###  Partie 3 : Interagir avec la page


#### Exercice 3.1 : Passer à l'attente explicite


L'attente implicite ne sait attendre qu'une chose : qu'un élément existe dans la page. Elle ne sait pas attendre qu'il soit visible, cliquable, qu'un texte change ou que l'URL soit la bonne, et c'est précisément ce dont vous allez avoir besoin en interagissant avec la page.

Il ne faut pas mélanger les deux types d'attentes : leurs délais se cumulent de façon imprévisible.

- **Consigne** : Supprimer l'attente implicite de `setUp()`
- **Consigne** : Ajouter un attribut `protected WebDriverWait wait` dans `BaseTest`, initialisé dans `setUp()` avec un délai de 10 secondes

À partir de maintenant : pas d'attente implicite. Dès qu'un test dépend d'un changement de la page (chargement, redirection, apparition d'un message), il passe par `wait`.


#### Exercice 3.2 : Se connecter


- **Consigne** : Créer un test `testLoginAsGamer()` dans `LoginTest`

Ce que doit faire le test :
- Se connecter avec `jacklynhyde` / `123`
- Vérifier qu'on arrive sur la page d'accueil (titre "Avis")
- Vérifier que le pseudo affiché en haut à droite est "jacklynhyde"


#### Exercice 3.3 : Se connecter avec son email


- **Consigne** : Créer un test `testLoginWithEmail()` dans `LoginTest`

Ce que doit faire le test :
- Se connecter avec `admin@gmail.com` / `123`, en validant cette fois avec `Keys.ENTER`
- Vérifier que le pseudo affiché est "admin"


#### Exercice 3.4 : Mauvais identifiants


- **Consigne** : Créer un test `testLoginWithWrongPassword()` dans `LoginTest`

Ce que doit faire le test :
- Se connecter avec `admin` et un mauvais mot de passe
- Vérifier que l'URL contient `error`
- Vérifier que le message "Identifiants sont incorrects !" s'affiche


#### Exercice 3.5 : Factoriser la connexion


Vous avez écrit trois fois le même code de connexion.

- **Consigne** : Ajouter une méthode `protected void login(String username, String password)` dans `BaseTest`, puis l'utiliser dans les tests précédents


#### Exercice 3.6 : Se déconnecter


- **Consigne** : Créer un test `testLogout()` dans `LoginTest`

Ce que doit faire le test :
- Se connecter avec `admin`
- Cliquer sur le bouton de déconnexion
- Vérifier qu'on revient sur `/login`
- Ouvrir `/jeu` et vérifier qu'on est redirigé vers `/login`


#### Exercice 3.7 : Créer un compte


- **Consigne** : Créer une classe `RegisterTest` et un test `testRegisterNewGamer()`

Ce que doit faire le test :
- Ouvrir `/inscription`
- Remplir le formulaire avec un pseudo, un email, une date de naissance et un mot de passe (penser à l'unicité du pseudo et de l'email !)
- Vérifier qu'on est redirigé vers `/login` avec le message "Votre compte a été créé avec succès !"
- Se connecter avec le nouveau compte et vérifier le pseudo affiché


#### Exercice 3.8 : Formulaire d'inscription vide


- **Consigne** : Créer un test `testRegisterWithEmptyForm()` dans `RegisterTest`

Ce que doit faire le test :
- Envoyer le formulaire d'inscription sans rien remplir
- Vérifier qu'on reste sur `/inscription`
- Vérifier que 4 messages d'erreur sont affichés
- Vérifier que l'un d'eux est "Le pseudo est obligatoire"


#### Exercice 3.9 : Pseudo invalide


- **Consigne** : Créer un test `testRegisterWithInvalidNickname()` dans `RegisterTest`

Ce que doit faire le test :
- Remplir le formulaire correctement, sauf le pseudo : "é"
- Vérifier que le message d'erreur du pseudo commence par "Le pseudo doit contenir entre 3 et 30 caractères"


#### Exercice 3.10 : Les listes déroulantes


- **Consigne** : Créer une classe `NewGameTest` et un test `testSelectGameFields()`

Ce que doit faire le test :
- Se connecter avec `admin` et ouvrir `/jeu/nouveau`
- Choisir le genre "RPG" par son texte, la classification "PEGI 16" et l'éditeur "Nintendo"
- Vérifier, pour chacune des listes, que l'option sélectionnée est la bonne


#### Exercice 3.11 : La sélection multiple


- **Consigne** : Créer un test `testSelectPlatforms()` dans `NewGameTest`

Ce que doit faire le test :
- Sur `/jeu/nouveau`, sélectionner les plateformes "PC", "PS5" et "Switch"
- Vérifier que 3 plateformes sont sélectionnées
- Désélectionner "PS5" et vérifier qu'il en reste 2
- Vérifier que le champ texte au-dessus de la liste affiche les plateformes choisies


#### Exercice 3.12 : Formulaire de jeu incomplet


- **Consigne** : Créer un test `testCreateGameWithoutPlatform()` dans `NewGameTest`

Ce que doit faire le test :
- Remplir le nom, la date de sortie et la description, sans choisir de plateforme
- Valider le formulaire
- Vérifier que le message "Choisissez au moins une plateforme" s'affiche


#### Exercice 3.13 : Une pop-up JavaScript


- **Consigne** : Créer une classe `ModerationTest` et un test `testCancelReviewDeletion()`

Ce que doit faire le test :
- Se connecter avec `admin`
- Afficher uniquement les commentaires "À modérer" grâce à la liste déroulante de la page d'accueil
- Retenir le nombre de commentaires affichés
- Cliquer sur le bouton "Refuser" du premier commentaire
- Vérifier le texte de la pop-up : "Supprimer définitivement ce commentaire ?"
- Cliquer sur "Annuler", puis vérifier que le nombre de commentaires n'a pas changé


#### Exercice 3.14 : Défiler jusqu'au footer


- **Consigne** : Créer une classe `FooterTest` et un test `testScrollToFooter()`

Ce que doit faire le test :
- Se connecter, faire défiler la page jusqu'au titre "Les genres les plus représentés" avec `Actions`
- Vérifier que les trois listes du footer contiennent chacune au moins un lien


###  Partie 4 : Les attentes


Les pages suivantes changent sans être rechargées : résultats de recherche chargés en arrière-plan, formulaires qui s'ouvrent, messages qui disparaissent. Choisissez à chaque fois la bonne condition d'attente avec `ExpectedConditions`.


#### Exercice 4.1 : La recherche


La barre de recherche interroge le serveur à partir de 2 caractères, 300 ms après la dernière frappe. Elle affiche au maximum 5 jeux, dont le nom **ou** le genre contient le texte saisi.

- **Consigne** : Créer une classe `SearchTest` et un test `testSearchCraft()`

Ce que doit faire le test :
- Se connecter et taper "craft" dans la barre de recherche
- Attendre que les résultats s'affichent et vérifier qu'il y en a 4
- Vérifier que le premier résultat est "Minecraft"


#### Exercice 4.2 : Aucun résultat


- **Consigne** : Créer un test `testSearchWithoutResult()` dans `SearchTest`

Ce que doit faire le test :
- Rechercher "zzz"
- Vérifier que le message "Aucun jeu trouvé" s'affiche


#### Exercice 4.3 : Recherche par genre


- **Consigne** : Créer un test `testSearchByGenre()` dans `SearchTest`

Ce que doit faire le test :
- Rechercher "fps" et vérifier que les 4 résultats affichent bien le genre "FPS"
- Rechercher "rpg" et vérifier que 5 résultats seulement sont affichés


#### Exercice 4.4 : Moins de 2 caractères


- **Consigne** : Créer un test `testSearchTooShort()` dans `SearchTest`

Ce que doit faire le test :
- Taper "w" dans la barre de recherche
- Vérifier qu'aucune liste de résultats n'est affichée


#### Exercice 4.5 : Fermer et cliquer


- **Consigne** : Créer un test `testSearchEscapeAndClick()` dans `SearchTest`

Ce que doit faire le test :
- Rechercher "pok", attendre les résultats, puis appuyer sur Échap
- Vérifier que la liste a disparu et que le champ est vide
- Rechercher "zelda" et cliquer sur le résultat
- Vérifier qu'on arrive sur la fiche de "Zelda : Tears of the Kingdom"


#### Exercice 4.6 : Ajouter un commentaire


- **Consigne** : Créer une classe `ReviewTest` et un test `testAddReview()`

Ce que doit faire le test :
- Se connecter avec `jacklynhyde` et ouvrir la fiche de "Portal 2"
- Cliquer sur le "+" à côté de "Commentaires" et attendre que le formulaire soit visible
- Remplir la description et la note (15.5), puis valider
- Vérifier le message "Votre commentaire a bien été enregistré, il est actuellement en attente de modération !"


#### Exercice 4.7 : Le message disparaît


Les messages de confirmation disparaissent tout seuls au bout de 8 secondes.

- **Consigne** : Créer un test `testFlashMessageDisappears()` dans `ReviewTest`

Ce que doit faire le test :
- Ajouter un commentaire comme dans l'exercice précédent
- Vérifier que le message est visible, puis attendre qu'il disparaisse


#### Exercice 4.8 : Note invalide


- **Consigne** : Créer un test `testAddReviewWithInvalidRating()` dans `ReviewTest`

Ce que doit faire le test :
- Envoyer un commentaire avec la note 25
- Vérifier que le formulaire est toujours ouvert et qu'il affiche "La note doit être au maximum de 20"


#### Exercice 4.9 : Lire un commentaire en entier


Sur les cartes de commentaire, seul un extrait est affiché. Un clic sur l'extrait affiche le texte complet.

- **Consigne** : Créer un test `testReadFullReview()` dans `ReviewTest`

Ce que doit faire le test :
- Se connecter et ouvrir la fiche d'un jeu
- Sur le premier commentaire, vérifier que le texte complet n'est pas affiché, et noter ce que renvoie son `getText()`
- Cliquer sur l'extrait, attendre que le texte complet soit visible
- Vérifier que le texte complet est plus long que l'extrait


###  Partie 5 : Erreurs et debug


#### Exercice 5.1 : Lire une erreur


- **Consigne** : Dans `SearchTest`, modifiez volontairement les tests pour provoquer chacune de ces exceptions, une par une :
  - `NoSuchElementException`
  - `TimeoutException`
  - `StaleElementReferenceException`

Pour chacune, repérez dans la trace : le type, le détail, et la première ligne de **votre** code. Notez dans le fichier de l'exercice 2.2 comment vous l'avez provoquée, puis remettez les tests en état.


#### Exercice 5.2 : Un onglet de plus


Les liens du footer s'ouvrent dans un nouvel onglet.

- **Consigne** : Créer un test `testMostReviewedGameOpensInNewTab()` dans `FooterTest`

Ce que doit faire le test :
- Se connecter et cliquer sur le premier jeu de la liste "Les jeux les plus commentés"
- Basculer sur le nouvel onglet et vérifier que l'URL contient `/jeu/`
- Vérifier que le titre de l'onglet est le nom du jeu cliqué
- Fermer l'onglet et revenir sur l'onglet d'origine


#### Exercice 5.3 : Filtrer par genre depuis le footer


- **Consigne** : Créer un test `testTopGenreLink()` dans `FooterTest`

Ce que doit faire le test :
- Se connecter et cliquer sur le premier genre de la liste "Les genres les plus représentés"
- Basculer sur le nouvel onglet et vérifier que le titre `h1` contient le nom du genre
- Vérifier que toutes les cartes affichées sont de ce genre


#### Exercice 5.4 : Debug pas à pas


- **Consigne** : Placez un point d'arrêt dans `testAddReview()`, lancez le test en mode Debug et profitez-en pour inspecter la page dans le navigateur piloté par Selenium


###  Partie 6 : Pour aller plus loin


#### Exercice 6.1 : Liste des jeux


- **Consigne** : Créer une classe `GameListTest` et un test `testGamesFirstPage()`

Ce que doit faire le test :
- Ouvrir `/jeu`
- Vérifier que 6 jeux sont affichés et que le texte de pagination est "page 1 sur 4"
- Vérifier que le premier jeu est le plus récent : "Counter Strike 2"


#### Exercice 6.2 : Pagination


- **Consigne** : Créer un test `testGamesPagination()` dans `GameListTest`

Ce que doit faire le test :
- Cliquer sur la page suivante et vérifier "page 2 sur 4"
- Aller sur la dernière page, vérifier "page 4 sur 4" et qu'il ne reste que 3 jeux
- Vérifier que les liens "suivant" et "dernière page" n'existent plus


#### Exercice 6.3 : Tri


- **Consigne** : Créer un test `testSortGamesByName()` dans `GameListTest`

Ce que doit faire le test :
- Trier les jeux par nom, ordre croissant
- Vérifier que le premier jeu est "Anno 1800"
- Vérifier que les 6 noms affichés sont bien dans l'ordre alphabétique
- Cliquer sur l'icône de réinitialisation des filtres et vérifier qu'on retrouve "Counter Strike 2" en premier


#### Exercice 6.4 : Fiche d'un jeu


- **Consigne** : Créer une classe `GameTest` et un test `testGameDetails()`

Ce que doit faire le test :
- Ouvrir la fiche de "The witcher III" depuis la liste des jeux (pas avec `driver.get()`)
- Vérifier l'éditeur ("CD Projekt Red"), le genre ("RPG") et la date de sortie ("18/01/2017")
- Vérifier qu'au moins une plateforme est listée


#### Exercice 6.5 : Profil d'un joueur


- **Consigne** : Créer un test `testGamerProfile()` dans `GameTest`

Ce que doit faire le test :
- Se connecter avec `jacklynhyde` et cliquer sur son pseudo en haut à droite
- Vérifier que le `h1` est "jacklynhyde" et que l'âge est affiché
- Vérifier que tous les commentaires affichés sont rédigés par "jacklynhyde"


#### Exercice 6.6 : Accepter un commentaire


- **Consigne** : Créer un test `testAcceptReview()` dans `ModerationTest`

Ce que doit faire le test :
- Se connecter avec `admin` et afficher les commentaires "À modérer"
- Accepter le premier commentaire
- Vérifier le message "Le commentaire a bien été modéré !"


#### Exercice 6.7 : Ce que voit chaque rôle


- **Consigne** : Créer un test `testGamerCannotModerate()` dans `ModerationTest`

Ce que doit faire le test :
- Se connecter avec `jacklynhyde`
- Vérifier que la liste déroulante de modération et le lien d'export Excel n'existent pas sur la page d'accueil
- Ouvrir `/jeu/nouveau` et vérifier que l'accès est refusé


## Jour 2 : Page Object Model


### Contexte


Hier, vos tests contenaient tout : les sélecteurs, les attentes, les clics et les assertions. Aujourd'hui, vous passez à l'architecture Page Object Model : vous réécrivez les tests d'hier, puis vous écrivez tous les suivants directement en POM.

Les classes Page vous sont fournies : votre travail porte uniquement sur l'écriture des tests. Prenez le temps de lire leur code avant de commencer, pour savoir quelles méthodes sont à votre disposition et ce que chacune renvoie.

| Classe              | Rôle                                                                                       |
|---------------------|--------------------------------------------------------------------------------------------|
| `BasePage`          | Classe parente de toutes les pages : driver, attentes, messages flash, pop-ups, historique |
| `AuthenticatedPage` | Classe parente des pages accessibles une fois connecté : pseudo, déconnexion, fil d'Ariane |
| `LoginPage`         | Page de connexion                                                                          |
| `RegisterPage`      | Page d'inscription                                                                         |
| `HomePage`          | Page d'accueil, liste des commentaires et modération                                       |
| `SearchBar`         | Barre de recherche de l'en-tête et sa liste de résultats                                   |
| `Footer`            | Footer et ses trois classements                                                            |
| `GameListPage`      | Liste des jeux (`/jeu`) : pagination, tri, filtres                                         |
| `GamePage`          | Fiche d'un jeu et ses commentaires                                                         |
| `NewGamePage`       | Formulaire d'ajout d'un jeu                                                                |
| `ProfilePage`       | Page profil d'un utilisateur                                                               |
| `UploadImagePage`   | Formulaire de téléversement de l'image d'un jeu                                            |

À la fin de la journée :
- les tests ne contiennent plus aucun `By`, `findElement` ou `WebDriverWait`
- les classes de test du jour 1 ont disparu, remplacées par leur version POM

Dans `fr.kevin.moment_jeux.selenium`, placez les pages fournies dans un package `pages`, et créez un package `tests`. Le code du jour 1 reste à sa place le temps de la migration.

Chaque test doit se lire comme un scénario, par exemple :

```java
String user = new LoginPage(driver)
        .open()
        .loginAs("admin", "123")
        .getLoggedUserName();
```


###  Partie 1 : Mise en place du POM


#### Exercice 1.1 : Mettre à jour `BaseTest.java`


- **Consigne** : Déplacer `BaseTest` dans le package `tests`

`BaseTest` ne doit plus contenir que l'ouverture et la fermeture du navigateur. Les méthodes `login()` et l'attribut `wait` du jour 1 n'ont plus leur place ici : la connexion devient une action de page, et les attentes passent toutes par `BasePage`.


###  Partie 2 : Connexion et inscription


Pour les tests qui vérifient une redirection vers `/login` (page protégée, déconnexion), c'est `isDisplayed()` de la `LoginPage` qui fait foi, pas l'URL lue dans le test.


#### Exercice 2.1 : La page de connexion


- **Consigne** : Créer une classe `LoginTest` dans le package `tests`, et un test `testLoginPageIsDisplayed()`

Ce que doit faire le test :
- Ouvrir la page de connexion
- Vérifier que le titre de la page est "Se connecter"


#### Exercice 2.2 : Page protégée


- **Consigne** : Créer un test `testGamesPageRedirectsToLogin()` dans `LoginTest`

Ce que doit faire le test :
- Ouvrir la liste des jeux sans être connecté
- Vérifier qu'on est redirigé vers la page de connexion


#### Exercice 2.3 : Naviguer dans l'historique


- **Consigne** : Créer un test `testNavigateBackToLogin()` dans `LoginTest`

Ce que doit faire le test :
- Ouvrir la page de connexion, puis la page d'inscription
- Revenir en arrière et vérifier qu'on est de nouveau sur la page de connexion
- Avancer et vérifier qu'on est sur la page d'inscription

`back()` et `forward()` ne renvoient rien : la page ne peut pas savoir sur quelle page on arrive. C'est au test de créer la page attendue.


#### Exercice 2.4 : Les éléments de la page de connexion


- **Consigne** : Créer un test `testLoginFormElements()` dans `LoginTest`

Ce que doit faire le test :
- Ouvrir la page de connexion
- Vérifier que le placeholder du champ pseudo est "Pseudo ou email"
- Vérifier que le champ mot de passe est de type `password`
- Vérifier que le `h1` contient "Se connecter"
- Vérifier la présence du lien "S'inscrire"


#### Exercice 2.5 : Se connecter


- **Consigne** : Créer un test `testLoginAsGamer()` dans `LoginTest`

Ce que doit faire le test :
- Se connecter avec `jacklynhyde` / `123`
- Vérifier qu'on arrive sur la page d'accueil (titre "Avis")
- Vérifier que le pseudo affiché en haut à droite est "jacklynhyde"


#### Exercice 2.6 : Se connecter avec son email


- **Consigne** : Créer un test `testLoginWithEmail()` dans `LoginTest`

Ce que doit faire le test :
- Se connecter avec `admin@gmail.com` / `123`, en validant avec la touche Entrée
- Vérifier que le pseudo affiché est "admin"


#### Exercice 2.7 : Mauvais identifiants


- **Consigne** : Créer un test `testLoginWithWrongPassword()` dans `LoginTest`

Ce que doit faire le test :
- Se connecter avec `admin` et un mauvais mot de passe
- Vérifier que le message "Identifiants sont incorrects !" s'affiche


#### Exercice 2.8 : Se déconnecter


- **Consigne** : Créer un test `testLogout()` dans `LoginTest`

Ce que doit faire le test :
- Se connecter avec `admin`, puis se déconnecter
- Vérifier qu'on revient sur la page de connexion
- Ouvrir la liste des jeux et vérifier qu'on est redirigé vers la page de connexion


#### Exercice 2.9 : Créer un compte


- **Consigne** : Créer une classe `RegisterTest` dans le package `tests`, et un test `testRegisterNewGamer()`

Ce que doit faire le test :
- Ouvrir la page d'inscription
- Remplir le formulaire avec un pseudo, un email, une date de naissance et un mot de passe (penser à l'unicité du pseudo et de l'email !)
- Vérifier qu'on arrive sur la page de connexion avec le message "Votre compte a été créé avec succès !"
- Se connecter avec le nouveau compte et vérifier le pseudo affiché


#### Exercice 2.10 : Formulaire d'inscription vide


- **Consigne** : Créer un test `testRegisterWithEmptyForm()` dans `RegisterTest`

Ce que doit faire le test :
- Envoyer le formulaire d'inscription sans rien remplir
- Vérifier que 4 messages d'erreur sont affichés
- Vérifier que l'un d'eux est "Le pseudo est obligatoire"


#### Exercice 2.11 : Pseudo invalide


- **Consigne** : Créer un test `testRegisterWithInvalidNickname()` dans `RegisterTest`

Ce que doit faire le test :
- Remplir le formulaire correctement, sauf le pseudo : "é"
- Vérifier que le message d'erreur du pseudo commence par "Le pseudo doit contenir entre 3 et 30 caractères"


###  Partie 3 : Les composants communs


La barre de recherche et le footer apparaissent sur toutes les pages une fois connecté. On y accède depuis n'importe quelle page connectée avec `getSearchBar()` et `getFooter()`.

La barre de recherche interroge le serveur à partir de 2 caractères, 300 ms après la dernière frappe. Elle affiche au maximum 5 jeux, dont le nom **ou** le genre contient le texte saisi.


#### Exercice 3.1 : La recherche


- **Consigne** : Créer une classe `SearchTest` dans le package `tests`, et un test `testSearchCraft()`

Ce que doit faire le test :
- Se connecter et taper "craft" dans la barre de recherche
- Vérifier qu'il y a 4 résultats
- Vérifier que le premier résultat est "Minecraft"


#### Exercice 3.2 : Aucun résultat


- **Consigne** : Créer un test `testSearchWithoutResult()` dans `SearchTest`

Ce que doit faire le test :
- Rechercher "zzz"
- Vérifier que le message "Aucun jeu trouvé" s'affiche


#### Exercice 3.3 : Recherche par genre


- **Consigne** : Créer un test `testSearchByGenre()` dans `SearchTest`

Ce que doit faire le test :
- Rechercher "fps" et vérifier que les 4 résultats affichent bien le genre "FPS"
- Rechercher "rpg" et vérifier que 5 résultats seulement sont affichés


#### Exercice 3.4 : Moins de 2 caractères


- **Consigne** : Créer un test `testSearchTooShort()` dans `SearchTest`

Ce que doit faire le test :
- Taper "w" dans la barre de recherche
- Vérifier qu'aucune liste de résultats n'est affichée


#### Exercice 3.5 : Fermer et cliquer


- **Consigne** : Créer un test `testSearchEscapeAndClick()` dans `SearchTest`

Ce que doit faire le test :
- Rechercher "pok", puis fermer la liste avec la touche Échap
- Vérifier que la liste a disparu et que le champ est vide
- Rechercher "zelda" et cliquer sur le résultat
- Vérifier qu'on arrive sur la fiche de "Zelda : Tears of the Kingdom"


#### Exercice 3.6 : Défiler jusqu'au footer


- **Consigne** : Créer une classe `FooterTest` dans le package `tests`, et un test `testScrollToFooter()`

Ce que doit faire le test :
- Se connecter et faire défiler la page jusqu'au footer
- Vérifier que les trois listes du footer contiennent chacune au moins un lien


#### Exercice 3.7 : Un onglet de plus


Les liens du footer s'ouvrent dans un nouvel onglet : la page renvoyée est déjà celle du nouvel onglet. `closeTab()` le ferme et revient sur l'onglet d'origine.

- **Consigne** : Créer un test `testMostReviewedGameOpensInNewTab()` dans `FooterTest`

Ce que doit faire le test :
- Se connecter et cliquer sur le premier jeu de la liste "Les jeux les plus commentés"
- Sur le nouvel onglet, vérifier que l'URL contient `/jeu/`
- Vérifier que le titre de l'onglet est le nom du jeu cliqué
- Fermer l'onglet et vérifier qu'on est revenu sur l'onglet d'origine


#### Exercice 3.8 : Filtrer par genre depuis le footer


- **Consigne** : Créer un test `testTopGenreLink()` dans `FooterTest`

Ce que doit faire le test :
- Se connecter et cliquer sur le premier genre de la liste "Les genres les plus représentés"
- Sur le nouvel onglet, vérifier que le genre affiché dans le titre est celui cliqué
- Vérifier que tous les jeux affichés sont de ce genre


###  Partie 4 : Les jeux


#### Exercice 4.1 : Ajouter un commentaire


- **Consigne** : Créer une classe `ReviewTest` dans le package `tests`, et un test `testAddReview()`

Ce que doit faire le test :
- Se connecter avec `jacklynhyde` et ouvrir la fiche de "Portal 2"
- Ouvrir le formulaire de commentaire
- Remplir la description et la note (15.5), puis valider
- Vérifier le message "Votre commentaire a bien été enregistré, il est actuellement en attente de modération !"


#### Exercice 4.2 : Le message disparaît


Les messages de confirmation disparaissent tout seuls au bout de 8 secondes.

- **Consigne** : Créer un test `testFlashMessageDisappears()` dans `ReviewTest`

Ce que doit faire le test :
- Ajouter un commentaire comme dans l'exercice précédent
- Vérifier que le message est visible, puis qu'il disparaît


#### Exercice 4.3 : Note invalide


- **Consigne** : Créer un test `testAddReviewWithInvalidRating()` dans `ReviewTest`

Ce que doit faire le test :
- Envoyer un commentaire avec la note 25
- Vérifier que le formulaire est toujours ouvert et qu'il affiche "La note doit être au maximum de 20"


#### Exercice 4.4 : Lire un commentaire en entier


Sur les cartes de commentaire, seul un extrait est affiché. Un clic sur l'extrait affiche le texte complet.

- **Consigne** : Créer un test `testReadFullReview()` dans `ReviewTest`

Ce que doit faire le test :
- Se connecter et ouvrir la fiche d'un jeu
- Vérifier que le texte complet du premier commentaire n'est pas affiché, et retenir son extrait
- Cliquer sur l'extrait
- Vérifier que le texte complet est affiché et qu'il est plus long que l'extrait


#### Exercice 4.5 : Les listes déroulantes


- **Consigne** : Créer une classe `NewGameTest` dans le package `tests`, et un test `testSelectGameFields()`

Ce que doit faire le test :
- Se connecter avec `admin` et ouvrir le formulaire d'ajout de jeu
- Choisir le genre "RPG", la classification "PEGI 16" et l'éditeur "Nintendo"
- Vérifier, pour chacune des listes, que l'option sélectionnée est la bonne


#### Exercice 4.6 : La sélection multiple


- **Consigne** : Créer un test `testSelectPlatforms()` dans `NewGameTest`

Ce que doit faire le test :
- Sur le formulaire d'ajout de jeu, sélectionner les plateformes "PC", "PS5" et "Switch"
- Vérifier que 3 plateformes sont sélectionnées
- Désélectionner "PS5" et vérifier qu'il en reste 2
- Vérifier que le champ texte au-dessus de la liste affiche les plateformes choisies


#### Exercice 4.7 : Formulaire de jeu incomplet


- **Consigne** : Créer un test `testCreateGameWithoutPlatform()` dans `NewGameTest`

Ce que doit faire le test :
- Remplir le nom, la date de sortie et la description, sans choisir de plateforme
- Valider le formulaire
- Vérifier que le message "Choisissez au moins une plateforme" s'affiche


#### Exercice 4.8 : Liste des jeux


- **Consigne** : Créer une classe `GameListTest` dans le package `tests`, et un test `testGamesFirstPage()`

Ce que doit faire le test :
- Se connecter et ouvrir la liste des jeux
- Vérifier que 6 jeux sont affichés et que le texte de pagination est "page 1 sur 4"
- Vérifier que le premier jeu est le plus récent : "Counter Strike 2"


#### Exercice 4.9 : Pagination


- **Consigne** : Créer un test `testGamesPagination()` dans `GameListTest`

Ce que doit faire le test :
- Aller à la page suivante et vérifier "page 2 sur 4"
- Aller à la dernière page, vérifier "page 4 sur 4" et qu'il ne reste que 3 jeux
- Vérifier que les liens "suivant" et "dernière page" n'existent plus


#### Exercice 4.10 : Tri


- **Consigne** : Créer un test `testSortGamesByName()` dans `GameListTest`

Ce que doit faire le test :
- Trier les jeux par nom, ordre croissant
- Vérifier que le premier jeu est "Anno 1800"
- Vérifier que les 6 noms affichés sont bien dans l'ordre alphabétique
- Réinitialiser les filtres et vérifier qu'on retrouve "Counter Strike 2" en premier


#### Exercice 4.11 : Fiche d'un jeu


- **Consigne** : Créer une classe `GameTest` dans le package `tests`, et un test `testGameDetails()`

Ce que doit faire le test :
- Ouvrir la fiche de "The witcher III" depuis la liste des jeux (pas directement par son URL)
- Vérifier l'éditeur ("CD Projekt Red"), le genre ("RPG") et la date de sortie ("18/01/2017")
- Vérifier qu'au moins une plateforme est listée


###  Partie 5 : Modération et profil


#### Exercice 5.1 : Une pop-up JavaScript


- **Consigne** : Créer une classe `ModerationTest` dans le package `tests`, et un test `testCancelReviewDeletion()`

Ce que doit faire le test :
- Se connecter avec `admin`
- Afficher uniquement les commentaires "À modérer"
- Retenir le nombre de commentaires affichés
- Cliquer sur "Refuser" sur le premier commentaire
- Vérifier le texte de la pop-up : "Supprimer définitivement ce commentaire ?"
- Cliquer sur "Annuler", puis vérifier que le nombre de commentaires n'a pas changé


#### Exercice 5.2 : Accepter un commentaire


- **Consigne** : Créer un test `testAcceptReview()` dans `ModerationTest`

Ce que doit faire le test :
- Se connecter avec `admin` et afficher les commentaires "À modérer"
- Accepter le premier commentaire
- Vérifier le message "Le commentaire a bien été modéré !"


#### Exercice 5.3 : Ce que voit chaque rôle


- **Consigne** : Créer un test `testGamerCannotModerate()` dans `ModerationTest`

Ce que doit faire le test :
- Se connecter avec `jacklynhyde`
- Vérifier que la liste déroulante de modération et le lien d'export Excel n'existent pas sur la page d'accueil
- Ouvrir le formulaire d'ajout de jeu et vérifier que l'accès est refusé


#### Exercice 5.4 : Profil d'un joueur


- **Consigne** : Créer un test `testGamerProfile()` dans `GameTest`

Ce que doit faire le test :
- Se connecter avec `jacklynhyde` et cliquer sur son pseudo en haut à droite
- Vérifier que le pseudo affiché dans le titre est "jacklynhyde" et que l'âge est affiché
- Vérifier que tous les commentaires affichés sont rédigés par "jacklynhyde"


###  Partie 6 : Faire le ménage


#### Exercice 6.1 : Relire ses tests


- **Consigne** : Relire toutes les classes du package `tests` et vérifier qu'elles respectent les règles du POM

Dans les tests :
- aucun `By`, `findElement`, `WebDriverWait`, `ExpectedConditions` ni `Thread.sleep`
- aucune URL écrite en dur, sauf dans les pages
- aucune assertion sur un élément technique (sélecteur, attribut HTML) : le test ne manipule que des méthodes de pages


#### Exercice 6.2 : Supprimer le code du jour 1


- **Consigne** : Vérifier que chaque test du jour 1 a son équivalent dans le package `tests`, puis supprimer les anciennes classes
- Lancer tous les tests avec `mvn test` : ils doivent tous passer


###  Partie 7 : Nouveaux tests


Les tests suivants s'écrivent directement en POM. Les pages fournies contiennent les méthodes nécessaires : relisez-les avant de vous lancer.


#### Exercice 7.1 : Recherche paramétrée


- **Consigne** : Créer un test `testSearchResultsCount()` dans `SearchTest`, exécuté une fois par ligne du tableau ci-dessous

| Recherche | Nombre de résultats |
|-----------|---------------------|
| `craft`   | 4                   |
| `pok`     | 2                   |
| `fps`     | 4                   |
| `rpg`     | 5                   |
| `zzz`     | 0                   |

Un seul test, une seule méthode : renseignez-vous sur `@ParameterizedTest` de JUnit 5.


#### Exercice 7.2 : Une base dédiée aux tests


Les tests qui suivent créent des jeux. Chaque jeu créé ajoute une carte à la liste des jeux et finit par faire échouer `GameListTest` (nombre de pages, nombre de jeux sur la dernière page). Et des tests ne doivent jamais tourner sur la base de développement.

Le projet est déjà prêt pour cela :
- `src/test/resources/application-test.properties` fait pointer l'application sur une base `db_momentjeux_test`, sur le port `8082`
- `BaseTest` démarre l'application avec ce profil (`@SpringBootTest` et `@ActiveProfiles("test")`) : elle démarre une seule fois, au lancement de la suite
- `make db-test` supprime la base de test, la recrée et y importe `db_moment-jeux.sql`

- **Consigne** : Lire ces trois éléments et vérifier, au lancement de la suite, que le log de Spring affiche le profil `test`
- **Consigne** : Créer une classe `TestData` dans un nouveau package `data`, avec une méthode `deleteGame(String slug)` qui supprime un jeu et son image téléversée s'il en a une

Règles à respecter à partir de maintenant :
- avant de lancer la suite, la base de test est remise à zéro avec `make db-test`
- un test qui crée un jeu le supprime à la fin, **même s'il échoue**
- les paramètres de connexion à la base ne sont écrits qu'à un seul endroit : `TestData` les lit dans `application-test.properties`

La suppression d'un jeu doit respecter les clés étrangères : regardez dans `db_moment-jeux.sql` quelles tables font référence à la table `game`.


#### Exercice 7.3 : Créer un jeu


- **Consigne** : Créer un test `testCreateGame()` dans `NewGameTest`

Ce que doit faire le test :
- Se connecter avec `admin` et remplir entièrement le formulaire d'ajout de jeu, avec un nom unique
- Vérifier qu'on arrive sur la fiche du jeu avec le message "Jeu créé avec succès !"
- Vérifier que le nom, l'éditeur, le genre, la date de sortie et les plateformes affichés sont ceux saisis


#### Exercice 7.4 : Retrouver le jeu créé


- **Consigne** : Créer un test `testCreatedGameIsSearchable()` dans `NewGameTest`

Ce que doit faire le test :
- Créer un jeu comme dans l'exercice précédent
- Le rechercher avec la barre de recherche et vérifier qu'il apparaît dans les résultats
- Cliquer dessus et vérifier qu'on arrive sur sa fiche


#### Exercice 7.5 : Téléverser une image


- **Consigne** : Créer un test `testUploadGameImage()` dans `NewGameTest`

Ce que doit faire le test :
- Créer un jeu, puis cliquer sur l'icône de téléversement à côté de son nom
- Envoyer une image placée dans `src/test/resources`
- Vérifier le message "Image téléversée avec succès !"
- Vérifier que l'image affichée sur la fiche du jeu est bien celle téléversée

`uploadImage()` de `UploadImagePage` attend un `Path` : passez-lui le chemin de l'image placée dans `src/test/resources`, par exemple `Path.of("src/test/resources/images/cover.jpg")`.


#### Exercice 7.6 : Du commentaire à la modération


- **Consigne** : Créer un test `testReviewIsModerated()` dans `ModerationTest`

La fiche d'un jeu n'affiche que les commentaires déjà modérés. Un commentaire en attente n'est visible que sur la page d'accueil : par son auteur, et par les modérateurs.

Ce que doit faire le test :
- Se connecter avec `jacklynhyde` et ajouter sur "Portal 2" un commentaire dont la description est unique
- Sur la page d'accueil, vérifier que ce commentaire apparaît en premier, avec la mention "En attente de moderation"
- Vérifier qu'il n'apparaît pas sur la fiche de "Portal 2"
- Se déconnecter, puis se connecter avec `admin`
- Sur la page d'accueil, vérifier que ce commentaire apparaît en premier, et l'accepter
- Ouvrir la fiche de "Portal 2" et vérifier que le commentaire y apparaît en premier, avec la mention "Modéré par admin"


#### Exercice 7.7 : Commentaires modérés


- **Consigne** : Créer un test `testFilterModeratedReviews()` dans `ModerationTest`

Ce que doit faire le test :
- Se connecter avec `admin` et afficher uniquement les commentaires "Modérés"
- Vérifier que tous les commentaires affichés portent la mention "Modéré par"
- Afficher les commentaires "À modérer" et vérifier qu'aucun ne porte cette mention


#### Exercice 7.8 : Trier les commentaires par note


- **Consigne** : Créer une classe `HomeTest` et un test `testSortReviewsByRating()`

Ce que doit faire le test :
- Se connecter avec `admin` et trier les commentaires par note décroissante
- Vérifier que les notes affichées sont bien dans l'ordre décroissant
- Trier par note croissante et faire la même vérification


#### Exercice 7.9 : Le fil d'Ariane


- **Consigne** : Créer un test `testBreadcrumb()` dans `GameTest`

Ce que doit faire le test :
- Ouvrir la fiche de "Elden Ring"
- Vérifier que le dernier élément du fil d'Ariane est "Les commentaires", et que celui qui le précède est "Elden Ring"
- Cliquer sur "Les jeux" et vérifier qu'on arrive sur la liste des jeux
- Cliquer sur "Accueil" et vérifier qu'on arrive sur la page d'accueil


#### Exercice 7.10 : Les commentaires d'un jeu


- **Consigne** : Créer un test `testGameReviewsPagination()` dans `GameTest`

Ce que doit faire le test :
- Ouvrir la fiche de "Minecraft"
- Vérifier que 6 commentaires sont affichés et que la pagination indique plusieurs pages
- Aller à la page suivante et vérifier que la pagination indique la page 2
- Vérifier qu'on est toujours sur la fiche de "Minecraft"


#### Exercice 7.11 : Les avis les mieux notés


- **Consigne** : Créer un test `testBestReviewLink()` dans `FooterTest`

Ce que doit faire le test :
- Se connecter et cliquer sur le premier lien de "Les avis les mieux notés"
- Sur le nouvel onglet, vérifier que l'URL se termine par `#game-reviews`
- Vérifier que le nom du jeu affiché correspond au lien cliqué


## Jour 3 : rapports avec Allure et CI/CD


### Contexte


Vous intégrez Allure au projet pour obtenir un rapport HTML lisible, puis vos tests passent en CI : ils tournent tout seuls à chaque push sur GitHub, et le rapport est publié en ligne.


Après chaque partie, lancez les tests puis consultez le rapport publié sur [GitHub Pages](https://loxime.github.io/hesias_4SEL/).


###  Partie 1 : Installer Allure


#### Exercice 1.1 : Les dépendances


- **Consigne** : Ajouter dans le `pom.xml` les deux dépendances : `allure-junit5` et `aspectjweaver`

La version d'AspectJ ne doit pas être écrite : elle est fournie par Spring Boot.


#### Exercice 1.2 : Configurer Surefire


- **Consigne** : Ajouter le plugin `maven-surefire-plugin` pour :
  - charger l'agent AspectJ au lancement des tests
  - écrire les résultats dans `target/allure-results`

Attention, le chemin du `-javaagent` doit tenir sur une seule ligne dans le `pom.xml`


#### Exercice 1.3 : Le plugin Allure


- **Consigne** : Ajouter le plugin `allure-maven`, qui fournit la commande `mvn allure:report`


#### Exercice 1.4 : Premier rapport


- **Consigne** : Lancer `mvn clean test` et vérifier que le dossier `target/allure-results` contient bien des fichiers
- **Consigne** : Générer le rapport avec `make allure-report` et consulter le rapport publié sur [GitHub Pages](https://loxime.github.io/hesias_4SEL/)
- **Consigne** : Compléter le `.gitignore`, les résultats d'Allure ne doivent pas être versionnés

Faites un tour dans le rapport : la page d'accueil, les onglets Suites et Graphs, et le détail d'un test.

Soucis entre WSL et Windows :

- Depuis WSL :
```
python3 -m http.server 9090 --bind 0.0.0.0 -d target/site/allure-maven-plugin
```
- Voir le rapport à l'adresse : http://172.18.42.240:9090/#


Autre possibilité :
```bash
JAVA_TOOL_OPTIONS="-Djava.net.preferIPv4Stack=true" mvn allure:serve
```


###  Partie 2 : Annoter les tests


#### Exercice 2.1 : Les fonctionnalités


- **Consigne** : Annoter chaque classe de test avec `@Feature`

| Classe                          | `@Feature`           |
|---------------------------------|----------------------|
| `LoginTest`                     | "Connexion"          |
| `RegisterTest`                  | "Inscription"        |
| `HomeTest`                      | "Page d'accueil"     |
| `SearchTest`                    | "Recherche"          |
| `FooterTest`                    | "Footer"             |
| `GameListTest`, `GameTest`      | "Catalogue des jeux" |
| `NewGameTest`                   | "Ajout d'un jeu"     |
| `ReviewTest`                    | "Commentaires"       |
| `ModerationTest`                | "Modération"         |


#### Exercice 2.2 : Stories, descriptions et criticité


- **Consigne** : Annoter chaque test de `LoginTest` et `ReviewTest` avec `@Story`, `@Description` et `@Severity`

La story s'écrit du point de vue de l'utilisateur : "Un joueur ajoute un commentaire sur un jeu", pas "Test du formulaire de commentaire". Plusieurs tests peuvent avoir la même story. La description, c'est une phrase pour dire ce que vérifie le test.

Pour la criticité, on reprend la grille du cours :

| Niveau     | Quand ?                        | Dans `LoginTest` et `ReviewTest`                              |
|------------|--------------------------------|---------------------------------------------------------------|
| `BLOCKER`  | Plus rien n'est utilisable     | Se connecter avec un compte valide                            |
| `CRITICAL` | Une fonctionnalité principale  | Ajouter un commentaire                                        |
| `NORMAL`   | Un cas d'erreur ou secondaire  | Mauvais identifiants, note invalide, déconnexion              |
| `MINOR`    | Un défaut d'affichage          | Le message qui disparaît, lire un commentaire en entier       |
| `TRIVIAL`  | Un détail de présentation      | Placeholder, type d'un champ, titre de la page                |

Astuce : mettez le niveau le plus courant sur la classe, et ne le précisez sur un test que s'il est différent.


#### Exercice 2.3 : Vérifier le rapport


- **Consigne** : Régénérer le rapport et aller dans l'onglet Behaviors

Chaque test doit être rangé sous sa fonctionnalité, et sous sa story pour `LoginTest` et `ReviewTest`. Jetez aussi un oeil à la répartition par criticité dans l'onglet Graphs.


###  Partie 3 : Les étapes


Les classes Page vous ont été données au jour 2, c'est a vous d'y ajouter les étapes.


#### Exercice 3.1 : Les étapes de la connexion


- **Consigne** : Dans `LoginPage`, annoter avec `@Step` les méthodes `open()`, `loginAs()`, `loginWithEnter()` et `loginExpectingError()`

Les libellés sont en français, et vous pouvez y mettre les paramètres de la méthode entre accolades, par exemple `@Step("Se connecter avec \"{login}\"")`.

Dans le détail d'un test de connexion, chaque action doit maintenant apparaitre comme une étape. Si rien ne s'affiche, revoyez la config d'AspectJ de la partie 1.


#### Exercice 3.2 : Les données sensibles


- **Consigne** : Dans le rapport, ouvrir l'étape "Se connecter" et regarder ses paramètres

Le mot de passe est en clair... Un rapport peut circuler, même sur une base de test on ne laisse pas trainer un mot de passe.

- **Consigne** : Masquer le mot de passe dans les trois méthodes de connexion, et vérifier dans le rapport qu'il n'est plus visible


#### Exercice 3.3 : Les étapes d'un commentaire


- **Consigne** : Dans `GamePage`, annoter avec `@Step` les méthodes `open()`, `openReviewForm()` et `addReview()`
- **Consigne** : Ouvrir le détail de `testAddReview()` dans le rapport : on doit pouvoir comprendre le scénario juste en lisant les étapes, sans regarder le code

Sinon, retravaillez vos libellés.


###  Partie 4 : Capture en cas d'échec


#### Exercice 4.1 : La capture d'écran


- **Consigne** : Dans `BaseTest`, ajouter une capture d'écran au rapport quand un test échoue

La capture doit être prise avant que le navigateur soit fermé, donc pas dans le `@AfterEach`.


#### Exercice 4.2 : Provoquer un échec


- **Consigne** : Faire échouer temporairement deux tests, de deux façons différentes :
  - une assertion fausse (un mauvais texte attendu par exemple)
  - un sélecteur qui ne trouve rien (modifiez un `By` dans une page)

Dans le rapport, vérifiez que les deux tests ont bien leur capture d'écran, et qu'un test qui passe n'en a pas. Pensez à remettre les tests en état après !


###  Partie 5 : La CI


Vos tests doivent maintenant tourner tout seuls a chaque push sur GitHub, et le rapport Allure doit être publié en ligne. Tout est dans le cours, sauf le démarrage de la base de test : il vous est donné à l'exercice 5.3.


#### Exercice 5.1 : Le mode headless


- **Consigne** : Modifier `BaseTest` pour que Chrome démarre en mode headless quand la variable d'environnement `HEADLESS` vaut `true`

Lancez toute la suite en headless depuis votre machine, elle doit passer entièrement. Un problème se corrige beaucoup plus vite en local qu'en CI !


#### Exercice 5.2 : Le dépôt GitHub


- **Consigne** : Pousser le projet sur un dépôt GitHub personnel **public**

GitHub Pages n'est gratuit que sur un dépôt public. Vérifiez au passage que le dossier `target` n'est pas versionné.


#### Exercice 5.3 : Le workflow


- **Consigne** : Créer le workflow `.github/workflows/selenium.yml`, qui se lance à chaque push sur `main` et à la main depuis l'onglet Actions
- **Consigne** : Le workflow récupère le code, installe Java 25 et Chrome, démarre la base de test, puis lance les tests en headless

Pas besoin de démarrer l'appli, ce sont vos tests qui la démarrent (`@SpringBootTest` dans `BaseTest`). Il faut juste la base de test, ajoutez cette étape avant le lancement des tests :

```yaml
      - name: Démarrer la base de test
        run: |
          make up
          make db-test
```

Poussez, et suivez l'exécution dans l'onglet Actions jusqu'à ce qu'elle passe au vert.


#### Exercice 5.4 : Publier le rapport


- **Consigne** : Autoriser le workflow à écrire dans le dépôt, avant de publier quoi que ce soit
- **Consigne** : Compléter le workflow pour générer le rapport Allure et le publier sur la branche `gh-pages`, même quand des tests échouent
- **Consigne** : Une fois la première exécution terminée, configurer GitHub Pages sur la branche `gh-pages`

Ne créez pas la branche `gh-pages` vous même, c'est le workflow qui la crée au premier déploiement. Le rapport doit être accessible à l'adresse `https://<compte>.github.io/<dépôt>/`.


#### Exercice 5.5 : Un échec en ligne


- **Consigne** : Faire échouer volontairement un test, puis pousser

Vérifiez que :
- le workflow est rouge
- le rapport est quand même publié, avec la capture d'écran du test en échec
- le graphique Trend affiche plusieurs exécutions

Pensez à remettre le test en état après !


## Jour 4 : tests en parallèle et Selenium Grid


### Contexte


Votre suite tourne en CI, mais un test après l'autre, et toujours sur Chrome : plus vous écrivez de tests, plus elle est longue. Aujourd'hui, vous la faites tourner en parallèle, d'abord sur votre machine, puis sur une Selenium Grid dans Docker, avec Chrome et Firefox, et enfin dans votre workflow GitHub Actions.

Le parallèle se configure dans JUnit 6, sans changer de framework : `@SpringBootTest`, Allure et votre workflow restent en place.

Avant chaque lancement de la suite complète, la base de test est remise à zéro avec `make db-test`.


###  Partie 1 : Le parallèle en local


#### Exercice 1.1 : Le point de départ


- **Consigne** : Lancer toute la suite avec `mvn test`, sans parallélisme, et noter sa durée dans un tableau à la fin du `README.md`

Cette mesure sert de référence pour toute la journée.


#### Exercice 1.2 : Activer le parallèle


- **Consigne** : Créer le fichier `src/test/resources/junit-platform.properties` pour exécuter en parallèle les classes et les méthodes de test, sur 2 threads

Lancez toute la suite : deux Chrome s'ouvrent en même temps. Notez la nouvelle durée dans le tableau, puis ouvrez l'onglet Timeline du rapport Allure : on y voit les tests se chevaucher.


#### Exercice 1.3 : Un navigateur par test


Le champ `driver` de `BaseTest` n'a rien de particulier, et pourtant deux tests qui tournent en même temps n'utilisent jamais le même navigateur.

- **Consigne** : Expliquer pourquoi dans un commentaire au-dessus du champ `driver`
- **Consigne** : Vérifier dans la console que l'application Spring n'a démarré qu'une seule fois, et expliquer pourquoi dans un commentaire au-dessus de `@SpringBootTest`

Indice : pour exécuter les tests de `LoginTest`, combien d'objets `LoginTest` JUnit crée-t-il ?


#### Exercice 1.4 : Les tests qui ne supportent pas le parallèle


- **Consigne** : Passer à 4 threads, puis lancer la suite trois fois de suite, en remettant la base à zéro avant chaque lancement
- **Consigne** : Lister dans le `README.md` les tests qui échouent alors qu'ils passent quand on les lance seuls, avec pour chacun la cause de l'échec

Rappel du cours : un test qui échoue "parfois" est un bug du test. Le relancer n'est pas une correction.

Pistes : les tests qui prennent "le premier commentaire" de la page d'accueil, ceux qui comptent des commentaires, des jeux ou des pages, ceux qui créent des jeux, et ceux qui fabriquent une valeur unique avec `System.currentTimeMillis()`.


#### Exercice 1.5 : Corriger


- **Consigne** : Corriger chacun des tests listés à l'exercice précédent

Dans l'ordre de préférence :
1. rendre le test indépendant des autres : des données vraiment uniques, et retrouver son propre commentaire par sa description plutôt que de prendre le premier de la liste
2. sinon, empêcher les tests concernés de tourner en même temps avec `@ResourceLock`. Renseignez-vous sur son paramètre `mode` : des tests qui lisent une donnée peuvent tourner ensemble, pas pendant qu'un autre la modifie
3. en dernier recours seulement, faire tourner une classe seule avec `@Isolated`

Chaque `@ResourceLock` ou `@Isolated` est justifié par un commentaire. Ajoutez dans les pages les méthodes dont vous avez besoin.

La suite doit passer trois fois de suite sur 4 threads.


#### Exercice 1.6 : Mesurer le gain


- **Consigne** : Compléter le tableau du `README.md` avec la durée de la suite sur 1, 2, 4 et 6 threads

À partir de combien de threads le gain devient-il négligeable ? Expliquez pourquoi sous le tableau.

- **Consigne** : Pousser, et vérifier que le workflow GitHub Actions passe toujours au vert, maintenant que les tests y tournent aussi en parallèle


###  Partie 2 : Selenium Grid avec Docker


#### Exercice 2.1 : Démarrer la Grid


- **Consigne** : Créer un fichier `grid.yaml`, séparé du `compose.yaml` de l'application, qui démarre une Grid composée d'un hub et d'un nœud Chrome offrant 2 sessions
- **Consigne** : Ajouter au `Makefile` deux cibles `grid-up` et `grid-down`

Ouvrez la console de la Grid sur http://localhost:4444 : le nœud Chrome doit y apparaître, avec ses 2 places libres.


#### Exercice 2.2 : Le driver distant


- **Consigne** : Modifier `BaseTest` pour qu'il utilise un `RemoteWebDriver` quand la variable d'environnement `GRID_URL` est définie, et un `ChromeDriver` local sinon

Les options de Chrome que vous utilisez déjà (langue, alerte sur les mots de passe, headless) s'appliquent dans les deux cas, et la fenêtre a toujours une taille fixe de 1920 x 1080. Sans `GRID_URL`, la suite doit fonctionner exactement comme avant.


#### Exercice 2.3 : Atteindre l'application


- **Consigne** : Lancer `LoginTest` sur la Grid, sans parallélisme

Les tests échouent. Lisez l'erreur et la capture d'écran du rapport Allure : sur quelle page arrive le navigateur ?

- **Consigne** : Corriger, sans toucher au code des tests :
  - l'URL de l'application est lue dans la variable d'environnement `BASE_URL`, et vaut par défaut `http://localhost` suivi du port de `application-test.properties`
  - le nœud de la Grid doit pouvoir joindre votre machine

Tout est dans le cours, au chapitre sur la Grid.


#### Exercice 2.4 : Regarder un test tourner


- **Consigne** : Depuis la console de la Grid, regarder en direct le navigateur du nœud pendant l'exécution d'un test


#### Exercice 2.5 : Toute la suite sur la Grid


- **Consigne** : Lancer toute la suite sur la Grid, sur un seul thread

Plusieurs tests échouent alors qu'ils passent en local. Corrigez-les un par un, sans modifier le code des tests :

- `testUploadGameImage()` : le fichier à envoyer est sur votre machine, mais le navigateur tourne dans le conteneur et ne le trouve pas. Le cours montre comment le lui transmettre
- les tests qui remplissent un champ date : regardez dans la capture ce qui a été saisi. Sous Linux, l'option `--lang` ne suffit pas, Chrome lit aussi la langue dans la variable d'environnement `LANGUAGE` du système, ici celui du conteneur

Cherchez s'il y a d'autres tests dans le même cas.


#### Exercice 2.6 : La Grid en parallèle


- **Consigne** : Lancer la suite sur la Grid sur 4 threads, avec un seul nœud de 2 sessions

Que se passe-t-il pour les tests qui n'ont pas de place ? Regardez la console de la Grid pendant l'exécution, et retrouvez l'explication dans le cours (le trajet d'une requête).

- **Consigne** : Adapter la Grid pour offrir 4 sessions, puis compléter le tableau du `README.md` avec la durée sur la Grid avec 4 threads

Deux solutions sont possibles : plus de sessions sur un nœud, ou plus de nœuds. Comparez-les.


###  Partie 3 : Firefox


#### Exercice 3.1 : Un nœud Firefox


- **Consigne** : Ajouter un nœud Firefox à `grid.yaml`

Il doit pouvoir joindre l'application, comme le nœud Chrome. Vérifiez dans la console de la Grid que les deux nœuds apparaissent.


#### Exercice 3.2 : Choisir le navigateur


- **Consigne** : Modifier `BaseTest` pour choisir le navigateur avec la variable d'environnement `BROWSER` : `chrome` (valeur par défaut) ou `firefox`

Les options que vous passez à Chrome (langue, taille de la fenêtre, headless) ont leur équivalent pour Firefox : à vous de les trouver. L'alerte sur les mots de passe est propre à Chrome.

En local sans Grid, Firefox doit être installé sur votre machine : si ce n'est pas le cas, testez-le uniquement sur la Grid.


#### Exercice 3.3 : La suite sur Firefox


- **Consigne** : Lancer toute la suite sur la Grid avec Firefox, en parallèle

Les tests qui passent sur Chrome mais pas sur Firefox sont à corriger. La correction se fait dans les pages ou dans `BaseTest`, jamais en ajoutant dans un test un `if` sur le navigateur.

Commencez par les champs date : Firefox ne choisit pas leur format de la même façon que Chrome. Si vous ne trouvez pas de réglage fiable, rendez la saisie des dates indépendante de la langue du navigateur : la valeur d'un champ date est toujours au format `aaaa-mm-jj`, quelle que soit la façon dont il est affiché.


#### Exercice 3.4 : Le navigateur dans le rapport


- **Consigne** : Faire en sorte que le widget Environment de la page d'accueil du rapport Allure indique sur quel navigateur, et quelle version, la suite a tourné, ainsi que l'adresse de la Grid

L'information doit être produite automatiquement à chaque exécution, pas écrite à la main. Cherchez dans la documentation d'Allure d'où vient le contenu de ce widget.


###  Partie 4 : La Grid dans la CI


#### Exercice 4.1 : Un job sur la Grid


- **Consigne** : Ajouter au workflow `selenium.yml` un second job, qui démarre la base de test et la Grid avec `grid.yaml`, puis lance toute la suite sur la Grid, en parallèle

Ce job n'installe pas Chrome : les navigateurs sont dans les conteneurs. Les tests ne doivent démarrer qu'une fois la Grid prête à recevoir des sessions, et une pause d'une durée fixe n'est pas une solution acceptable.

Les deux jobs doivent tourner en même temps.


#### Exercice 4.2 : Les deux navigateurs


- **Consigne** : Exécuter le job Grid une fois avec Chrome et une fois avec Firefox, sans dupliquer le job

Renseignez-vous sur `strategy.matrix` dans la documentation de GitHub Actions. Un échec sur Firefox ne doit pas annuler l'exécution sur Chrome.


#### Exercice 4.3 : Les résultats de chaque navigateur


- **Consigne** : Faire en sorte que les résultats Allure de chaque exécution sur la Grid soient téléchargeables depuis la page du workflow, avec le nom du navigateur dans le nom de l'archive, y compris quand des tests ont échoué

Seul le premier job (sans Grid) continue à publier le rapport sur GitHub Pages. Expliquez en commentaire dans le workflow pourquoi trois jobs ne peuvent pas publier chacun leur rapport sur la branche `gh-pages`.


#### Exercice 4.4 : Comparer


- **Consigne** : Noter dans le tableau du `README.md` la durée de chacun des trois jobs, lue dans l'onglet Actions

Le job sur la Grid est-il plus rapide que le job local ? Expliquez pourquoi.


###  Partie 5 : Nouveaux tests


Ces tests s'écrivent en POM, annotés pour Allure. Ils doivent passer en local, et sur la Grid avec les deux navigateurs, en parallèle, sans `@Isolated`.


#### Exercice 5.1 : Valeurs limites de la note


- **Consigne** : Créer un test paramétré `testReviewRatingLimits()` dans `ReviewTest`

| Note   | Résultat attendu                                     |
|--------|------------------------------------------------------|
| `0`    | commentaire enregistré                               |
| `20`   | commentaire enregistré                               |
| `-0.5` | erreur "La note doit être au minimum de 0"           |
| `20.5` | erreur "La note doit être au maximum de 20"          |

Chaque cas doit apparaître séparément dans le rapport, avec la note dans son nom.


#### Exercice 5.2 : Refuser son propre commentaire


- **Consigne** : Créer un test `testRefuseReview()` dans `ModerationTest`

Ce que doit faire le test :
- Se connecter avec `jacklynhyde` et publier un commentaire dont la description est unique
- Se déconnecter, se connecter avec `admin` et afficher les commentaires "À modérer"
- Refuser ce commentaire-là, et pas le premier de la liste, puis confirmer dans la pop-up
- Vérifier le message "Le commentaire a bien été supprimé !" et que le commentaire n'apparaît plus


#### Exercice 5.3 : Un modérateur ne commente pas


- **Consigne** : Créer un test `testModeratorCannotAddReview()` dans `ReviewTest`

Ce que doit faire le test :
- Se connecter avec `admin` et ouvrir la fiche d'un jeu
- Vérifier que le bouton d'ajout de commentaire n'existe pas


#### Exercice 5.4 : S'inscrire avec un pseudo déjà pris


Pour ne pas révéler quels comptes existent, l'application affiche le même message de succès que le pseudo soit libre ou non.

- **Consigne** : Créer un test `testRegisterWithExistingNickname()` dans `RegisterTest`

Ce que doit faire le test :
- S'inscrire avec le pseudo `admin`, un nouvel email et un nouveau mot de passe
- Vérifier que le message "Votre compte a été créé avec succès !" s'affiche
- Vérifier qu'il est impossible de se connecter avec `admin` et ce nouveau mot de passe
- Vérifier que la connexion avec `admin` / `123` fonctionne toujours


#### Exercice 5.5 : Pas de script dans les commentaires


- **Consigne** : Créer un test `testReviewIsEscaped()` dans `ReviewTest`

Ce que doit faire le test :
- Se connecter avec un joueur et publier un commentaire dont la description est `<script>alert('xss')</script>Super jeu`, suivie d'un texte unique
- Vérifier qu'aucune pop-up JavaScript ne s'ouvre
- Sur la page d'accueil, afficher le texte complet de ce commentaire et vérifier qu'il contient la balise `<script>` en texte


#### Exercice 5.6 : Recherche insensible à la casse


- **Consigne** : Créer un test paramétré `testSearchIsCaseInsensitive()` dans `SearchTest`

Ce que doit faire le test :
- Rechercher "craft", puis "CRAFT" et "CrAfT"
- Vérifier que les recherches renvoient exactement les mêmes jeux, dans le même ordre


#### Exercice 5.7 : Retirer le filtre de genre


- **Consigne** : Créer un test `testRemoveGenreFilter()` dans `GameListTest`

Ce que doit faire le test :
- Ouvrir la liste des jeux filtrée sur le genre "FPS"
- Vérifier que 4 jeux sont affichés, tous de genre "FPS"
- Cliquer sur "Tous les genres" et vérifier que la pagination indique de nouveau 4 pages


#### Exercice 5.8 : Le plus ancien


- **Consigne** : Créer un test `testSortGamesByOldest()` dans `GameListTest`

Ce que doit faire le test :
- Trier les jeux par date de sortie croissante
- Vérifier que le premier jeu est "StarCraft II"
- Vérifier que les dates des jeux affichés sont dans l'ordre croissant


#### Exercice 5.9 : L'icône du modérateur


- **Consigne** : Créer un test `testModeratorIcon()` dans `LoginTest`

Ce que doit faire le test :
- Se connecter avec `admin` et vérifier que l'icône de modérateur est affichée à côté de son pseudo
- Se déconnecter, se connecter avec `jacklynhyde` et vérifier que l'icône n'est pas affichée


#### Exercice 5.10 : Aller aux commentaires


- **Consigne** : Créer un test `testGoToReviews()` dans `GameTest`

Ce que doit faire le test :
- Ouvrir la fiche d'un jeu et cliquer sur "Les commentaires" dans le fil d'Ariane
- Vérifier que l'URL se termine par `#game-reviews`
- Vérifier que le titre "Commentaires" est visible à l'écran
