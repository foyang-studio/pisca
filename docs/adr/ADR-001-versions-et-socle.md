# ADR-001 — Versions et socle technique

- **Statut** : accepté le 2026-12-09, sous réserve du spike de compilation du premier jour de M1 (§6)
- **Décideur** : ingénieur principal (décision technique, pas de `[DEC]` fondateur)
- **Sources** : recherche D (`docs/00-origine/research/D-stack-technique.md`), puis **revérification le 2026-12-09** à la source primaire : `maven-metadata.xml` de Maven Central et de Google Maven, `services.gradle.org/versions`, API GitHub Releases, pages officielles kotlinlang.org et developer.android.com. Le script de relevé est reproduit en annexe.

## 1. Contexte

Pisca est une app Kotlin Multiplatform et Compose Multiplatform. Cibles : Android et Desktop JVM (Windows) dès M1, Web Wasm à partir de M6, iOS hors périmètre. Le poste de développement est sous Windows.

Le brief demande les dernières versions **stables**, avec la source et la date, et un ADR pour toute préversion retenue.

## 2. Écart trouvé avec la recherche D

La recherche D recommandait **AGP 9.5.3**. Or la table officielle de compatibilité Kotlin indique pour **KGP 2.5.0** :

| KGP | Gradle pleinement compatible | AGP pleinement compatible |
|---|---|---|
| 2.5.0 | 8.14 à **9.8.1** | 8.8.2 à **9.4.1** |

Source : https://kotlinlang.org/docs/gradle-configure-project.html, lue le 2026-12-09. La page précise que des versions plus récentes « might » produire des avertissements de dépréciation ou des fonctions qui ne marchent pas.

AGP 9.5.3 sort donc de la plage validée par JetBrains. AGP 9.4.1 et 9.5.3 ont les mêmes prérequis : Gradle 9.6.0 au minimum, JDK 17, API 37 au maximum, Build Tools 36.0.0. Sources : notes de version d'AGP 9.4.0 et 9.5.0 sur developer.android.com.

## 3. Décision : versions retenues

Toutes les versions sont des versions stables, relevées le 2026-12-09. « MC » désigne Maven Central, « GM » Google Maven. La date est la dernière publication de l'artefact (`lastUpdated`) ou la date de la release.

### 3.1 Langage, build et plateformes

