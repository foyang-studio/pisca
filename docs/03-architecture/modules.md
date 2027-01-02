# Modules — Pisca

Phase 3. Décisions :
- **ADR-005** : la modularisation ;
- **ADR-006 à ADR-014** : ce que chaque module porte.

Le socle de versions est celui de l'ADR-001 ; il n'est pas répété ici, car le catalogue de versions le recopie.

## 1. Le graphe

```
   androidApp      desktopApp      webApp (M6)
        \               |               /
         +------- composeApp ----------+        assemblage : DI, navigation, thème ; seul à voir core:data
                        |
   feature:today · feature:stocking · feature:bacs · feature:sales · feature:money · feature:entry · feature:settings · feature:help · feature:onboarding (M7)
                        |   chaque feature dépend de : core:ui, core:designsystem, core:domain, core:model, core:platform
                        |   + core:charts (créé en M2) pour feature:bacs et feature:money (trésorerie, stock d'aliment), puis les écrans Risques et Toutes mes fermes (M5, module nommé avec eux)
                        v
   core:charts ──> core:ui ──> core:designsystem   core:platform (interfaces : PDF, partage, notifications, fichiers, haptique)
      |                                            ^
      v                                            |
   core:domain ──> core:model                core:data ──> core:domain, core:packs, core:platform
      |                                       (Room 3, dépôts, outbox, sauvegarde, index de recherche)
      v
   core:packs ──> core:model

   core:testing : doublures, horloge fixe, fabriques (dépendance de test seulement)
```

**Règles de dépendance :**
- Une flèche `A ──> B` se lit « A dépend de B ». Les features et l'assemblage sont au-dessus de tous les modules `core`.
- `core:data` dépend de `core:domain` pour les interfaces de dépôt qu'il implémente (inversion de dépendance).
- `core:domain` ne connaît ni Room, ni Compose, ni la plateforme.
- Seul `composeApp` voit `core:data`, pour l'injection.

## 2. Les modules

