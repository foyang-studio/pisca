# Journal du lot M1c : composants et écran d'ouverture

- Brief : `.team/briefs/m1.md` (lot M1c). Porte : `docs/03-architecture/jalons.md` §2, M1.
- Branche `m1c/composants-ouverture`, empilée sur `m1a/socle-design-system` (PR #12).
- Début du lot : **2026-12-15**.

## 1. Ce qui est fait

| Étape | Contenu | Preuve |
|---|---|---|
| Gardes C1 (revue de la PR #12) | Fermées en premier. R2 voit aussi `Text(if (…) "…" else …)`, `Snackbar("…")`, `append("…")`. R4 dimension voit `n.dp` sur un nombre venu d'ailleurs, `0.5.em`, `DpSize(…)`, `16.toDp()` ; elle ne fait plus d'exception pour le design system (seuls les tokens générés y échappent). R4 animation voit `SpringSpec(…)`, `TweenSpec(…)` et n'exempte plus que `motion/`. R4 durée voit `delay(300)` et `2.seconds` | 30 violations volontaires, toutes refusées (§3) |
| `core:model` | `Money` (unités mineures en `Long`, devise ISO 4217 ; addition refusée entre devises), `CurrencyCode`, `Estimate` (valeur et fourchette) | `MoneyTest` (4 tests) |
| Composants (composants.md §1 à §8) | Dans `core:designsystem/components` : `MoneyFigure`, `RangeFigure`, `FeedButton` et `SatietyFeedControl`, `TaskRow`, `AdvisorCard`, `CostGauge`, `QuickEntry`, `PaletteSwatchGroup`, et `PiscaIcons` (17 icônes au trait, grille de 24). Ils reçoivent des textes déjà formatés : le design system ne dit rien, il dessine | Une preview par composant, paramétrée en clair, sombre et 200 % : 24 images |
| Écran d'ouverture (ADR-004, concept A « Goutte ») | `core:designsystem/opening` : `OpeningTimeline` (déroulé pur sur l'horloge du processus : relais, plafond, dévoilement à `max(T − 220, données)` ou au toucher, attente, versions longue, courte, fixe, aucune), `GoutteChoreography` (repères de `splash.js`), `GoutteDrawing` (fond, halo, caustiques basse résolution, bulles, ondes, monogramme, goutte, éclat, sonar), `OpeningScreen` (logotype lettre à lettre, nom de la ferme, signature, version, dévoilement en cercle depuis le point du i ou en fondu) | `OpeningTimelineTest` (10 tests) ; 8 images : relais, montée, chute, impact, attente, dévoilement, version courte, version fixe |
| `core:ui` (nouveau module) | Formateurs (`PiscaNumbers` : U+202F, U+2212, U+00A0, virgule ; `MoneyFormatter`), lecture TalkBack (`spokenMoney` : chiffres sans séparateur, « moins », nom de la devise), enveloppes métier `MoneyText`, `EstimateText`, `CostOfKg`, et l'hôte de l'ouverture `Opening` (horloge du processus par plateforme, données, toucher). Les textes sont ses ressources | `PiscaNumbersTest` (5), `MoneyTextTest` (4, lecture TalkBack), `OpeningTest` (3, sur l'horloge de Compose) |
| Premier consommateur | `composeApp` pose `Opening` par-dessus `NavDisplay`. Les features dépendent de `core:ui` par leur convention (modules.md §6) | Compilé sur Android et JVM |
| Splash système (étage 1) | `androidApp` : thème de démarrage, `windowSplashScreen*` sur Android 12+, fond de fenêtre équivalent avant ; monogramme vectoriel de 160 dp ; vue système retirée sans animation de sortie | APK compilé, lint |
| Version de l'app | Une seule source : `pisca.versionName` dans `gradle.properties`, lue par Android, le paquet MSI et l'écran d'ouverture (`BuildInfoTask`, build-logic) | Compilé |

Build locale (Windows), le 2026-12-15 :

```
./gradlew spotlessCheck checkVersionsAgainstAdr check koverVerify :androidApp:lintDebug :webApp:compileKotlinWasmJs :androidApp:assembleRelease
BUILD SUCCESSFUL
```

detekt : 0 remarque (17 relevées au premier passage, corrigées sans toucher la configuration : types publics dans leur propre fichier, composants découpés en sous-composables privés, chorégraphie du logotype séparée de celle du décor). APK `release` universel, mesuré en local : 6 481 131 octets. La CI de M1a mesurait 6 408 436 octets ; la comparaison exacte se lira sur la CI de cette PR.

Rebase sur `main` (`ba990a0`, detekt bloquant et R12), le 2026-12-23. La même porte, avec `-x verifyRoborazziJvm` en attendant les images de la CI : BUILD SUCCESSFUL. Pour y arriver :
- R12 : huit types publics sortis dans leur propre fichier (MoneyStyle, MoneyTone, OpeningVersion, OpeningScene, OpeningReveal, OpeningFrame, MoneyNotation, CurrencyCode).
- detekt avec résolution de types : onze remarques que l'analyse sans types ne voyait pas (imports et variables inutilisés, lambdas finales, `play()` à six paramètres ramené à cinq par `OpeningAnchors.lifted`).
- Les deux `UnusedImport` de la baseline sont supprimés, la baseline `designsystem-main.xml` est retirée et l'ADR-001 §8 le dit.
- MoneyFigure à 200 % : « 194 000 F » se coupait au milieu du nombre (image de la CI). Le montant tient désormais sur une ligne et rapetisse jusqu'à la moitié de son corps (`TextAutoSize.StepBased`).

PR : https://github.com/foyang-studio/pisca/pull/21. Les 32 images de référence viennent du run roborazzi-record 51318579881 et ont été relues une à une. La CI de la PR passe, `verifyRoborazziJvm` compris (run 51321117097).

**La vérification des images mord (R9).** Une PR jetable (#22, fermée sans fusion) passait le padding haut de TaskRow de `space3` à `space5`. Le run 51322462657 échoue : `ComponentScreenshotTest > taskRow`, image `task-row-light.png`, avec le texte décalé sur toute la hauteur dans `task-row-light_compare.png`. La vérification ne fait foi qu'en CI : sur Windows, le rendu du texte diffère des références Ubuntu (`ci.md`).

## 2. Écarts et décisions

- **Composants visuels dans `core:designsystem`, textes dans `core:ui`.** modules.md interdit au design system tout texte visible. Les composants prennent donc des chaînes formatées et, pour leur géométrie, des `Long` (bornes d'une fourchette, coût et prix). `core:ui` porte les formateurs, les gabarits de lecture et les enveloppes qui prennent un `Money` ou un `Estimate`. Le design system ne dépend pas de `core:model`.
- **Symbole « F » et nom lu « francs CFA ».** Ressources de `core:ui`, en attendant le pack pays (M2). Une devise inconnue s'écrit par son code ISO, à deux décimales.
- **Nommage de l'ADR-004.** L'ADR parle d'un état `OpeningState(relaisMs, donneesPretes, situation, reduit)`. Le code le coupe en deux : `OpeningTimeline(version, relais)`, immuable, et `frameAt(maintenant, donnéesPrêtes, toucher)`, pure. Le composant garde le nom `OpeningScreen`, dans `core:designsystem`.
- **Hôte de l'ouverture dans `core:ui`.** modules.md place l'étage 2 dans `composeApp`. L'assemblage le pose bien (au-dessus de la navigation) ; la lecture de l'horloge et les textes sont dans `core:ui`, pour que le design system ne lise ni horloge ni ressource.
- **Version longue à chaque lancement à froid, nom de ferme vide.** L'ADR veut la version longue une fois par `versionCode`, retenue dans DataStore, et le nom de la ferme vient de la base : les deux relèvent de M1b. En attendant, `App` joue la version longue, avec un nom vide et des données prêtes d'emblée. À brancher quand la ferme sera lue.
- **Caustiques sans AGSL.** L'ADR prévoit un `RuntimeShader` sur Android 13+ et un repli dessiné. Seul le repli est fait : une grille basse résolution (une cellule pour 2,5 unités de 2 dp) recalculée à chaque image puis agrandie avec lissage, comme la référence jouable. Le halo est construit une fois par taille d'écran ; seule son opacité varie.
- **Splash système sans `core-splashscreen`.** La bibliothèque n'est pas dans l'ADR-001. Android 12+ passe par les attributs `windowSplashScreen*` et `splashScreen.setOnExitAnimationListener` ; avant, le fond de fenêtre porte la même image. Pas d'image de marque système : la signature n'apparaît qu'à la première image Compose (voir §4).
- **Couleurs du splash système** : `androidApp/src/main/res/values/splash_colors.xml` recopie `sys.brand`. Le générateur de tokens ne les écrit pas encore ; une couleur de marque changée se reporte à la main.
- **Étiquettes d'animation retirées.** `animateFloatAsState(…, label = "chevron")` tombait sous R2 : ce sont des noms pour l'inspecteur, pas du texte lu. Retirées plutôt que d'assouplir la garde.
- **`Color.Transparent` reste permis** : c'est l'absence de couleur (fond d'une ligne au repos, découpe du dévoilement en `BlendMode.Clear`), pas un choix de teinte.
- **Ajustements vus sur les images** : le raisonnement d'une carte du conseiller ne propose « plus de détails » que s'il dépasse ses deux lignes ; à 200 %, la colonne de l'heure d'une tâche s'élargit au lieu de couper « 6 h 30 » ; les pastilles de palette passent à la ligne au lieu de couper « Dynamique » ; la jauge en perte écrit la perte au kg à côté du mot « Perte ».

## 3. Les gardes mordent (violation volontaire, puis retrait)

Trente lignes ajoutées en fin de fichier, 26 dans `feature/today/TodayScreen.kt` et 4 dans `core/designsystem/components/TaskRow.kt`, puis `./gradlew :konsist:test`. Les cinq tests R2 et R4 échouent ; chaque ligne est citée par sa garde. Les fichiers sont ensuite restaurés et `:konsist:test` repasse au vert.

| Garde | Lignes refusées |
|---|---|
| R2 | `Text(modifier = Modifier, text = "Bonjour")` ; `Icon(…, contentDescription = "Fermer")` ; `Label(title = "Valider")` ; `Text(if (ok) "Oui" else "Non")` ; `Text(buildString { append("Bonjour") })` ; `Snackbar("Enregistré")` ; `Text("Bonjour")`, aussi dans `TaskRow.kt` |
| R4 couleur | `Color.Red`, aussi dans `TaskRow.kt` ; `Color(255, 0, 0)` ; `Color(red = 1f, green = 0f, blue = 0f)` ; `Color.hsl(…)` ; `Color(0xFF113834)` |
| R4 dimension | `(8 * 2).dp` ; `Dp(value = 16f)` ; `TextUnit(16f, TextUnitType.Sp)` ; `0.5.em` ; `DpSize(width = 4f.toDp(), …)` ; `16.toDp()` ; `n.dp` ; `16.dp` dans `TaskRow.kt` |
| R4 durée et animation | `spring<Float>(dampingRatio = 0.5f, stiffness = 300f)` ; `tween<Float>(durationMillis = DURATION)` ; `snap<Float>(150)` ; `SpringSpec<Float>(0.5f, 300f)` ; `TweenSpec<Float>(300)` ; `delay(300)` ; `2.seconds` ; `spring<Float>()` dans `TaskRow.kt` |

Restent hors de portée d'une lecture de texte : une chaîne passée par une variable (`val t = "Bonjour"; Text(t)`), une couleur rendue par une fonction maison, une durée dans une constante d'un autre fichier passée à `tween`. La revue des écrans reste le filet.

## 4. Non vérifié à ce stade

- **Images de référence sous Ubuntu.** Les 32 nouvelles images (24 de composants, 8 d'ouverture) sont produites par le workflow `roborazzi-record` et relues une à une avant d'être versionnées. Sous Windows, elles ne servent qu'à la relecture : le rendu des polices y diffère.
- **Rendu sur un appareil.** Aucun émulateur lancé dans ce lot : ni l'ouverture (fluidité, 60 images par seconde avec la grille des caustiques recalculée à chaque image), ni les haptiques, ni TalkBack sur un vrai lecteur d'écran (seules les descriptions sont vérifiées, par test).
- **Identité au pixel entre la dernière image système et la première image Compose** (ADR-004). Même fond, même monogramme de 160 dp au même centre, par construction ; pas mesurée. La signature, absente du splash système faute d'image de marque, apparaît à la première image Compose.
- **Splash avant Android 12** : le fond de fenêtre n'est vu sur aucun appareil.
- **Horloge du processus sur desktop et sur le web.** Le JVM compte depuis le démarrage de la machine virtuelle, le navigateur depuis l'ouverture de la page. Sur desktop, un démarrage lent mange tout le budget et l'ouverture passe directement au dévoilement. L'app desktop n'a pas été lancée ; le web n'utilise pas encore `App`.
- **Mesures ENF-3.6** (`StartupTimingMetric`, `FrameTimingMetric`) : pas de module de mesure dans ce lot.
- **Position de la goutte sur le i** : calculée depuis la boîte de la lettre (12 % du corps sous son haut, côté de 20 % du corps), comme `splash.js`. Juste sur les images JVM ; à revoir sur Android, où l'interlignage de Sora peut décaler la boîte.
- **Lecture des montants par TalkBack en français** : « 194000 francs CFA » doit se dire « cent quatre-vingt-quatorze mille francs CFA ». C'est le comportement attendu des voix françaises ; pas entendu.
