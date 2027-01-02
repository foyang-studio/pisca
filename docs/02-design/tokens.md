# Tokens de Pisca

Source unique : [`tokens.json`](tokens.json), **généré** par [`outils/tokens.py`](outils/tokens.py) à partir des couleurs clés et de [`outils/base.json`](outils/base.json) (typographie, espacements, formes, élévations, mouvement). On ne modifie jamais `tokens.json` à la main.

```
python docs/02-design/outils/tokens.py
```

Le script régénère `tokens.json` et [`contrastes.md`](contrastes.md), et **sort en erreur si une paire n'atteint pas son seuil** : c'est le contrôle ENF-5.1, à brancher en CI en M1. Les tokens seront implémentés en M1 dans `core:designsystem` (un fichier Kotlin généré à partir de `tokens.json`, en-tête « GÉNÉRÉ »).

## 1. Trois niveaux

| Niveau | Exemple | Qui l'utilise |
|---|---|---|
| `ref` : valeurs brutes | `ref.palette.eauProfonde.primary.40 = #1B6C67`, `ref.palette.shared.money.35` | Le seul thème |
| `sys` : rôles | `sys.color.eauProfonde.light.primary`, `sys.domain.dark.money.color`, `sys.motion.spring.fastSpatial` | Composants et écrans |
| `comp` : composants | `comp.feedButton.height = 56` | Le composant concerné |

Les écrans n'utilisent que `sys` et `comp` (règle R4, outillée en M1 par detekt).

## 2. Couleurs

### 2.1 Génération

