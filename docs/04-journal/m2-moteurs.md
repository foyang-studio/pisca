# M2 — Moteurs d'élevage, en calcul pur

Lot du 2026-12-26, branche `m2/moteurs-elevage`. Ration (G1, avec l'ADR-012), indice de consommation (G2), croissance (G3), effectif (G4) et densité (G5). Rien n'est branché sur un écran ni sur la base.

## 1. Ce qui est livré

| Partie | Où | Contenu |
|---|---|---|
| Classes typées du pack | `core:model`, `model.pack` et `model.species` | `PackValue<T>` (ADR-007 §1), `PackStatus`, `PackConfidence` ; `SpeciesParameters` et ses parties : table FAO, raccord, table de terrain, températures, repas, courbes, seuils d'IC, densité, mortalité. `EstimateBasis` (ADR-006 §5) |
| Lecture | `core:packs`, `packs.species` | `SpeciesPackReader` lit un SpeciesPack validé dans ces classes. Un champ absent ou d'un autre type lève `InvalidPackException` au chargement, avec **tous** les chemins fautifs. Jamais de valeur par défaut inventée |
| Moteurs | `core:domain`, `domain.engine.*` | `RationEngine`, `FcrCalculator`, `GrowthModel`, `StockEstimator`, `DensityCalculator`. Aucun accès à Android, à la base ni à l'horloge : la date du jour est un paramètre |
| Arrondi d'affichage | `core:domain`, `domain.rounding` | `RationRounding.halfBoxes` : demi-boîte la plus proche, le demi vers le haut (ADR-006 §4). Rend un nombre de demi-boîtes entier |
| Garde R10 | `konsist` | Aucun littéral numérique dans `core.domain.engine` hors 0, 1 et 100. Liste blanche commentée : `GRAMS_PER_KG` (conversion d'unité) et `midpoint` (milieu de deux valeurs). La garde a ses propres tests |
| Pack | SpeciesPack **2.2.0** | `mortality.undeclaredDailyRate`, HYPOTHÈSE de confiance basse, éditable, 0,0005 (ADR-006 §5). README des packs mis à jour ; vérificateur : 0 erreur |

Types des grandeurs : les poids, pourcentages et biomasses sont des `Double` (des masses, pas des montants : `golden-tests.md`, conventions). Les effectifs sont des `Long`. Aucun montant dans ce lot.

## 2. Golden tests

Les cas G1 à G5 de `golden-tests.md` sont repris **sans en changer un seul**, et tournent sur le SpeciesPack embarqué, lu comme l'application le lit (`RealSpeciesPack`). Ils passent tous, G4.4 et les nouveaux G4.6 à G4.8 compris (§3).

- **G1.12** est calculé et non supposé : écart maximal de 2,63 % sur 7 g, de 300 à 1 500 g, à 26 et 28 °C, au pas de 0,25 g.
- **G3.1** demande les 13 points « exacts ». L'exponentielle rendait 424,99999999999994 g au jour 98. Sur un point de la courbe, le modèle rend donc sa valeur telle quelle.
- **G4.2 et G4.3** ne testent que l'ordre des fourchettes. 05 §8 ne date pas le cas : il est placé au jour 142 du cycle, celui de G10.3. Les valeurs de l'ADR-006 §5 sont vérifiées en plus : 221–238 sans comptage (⌈238 × 0,0005 × 142⌉ = 17), 235–236 deux jours après un comptage de 236.

## 3. Décision sur G4.4 et la vente excédentaire

G4.4 (« Morts + vendus > N0 → refus ») semblait contredire le PRD (« Vente supérieure à l'effectif estimé : autorisée ; l'estimation est recalée »). Sans comptage, c'est le même calcul : N0 = 300, morts 22, central 238 ; une vente de 239 fait 22 + 279 = 301 > 300. Le lot s'est arrêté sur ce cas, et la coordination a tranché le 2026-12-26, **en l'absence du fondateur, qui pourra la revoir** :

- **reprise en cours de cycle** (totaux saisis d'un coup) : le refus reste (`StockEstimator.checkTakeover`, `TakeoverRefusal` porte les nombres du calcul) ; égal à N0 est accepté ;
- **saisie au jour le jour** : jamais de refus. `central = max(0, brut)`, `max = central + excédent`, signal `StockSignal.CountAdvised` tant que l'excédent est positif ; un comptage le remet à zéro. La même règle vaut pour des morts déclarés au-dessus de l'effectif, ce qui étend le PRD.

La règle est écrite dans l'ADR-006 §5 ; l'entrée de G4.4 est précisée et G4.6 à G4.8 sont ajoutés dans `golden-tests.md`. Deux mutations le prouvent : `max = central` fait échouer G4.6, un refus dès l'égalité fait échouer G4.4.

## 3 bis. Hors du lot

- **Fourchette du poids moyen.** L'ADR-006 §5 l'annonce avec deux clés (`weighing.defaultSpreadPct`, `growth.driftPctPerDay`). Elle n'entre dans aucun cas de G1 à G5. Elle part au lot du jumeau, avec ses clés.
- **G6 (prévision d'aliment)** n'est pas dans ce lot : sa tolérance est encore « à fixer en phase 3 ». Lot séparé.

## 4. Les tests mordent

Une mutation par moteur, testée puis annulée :

| Mutation | Résultat |
|---|---|
| Ration : table de terrain sans ajustement à la température | G1.6b échoue |
| IC : ventes hors du dénominateur | G2.3 échoue |
| Croissance : interpolation linéaire au lieu du taux spécifique | G3.2 et G3.5 échouent |
| Effectif : arrondi inférieur des morts non vues | G4.2/G4.3 échoue |
| Densité : survie ignorée | G5.1 échoue |
| R10 : `kEconomy` écrit `0.75` dans le moteur | La garde Konsist échoue, alors que les tests de calcul passent |

La garde R10 a aussi mordu sur du vrai code, à sa première exécution : les deux `/ 2` des milieux de classe. Ils passent par `midpoint`, en liste blanche.

## 5. Couverture et cas limites

- Moteurs et arrondi : **100 % des lignes et des branches** (Kover, `core:domain`). Les seules instructions non couvertes sont les `throw` que le compilateur ajoute aux `when` exhaustifs : du code inatteignable.
- Lecteur du pack (`core:packs`) : chaque erreur a son test, mais pas chaque branche des chaînes `?.` et `?:`. tests.md ne demande 100 % qu'aux moteurs.
- Cas limites couverts :
  - bac vide : ration nulle, effectif 0, volume nul ;
  - poids hors table : au-delà de 2 kg, plafond et « hors table » ; sous 1 g, bord et « hors table » ; hors de la courbe de croissance, `null`, sans extrapolation ;
  - température hors bornes : 34, 40 et 45 °C donnent la ligne de 32 °C et une alerte ; à 16 °C ou moins, « alimentation très réduite ».
- Propriétés :
  - la ration est positive et décroît avec le poids, de 1 g à 2 kg, à cinq températures ;
  - poids et jour sont réciproques sur la courbe ;
  - la fourchette d'effectif ne s'élargit que vers le bas.

## 5 bis. Reprise après la revue (tête `fc4d978`)

**Le plafond du minimum, en arithmétique exacte.** `ExactDecimal` (core:model) lit le taux dans le texte du nombre tel que le pack l'écrit (« 0.0005 » : 5 × 10^−4), jamais en passant par un `Double`, et calcule `⌈N × u × j⌉` en entiers. Pas d'epsilon. G4.9 (140 poissons, 100 jours : min 133) et G4.10 (141 poissons : 7,05, le plafond monte à 8, min 133) entrent dans `golden-tests.md` ; une propriété compare le plafond à l'arithmétique entière sur le balayage de la revue.

**Le même piège ailleurs.** Recherche de chaque arrondi et de chaque comparaison à un seuil dans `core:domain`, avec une sonde contre l'arithmétique exacte (fractions) :

| Endroit | Constat | Suite |
|---|---|---|
| Effectif, `⌈central × u × j⌉` | **Faux** : 659 couples sur N 1 à 5 000 et 1 à 365 jours, tous quand le produit exact est entier | Corrigé : `ExactDecimal.ceilTimes` |
| Indice de consommation, classes « bon » et « mauvais » | **Faux** : des masses en kilos `Double` font un gain inexact. Sur 400 000 tirages en grammes entiers, 39 691 indices exactement égaux à 1,2 ou 1,6 changent de classe (1 278 912 g d'aliment pour 1 065 760 g de gain : 1,2 exactement, 1,2000000000000004 en kilos) | Corrigé : `FcrPeriod` en grammes entiers (comme les événements, ADR-006 §4) ; la classe compare la fraction aliment / gain aux seuils `ExactDecimal`, en entiers. L'indice `Double` ne sert plus qu'à l'affichage |
| Demi-boîtes, `floor(g / boîte × 2 + 0,5)` | Pas de défaut trouvé : 0 écart sur 343 000 rations (biomasses de 1 à 400 kg, six pourcentages du pack, boîte de 180 g). Un demi exact tombe sur `(2n+1)/4` boîtes, représentable en binaire, et la division correctement arrondie le rend exact | Laissé ; les bornes 45, 135, 225 g restent testées. Si la contenance de boîte devient une valeur de pack non entière, à revoir |
| Ration : bornes de température (`> alertAboveC`, `≤ veryReducedAtOrBelowC`) et de poids (plafond, plus petite classe, classes de granulé `fromG ≤ W < toG`, marches de repas) | Pas de défaut : on compare une saisie ou une moyenne à une valeur du pack, deux décimaux arrondis au plus proche ; l'arrondi est monotone, l'égalité est conservée. Un poids moyen issu de grammes entiers divisés par un effectif reste à plus de 1/N g d'une borne entière qu'il n'atteint pas, bien au-delà d'un ulp | Laissé, noté |
| Interpolations (FAO, terrain, courbe, α) | Pas de seuil : fonctions continues, une borne donne la même valeur des deux côtés | Laissé |
| Courbe de croissance, jours | Entiers | Rien à faire |

**R10 étendue à `core.domain` entier.** La constante `RV_BOITE_G = 180.0` de la revue, posée dans `RationRounding`, est refusée. Liste blanche : les deux constantes d'arrondi de `RationRounding` (deux demi-boîtes par boîte, le demi de « demi vers le haut »).

**Ce que les moteurs supposent est refusé au chargement**, par les constructeurs du modèle : `blend.toG > fromG`, axes FAO strictement croissants, classes de terrain croissantes et disjointes, bornes de repas croissantes, taux de mortalité dans [0, 1], survie dans ]0, 1], seuils d'indice `0 ≤ good ≤ bad`, densités maximales positives, seuil « très réduite » sous la table. Un test par règle sur un pack modifié.

**ADR-006 §5 précisé** : le plafond exact ; `max = central + excédent` est une convention d'incertitude, pas une borne ; l'excédent se cumule sans comptage (12 vendus sur 10, puis 3 morts : max 5, testé).

**Remarques de la revue** :
- une température sous la table sans atteindre le seuil « très réduite » prend le bord **avec** l'avertissement `TemperatureBelowTable` ;
- `RationEngine.rate` refuse un poids nul : un lot sans poids n'a pas de ration, l'appelant ne la demande pas (commentaire dans le code) ;
- `GrowthModel` rend `null` hors de la courbe sans dire avant ou après : l'écran comparera au premier et au dernier point de la courbe, que le pack donne. Laissé au lot des écrans.

**Les tests mordent** : plafond en `Double` (G4.9 refusé), classe d'indice en kilos `Double` (le test du seuil exact refusé), contrôle des axes FAO retiré (le test de chargement refusé), `RV_BOITE_G = 180.0` dans `RationRounding` (R10 refusée).

## 6. Pour la fusion

`core/domain/build.gradle.kts` gagne un bloc `jvmTest.dependencies { implementation(project(":core:packs")) }`, pour que les golden tests lisent le vrai pack. La PR #20 ajoute un bloc `jvmTest.dependencies` au même endroit : les deux lignes vont dans le même bloc. Après #20, `core:packs` dépend de `core:domain`. Une dépendance de test seulement, dans l'autre sens, ne fait pas de cycle de tâches : `core:domain` est compilé avant ses tests.
