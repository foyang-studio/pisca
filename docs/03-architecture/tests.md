# Tests — stratégie

**Principe.**
- Ce qui calcule se teste sur la JVM, vite et exhaustivement.
- Ce qui s'affiche se teste par l'image.
- Ce qui touche la plateforme se teste peu, sur un émulateur.
- **Au moins un test traverse toute la chaîne sans doublure.**

## 1. Pyramide

| Niveau | Où | Outils | Volume visé | Exemples |
|---|---|---|---|---|
| **Moteurs** | `core:domain`, JVM | kotlin-test, tests de propriétés | 100 % des lignes et branches | Ration (tables, raccord ADR-012), jumeau et fourchettes (ADR-006 §5), coût, prix plancher, trésorerie, IGS, conseiller |
| **Golden tests** | `core:domain`, JVM | kotlin-test, lecteur de `golden-tests.md` | Un test par ligne du catalogue | G1 à G9, avec les packs réels |
| **Cas d'usage et dépôts** | `core:domain`, `core:data`, JVM | kotlin-test, Room en mémoire (`sqlite-bundled` sur la JVM), Turbine pour les `Flow` | ≥ 80 % | « Nourri » écrit l'événement, met à jour le stock et l'outbox dans une transaction |
| **ViewModels** | `feature:*`, JVM | Turbine, `FixedClock` | Chaque état (chargement, vide, erreur, hors ligne, succès) | Aujourd'hui sans bac, avec trois lots |
| **Images** | `core:designsystem`, `feature:*`, JVM | Roborazzi (Compose Desktop et Robolectric) | Chaque composant et chaque écran : clair, sombre, 5 palettes, 4 accords, `fontScale` 1,0 et 2,0 | R9 : chaque preview a son test d'image |
| **UI** | `feature:*`, JVM ou émulateur | Compose UI Test | Parcours critiques | Saisie d'une vente en 4 champs ; recherche « coleurs » |
| **Instrumentation** | `androidApp`, émulateur ou appareil de référence, lancé à la main (`ci.md` §3 : aucun runner attaché au dépôt public) | AndroidX Test | Les cas qu'aucune JVM ne simule | Mort du processus pendant « Nourri » ; action « Nourri » depuis la notification ; restauration de la base |
| **Performance** | `androidApp`, appareil | Macrobenchmark | Parcours P1-P9 (`mouvement.md` §6) | Démarrage à froid ; défilement de l'historique |

## 2. Tests qui ne se négocient pas

### 2.1 Le test de chaîne sans doublure (dès M1)
- **Départ :** il part d'une **base vide**, sans aucune doublure, avec les dépôts, les cas d'usage et les packs réels.
- **Parcours :** il crée une ferme, un bac et un lot, puis enregistre un repas, une mort et une pesée. À partir de M3, il enregistre aussi une vente et son reçu.
- **Vérification :** à chaque étape, il vérifie **ce que l'étape suivante lit**. Il ne vérifie pas ce qu'il vient d'écrire.
- **Croissance :** il s'allonge à chaque jalon.
- **Exécution :** sur la JVM, avec Room en mémoire.

Ce test attrape le défaut des doublures qui sèment au milieu de la chaîne : des chemins de lecture prouvés, et des chemins d'écriture jamais exercés.

### 2.2 La garde « chaque écran, fonction et réglage a son article d'aide » (CA-05.3)
- **Entrées :**
  - les clés de navigation (`Route`) des écrans ;
  - les entrées du registre de recherche de type action et réglage ;
  - l'index des articles (`HelpArticle`).
- **Règle :** tout écran, action ou réglage qui n'est cité par aucun article fait échouer le test, avec la liste des manques.
- **Preuve qu'elle mord :** en M1, on ajoute une `Route` sans article, on constate l'échec, puis on la retire. Le journal de M1 garde la sortie du test.
- **Second test :** chaque article cite au moins un écran, et ses chaînes existent dans les ressources françaises.