Rampes tonales en **OKLCH** : la teinte de la clé est conservée (avec une légère dérive, comme un pigment qui s'éclaircit), la clarté suit les tons Material (L* CIELAB converti par la luminance relative), la chroma vise 90-98 % de la limite du gamut sRGB, plafonnée en absolu et resserrée sur les tons clairs pour que les conteneurs ne deviennent pas fluo. Neutres **teintés d'eau** (chroma 0,012 et 0,022) : une crème d'eau en clair, une laque verte en sombre.

| Rampe | Clé | Rôle |
|---|---|---|
| `primary` | `#0E5A57` | Eau profonde |
| `secondary` | `#4F6B66` | Vert d'eau éteint |
| `tertiary` | `#B9482A` | Latérite |
| `error` | `#A8125E` | Framboise |
| `money` | `#C79A1E` | Or de palme |
| `success` | `#1F7A4A` | Vert de feuille |
| `neutral`, `neutralVariant` | `#1E3431` | Neutres teintés |

### 2.2 Rôles Material 3, clair et sombre

Mappage ton par ton (schéma à conteneurs de surface). Deux écarts assumés avec Material :
- `onXContainer` au **ton 10** en clair (Material récent : 30) : plus de contraste pour les cartes lues dehors, au soleil ;
- sombre « pensé pour la nuit » : fond au ton 6 teinté d'eau, texte au **ton 90** et non au blanc (le blanc pur éblouit dans le noir, pendant les repas de 20 h à 23 h).

| Rôle | Clair | Ton | Sombre | Ton |

|---|---|---|---|---|

| `primary` | `#1B6C67` | primary40 | `#89D7D6` | primary80 |

| `onPrimary` | `#FFFFFF` | primary100 | `#113834` | primary20 |

| `primaryContainer` | `#B4F0F0` | primary90 | `#16514C` | primary30 |

| `onPrimaryContainer` | `#09201D` | primary10 | `#B4F0F0` | primary90 |

| `secondary` | `#3C6860` | secondary40 | `#ACCFCA` | secondary80 |

| `onSecondary` | `#FFFFFF` | secondary100 | `#203531` | secondary20 |

| `secondaryContainer` | `#CCEAE5` | secondary90 | `#2E4E48` | secondary30 |

| `onSecondaryContainer` | `#121E1C` | secondary10 | `#CCEAE5` | secondary90 |

| `tertiary` | `#A13419` | tertiary40 | `#F8B49D` | tertiary80 |

| `onTertiary` | `#FFFFFF` | tertiary100 | `#57180D` | tertiary20 |

| `tertiaryContainer` | `#FADBD0` | tertiary90 | `#7C2412` | tertiary30 |

| `onTertiaryContainer` | `#340D07` | tertiary10 | `#FADBD0` | tertiary90 |

| `error` | `#9F295E` | error40 | `#F8AEC6` | error80 |

| `onError` | `#FFFFFF` | error100 | `#551330` | error20 |

| `errorContainer` | `#FAD8E2` | error90 | `#7C1947` | error30 |

| `onErrorContainer` | `#320B1B` | error10 | `#FAD8E2` | error90 |

| `surface` | `#F6FBFA` | neutral98 | `#0D1514` | neutral6 |

| `surfaceDim` | `#D2DDDB` | neutral87 | `#0D1514` | neutral6 |

| `surfaceBright` | `#F6FBFA` | neutral98 | `#333B3A` | neutral24 |

| `surfaceContainerLowest` | `#FFFFFF` | neutral100 | `#08100F` | neutral4 |

| `surfaceContainerLow` | `#EDF6F4` | neutral96 | `#151D1C` | neutral10 |

| `surfaceContainer` | `#E6F0EF` | neutral94 | `#192220` | neutral12 |

| `surfaceContainerHigh` | `#E0EBE9` | neutral92 | `#242C2B` | neutral17 |

| `surfaceContainerHighest` | `#DAE5E3` | neutral90 | `#2E3735` | neutral22 |

| `onSurface` | `#151D1C` | neutral10 | `#DAE5E3` | neutral90 |

| `onSurfaceVariant` | `#3A4B48` | neutralVariant30 | `#B8CBC8` | neutralVariant80 |

| `outline` | `#697C79` | neutralVariant50 | `#829592` | neutralVariant60 |

| `outlineVariant` | `#B8CBC8` | neutralVariant80 | `#3A4B48` | neutralVariant30 |

| `inverseSurface` | `#2A3231` | neutral20 | `#DAE5E3` | neutral90 |

| `inverseOnSurface` | `#EAF3F2` | neutral95 | `#2A3231` | neutral20 |

| `inversePrimary` | `#89D7D6` | primary80 | `#1B6C67` | primary40 |

| `scrim` | `#000000` | neutral0 | `#000000` | neutral0 |

| `shadow` | `#000000` | neutral0 | `#000000` | neutral0 |



| Token | Clair | Sombre |

|---|---|---|

| `money.color` | `#664F0A` | `#F4BD48` |

| `money.onColor` | `#FFFFFF` | `#3B2F08` |

| `money.container` | `#FCDEAB` | `#57440A` |

| `money.onContainer` | `#221B05` | `#FCDEAB` |

| `success.color` | `#1E6F44` | `#92DAAB` |

| `success.onColor` | `#FFFFFF` | `#123923` |

| `success.container` | `#B8F3CB` | `#195333` |

| `success.onContainer` | `#0A2113` | `#B8F3CB` |

| `attention.color` | `#A13419` | `#F8B49D` |

| `attention.onColor` | `#FFFFFF` | `#57180D` |

| `attention.container` | `#FADBD0` | `#7C2412` |

| `attention.onContainer` | `#340D07` | `#FADBD0` |

| `water.color` | `#208883` | `#208883` |

| `water.band` | `#89D7D6` | `#5ABEBC` |

| `water.deep` | `#16514C` | `#113834` |

`money.color` en clair est au **ton 35** (or bruni), pas 40 : au ton 40 l'or donne 6,2:1 sur la surface ; au ton 35 il atteint 7,5:1, ce qui permet de l'employer pour un montant secondaire. **Les grands montants s'écrivent en `onSurface`** (≥ 13:1) ; l'or marque l'argent (pastille, conteneur, soulignement, flèche de variation), il ne porte pas seul le chiffre critique.

`attention` **est** la latérite (pas de teinte propre, voir `identite.md` §2). `water.*` sert au jumeau vivant : `color` l'eau, `band` la fourchette, `deep` sa limite.

**Le décor** (`sys.scenery`, ADR-016) n'est pas du domaine : il suit la palette (§2.4). `header.*` colore l'en-tête d'eau (`top`, `bottom`, `content` pour ce qu'on y écrit, `fish`), `tank.*` les bacs dessinés (bord par matière, eau, silures) et `tankOnWater.*` les mêmes bacs posés sur l'en-tête. Les matières viennent de trois rampes communes : `tarp`, `concrete`, `earth`.

