# Catalogue des golden tests

Les exemples chiffrés des sources deviennent des tests de référence des moteurs (`core:domain`, 100 % de couverture, annexe §3.2).
**Règle** : si un test diverge, le calcul est faux ou la source a été mal lue. **On enquête avant de modifier le test.**

Le 2026-12-09, chaque cas ci-dessous a été **recalculé** à partir des formules et des hypothèses de la source (script Python en phase 1). Les écarts trouvés sont signalés. Le 2026-12-10, G7 et G8 ont été recalculés en arithmétique exacte (fractions), avec la règle d'arrondi ci-dessous, après le rapport de revue de la phase 1. Le même jour, G1.5, G1.6, G1.9, G1.10 et G1.11 ont été recalculés **à partir des clés du pack 2.1.0** (`ration.blend`, ADR-012 accepté), en fractions exactes, et G1.6b et G1.12 ont été ajoutés.

## Conventions
- Montants en entiers XAF (unités mineures, 0 décimale).
- **Règle d'arrondi : un seul arrondi, au franc, sur chaque montant affiché ou enregistré.** Les calculs intermédiaires restent exacts (rationnels ou `BigDecimal` sans arrondi) : l'amortissement (226 000 / 6 = 37 666,67 F), le divers de 3 % et l'IGS du cycle n'ont pas d'arrondi propre. Le demi-franc s'arrondit en s'éloignant de zéro (`RoundingMode.HALF_UP`). Un poste affiché seul, par exemple l'amortissement « 37 667 », est arrondi pour l'affichage, mais c'est la valeur exacte qui entre dans le total.
- **Tolérance : 0 F partout**, grilles comprises. Les écarts de 1 F avec les grilles de C §1.5 venaient d'un arrondi intermédiaire de l'amortissement à 37 667 F ; avec la règle ci-dessus, chaque cellule est exacte.
- Poids en grammes (`Long` ou `Double` borné : ce ne sont pas des montants) ; biomasse en kg, arrondie à 0,1 kg à l'affichage seulement.
- Les tests ne lisent jamais l'horloge réelle : la date est injectée.

