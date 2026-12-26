# Journal du lot M1c : composants et écran d'ouverture

- Brief : `.team/briefs/m1.md` (lot M1c). Porte : `docs/03-architecture/jalons.md` §2, M1.
- Branche `m1c/composants-ouverture`, rebasée sur `main` (`ba990a0`) après la fusion de M1a (PR #12).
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
- MoneyFigure à 200 % : « 194 000 F » se coupait au milieu du nombre (image de la CI). Premier correctif (rapetissement automatique) retiré après la revue (B2) : la spécification l'emporte, voir §2.

PR : https://github.com/foyang-studio/pisca/pull/21. Les 32 images de référence viennent du run roborazzi-record 51318579881 et ont été relues une à une. La CI de la PR passe, `verifyRoborazziJvm` compris (run 51321117097).

**La vérification des images mord (R9).** Une PR jetable (#22, fermée sans fusion) passait le padding haut de TaskRow de `space3` à `space5`. Le run 51322462657 échoue : `ComponentScreenshotTest > taskRow`, image `task-row-light.png`, avec le texte décalé sur toute la hauteur dans `task-row-light_compare.png`. La vérification ne fait foi qu'en CI : sur Windows, le rendu du texte diffère des références Ubuntu (`ci.md`).

## 2. Écarts et décisions

- **Composants visuels dans `core:designsystem`, textes dans `core:ui`.** modules.md interdit au design system tout texte visible. Les composants prennent donc des chaînes formatées et, pour leur géométrie, des `Long` (bornes d'une fourchette, coût et prix). `core:ui` porte les formateurs, les gabarits de lecture et les enveloppes qui prennent un `Money` ou un `Estimate`. Le design system ne dépend pas de `core:model`.
- **Symbole « F » et nom lu « francs CFA ».** Ressources de `core:ui`, en attendant le pack pays (M2). Une devise inconnue s'écrit par son code ISO, à deux décimales.
- **Nommage de l'ADR-004.** L'ADR parle d'un état `OpeningState(relaisMs, donneesPretes, situation, reduit)`. Le code le coupe en deux : `OpeningTimeline(version, relais)`, immuable, et `frameAt(maintenant, donnéesPrêtes, toucher)`, pure. Le composant garde le nom `OpeningScreen`, dans `core:designsystem`.
- **Hôte de l'ouverture dans `core:ui`.** modules.md place l'étage 2 dans `composeApp`. L'assemblage le pose bien (au-dessus de la navigation) ; la lecture de l'horloge et les textes sont dans `core:ui`, pour que le design system ne lise ni horloge ni ressource.
- **Version longue à chaque lancement à froid, nom de ferme vide.** L'ADR veut la version longue une fois par `versionCode`, retenue dans DataStore, et le nom de la ferme vient de la base : les deux relèvent de M1b. En attendant, `App` joue la version longue, avec un nom vide et des données prêtes d'emblée. À brancher quand la ferme sera lue.
- **Caustiques sans AGSL.** L'ADR prévoit un `RuntimeShader` sur Android 13+ et un repli dessiné. Seul le repli est fait : une grille basse résolution (une cellule pour 2,5 unités de 2 dp) recalculée à chaque image puis agrandie avec lissage, comme la référence jouable. Le halo est construit une fois par taille d'écran ; seule son opacité varie. Après la revue : la grille est figée pendant l'attente, et les caustiques s'éteignent pour de bon si trois images dépassent 34 ms (`Caustics.watch`, `CausticsTest`).
- **Splash système sans `core-splashscreen`.** La bibliothèque n'est pas dans l'ADR-001. Android 12+ passe par les attributs `windowSplashScreen*` et `splashScreen.setOnExitAnimationListener` ; avant, le fond de fenêtre porte la même image. Pas d'image de marque système : la signature n'apparaît qu'à la première image Compose (voir §4).
- **Couleurs du splash système** : `androidApp/src/main/res/values/splash_colors.xml` recopie `sys.brand`. Le générateur de tokens ne les écrit pas encore ; une couleur de marque changée se reporte à la main.
- **Étiquettes d'animation retirées.** `animateFloatAsState(…, label = "chevron")` tombait sous R2 : ce sont des noms pour l'inspecteur, pas du texte lu. Retirées plutôt que d'assouplir la garde.
- **`Color.Transparent` reste permis** : c'est l'absence de couleur (fond d'une ligne au repos, découpe du dévoilement en `BlendMode.Clear`), pas un choix de teinte.
- **Ajustements vus sur les images** : le raisonnement d'une carte du conseiller ne propose « plus de détails » que s'il dépasse ses deux lignes ; à 200 %, la colonne de l'heure d'une tâche s'élargit au lieu de couper « 6 h 30 » ; les pastilles de palette passent à la ligne au lieu de couper « Dynamique » ; la jauge en perte écrit la perte au kg à côté du mot « Perte ».

## 2 bis. Revue de la PR #21 (`revue:bloque` sur `42a2673`)

- **B1, sémantique des boutons.** `FeedButton` et ses « − » / « + » posent leur description sans effacer le rôle ni l'action (`semantics`, plus `clearAndSetSemantics`). `FeedButtonSemanticsTest` lit l'arbre : rôle Button, OnClick, OnLongClick, et Disabled pour « − » quand la ration ne peut plus baisser. Rouge avant le correctif (2 échecs), vert après.
- **B2, montants à 200 %.** Le montant ne rapetisse jamais. Le nombre ne se coupe pas : espaces insécables entre les groupes de chiffres. La seule coupure permise est entre le nombre et la devise (`MoneyFormatter.CURRENCY_BREAK`, une espace sécable posée par le formateur de `core:ui`). Si le nombre seul dépasse la ligne, `MoneyFigure` lui donne toute la largeur et empile la flèche au-dessus. En dernier recours (décision de la Coordination, option a), si le nombre seul dépasse encore, il se coupe entre deux groupes de chiffres, jamais dans un groupe : `groupBreakable` ajoute une espace sans chasse après chaque séparateur de groupes, et `MoneyFigure` ne prend cette variante que dans ce cas. Le signe reste collé au premier groupe ; la lecture TalkBack ne change pas. `MoneyFigureBreakTest` reprend le cas « 19400 / 0 F » (moneyHero, 200 % linéaire, 400 dp) : il échoue si une ligne coupe un groupe, et un second test montre que sans la variante la coupure tomberait bien dans un groupe. composants.md §1 en fait la règle 4 ; la preview « montant long » a son image à 200 %.
- **B3, app desktop empaquetée.** `java.management` ajouté aux modules de l'image d'exécution (`pisca.desktop.application`). Preuve ci-dessous (§3 bis).
- **Gardes élargies** (§3). R4 voit une constante locale, une opacité écrite et `Color(-65536)` ; R2 voit `BasicText`, `Text(text = if …)`, `?: "…"`, `when`, `AnnotatedString("…")` et `Icon(…, "…")`. Les six constantes de design locales sont passées en tokens de composant (`FeedButton.DISABLED_*_OPACITY`, `TaskRow.PAST_OPACITY`, `PaletteSwatch.WALLPAPER_SHARE`, `RangeFigure.*_BAND_SHARE`), les paramètres de l'ouverture en `MotionTokens.Goutte`.

## 3 bis. L'app desktop empaquetée se lance (B3)

Sous Windows 11, le 2026-12-23, après l'ajout de `modules("java.management")` :

```
./gradlew :desktopApp:createDistributable        # BUILD SUCCESSFUL (dans la porte complète)
grep -c java.management desktopApp/build/compose/binaries/main/app/Pisca/runtime/release   # 1
desktopApp/build/compose/binaries/main/app/Pisca/Pisca.exe
```

Résultat : le processus tourne 30 s, sa fenêtre « Pisca » ouverte ; la sortie ne porte que `[INFO] [Koin] Started 1 definitions`, aucune `NoClassDefFoundError`. Processus arrêté ensuite. Pas en CI : le workflow ne construit pas l'image d'exécution (`createDistributable` demande le JDK de l'hôte et dure plusieurs minutes) ; c'est une vérification locale.

- **Remarques de la revue traitées** : previews ajoutées (`AdvisorCard` aux niveaux Info et Risque, `CostGauge` déplié, `RangeFigure` de largeur nulle), avec leurs images ; `Money` lève une `ArithmeticException` sur un débordement de `Long` (test) ; `captureAll` capture tous les modes et rapporte chaque échec ; le toucher de l'ouverture a son équivalent au clavier (Entrée, Espace) et une action de clic pour TalkBack. Restaient ouvertes, hors de ce lot : la garde R7 sur les horloges de `core:ui` (lues derrière une injection, à déplacer dans `core:platform` avec M1d), l'image de l'ouverture à 200 % et les jetons `CostGauge.marker` et `AdvisorCard.accentBar` partagés par d'autres composants ; les deux derniers sont fermés au §2 quater.

## 2 ter. Suite de la revue (PR de suite, après la fusion de la #21)

- **R2 sur plusieurs lignes.** Le formateur coupe les appels longs : `Icon(` avec ses arguments à la ligne et `text = if (…) { … } else { "…" }` échappaient à la garde. R2 regarde désormais les deux branches d'un `if` qui choisit un texte, en premier argument ou nommé `text =` à n'importe quelle place, avec ou sans accolades, et la description positionnelle d'`Icon` sur plusieurs lignes. Preuve au §3.
- **Documents accordés** : composants.md §1 annonce quatre règles ; ce journal (§2, §4) tient compte de l'extinction des caustiques et du lancement de l'app desktop.

## 2 quater. Restes de M1c (PR depuis `276768d`)

- **R2, l'elvis à la ligne.** `Text(` puis `s` puis `?: "Inconnu"` passait : la garde ne lisait le `?:` que sur la ligne de l'appel. Elle le cherche désormais dans tout l'appel, parenthèses imbriquées comprises, en premier argument ou nommé `text =`. Preuve au §3.
- **Traits partagés au niveau système.** `AdvisorCard.accentBar` servait aussi à `TaskRow`, et `CostGauge.marker` à `FeedButton`, `RangeFigure` et aux coches de `mouvement.html`. Ils deviennent `sys.stroke.accent` (4 dp) et `sys.stroke.emphasis` (3 dp) dans `base.json`. `tokens_kotlin.py` les écrit en `PiscaStroke` et `tokens.py` en `--stroke-*` ; les fichiers générés sont relancés, jamais modifiés à la main. Les valeurs ne changent pas, donc les images non plus. tokens.md §6 en fait la règle : un jeton `comp` ne sert qu'au composant qui le nomme.
- **L'ouverture à 200 %.** Une preview de l'attente, texte à 200 %, et sa capture `opening/HoldingLargest.png`, tirée de la CI (Ubuntu). Le premier rendu a montré deux défauts. Le logotype grossissait avec le texte et la goutte ne tombait plus sur son i. La signature, passée sur deux lignes, touchait le bord gauche. Le logotype est un dessin, comme l'icône et l'image du splash système : il garde sa taille, et TalkBack le lit « Pisca ». La signature garde ses marges. Le nom de l'élevage, la signature et la version grandissent, sans coupure.
- **Un rendu qui dépendait du contexte.** La signature centrée a fait échouer `SystemFrame` en CI : sa largeur mesurée change d'un pixel selon les tests déjà passés dans la même JVM (reproduit en local, la classe seule contre la suite entière), et, centrée, la ligne se décalait d'un demi-pixel. Ni course au chargement des polices (CMP les charge de façon bloquante sur la JVM), ni tolérance élargie : la signature reste alignée au début dans un bloc centré, comme avant, et son bord gauche tombe sur un pixel entier. À 200 %, ses deux lignes sont alignées à gauche dans ce bloc. En local, les neuf images de l'ouverture sont identiques entre la classe seule et la suite entière ; l'image à 200 % vient du run CI 51859445055 (tête 49b7c82), égale au pixel près à celle de la vérification.
- **Une comparaison fausse, corrigée.** Le message du commit 61eb232 dit les 53 autres images de l'artefact « identiques au pixel près » : la comparaison passait par `ImageChops.difference(…).getbbox()` sur des images RGBA, qui ne regarde que le canal alpha. Refaite en RGB puis sur l'alpha, sur l'artefact du run 51859445055 contre le dépôt : les 53 sont bien identiques, seule `opening/HoldingLargest.png` différait (zone 26,628 → 305,687), et elle est remplacée.

## 2 quinquies. Suite de la PR #24

- **La signature centrée, au pixel entier.** À 200 %, ses deux lignes sont centrées comme le reste de l'écran. `PixelCenteredText` mesure le texte, puis dessine chaque ligne décalée de `(largeur − ⌈largeur de la ligne⌉) / 2`, tronqué : le bord gauche de chaque ligne tombe sur un pixel entier, sans dépendre des fractions de la mesure. La tolérance des images n'a pas bougé. En local, les neuf images de l'ouverture sont identiques entre la classe seule et la suite entière ; les images de référence viennent de la CI (Ubuntu).
- **La cause donnée au §2 quater : non vérifiée.** Le §2 quater disait que la largeur mesurée de la signature changeait d'un pixel selon les tests déjà passés. Une sonde, le 2026-12-26 en local, mesure la même largeur dans les deux contextes (ligne de 270,464 px, boîte de 271 px), et la Revue ne l'a pas reproduite non plus. L'échec de `SystemFrame` en CI était réel, mais sa cause n'est pas établie. Le centrage au pixel entier ne dépend plus d'elle.
- **Limite de R2.** La garde lit l'elvis `?: "…"` dans un appel à `Text` avec un seul niveau de parenthèses imbriquées : `Text(nom(x) ?: "Inconnu")` est refusé, `Text(nom(f(x)) ?: "Inconnu")` passe. Une expression régulière ne suit pas une profondeur quelconque ; la garde n'est pas poussée plus loin (décision de la coordination). La revue reste le filet pour ce cas.

## 3. Les gardes mordent (violation volontaire, puis retrait)

Trente lignes ajoutées en fin de fichier, 26 dans `feature/today/TodayScreen.kt` et 4 dans `core/designsystem/components/TaskRow.kt`, puis `./gradlew :konsist:test`. Les cinq tests R2 et R4 échouent ; chaque ligne est citée par sa garde. Les fichiers sont ensuite restaurés et `:konsist:test` repasse au vert.

| Garde | Lignes refusées |
|---|---|
| R2 | `Text(modifier = Modifier, text = "Bonjour")` ; `Icon(…, contentDescription = "Fermer")` ; `Label(title = "Valider")` ; `Text(if (ok) "Oui" else "Non")` ; `Text(buildString { append("Bonjour") })` ; `Snackbar("Enregistré")` ; `Text("Bonjour")`, aussi dans `TaskRow.kt` |
| R4 couleur | `Color.Red`, aussi dans `TaskRow.kt` ; `Color(255, 0, 0)` ; `Color(red = 1f, green = 0f, blue = 0f)` ; `Color.hsl(…)` ; `Color(0xFF113834)` |
| R4 dimension | `(8 * 2).dp` ; `Dp(value = 16f)` ; `TextUnit(16f, TextUnitType.Sp)` ; `0.5.em` ; `DpSize(width = 4f.toDp(), …)` ; `16.toDp()` ; `n.dp` ; `16.dp` dans `TaskRow.kt` |
| R4 durée et animation | `spring<Float>(dampingRatio = 0.5f, stiffness = 300f)` ; `tween<Float>(durationMillis = DURATION)` ; `snap<Float>(150)` ; `SpringSpec<Float>(0.5f, 300f)` ; `TweenSpec<Float>(300)` ; `delay(300)` ; `2.seconds` ; `spring<Float>()` dans `TaskRow.kt` |

Seconde salve, après la revue : un fichier jetable `feature/today/…/ViolationsVolontaires.kt`, puis `./gradlew :konsist:test`. Six tests échouent, et ne citent que ce fichier ; le fichier est supprimé ensuite.

| Garde | Lignes refusées |
|---|---|
| R2 | `BasicText("Bonjour")` ; `Text(text = if (ok) "Oui" else "Non")` ; `Text(s ?: "Rien")` ; `Text(AnnotatedString("Poisson rouge"))` ; `Text(when (x) { 1 -> "Un" … })` ; `Icon(PiscaIcons.Feed, "Poisson")` |
| R4 dimension | `RV_SIZE.dp` ; `Dp(RV_SIZE.toFloat())` |
| R4 couleur | `Color(RV_RED)` ; `Color(-65536)` ; `Color(color = 0xFFFF0000)` |
| R4 durée | `delay(RV_MS)` ; `delay(timeMillis = 300)` |
| R4 opacité | `Modifier.alpha(0.37f)` |
| R4 constante locale | `const val RV_MS = 300L` ; `const val RV_OPACITY = 0.37f` |

Troisième salve, sur les formes écrites par le formateur, dans le même fichier jetable. R2 échoue et ne cite que lui ; le fichier est supprimé ensuite.

| Garde | Lignes refusées |
|---|---|
| R2 | `Icon(` puis `PiscaIcons.Feed,` puis `"Poisson",` sur trois lignes ; `Icon(imageVector = …, contentDescription = "Alerte")` sur plusieurs lignes ; `text =` puis `if (ok) { stringResource(…) } else { "Non" }` sur sept lignes ; `Text(modifier = Modifier, text = if (ok) stringResource(…) else "Jamais")` ; `BasicText(` puis `if (ok) "Oui" else "Non",` |

Quatrième salve, l'elvis rejeté à la ligne, dans le même fichier jetable. R2 échoue et ne cite que lui ; le fichier est supprimé ensuite.

| Garde | Lignes refusées |
|---|---|
| R2 | `Text(` puis `s` puis `?: "Inconnu",` ; `Text(` puis `text = nom(1)` puis `?: "Personne",` avant un `modifier =` ; `BasicText(` puis `s ?: "Vide",` |

Restent hors de portée d'une lecture de texte : une chaîne passée par une variable (`val t = "Bonjour"; Text(t)`), une couleur rendue par une fonction maison, une durée dans une constante d'un autre fichier passée à `tween`. La revue des écrans reste le filet.

## 4. Non vérifié à ce stade

- **Images de référence sous Ubuntu.** Les 32 nouvelles images (24 de composants, 8 d'ouverture) sont produites par le workflow `roborazzi-record` et relues une à une avant d'être versionnées. Sous Windows, elles ne servent qu'à la relecture : le rendu des polices y diffère.
- **Rendu sur un appareil.** Aucun émulateur lancé dans ce lot : ni l'ouverture (fluidité, 60 images par seconde ; l'extinction des caustiques sur un appareil qui perd des images n'est éprouvée que par test), ni les haptiques, ni TalkBack sur un vrai lecteur d'écran (seules les descriptions sont vérifiées, par test).
- **Identité au pixel entre la dernière image système et la première image Compose** (ADR-004). Même fond, même monogramme de 160 dp au même centre, par construction ; pas mesurée. La signature, absente du splash système faute d'image de marque, apparaît à la première image Compose.
- **Splash avant Android 12** : le fond de fenêtre n'est vu sur aucun appareil.
- **Horloge du processus sur desktop et sur le web.** Le JVM compte depuis le démarrage de la machine virtuelle, le navigateur depuis l'ouverture de la page. Sur desktop, un démarrage lent mange tout le budget et l'ouverture passe directement au dévoilement. L'app desktop empaquetée a été lancée une fois sous Windows (§3 bis) : elle démarre, mais la durée de l'ouverture sur un démarrage lent n'a pas été observée. Le web n'utilise pas encore `App`.
- **Mesures ENF-3.6** (`StartupTimingMetric`, `FrameTimingMetric`) : pas de module de mesure dans ce lot.
- **Position de la goutte sur le i** : calculée depuis la boîte de la lettre (12 % du corps sous son haut, côté de 20 % du corps), comme `splash.js`. Juste sur les images JVM ; à revoir sur Android, où l'interlignage de Sora peut décaler la boîte.
- **Lecture des montants par TalkBack en français** : « 194000 francs CFA » doit se dire « cent quatre-vingt-quatorze mille francs CFA ». C'est le comportement attendu des voix françaises ; pas entendu.