### 2.3 Contrastes vérifiés par calcul

**164 paires par palette, 0 échec**, en clair et en sombre (tableau complet : [`contrastes.md`](contrastes.md)). Ratio WCAG 2.x calculé sur les hexadécimaux livrés. Seuils :
- **7:1** pour `onSurface` sur toutes les surfaces (chiffres critiques), et pour le texte sur conteneur coloré (`onPrimaryContainer`…), sauf l'erreur (4,5:1) ;
- **4,5:1** pour le texte secondaire et le texte coloré ;
- **3:1** pour les bordures interactives (`outline`) et les objets graphiques (eau du jumeau), WCAG 1.4.11.

Les paires les plus justes :

| Mode | Seuil | Paire la plus faible | Ratio |
|---|---|---|---|
| clair | 3 | `outline` sur `surfaceContainerHighest` | 3,42 |
| clair | 4,5 | `success.color` sur `surfaceContainerHighest` | 4,78 |
| sombre | 3 | `outline` sur `surfaceContainerHighest` | 3,89 |
| sombre | 4,5 | `inversePrimary` sur `inverseSurface` | 4,81 |
| sombre | 7 | `onSecondaryContainer` sur `secondaryContainer` | 7,16 |

**Séparation des accents** (distance OKLab, détail dans `contrastes.md`) : latérite et framboise 0,099 en clair, 0,063 en sombre ; vert de succès et eau profonde 0,058 en clair. Ces paires restent proches : la règle ENF-5.6 (icône + mot) n'est pas négociable. **Point faible connu** : en clair, `tertiaryContainer` et `errorContainer` sont deux roses pâles à 0,028 l'un de l'autre ; un conteneur d'erreur porte donc toujours l'icône d'erreur et un titre explicite.

Non vérifié : le rendu sur écrans réels d'entrée de gamme (dalles TN, luminosité maximale en plein soleil) ; les ratios sont calculés en sRGB idéal.

Ces chiffres sont ceux d'Eau profonde. Chaque palette a son propre tableau dans `contrastes.md`, et le sommaire en tête de ce fichier donne, pour chacune, la paire la plus juste.

### 2.4 Cinq palettes, dont une dynamique

**Ce qui varie et ce qui ne varie jamais.** Une palette fixe quatre choses : `primary`, `secondary`, la teinte de `neutral` et `neutralVariant`, et la rampe `scenery`, l'eau de son décor. Tout le reste vient de **rampes communes**, identiques dans toutes les palettes :
- `tertiary` (latérite) et `error` (framboise) ;
- les rampes de domaine `money`, `success` et `water` (l'eau des mesures et des courbes, et celle de l'ouverture, qui est la marque), ce qui fixe `sys.domain` (`money`, `success`, `attention`, `water`) ;
- la typographie, les formes, les élévations et le mouvement, qui ne sont pas des couleurs.

Le générateur **vérifie** que `sys.domain` est identique dans toutes les palettes, et s'arrête sinon.

**L'eau du décor.** Elle occupe la tête de chaque écran : identique partout, elle cachait le changement de palette. Quatre rampes : `#0E5A57` (Eau profonde, inchangée), `#174BA3` (Lagune), `#4E2C84` (Basalte), `#74371F` (Argile). Celle d'Argile est une terre cuite, car sa primaire presque grise ferait une eau morte ; sa chroma reste sous celle de la latérite, pour ne pas ressembler à une alerte. L'eau des bacs dessinés prend la même rampe que l'en-tête ; une palette peut lui en donner une autre par la clé `tankWater` de `tokens.py`, sans toucher au code. C'est le cas d'Argile, dont les bacs gardent l'eau d'Eau profonde (choix du fondateur, décembre 2026). La Dynamique prend la rampe de sa primaire, donc la couleur du fond d'écran. Les tons sont les mêmes partout, donc les contrastes aussi. Deux contrôles bloquants (`contrastes.md`, « Différences entre eaux ») : ΔE_ok ≥ 0,075 entre deux eaux, et ≥ 0,05 entre une eau et l'alerte.

