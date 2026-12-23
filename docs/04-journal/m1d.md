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

## 3. Apparence (US-01a, US-01b) : modèle et persistance
- `core:model` :
  - `Appearance` : thème, palette, accord typographique, taille du texte (85 à 130 %, CA-01b.3), date du dernier changement ;
  - `ThemeMode`.
- La palette et l'accord sont gardés **par leur nom**. Le modèle ne connaît pas le design system : c'est l'écran qui confronte le nom aux palettes livrées.
- `core:domain` : l'interface `AppearanceStore`.
- `core:data` : `DataStoreAppearance`, un fichier par appareil (`appearance.preferences_pb`), daté à l'horloge injectée (R7).
  - Une valeur illisible, thème inconnu ou taille hors bornes, se lit comme la valeur par défaut de son champ.
  - Une mise à jour hors bornes est refusée, et rien n'est écrit.
- Tests : `AppearanceTest`, 4 tests sur un vrai fichier DataStore. Ils couvrent la relance de l'app et un fichier abîmé.

## 4. Bacs, boîte de mesure et porte de l'app (US-01 à US-03, CA-01.5)
- `core:model` :
  - `Tank`, `TankId`, `TankKind` (bâche, béton, plastique, étang, cage) ;
  - `TankShape` : rectangulaire, rond, ou volume connu. Les dimensions sont en centimètres, la hauteur est celle de l'eau.
  - `Farm` gagne l'espèce, le cycle déjà commencé et la boîte de mesure. Ces champs restent à `null` pour une ferme créée sans accueil.
- `core:domain` :
  - `TankRules` : le volume au litre (π d²/4 × h pour un bac rond), et les problèmes champ par champ (CA-02.4 : valeur ≤ 0, ou plus de 1 000 m³).
  - `CompleteWelcome` vérifie les réponses, enregistre, puis rend la ferme active.
  - `ResolveStart` est la porte de l'app : l'accueil tant qu'il n'y a ni ferme active ni bac, jamais pendant la lecture.
- `core:data` :
  - table `tank` ;
  - `RoomTankRepository` ;
  - `RoomFarmSetup` : la ferme et ses bacs en **une** transaction ; un bac refusé annule tout.
  - La purge d'une ferme emporte ses bacs.
  - Le schéma 1 est modifié sans migration, parce qu'aucun schéma n'est encore publié (`tests.md` §2.5).