| Élément | Version | Date | Source | Remarque |
|---|---|---|---|---|
| Kotlin (KGP, stdlib) | **2.5.0** | 2026-12-02 | MC `org.jetbrains.kotlin` ; kotlinlang.org/docs/whatsnew25.html | Kotlin/Wasm devient Stable |
| Compose Multiplatform | **1.13.0** | 2026-12-01 | MC `org.jetbrains.compose` | Material3 1.5.0, Lifecycle 2.11.0, Navigation3 1.2.0 |
| Gradle | **9.8.1** | — | services.gradle.org/versions/all | La dernière est 9.9.3 (2026-11-27) et il existe une 9.8.2. La 9.8.1 est la plus haute pleinement compatible avec KGP 2.5.0, et elle satisfait le minimum 9.6.0 d'AGP |
| Android Gradle Plugin et `com.android.kotlin.multiplatform.library` | **9.4.1** | — | GM `com.android.tools.build:gradle` | **Écart avec D** (§2). La 9.5.3 est la dernière stable ; on y passera quand KGP la couvrira (Kotlin 2.5.20, annoncé pour mars 2027) |
| KSP | **2.3.15** | 2026-12-03 | GitHub google/ksp | Exige KGP ≥ 2.2.10 et Gradle ≥ 8.13 ; versionné indépendamment de Kotlin |
| JDK de build | **Temurin 21** (21.0.13, installé) | — | — | Démon Gradle et toolchain. Minimum requis : 17 |
| JDK d'exécution et de packaging desktop | **Temurin 25** (25.0.5, installé) | — | — | Cache AOT de CMP 1.13 recommandé avec un JDK 25. Le passage à JBR 25 sera évalué en M7 |
| `compileSdk` / `targetSdk` | **37** / **37** | — | dl.google.com/android/repository : `platforms;android-37.0` stable | AGP 9.4 accepte l'API 37 au maximum, y compris sa version mineure 37.1, exigée par Compose 1.13 (avenant du §7). La plateforme 37 est à installer : le poste n'a que les API 28 à 34 |
| `minSdk` | **24** (Android 7.0) | — | Vico demande 24 ; Room 3 demande 23 (manifeste de l'AAR 3.0.3) | Couvre les téléphones d'entrée de gamme. Réévalué avec les données de terrain en phase 1 |
| Build Tools | 37.0.0 | — | installé | Minimum requis : 36.0.0 |

### 3.2 Bibliothèques de l'application

| Besoin | Choix | Version | Date | wasmJs | Pourquoi |
|---|---|---|---|---|---|
| Base de données locale | Room 3 (`androidx.room3`) | **3.0.3** | 2026-09-09 (GM) | oui | Exigée par l'annexe §3.3. C'est le seul ORM SQLite stable sur Android, JVM et Wasm. On démarre directement sur le package `room3` |
| Pilote SQLite | `androidx.sqlite:sqlite-bundled` (Android, JVM) ; `sqlite-web` (Web, M6) | **2.7.1** | 2026-11 (GM) | web | SQLite embarqué, identique sur toutes les cibles |
| Préférences | DataStore (`datastore-preferences-core`) | **1.3.0** | 2026-10-21 (GM) | oui | Petits réglages hors base |
| Navigation | Navigation 3 (JetBrains) `navigation3-ui` | **1.2.0** | 2026-10-23 (MC) | oui | Pile d'écrans typée, recommandée pour CMP |
| Retour du téléphone | Navigation Event (JetBrains) `navigationevent-compose` | **1.1.0** | 2026-05-13 (MC) | oui | Celle qu'apporte déjà CMP 1.13 : le retour d'une question de l'accueil à la précédente. Remplace `BackHandler`, déprécié |
| ViewModel et cycle de vie | Lifecycle (JetBrains) | **2.11.0** | 2026-07-14 (MC) | oui | Aligné sur CMP 1.13 |
| UI | Material3 (CMP) | **1.13.0** (Material3 1.5.0) | 2026-12-01 | oui | Base Material 3 Expressive. Le statut exact de `MaterialExpressiveTheme` dans CMP est **à vérifier au spike** (§6) |
| Mise en page adaptative | Material3 Adaptive (CMP) | **1.3.0** | 2026-10-23 | oui | La 1.4.0-alpha01 livrée avec CMP 1.13 n'est **pas** retenue |
| Ressources, i18n, pluriels | `compose.components.resources` | **1.13.0** | 2026-12-01 | oui | Aucune chaîne en dur ; FR en M1, EN en M7 |
| Injection de dépendances | Koin | **4.2.2** | 2026-06-15 (GitHub) | oui | Simple, multiplateforme. Le graphe est vérifié par un test (`verify()`) pour compenser l'absence de contrôle à la compilation. Alternative écartée : Metro 1.6.1, plus sûr à la compilation mais dépendant de KSP et de Kotlin, un risque de plus à chaque montée de version |
| Sérialisation | kotlinx.serialization | **1.13.0** | 2026-11-11 | oui | Packs JSON, sauvegarde, DTO de synchronisation |
| Dates | kotlinx-datetime | **0.8.0** | 2026-05 | oui | Heure locale de la ferme, rappels |
| Concurrence | kotlinx-coroutines | **1.11.0** | 2026-05-08 | oui | — |
| Fichiers et flux | kotlinx-io | **0.9.3** | 2026-11-13 | oui | Export CSV |
| Fichier de sauvegarde | Okio | **3.17.0** | 2026-03-11 (MC) | **non** | La version que DataStore 1.3.0 apporte déjà : aucune bibliothèque de plus. Son code commun a l'empreinte SHA-256 et le rendu au disque, que kotlinx-io n'a pas. **Limite :** `FileSystem.SYSTEM` n'existe pas dans le navigateur ; la cible web (M6) aura son propre accès aux fichiers. Le format, lui, ne dépend pas d'Okio (`BackupFormat`). Retenu par la Coordination le 2026-12-29 |
| Identifiants | `kotlin.uuid.Uuid.generateV7()` (stdlib) | 2.5.0 | — | oui | UUIDv7 sans dépendance. Annotation d'opt-in éventuelle **à vérifier au spike** ; repli : un générateur de 20 lignes, testé |
| Graphiques | Vico `compose-m3` | **3.4.0** | 2026-11-28 | oui | Courbe de croissance, trésorerie, risques, vue consolidée. Vérifié le 2026-12-15 sur Maven Central : l'artefact `compose-m3` 3.x est **multiplateforme** (variantes `-android`, `-desktop`, `-wasm-js`, `-js`, iOS) ; son `.module` demande `org.jetbrains.compose.material3:material3:1.9.0` (coordonnées JetBrains, qui ne se comparent pas au numéro AndroidX cité plus haut) et Kotlin 2.4.21 ; **Vérifié le 2026-12-25, au lot `core:charts` :** compile avec CMP 1.13 et Kotlin 2.5.0 sur Android, JVM et Wasm ; material3 1.9.0 demandé, **1.13.0 retenu** (`dependencyInsight` et `jvmRuntimeClasspath`), Kotlin 2.4.21 → 2.5.0, foundation, runtime et ui 1.12.2 → 1.13.0 ; à la compilation (Android, Wasm), Vico n'apporte que ses propres modules. **Poids** (même arbre, un `CartesianChartHost` à une courbe branché dans `androidApp` et `webApp` le temps de la mesure, puis retiré) : APK release minifié 6 556 031 → 6 654 335 octets (**+98 Ko**) ; `.wasm` de production (`compileProductionExecutableKotlinWasmJs`) 7 801 694 → 8 981 103 octets (**+1,18 Mo**). Accepté par la coordination le 2026-12-25 (le web n'arrive qu'en M6). Utilisé seulement dans `core:charts`, gardé par Konsist |
| Notifications locales | Alarmee | **2.8.0** | 2026-12-03 | oui | Rappels de repas, de pesée et d'achat |
| Permissions | Calf | **0.14.0** | 2026-09-13 | oui | Permission de notification (Android 13+). moko-permissions n'a pas de cible Wasm |
| Fichiers (choix, enregistrement, partage) | FileKit | **0.17.1** | 2026-11-17 | oui | Sauvegarde, restauration, export |
| Images | Coil 3 | **3.7.0** | 2026-12-08 | oui | Affiche « poissons disponibles », photos (plus tard) |
| Animations | Compottie | **2.4.0** | 2026-12-02 | oui | Micro-interactions (« Nourri ✓ ») ; à n'adopter que si les animations Compose natives ne suffisent pas |
| Journalisation | Kermit | **2.2.1** | 2026-12-09 | oui | — |
| Suivi des plantages | Sentry KMP | **0.30.0** | 2026-11-17 | **non** | Android et desktop seulement. Son adoption dépend d'une décision du fondateur (voir `STATUS.md`) |
| PDF (reçus, bilans) | `expect/actual` derrière `ReceiptRenderer` : `PdfDocument` sur Android, Apache PDFBox sur JVM, génération serveur pour le web | PDFBox **3.0.8** | 2026-07-15 | — | Aucune bibliothèque KMP mûre vérifiée sur les trois cibles (D §4) |
| Partage WhatsApp | `expect/actual` : `Intent.ACTION_SEND` et `FileProvider` sur Android ; lien `wa.me` sur desktop et web | — | — | — | Pas de bibliothèque dédiée |

### 3.3 Qualité, tests, outillage

| Élément | Version | Date | Statut dans le projet |
|---|---|---|---|
| kotlin-test | 2.5.0 | 2026-12-02 | Bloquant |
| Turbine | 1.2.1 | 2025-06-11 | Bloquant (tests de flux) |
| Roborazzi | 1.81.0 | 2026-12-02 | Bloquant sur JVM (captures du design system) |
| Kover | 0.9.11 | 2026-09-29 | Bloquant : 100 % sur les moteurs, 80 % sur domaine et données. Sa compatibilité avec Kotlin 2.5 et AGP 9.4 est **à vérifier au spike** ; sinon, non bloquant jusqu'à une version alignée |
| Spotless + ktlint | 8.12.0 + 1.8.0 | 2026-11-21 / 2025-12-15 | Bloquant si le parseur de ktlint 1.8 accepte la syntaxe 2.5 ; sinon, non bloquant |
| detekt | 2.0.0-alpha.7 | 2026-11-29 | **Préversion acceptée.** ~~Non bloquante.~~ **Bloquante depuis le 2026-12-16**, avec résolution de types (avenant du §8). La 1.23.8 stable est compilée contre un Kotlin trop ancien. On passera à la 2.0 stable dès sa sortie |
| Android Lint | avec AGP 9.4.1 | — | Bloquant |
| Compose Hot Reload | 1.3.0 | 2026-11-20 | Confort de développement sur le desktop |
| GitHub Actions | `actions/checkout` v7.0.1, `actions/setup-java` v6.3.0, `gradle/actions/setup-gradle` v6.4.1 | 2026-07-20 / 2026-11-14 / 2026-10-28 | **Voir l'ADR-003** : GitHub Actions (après un passage par GitLab, ADR-002) |

### 3.4 Serveur (M6, relevé à titre indicatif et à revérifier en M6)

Ktor 3.6.2 (2026-11-26) · pilote PostgreSQL 42.7.15 (2026-11-23) · Flyway 13.13.0 (2026-11-19) · Exposed 1.6.1 (2026-11-04) · PowerSync Kotlin 1.16.3 (2026-12-08), en plan B seulement.

## 4. Options écartées

| Option | Raison |
|---|---|
| AGP 9.5.3 | Hors de la plage validée par KGP 2.5.0 (§2). Rien dans la 9.5 n'est indispensable au socle (M1-M5) |
| Gradle 9.9.3 | Hors de la plage pleinement compatible avec KGP 2.5.0 |
| Room 2.8.5 | Pas de cible web |
| SQLDelight 2.4.1 | Viable, mais requêtes entièrement asynchrones sur le web, et l'annexe §3.3 impose Room 3 |
| Material3 Adaptive 1.4.0-alpha01, Koin 4.3.0-Beta1, Room 3.1.0-alpha04 | Préversions sans besoin indispensable |
| Paparazzi | Android seulement ; la 2.0 est en alpha. Roborazzi couvre aussi le desktop |
| Firebase via GitLive | Pas de hors ligne garanti sur JVM et web, modèle NoSQL mal adapté à la comptabilité (D §3) |

## 5. Conséquences

- **Structure imposée par AGP 9** : le plugin `com.android.application` ne peut pas cohabiter avec le plugin KMP. Le point d'entrée Android vit donc dans un module `androidApp` séparé, et les modules partagés utilisent `com.android.kotlin.multiplatform.library`. La cible s'appelle `android`, plus `androidTarget`. Le découpage détaillé des modules sera arrêté en phase 3 (ADR-00x « Modularisation »).
- **Montées de version** : on revoit cet ADR à chaque version mineure de Kotlin. Prochain rendez-vous : Kotlin 2.5.20 (mars 2027), pour passer à AGP 9.5 ou plus et à Gradle 9.9 ou plus si la table de compatibilité les couvre.
- **Poste de développement** : `platforms;android-37.0` présent (vérifié le 2026-12-09) ; Gradle utilise le JDK 21 (`org.gradle.java.home` ou les toolchains Gradle) ; un émulateur API 35 existe déjà (`Perf_API35`). Une image API 36 ou 37 sera ajoutée pour les tests.
- **Web (M6)** : `worker.js` de `sqlite-web` à héberger soi-même ; une seule connexion, donc pas de multi-onglet ; navigateurs Chrome 119+, Firefox 120+, Safari 18.2+.

## 6. Spike de compilation, jour 1 de M1 (porte de cet ADR)

Avant tout code de production, un projet minimal doit compiler et se lancer avec exactement ces versions :
1. `androidApp`, `desktopApp` et `webApp` (Wasm) affichent un écran Compose avec le thème Material3 1.5 ; vérifier le statut d'`MaterialExpressiveTheme`.
2. Une entité Room 3 avec KSP 2.3.15 : insertion et lecture sur Android et sur JVM.
3. `Uuid.generateV7()` dans `commonMain`.
4. Kover, Spotless/ktlint et detekt 2.0.0-alpha.7 s'exécutent sans planter.

**Si une étape échoue**, l'ordre de repli est le suivant : AGP 9.5.3 (si le problème vient d'AGP), puis Kotlin 2.4.21 avec AGP 9.3.x, puis l'outil concerné passé en non bloquant. Chaque repli est consigné dans un avenant à cet ADR.