Écart avec l'esquisse du lot 1, qui laissait la Dynamique remplacer aussi `tertiary` : la latérite dit « à toi de jouer » (le bouton de saisie, le moment présent). Elle porte un sens, donc elle ne suit pas le fond d'écran.

| Palette | `ref.keys.<nom>.primary` | Secondaire | Neutres |
|---|---|---|---|
| `eauProfonde` (défaut) | `#0E5A57` | `#4F6B66` | `#1E3431`, chroma 0,012 / 0,022 |
| `lagune` | `#1F4F9A` | `#4A6290` | `#1A2540`, 0,034 / 0,048 |
| `basalte` | `#653A8A` | `#6A4E86` | `#2C2238`, 0,032 / 0,045 |
| `argile` | `#6B645C` | `#646464` | `#2E2B28`, 0,008 / 0,012 |

Les trois nouvelles palettes gardent de la chroma jusque dans les tons clairs (`taper` 0,3 au lieu de 1,2) et teintent fortement leurs neutres. Le résultat se voit en clair **et** en sombre. Le contrôle `DISTINCTION` de `tokens.py` l'exige pour chaque paire de palettes et chaque mode : ΔE_ok ≥ 0,075 sur `primary` et ≥ 0,015 sur `surfaceContainerHighest`. Le script échoue sinon (`contrastes.md`, « Différences entre palettes »).

**Structure de `tokens.json` (schéma v2).**

| Chemin | Contenu |
|---|---|
| `ref.palette.shared.<rampe>.<ton>` | Les rampes communes : `tertiary`, `error`, `money`, `success`, `water` |
| `ref.palette.<nom>.<rampe>.<ton>` | Les rampes de la palette : `primary`, `secondary`, `neutral`, `neutralVariant` |
| `sys.color.<nom>.light` et `sys.color.<nom>.dark` | Les rôles Material 3 de la palette |
| `sys.domain.light` et `sys.domain.dark` | Les tokens de domaine, une seule fois, puisqu'ils sont invariants |
| `sys.scenery.<nom>.light` et `sys.scenery.<nom>.dark` | Le décor de la palette : en-tête d'eau et bacs dessinés |
| `sys.roleMapping` | La table rôle → ton, commune à toutes les palettes |
| `sys.palettes` | Défaut, ordre d'affichage, nom et terrain de chaque palette, description de la Dynamique, liste des invariants |

Justification : un `sys` complet par palette (couleurs **et** domaine) aurait recopié cinq fois les mêmes tokens de domaine, et un écart entre deux copies serait passé inaperçu. Ici le domaine n'existe qu'une fois ; seul `sys.color` est indexé par palette. En M1, `core:designsystem` génère un `ColorScheme` et un `PiscaSceneryColors` par palette, et un seul `PiscaDomainColors`. L'écran ne lit que `MaterialTheme.colorScheme`, `PiscaTheme.scenery` et `PiscaTheme.domain` : aucun littéral (R4).

**Dynamique (Material You, Android 12 et plus).**
- **Mécanisme.** Pisca n'applique pas tel quel le schéma dynamique du système. Il lit la teinte et la chroma des rampes système (`system_accent1_*` pour `primary` et `secondary`, `system_neutral1_*` pour les neutres) et **régénère les tons avec le même générateur** (porté en Kotlin dans `core:designsystem` en M1), avec la même table de rôles.
- **Ce que cela garantit.** Le contraste WCAG ne dépend que de la luminance, donc du ton. Les contrastes de la Dynamique sont donc ceux des palettes statiques, quelle que soit la teinte du fond d'écran. Le script le prouve en balayant **24 teintes × 2 chromas** : 7 872 paires, 0 échec, avec une marge minimale de 7,06 pour un seuil de 7.
- **Ce qu'il ne garantit pas : la séparation.** Un fond d'écran vert rapproche la primaire du succès. C'est accepté parce que la couleur ne porte jamais seule l'information (icône + mot, ENF-5.6).
- **Repli.**
  - Android 11 et moins, desktop (Windows) et web : la pastille « Dynamique » est grisée, avec l'explication « les couleurs du fond d'écran existent sur Android 12 et plus ». La palette appliquée est la palette par défaut, Eau profonde.
  - Si la préférence enregistrée est « Dynamique » sur un appareil qui ne la permet pas, Eau profonde s'applique.
  - Le changement de fond d'écran est suivi en direct, puisque le système recrée l'activité.

