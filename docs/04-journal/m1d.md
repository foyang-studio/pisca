# Journal de M1d : accueil E1, Apparence, recherche unique et aide

Branche `m1d/accueil-recherche`, PR brouillon #20.

## 1. Recherche unique : l'index en mémoire (ADR-013)
- Code : `core:domain`, package `search`.
  - `SearchContributor` : le registre.
  - `SearchIndex` : le contenu fixe.
  - `SearchEngine` : la fusion avec les `DataSearchSource`.
- **Écart consigné dans ADR-013 §1 :** les accents sont retirés par une table, et non par une décomposition Unicode, parce que Kotlin commun n'a pas de `Normalizer`.
- Tests : 15 tests JVM (`SearchTextTest`, `SearchIndexTest`).

## 2. Aide des écrans de M1 (US-05)
- Le module `feature:help` porte six articles : Aujourd'hui, Configurer ta ferme, Décrire un bac, Étalonner ta boîte, Apparence, Recherche.
  - Le texte est dans `composeResources/values/help_*.xml`, une chaîne par paragraphe (R2, CA-05.4).
  - L'index est en Kotlin : `HelpArticles`, `HelpArticle`.
  - `HelpSearchContributor` met les articles dans le groupe Aide de la recherche.
- `SettingKey` (dans `core:model`) liste les réglages livrés : Thème, Palette, Police, Taille du texte.
- **Garde CA-05.3** (`konsist`, `HelpRulesTest`) : toute `Route` et toute `SettingKey` doivent être citées par `HelpArticles`.
  - Preuve qu'elle mord, en local : on a ajouté `SettingKey.Language` et `Route.Probe`, puis on les a retirés. Sortie :
    ```
    Réglages sans article d'aide (CA-05.3) : [Language]
    Écrans sans article d'aide (CA-05.3) : [Probe]
    ```
- **Second test** (`HelpArticlesTest`, 6 tests) :
  - les renvois existent, de 1 à 3 par article ;
  - chaque article a 2 à 4 étapes ;
  - chaque texte existe en français et n'est pas vide ;
  - les articles entrent dans la recherche.

## Non vérifié à ce stade
- La règle « chaque article cite au moins un écran » (tests.md §2.2) n'est **pas encore appliquée**. Les routes de l'accueil, des paramètres, de la recherche et de l'aide n'existent pas encore : elles arrivent avec leurs écrans, après M1c. Seul l'article Aujourd'hui cite un écran. La règle sera activée avec les routes.
- `feature:help` n'est encore importé par aucun module : `composeApp` le branchera avec les écrans.
- Langue anglaise : aucune ressource. M1 ne livre que le français.
- La garde de la recherche (les actions et les réglages du registre ont leur article) n'est pas encore écrite : aucun contributeur d'actions ou de réglages n'existe encore.
- La performance de la recherche (≤ 50 ms par frappe) n'est pas mesurée.
