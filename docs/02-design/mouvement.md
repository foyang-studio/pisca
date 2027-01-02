# Charte du mouvement

Exigences : US-06 (CA-06.1, CA-06.2), ENF-3.2 (retour de « Nourri » en 100 ms au plus), ENF-3.6 (mesure). Tokens : `sys.motion` dans `tokens.json`, générés par `outils/tokens.py` (voir `tokens.md` §7). Démonstration jouable : [`mouvement.html`](mouvement.html), avec un interrupteur « Réduire les animations ». L'écran d'ouverture a sa propre spécification : `identite.md` §5.

Le fondateur veut une app « qui regorge d'animations, où tout est comme magique ». La charte prend la demande au mot, avec une condition : **chaque mouvement dit quelque chose**. Une app vivante n'est pas une app qui bouge tout le temps. C'est une app où rien n'apparaît, ne change ni ne se confirme sans que l'œil comprenne ce qui s'est passé.

## 1. Principes

1. **Le mouvement dit l'une de trois choses.** D'où vient un élément (continuité spatiale), ce qui a changé (un chiffre, un état), ou ce qui est confirmé (une saisie est enregistrée). Une animation qui ne dit rien de tout cela n'entre pas dans l'app.
2. **Le geste d'abord.** Le retour visuel d'un toucher part dans l'image qui suit, en moins de 100 ms (ENF-3.2). Aucune animation ne retient une saisie : l'écriture part au toucher, l'animation l'accompagne.
3. **Interruptible.** Tout mouvement est un ressort, jamais une durée figée. Un nouveau geste reprend le ressort là où il en est, à sa vitesse du moment. Rien ne se termine avant de laisser la main.
4. **Physique cohérente.** Les ressorts spatiaux (`*Spatial`) déplacent et redimensionnent, et peuvent rebondir. Les ressorts d'effets (`*Effects`) changent l'opacité et la couleur, sans rebond. On ne mélange pas les deux sur une même propriété.
5. **Sobre au pluriel.** Une cascade s'arrête à `staggerMaxItems` éléments, et les suivants arrivent ensemble. Une célébration dure au plus `celebrationMaxMs`. Une animation d'ambiance tourne `ambientLoops` fois, puis s'arrête : la batterie de l'éleveuse compte plus que notre plaisir.
6. **Rien de caché derrière le mouvement.** Toute information portée par une animation est aussi lisible à l'arrêt, et annoncée à TalkBack (ENF-5).

## 2. Réduction des animations