**Préférence.**
- Le choix est enregistré **par appareil**, dans les préférences locales (DataStore, clé `couleurs`, valeur `eau-profonde`, `lagune`, `basalte`, `argile` ou `dynamic`). Il ne se synchronise pas : chaque téléphone de l'équipe garde le sien.
- Il s'applique **immédiatement, sans redémarrage** : le thème lit la préférence en `StateFlow`, et le changement de couleurs passe par un fondu de `defaultEffects`. Aucun écran n'est recréé.
- Il est indépendant du choix clair / sombre / système.

Dans les maquettes, le sélecteur de la barre de démonstration et l'écran **Paramètres → Couleurs** (les trois directions) jouent ce comportement. L'aperçu « Dynamique » y est **simulé** à partir d'un fond d'écran d'exemple (`#6E5A8A`).

## 3. Typographie

**Les rôles sont fixes ; les familles s'échangent.** L'échelle ci-dessous ne nomme pas de police : chaque rôle cite une des trois **faces**, `display` (titres), `text` (texte, libellés, saisie) ou `num` (tous les chiffres). L'accord typographique choisi dans Apparence (`sys.typePairings`, `identite.md` §6.1) dit quelle famille occupe chaque face. Les tailles, les graisses, les interlignes et l'espacement des lettres ne changent pas d'un accord à l'autre, et la taille du texte (`sys.textScale`) les multiplie tous.

