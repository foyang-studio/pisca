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
  - **Le nom manquera au reçu.** Le pack CM rend `farm_name` obligatoire sur un reçu (`receipt.fields.required`). CA-51.7, ajouté au PRD, oblige le parcours du reçu (M3) à le demander avant d'émettre.

## 8. Premiers constats de la Revue sur la #20
**1. La ferme orpheline.**
- **Le défaut :** la ferme était écrite dans Room, puis rendue active dans DataStore. Un arrêt entre les deux laissait une ferme créée mais pas active, et l'accueil en créait une seconde au redémarrage.
- **La correction :** la ferme active vit désormais dans la base, colonne `installation.activeFarmId`.
  - La table `installation` est propre à l'appareil, donc sans `farmId` ; c'est une exception déjà admise.
  - `RoomFarmSetup` écrit la ferme, ses bacs et la ferme active dans une seule transaction.
  - « Accueil terminé » n'est pas une colonne à part : c'est une ferme active qui a au moins un bac (`ResolveStart`), et ces trois éléments sont écrits ensemble.
- **Écart avec la demande de la Coordination :** je n'ai pas gardé DataStore comme cache.
  - Chaque lecture vérifie dans la base que la ferme existe encore (ferme purgée), donc un cache n'épargnerait aucune lecture.
  - Il serait aussi une seconde source à tenir d'accord.
  - `DataStoreActiveFarm` est remplacé par `RoomActiveFarm`, et l'ADR-015 §1 porte la note d'écart.
  - Aucune version n'a été remise : aucun fichier `active_farm.preferences_pb` n'existe à migrer.
- **Lecture séparée de l'écriture :** l'activation passe par `WriteScope.activateFarm`, sans ligne d'outbox, car c'est un état de l'appareil qui ne part pas au serveur. La lecture passe par un DAO de lecture à part, `ActiveFarmDao`.
  - La garde `DataRulesTest` avait refusé une première version, où `RoomActiveFarm` lisait par `DeviceDao`, qui est un DAO d'écriture.
- **Le test de chaîne :**
  - Un déclencheur SQLite fait échouer l'activation, après l'écriture de la ferme et du bac, dans la même transaction.
  - Au redémarrage, il n'y a ni ferme, ni bac, ni outbox, et la porte rouvre l'accueil.
  - Le second accueil crée **une** ferme, qui est active.
  - Après un arrêt juste après l'accueil, la même ferme seule s'ouvre sur Aujourd'hui.
