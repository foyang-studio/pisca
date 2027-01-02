# Composants de base

Phase 2, lot 1. Les huit composants qui portent l'identité de Pisca (le huitième, la pastille de couleurs, ajouté le 2026-12-10). Le lot 1b y ajoute le cadrage de la recherche unique et de l'aide (§9 à §11) et la rubrique Apparence (§12). Chacun est spécifié par ses **tokens** (`tokens.md`), ses **états**, son **comportement** et son **accessibilité**. Ils sont rendus, en état de marche, dans les trois maquettes de [`directions/`](directions/) ; en M1 ils entrent dans `core:designsystem` avec leurs previews et leurs tests d'image (R9), en clair, en sombre et à 200 % de police.

Règles communes :
- aucun littéral de couleur, de dimension ou de durée : tout vient des tokens (R4) ;
- aucun texte en dur (R2) ; les exemples ci-dessous sont des valeurs d'illustration ;
- les montants sont des `Long` en unités mineures avec leur code ISO 4217 (R1) ; le composant reçoit un montant déjà typé, il ne calcule rien (R5) ;
- la couleur ne porte jamais seule l'information : icône + mot (ENF-5.6).

---

## 1. Montant FCFA (`MoneyText`)

Le plus petit composant, et le plus utilisé.

| | |
|---|---|
| Entrées | `amount: Money` (Long + devise), `style: moneyHero / moneyLarge / moneyMedium / moneySmall`, `tone: neutral / gain / loss`, `showSign: Boolean` |
| Rendu | Chiffres **tabulaires** ; séparateur de milliers = espace fine insécable ; symbole `F` ou `FCFA` selon le pack pays, posé par le formateur (ENF-6.3), séparé du nombre par une espace **sécable** : c'est le seul point de coupure d'un montant. `showSign` écrit le « + » d'un montant positif (une variation, un écart) ; un négatif porte toujours « − », zéro jamais de signe |
| Couleur | `onSurface` par défaut, **toujours** pour `moneyHero` (≥ 13:1). `gain` : `success.color` + flèche ↑ ; `loss` : `error` + flèche ↓. L'or (`money.*`) marque l'argent par une pastille ou un conteneur, pas par le chiffre |
| Variation | Quand la valeur change, l'ancienne glisse vers le haut et s'efface, la nouvelle monte (M2, `defaultEffects`). Sous la valeur, une puce éphémère « −1 450 F » reste 2 s |
| 200 % | Un montant n'est **jamais réduit ni tronqué**, quel que soit son style. Quatre règles, dans l'ordre :<br>1. **le nombre ne se coupe jamais** : ses groupes de chiffres restent liés par des espaces fines insécables ;<br>2. **la seule coupure permise est entre le nombre et la devise** : « 194 000 » puis « F » à la ligne. C'est le formateur de `core:ui` qui pose ce point de coupure (`MoneyFormatter.CURRENCY_BREAK`), pas le composant ;<br>3. **si le nombre seul dépasse la largeur**, le composant lui donne toute la largeur en empilant ce qui l'entoure : la flèche de tendance passe au-dessus, la puce de variation reste dessous ;<br>4. **en dernier recours, coupure entre groupes de chiffres, jamais dans un groupe** : seulement si le nombre seul dépasse encore la largeur ; le signe reste collé au premier groupe, la devise suit le dernier ou passe à la ligne selon la règle 2. La lecture TalkBack ne change pas : le montant est dit en toutes lettres, en un seul bloc (ENF-5.3) |
| TalkBack | Lu en toutes lettres : « cent quatre-vingt-quatorze mille francs CFA » ; un montant négatif : « moins mille quatre cent cinquante francs CFA ». Le composant donne les **chiffres sans séparateur** (« 194000 francs CFA »), que la synthèse vocale dit en toutes lettres dans la langue de sa voix ; écrire les mots dans le code mettrait du texte hors des ressources (R2) et figerait une langue. La puce de variation est annoncée (région vivante polie) |

À ne pas faire : concaténer `"$n F"` ; arrondir dans le composant ; colorer en or un chiffre de 48 sp.

## 2. Chiffre avec fourchette (`RangeFigure`)

Dit honnêtement ce qu'on sait et ce qu'on ne sait pas (« entre 230 et 241 »).