### 2.3 Restauration testée en CI (ENF-2.6, CA-41.1)
1. Base de démonstration.
2. Sauvegarde, en clair puis chiffrée (ADR-014).
3. Base vide.
4. Restauration.
5. Comparaison des projections et des captures de quatre écrans.

S'y ajoutent :
- un fichier d'une version future, refusé sans rien modifier ;
- un fichier corrompu, refusé sans rien modifier ;
- une vieille sauvegarde, avec laquelle le compteur de reçus ne recule pas (ADR-010).

### 2.4 Gardes de règles (elles cassent le build)

| Règle | Garde | Preuve qu'elle mord (M1) |
|---|---|---|
| R1 : pas de `Double` pour un montant | Konsist (`modules.md` §3) | Ajouter `val price: Double` dans un modèle |
| R2 : pas de chaîne visible en dur | Konsist (`DesignSystemRulesTest`) : aucun `Text("…")` dans le code de production, ni d'argument nommé qui porte du texte (`text`, `title`, `label`, `contentDescription`, `placeholder`, `message`, `hint` et leurs dérivés) suivi d'une chaîne ; corps des previews et commentaires exclus | Ajouter `Text("Bonjour")`, `Text(modifier = Modifier, text = "…")`, `contentDescription = "Fermer"`, `Label(title = "Valider")` (fait en M1a) |
| R3 : pas de feature vers feature | Plugin de convention + Konsist | Ajouter `implementation(project(":feature:bacs"))` dans `feature:sales` |
| R4 : pas de couleur, dimension ou durée littérale hors tokens | Konsist (`DesignSystemRulesTest`) : `Color(0x…)`, `Color(255, 0, 0)`, `Color(red = 1f, …)` et les couleurs nommées (`Color.Red`…) hors des tokens générés et du générateur OKLCH ; `16.dp`, `14.sp`, `(8 * 2).dp`, `Dp(…)` ou `TextUnit(…)` littéraux hors de `core:designsystem` ; `tween`, `snap`, `durationMillis` ou `delayMillis` littéraux hors des tokens générés ; et aucun `spring`, `tween`, `snap`, `keyframes` ni `repeatable` hors de `core:designsystem`, même avec une constante locale | Les quinze formes du journal M1a §3, chacune seule dans un écran (fait en M1a) |
| R6 : pas de `runBlocking`, `GlobalScope`, `Thread.sleep` | detekt `ForbiddenMethodCall`, avec résolution de types (ADR-001 §8), et Konsist (`ArchitectureRulesTest`, sur le texte) | Ajouter `Thread.sleep(10)` : chacune des deux échoue (fait le 2026-12-16, `m1-qualite.md`) |
| R7 : horloge injectée | Konsist : aucun appel à `Clock.System` ni à `System.currentTimeMillis` hors de `core:platform` | Ajouter `Clock.System.now()` dans un cas d'usage |
| R9 : chaque preview a son test d'image | Konsist (`DesignSystemRulesTest`) : chaque fonction de production portant une annotation de preview est appelée dans un fichier de test qui fait `captureRoboImage`. Annotation de preview : `@Preview` et celles de la bibliothèque (`@PreviewLightDark`…), et toute annotation composée du projet qui en porte une, de proche en proche | Ajouter une preview sans test, une preview `@PreviewLightDark` et une annotation composée sans test (fait en M1a) |
| R5 : pas de logique métier dans un composable | Konsist : une fonction `@Composable` n'appelle ni moteur (`core.domain.engine`), ni dépôt, ni cas d'usage ; elle lit un état fourni par son ViewModel | Appeler `RationEngine` dans un écran |
| R8 : aucune donnée fictive en release | Test sur l'APK release : aucune classe du paquet `…demo` ni `…fake` (dex par `apkanalyzer`, et `mapping.txt` de R8, qui garde les noms d'origine) ; les données de démonstration vivent dans un jeu de sources `debug` | Mettre une fabrique de démonstration dans `main` (fait le 2026-12-26 : `tech.foyang.pisca.demo.FausseFerme`, lue au démarrage sans règle de conservation, refusée par `.github/scripts/verifier-apk-release.sh` et par Konsist, `ci.md` §4.1) |
| R10 : aucune valeur fiscale, tarifaire ou réglementaire en dur | Konsist : aucun littéral numérique dans `core.domain.engine` hors 0, 1 et 100 ; toute autre valeur vient d'un pack. Liste blanche commentée, ligne par ligne : conversions d'unité et constantes mathématiques ; et, à part, les bornes de saisie ou de recherche fixées par la spec, chacune avec sa source | Écrire `val igsRate = 0.022` dans le moteur fiscal |
| R12 : un fichier par concept | Konsist (`ArchitectureRulesTest`) : au plus une classe, interface ou `object` public de premier niveau par fichier, hors `sealed` et leurs sous-types, et hors du dossier des tokens générés (exemption par chemin, comme R4). Le job « Packs et tokens » refuse dans ce dossier un fichier que `tokens.py` n'écrit pas. detekt `MatchingDeclarationName` vérifie en plus que le nom du fichier est celui de sa classe unique ; il ne voit rien quand un fichier en a deux | Mettre deux classes publiques dans un même fichier ; idem avec un en-tête « GÉNÉRÉ » copié ; poser un fichier en trop dans `tokens/` (fait le 2026-12-16, `m1-qualite.md`) |
| ENF-8.1 : liste noire de molécules | Test : aucune chaîne des ressources ni des packs ne contient un terme de `health.blacklist` | Ajouter un terme interdit dans une chaîne |
| CA-51.2 : formules interdites | Même test avec `receipt.forbiddenClaims` | Ajouter « homologué DGI » dans une chaîne |
| Événements en ajout seul (ADR-006) | Konsist : aucun `@Delete` ni `DELETE FROM` sur une table d'événements | Ajouter un `@Delete` |
| Isolation des fermes (ADR-015 §1) | Konsist (`DataRulesTest`) : chaque table a `farmId`, sauf `party`, `outbox`, `local_sequence` et `installation`, chacune justifiée ; aucun `@RawQuery` ; le SQL d'un `@Query` est fait de littéraux ; toute requête qui cite une table de ferme filtre sur `farmId = :farmId` et prend `farmId`, hors exemptions nommées. La garde est lexicale : **`FarmIsolationTest`** (deux fermes remplies, chaque lecture appelée pour la ferme A) prouve l'isolation, et Konsist exige que toute lecture par ferme y soit appelée | Les six violations du journal M1b §3, dont `WHERE … OR 1 = 1`, que seul le test à deux fermes attrape (fait en M1b) |
| Outbox dans la transaction (ENF-2.2) | Test sur base réelle : un déclencheur SQLite refuse l'insertion dans l'outbox ; la donnée n'est pas écrite et `seq` n'avance pas | Le test lui-même est la violation (fait en M1b) |
| Packs embarqués (ADR-007 §1) | `PackSyncTest` : copie identique à `docs/01-spec/packs`, dossier déclaré en entrée des tests (un pack source changé relance le test, cache compris) ; `PackValidatorTest` : chaque règle de validation sur une copie abîmée d'un pack réel | Modifier un pack source sans `syncPacks`, puis lancer les tests sans `--rerun` (fait en M1b-suite) |
| Contacts vus par une ferme (ADR-015 §1) | Konsist : toute requête qui cite `party` cite aussi `party_farm` avec `farmId = :farmId`, hors exemptions nommées (lecture par identifiant, purge) | `SELECT * FROM party WHERE deletedAt IS NULL` (fait en M1b-suite) |
| Seule porte d'écriture (ADR-009 §1) | Konsist : les écritures (`@Insert`, `@Update`, `@Delete`, `@Upsert`, `INSERT`/`UPDATE`/`DELETE` en SQL) ne sont déclarées que dans les DAO d'écriture, et ces DAO ne sont joignables que depuis le paquet `write` et `RoomFarmPurge`. À l'exécution, `LocalWriter.write` refuse et annule une écriture qui ne laisse pas sa ligne d'outbox | Appel de `farmWriteDao()` dans un dépôt ; `@Insert` dans un DAO de lecture ; `outbox(…)` retiré d'une création (fait en M1b-suite) |
| Ordre de l'outbox (ADR-006 §2) | Test : l'horloge recule de 3 jours entre deux écritures ; l'outbox se lit par sa colonne `seq`, dans l'ordre d'écriture, alors que `opId` et `occurredAt` reculent | Lire par `opId` (fait en M1b-suite) |
| Schéma exporté à jour (`tests.md` §2.5) | CI : après la compilation, `git diff --exit-code` et aucun fichier non versionné dans `core/data/schemas` | Ajouter une colonne sans committer le schéma (fait en M1b-suite) |
| Schéma figé dès son entrée dans `main` (ADR-006 §6) | CI, job « Packs et tokens » : `verifier-schemas-figes.sh` compare `core/data/schemas` au premier parent ; un fichier déjà présent ne change plus et ne disparaît plus ; sans schéma à lire, la garde échoue | `3.json` modifié en place (premier état de la PR #50), `2.json` retiré, `2.json` renommé (fait en M2) |

**Pourquoi Konsist pour R2, R4 et R9 (écart décidé en M1a).** En M1a, detekt était non bloquant (préversion, ADR-001 §3.3) ; il casse le build depuis le 2026-12-16 (ADR-001 §8). Une règle Android Lint ne voit que la variante Android, pas le desktop ni le web, et demanderait `lint-api`, absent de l'ADR-001. Konsist lit toutes les sources et casse `check`. Ces gardes lisent le texte des sources, commentaires retirés : elles peuvent manquer une forme écrite autrement (une couleur construite par une fonction maison, par exemple). La revue reste le filet pour ces cas.

Pour chacune, **une seule ligne de contrôle doit casser le build**. Une garde jamais éprouvée est une garantie fictive. Les assertions passent par `kotlin.test`, jamais par `assert()`, qui est neutralisé sans `-ea`.

### 2.5 Mises à jour sans perte (ENF-0.3, ADR-015 §5)

**Schémas publiés.** Le schéma de Room est exporté en JSON depuis M1 (`room { schemaDirectory(…) }`) et versionné. Un fichier `schemas/publies.txt` liste les schémas remis à une utilisatrice, avec la version de l'app qui les a remis. Un schéma y entre à l'étiquette `v*` de sa remise.

**En M2** (une seule version remise, rien à migrer) :
- **schéma figé** : un test compare chaque JSON listé dans `publies.txt` à son empreinte ; un schéma publié modifié fait échouer le build ;
- **base plus récente refusée** : une base dont `user_version` dépasse celui de l'app est refusée **avant** que Room l'ouvre (lecture de `PRAGMA user_version` par le pilote), avec un message, sans plantage et sans toucher au fichier. Même règle que CA-41.2 pour un fichier de sauvegarde.

**À partir de M3**, pour **chaque** schéma de `publies.txt` :
1. une base est créée à ce schéma et remplie par un jeu de données propre à cette version (`schemas/jeux/<version>.sql`), écrit à sa remise et jamais modifié ensuite ;
2. la chaîne de migrations l'amène au schéma courant, et Room valide le schéma obtenu (`MigrationTestHelper.runMigrationsAndValidate`) ;
3. les projections lues après migration sont comparées à celles attendues pour ce jeu : aucune ligne perdue, doublée ni faussée. Les montants se comparent à 0 F près.

S'y ajoutent :
- la **copie d'avant migration** : elle existe dans `filesDir/pre-migration/` après la migration, les deux plus récentes sont gardées, et le dossier est exclu de la sauvegarde automatique ;
- une **migration interrompue** (processus tué au milieu) laisse la base dans son ancien schéma, et la copie reste intacte.

**Exécution :** sur la JVM, avec le pilote SQLite embarqué, dans le job `build-test` de chaque PR. Rien ne demande d'appareil.

**Preuve qu'elle mord (M3) :** retirer une colonne dans une migration, constater l'échec sur le schéma de M2, puis la remettre.

- **Écran de secours (ADR-015 §5), à partir de M3 :** deux ouvertures ratées provoquées → écran de secours, base non ouverte ; un réveil sans écran (rappel, « Nourri » depuis la notification) ne compte pas ; « Réessayer » et une nouvelle version remettent le compteur à zéro ; l'export rend la copie d'avant migration, ou la base courante sans migration.

### 2.6 Parcours de remise sur build minifié (ENF-0.4)

La minification (R8) peut retirer une classe lue par réflexion ou par sérialisation ; le défaut n'apparaît qu'à l'exécution, et jamais sur le build de débogage.
- **Variante :** une variante `benchmark`, copie de `release` (mêmes règles R8, non déboguable), signée avec la clé de débogage. Elle naît avec le module de mesure Macrobenchmark (§4), qui n'existe pas encore : il est à créer au plus tard en M2. Le parcours de remise se joue sur elle.
- **Parcours :** un test en boîte noire (UI Automator, module de mesure) refait le test de chaîne par l'interface : accueil, ferme, bac, lot, repas, mort, pesée, puis les fonctions du jalon. À partir de M3, il commence par une mise à jour depuis l'APK de la version précédente.
- **Exécution :** sur l'appareil de référence, à la main avant chaque porte de remise (`ci.md` §3 : aucun runner attaché au dépôt). Résultat consigné au journal du jalon.
- **APK réellement remis :** l'APK signé de l'étiquette `v*` est installé sur l'appareil de référence et ouvert une fois avant d'être remis. Son empreinte de signature est contrôlée par la CI (`ci.md` §4.1).

**Non vérifié :** l'artefact de test de migration de Room 3 (`room3-testing` et son `MigrationTestHelper` hors Android) n'a pas été essayé ; le nom est à confirmer à la source avant M2.

## 3. Golden tests branchés sur les packs

- **Lecteur :** un lecteur (`core:testing`) charge les packs réels de `core:packs`, jamais des copies de test. Un golden qui échoue après une modification de pack dit **quelle valeur du pack** a changé.
- **Tolérance :** 0 F sur les montants (règle d'arrondi, ADR-006 §4). Pour les autres grandeurs, la tolérance est écrite dans le catalogue.
- **Changement :** un golden ne se modifie jamais pour faire passer un test. Il change avec une décision écrite : un ADR, ou une ligne de `golden-tests.md` qui cite la décision. Exemple : G1.5 et G1.9 avec l'ADR-012.

## 4. Mouvement et performance (ENF-3.6, ENF-3.1)

- **`StartupTimingMetric`** sur le démarrage à froid et tiède, avec écran d'ouverture (Q1 de `qualite.md`).
- **`FrameTimingMetric`** sur :
  - l'écran d'ouverture, version longue et version courte ;
  - les transitions entre destinations ;
  - le retour prédictif ;
  - la saisie « Nourri » ;
  - le défilement de l'historique et la recherche.

  Ce sont les parcours P1 à P9 de `mouvement.md` §6.
- **Version réduite :** les mêmes parcours se jouent aussi avec « Réduire les animations ». Les images ne doivent pas y être plus lentes.
- **Exécution :** sur l'appareil de référence, à la main avant chaque porte de remise (`ci.md` §3 : aucun runner attaché au dépôt public). Les résultats sont consignés dans le journal du jalon. Il n'y a pas de seuil automatique en CI, faute d'appareil stable dans le cloud.

## 5. Ce qui n'est pas testé automatiquement (et comment on le couvre)

| Sujet | Couverture |
|---|---|
| Lisibilité des reçus et des écrans au soleil | Essai avec Audrey à la porte de M2 et M3 |
| Haptique réelle | Essai manuel sur l'appareil de référence |
| Partage WhatsApp de bout en bout | Essai manuel à la porte de M3 (l'envoi est fait par l'utilisatrice) |
| Justesse biologique des rations | Comparaison avec la consommation réelle sur 2 semaines (porte de M4, CA-61.4) |