- **La violation volontaire :** j'ai remis l'activation dans une seconde écriture, séparée. Le test échoue alors : « expected [0, 0, 0] but was [1, 1, 2] » (ferme orpheline, son bac et 2 lignes d'outbox). Le code a ensuite été restauré.

**2. Un enregistrement raté laissait l'écran bloqué.**
- `WelcomeUiState.saveFailed` passe à vrai, les réponses restent, et un nouvel appel à `submit()` réessaie.
- La panne est remise à `onSaveFailure`, que l'app reliera au journal de plantage local. Elle n'est donc pas perdue, comme detekt l'exigeait (`SwallowedException`).
- La capture générique porte une suppression motivée : les types d'erreur du stockage vivent dans `core:data`. L'annulation de la coroutine est relancée.
- Le message et le bouton « Réessayer » sont dans les ressources.
- Un test joue une panne, puis vérifie que le second essai réussit.

**3. La boîte de mesure reste une colonne de `farm`.**
- Le modèle de données (conception-produit §3 et §7) n'en fait pas une entité : c'est une unité réglée, « 1 boîte = 180 g ».
- US-03 parle d'une seule boîte par ferme.
- Si une boîte par granulé devenait nécessaire (180 g de 6 mm ne pèsent pas autant que 180 g de 2 mm), il faudrait une table. Aucun document ne le demande aujourd'hui.

## 9. Correction de la Revue avant la fusion (revue:ok sur 8a4ca67)
**CA-01.5, l'autre moitié.**
- Le défaut : aucun test ne couvrait une ferme active sans bac. Une porte qui ne regarde plus les bacs passait donc tous les tests.
- Le nouveau test de chaîne (`WelcomeChainTest`) prend une ferme active sans bac, vérifie que la porte ouvre l'accueil, puis ajoute le premier bac et vérifie qu'elle ouvre Aujourd'hui.
- Violation de la Revue (`ResolveStart` rend Aujourd'hui pour toute ferme active) : seul ce test échoue, sur « expected Welcome but was Today(…) ».
- La remarque est écrite dans `jalons.md`, à la porte de M3, où arrive la création de ferme (US-100) : une ferme créée sans bac rouvrirait l'accueil, qui en créerait une seconde. Ce chemin devra mener à la création du premier bac.

**Ferme purgée : l'état publié.**
- `ActiveFarmTest` vérifie désormais que l'état publié passe à « aucune » après la purge, et plus seulement `current()`.
- Violation : avec un état publié qui ne vérifie plus l'existence de la ferme, le test attend « aucune » sans jamais le recevoir.
- **Pourquoi l'état suivait déjà la purge (cause trouvée) :** c'était une course dans le test, pas un chemin de l'app.
  - Le flux de la ferme active ne surveille que `installation` : le code généré cite `arrayOf("installation")`, et les seuls déclencheurs de Room dans la base sont ceux de cette table. La purge n'y touchait pas, et le journal des modifications de Room restait inchangé après elle.
  - Ce qui réémettait, c'est l'invalidation laissée par le `select` : Room la remet plus tard, sur sa propre coroutine. Le flux relit alors la base, et si la purge est déjà passée, le contrôle d'existence rend « aucune ».
  - Mesure, sans `deactivate`, sur 15 tours chacun :
    - sans attente avant la purge, l'état final vaut « aucune » 13 fois et reste « choisie » 2 fois ;
    - avec 300 ms d'attente réelle avant la purge, la seconde lecture arrive avant elle, et l'état **reste « choisie » 15 fois sur 15**.
  - Sans `deactivate`, l'app aurait donc gardé active une ferme purgée. `PurgeDao.deactivate` reste : il écrit `installation`, ce qui fait relire le flux par construction.
  - Le test vérifie l'état publié **et** la valeur enregistrée. Le second contrôle échoue sans `deactivate` (« expected null, but was <l'identifiant> »), quelle que soit l'issue de la course.
  - La sonde a été retirée après la mesure.

**Index de recherche et aide, éprouvés par violation.**
- Recherche qui ne retire plus les accents : 4 tests échouent, dont « les accents et la casse sont ignorés » (« thème » ne trouve plus `theme` en tête) et les noms camerounais (« ŋgɔ »).
  - La recherche « boite » de l'aide trouve encore « boîte » : la tolérance d'une faute la rattrape, donc ce n'est pas une preuve.
  - D'où un test décisif, « deux accents ou un mot court se trouvent sans accent » : « eleve » doit trouver « Poids élevé » (deux accents, deux écarts, alors que la tolérance n'en pardonne qu'un) ; « ete » doit trouver « Bac d’été » (un mot de trois lettres n'a aucune tolérance). Sans le repli des accents, chacun des deux cas échoue, éprouvé séparément.
- Aide dont un article manque dans l'index (`HelpSearchContributor` saute le premier) : « les articles entrent dans la recherche » échoue sur « expected 6 but was 5 ».
- Le code a été restauré après chaque violation.