| | |
|---|---|
| Entrées | `estimate`, `low`, `high`, `unit`, `basis` (« d'après la pesée du 2 déc. »), `confidence: tight / wide` |
| Anatomie | Valeur centrale en `moneyLarge` (ou `titleLarge` pour un effectif) ; dessous, une **règle** horizontale avec la bande `water.band` à 28 % d'opacité entre `low` et `high` et un trait plein `water.deep` à l'estimation ; les bornes en `figureRange`, chacune **sous son bord de la bande** (écartées juste assez pour ne pas se toucher si la bande est étroite, jamais hors du cadre) ; la base en `bodySmall onSurfaceVariant` |
| États | `tight` : bande étroite, bornes seules. `wide` : bande large + puce « Pèse pour préciser » (latérite, action) |
| Mouvement | Après une pesée, la bande se resserre (M3, `slowSpatial`) |
| TalkBack | « Environ 235 poissons, entre 230 et 241, d'après la pesée du 2 décembre » |

Règle : on n'affiche **jamais** une estimation sans sa fourchette si l'écart dépasse 2 %. Une fourchette de largeur nulle s'affiche comme un chiffre simple.

## 3. Bouton « Nourri » (`FeedButton`)

Le geste le plus fréquent de l'app ; l'objectif O1 en dépend.

| | |
|---|---|
| Taille | **56 dp** de haut minimum (ENF-5.2), 120 dp de large minimum ; zone tactile étendue à toute la ligne de tâche sur téléphone |
| Formes | Repos : pilule (`full`) en `primary`/`onPrimary`. Pressé : carré arrondi (`medium`). Fait : `extraLarge` en `success.container` avec coche et « Nourri ✓ » |
| États | `due` (à l'heure : plein), `upcoming` (plus tard : bouton **icône** tonal de 56 × 56 en `secondaryContainer` ; l'heure est déjà dans la colonne de gauche, la répéter écrasait le titre), `late` (en retard : plein + liseré latérite + « en retard de 40 min » ; **plus employé pour un repas** : un repas passé est « pas encore noté », en `upcoming`, sans reproche), `done`, `disabled` (aucun bac actif) |
| Comportement | Un appui = enregistré tout de suite, **sans dialogue**. Un message éphémère « 2,1 kg enregistrés · stock : 18,9 kg » propose **Annuler** pendant **10 s** (CA-21.3) ; après, la correction passe par l'historique (écriture inverse). Appui long : « Nourri autrement » (quantité réelle, appétit) |
| Mode « À satiété » (US-20b) | Le bouton porte **la quantité proposée**, et non la ration calculée : celle du dernier jour où ce repas a été donné, la veille en général (`meals.satietyPrefill`), en boîtes puis en kg, « 11,5 boîtes · 2,1 kg ». Sans historique, la ration calculée sert de première proposition, marquée « à ajuster ».<br>**Un tap valide** cette quantité, sans dialogue, comme en mode « Ration calculée ».<br>Pour corriger avant de valider, deux boutons **− ½** et **+ ½** encadrent la quantité (pas : `meals.satietyAdjustStepBoxes`, une demi-boîte). Ce sont des boutons tonals de 48 dp, qui ne descendent jamais sous zéro. En grand texte, le bouton prend toute la largeur et les deux passent dessous. Chaque appui met à jour les boîtes et les kg, avec un retour haptique `tick`, et ne valide rien.<br>Sans boîte de mesure (US-03), le pas devient 0,1 kg et l'affichage est en kg seulement.<br>**La ration calculée reste visible** sous la quantité, en `bodySmall onSurfaceVariant` : « référence : 2,1 kg ». Au-delà de la référence de plus de 25 % sur 3 jours, c'est la carte A11 du conseiller qui le dit, jamais le bouton, qui ne bloque pas |
| Mouvement | M1 : pilule → carré → carte, `fastSpatial` ; retour haptique `CONFIRM` |
| TalkBack | « Nourri, bac A, 2,1 kilos, repas de 7 heures, bouton ». En mode « À satiété » : « Nourri, bac A, 11 boîtes et demie, 2,1 kilos, comme hier, bouton » ; − ½ et + ½ se lisent « une demi-boîte de moins » et « une demi-boîte de plus ». Après : « Nourri enregistré. Annuler, bouton » |
| Hors de l'app | Même action depuis la notification du repas (I1) et le raccourci d'icône (I2) |

## 4. Tâche à l'heure (`TaskRow`)

| | |
|---|---|
| Anatomie | Colonne heure (56 dp, `clock`) · titre (`titleMedium`) · détail (`bodyMedium onSurfaceVariant` : « 2,2 kg de granulé 6 mm · 12 boîtes ») · action à droite (bouton Nourri, ou « Fait » pour l'eau) |
| Hauteur | 72 dp minimum ; la ligne entière est la cible |
| États | `past-done` (coche ; son texte n'est jamais pâli : il se lit au soleil, 4,5:1 au moins), `now` (fond `surfaceContainerHighest` + repère latérite de 4 dp à gauche : « à toi de jouer ». Un fond `tertiaryContainer` plein a été essayé : en sombre il crie, et une ligne qui crie toute la matinée n'alerte plus), `late` (jamais pour un repas), `upcoming` (sert aussi au repas « pas encore noté »), `skipped` (barrée + motif) |
| Regroupement | Les tâches se rangent sous le **ruban de la journée** (direction A) ou dans la liste du jour ; la tâche « maintenant » est toujours visible sans défiler |
| TalkBack | « 8 heures, nourrir le bac A, 2,2 kilos de granulé 6 millimètres, 12 boîtes, à faire maintenant » |

La « boîte » est l'unité de mesure d'Audrey (une boîte de conserve) : on l'affiche **à côté** des kg, pas à la place.

## 5. Carte du conseiller (`AdvisorCard`)

Chaque conseil chiffre sa décision en FCFA ; c'est le cœur du produit.

| | |
|---|---|
| Anatomie | Barre d'accent 4 dp à gauche (couleur du niveau) · icône du niveau · **titre-verdict** (`titleMedium`, une phrase) · **le chiffre** (`moneyLarge` : ce que la décision rapporte ou évite) · le raisonnement (`bodyMedium`, 2 lignes, dépliable) · 1 action principale + « Pas pertinent » |
| Niveaux | `info` (eau, icône ampoule), `opportunity` (or, icône pièce), `attention` (latérite, icône horloge), `risk` (framboise, icône triangle). Le niveau est dit par l'icône **et** un mot en `labelSmall` |
| Forme | `extraLarge`, fond `surfaceContainerHigh` ; pas de conteneur coloré plein (trop de cartes colorées = plus rien ne signale) |
| Exemple (règle R2 du pack, « Stock d'aliment bas » ; valeurs d'illustration) | « Commande ton aliment 6 mm avant jeudi » · **34 000 F** à prévoir · « Il te reste 6 jours d'aliment et ton fournisseur livre en 4 jours. » · [Préparer la commande] [Pas pertinent] |
| Sources | Le pied cite la règle et la donnée : « Règle R2 · stock du 9 déc. ». Aucun conseil sans chiffre ni source (ENF-8) |
| Mesure | « Pas pertinent » alimente la mesure O5 (≤ 10 %) |
| TalkBack | Titre, chiffre, niveau, puis actions ; le raisonnement replié est annoncé « plus de détails, bouton » |

## 6. Jauge de coût (`CostGauge`)

Montre le coût de revient du kg face au prix de vente, sans graphique à lire.

| | |
|---|---|
| Anatomie | Barre horizontale de 12 dp (`full`) de 0 au prix de vente du marché ; segment rempli = coût de revient actuel ; un repère vertical 3 dp = prix de vente ; au-dessus, « 1 080 F/kg » (`moneyMedium`) ; dessous, la marge « marge 920 F/kg » |
| Couleurs | Rempli `primary` tant que coût < 85 % du prix ; `attention` (latérite) de 85 % à 100 % ; `error` au-delà, avec icône et « tu vends à perte ». Le fond de piste est `surfaceContainerHighest`, contour `outline` (3:1) |
| Échelle | Part de zéro (une base tronquée exagère) ; plafond = max(prix, coût) arrondi à 1, 2 ou 5 × 10ⁿ |
| Décomposition | Appui : la barre se déplie en segments (aliment, alevins, autres) ; **une seule forme arrondie** remplie de segments à angles droits |
| TalkBack | « Coût de revient 1 080 francs le kilo, prix de vente 2 000, marge 920 francs le kilo, 54 % du prix » |

## 7. Saisie rapide (`QuickEntry`)

Les six saisies du quotidien en deux gestes : Nourri, Mort, Vente, Dépense, Pesée, Eau.

| | |
|---|---|
| Téléphone | Un bouton de 80 dp (`primaryContainer`, icône +), à droite de la barre d'outils flottante. Appui : il **s'étire en menu** (M4) vers le haut, six entrées de 56 dp en pilule, chacune icône + verbe. Fermeture : retour, appui hors du menu, ou le bouton (devenu ×) |
| Grand écran | La **palette de commandes** (Ctrl+K) : champ de saisie libre (« vente Mme Ngo 3 pièces 1 500 ») avec suggestions ; les six saisies y figurent en tête avec leur raccourci (N, M, V, D, P, E) |
| Feuilles | Chaque saisie ouvre une feuille courte (≤ 4 champs, US-50 et US-56) avec un clavier numérique et des **puces de valeurs fréquentes** (« 1 », « 2 », « 3 » morts ; derniers clients). Le bouton de validation dit le résultat : « Enregistrer 2 morts (−2 900 F) » |
| Retour | Après validation : message éphémère avec **Annuler** ; la valeur du lot bouge (M2) |
| TalkBack | « Saisie rapide, bouton, réduit » / « développé, 6 options » ; chaque entrée annonce son verbe |
| Clavier | Desktop : Ctrl+K ouvre ; ↑↓ choisit ; Entrée valide ; Échap ferme. Ordre de focus logique (ENF-5.5) |

---

## 8. Choix des couleurs (`WaterChoice`)

Le réglage **Paramètres → Couleurs** : cinq eaux en groupe de boutons radio (Eau profonde, Lagune, Basalte, Argile, Dynamique). Il remplace les pastilles au lot V5a : on choisit ce qu'on verra en tête de chaque écran. Le détail des palettes est dans `tokens.md` §2.4.

| | |
|---|---|
| Tokens | `comp.waterChoice` : `ring` 3, `gap` 3, `shape` extraLarge, `selectedShape` large, `check` 28, `minHeight` 96, `columns` 2. Les tokens `comp.paletteSwatch` restent aux maquettes et aux cartes de police |
| Anatomie | Un morceau de l'en-tête d'eau (§15), avec ses rais et un silure au-dessus du nom, **peint avec le décor de la palette qu'il montre**, en clair ou en sombre selon le mode en cours. Le nom (`titleSmall`) est écrit dans l'eau, en `header.content`. Deux par ligne ; la cinquième prend la ligne entière. Une par ligne à partir de 150 % de texte |
| Mouvement | Aucun : une seule eau vit à l'écran, celle de l'en-tête |
| Cible | Toute la tuile, au moins 96 dp de haut |
| Sélection | Les coins **se resserrent** (`shape.extraLarge` → `shape.large`, ressort `fastSpatial`), un anneau de 3 dp en `onSurface` apparaît à 3 dp de l'eau, et une coche dans l'eau. Le nom passe en gras. La forme et la coche disent la sélection : pas la couleur seule (ENF-5.6) |
| Application | Immédiate, sans redémarrage. Préférence enregistrée par appareil (`tokens.md` §2.4) |
| Indisponible | « Dynamique » sur Android 11 et moins, desktop et web : une tuile **sans eau**, en `surfaceVariant`, désactivée. Une note sous le groupe en dit la raison ; un appui ne change rien |
| Sous le groupe | La phrase fixe : « L'eau de tes écrans prend cette couleur. L'argent, la réussite et les alertes gardent toujours les leurs. » |
| TalkBack | « Lagune, bouton radio, sélectionné, 2 sur 5 ». Dynamique indisponible : « …, désactivé, disponible sur Android 12 et plus » |
| Clavier | Les flèches parcourent le groupe ; Espace ou Entrée choisit ; l'eau indisponible est sautée |

---

## 9. Recherche unique (`UniversalSearch`)

Cadrage du lot 1b (US-04). Une seule recherche, partout. Sur grand écran, elle **est** la palette de commandes Ctrl+K de la direction A, qui gagne les réglages, les données et l'aide : il n'y a ni deux recherches ni deux index. Maquette : [`directions/a-flottante.html?screen=search`](directions/a-flottante.html?screen=search) au téléphone ; Ctrl+K en Desktop.

| | |
|---|---|
| Accès | Téléphone : la loupe de l'en-tête de chaque écran, qui ouvre l'écran Recherche avec le champ déjà actif. Grand écran : Ctrl+K, ou le champ de la barre du haut, qui ouvre la palette par-dessus l'écran courant (CA-04.1) |
| Index | Quatre groupes, toujours dans cet ordre : **Actions** (les six saisies, les destinations), **Réglages** (chaque réglage, avec son écran), **Données** (bacs, clients, ventes), **Aide** (articles et glossaire). L'index est local, construit depuis Room et les ressources : la recherche marche entièrement hors ligne (CA-04.3) |
| Tolérance | Insensible à la casse et aux accents (« reglages » trouve « Réglages »). Une faute de frappe est pardonnée à partir de 4 lettres (distance d'édition 1 : « coleurs » trouve « Couleurs »). Chaque entrée porte aussi des mots-clés et leur traduction anglaise : « settings » ou « colors » trouvent leur réglage, même quand l'app est en français |
| Classement | Début de mot, puis mot contenu, puis mot proche. Au plus 5 résultats par groupe. La commande en langage libre de la direction A (« mort 2 bac B ») passe en tête, dans un groupe « Commande » |
| Résultat | **Action** : lance la saisie, préremplie si la commande le permet. **Réglage** : ouvre Paramètres, fait défiler jusqu'au réglage et **le met en évidence** (deux pulsations de `primaryContainer`, puis la couleur reste ; CA-04.2. Le `tertiaryContainer` prévu d'abord est rouille en sombre : comme pour la tâche « maintenant », il se lisait comme une alerte, constaté sur les images de M1d). **Donnée** : ouvre la fiche. **Aide** : ouvre l'article |
| Champ vide | Les six saisies (avec leur raccourci clavier sur grand écran) et trois articles d'aide utiles. Pas d'historique de recherche en v1 |
| Aucun résultat | « Rien trouvé pour « … ». Essaie un autre mot, ou ouvre l'Aide », avec un lien vers la rubrique |
| Clavier | Ctrl+K ouvre ; ↑ et ↓ parcourent les résultats en sautant les titres de groupe ; Entrée lance ; Échap ferme. Au téléphone, la touche Entrée du clavier lance le premier résultat |
| TalkBack | Le champ annonce « Recherche ». La liste est une région `aria-live` polie : « 3 résultats, Réglages : Couleurs… ». Chaque titre de groupe est un en-tête |
| Mouvement | Les résultats se remplacent sans animation pendant la frappe (rien ne doit bouger sous le doigt). La mise en évidence d'un réglage suit `mouvement.md` ; en version réduite, la couleur s'allume sans pulser |

## 10. Entrée d'aide contextuelle (`HelpEntry`)

| | |
|---|---|
| Place | Un bouton « ? » dans l'en-tête de **chaque** écran, à côté de la loupe. Sur grand écran, il est aussi dans la barre du haut, et l'Aide a sa place dans le rail (CA-05.1). Dans Ma ferme, une rangée « Toute l'aide » ouvre aussi le sommaire |
| Action | Ouvre l'article de l'écran courant, pas le sommaire : sur Ventes, « Enregistrer une vente et émettre un reçu ». Le retour revient à l'écran d'origine |
| Correspondance | Chaque route de navigation déclare son article (`HelpRegistry.articleFor(route)`). Chaque réglage déclare le sien. C'est cette table que vérifie la garde outillée (§11) |
| TalkBack | « Aide sur cet écran, bouton » |

## 11. Article d'aide (`HelpArticle`) et rubrique Aide

Rubrique **Aide**, organisée par tâche (CA-05.2) : *Au quotidien* (Aujourd'hui, Nourri, Mort, Eau), *Ventes et argent* (Vente et reçu, Crédit, Météo de trésorerie), *Bacs et lots* (fiche du bac, Pesée), *Réglages* (Couleurs et réglages, Recherche), puis le **Glossaire** (IC, densité, valeur sur pied, IGS). En tête, un champ qui ouvre la recherche unique.

Structure d'un article, toujours la même :
1. **Groupe** (`labelLarge`, `onSurfaceVariant`), puis le **titre**, un verbe à l'infinitif (« Enregistrer un repas »), en `headlineSmall` ;
2. **En bref** : une phrase, ce que la fonction fait pour l'éleveuse (`bodyLarge`) ;
3. **Illustration** : une vignette de l'écran ou du geste. Dans la maquette, c'est l'icône de la fonction sur `primaryContainer` ; dans l'app, une capture Roborazzi de l'écran réel, régénérée à chaque jalon, pour que l'illustration ne mente jamais ;
4. **Pas à pas** : 2 à 4 étapes numérotées, une action par étape ;
5. **Bon à savoir** (facultatif) : la règle qui évite une erreur (« Un reçu émis ne s'efface pas… ») ;
6. **Réglages liés** (facultatif) : des lignes qui ouvrent le réglage mis en évidence (comme la recherche) ;
7. **Voir aussi** : 1 à 3 articles ou définitions ;
8. **Retour** : « Cet article t'a aidée ? Oui / Non », gardé en local et compté dans le plan de mesure.

Ton : celui de `identite.md` §7, au tutoiement, avec des phrases courtes et les mots de l'éleveuse. Un article tient sur un écran et demi de téléphone. Les articles sont des **ressources traduisibles** (CA-05.4) : un fichier par article et par langue, `help/<id>.md` dans les ressources Compose, jamais de texte dans le code (R2).

**Garde outillée** (CA-05.3), écrite en M1 avec la première route :
- un test JVM énumère les routes de navigation (classe scellée `Route`) et les clés de réglage (`SettingKey`). Il échoue si l'une n'a pas d'article dans `HelpRegistry`, ou si l'article n'existe pas dans chaque langue livrée ;
- un second test échoue si un article cite un réglage ou un article qui n'existe plus ;
- comme toute garde, on prouve qu'elle mord : une route sans article, injectée volontairement, doit la faire échouer.

La rubrique grandit ainsi à chaque jalon, et la fin de jalon l'exige.

---

## 12. Rubrique Apparence (`AppearanceSettings`)

Lot 1b, US-01b. Tête de l'écran Paramètres (`identite.md` §6.3).

| | |
|---|---|
| Ordre | Aperçu en direct, Couleurs (`WaterChoice`, §8), Police, Taille du texte |
| Aperçu | Une carte bordée (`outlineVariant`) avec une tâche (`titleMedium` et l'heure), une phrase (`bodyMedium`) et un montant (`moneyMedium`). Elle montre le résultat de chaque réglage sans quitter l'écran. TalkBack annonce le changement par une région polie |
| Police | Un groupe de boutons radio : quatre cartes, deux par ligne. **Chaque carte est écrite dans l'accord qu'elle propose** : « Aa », « 1 240 F », le nom, les familles et le poids. La carte choisie : anneau `primary`, coin `extraLarge` (ressort `fastSpatial`). Application immédiate, par le même fondu que les couleurs |
| Taille | Un curseur à six crans (85 à 130 %), entre un petit et un grand « A », avec le pourcentage à droite. Sous le curseur : « Taille réelle : 130 % dans Pisca × 150 % du téléphone = 195 % ». Au-delà de 200 % : « (plafonnée à 200 %) ». TalkBack lit le pourcentage (`aria-valuetext`) |
| Recherche | « police », « taille », « grand texte », « font size » mènent à leur section, mise en évidence (§9) |

---

## 13. Graphiques (`core:charts`)

Ajouté le 2026-12-15 (décision du fondateur). Un graphique ne sert que si **l'évolution dans le temps ou la comparaison est le message** (une courbe, ou plusieurs fermes, ou plusieurs granulés côte à côte) ; sinon, une phrase et un chiffre suffisent (la jauge de coût, §6, reste « sans graphique à lire »). Bibliothèque : Vico `compose-m3` (ADR-001), enveloppée par `core:charts`, seul module à la connaître.

| Graphique | Où | Jalon | Ce qu'il montre |
|---|---|---|---|
| `GrowthChart` | Fiche bac | M2 | Courbe prévue (terrain ou optimale) avec sa **bande de fourchette** (`water.band`), pesées réelles en points, écart en % (CA-12.4), marque « hors table » au-delà de 2 kg, pesée incohérente signalée |
| `FeedStockChart` | Aliment | M4 | Stock par granulé et jours d'autonomie, consommation prévue sur la courbe (CA-60.1) |
| `CashflowChart` | Argent | M4 | Trésorerie sur 12 mois : barres entrées et sorties, ligne du solde, mois négatifs marqués (icône + mot), échéances de prêt et de tontine |
| `StressTestChart` | Risques | M5 | Trésorerie de base contre trésorerie sous choc (« aliment +20 % »), écart en F |
| `FarmsChart` | Toutes mes fermes | M5 | Comparaison des fermes : biomasse, valeur sur pied, résultat ; une série par ferme, jamais de devise mélangée (ADR-015 §1) |

Règles communes :
- **Données :** le graphique reçoit des séries déjà calculées (`core:domain`) ; il ne calcule rien (R5). Montants en `Long` avec leur devise (R1) ; axe en F, formaté par `core:ui`.
- **Tokens :** couleurs, épaisseurs, rayons et durées viennent des tokens (R4), par un thème Vico unique dans `core:charts`. Chiffres tabulaires sur les axes et les étiquettes.
- **Lecture :** une phrase-titre dit la conclusion (« Ton lot grossit 8 % moins vite que prévu ») ; le graphique la montre. Au toucher, un repère affiche la valeur exacte du point.
- **Accessibilité :** chaque graphique a un **résumé TalkBack** (tendance, minimum, maximum, dernier point) et un bouton **« Voir en tableau »** qui affiche les mêmes données en liste. La couleur ne porte jamais seule une série : motif, marque ou libellé direct (ENF-5.6). Exigence : ENF-5.7. Contraste des traits ≥ 3:1.
- **200 % :** les étiquettes d'axe passent en clairsemé, jamais tronquées ; le tableau reste la voie complète.
- **Mouvement :** apparition par tracé progressif (`PiscaMotion`, `defaultEffects`), désactivée par la réduction des animations.
- **États :** aucune donnée (« Pèse 10 poissons pour voir ta courbe »), un seul point, données partielles ; chacun a sa preview.
- **Tests :** previews et test d'image par graphique et par état (R9), en clair et en sombre ; test des formateurs d'axe ; test du résumé TalkBack.

`GrowthChart`, fait au lot core:charts (2026-12-25) :
- **Entrée :** `GrowthChartState` (`Empty`, `Failed`, `Shown(GrowthSeries)`) ; `GrowthSeries` porte la courbe prévue (`ForecastPoint` : jour, `Estimate` en grammes), les pesées (`WeighingPoint`, `toCheck` pour une pesée incohérente), l'écart en % et la limite de la table. Les poids et les jours sont écrits par `core:ui` (`WeightFormatter`, `CycleDayFormatter`).
- **Tokens :** `comp.growthChart` (hauteur 240, point 8, point signalé 12 et son anneau 3, guide 1, opacité de la bande 0,45, 5 étiquettes d'axe, 3 dès 150 % de texte) ; courbe en `water.color` et `stroke.emphasis` ; pesée à vérifier en anneau `attention` (forme et couleur) ; « Hors table » en ligne nommée.
- **États joués :** courbe complète, une seule pesée (note sous le titre), courbe prévue seule, sortie de table avec pesée à vérifier, aucune donnée, erreur avec « Réessayer », vue en tableau. Chacun en clair, sombre et 200 %.
- **Statique :** ni défilement ni zoom, tout le cycle tient dans la largeur ; les étiquettes de jour tombent sur des semaines entières.

## 14. Bac dessiné (`DrawnTank`)

Ajouté au lot V2 (ADR-016). Une page le dessine par `TankPicture` (`core:ui`), qui traduit la forme et le type enregistrés.

- **Forme :** ronde ou rectangulaire, aux proportions saisies. Un petit bac paraît petit : l'échelle est commune jusqu'à 150 × 100 cm, puis le bac est réduit pour tenir. Un bac très plat ou très étroit garde une épaisseur minimale (26 et 44 dp), sinon on ne le verrait plus.
- **Forme inconnue :** un bac saisi par son volume, ou dont une dimension manque, reçoit un dessin neutre en pointillés, toujours le même.
- **Bord :** 10 dp au-dessus de l'eau, identiques pour tous. La hauteur du bac n'est pas connue : aucun champ ne la demande, aucun chiffre ne l'affiche.
- **Matière :** la couleur **et** un signe. Bâche : plis. Béton : blocs. Plastique : cannelures. Étang : berge et herbe. Cage : filet et flotteurs.
- **Silures :** deux si un lot est en cours, même au nombre inconnu ; aucun sinon (`stocked`, ADR-016). Jamais un compte. À l'accueil, toujours deux. TalkBack ignore le dessin.
- **Eau seule :** cinq bulles montent du fond et s'effacent avant la surface, en plus des reflets. Un lot qui arrive fait venir ses silures en fondu (`slowEffects`), d'un coup en mouvement réduit.
- **Sur l'eau :** `onWater` prend des bords clairs, à 3:1 au moins sur l'en-tête.
- **Tokens :** `comp.tankTwin`, `scenery.tank`, `scenery.tankOnWater`.

## 15. En-tête d'eau (`WaterHeader`)

Une eau profonde, quatre rais de lumière, deux silures au plus et une vague en bas. Il grandit avec son contenu, écrit en `header.content`.

- **Lisibilité :** 4,5:1 au moins, mesuré point par point sur l'image, rais et silures compris.
- **Silures :** ils ne traversent aucun texte ni aucune icône. L'en-tête mesure ce qu'il contient : un silure nage entre les icônes, l'autre à droite des lignes. Une ligne qui prend toute la largeur ne laisse que le premier. Chacun prend la taille de sa place, de 40 à 132 dp.
- **À partir de 150 % de texte :** les silures disparaissent. Le dessin cède sa place au texte.
- **Tokens :** `comp.waterHeader`, `scenery.header`.

## 16. Journée en gouttes (`DayDrops`)

Une goutte par moment, dans l'ordre. L'état se lit à la forme et à l'icône autant qu'à la couleur : pleine et cochée (fait), pleine avec un bol (maintenant), pleine avec une horloge (en retard), vide (plus tard), vide avec un trait (sauté). Les gouttes passent à la ligne quand la place manque. **Aucun écran ne l'emploie avant M2** : il n'y a pas encore de repas à montrer.

## 17. Barre de navigation (`FloatingBar`)

Ajoutée au lot V5b (ADR-017). Une pilule flottante, au-dessus du contenu ; chaque case a une icône **et** un nom.

- **Couleurs :** celles de l'en-tête d'eau. Fond `header.top` opaque à 96 %, pilule active `header.bottom`, textes et filet `header.content`. Les noms gardent 4,5:1 même si la page dessous est blanche.
- **Active :** la pilule glisse (`fastSpatial`) et le nom passe en gras. En mouvement réduit, elle change de place d'un coup.
- **Cibles :** toute la case se touche, 56 dp de haut au moins.
- **Aucun nom coupé :** la barre mesure ses noms. Quand ils ne tiennent plus côte à côte, ils passent sur deux rangées, coins `extraLarge` ; une rangée incomplète est centrée.
- **Verticale :** à gauche des grands écrans (ADR-017), les destinations s'empilent, cases de 64 dp, aussi larges que le plus long nom en gras. Dans une fenêtre trop basse, elle défile.
- **TalkBack :** un groupe d'onglets ; l'onglet choisi est annoncé.
- **Tokens :** `comp.floatingBar`, `scenery.header`.

## 18. Vue sous l'eau (`WaterScene`)

Ajoutée avec Bacs. La même eau que l'en-tête (rais, dégradé, vague), dans une carte de la page : une grande vue par bac.

- **Contenu :** le bac dessiné (`onWater`), son nom et son volume dans l'eau, en `header.content` ; le lot dessous, sur la carte.
- **Silures :** ceux du bac dessiné, et aucun autre.
- **Une seule vue vit :** dans une liste, seul le bac le plus proche du milieu bouge ; les autres et l'en-tête attendent (`rememberWaterClock(running = false)`). Un bac qui reprend la main repart d'où il en était.
- **Tokens :** `comp.waterHeader`, `scenery.header`, `scenery.tankOnWater`.

## Non vérifié à ce stade

- Disponibilité dans Material3 1.5.0 (Compose Multiplatform 1.13) de `FloatingToolbar`, `FloatingActionButtonMenu`, `ButtonGroup` et `MaterialShapes` : **à vérifier au spike M1**. S'il en manque, ils s'écrivent dans `core:designsystem` d'après cette spécification.
- Lecture en toutes lettres des montants par TalkBack en français : dépend du moteur de synthèse ; un `contentDescription` explicite est prévu, son rendu sur un téléphone d'Audrey n'est pas testé.
- Cibles de 56 dp avec des mains mouillées : à observer chez Audrey (M2).
- `WaterChoice` : la Dynamique n'est vue qu'en **aperçu simulé** (fond d'écran d'exemple `#6E5A8A`). La lecture des rampes `system_accent1` et `system_neutral1`, puis leur régénération en Kotlin, sont à éprouver sur un vrai Android 12+ en M1. Le fondu global au changement de palette n'est pas mesuré sur un téléphone d'entrée de gamme.
- Graphiques (§13) : Vico 3.4.0 compile avec CMP 1.13 et Kotlin 2.5.0 (ADR-001), le résumé TalkBack et la vue en tableau sont joués en test sur JVM. Restent à voir : le repère au toucher et le tracé progressif sur un vrai téléphone, la lecture du résumé par TalkBack lui-même, et le contraste de la bande sur l'écran d'Audrey au soleil.
- La navigation au clavier par flèches dans le choix des couleurs n'est pas encore jouée dans les maquettes HTML (seulement Tab, puis Entrée).
- Recherche unique (§9) : le classement et la tolérance aux fautes sont joués dans la maquette sur un index d'une cinquantaine d'entrées. Leur coût sur un vrai index Room (plusieurs milliers de ventes) n'est pas mesuré ; une table FTS4 est l'hypothèse à éprouver en M1.
- Aide (§11) : les onze articles de la maquette sont des exemples, ni relus par Audrey ni traduits.
- Apparence (§12) : les accords autres que Pisca sont chargés depuis Google Fonts dans la maquette. Dans l'app, ils sont embarqués, et leur poids après sous-ensemble n'est pas encore mesuré (`identite.md` §6.1).