| Module | Plugin de convention | Cibles | Contenu | Ne contient jamais |
|---|---|---|---|---|
| `androidApp` | `pisca.android.application` | Android | `MainActivity`, manifeste, `SplashScreen` (étage 1, ADR-004), widget (I3, M5), récepteurs de notification, Baseline Profile | Logique, écrans |
| `desktopApp` | `pisca.desktop.application` | JVM | `main()`, fenêtre, packaging MSI | Logique, écrans |
| `webApp` (M6) | `pisca.web.application` | wasmJs | Point d'entrée, `worker.js` de `sqlite-web` | Logique, écrans |
| `composeApp` | `pisca.kmp.compose` | les trois | Graphe Koin, `NavDisplay` (Navigation 3) et pile typée, coquilles adaptatives (barre d'outils flottante au téléphone, rail large au desktop : direction A de la phase 2), écran d'ouverture (étage 2) | Écran métier |
| `feature:today` | `pisca.kmp.feature` | les trois | Aujourd'hui : tuile « Prochain repas », ruban de la journée, fil du conseiller (3 cartes) | Accès direct à la base |
| `feature:stocking` | `pisca.kmp.feature` | les trois | Mettre un lot dans un bac : nouveau, ou déjà en cours avec les totaux connus (US-10, US-11) | Calcul : l'aperçu vient de `core:domain` |
| `feature:bacs` | idem | idem | La liste des bacs et la fiche d'un bac (lot en cours, repas, derniers événements) ; la méthode d'alimentation d'un bac (US-29) ; ensuite le jumeau vivant et la courbe | idem |
| `feature:sales` | idem | idem | Ventes, clients, reçus et avoirs, crédit, réservations | idem |
| `feature:money` | idem | idem | Argent : caisses, dépenses, trésorerie, simulateur, bilan, stock d'aliment et plan d'achat | idem |
| `feature:entry` | idem | idem | Menu de saisie et les six saisies rapides (Nourri, Mort, Vente, Dépense, Pesée, Eau). Les saisies sont des actions du registre de recherche ; elles n'ont pas de recherche propre | idem |
| `feature:settings` | idem | idem | Paramètres, rubrique Apparence, ferme et bacs, sauvegarde et restauration, licence | idem |
| `feature:help` | idem | idem | **Seul propriétaire de la recherche** : l'écran de recherche et la palette Ctrl+K sont le même composant (`UniversalSearch`, `composants.md` §9), sur le même index (ADR-013). Rubrique d'aide, article, glossaire | Texte d'aide en dur |
| `feature:onboarding` (M7) | idem | idem | Onboarding de découverte | — |
| `core:designsystem` | `pisca.kmp.compose` | les trois | Tokens générés depuis `docs/02-design/tokens.json`, `PiscaTheme`, palettes, accords typographiques et taille du texte, **mouvement** (ressorts, chorégraphie, haptique), composants, polices embarquées | Texte visible, logique |
| `core:charts` (M2) | `pisca.kmp.compose` | les trois | **Seul propriétaire de Vico** : graphiques de Pisca (`composants.md` §13), thème Vico tiré des tokens, résumé TalkBack et vue en tableau de chaque graphique, étiquettes d'axe tirées des formateurs de `core:ui` (seul propriétaire des formateurs de montant, de poids et de date). Dépend de `core:ui`, `core:designsystem`, `core:model` ; seuls des modules `feature` en dépendent | Calcul métier, formateur propre (il reçoit des séries déjà calculées par `core:domain`), accès aux données |
| `core:ui` | `pisca.kmp.compose` | les trois | Formateurs (montant, fourchette, date de la ferme), lecture TalkBack des montants, champs et pièces de formulaire, états communs (chargement, vide, erreur, hors ligne) | Accès aux données |
| `core:domain` | `pisca.kmp.library` | les trois | Les 10 moteurs (ration, croissance, jumeau, stock, coût, prix, trésorerie, fiscalité, conseiller, eau et santé), cas d'usage, interfaces de dépôt, `Clock`, registre de recherche | Compose, Room, plateforme |
| `core:model` | `pisca.kmp.library` | les trois | Types : `Money` (Long + ISO 4217), `Grams`, `Estimate` (valeur et fourchette), identifiants UUIDv7, événements, entités, clés de navigation (`Route`) | Logique |
| `core:packs` | `pisca.kmp.library` | les trois | Packs embarqués en ressources, lecture kotlinx.serialization, validation au chargement, `PackOverride` | Valeur métier en dur |
| `core:data` | `pisca.kmp.room` | les trois | Base Room 3, DAO, dépôts, outbox, projections, sauvegarde et restauration, export CSV, index de recherche (ADR-013), journal de plantage local, DataStore | Compose |
| `core:platform` | `pisca.kmp.library` | les trois | Interfaces et `actual` : `ReceiptRenderer`, `ShareSheet`, `Notifier`, `FileStore`, `Haptics` (ADR-008) ; `SystemClocks`, seule lecture des horloges du système (R7, depuis M1d) | Logique métier |
| `core:testing` | `pisca.kmp.library` | les trois | `FixedClock`, fabriques d'événements, bases en mémoire, lecteurs des golden tests | Code de production |
| `server` (M6) | `pisca.jvm.server` | JVM | PostgreSQL chez Supabase ; code serveur (Ktor ou autre) à trancher en M6, ADR-009 §2 bis, synchronisation (ADR-009), vérification des QR de reçu | — |

**Les features suivent les destinations de la navigation retenue en phase 2** (direction A, `docs/02-design/directions/critique.md` §3) :
- quatre destinations : Aujourd'hui, Bacs, Ventes, Argent ;
- la saisie ;
- deux entrées transverses : les paramètres et l'aide.

Une feature qui grossit se scinde par écran (`feature:sales` donne `feature:receipts`), jamais par couche.

## 3. Règle R3 : aucune dépendance entre features

- Une feature ne dépend que de `core:*`. Elle n'importe jamais une autre feature.
- Pour ouvrir un écran d'une autre feature, elle pousse une **clé de navigation** déclarée dans `core:model` (`sealed interface Route`). C'est `composeApp` qui associe chaque clé à son écran.
- La recherche unique (`feature:help`, qui porte aussi la palette Ctrl+K, ouverte par un raccourci déclaré dans `composeApp`) trouve des actions, des réglages et des données de toutes les features. Elle lit un **registre** (`SearchContributor`, dans `core:domain`), que chaque feature alimente par Koin. `feature:help` ne connaît aucune autre feature.

**Gardes.** Elles cassent le build. La preuve qu'elles mordent est faite en M1, en injectant une violation volontaire.
1. Konsist interdit trois choses :
   - qu'un fichier de `feature.X` importe `feature.Y` ;
   - qu'un fichier de `core.domain` importe `androidx.room3`, `androidx.compose` ou `core.data` ;
   - à partir de M2, qu'un fichier hors de `core.charts` importe `com.patrykandpatrick.vico` (garde éprouvée par une violation volontaire à la création du module) ;
   - qu'un `Double` ou un `Float` apparaisse dans une propriété ou un paramètre dont le nom contient `money`, `price`, `amount`, `cost`, `montant` ou `prix` (R1).
2. Le plugin `pisca.kmp.feature` refuse à la configuration toute dépendance `project(":feature:…")`, avec un message d'erreur qui cite R3.
3. Konsist vérifie que chaque `Route` déclarée est associée à un écran dans `composeApp` : aucune clé morte.

## 4. Plugins de convention (`build-logic/`)

Un build inclus, `build-logic`, contient les plugins. Ils sont écrits en Kotlin et testés par Gradle TestKit sur un projet minimal.

| Plugin | Ce qu'il applique |
|---|---|
| `pisca.kmp.library` | KMP (`android` via `com.android.kotlin.multiplatform.library`, `jvm`, `wasmJs` à partir de M6), toolchain JDK 21, `explicitApi()`, avertissements traités en erreurs, Kover, detekt, Spotless |
| `pisca.kmp.compose` | `pisca.kmp.library`, Compose Multiplatform, ressources Compose, Roborazzi |
| `pisca.kmp.feature` | `pisca.kmp.compose`, dépendances standard (`core:ui`, `core:designsystem`, `core:domain`, `core:model`, `core:platform` : Ventes partage des reçus, Aujourd'hui notifie), garde R3 |
| `pisca.kmp.room` | `pisca.kmp.library`, KSP, Room 3 (schémas exportés dans `core/data/schemas/` et versionnés) |
| `pisca.android.application` | `com.android.application`, `compileSdk`/`targetSdk` 37, `minSdk` 24, R8, signature lue dans les variables d'environnement, Baseline Profile |
| `pisca.desktop.application` | `compose.desktop.application`, MSI, JDK 25 pour l'exécution |

Aucune version n'est écrite dans un `build.gradle.kts` : toutes viennent de `gradle/libs.versions.toml`.

## 5. Catalogue de versions (`gradle/libs.versions.toml`)

Le catalogue recopie exactement l'ADR-001 §3, sans écart. Une tâche de `build-logic`, `checkVersionsAgainstAdr`, compare le catalogue au tableau de l'ADR et échoue sur toute différence. Une montée de version passe donc d'abord par un avenant à l'ADR-001.

## 6. Ce qui vit où (demandes du 2026-12-10)

| Contenu | Module | Forme | Pourquoi |
|---|---|---|---|
| **Articles d'aide** | `feature:help` | Ressources Compose traduisibles (`composeResources/values/help_*.xml`, une chaîne par paragraphe ; illustrations en `drawable`). S'y ajoute un index en Kotlin : `HelpArticle(id, titre, rubrique, écrans, fonctions, réglages)` | R2 (CA-05.4). L'index permet la garde CA-05.3 sans lire le texte |
| **Index de recherche hors ligne** | `core:data` et `core:domain` | Table FTS4 de Room pour les données (clients, lots, ventes, reçus). Index en mémoire pour les actions, réglages et articles (moins de 300 entrées) | ADR-013 |
| **Normalisation de la recherche** (accents, casse, distance d'édition) | `core:domain` | Fonction pure, testée | Mêmes règles que la maquette (`norm`, `near` dans `directions/commun/pisca.js`) |
| **Mouvement du design system** | `core:designsystem`, package `motion` | `PiscaMotion` (ressorts par schéma, chorégraphie, haptique), `LocalReducedMotion` | Tokens `sys.motion` ; un seul endroit décide de la version réduite (`mouvement.md` §2) |
| **Écran d'ouverture** | `androidApp` (étage 1), `composeApp` (étage 2) | ADR-004 | L'étage 1 est propre à Android |
| **Polices** | `core:designsystem` | `composeResources/font/`, réduites aux caractères utiles en M1 | Décision du 2026-12-10 : tous les accords sont embarqués |

## 7. Non vérifié à ce stade

- **Compilation du découpage :** il n'a pas été compilé. C'est le spike de M1 qui le prouve (`spike-m1.md`).
- **Plugin de bibliothèque d'AGP 9.4.1 :** `com.android.kotlin.multiplatform.library` avec Compose Multiplatform 1.13 et les ressources Compose n'a pas été essayé.
- **Coût d'un module par destination :** son effet sur le temps de build est à mesurer en M1. Si la configuration dépasse 10 s à froid sur le poste, on regroupe `feature:help` et `feature:settings`.