Le réglage système « Supprimer les animations » (ou une échelle d'animation à 0) et l'interrupteur de l'app produisent le même effet :
- les ressorts spatiaux passent au schéma **standard sans rebond** (`standardSpring`, amortissement 0,9) quand le déplacement porte du sens, par exemple une fiche qui s'ouvre depuis sa carte. Sinon, l'élément apparaît en place ;
- les fondus restent : ils ne déplacent rien ;
- les animations d'ambiance et de célébration sont **coupées** et remplacées par leur état final ;
- les retours haptiques restent, car ils ne sont pas visuels.

Chaque entrée du catalogue (§4) donne sa version réduite.

## 3. Tokens

| Groupe | Tokens | Rôle |
|---|---|---|
| `sys.motion.spring` | `fastSpatial`, `defaultSpatial`, `slowSpatial`, `fastEffects`, `defaultEffects`, `slowEffects` | ressorts expressifs M3 (`tokens.md` §7) |
| `sys.motion.standardSpring` | `fastSpatial`, `defaultSpatial`, `slowSpatial` | ressorts sans rebond, pour la version réduite |
| `sys.motion.choreography` | `staggerMs` 30 · `staggerMaxItems` 6 · `riseDp` 16 · `countMaxMs` 600 · `celebrationMaxMs` 900 · `skeletonDelayMs` 300 · `shimmerMs` 1 400 · `ambientLoops` 2 · `ambientLoopMs` 4 000 · `pressScale` 0,96 · `backScaleMin` 0,9 | chorégraphie commune |
| `sys.motion.haptics` | `confirm` CONFIRM · `reject` REJECT · `tick` SEGMENT_FREQUENT_TICK · `longPress` LONG_PRESS | retours haptiques (§5) |
| `sys.motion.splash` | voir `identite.md` §5.2 | écran d'ouverture |

En CSS (maquettes) : `--ease-*` et `--dur-*` pour les ressorts, `--ease-std-*` et `--dur-std-*` pour les ressorts standard, `--ch-*` pour la chorégraphie. En JS : `window.PISCA_MOTION` (`directions/commun/motion.js`).

## 4. Catalogue

Les numéros M1 à M6 reprennent ceux de `tokens.md` §7, qui renvoie désormais ici. **Une animation hors de ce catalogue n'a rien à faire dans l'app.** Pour en ajouter une, on l'écrit d'abord ici.

### 4.1 Navigation

| # | Déclencheur | Ce qu'il dit | Chorégraphie | Tokens | Version réduite |
|---|---|---|---|---|---|
| M7 | Carte de bac → fiche du bac | d'où vient la fiche | Élément partagé : la carte **devient** la fiche (`SharedTransitionLayout`, `sharedBounds`). Le nom du bac et le jumeau gardent leur identité et glissent à leur place. Le reste de la fiche entre en fondu, puis monte de `riseDp`, en cascade | `defaultSpatial` (contenant), `defaultEffects` (contenu), `staggerMs` | fondu enchaîné sur place, sans déplacement |
| M8 | Vente → reçu | ce qui a été vendu devient la preuve | Le montant de la ligne de vente **vole** jusqu'au total du reçu. Le reçu sort du haut comme d'une imprimante, les lignes en cascade | `defaultSpatial`, `staggerMs` | le reçu apparaît en fondu |
| M9 | Geste « retour » (retour prédictif, Android 14+) | où l'on retourne | Pendant le geste, l'écran suit le doigt : échelle de 1 à `backScaleMin`, coins arrondis, et l'écran précédent se devine dessous. Au lâcher, `defaultSpatial` termine. À l'annulation, le même ressort ramène l'écran | `backScaleMin`, `defaultSpatial` | sans échelle : l'écran glisse avec le doigt, puis `standardSpring` |
| M5 | Défilement d'une liste | rien ne disparaît pour de bon | La barre d'outils flottante se rétracte en pastille, et revient au moindre retour vers le haut | `defaultSpatial` | la barre disparaît et revient en fondu |
| M10 | Changement d'onglet (rail, barre) | où l'on est | L'indicateur actif glisse d'une destination à l'autre. Le contenu passe en fondu, sans glisser de côté : des onglets ne sont pas une pile | `fastSpatial` (indicateur), `defaultEffects` | indicateur sans rebond |

### 4.2 Saisies du quotidien (micro-interactions)

Toutes respectent ENF-3.2 : l'image qui suit le toucher montre déjà l'état pressé (`pressScale`, `fastEffects`).

| # | Saisie | Ce qu'il dit | Chorégraphie | Haptique | Version réduite |
|---|---|---|---|---|---|
| M1 | **Nourri** | c'est enregistré, et voici ce que ça coûte | Pilule → carré arrondi pressé → carte « Nourri ✓ 12 h 04 » avec le coût du repas (`fastSpatial`). La tâche du ruban se coche, et l'heure du prochain repas apparaît | `confirm` | changement de forme instantané, coche en fondu |
| M11 | **Mort** | l'effectif et la valeur du lot ont baissé | La pastille « −2 » quitte le bouton et rejoint l'effectif du bac, qui **roule** (M13). La valeur du lot glisse (« −2 900 F ») puis se pose (M2) | `confirm` | chiffres remplacés en fondu |
| M12 | **Vente** | l'argent est entré | Le montant **roule** jusqu'à sa valeur dans la couleur argent. Une goutte d'or tombe dans « Encaissé aujourd'hui », qui roule à son tour. Si le lot est soldé, voir M16 | `confirm` | chiffres en fondu, pas de goutte |
| M14 | **Dépense** | la jauge de coût a bougé | Le montant descend dans la jauge de coût (`CostGauge`), qui se remplit (`slowSpatial`). Au-delà du seuil, la jauge passe en couleur d'attention, en fondu | `confirm` | jauge à sa valeur, sans course |
| M3 | **Pesée** | l'estimation est plus sûre | La bande de fourchette du jumeau **se resserre** autour du nouveau poids moyen (`slowSpatial`). Le chiffre central roule | `confirm` | bande à sa nouvelle largeur |
| M15 | **Eau** (oxygène, température, pH) | l'état de l'eau | La bande d'eau du jumeau prend la couleur de l'état, en fondu (`slowEffects`). Une onde part de la valeur saisie. Hors seuil : une seule pulsation de la couleur d'attention, jamais une alarme qui clignote | `confirm` ; `reject` si hors seuil | couleur en fondu, sans onde |
| M4 | Bouton de saisie | les six saisies sont là | Le bouton s'étire en menu, et les entrées arrivent en cascade | `fastSpatial`, `staggerMs` | menu en fondu |
| — | Saisie refusée (champ invalide) | ce qui ne va pas | Le champ fautif oscille une fois à l'horizontale (`fastSpatial`), avec le message d'erreur en fondu. Le bouton reste désactivé, sans animation | `reject` | message seul |
| — | Annuler (message éphémère) | on revient en arrière | L'animation de la saisie est jouée **à l'envers** : les chiffres reviennent en roulant, la coche s'efface | `tick` | chiffres en fondu |

### 4.3 Chiffres, attentes, célébrations

| # | Cas | Chorégraphie | Tokens | Version réduite |
|---|---|---|---|---|
| M13 | **Chiffre qui change** (argent, effectif, poids) | Chaque chiffre **roule** verticalement : vers le haut à la hausse, vers le bas à la baisse. Seuls les chiffres qui changent bougent. Les chiffres sont tabulaires, donc la largeur ne bouge pas. Un écart de plus de deux ordres de grandeur se fait en fondu enchaîné : on ne fait pas défiler mille chiffres | `defaultEffects`, plafond `countMaxMs` | fondu enchaîné |
| M2 | Valeur du lot qui bouge | La différence (« −1 450 F ») glisse du chiffre, puis s'efface. La valeur roule (M13) | `defaultEffects` | différence affichée 2 s, sans glissement |
| M17 | **Chargement** | Rien pendant `skeletonDelayMs` : une donnée locale arrive presque toujours avant, et un squelette qui clignote 100 ms est pire que rien. Au-delà, des squelettes à la forme du contenu, avec un reflet lent (`shimmerMs`). Le contenu remplace le squelette en fondu, puis monte en cascade | `skeletonDelayMs`, `shimmerMs`, `staggerMs` | squelettes sans reflet |
| M18 | **État vide vivant** | Une illustration d'eau calme : la ligne d'eau ondule, un poisson traverse. L'animation tourne `ambientLoops` fois (`ambientLoopMs` chacune), puis se fige. Le texte et l'action (« Ajouter un premier bac ») ne bougent pas | `ambientLoops`, `ambientLoopMs` | illustration figée |
| M16 | **Célébration sobre** : lot vendu, dette soldée | Lot vendu : la carte du lot reçoit un tampon « Vendu ». Une couronne de gouttes d'or s'élève de la carte et retombe, une seule fois. Dette soldée : la barre de la dette se remplit, prend la couleur de réussite, et une coche se dessine. Jamais de confettis plein écran, de son ou de blocage : on peut continuer de saisir pendant la célébration | `fastSpatial`, `celebrationMaxMs` | tampon et coche, sans gouttes ni course |

### 4.4 Le jumeau du bac vivant

| # | Cas | Chorégraphie | Tokens | Version réduite |
|---|---|---|---|---|
| M19 | L'eau au repos (bacs dessinés, en-tête d'eau) | Deux silures vont et viennent, des reflets glissent sur la surface, la vague de l'en-tête avance. Leur nombre est un décor constant (ADR-016). Un bac sans lot n'en a pas : des bulles y montent, et les silures viennent en fondu avec le lot. Dans la liste des bacs, une seule vue bouge à la fois. Tout s'arrête après `ambientLoops` boucles, sur l'image de départ, et reprend au retour sur l'écran ou dans l'app | `sys.motion.vivier`, `ambientLoops`, `ambientLoopMs` | même image, immobile |
| M20 | Le jumeau change (pesée, mort, eau) | Le niveau, la bande de fourchette et la couleur de l'eau suivent les saisies (M3, M11, M15). Le nombre de silures d'un lot ne change pas : il ne dit rien de l'effectif (ADR-016) | `slowSpatial`, `slowEffects` | valeurs en place |

