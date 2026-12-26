# Qualité — cibles chiffrées

Ce document arrête les cibles que les exigences non fonctionnelles renvoient à la phase 3. Elles ne peuvent pas descendre sous les ENF sans l'accord du fondateur.

Chaque cible dit :
- **comment** elle se mesure ;
- **où** : sur quel appareil ;
- **quand** : à partir de quel jalon elle bloque.

## 1. Appareil de référence

- **Principal :** le téléphone d'Audrey, dès que son modèle est connu (`recueil-audrey.md`).
- **D'ici là :** un **Android milieu de gamme de 2023**. L'émulateur `Perf_API35`, réglé à 4 cœurs et 3 Go de RAM, sert de substitut pour les tendances seulement. **Un émulateur ne mesure pas un démarrage réel** : les cibles de performance se valident sur un appareil physique, à la porte de M2.
- **Desktop :** le PC du fondateur sous Windows 11. Web (M6) : Chrome stable sur ce même PC.

## 2. Cibles

| # | Cible | Mesure | Outil | Bloquant à partir de |
|---|---|---|---|---|
| Q1 | **Démarrage à froid ≤ 1,5 s** jusqu'à Aujourd'hui utilisable (ENF-3.1), écran d'ouverture compris (ADR-004) | Médiane de 10 lancements, processus tué, Baseline Profile installé | Macrobenchmark `StartupTimingMetric` + `reportFullyDrawn()` | M2 (mesuré dès M1) |
| Q2 | **Nourri : retour ≤ 100 ms, écriture ≤ 300 ms** (ENF-3.2) | P90 sur 50 taps | Trace Perfetto (sections `Nourri.feedback`, `Nourri.write`) | M2 |
| Q3 | **Images perdues** : < 1 % d'images au-delà du budget sur l'écran d'ouverture, les transitions principales et Nourri (ENF-3.6) | P90 `frameOverrunMs` < 0 ; `frameDurationCpuMs` P95 sous le budget de l'écran (8,3 ms à 120 Hz, 16,7 ms à 60 Hz) | Macrobenchmark `FrameTimingMetric` (parcours P1-P9 de `mouvement.md` §6) | M2 |
| Q4 | **Défilement** sans image perdue visible à 10 000 événements par lot (ENF-3.3) | Même métrique, liste de l'historique | `FrameTimingMetric` | M3 |
| Q5 | **Main thread** : aucun accès base ni calcul de moteur (ENF-3.4) | StrictMode en debug (mort sur violation) ; Konsist : les DAO sont `suspend` ou `Flow` | StrictMode + Konsist | M1 |
| Q6 | **Taille de l'APK ≤ 15 Mo par ABI** (ENF-3.5, budget indicatif devenu cible) ; polices ≤ 1,1 Mo de fichiers embarqués (décision du fondateur du 2026-12-15, qui remplace celle du 2026-12-10 ; gardé par `EmbeddedFontsTest`) | Taille téléchargée d'arm64-v8a, release R8 | `apkanalyzer` en CI, écart affiché à chaque PR | M1 (alerte), M2 (bloquant) |
| Q7 | **Recherche ≤ 50 ms par frappe** avec 10 000 ventes et 500 clients (ADR-013) | P90 | Microbenchmark JVM et test sur l'appareil de référence | M3 |
| Q8 | **Sessions sans plantage ≥ 99,5 %** (ENF-4.1) | Avant M7 : journal local, compté sur la ferme d'Audrey (sessions avec plantage / sessions) ; à partir de M7 : Sentry UE | Journal local, puis Sentry | M7 (suivi dès M2) |
| Q9 | **Couverture** : moteurs **100 %** des lignes et branches ; `core:domain` et `core:data` ≥ 80 % (ENF-9.1) | Kover, sur la JVM | Kover (bloquant si sa compatibilité est confirmée au spike, ADR-001) | M1 |
| Q10 | **Accessibilité WCAG 2.2 AA** (ENF-5) : contrastes AA par script sur les tokens ; cibles ≥ 48 dp (≥ 56 dp pour Nourri, Mort, appétit) ; libellés TalkBack ; police à 200 % sans troncature | Script des tokens (`docs/02-design/outils/tokens.py`, 0 échec) ; Compose UI Test (`assertTouchHeightIsAtLeast`) ; tests d'image à `fontScale` 2,0 et à chaque accord typographique | Script, Compose UI Test, Roborazzi | M1 |
| Q11 | **Zéro avertissement** de compilation ou de lint sans justification écrite ; zéro `TODO` sur `main` (ENF-9.3) | `allWarningsAsErrors` ; detekt ; Android Lint ; recherche de `TODO` en CI | Gradle, CI | M1 |
| Q12 | **Golden tests** : 100 % au vert, tolérance 0 F (O3, `golden-tests.md`) | Tests JVM | kotlin-test | Selon le jalon de chaque moteur |
| Q13 | **Restauration** : après sauvegarde puis restauration, tous les écrans montrent les mêmes chiffres (CA-41.1) | Test de CI : base de démonstration → sauvegarde → base vide → restauration → comparaison des projections et des captures | JVM + Roborazzi | M2 |
| Q14 | **Hors ligne** : parcours complet en mode avion (ENF-1.1) | Test manuel à chaque porte, plus test d'instrumentation réseau coupé | Porte de jalon | M1 |
| Q15 | **Écriture verte** : chaque table écrite a un chemin qui la relit (méthode FOYANG) | Test : chaque entité Room a au moins une requête de lecture utilisée par un dépôt | Konsist | M2 |

## 3. Porte de qualité d'un jalon

Un jalon n'est pas clos tant que :
- la CI est verte sur `main`, `verifyRoborazziDebug` compris ;
- les cibles bloquantes du jalon tiennent, mesurées et consignées dans le journal du jalon ;
- les **articles d'aide** de ses fonctions sont livrés (garde CA-05.3) ;
- la section **« Non vérifié à ce stade »** du journal est remplie ;
- le parcours en mode avion est fait sur un appareil réel.

Le détail par jalon est dans `jalons.md`.

## 4. Non vérifié à ce stade

- **Démarrage :** aucune cible n'est mesurée, puisqu'il n'y a pas de code. Le budget de 1,5 s, écran d'ouverture compris, n'est qu'une exigence (ADR-004 ; `identite.md` §5.7).
- **Taille :** le budget de l'APK n'est pas réparti par bibliothèque. Une première mesure se fait au spike.
- **Appareil de référence :** il n'est pas encore désigné.