## G1 — RationEngine : table FAO (A §0.3)
| # | Entrée | Attendu | Note |
|---|---|---|---|
| G1.1 | Pour chaque température (16 à 32 °C) et chaque point d'appui de poids (5,5 ; 17,5 ; 37,5 ; 75 ; 200 ; 550 g) | La valeur exacte de la table (54 cas) | Points d'appui |
| G1.2 | W = 200 g, T = 28 °C | 3,5 % | Exemple de 05 §6 : « 1 000 poissons de 100-300 g à 28 °C → 3,5 % » |
| G1.3 | W = 375 g (milieu de 200 et 550), T = 28 °C | Interpolation linéaire en poids entre 3,5 et 3,1 → 3,3 % | Choix d'interpolation : à figer par ADR (linéaire ou en log du poids) ; le test suit l'ADR |
| G1.4 | W = 200 g, T = 27 °C | Milieu de 3,2 et 3,5 → 3,35 % | Interpolation en température |
| G1.5 | W = 600 g, T = 28 °C | **2,930952… %** (= 1231/420), raccord de l'ADR-012 : α = 1/7, FAO 3,1 %, terrain 23/12 % | Avant l'ADR-012 : 3,1 % (bord de table FAO jusqu'à 800 g) |
| G1.6 | W = 900 g, T = 28 °C | 1,5 % (fin du raccord : table de terrain seule) | ADR-012 : `ration.blend.toG` |
| G1.6b | W = 900 g, T = 26 °C | **1,354839… %** (= 42/31 : 1,5 × 2,8 / 3,1) | Ajustement de la table de terrain à la température (`ration.blend.fieldReferenceC`) |
| G1.7 | T = 34 °C | Ligne 32 °C, plus l'alerte température | Hors bornes |
| G1.8 | T = 15 °C | Ligne 16 °C, plus « alimentation très réduite » | Hors bornes |
| G1.9 | **Exemple de 05 §8** : N = 238, W = 600 g, T = 28 °C, k = 1, 2 repas | Biomasse 142,8 kg ; **4,19 kg/j** (4,1854) ; **2,1 kg par repas** (2,0927, arrondi d'affichage) ; granulé 6 mm | ADR-012 : 142,8 × 1231/420 % = 4,1854 kg. Avant : 4,43 kg/j et 2,2 kg par repas |
| G1.10 | Même cas, mode économie (k = 0,75) | **3,14 kg/j** (3,13905) | Avant l'ADR-012 : 3,32 kg/j |
| G1.11 | Boîte de 180 g, repas de G1.9 (2,0927 kg) | 11,63 boîtes → affichage **« 11,5 boîtes »** | Règle de l'ADR-006 §4 : demi-boîte la plus proche, le demi vers le haut. 05 §8 affichait « 12 boîtes » avec l'ancienne ration |
| G1.12 | Pour tout W de 300 à 1 500 g, à 26 et 28 °C | `|pct(W + 7) − pct(W)| / pct(W) ≤ 3 %` (maximum calculé : 2,63 %) | Continuité du raccord (ADR-012) ; avant, −52 % au passage de 800 g |

## G2 — FcrCalculator (A §0.6-0.7)
| # | Entrée | Attendu |
|---|---|---|
| G2.1 | **Oladele** : 500 juvéniles à 6 g (3 kg), 551,07 kg d'aliment, 498,75 kg produits | IC = 551,07 / 495,75 = **1,1116** (≈ 1,11) |
| G2.2 | IC = 1,2 / 1,4 / 1,7 | Classes bon / moyen / mauvais (seuils 1,2 et 1,6 du pack) |
| G2.3 | Période avec morts retirés et ventes | Le dénominateur inclut B_morts et B_vendue |

## G3 — GrowthModel (A §0.4)
| # | Entrée | Attendu |
|---|---|---|
| G3.1 | Courbe terrain, jours 0, 14, 28… 168 | Les 13 points exacts de la source |
| G3.2 | Courbe terrain, jour 7 | 6 × exp(ln(22/6)/2) = **11,49 g** (interpolation par taux de croissance spécifique) |
| G3.3 | Poids visé 500 g, courbe terrain | Atteint entre le jour 98 (425 g) et le jour 112 (513 g) : jour ≈ 110,1 |
| G3.4 | Courbe optimale, poids visé 500 g | Jour ≈ 76 (A §0.4 : « environ 76 jours ») |
| G3.5 | Pesée à 700 g au jour 126 (courbe : 605 g) | Recalage : la suite part de 700 g ; date du poids cible avancée |

## G4 — StockEstimator (A §0.1, 05 §8)
| # | Entrée | Attendu |
|---|---|---|
| G4.1 | **Reprise de 05 §8** : N0 = 300, morts 22, vendus 40 | N = **238** ; la fourchette contient 238 |
| G4.2 | Même cas, sans comptage depuis le départ | Fourchette plus large que G4.3 |
| G4.3 | Même cas, avec un comptage total de 236 il y a 2 jours | N = 236 ; fourchette resserrée |
| G4.4 | Reprise : morts + vendus > N0 (égal à N0 : accepté) | Refus (erreur de validation) |
| G4.5 | Mortalité par défaut sur 200 jours | Survie = (1 − 0,0005)^200 = 0,9048. Le taux exact pour 90 % serait 0,000527 ; le pack l'arrondit à 0,0005 (voir sa note) |
| G4.6 | Saisie au jour le jour : N0 = 300, morts 22, vendus 279 | Central 0, min 0, max 1, signal « comptage conseillé » |
| G4.7 | Même cas, puis comptage total de 3 | N = 3, fourchette nulle, plus de signal |
| G4.8 | N0 = 300, morts 22, vendus 278 | N = 0, fourchette nulle, pas de signal |
| G4.9 | N0 = 140, aucun événement, 100 jours | 140 × 0,0005 × 100 = 7 exactement : min = 140 − 7 = **133** (pas 132) |
| G4.10 | N0 = 141, aucun événement, 100 jours | 7,05, juste au-dessus de 7 : le plafond monte à 8, min = **133** |
| G4.11 | « 150 à 200 », rien d'autre (CA-10.6) | min 150, central 175, max 200 |
| G4.12 | « 150 à 200 », 100 jours | 142, 175, 200 |
| G4.13 | « 150 à 200 », 180 vendus | 0, 10, 20, signal « comptage conseillé » |
| G4.14 | « 150 à 200 », 210 vendus | 0, 0, 10, signal |
| G4.15 | « 150 à 200 », 160 comptés en partie, puis 30 vendus | 130, 150, 170, pas de signal |
| G4.16 | « 150 à 200 », 160 comptés en partie au jour 100, le jour même | 160, 180, 200, pas de signal |
| G4.17 | Comptage total de 100, comptage partiel de 120, puis 5 vendus | 115, 115, 115, signal |
| G4.18 | Effectif inconnu, 160 comptés en partie, puis 30 vendus | Inconnu, « au moins 130 » |
| G4.19 | « 150 à 200 », 160 comptés en partie au jour 100, lecture au jour 200 | 160 − ⌈8⌉ = **152**, 180, 200, pas de signal |
| G4.20 | Même cas, avec 30 vendus au jour 150 | 130 − ⌈6,5⌉ = **123**, 150, 170, pas de signal |

G4.4 porte sur la reprise saisie en totaux ; G4.6 à G4.8 sur la saisie au jour le jour, où une vente ou des morts au-delà de l'estimation ne sont jamais refusés (ADR-006 §5). Ces quatre lignes viennent de la décision de la coordination du 2026-12-26, prise en l'absence du fondateur, à revoir par lui.

G4.11 à G4.20 sont le tableau de l'ADR-006 §5 (effectif approximatif, inconnu, et comptages). Sauf mention contraire, tout se passe le même jour.

G4.9 et G4.10 gardent le plafond de l'ADR-006 §5 exact : le taux se lit comme le décimal écrit dans le pack et le produit se calcule en entiers. En virgule flottante, 140 × 0,0005 × 100 vaut 7,000000000000001 et le plafond rendrait 8 (revue de la #27).

Le modèle d'incertitude (largeur de la fourchette selon les jours écoulés depuis le dernier comptage ou la dernière pesée) est fixé par ADR en phase 3. G4.2 et G4.3 testent l'ordre (plus large, plus étroite) ; les valeurs exactes seront ajoutées avec l'ADR.

## G4bis — Jumeau du bac, reprise de CA-10.2 (05 §8, ADR-006 §5)

Date du jour injectée **2026-12-09** (celle de G6.2) ; jour 142 du cycle depuis le 20 juillet. Courbe terrain, SpeciesPack 2.3.0.

| # | Entrée | Attendu |
|---|---|---|
| G4bis.1 | 300 alevins le 20 juillet, 22 morts et 40 vendus repris, aucun comptage | N = **238**, min 221 (⌈238 × 0,0005 × 142⌉ = 17), max 238 |
| G4bis.2 | 600 g estimés aujourd'hui, sans poids individuels | 600 g, de 540 à 660 (± `weighing.defaultSpreadPct`) |
| G4bis.3 | Biomasse, produit des bornes | **142 800 g** (« environ 143 kg »), de 119 340 à 157 080 g |
| G4bis.4 | Valeur sur pied à 2 300 F/kg, un seul arrondi | **328 440 F**, de 274 482 à 361 284 F |
| G4bis.6 | Date prévue à 800 g (`harvest.defaultTargetWeightG`) | 600 g au jour 142, soit 16,7 jours de retard sur la courbe ; 800 g au jour 176,2 → **12 janvier 2027** |
| G4bis.7 | Alevins pesés à **4 g au jour 0**, sous le premier point de la courbe (6 g), sans poids individuels | Calcul à la main : SGR du premier segment ln(22 / 6) / 14 = 9,2806 %/j ; 6 g rejoints en ln(1,5) / 0,092806 = 4,369 jours ; jour 60 = jour 55,631 de la courbe, entre (42 ; 90) et (56 ; 184) : 90 × exp(ln(184 / 90) × 13,631 / 14) = **180,56 g**, de 54,17 à 306,96 g (± 70 %), signal « trop ancienne ». Au jour 4 : 5,80 g, signal « sous la courbe » |
| G4bis.8 | Les alevins de G4bis.7, mis en charge le 20 juillet, poids visé 800 g | Calcul à la main : 800 g au jour 159,498 de la courbe, 154 + 14 × ln(800 / 744) / ln(895 / 744) ; plus les 4,369 jours pour rejoindre 6 g : jour du cycle 163,867 → 164 → **31 décembre 2026**. La date se lit sur la même courbe que le poids |
| G4bis.9 | Les mêmes alevins le jour de la mise en charge, poids visé 3 g ; puis un lot pesé 900 g au jour 150, poids visé 800 g | La courbe seule donne une date passée : ln(3 / 4) / 0,092806 = −3,1 jours → 17 juillet. Le poids estimé du jour atteint déjà le poids visé : **déjà atteint**, sans date. De même pour le lot de 900 g, le jour de la pesée et après |
| G4bis.10 | Lot dit à **15 g** à la mise en charge, aucune pesée, jour 28 | Calcul à la main : 15 g au jour ln(15 / 6) / 0,092806 = 9,873 de la courbe ; jour 37,873, entre (28 ; 55) et (42 ; 90) : 55 × exp(ln(90 / 55) × 9,873 / 14) = **77,84 g**, de 58,38 à 97,30 g (± 25 %), base « courbe » |
| G4bis.11 | Lot dit à **4 g** à la mise en charge, aucune pesée, jour 28 | 6 g rejoints en 4,369 jours ; jour 23,631, entre (14 ; 22) et (28 ; 55) : 22 × exp(ln(55 / 22) × 9,631 / 14) = **41,32 g**, de 30,99 à 51,65 g |
| G4bis.12 | Lot sans poids dit, aucune pesée, jour 28 | La courbe du pack : **55 g**, de 41,25 à 68,75 g |

05 §8 annonce « environ 329 000 F » : 143 kg × 2 300, sur une biomasse déjà arrondie. La règle d'un seul arrondi (ADR-006 §4) donne 328 440 F, retenu par la coordination en l'absence du fondateur.

Le coût engagé reste hors du golden (même décision). 05 §8 annonce « 239 000 F », dont 63 500 F sans leur ventilation entre alevins et autres dépenses, et le prix d'un alevin n'est donné nulle part. Pour l'ajouter, il manque : le prix d'un alevin de 6 g, le détail des 63 500 F, et si les 9 sacs à 19 500 F (175 500 F) en font partie. Le calcul lui-même (alevins × prix + sacs × prix + autres) a son test unitaire, sans valeur du cas.

## G5 — Densité (A §0.8)
| # | Entrée | Attendu |
|---|---|---|
| G5.1 | 300 poissons, survie 0,9, 500 g visés, D_max 40 kg/m³ | Biomasse finale 135 kg ; volume conseillé **3,375 → « 3,4 m³ »** |
| G5.2 | Bac de 4 m³, 142,8 kg | 35,7 kg/m³ (le prototype affiche « 36 / 40 ») |

## G6 — FeedForecaster (A §0.6)
| # | Entrée | Attendu |
|---|---|---|
| G6.1 | Oladele : 500 poissons depuis 6 g, courbe terrain, 24 semaines, survie 95 % | **Écart ouvert : 825,8 contre 551 kg.** Méthode 1 (ration jour par jour) : 825 753 g ; méthode 2 (production 425 430 g × `fcr.target` 1,2) : 510 516 g ; besoin affiché de 510,5 à 825,8 kg, avec le signal « indice implicite au-dessus de `fcr.bad` » (1,94 > 1,6). Pas de tolérance élargie : les deux nombres sont figés en non-régression, l'écart se tranche à la porte de M2 |
| G6.1b | Même cas, table de terrain, proposée depuis le 2026-12-28 | **Écart réduit, toujours ouvert : 611,7 contre 551 kg** (+11 %). Méthode 1 : 611 714 g, dont 525 830 g au granulé de 6 mm ; méthode 2 inchangée ; besoin affiché de 510,5 à 611,7 kg, indice implicite 1,44, sans signal. Figé en non-régression, sans tolérance |
| G6.2 | Date du jour injectée **2026-12-09**. Stock 21 kg de 6 mm, consommation 4,4 → 4,9 kg/j. Paramètres **surchargés** : `supplierLeadDays = 2`, `safetyDays = 1` (R2) (exemple du prototype) | Rupture le 14 décembre, commande avant le 11 décembre (14 − 2 − 1) ; besoin de 62 kg jusqu'au 22 décembre → 41 kg → **3 sacs de 15 kg** |
| G6.2b | Même cas, avec les valeurs du pack (`safetyDays = 7`, `supplierLeadDays = 2`) | Date limite le 5 décembre, déjà passée le 9 : R2 se déclenche à l'ouverture avec « commande aujourd'hui » |
| G6.3 | Sacs = ceil((besoin − stock) / poids du sac) | Arrondi supérieur à chaque granulé |

G6.1, causes de l'écart (décision de la coordination du 2026-12-26, en l'absence du fondateur, à revoir par lui) :
- la ration du pack, mélange FAO raccordé par l'ADR-012, nourrit au-dessus de la table d'Oladele dès le granulé de 6 mm : l'indice implicite y vaut 2,23, contre 0,95 à 1,04 sur les granulés de 2 à 4,5 mm ;
- la courbe terrain finit à 895 g au jour 168, pas à 1,05 kg : la production est plus faible que chez Oladele pour une ration comparable ;
- l'indice implicite de la méthode 1 sur tout le cycle, 1,94, dépasse `fcr.bad` (1,6) : les deux sources ne décrivent pas le même bac.

**Décision de la Coordination du 2026-12-28, à revoir par le fondateur :** l'app propose la table de terrain à qui n'a pas choisi ; la table mélangée reste au choix. G6.1 garde ses nombres pour elle. La carte « au-dessus de la référence » compare à la table mélangée, ou à la table du bac quand elle donne plus (alevins de quelques grammes, G12.34). L'écart avec Oladele reste écrit ici, sans tolérance, mais il ne bloque plus la porte de M2 : le défaut vient d'une source du pack et reste modifiable (`jalons.md`).

Ni les valeurs des tables ni la formule de l'ADR-012 ne changent pour G6.1. Sacs, rupture et date de commande restent sur la méthode 1 ; la méthode 2 ne sert qu'à la fourchette du besoin jusqu'à la récolte.

G6.2 se lit le soir : le moteur reçoit « reste à servir aujourd'hui » par granulé, et G6.2 le donne à zéro. Le matin, la ration du jour compte : avec 4,4 kg encore à servir, rupture le 13 décembre, commande avant le 10, besoin de 66 150 g, 4 sacs (même décision).

## G7 — CostEngine et TaxEngine (C §1.2-1.5) — le cas central

Hypothèses de C §1.2 :
- kg vendus = N × 0,9 × 0,8 ;
- kg d'aliment = (kg vendus − N × 0,01) × IC ;
- divers = 3 % de la somme des charges hors IGS ;
- **IGS = barème annuel appliqué au chiffre d'affaires × 2 cycles, divisé par 2**.

| # | Cas | CA | Charges | Résultat | Coût de revient / kg | IGS du cycle |
|---|---|---|---|---|---|---|
| G7.1 | **300 poissons, base** (IC 1,3 ; aliment 1 300 F ; vente 2 300 F) | 496 800 | 488 426 | **+8 374** | **2 261** | 15 000 (classe 2) |
| G7.2 | 1 000 poissons, base | 1 656 000 | 1 759 634 | −103 634 | 2 444 | 75 000 (classe 6) |
| G7.3 | 5 000 poissons, base | 8 280 000 | 8 350 435 | −70 435 | 2 320 | 250 000 (classe 8) |
| G7.4 | **300 poissons, bien géré** (IC 1,15 ; 1 200 F ; 2 500 F) | 540 000 | 425 415 | **+114 585** | **1 970** | 20 000 (classe 3) |
| G7.5 | 1 000 poissons, bien géré | 1 800 000 | 1 532 931 | +267 069 | 2 129 | 75 000 (classe 6) |
| G7.6 | 5 000 poissons, bien géré | 9 000 000 | 7 216 920 | +1 783 080 | 2 005 | 250 000 (classe 8) |

**Barème** : celui du `CountryPack` CM 2.0.0 (barème de la DGI, brochure de mars 2025, valable en 2025-2026 ; source de grade `primary`, lue sur lefisk.cm ; `conformite-cameroun.md` §1.2), sans CGA. Le test lit le barème dans le pack et enregistre sa version.

**Contrôle de cohérence avec la source** : avec le barème de la recherche C (IGS 10 000 ; 62 500 ; 350 000), le même modèle retrouve **exactement** les six lignes de C §1.3-1.4 (483 426 ; 1 747 134 ; 8 450 435 ; 425 415 ; 1 520 431 ; 7 316 920). Le modèle de calcul est donc validé ; seules changent les valeurs d'IGS. Ce cas « barème C » est gardé comme test de non-régression du modèle, avec un pack de test.

**Grille de sensibilité, 300 poissons, scénario de base** (résultat du cycle en F ; vente 2 300 F/kg, donc IGS 15 000, classe 2, constant sur la grille ; le scénario « bien géré » vendu à 2 500 F/kg relève, lui, de la classe 3 et d'un IGS de 20 000). Tolérance 0 F (voir Conventions).

| IC \ prix de l'aliment | 700 | 1 000 | 1 300 | 1 600 |
|---|---:|---:|---:|---:|
| 1,1 | +210 213 | +137 814 | +65 416 | −6 983 |
| 1,3 | +179 498 | +93 936 | +8 374 | −77 188 |
| 1,6 | +133 427 | +28 119 | −77 188 | −182 495 |
| 2,0 | +71 997 | −59 637 | −191 271 | −322 905 |

**Effet du prix de vente** (scénario de base ; l'IGS est recalculé, car la classe change avec le CA) :

| Prix de vente | 300 | 1 000 | 5 000 |
|---|---|---|---|
| 2 000 F/kg | −56 426 (IGS 15 000) | −319 634 (75 000) | −1 150 435 (250 000) |
| 2 500 F/kg | +46 574 (20 000) | +40 366 (75 000) | +649 565 (250 000) |
| 2 800 F/kg | +111 374 (20 000) | +256 366 (75 000) | +1 479 565 (500 000) |

**Conséquence** : G7 est un **test d'intégration CostEngine + TaxEngine**. Un cas de franchissement de classe est obligatoire (300 poissons de 2 300 à 2 500 F/kg : classe 2 → 3).

**Survie de 70 %** (C §1.5 ; kg vendus = N × 0,7 × 0,8, mêmes charges fixes, aliment recalculé) :

| Cas | Source C | Modèle, IGS de C | Modèle, barème du pack | Modèle, IGS nul |
|---|---:|---:|---:|---:|
| 300 poissons (168 kg) | 2 352 | 2 380 (IGS 10 000) | **2 410** (IGS 15 000, classe 2) | 2 321 |
| 5 000 poissons (2 800 kg) | 2 456 | 2 521 (IGS 350 000) | **2 485** (IGS 250 000, classe 8) | 2 396 |

L'écart avec la source reste **non expliqué**, et aucune variante simple ne le comble (avec un IGS nul, 300 poissons donnent 2 321 = 389 872 / 168, et non 2 352). Cas `pending` : le test retiendra 2 410 et 2 485 une fois l'hypothèse de C sur les kg d'aliment clarifiée en phase 3.

## G8 — CashflowForecaster (C §1.6)
| # | Entrée | Attendu |
|---|---|---|
| G8.1 | 300 poissons, base, courbe 10 → 40 → 110 → 230 → 400 → 600 → 800 g. **Sorties comprises : alevins, aliment, énergie et eau, prophylaxie** (pas de main-d'œuvre salariée à 300) | Cumul fin de mois : −29 000 ; −47 705 ; −85 508 ; −146 210 ; −228 543 ; −321 947 ; **−411 970** ; après la vente et le transport des ventes +74 830 |
| G8.2 | Sacs de 15 kg par mois | 0,8 ; 1,7 ; 2,9 ; 4,0 ; 4,6 ; 4,4 |
| G8.3 | Mois le plus tendu | Mois 6 |
| G8.4 | Même cas, **avec** le divers de 3 % et l'IGS du cycle | Après la vente : **+46 041** F (= résultat G7.1 + amortissement exact : 8 374 + 37 666,67, arrondi une fois). La répartition mensuelle de l'IGS suit ses échéances trimestrielles (R27) ; elle est fixée en phase 3 avec le moteur |

**Ce que G8.1 exclut** (reconstitution du rapport de revue) : l'amortissement, qui n'est pas une sortie ; le divers de 3 % ; l'IGS ; le transport des ventes, payé au moment de la vente. Ainsi 483 426 (total de C) − 37 667 (amortissement) − 13 789 (divers) − 10 000 (IGS de C) − 10 000 (transport) = **411 970** = 29 000 + 359 970 + 18 000 + 5 000. Puis 496 800 − 411 970 − 10 000 = **+74 830**. Le chiffre ne dépend pas du barème IGS, et reste donc valable avec le pack.

La répartition mensuelle exacte de l'aliment et de l'énergie dans C §1.6 doit être reconstituée en phase 3 (premier calcul) ; le test d'arrivée (−411 970) fait foi.

## G9 — Santé (A §4.2, 05 §4.F)
| # | Entrée | Attendu |
|---|---|---|
| G9.1 | Bain à 2 %, 200 L | **4 kg** de sel, 60 min, 3 jours (adultes) |
| G9.2 | Bain à 2 %, bac de 3 200 L | 64 kg (et suggestion du fût) |
| G9.3 | Alevins, 50 L | 750 g (1,5 %), 20 à 30 min |
| G9.4 | Tous les textes affichés (FR et EN) | Aucun terme de la liste noire du pack |

## G10 — Mortalité (A §4.3)
| # | Entrée | Attendu |
|---|---|---|
| G10.1 | 300 poissons, 4 morts en un jour | Alerte (> 3 morts/jour pour 300 ; > 0,5 %/jour) |
| G10.2 | 300 poissons, 7 morts en un jour | Crise (> 2 %/jour) |
| G10.3 | Coût d'un mort au jour 142 (05 §2 : « −1 450 F ») | Alevin + aliment consommé par poisson à date. La valeur exacte dépend des données ; on teste la formule |

## G12 — Plan de repas (US-20, US-20b, US-22 à US-24, règle A11)

Cas de base : 238 poissons de 600 g, eau à 28 °C (G1.9 : 4 185,4 g/j). Date du jour injectée **2026-12-09**. Grammes entiers, un seul arrondi par repas. Prix de l'aliment : 1 300 F/kg (sac de 15 kg à 19 500 F). La table du bac est la table mélangée, choisie ; G12.17 et G12.31 à G12.34 disent la leur.

| # | Entrée | Attendu |
|---|---|---|
| G12.1 | Ration calculée (CA-20.3) | 08:00 et 17:30, **2 093 g** chacun (4 185,4 / 2), granulé 6 mm |
| G12.2 | Même cas, aucun relevé d'eau (CA-20.4) | 26 °C : 142 800 × (6/7 × 2,8 + 1/7 × 23/12 × 2,8/3,1) % = 3 780,4 g/j, **1 890 g** par repas, signal « température supposée » |
| G12.3 | « À satiété », horaires d'Audrey, sans historique (CA-20b.2) | 07:00, 11:00, 15:00, 19:00 ; **1 046 g** proposés (4 185,4 / 4), « à ajuster » |
| G12.4 | « À satiété », la veille : 2 070, 1 980, 2 160 et 1 890 g (CA-20b.3) | Les mêmes quantités, repas par repas ; référence du jour 4 185 g |
| G12.5 | 2 070 g, boîte de 180 g, ± une demi-boîte | 2 160 et 1 980 g ; jamais sous zéro |
| G12.6 | Appétit (CA-22.2) : « vite » 1, 2, 3 et 4 repas de suite ; « reste » 1 et 10 fois | k = 1 ; 1,1 (**2 302 g**) ; 1,1 ; 1,2 (1,21 borné, **2 511 g**) ; 0,9 (**1 883 g**) ; 0,5 (borne, **1 046 g**) |
| G12.7 | « N'a pas mangé » la veille (CA-22.3) | Ration calculée : **1 046 g** par repas, 2 093 g le surlendemain. « À satiété » : 2 070 g → **1 035 g**, puis 2 070 g de nouveau, pas 1 035 |
| G12.8 | Mode économie (CA-23.1) | **1 570 g** par repas (3 139,05 / 2) ; économie par semaine : 1 046,35 × 7 = **7 324 g**, **9 521 F** |
| G12.9 | Pêche le 12 décembre à 08:00 (CA-24.1) | Le 11, repas de 08:00 servi (24 h pile), celui de 17:30 à zéro ; le 12, 08:00 à zéro et 17:30 servi. Sans heure connue : 11 et 12 décembre à zéro, le 10 servi |
| G12.10 | A11, référence 4 185 g/j, seuil 5 231,25 g (CA-20b.4) | 5 232 g trois jours de suite : carte. 5 231 g trois jours, ou 5 232 g deux jours : rien. 5 000 g pour 4 000 g (25 % pile) : rien |
| G12.11 | Écart et enjeu d'A11 sur 7 jours : 4 jours à 4 185 g, puis 3 à 5 232 g | 32 436 − 29 295 = **3 141 g**, **4 083 F** |
| G12.12 | Habitude (CA-20b.3) : 2 070, 1 980, 2 160, 1 890 g. Hier rien de saisi, ou le seul repas de 07:00 oublié | Les quatre quantités de l'avant-veille ; 2 070 de l'avant-veille, puis celles d'hier |
| G12.13 | Aujourd'hui 07:30, 11:00, 15:00, 19:00 au lieu de 07:00 | 2 070 g à 07:30 : même rang, même nombre de repas |
| G12.14 | Refus hier à 07:00, plus aucun repas ce jour-là ; habitude l'avant-veille | 1 035, 990, 1 080, 945 g ; le lendemain, 2 070, 1 980, 2 160, 1 890 g |
| G12.15 | Dernier repas saisi il y a 7 jours ; il y a 8 jours (`meals.habitLookbackDays` = 7) | L'habitude ; la référence, 1 046 g « à ajuster » |
| G12.16 | Pêche prévue hier, repas saisis l'avant-veille | La référence, 1 046 g « à ajuster ». Une vente courante, elle, ne change rien |
| G12.17 | Table de terrain seule (CA-29.1, ADR-012) : 200 g à 28 °C, puis à 26 °C ; cas de base | 121/40 = **3,025 %** ; × 2,8/3,1 = **2,732258… %** ; 23/12 % de 142,8 kg = 2 737 g/j, **1 369 g** par repas (1 368,5) |
| G12.18 | Heures libres (CA-29.2) : première 07:00, toutes les 4 h, dernière 19:00 ; puis dernière 18:00 ; puis dernière 23:00 | 07:00, 11:00, 15:00, 19:00 ; 07:00, 11:00, 15:00 ; 07:00 à 23:00, 5 repas |
| G12.19 | Ration calculée, quatre heures choisies (CA-29.2) | 4 185,4 / 4 = **1 046 g** par repas |
| G12.20 | « Mon pourcentage », 3 %, quatre heures (CA-29.1) | 4 284 g/j, **1 071 g** par repas, même après quatre « vite » et en économie ; le lendemain d'un refus **536 g** (535,5) |
| G12.21 | « Mes quantités », 2 unités par repas, effectif inconnu (CA-29.5) | 2 unités à chaque heure, 1 le lendemain d'un refus ; référence « inconnue : effectif » |
| G12.22 | « À satiété », effectif inconnu (CA-20b.3) : avec, puis sans habitude | Les quantités habituelles ; champ vide, « inconnu : effectif ». Jamais zéro |
| G12.23 | « Ration calculée » et « Mon pourcentage » sans effectif, puis sans poids moyen (CA-29.5) | « Inconnu : effectif » ; « inconnu : poids moyen » |
| G12.24 | Poids d'unité (CA-29.3) : 3 demi-unités de 175 g ; sans poids ; poids daté d'après le repas, puis appliqué au passé | **263 g** (262,5) ; « inconnu : poids de l'unité » ; inconnu, puis 263 g |
| G12.25 | A11 (CA-29.6) en « Mes quantités », 5 232 g trois jours ; seuil réglé à 30 % (5 440,5 g) ; carte coupée ; un des trois jours sans poids d'unité | Carte ; rien à 5 440 g, carte à 5 441 g ; « coupée » ; « inconnue : poids de l'unité » |
| G12.26 | « Je ne sais pas » (CA-29.4) : oui ; non, oui ; non, non, oui ; trois non | « À satiété » ; « Ration calculée » ; « Mes quantités » ; « À satiété » avec l'invitation à compter |
| G12.27 | « À satiété », le nombre de repas change : hier 2 repas de 4 000 g, aujourd'hui 4 | 4 × **2 000 g**, « à ajuster » ; le même partage sans effectif |
| G12.28 | Hier 4 repas, 8 100 g en tout, aujourd'hui 2 | 2 × **4 050 g**, « à ajuster » |
| G12.29 | Hier 2 repas de 2 093 g (4 186 g), aujourd'hui 4 ; 5 demi-unités pour 4 repas | **1 047, 1 047, 1 046, 1 046 g** ; 2, 1, 1, 1 demi-unités : la somme est exacte |
| G12.30 | Hier, un seul des 2 repas saisi, aucun autre jour ; aujourd'hui 4 | Pas de jour complet : la référence, 1 046 g « à ajuster » ; sans effectif, un champ vide |
| G12.31 | Ration calculée, aucune table choisie (G6.1) | Table de terrain : 2 737 g/j, **1 369 g** par repas |
| G12.32 | « À satiété », aucune table choisie, sans historique | **684 g** proposés (2 737 / 4), « à ajuster » ; référence de la carte inchangée, 4 185 g/j |
| G12.33 | A11, sur l'une ou l'autre table du bac | Le seuil de G12.10 : 5 232 g trois jours de suite, carte ; 5 231 g, rien |
| G12.34 | 10 000 alevins de 1 g, 28 °C, « À satiété », aucune table choisie | Terrain 13,5 %, mélangée 10,0 % : **338 g** proposés par repas (1 350 / 4), et référence **1 350 g/j**. Carte à 1 688 g trois jours de suite ; à 1 687 g, rien |

## G11 — Ferme d'Audrey (après le recueil)
Ses chiffres réels (questionnaire `recueil-audrey.md`) deviennent un scénario complet de bout en bout : reprise → jumeau → ration → coût. Ce test part d'une **base vide sans doublure**, avec les vrais dépôts et les vrais cas d'usage (méthode FOYANG). Ajouté dès réception, au plus tard en M2.