Hors écran ou application en arrière-plan, le jumeau ne dessine rien.

### 4.5 Changement de palette (US-01a)

| # | Cas | Chorégraphie | Tokens | Version réduite |
|---|---|---|---|---|
| M21 | Choix d'une pastille | La nouvelle palette **se répand en cercle** depuis la pastille touchée et couvre l'écran (Compose : capture de l'écran avant, révélation circulaire de l'écran après ; maquettes : View Transitions). Les couleurs de domaine ne bougent pas, puisqu'elles ne changent pas (CA-01a.2) | `defaultSpatial` | bascule instantanée |
| M22 | Thème clair / sombre | Même révélation circulaire, depuis l'interrupteur | `defaultSpatial` | bascule instantanée |

## 5. Retours haptiques

| Token | Android (`HapticFeedbackConstants`) | Quand |
|---|---|---|
| `confirm` | `CONFIRM` (API 30+), sinon `VIRTUAL_KEY` | une saisie est **enregistrée** : une seule fois, au moment de l'écriture |
| `reject` | `REJECT` (API 30+), sinon `LONG_PRESS` | une saisie est refusée, ou une mesure d'eau est hors seuil |
| `tick` | `SEGMENT_FREQUENT_TICK` (API 34+), sinon `CLOCK_TICK` | un pas de curseur ou de bouton segmenté, Annuler |
| `longPress` | `LONG_PRESS` | un appui long qui ouvre une action |