| Accord | `display` | `text` | `num` (toujours `tnum`) |
|---|---|---|---|
| **Pisca** (défaut) | Sora | Figtree | Sora |
| Lisible | Atkinson Hyperlegible Next | Atkinson Hyperlegible Next | Atkinson Hyperlegible Next |
| Net | Manrope | Inter | Inter |
| Chaleureux | Fraunces | Figtree | Figtree (Fraunces n'a pas de `tnum`) |

Compose : un `Typography` est construit par accord à partir des mêmes `TextStyle`, en remplaçant seulement les `FontFamily`. Un accord dont la face `num` n'a pas de chiffres tabulaires est refusé par un test, qui lit la table GSUB du fichier embarqué.

Les tableaux qui suivent nomment les familles de l'accord par défaut, Pisca : **Sora** pour les titres et tous les chiffres, **Figtree** pour le texte. Les deux sont sous SIL OFL 1.1 et ont des chiffres tabulaires (`tnum`), vérifiés dans les fichiers (`identite.md` §6).

| Style | Famille | Graisse | Taille / interligne (sp) |
|---|---|---|---|
| `displayLarge` / `Medium` / `Small` | Sora | 600 | 57/64, 45/52, 36/44 |
| `headlineLarge` / `Medium` / `Small` | Sora | 600 | 32/40, 28/36, 24/32 |
| `titleLarge` | Sora | 600 | 22/28 |
| `titleMedium` / `Small` | Figtree | 600 | 16/24, 14/20 |
| `bodyLarge` / `Medium` / `Small` | Figtree | 400 | 16/24, 14/20, 12/16 |
| `labelLarge` / `Medium` / `Small` | Figtree | 600 | 14/20, 12/16, 11/16 |

**Échelle numérique**, nommée par importance, **toujours en `tnum`** :

| Style | Famille | Graisse | Taille / interligne | Usage |
|---|---|---|---|---|
| `moneyHero` | Sora | 700 | 48/56 | Le chiffre de l'écran (valeur du lot, solde) |
| `moneyLarge` | Sora | 600 | 32/40 | Montant d'une carte |
| `moneyMedium` | Sora | 600 | 22/28 | Ligne de total |
| `moneySmall` | Figtree | 600 | 16/24 | Montant en liste |
| `figureRange` | Figtree | 500 | 14/20 | Fourchette « 230 – 241 » |
| `clock` | Sora | 600 | 14/20 | Heures du ruban et des tâches |

Le symbole « F » ou « FCFA » est posé par le formateur de la locale (ENF-6.3), jamais concaténé, après une espace sécable : c'est le seul endroit où un montant passe à la ligne. À 200 % de taille de police (ENF-5.4), un montant passe sur deux lignes plutôt que de rétrécir ; le nombre lui-même ne se coupe jamais (composants.md §1).

## 4. Espacements et mise en page

Base 4 dp : `0, 4, 8, 12, 16, 20, 24, 32, 40, 48, 64` (`sys.spacing.0` à `16`).

| Classe de largeur | Seuil | Marge | Navigation |
|---|---|---|---|
| Compacte | 0 | 16 | Barre d'outils flottante (direction retenue, voir `directions/`) |
| Moyenne | 600 | 24 | Rail |
| Étendue | 840 | 24 | Rail large dépliable |
| Large / très large | 1200 / 1600 | 32 | Rail large + volet de support |

Cibles tactiles : **48 dp** minimum, **56 dp** pour Nourri, Mort et l'appétit (ENF-5.2). Prose plafonnée à 640 dp ; les formulaires et les listes ne sont **jamais** plafonnés : ils passent en deux colonnes ou en grille.

## 5. Formes (Material 3 Expressive)

Échelle lue dans androidx (`ShapeTokens.kt`, branche principale, 2026-12-09) :

| Token | dp | Usage chez Pisca |
|---|---|---|
| `extraSmall` | 4 | Pastilles de statut |
| `small` | 8 | Champs |
| `medium` | 12 | Bouton Nourri **pressé** |
| `large` | 16 | Lignes de tâche |
| `largeIncreased` | 20 | Volets |
| `extraLarge` | 28 | Cartes (conseiller, jumeau), menu de saisie, Nourri **fait** |
| `extraLargeIncreased` | 32 | Feuilles du bas |
| `extraExtraLarge` | 48 | Bouton de saisie déployé |
| `full` | pilule | Boutons, barre d'outils flottante, jauge |

Le changement de forme **porte un sens** : un bouton pilule qui devient carré arrondi quand on appuie, puis carte quand c'est fait. Les formes expressives (`MaterialShapes` : cookie, soft burst…) servent uniquement aux confirmations (« Nourri ✓ ») et aux états vides.

## 6. Élévation

Niveaux Material : 0, 1, 3, 6, 8, 12 dp. La profondeur se dit par la **teinte de surface** (`surfaceContainer*`). Ombre douce **en clair uniquement** (en sombre, une ombre grise salit la laque). La barre d'outils flottante et le bouton de saisie sont au niveau 3 ; rien ne dépasse le niveau 3 hors des dialogues.

**Traits partagés** (`sys.stroke`, `PiscaStroke`, `--stroke-*` en CSS). Une épaisseur que plusieurs composants partagent est un jeton système, pas le jeton d'un composant : `accent` (4 dp) est la barre de niveau d'une carte du conseiller et d'une tâche ; `emphasis` (3 dp) est le repère de la jauge de coût, le contour d'un bouton Nourrir en retard, le trait d'une fourchette et celui d'une coche. Un jeton `comp` ne sert qu'au composant qui le nomme.

## 7. Mouvement

Schéma **expressif** de Material 3. Paramètres de ressort lus dans androidx (`ExpressiveMotionTokens.kt`, `StandardMotionTokens.kt`, branche principale, 2026-12-09). On stocke les paramètres, pas un `SpringSpec` figé :

| Token | Amortissement | Raideur | Usage |
|---|---|---|---|
| `fastSpatial` | 0,6 | 800 | Bouton Nourri qui change de forme, menu de saisie qui se déploie |
| `defaultSpatial` | 0,8 | 380 | Cartes qui entrent, barre d'outils qui se rétracte |
| `slowSpatial` | 0,8 | 200 | Niveau d'eau du jumeau, fourchette qui se resserre |
| `fastEffects` | 1,0 | 3800 | Couleur d'un état pressé |
| `defaultEffects` | 1,0 | 1600 | Fondus, chiffre qui change |
| `slowEffects` | 1,0 | 800 | Caustiques et halo de l'écran d'ouverture, couleur de l'eau du jumeau |

**Réduction des animations** (réglage système) : les ressorts spatiaux passent au schéma standard sans rebond (0,9), les animations décoratives sont coupées, les fondus restent. Le même interrupteur `animationsEnabled` sert aux tests d'image (une animation infinie fige une capture).

À vérifier au spike M1 : que ces valeurs sont celles de **Material3 1.5.0** sous Compose Multiplatform 1.13 (lues ici sur la branche principale d'androidx, pas sur l'étiquette de version).

### Chorégraphie, haptique, écran d'ouverture

Trois groupes complètent `sys.motion` depuis le lot 1b. Ils sont fixés dans `outils/base.json`, puis exportés dans `tokens.css` (`--ch-*`, `--ease-std-*`, `--dur-std-*`) et dans `directions/commun/motion.js` (`window.PISCA_MOTION`) :
- `choreography` : cascades, plafonds des célébrations et des comptages, délai des squelettes, boucles d'ambiance, échelle à l'appui et au retour. Voir `mouvement.md` §3 ;
- `haptics` : les quatre retours haptiques et leurs constantes Android. Voir `mouvement.md` §5 ;
- `splash` : plafonds, relais et dimensions de l'écran d'ouverture. Voir `identite.md` §5.2 et l'ADR-004.

`sys.brand` (`mark`, `onMark`, `gold`, `deepWater`, `water`, `foam`) nomme les couleurs de marque de l'écran d'ouverture. Ce sont des tons des rampes partagées : ils ne dépendent donc ni de la palette ni du thème (`--brand-*` en CSS). L'échelle typographique est aussi exportée en CSS (`--ts-<rôle>` et `--ts-<rôle>-tracking`). Chaque rôle cite `--font-display` ou `--font-text` et se multiplie par `--text-scale` : un attribut `data-police` sur un conteneur change l'accord typographique (`sys.typePairings`, `identite.md` §6.1), et `--text-scale` la taille du texte (`sys.textScale`, §6.2). Les chiffres utilisent `--font-num`, qui a toujours des chiffres tabulaires.

### Catalogue des animations

Le catalogue (M1 à M22), avec le déclencheur, la chorégraphie, les tokens et la version réduite de chaque animation, est dans [`mouvement.md`](mouvement.md) §4. **Une animation hors de ce catalogue n'a rien à faire dans l'app.**

## 8. Tokens de composants

Dans `tokens.json` → `comp` : `feedButton` (56 dp, pilule, pressé `medium`, fait `extraLarge`), `quickEntry` (bouton 80 dp, entrées 56 dp), `advisorCard`, `taskRow` (72 dp), `costGauge` (12 dp), `figureRange` (bande à 28 % d'opacité), `floatingBar` (cases de 56 dp au moins, à 16 dp des bords, 480 dp de large au plus, fond opaque à 96 %, filet à 14 %), `dayRibbon` (108 dp, deux couloirs pour les événements à moins de 70 min), `tankTwin` (bord de 10 dp, référence de 150 × 100 cm), `waterHeader`, `dayDrop`, `paletteSwatch` (52 dp, anneau de 3 dp, carré arrondi `large` une fois choisie), `waterChoice` (96 dp au moins, deux par ligne, anneau de 3 dp à 3 dp de l'eau), `growthChart` (240 dp de haut, pesées en points de 8 dp, pesée à vérifier en anneau de 12 dp, bande de fourchette à 45 % d'opacité). Détail dans [`composants.md`](composants.md).