- Gardes :
  - `DataRulesTest` connaît `TankWriteDao` ;
  - la lecture `tanks(farmId)` est exercée par `FarmIsolationTest` (deux fermes, puis purge de l'une).

### Table `tank` et modèle documenté (accord de la Coordination)
La Coordination a accepté que la table `tank` entre dans le schéma 1 sans migration : aucun schéma n'est publié, et le gel est prévu en M2. Elle a posé quatre conditions.

**1. La table suit le modèle documenté.** Le modèle (conception-produit §7) donne `Tank` (forme, dimensions, volume, type). ADR-006 en fait une entité de référence.
- Les colonnes :
  - `type` : bâche, béton, plastique, étang, cage (CA-02.3) ;
  - `shape` : rectangulaire, rond, ou volume connu ;
  - `lengthCm`, `widthCm`, `diameterCm`, `waterDepthCm` ;
  - `volumeLiters`, figé à l'enregistrement ;
  - `feedingMode` : `satiety` ou `calculated`, les codes de `meals.feedingModes` du pack.
- Elle porte aussi les colonnes communes d'une entité (ADR-006 §2) et `deletedAt`.
- **Écarts choisis :**
  - **Le mode d'alimentation est ajouté**, alors que le modèle ne le cite pas. CA-20b.1 le fixe par bac, le choisit à l'accueil, et le défaut du pack Clarias est « À satiété ». Sans cette colonne, M2 devrait refaire la table.
  - **Les dimensions sont en centimètres entiers.** Le document ne donne pas d'unité. Le centimètre suffit à l'arrondi de 0,1 m³ (CA-02.1) et évite tout nombre à virgule en base.
  - **Le nom du bac est une colonne.** Le modèle ne le cite pas, mais le PRD l'emploie partout (« Bac A »).
  - **Pas de colonne d'archivage.** ADR-006 prévoit l'archivage d'une entité citée, mais aucune table ne cite encore un bac : les lots arrivent en M2. La colonne arrivera avec le premier chemin qui l'écrit, avant le gel. Une colonne que rien n'écrit serait un contrôle qui ne peut pas échouer.
  - **Pas d'`occurredAt`**, comme pour `farm` (M1b) : une entité n'a pas d'heure de geste.

**2. Les gardes de M1b sont respectées :**
- `farmId` est obligatoire, avec une clé étrangère vers `farm` ;
- la lecture `tanks(farmId)` est filtrée par la ferme, et `FarmIsolationTest` l'exerce ;
- l'écriture passe seulement par `WriteScope.tankWrites`, avec sa ligne d'outbox, qui porte désormais le bac entier ;
- le fichier `schemas/.../1.json` est régénéré dans la même PR.

**3. Un vrai cas d'usage crée les bacs.** `CompleteWelcome` appelle `RoomFarmSetup`, qui appelle `insertTank` ; un bac ajouté ensuite passe par `TankRepository.add`. Le test de chaîne passe par `CompleteWelcome`. Il relit le type, la forme, le volume et le mode du bac, puis la ligne d'outbox telle que le serveur la recevra. Aucun test ne remplit la table directement.

**4. C'est dit dans la description de la PR.**

## 5. Test de chaîne sans doublure (`WelcomeChainTest`)
Il part d'une base vide et d'un fichier DataStore vide, avec les vrais dépôts et les vrais cas d'usage. Chaque étape est vérifiée sur ce que lit l'étape suivante :
1. Base vide : la porte ouvre l'accueil.
2. Accueil incomplet (aucun bac, boîte à 0 g) : il est refusé et rien n'est écrit.
3. Accueil complet : la porte lit la ferme active et ouvre Aujourd'hui.
4. La ferme et le bac sont relus par la porte et par les dépôts : espèce, boîte de 180 g, bac de 4 000 L.
5. Le scope de la ferme dans l'outbox porte `farm`, puis `tank`.
6. Relance sur le même fichier : Aujourd'hui s'ouvre sans repasser par l'accueil.

## 6. ViewModels d'E1 et d'Apparence (`feature:settings`)
- **`WelcomeCatalog`** (`core:domain`) et **`PackWelcomeCatalog`** (`core:packs`) : pays et espèces lus dans les packs embarqués (CA-01.2, CA-01.3). Ils sont testés sur les vrais packs : le Cameroun donne XAF, `fr` et Africa/Douala. `core:packs` dépend désormais de `core:domain`.
- **`WelcomeViewModel`** :
  - chaque question a sa réponse par défaut : premier pays, première espèce, cycle pas commencé, aucune boîte (CA-01.1) ;
  - une espèce provisoire est signalée (CA-01.4) ;
  - les problèmes ne s'affichent qu'après une tentative, puis suivent chaque correction ;
  - l'accueil complet est enregistré par `CompleteWelcome`, puis la ferme est rendue active.
- **`AppearanceViewModel`** :
  - chaque choix est enregistré aussitôt (CA-01b.4) ;
  - la taille est ramenée entre 85 et 130 % ;
  - un nom de palette ou d'accord qui ne désigne plus rien revient au défaut.
- **Tests :** 7 tests JVM.
  - Ils tournent sur une doublure du `FarmSetup` et de la ferme active, et sur un magasin d'apparence en mémoire.
  - L'enregistrement réel est éprouvé sans doublure par `WelcomeChainTest` et `AppearanceTest`.

## 7. Nom de la ferme, facultatif (décision de la Coordination)
- **Amendement de CA-01.1 dans `prd.md`.** Les 3 questions restent : pays, espèce, cycle. S'y ajoute le nom de la ferme, facultatif, que lit le splash (CA-00.1), et plus tard le reçu (CA-51.2). Le nom n'a pas de réponse par défaut, et c'est pourquoi il n'est pas obligatoire.
- **Modèle et base :** `Farm.name` et la colonne `farm.name` deviennent nullables. C'est encore le schéma 1, et le fichier exporté est régénéré.
- **`FarmRules`** (`core:domain`) :
  - le nom est nettoyé : espaces retirés ; vide ou absent, il devient `null` ;
  - `MAX_NAME_LENGTH` = 60 caractères.
  - `insertFarm` refuse un nom non nettoyé ou trop long. Aucun chemin d'écriture ne contourne donc la règle.
- **`ReadFarmName`** est ce que lit le splash : le nom de la ferme active, ou `null`.
- **Accueil :**
  - le champ commence vide et peut rester vide ;
  - un nom trop long donne `WelcomeProblem.FarmNameTooLong` ;
  - l'ancien `FarmNameBlank` disparaît.
- **Textes (R2, au tutoiement) :**
  - libellé, mention « Facultatif », aide et erreur dans `feature:settings` ;
  - nouvelle étape dans l'aide de l'accueil.
- **Test de chaîne, deux cas :**
  - Avec un nom : avant l'accueil, le splash ne lit rien ; au lancement suivant, il lit « Audrey Aqua Fish », nettoyé de ses espaces.
  - Sans nom : la ferme est créée et Aujourd'hui s'ouvre ; le nom est `null` en base et dans l'outbox ; au lancement suivant, le splash ne lit rien.
- **Écarts choisis :**
  - **La limite de 60 caractères vient de moi.** Le modèle de données ne fixe aucune longueur. Elle laisse un nom de raison sociale entier, et tient en deux lignes sur le splash avant l'ellipse (identite.md).
  - **Le nom manquera au reçu.** Le pack CM rend `farm_name` obligatoire sur un reçu (`receipt.fields.required`). Le parcours du reçu (M3) devra donc demander le nom s'il manque, avant le premier reçu.

## Non vérifié à ce stade
- La règle « chaque article cite au moins un écran » (tests.md §2.2) n'est **pas encore appliquée**. Les routes de l'accueil, des paramètres, de la recherche et de l'aide n'existent pas encore : elles arrivent avec leurs écrans, après M1c. Seul l'article Aujourd'hui cite un écran. La règle sera activée avec les routes.
- `feature:help` n'est encore importé par aucun module : `composeApp` le branchera avec les écrans.
- Langue anglaise : aucune ressource. M1 ne livre que le français.
- La garde de la recherche (les actions et les réglages du registre ont leur article) n'est pas encore écrite : aucun contributeur d'actions ou de réglages n'existe encore.
- La performance de la recherche (≤ 50 ms par frappe) n'est pas mesurée.
- Le fichier d'apparence n'est pas encore dans la sauvegarde : la sauvegarde arrive plus tard (ADR-015 §3).
- Le test de chaîne s'arrête à ce que lit la porte et aux dépôts. Les ViewModels d'E1 et l'écran Aujourd'hui ne sont pas encore dans la chaîne ; ils y entreront avec les écrans.
- L'espèce « données provisoires » (CA-01.4) n'est pas exercée : un seul pack espèce est embarqué (Clarias), avec le statut `complete`.
- Le mode d'alimentation par bac (CA-20b.1) est enregistré et relu, mais le défaut « À satiété » est écrit dans `TankDraft` au lieu d'être lu dans `meals.defaultMode` du pack. Les horaires préréglés (CA-20b.2) arrivent en M2.
- Le nom de la ferme n'a ni écran ni paramètre de ferme pour l'ajouter plus tard : les deux arrivent avec les écrans.
- Les ViewModels ne sont pas encore dans le graphe Koin : ils y entreront avec les écrans.
