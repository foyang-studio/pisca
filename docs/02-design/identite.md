# Identité de Pisca

Phase 2, lot 1. Sources : `docs/00-origine/05-conception-produit.md` §10, `docs/01-spec/innovations.md`, skill `foyang-android` (02-identite).
Pièces jointes : [`identite/planche-icones.html`](identite/planche-icones.html) (épreuve des icônes), [`identite/logotype-splash.html`](identite/logotype-splash.html) (lockup ; son splash sobre est remplacé par le §5), [`identite/splash.html`](identite/splash.html) (écran d'ouverture : trois concepts jouables), [`identite/icones/`](identite/icones/) (SVG).
Pour les ouvrir : `python -m http.server 8791 --directory docs/02-design`, puis `http://localhost:8791/identite/planche-icones.html` (la planche charge les SVG par `fetch`, qui ne fonctionne pas en `file://`).

## 1. Le nom : Pisca

Du latin *piscis*. Deux syllabes, sans accent, se dit pareil en français, en anglais et en portugais, et se transmet de vive voix (« Pisca, P-I-S-C-A »).

**Ce qu'il veut dire ailleurs.** En portugais, *pisca* est une forme du verbe *piscar* (cligner, clignoter) ; *pisca-pisca* désigne les guirlandes lumineuses et le clignotant. Rien de fâcheux, et c'est sans effet au Cameroun, mais à savoir pour le Mozambique ou l'Angola.

**C'est une marque verbale assez faible** (racine descriptive) : la protection repose sur le lockup dessiné, monogramme compris (§3).

### Disponibilité vérifiée le 2026-12-09

| Canal | Résultat | Méthode |
|---|---|---|
| Google Play | **Aucune app de gestion piscicole nommée Pisca.** Une homonyme existe : « Pisca Pisca: Desafio de Natal » (jeu, éditeur FDantas). Les autres résultats sont des lampes torches « pisca-pisca » | Recherche `pisca` sur play.google.com, magasin Cameroun, en français |
| `pisca.com` | Pris (enregistré en 2003, expire en 2027-02) | RDAP rdap.org |
| `pisca.app` | Pris (enregistré le 2025-12-14, **expire le 2026-12-14**) : à surveiller, il peut se libérer dans les semaines qui suivent l'expiration | RDAP |
| `pisca.cm` | Aucun enregistrement trouvé par RDAP | RDAP (le registre .cm n'est pas garanti complet en RDAP : **à confirmer auprès d'un bureau d'enregistrement .cm**) |
| `pisca.farm`, `pisca.fish` | Aucun enregistrement (« Object not found ») | RDAP du registre |
| `piscaapp.com`, `getpisca.com` | Aucun enregistrement (404 RDAP Verisign) | RDAP Verisign |
| `pisca.io`, `pisca.co`, `pisca.africa` | **Non vérifié** : pas de service RDAP joignable pour ces extensions | — |
| Marque à l'OAPI (classes 9 et 42) | **Non vérifié.** La base mondiale des marques de l'OMPI demande une vérification anti-robot que je n'ai pas à franchir, et l'OAPI n'a pas de recherche publique gratuite fiable. Il faut une **recherche d'antériorité** faite par le fondateur ou un conseil en propriété industrielle | — |

**Recommandation** : réserver `pisca.cm` et `piscaapp.com` (coût faible) dès la décision ; lancer la recherche OAPI avant tout dépôt. Les noms de repli du §10 (Nasse, Clario) n'ont pas été vérifiés.

## 2. La palette « eau profonde, latérite, or de palme »

Ancrage : les bacs hors-sol d'Audrey. L'eau sombre et verte, la latérite rouge des routes et des murs, l'huile de palme des marchés. Toutes les couleurs sont **générées en OKLCH** par [`outils/tokens.py`](outils/tokens.py) ; le détail des rôles est dans [`tokens.md`](tokens.md).

| Rôle | Couleur clé | Clair | Sombre | Ce qu'elle porte |
|---|---|---|---|---|
| Eau profonde (primaire) | `#0E5A57` | `#1B6C67` | `#89D7D6` | La marque, la navigation, l'eau du jumeau |
| Latérite (tertiaire) | `#B9482A` | `#A13419` | `#F8B49D` | **Ce qui demande ton geste maintenant** : l'heure présente du ruban, les tâches dues, l'attention |
| Or de palme (domaine `money`) | `#C79A1E` | `#664F0A` (texte), `#FCDEAB` (conteneur) | `#F4BD48` | L'argent : soldes, marges, le point du *i* |
| Framboise (erreur) | `#A8125E` | `#9F295E` | `#F8AEC6` | Pertes, mortalité anormale, erreurs |
| Neutres teintés d'eau | `#1E3431` | surface `#F6FBFA` | surface `#0D1514` | Fonds : une crème d'eau en clair, une laque verte en sombre |

Deux décisions mesurées, pas de goût :
- **L'erreur n'est pas rouge pur.** Un rouge `#B3203F` tombait à ΔE_ok 0,05 de la latérite en clair, 0,03 en sombre : les deux se confondaient. Tirée vers la framboise, la distance double (0,10 et 0,06).
- **Il n'y a pas d'ambre « attention ».** Une quatrième teinte chaude se perdait entre latérite et or (ΔE_ok 0,03 en sombre). « Attention » prend la latérite, ce qui donne une règle simple : **latérite = à toi de jouer**.

### 2.1 Cinq palettes au choix (demande du fondateur, 2026-12-10)

L'utilisatrice choisit ses couleurs dans **Paramètres → Couleurs**. Une palette ne change que l'**habit** de l'app : la primaire, la secondaire et la teinte des neutres. Le **sens** ne bouge jamais :
- la latérite (tertiaire : la saisie, le « maintenant ») et la framboise (erreur) ;
- les tokens de domaine `money`, `success`, `attention` et `water` ;
- la typographie, les formes et le mouvement.

Un « payé » reste vert, une perte reste framboise et l'eau des mesures garde sa couleur, quelle que soit la palette. L'eau du décor, elle, suit la palette (`tokens.md` §2.4).

| Palette | Terrain | Clé | Primaire claire | Primaire sombre | Écart minimal avec une teinte de sens (ΔE_ok) |
|---|---|---|---|---|---|
| **Eau profonde** (par défaut) | L'eau sombre et verte des bacs hors-sol | `#0E5A57` | `#1B6C67` | `#89D7D6` | 0,058 (succès, déjà le cas au lot 1) |
| **Lagune** | Le bleu profond des lagunes de la côte, de Kribi à Ebodjé | `#1F4F9A` | `#195AB6` | `#ABC7FA` | 0,126 |
| **Basalte** | La roche volcanique du mont Cameroun, violette au couchant | `#653A8A` | `#7342A0` | `#DAB4FA` | 0,082 |
| **Argile** | La terre grise des potières : presque sans couleur, pour qui veut la sobriété | `#6B645C` | `#635D57` | `#CAC6C0` | 0,079 |
| **Dynamique** | Les couleurs du fond d'écran (Android 12 et plus) | celle du système | — | — | variable (voir `tokens.md` §2.4) |

**De vraies différences, en clair comme en sombre** (exigence du fondateur, 2026-12-10). Une palette qui ne changerait que la teinte de la primaire se confondrait avec sa voisine. Chaque palette a donc quatre leviers :
- **une teinte de primaire écartée** des autres : eau 190°, outremer 259°, violet 307°, et un graphite presque neutre ;
- **de la chroma jusque dans les tons clairs**, pour que les conteneurs et la primaire sombre gardent leur couleur ;
- **des neutres franchement teintés**, pour que les fonds et les cartes changent aussi : crème d'eau / noir-vert, bleu glacier / marine, lilas / aubergine, blanc cassé / noir tiède ;
- **une secondaire de la même famille**, qui colore l'indicateur de navigation et les puces.

Le générateur vérifie, pour **chaque paire de palettes et chaque mode**, un écart d'au moins 0,075 sur la primaire et de 0,015 sur `surfaceContainerHighest` (ΔE_ok). S'il n'est pas tenu, le script échoue. On a vérifié qu'il échoue bien en relevant le seuil. La matrice complète est dans `contrastes.md`, section « Différences entre palettes ».

Abandonnés en cours de route, après mesure :
- « Brume », une ardoise bleutée, trop proche de Lagune en sombre (0,062) ;
- une secondaire « sable » pour Lagune, à 0,031 du conteneur de l'argent et à 0,027 de celui de l'attention ;
- une Argile brun-gris, qui se lisait comme la latérite.

**Pourquoi pas forêt, latérite, cacao ou or de palme ?** Ces terrains étaient les candidats naturels. Mesurés à la primaire (ton 40, clair), ils tombent sur une teinte qui porte déjà un sens :

| Candidate | Collision mesurée (ΔE_ok, clair / sombre) |
|---|---|
| forêt `#3E6B2F` | succès 0,04 / 0,02 |
| mousse `#55693A` | succès 0,05 / 0,04 |
| savane `#7A7A2A` | argent 0,03 / 0,08 |
| cacao `#6B4A33` | latérite 0,06 / 0,03 ; argent 0,06 / 0,07 |
| mauve `#6A3F7A` | erreur 0,11 / 0,06 |

Une primaire vert forêt ferait lire chaque bouton comme un « réussi » ; une primaire latérite, comme une alerte. Les trois palettes retenues occupent donc l'arc libre du cercle (outremer, violet) et un graphite presque neutre.

Les quatre palettes statiques passent les **92 paires de contraste** chacune (`contrastes.md`, un tableau par palette, généré). Toutes sont générées en OKLCH par `outils/tokens.py` depuis leurs couleurs clés ; aucune n'est écrite à la main.

## 3. Logotype et monogramme

- **Logotype** : « pisca » en Sora 700, bas de casse, approche −2 % ; eau profonde sur clair, `#89D7D6` sur sombre. Le point du *i* est une **goutte d'or de palme**, seule touche d'or du lockup.
- **Monogramme** : le *p* du concept B (§4), utilisable seul : icône, favicon, filigrane des reçus, états vides.
- **Espace de protection** : la hauteur du *p* (corps de la panse) sur les quatre côtés.
- **Taille minimale** : 24 px de hauteur pour le logotype ; en dessous, le monogramme seul.
- **Interdits** : déformer, incliner, contourer, ombrer, recolorer hors palette, remplacer la goutte par un point rond.

Le logotype est composé avec la police ; en M1 il sera **vectorisé** (contours) pour ne pas dépendre de la police au rendu du splash.

**Exception à la taille du texte : le logotype garde sa taille.** Partout ailleurs, le texte suit la taille choisie par l'éleveuse, jusqu'à 200 % (ENF-5). Le logotype de l'écran d'ouverture n'en fait pas partie. C'est un dessin, comme l'icône et l'image du splash système, et non un texte à lire : la goutte d'or qui tombe doit devenir le point du *i* (§5), et elle ne le trouverait plus si les lettres grandissaient. Sa lecture passe par TalkBack, qui dit « Pisca ». Le nom de l'élevage, la signature et la version, eux, grandissent avec le texte, sans coupure.

## 4. Icône de lanceur : trois concepts

Contraintes : canevas 108 × 108, zone sûre ⌀ 66, couches `background`, `foreground`, `monochrome`, aucun texte, aucun dégradé. **Les trois concepts passent le contrôle automatique de la zone sûre** (0 pixel du premier plan hors du cercle, rendu à 432 px dans la planche).

| | A · Barbillons | B · Monogramme p | C · Le niveau |
|---|---|---|---|
| Fichiers | `a-barbillons.svg`, `-mono.svg` | `b-monogramme.svg`, `-mono.svg` | `c-niveau.svg`, `-mono.svg` |
| Récit | Le silure, reconnaissable à ses barbillons ; ce n'est pas « un poisson », c'est **le** poisson d'Audrey | Un *p* dont la panse est une tête de poisson : l'œil fait le contre-poinçon, la nageoire d'or fait la queue | Le bac vu en coupe : l'eau, la bande de la fourchette, et la pièce d'or qui se lève. Le jumeau vivant en une image |
| Exécution | Fond eau profonde `#16514C` ; corps crème ; barbillons or, trait 4,5 | Fond latérite `#A13419` ; *p* crème `#FEF9EF` ; queue or | Fond laque `#0D1514` ; bac trait 5 ; eau `#208883` ; bande `#89D7D6` ; pièce or |
| Contraste premier plan / fond | corps 8,7:1 ; barbillons 5,3:1 | *p* 6,6:1 ; queue 4,1:1 | bac 14,4:1 ; eau 4,3:1 ; pièce 10,8:1 |
| Force | Le plus parlant pour un éleveur ; ancrage espèce | **Le plus distinctif à 48 px**, porte la marque, se décline en monogramme | Raconte la promesse (l'eau qui compte) ; se prête au mouvement |
| **Risque** | À 48 px en gris, les barbillons disparaissent et il reste « un poisson » générique, comme dans cent apps de pêche ; lie la marque au silure alors que le pack espèce est neutre (tilapia, multi-élevage en V2) | Le fond latérite peut se lire « rouge = alerte » sur l'écran d'accueil ; la queue d'or se perd en gris (sans dommage : le *p* porte seul) | Fond sombre comme l'horloge voisine ; l'eau à 4,3:1 se tasse en gris ; peut évoquer une app météo ou de bain |

### Épreuve à 48 px, niveaux de gris, entre six icônes courantes

Observée dans la planche (fond photo et fond clair) le 2026-12-09 :
- **B** se repère immédiatement : un glyphe clair et fermé que n'ont pas les six voisines.
- **A** se repère comme « un poisson », mais les barbillons ne se distinguent plus.
- **C** se confond en partie avec l'horloge (même fond sombre, même trait clair).

**Recommandation : B pour l'icône et le monogramme ; A devient le motif d'accompagnement** (états vides, illustration d'accueil, filigrane de l'affiche « poissons disponibles ») ; **C devient le langage graphique du jumeau vivant** dans l'app. Rien n'oblige l'icône et l'univers à porter le même objet.

Non vérifié : le rendu sur des masques réels de constructeurs (Samsung One UI, Tecno HiOS, Infinix XOS, très présents au Cameroun) et sur un vrai lanceur ; à faire au M1 sur émulateur et sur un téléphone d'Audrey.

## 5. Écran d'ouverture (splash)

Exigences : US-00 (CA-00.1 à 00.5), ENF-3.1 (1,5 s jusqu'à Aujourd'hui), ENF-3.6 (mesure Macrobenchmark). Décision : [ADR-004](../adr/ADR-004-ecran-ouverture.md). Maquette jouable : [`identite/splash.html`](identite/splash.html), qui propose les trois concepts, le téléphone et le bureau, les quatre situations d'ouverture, la réduction des animations, un ralenti ×4 et une frise du budget.

Le fondateur a demandé, le 2026-12-10, un splash « futuriste, waouh, à être stupéfait et ravi ». La version sobre de la phase 2 (900 ms, logotype qui monte) est remplacée. La contrainte d'alors, « l'ouverture masque le démarrage et ne l'allonge jamais », a été levée par le fondateur le 2026-12-26 (§5.2) : **un toucher l'abrège toujours**.

### 5.1 Deux étages, une seule image

Android 12+ impose son splash système, et l'API `SplashScreen` (bibliothèque `core-splashscreen` pour Android 7 à 11) ne montre qu'une icône sur un fond uni. Le « waouh » se joue donc dans un **écran d'ouverture Compose** qui prend le relais. Le passage de l'un à l'autre est invisible parce que la première image Compose est **identique au pixel près** à la dernière image du système :

| | Splash système (étage 1) | Écran d'ouverture Compose (étage 2), première image |
|---|---|---|
| Fond | `windowSplashScreenBackground` = `sys.brand.deepWater` | `sys.brand.deepWater`, uni |
| Icône | icône adaptative B « Monogramme p », disque de 160 dp (`sys.motion.splash.iconDp`) | le même monogramme, dessiné au même centre et au même diamètre |
| Fond d'icône | `windowSplashScreenIconBackgroundColor` = `sys.brand.mark` | `sys.brand.mark` |
| Bas d'écran | image de marque (`windowSplashScreenBrandingImage`) : la signature, Android 12+ | la signature, au même endroit |

- Le relais : `installSplashScreen()` avant `super.onCreate`. `setOnExitAnimationListener` retire la vue système **sans animation de sortie**, puisque l'image suivante est la même.
- Aujourd'hui est composé **dessous dès le départ**, et ses données se chargent en parallèle. L'écran d'ouverture est un calque posé au-dessus, que le dévoilement découpe.
- Sur Android 7 à 11, la bibliothèque de compatibilité n'a pas d'image de marque. La signature n'apparaît donc qu'à la première image Compose, quelques dizaines de millisecondes plus tard.
- Sur ordinateur (Compose Desktop), il n'y a pas de splash système. La fenêtre s'ouvre, avec ce même fond, directement sur l'écran d'ouverture, qui suit le même déroulé.

Fond de marque dans les deux thèmes, quelle que soit la palette : le fond du splash système est une ressource figée à l'installation, qui ne peut lire ni le thème choisi dans l'app ni la palette rangée dans DataStore. L'ouverture est donc le seul moment où Pisca porte ses couleurs de marque, et ce moment est le même pour toutes. Les palettes et le thème prennent la main au dévoilement.

### 5.2 La même durée partout, comptée depuis le relais

**Décision du fondateur du 2026-12-26**, après le premier essai sur téléphone : l'ouverture était « beaucoup trop rapide ». Sa durée se compte maintenant depuis le relais, c'est-à-dire l'instant où l'écran Compose reprend le splash système. Un appareil rapide et un appareil lent voient donc la même animation. Les instants se lisent toujours sur l'horloge du processus (`Process.getStartUptimeMillis()`, API 24).

La maquette [`identite/splash.html`](identite/splash.html) lit encore les durées comme des plafonds depuis le lancement : elle ne montre plus le déroulé exact.

| Token `sys.motion.splash` | Valeur | Rôle |
|---|---|---|
| `longMaxMs` | 3 200 | du relais à la fin du dévoilement, version longue |
| `shortMaxMs` | 2 000 | du relais à la fin du dévoilement, version courte |
| `handoffMs` | 220 | durée du dévoilement d'Aujourd'hui |
| `signatureDelayMs` | 380 | retard du nom de la ferme et de la version après le logotype |
| `letterStaggerMs` | 40 | décalage entre deux lettres du logotype |
| `riseDp` | 24 | course verticale d'une entrée |
| `iconDp` / `markDp` | 160 / 96 | diamètre de l'icône du splash système, puis du monogramme au repos |
| `wordmarkSp` / `wordmarkSpLarge` | 56 / 72 | corps du logotype, téléphone / grand écran |
| `holdPulseMs` | 1 200 | période du sonar d'attente |
| `firstScreenMaxMs` | 5 000 | le plus long temps laissé à Aujourd'hui pour lire la ferme |
| `signatureTrackingSp` | 3 | chasse des capitales de la signature |

Règles du déroulé :
1. **Animation** sur `[relais, T − handoffMs]`, où le relais est la fin du splash système et `T` le relais plus la durée de la version. Le concept joue toujours en entier.
2. **Dévoilement** à l'instant `max(T − handoffMs, données prêtes)`, ou dès un toucher si les données sont prêtes. **Aujourd'hui est interactif dès le début du dévoilement** : les 220 ms de découpe ne retardent aucun geste.
3. **Données en retard** : l'écran reste sur sa composition finale. L'eau continue de vivre, et un sonar lent part du monogramme toutes les `holdPulseMs` pour dire « je travaille ». Aucune séquence n'est ajoutée. Ce temps vient des données ; sans écran d'ouverture, Aujourd'hui n'aurait pas paru plus tôt. Les données sont prêtes quand Aujourd'hui a lu la ferme et ses bacs, pas seulement quand l'app sait quel écran ouvrir. L'attente est bornée : `firstScreenMaxMs` (5 000 ms) après l'arrivée d'Aujourd'hui, l'ouverture se retire quand même, et l'écran n'a alors que son titre.
4. Avec un relais à 430 ms (mesuré sur un téléphone), la version longue dévoile à 3 410 ms et la courte à 2 210 ms.

| Situation | Version | Après le dévoilement |
|---|---|---|
| Première ouverture | longue ; emplacement du nom vide | Bienvenue |
| Première ouverture après une mise à jour (`versionCode` changé) | longue, une seule fois | Aujourd'hui |
| Ouverture courante | courte | Aujourd'hui |
| Notification (« Nourri », I1), raccourci (I2), lien profond | aucune : le splash système reste jusqu'aux données (`setKeepOnScreenCondition`), puis son fondu par défaut | l'écran visé |
| « Réduire les animations » du système, ou échelle d'animation à 0 | statique : la composition finale d'un coup, fond uni, puis un fondu | Aujourd'hui |
| Toucher pendant l'animation | abrégée : dévoilement immédiat si les données sont prêtes | Aujourd'hui |

### 5.3 Contenu (CA-00.1)

- **Monogramme** au repos, 96 dp, au-dessus du logotype.
- **Logotype** « pisca » en Sora 700. Le point du i est la goutte d'or (§3) : `sys.brand.gold` sur `sys.brand.deepWater`, contraste 7,45:1.
- **Nom de la ferme** en `titleLarge`, lu dans les paramètres de la ferme (« Audrey Aqua Fish »). Avant le premier accueil, l'emplacement garde sa hauteur et reste vide, sans texte de remplissage. Un nom long passe sur deux lignes centrées, puis se coupe par une ellipse.
- **Signature**, ancrée en bas et centrée : « Foyang Studio » en `labelSmall`, puis « UN STUDIO DE FOYANG TECH » en `labelLarge`, en capitales, chasse `signatureTrackingSp`. Elle ne figure qu'en deux endroits : le pied de l'écran d'ouverture et l'écran « À propos ». Jamais sur un reçu.
- **Version** sous la signature, en `labelSmall` à chiffres tabulaires : `BuildConfig.VERSION_NAME`. Elle arrive avec le nom de la ferme.
- Textes en `sys.brand.foam` sur `sys.brand.deepWater` : 10,17:1. Le disque latérite du monogramme ne se détache qu'à 1,84:1 du fond. C'est le monogramme crème qu'on reconnaît (6,62:1 sur la latérite), le disque ne porte aucune information.

### 5.4 Trois concepts, une recommandation

Chaque concept part de l'image du splash système et finit sur la même composition. Seul le chemin change.

| | A · Goutte (recommandé) | B · Banc | C · Profondeur |
|---|---|---|---|
| Récit | La surface s'éveille : des caustiques, trois ondes partent de l'icône, qui s'élève. Le logotype monte lettre à lettre. Une goutte d'or tombe et **devient le point du i** ; les lettres voisines accusent l'impact et une onde elliptique s'étale. | L'icône **se défait en un banc** de quelque 600 poissons, chacun de la couleur de son pixel. Le banc tourne en anneau, puis se reforme en monogramme à sa place de repos. | On **plonge** : la lumière baisse et l'icône s'éloigne dans le flou. Puis on remonte, avec des rais de lumière et une neige marine qui file. L'icône et les lettres **font le point**, et un éclat d'or allume le point du i. |
| Dévoilement | cercle qui part du point du i | cercle qui part du monogramme | la surface : une ligne d'eau ondulée descend et découvre Aujourd'hui |
| Ce qu'il dit | la marque est faite d'eau, et la goutte d'or, c'est l'argent qui rentre | l'élevage : des poissons qui font une ferme | la remontée vers la lumière |
| Version courte | lisible | le banc n'a pas le temps d'exister | la plongée disparaît |
| Coût sur entrée de gamme | faible : un shader ou une texture basse résolution, quelques anneaux | élevé : 600 traits par image, que l'image soit nette ou non | moyen à élevé : un flou animé (`RenderEffect`, Android 12+, sans repli) |
| Risque | le plus faible | l'icône se défait : la marque disparaît un instant | la plongée assombrit l'écran au moment où l'on attend, et se lit comme « ça rame » |

**Critique de design.** B est le plus spectaculaire, mais il défait le monogramme au moment même où la marque devrait s'installer, et sa version courte ne montre rien. C a l'image la plus cinématographique, mais il commence par assombrir et flouter : à l'instant précis où l'éleveuse attend, il dit « ça charge ». Son flou n'a pas de repli avant Android 12. A est le seul dont la **fin justifie le début** : la goutte qui devient le point du i raconte le logotype au lieu de le décorer. Il tient en 830 ms, sa version courte reste lisible, et il coûte le moins. Recommandation : **A**, en reprenant de C, pour l'attente des données, l'idée d'une eau qui continue de vivre. Le choix revient au fondateur (ADR-004).

### 5.5 Rendu et coût

- **Compose Canvas** (`drawWithCache`). Les pinceaux (halo radial, dégradés) sont créés une fois par taille d'écran, jamais à chaque image. Aucun dégradé plein écran n'est recalculé à chaque image.
- **Caustiques** : le repli dessiné de la maquette, une grille en basse résolution, agrandie avec lissage. Le `RuntimeShader` AGSL prévu pour Android 13+ n'est pas écrit.
- **Appareil trop lent** : après 3 images de plus de 34 ms, les caustiques s'éteignent. Une image figée (700 ms ou plus) y suffit. Les silures ne partent que si la lenteur continue ensuite : 2 images figées de suite, ou 6 images trop longues de suite, une image figée ne comptant là que pour une. Une image à l'heure remet les deux comptes à zéro, et l'image qui éteint les caustiques ne compte pas. Ils s'effacent alors en 400 ms (ADR-016). La première image ne compte pas. Rien ne revient ensuite : les anneaux, la goutte et le logotype suffisent au récit.
- **Silures** (ADR-016) : cinq poissons vus du dessus, entre les caustiques et les bulles, sous l'icône et les textes. Ils entrent par les bords et fuient quand la goutte touche l'eau. L'échine, les tracés et le dégradé sont gardés d'une image à l'autre. Leur nombre est un décor : TalkBack ne l'annonce pas.
- **Barbillons** : opacité 0,4, contre 0,8 dans la maquette. À 0,8, un barbillon passant sous la signature descendait à 2,5:1 ; il en laisse 4,9:1 (ENF-5).
- **Mesure, pas jugé** (CA-00.5) : `StartupTimingMetric` et `FrameTimingMetric` sur le parcours « ouverture froide → Aujourd'hui », dans les variantes longue, courte et statique (voir `mouvement.md` §6).

### 5.6 Réduction des animations

Avec « Supprimer les animations » ou une échelle d'animation à 0, la composition finale s'affiche **d'un coup** sur fond uni : monogramme, logotype, nom, signature, version, et les silures immobiles, avant leur fuite. Aucun mouvement, aucune caustique. Elle cède la place à Aujourd'hui par un fondu de `handoffMs`, un changement d'opacité qui ne déplace rien.

### 5.7 Non vérifié à ce stade

- Le rendu sur matériel : la maquette est du Canvas 2D dans un navigateur. Les coûts annoncés au §5.5 sont des estimations à confirmer par Macrobenchmark sur l'appareil de référence.
- L'image de marque du splash système (`windowSplashScreenBrandingImage`) : son rendu et sa taille exacte sur Android 12 à 16 restent à éprouver.
- L'identité au pixel entre la dernière image système et la première image Compose : elle n'a pas encore été vérifiée, à faire par capture d'écran au M1.

## 6. Typographie

| Usage | Famille | Licence (lue à la source) | Fichier | Taille du fichier variable | `tnum` | Zéro barré |
|---|---|---|---|---|---|---|
| Titres, **tous les montants et chiffres** | **Sora** (Jonathan Barnbrook, Julián Moncada) | SIL Open Font License 1.1, `ofl/sora/OFL.txt` du dépôt google/fonts | `Sora[wght].ttf`, axe 100-800 | 111 Ko | **oui** | non |
| Texte, libellés, saisie | **Figtree** (Erik Kennedy) | SIL Open Font License 1.1, `ofl/figtree/OFL.txt` | `Figtree[wght].ttf`, axe 300-900 | 63 Ko | **oui** | non |

Vérification faite le 2026-12-09 : fichiers `OFL.txt` et `METADATA.pb` lus dans le dépôt `google/fonts` ; table GSUB de chaque `.ttf` lue par script (fonctions présentes : Sora `tnum case frac ss01 salt…`, Figtree `tnum pnum case frac ss01 ss02…`). **Mesure dans le navigateur** (Chrome, 40 px, graisse 600) : avec `tnum`, « 111111 », « 000000 » et « 888888 » ont la même largeur, 162,25 px en Sora et 150,73 px en Figtree ; sans `tnum`, « 111111 » fait 102 px et « 000000 » 182 px en Sora. Les colonnes de montants ne dansent donc pas. L'OFL autorise l'embarquement dans une application commerciale ; elle interdit seulement de vendre la police seule et d'utiliser le nom réservé pour une version modifiée.

À faire en M1 et **non mesuré ici** : sous-ensemble latin + symboles (`F`, `–`, `±`, `≈`) avec `pyftsubset`, et mesure du gain sur l'APK (budget de taille de la phase 3). Aucune des deux polices n'a de zéro barré : la confusion 0/O est traitée autrement (les champs numériques n'acceptent que des chiffres, clavier numérique ; les références alphanumériques de reçu évitent la lettre O).

### 6.1 Quatre accords au choix (US-01b, demande du 2026-12-10)

L'éleveuse choisit sa police dans **Paramètres → Apparence**, comme ses couleurs. Les accords sont des tokens (`sys.typePairings`) : chacun nomme une face de titres, une face de texte et la face des chiffres (`num`). **Tous les chiffres de l'app, montants, heures et effectifs, passent par la face `num`, qui doit avoir des chiffres tabulaires.** Un accord dont la face de titres n'en a pas reste donc possible : ses chiffres prennent la face de texte.

Vérifications du 2026-12-10 :
- **licences et poids** : lus à la source, dans le dépôt `github.com/google/fonts` (`ofl/<famille>/OFL.txt`, `METADATA.pb`, et la taille des fichiers donnée par l'API du dépôt) ;
- **chiffres tabulaires** : mesurés dans le navigateur. Avec `font-variant-numeric: tabular-nums`, les dix chiffres doivent avoir une seule largeur ;
- **lettres des langues du Cameroun** : ɛ ɔ ŋ ə et leurs capitales, utiles pour des noms de clients ou de fermes en ewondo, bassa ou duala (alphabet général des langues camerounaises). Mesurées dans le navigateur sur les fichiers que sert Google Fonts : une lettre absente tombe sur une police de repli, et sa largeur change avec elle.

| Accord | Titres | Texte | Chiffres | Licence | Poids embarqué (TTF variables, avant sous-ensemble) | Chiffres tabulaires | ɛ ɔ ŋ ə |
|---|---|---|---|---|---|---|---|
| **Pisca** (défaut) | Sora | Figtree | Sora | OFL 1.1 (les deux) | 111 400 + 62 712 = **174 Ko** | oui, les deux | ŋ seulement |
| **Lisible** | Atkinson Hyperlegible Next | la même | la même | OFL 1.1, Braille Institute | **115 Ko** | oui | aucune |
| **Net** | Manrope | Inter | Inter | OFL 1.1 (les deux) | 164 700 + 876 576 = **1 041 Ko** | oui, les deux | **toutes** (Inter) ; Manrope : ŋ et ə |
| **Chaleureux** | Fraunces | Figtree | **Figtree** | OFL 1.1 (les deux) | 360 440 + 62 712 = **423 Ko** | Fraunces **non**, Figtree oui | ŋ et ə (Fraunces) |

- **Lisible** est l'accord d'accessibilité. L'Atkinson Hyperlegible a été dessinée par le Braille Institute pour les malvoyants, avec des formes qui ne se confondent pas (l, I, 1 ; 0, O).
- **Net** est le plus lourd. Inter variable porte un axe de taille optique. Le sous-ensemble (latin, latin étendu, lettres camerounaises, symboles monétaires) et la mesure du gain sont à faire en M1. Toutes les familles sont livrées en instances statiques depuis M1a (voir le budget ci-dessous).
- **Chaleureux** : Fraunces, une serif douce, est réservée aux titres. Elle n'a pas de chiffres tabulaires (mesuré : dix largeurs différentes) ; ses chiffres passent donc en Figtree.
- **Budget de poids (CA-01b.2, à suivre dans ENF-3.5).** Les six familles distinctes pèsent **1 690 Ko** en fichiers variables complets, dont 877 Ko pour Inter seule. Budget proposé : **700 Ko au total pour les polices embarquées**, après réduction aux caractères utiles (latin, latin étendu, ɛ ɔ ŋ ə, symboles monétaires, tirets, ≈ ±). **Décision (Coordination, 2026-12-10) : les quatre accords sont tous embarqués dans l'APK, sans module téléchargé.** Le hors-ligne est une exigence de base (ENF-1, CA-01b.2), et 700 Ko tiennent dans le budget indicatif de 15 Mo par ABI. Si la mesure de M1 dépasse **1 Mo**, on retire un accord, **Net en premier**, plutôt que de le faire télécharger. Si Inter seule dépasse 300 Ko réduite, elle passe en instances statiques 400 et 600. **Décision du fondateur du 2026-12-15, qui remplace le seuil de 1 Mo : instances statiques seules, pour qu'Android 7 (API 24 et 25), qui ignore les réglages de variation, garde ses graisses ; seuil porté à 1,1 Mo.** Mesuré en M1a : 1 064 232 octets en 16 instances statiques, dont Inter 553 520 (quatre graisses). Détail dans `docs/04-journal/m1a.md`.
- **Écartées** : Lexend, conçue pour la fluidité de lecture, n'a pas de chiffres tabulaires (mesuré). Noto Sans couvre tout, mais pèse 2 049 Ko en variable.
- **Lettres camerounaises** : seule Inter les couvre toutes. Ailleurs, Android remplace la lettre absente par la police système (Roboto ou Noto), sans case vide, mais avec un dessin différent au milieu du mot. C'est acceptable pour un nom propre. Le vérifier sur les fichiers TTF eux-mêmes, et non sur les sous-ensembles web, est à faire en M1.

### 6.2 Taille du texte

- Un curseur à six crans dans Apparence : 85, 92, 100, 108, 115 et 130 % (`sys.textScale.steps`).
- La taille de l'app **se multiplie** avec celle du téléphone. La taille réelle est plafonnée à **200 %** (`maxCombined`).
- **Aucune troncature jusqu'à 200 %** : les en-têtes passent sur deux lignes, les rangées de tâches s'empilent, et aucun texte n'est coupé par une ellipse, sauf un nom propre dans une liste, qui garde alors sa forme complète dans TalkBack.
- Compose : `LocalDensity` est fourni avec `fontScale = min(2, système × app)`. Android 14 agrandit les grandes tailles de manière non linéaire ; il faut vérifier que la multiplication ne contourne pas cette courbe, au spike M1.
- Les tests d'image (R9) passent déjà à 200 %. Ils se font aussi avec chaque accord.

### 6.3 Rubrique Apparence

Paramètres s'ouvre sur **Apparence** : un aperçu en direct (une tâche, un montant, une phrase), puis Couleurs (§2.1), Police (§6.1) et Taille du texte (§6.2). Tout s'applique **sur-le-champ**, dans l'aperçu comme dans toute l'app, sans redémarrage. Le composant est spécifié dans `composants.md` §12, et la maquette est dans `directions/a-flottante.html?screen=settings`. Les préférences sont rangées par appareil dans DataStore : `couleurs`, `police`, `tailleTexte`.

## 7. Ton de voix : une grande sœur qui sait compter

Tutoiement, phrases courtes, verbes d'action, le chiffre en FCFA avant l'adjectif. Elle connaît le métier et la comptabilité ; elle ne fait pas la leçon et ne félicite pas pour rien.

| Registre | C'est | Ce n'est pas |
|---|---|---|
| Direct | « Nourris le bac A : 2,2 kg » | « Il est recommandé de procéder au nourrissage » |
| Chiffré | « Ce mort te coûte 1 450 F » | « Une perte a été enregistrée » |
| Honnête | « Entre 230 et 241 poissons, d'après ta dernière pesée » | « 235 poissons » (quand on ne le sait pas) |
| Sobre | « Enregistré » | « Bravo ! 🎉 » |
| Utile dans l'erreur | « 3 kg, c'est plus que ton stock (2,4 kg). Tu as reçu un sac ? » | « Valeur invalide » |
| Respectueux du temps | « 2 ventes à encaisser : 9 000 F » | Un paragraphe d'explication |
| Grande sœur | « Le kg te revient à 1 080 F. Sous 1 200 F, tu vends à perte » | « Attention ! Prix trop bas ! » |

Règles :
- **Le verbe d'abord**, sur les boutons : « Nourri », « Vendre », « Encaisser », « Envoyer le reçu ».
- **Un montant se lit en toutes lettres** pour TalkBack (« mille quatre cent cinquante francs CFA ») et une fourchette « entre 230 et 241 » (ENF-5.3).
- **Une icône et un mot** accompagnent toujours une couleur d'état (ENF-5.6).
- **Jamais de jargon** (« IC » s'écrit « aliment par kg de poisson » à la première occurrence, avec « IC » entre parenthèses).
- L'anglais (M7) sera **réécrit**, pas traduit ; le registre y est « a friend who's good with numbers ».