## 7. Avenant du spike de M1 (2026-12-10)

Bibliothèques ajoutées au catalogue par le spike, absentes des tableaux du §3. Versions **stables** relevées le 2026-12-10, à la source :

| Élément | Version | Date | Source | Pourquoi |
|---|---|---|---|---|
| Konsist | **0.18.1** | 2026-10-10 | MC `com.lemonappdev:konsist` (la 1.0.0-beta.1 n'est pas retenue) | Gardes d'architecture R1, R3, R6, R7 (`modules.md` §3) |
| Activity Compose | **1.13.0** | — | GM `androidx.activity:activity-compose` | `setContent` dans `androidApp` |
| JUnit 4 | **4.13.2** | 2021-02-13 | MC `junit:junit` | Exécuteur des tests d'image Roborazzi sur la JVM |
| `compileSdk` | **37.1** (`targetSdk` reste **37**) | — | dl.google.com/android/repository : `platforms;android-37.1` stable | Les AAR de Compose 1.13.0 exigent l'API 37.1 au moins (`checkAarMetadata`) ; AGP 9.4.1 l'accepte |

Les résultats du spike lui-même (réussites, replis) sont consignés dans `docs/03-architecture/spike-m1-rapport.md`.

## 8. Avenant du 2026-12-16 : detekt bloquant

**Décision amendée.** Le §3.3 disait de detekt « préversion acceptée, non bloquante ». Il casse désormais le build : décision de la coordination du 2026-12-16, sur une demande de la Revue. Une garde qui ne casse rien est une garde morte.

**Ce qui change :**
- `ignoreFailures = false` dans `pisca.quality.gradle.kts` : une remarque fait échouer `check`, que la CI lance.
- `check` dépend des tâches avec résolution de types : `detektMain`, `detektMainJvm` et `detektMainAndroid`. Les tâches par jeu de sources (`detektCommonMainSourceSet`…), branchées depuis le spike, analysent sans types. `ForbiddenMethodCall` (R6) n'y relevait rien : un `Thread.sleep(10)` passait.
- **Wasm.** detekt n'a pas de tâche typée pour Wasm, donc `check` garde `detektWasmJsMainSourceSet` et `detektWebMainSourceSet`, qui analysent sans types. Conséquence : **les règles qui ont besoin des types ne s'appliquent pas au code Wasm**, `ForbiddenMethodCall` comprise. Quand le web aura du code (M6), R6 y restera garantie par Konsist (`ArchitectureRulesTest`, sur le texte des sources). `webApp` n'applique pas encore detekt : il sera branché en M6, quand le module aura du code.
- **Aucune baseline.** La seule, `config/detekt/baseline/designsystem-main.xml` (deux `UnusedImport` de `core:designsystem`, module tenu par le lot M1c), est retirée avec M1c : les deux imports sont supprimés. `pisca.quality.gradle.kts` lit encore une baseline `config/detekt/baseline/<module>-main.xml` si elle existe ; il n'y en a plus aucune.

**Version inchangée.** C'est toujours la 2.0.0-alpha.7. Le risque d'une préversion bloquante est une fausse remarque qui casse le build. Dans ce cas, la remarque va dans la baseline avec son motif écrit, et ce choix est consigné ici.

Preuves : `docs/04-journal/m1-qualite.md`.

## 9. Avenant du 2026-12-26 : test de recréation de l'activité

Bibliothèques de test ajoutées pour `RecreationTest` (`androidApp`), qui recrée vraiment l'activité sur la JVM. Versions stables relevées à la source le 2026-12-25 :

| Élément | Version | Source | Pourquoi |
|---|---|---|---|
| Robolectric | **4.18.1** | MC `org.robolectric:robolectric` | Exécute l'activité Android sur la JVM. Il télécharge aussi son image d'Android 16 (`android-all-instrumented`, environ 220 Mo) au premier test |
| AndroidX Test Core | **1.7.0** | GM `androidx.test:core` | `ActivityScenario.recreate()` |
| Compose UI Test (Android) | **1.13.0** | GM `androidx.compose.ui:ui-test-junit4` et `ui-test-manifest` | Lit et touche les écrans. La 1.13.1 existe ; on garde la version de Compose UI que tire Compose Multiplatform 1.13.0 |

**API 36, pas 37.** Robolectric tourne ici sur l'image de l'API 36, alors que l'app vise l'API 37 : ce qui est propre à l'API 37 n'est pas couvert par ce test.

## Annexe — relevé des versions

Script exécuté le 2026-12-09 (bash) : pour chaque artefact, lecture de `maven-metadata.xml`, filtrage des versions `alpha`, `beta`, `rc`, `dev`, `eap` et `snapshot` (à relancer en filtrant aussi `next` : pour Vico, `latest` et `release` pointent sur `3.4.0-next.2`, constaté le 2026-12-15), tri par version, et relevé de `lastUpdated`. Préversions vues au même moment, non retenues : AGP 9.6.0-alpha08, Room 3.1.0-alpha04, sqlite 2.8.0-alpha04, Koin 4.3.0-Beta1, Material3 Adaptive 1.4.0-alpha01, Hot Reload 1.4.0-alpha01, Vico 3.4.0-next.2.

## 10. Avenant du 2027-01-02 : pliure simulée

`material3-adaptive`, déjà retenue ici, entre dans `composeApp` avec le lot V5c : elle donne la pliure de l'appareil. Pour l'éprouver sur la JVM, une bibliothèque de test, relevée à la source le 2027-01-02 :

| Élément | Version | Source | Pourquoi |
|---|---|---|---|
| AndroidX Window Testing | **1.5.0** | GM `androidx.window:window-testing` | Simule une pliure dans `FoldTest`. La 1.5.1 existe ; on garde la version d'AndroidX Window que tire Material3 Adaptive 1.3.0 |