## 10. Garde R7 : les horloges du système, seulement dans `core:platform`
- `core:platform` est créé. `SystemClocks` y lit l'instant et l'horloge du processus, en `expect`/`actual` pour Android, la JVM et Wasm. Tout le reste reçoit le temps par injection (tests.md §2.4).
- La garde Konsist « R7 - les horloges du système ne sont lues que dans core platform » cherche toutes les sources de temps du système (Kotlin, Java, Android, horloges monotone et du processus) hors de `core:platform`. Les commentaires sont retirés avant la recherche, parce qu'un KDoc peut les nommer.
- Violation volontaire : `Clock.System.now()` dans `CompleteWelcome` (un cas d'usage) et `System.nanoTime()` dans `TodayScreen`. Seul ce test échoue, et il nomme les deux fichiers :
  ```
  R7 : une horloge du système lue hors de core:platform
  /core/domain/src/commonMain/kotlin/tech/foyang/pisca/core/domain/welcome/CompleteWelcome.kt : Clock.System
  /feature/today/src/commonMain/kotlin/tech/foyang/pisca/feature/today/TodayScreen.kt : System.nanoTime
  ```
- Le code a été restauré, et la garde repasse.

## 11. Écrans de M1d (partie 7)
**Ce qui est livré.**
- Accueil E1 (`WelcomeScreen`), Apparence (`AppearanceScreen`), recherche unique (`SearchScreen`), aide (`HelpScreen`, `HelpArticleScreen`). Aujourd'hui reçoit l'en-tête commun.
- `core:ui` porte `ScreenHeader` : retour, loupe de la recherche et « ? » de l'aide sur une rangée d'icônes, le titre dessous sur toute la largeur.
- `Route` a ses six écrans. `composeApp` construit le graphe Koin (base sur fichier, DataStore d'apparence, cas d'usage, contributeurs de recherche) et la pile de navigation part de `ResolveStart`.
- Le thème suit `AppearanceStore` : palette, police, taille du texte et mode sombre changent l'app entière.
- La recherche ouvre un réglage dans Apparence et le met en évidence (CA-04.2) ; « ? » ouvre l'article de l'écran (CA-05.1).
- Un enregistrement raté est remis au journal de plantage (`onSaveFailure` → `CrashRecorder`).

**Previews et images (R9).** Chaque écran a ses previews, chacune en clair, sombre et texte le plus grand (200 %), et un test d'image par preview (`ScreenScreenshotTest` dans chaque feature).

Les 30 images de référence des écrans viennent du workflow `roborazzi-record` (run 51920585268, rendu Linux de `6d8f712`). Elles ont été regardées une par une ; les 75 images déjà versionnées sont ressorties identiques.

**Corrections tirées des images.** Les rendus ont été regardés un par un avant de livrer :
- à 200 %, des segments coupaient leurs mots (« Rectangula-ire », « Comme le télép-hone », « Somb-re »). Les formes, types et repas du bac passent en puces qui vont à la ligne ; le thème et « Ton cycle a-t-il commencé ? » en liste de choix ;
- le titre « Apparence » se coupait en « Apparen-ce » à côté des icônes : d'où l'en-tête sur deux rangées ;
- les cartes de police passent à une par ligne au-delà de 150 % de taille cumulée (`PiscaTextSizes.singleColumnPercent`, lu dans les tokens) ;
- la mise en évidence d'un réglage était en `tertiaryContainer`, rouille en sombre : elle se lisait comme une alerte. Elle passe en `primaryContainer` (composants.md §9 mis à jour) ;
- vu sur les images de la CI : « Aujourd'hui » à 200 % se coupait avant son dernier « i ». Le titre prend un cran de moins dès 150 % de taille cumulée (`PiscaTheme.enlarged`). « 2,4 kg » ne se sépare plus de son unité, et l'aide d'Apparence ne renvoie plus à un écran Paramètres qui n'existe pas en M1 ;
- les numéros d'étape de l'aide sont en chiffres tabulaires, et l'en-tête de l'article s'appelle « Aide ».

**Règle « chaque article cite au moins un écran » (tests.md §2.2) : appliquée.** Les articles des bacs et de la boîte citent l'accueil, où on les règle en M1. Violation : en retirant l'écran de l'article de la boîte, le test échoue sur « Articles sans écran : [box] ».

**Tests.** Tests JVM, tous verts en local :
- `feature:settings` 15 (dont `SettingsSearchContributorTest` : « grand texte », « font size », « police », « sombre », « couleurs » mènent à leur réglage) ;
- `feature:help` 14 (dont `SearchViewModelTest` : « bac » ouvre l'article des bacs, « zzzz » dit qu'il n'y a rien) ;
- `composeApp` 3 : `KoinGraphTest` résout tout le graphe sur un dossier temporaire, et la porte ouvre l'accueil ;
- `konsist` 24.

**Course dans le test CA-01.5, vue en CI Linux.** « une ferme active sans bac rouvre l'accueil » a échoué sur Ubuntu (run 51384259446), et passait sous Windows. La porte suit l'état publié de la ferme active, que Room met à jour plus tard, sur sa propre coroutine (même mécanisme qu'au §9). Si l'invalidation n'était pas encore passée, l'état valait encore « aucune ». La première assertion donnait alors l'accueil pour une autre raison, et la seconde aussi, bac ajouté. Le test attend désormais l'état publié « choisie » avant de juger la porte. Pour l'app, rien ne change : l'accueil écrit la ferme active et ses bacs dans la même transaction, et le flux relit les deux ensemble. La course n'a pas été reproduite sous Windows : seule la CI dira si elle est close.

## 12. Recréation de l'activité, pile des écrans, Aujourd'hui (Revue de la #20)
**Ce qui n'allait pas.** Une activité se recrée à la rotation, au passage clair/sombre ou au changement de taille de police. La pile des écrans n'était pas enregistrée : l'écran ouvert était perdu. Le graphe était construit dans la composition.

**Ce qui change.**
- **Un graphe par processus.** `AppGraph` est créé et gardé par `PiscaApplication` et par le `main` du bureau, après le journal de plantage ; `App` le reçoit.
- **La pile est enregistrée** (`RouteStack`, `rememberSaveable`). `RouteCodec` écrit chaque route en texte stable ; son `when` exhaustif refuse de compiler une route oubliée. `@Serializable` aurait demandé un plugin de plus pour six routes. Une pile restaurée dont la racine est la bonne n'est pas vidée.
- **Un écran n'est qu'une fois dans la pile.** Ouvrir une route déjà présente revient à elle. Apparence sur un autre réglage reste le même écran, et la mise en évidence suit.
- **Un magasin de ViewModels par écran** (`EntryViewModelStores`), vidé quand l'écran quitte la pile : la Recherche rouverte repart d'un champ vide. Écrit avec l'API de Navigation 3, sans l'artefact `lifecycle-viewmodel-navigation3`.
- **Aujourd'hui dit vrai (R8).** « 238 poissons » et les autres textes du spike sont retirés. L'écran montre la ferme et les bacs enregistrés, puis une phrase qui dit ce qui viendra, sans bouton. L'article d'aide décrit cet écran.

**Le test.** `RecreationTest` (`androidApp`, Robolectric) recrée vraiment l'activité, avec la vraie `PiscaApplication`, la vraie base et le vrai fichier d'apparence :
1. Apparence est ouverte, l'activité est recréée : Apparence est toujours là, l'ouverture ne se rejoue pas, et un réglage s'enregistre encore ;
2. un bac est saisi à l'accueil, l'activité est recréée : la saisie est là, l'accueil se valide, et Aujourd'hui montre ce bac ;
3. la Recherche, fermée puis rouverte, est vide.

**Ce qui prouve qu'il mord :**

| Code éprouvé | Résultat |
|---|---|
| L'ancien `App.kt`, avec ses points d'entrée | Scénario 1 : « absent : … 'Apparence' » ; l'app est revenue à l'accueil |
| Un graphe par activité | Scénarios 1 et 2 : « There are multiple DataStores active for the same file » |
| Sans magasin de ViewModels par écran | Scénario 3 : « La saisie d'avant est restée expected:<0> but was:<1> » |

**Ce qui était faux dans le constat de la Revue.** Il annonçait un second graphe à chaque recréation, donc une app qui tombe à la première rotation. Ses sondes montrent ce que font deux graphes sur un même stockage, et la deuxième ligne du tableau le confirme. Mais l'ancien code n'en créait pas deux à la recréation : dans Koin 4.2.2, `KoinApplication` reprend le graphe global s'il existe, et ne l'arrête pas en quittant la composition. Le scénario 2 passait donc aussi sur l'ancien code. Le graphe par processus ne dépend plus de ce détail.

**Fusion de main (#23 à #29).** Les conflits de tokens sont résolus dans `tokens_kotlin.py`, puis régénérés. La garde R10, étendue à tout `core:domain`, a signalé quatre fichiers de ce lot. Le classement de la recherche s'écrit maintenant sans nombre. Les conversions et la constante du disque entrent dans la liste blanche.

**Décision de la Coordination (2026-12-26, en l'absence du fondateur) :** une seconde liste, à part, accueille les bornes de saisie ou de recherche fixées par la spec, une constante nommée par ligne, avec sa source : 1 000 m³ (CA-02.4), 50 candidats et 5 résultats par groupe (ADR-013), 4 lettres (composants.md §9). Une valeur zootechnique, fiscale ou tarifaire n'y entre jamais. Un test prouve qu'une autre valeur ou une ligne voisine reste refusée. La longueur du nom de la ferme (60) était un choix de ce lot, sans critère. La Coordination l'a inscrite le même jour dans CA-01.1, en l'absence du fondateur : 60 caractères au plus ; au-delà, un message le dit et la saisie est gardée.

**Fusion de #30 et #32.** `main` et ce lot avaient chacun leur `FeedingMode`, aux mêmes valeurs. Il n'en reste qu'un, `core.model.species.FeedingMode`, celui des moteurs ; la valeur enregistrée en base est la même.

## Non vérifié à ce stade
- **Bas des écrans à 200 % :** les images d'Accueil et d'Apparence à 200 % s'arrêtent avant le bas de l'écran. La suite, dont les messages d'erreur de l'accueil, n'est pas vue à cette taille.
- **Aucune exécution réelle** : ni appareil Android, ni bureau, ni web. La recréation est jouée par Robolectric sur l'image de l'API 36 ; l'app vise l'API 37.
- **Splash :** il jouait toujours sa version longue, jamais la courte ; la dernière version vue n'était pas enregistrée. Corrigé le 2026-12-26 (`m1-marges.md`).
- **Mort du processus :** la pile des écrans est enregistrée pour y survivre, mais seule la recréation est jouée. Une saisie d'accueil en cours, elle, est perdue si le système tue l'app.
- **Promesses en avance :** l'accueil dit que tout se corrige « plus tard dans les paramètres » (CA-01.1), et la recherche situe un réglage dans « Paramètres · Apparence ». Aucun écran Paramètres n'existe en M1.
- **Reportés :** glossaire, retour d'avis, illustrations de l'aide, et le poids de police propre à chaque paire.
- detekt signale « 6 compiler errors found during analysis » sur `core:platform` (sans échec) : l'analyse typée ne relie pas les `expect` à leurs `actual`. Non creusé.
- Langue anglaise : aucune ressource. M1 ne livre que le français.
- La garde de la recherche (les actions et les réglages du registre ont leur article) n'existe que pour les réglages : aucun contributeur d'actions n'existe encore.
- **La recherche tourne sur le fil principal, sans mesure** (cible : ≤ 50 ms par frappe). À mesurer en M2, sur un appareil d'entrée de gamme, et à déplacer si besoin.
- Le fichier d'apparence n'est pas encore dans la sauvegarde : la sauvegarde arrive plus tard (ADR-015 §3).
- Le test de chaîne s'arrête à la porte et aux dépôts : les ViewModels et les écrans n'y sont pas.
- L'espèce « données provisoires » (CA-01.4) n'est pas exercée : un seul pack espèce est embarqué (Clarias), avec le statut `complete`.
- Le mode d'alimentation par bac (CA-20b.1) est enregistré et relu, mais le défaut « À satiété » est écrit dans `TankDraft` au lieu d'être lu dans `meals.defaultMode` du pack. Les horaires préréglés (CA-20b.2) arrivent en M2.
- Le nom de la ferme se saisit à l'accueil, mais aucun paramètre de ferme ne permet de l'ajouter plus tard.
- L'arrêt est simulé par une transaction qui échoue, sur une base en mémoire : la mort réelle du processus, sur un fichier de base et sur appareil, n'est pas jouée.
- Le délai réel de Room pour remettre une invalidation sur appareil : mesuré seulement sur la JVM, avec une base en mémoire (§9).