Règles : au plus un retour haptique par geste confirmé, et aucun pour la simple navigation. Tous respectent le réglage système des vibrations (`View.performHapticFeedback`, sans forcer). Sur ordinateur et sur le Web, il n'y a pas de retour haptique ; le retour visuel suffit.

## 6. Mesure : parcours Macrobenchmark (ENF-3.6)

À reprendre dans `tests.md` en phase 3. Chaque parcours tourne en mode compilé (Baseline Profile installé) et en mode sans profil, sur l'appareil de référence, avec `FrameTimingMetric`. **Critère : P90 de `frameOverrunMs` ≤ 0, et P99 ≤ 1 image**. Les seuils exacts seront fixés quand l'appareil de référence sera désigné (ENF-3).

| # | Parcours | Métriques | Couvre |
|---|---|---|---|
| P1 | Ouverture froide → Aujourd'hui utilisable : version longue (`pm clear` puis données de démonstration chargées), courte, statique (échelle d'animation à 0) | `StartupTimingMetric` (ENF-3.1 ; l’ouverture dure 3 200 ms ou 2 000 ms depuis le relais, `identite.md` §5.2), `FrameTimingMetric` | splash (§5 de l'identité) |
| P2 | Ouverture depuis la notification « Nourri » | `StartupTimingMetric` | splash sauté |
| P3 | Aujourd'hui → fiche du bac → retour | `FrameTimingMetric` | M7, M9 |
| P4 | « Nourri » sur le premier bac, puis Annuler | `FrameTimingMetric`, plus une trace : retour visuel ≤ 100 ms après le toucher (ENF-3.2) | M1, M13 |
| P5 | Bouton de saisie → Mort → 2 → Enregistrer | `FrameTimingMetric` | M4, M11, M2 |
| P6 | Vente → reçu | `FrameTimingMetric` | M8, M12, M16 |
| P7 | Défilement rapide de l'historique, 10 000 événements (ENF-3.3) | `FrameTimingMetric` | M5, M17 |
| P8 | Écran Bacs, jumeaux au repos pendant 10 s | `FrameTimingMetric` | M19 (et l'arrêt après `ambientLoops`) |
| P9 | Changement de palette, puis de thème | `FrameTimingMetric` | M21, M22 |

## 7. Non vérifié à ce stade

- Les maquettes sont du HTML et du CSS (`linear()` pour les ressorts, View Transitions). Elles ont été ouvertes dans Chromium seulement.
- `SharedTransitionLayout` et la gestion du retour prédictif (`PredictiveBackHandler`) sous **Compose Multiplatform 1.13** : disponibilité sur ordinateur et sur le Web à vérifier au spike M1.
- La révélation circulaire du changement de palette en Compose demande une capture de l'écran avant le changement, et son coût n'est pas mesuré.
- Les constantes haptiques et leurs replis n'ont été éprouvés sur aucun téléphone.
