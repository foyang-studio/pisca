# M2 — Jumeau du bac et prévision d'aliment, en calcul pur

Rien n'est branché sur un écran ni sur la base. Les moteurs sont dans `core:domain` (`engine.twin`, `engine.feed`) et ne dépendent pas de `core:charts`.

## 1. Ce qui est livré

| Partie | Contenu |
|---|---|
| Poids moyen (ADR-006 §5, CA-12.2, CA-10.3) | `WeightEstimator` : pesée prolongée par le SGR de la courbe, recalée ; ± (dispersion + dérive × jours) ; ± 25 % sans pesée ; `WeightSignal.StaleWeighing` à `sampling.reminderDays` jours (R10) |
| Courbe tenue | `HeldCurve` → `WeightReading` : le poids lu au même endroit par le jumeau et le plan d'aliment. Tenu au dernier point au-delà de la courbe (`BeyondCurve`) ; sous le premier point, le SGR du premier segment jusqu'à la courbe (`BelowCurveStart`) ; jamais d'exception |
| Biomasse et valeur (CA-12.3) | `StandingStock` : produit des bornes ; valeur en unités mineures, un seul arrondi, demi vers le haut ; `MoneyEstimate` |
| Calendrier (CA-12.3) | `CycleCalendar` : jour du cycle (jour 0 à la mise en charge), date au poids cible au jour le plus proche |
| Courbe (CA-12.4) | `GrowthTracker` → `GrowthTrack` : courbe prévue et sa bande, pesées triées, écart en %, pesée à vérifier : ×3 ou ÷3 en 7 jours (PRD §4, la chute en extension) |
| Coût engagé (CA-10.1) | `EngagedCost` : alevins + aliment + autres dépenses, exact |
| Aliment (G6, CA-61.1, CA-61.2) | `FeedPlanner` (méthode 1, A §0.6), sur `HeldCurve` : un lot hors de la courbe a son plan, chaque jour porte le signal du poids ; `FeedNeedEstimator` (méthode 2 : production × `fcr.target`) → `FeedNeed` : les deux besoins, leur fourchette, l'indice implicite de la méthode 1 et `FeedNeedSignal.ImpliedFcrAboveBad` au-delà de `fcr.bad` ; `FeedForecaster`, qui reçoit « reste à servir aujourd'hui » : besoin, manque, sacs, rupture, date limite, « commande aujourd'hui », sur la méthode 1 |
| Packs | SpeciesPack **2.3.0** : `weighing.defaultSpreadPct`, `weighing.sampleConfidenceZ`, `growth.driftPctPerDay`, `growth.curveOnlySpreadPct`, `weighing.implausibleGrowthFactor`, `weighing.implausibleWithinDays`. R2 (délai, marge) lue par `OrderTimingReader` |
| Revue de la #27 | survie à 1,5 refusée, 1 acceptée (test) ; taux non déclaré borné à 9 décimales au chargement ; `ExactDecimal` sans débordement possible (plafond coupé en deux, comparaison de fractions par fraction continue) |

## 2. Golden tests

- **G6.2, G6.2b et G6.3** passent, repris à l'identique, avec « reste à servir aujourd'hui » à zéro (lecture du soir). Le matin, avec 4,4 kg à servir : rupture le 13, besoin de 66 150 g, 4 sacs (testé aussi).
- **G6.1 : écart ouvert, 825,8 contre 551 kg.** Pas de tolérance élargie. Méthode 1 : 825 753 g (28 °C, survie 95 % en mortalité journalière constante). Méthode 2 : production 425 430 g × 1,2 = 510 516 g. Les deux sont figés en non-régression ; la suite est dans `m2-table-terrain.md` : l'app propose la table de terrain, et l'écart ne bloque plus la porte de M2.
- **G4bis** (nouveau) : CA-10.2 en golden complet, 328 440 F, un seul arrondi. Le coût engagé reste hors du golden : il manque le prix d'un alevin, la ventilation des 63 500 F et de savoir si les 9 sacs en font partie.

### Indice implicite de la méthode 1 par classe de granulé (G6.1)

Aliment du plan et production sur les jours de chaque granulé, poissons au début de la classe, morts compris.

| Granulé | Jours | Poids | Aliment | Production | Indice implicite |
|---|---|---|---|---|---|
| 2 mm | 0 à 18 | 6 → 28,6 g | 10 669 g | 11 257 g | 0,95 |
| 3 mm | 19 à 34 | 30,5 → 67,9 g | 19 327 g | 18 556 g | 1,04 |
| 4,5 mm | 35 à 61 | 70,4 → 199,3 g | 64 104 g | 63 504 g | 1,01 |
| 6 mm | 62 à 167 | 202,5 → 883,3 g | 731 653 g | 328 378 g | **2,23** |
| Cycle | 0 à 167 | 6 → 883,3 g | 825 753 g | 425 430 g | **1,94** (> `fcr.bad` 1,6) |

L'écart naît au granulé de 6 mm : la ration du pack nourrit à un taux que la courbe terrain ne transforme plus en poids. Sous 200 g, l'indice implicite reste sous `fcr.good`. Ni la table de ration ni l'ADR-012 ne changent pour G6.1.

## 2bis. Revue de la #28 (tête 7e9ad04), décisions de la coordination

| Point de la revue | Fait |
|---|---|
| Plan d'aliment d'un lot sorti de la courbe : exception | Le plan tient le poids du dernier point, avec le signal du jumeau ; ration, rupture et commande calculées. Testé sur les deux sondes de la revue (600 g au jour 142, plan au jour 190 ; 800 g au jour 100, plan au jour 150) et sur un plan qui traverse le jour 168. Le test qui figeait le refus est remplacé |
| Pesée sous le premier point : poids figé | Prolongée au SGR du premier segment, golden G4bis.7 : 4 g au jour 0 → 180,56 g au jour 60 |
| Fourchette loin d'une pesée | Signal « pesée trop ancienne » au délai de R10 (`sampling.reminderDays` = 10, SOURCED), sans nouvelle clé. Fourchette inchangée |
| Porte de M2 | L'écart G6.1 porte aussi sur la ration quotidienne au granulé de 6 mm (jalons.md) |
| Forme | ADR-006 §5 : sept jours compris ; date au poids cible dite « vers le … » |

Preuves par violation : rétablir le refus d'un départ hors de la courbe fait échouer les deux sondes ; figer le poids sous la courbe, ou ne jamais la rejoindre, fait échouer G4bis.7 ; compter la pesée trop ancienne au-delà de 10 jours au lieu de 10 compris fait échouer son test.

## 3. Lectures tranchées par la coordination le 2026-12-26, en l'absence du fondateur, à revoir par lui

| Point | Lecture | Pourquoi |
|---|---|---|
| G6.2 : d'où part le plan | Le moteur reçoit « reste à servir aujourd'hui » ; à zéro, G6.2 ; le matin, la ration du jour compte | Acceptée et rendue explicite. Les deux cas sont testés |
| Fourchette du poids | Dispersion et dérive s'additionnent ; ± 25 % sans pesée ; borne basse jamais sous zéro, sans plafond | Acceptée, écrite dans l'ADR-006 §5. Test à 100 jours |
| Bande de la courbe prévue | La courbe du pack à ± `growth.curveOnlySpreadPct` | La courbe prévue est celle sans pesée |
| Pesée à vérifier | ×3 ou plus, ou ÷3 ou plus, dans les 7 jours qui suivent une pesée antérieure | La chute étend le PRD §4, écrite dans le PRD et l'ADR-006 §5 |
| Valeur de CA-10.2 | 328 440 F, pas « 329 000 » | Retenue : 05 §8 multiplie une biomasse déjà arrondie |
| G6.1 | Écart ouvert, méthode 2 ajoutée, fourchette du besoin | Voir §2 |

## 4. Les tests mordent

Une mutation par moteur, chacune refusée : dérive retirée (poids), arrondi de la valeur tronqué (valeur), plafond au lieu du jour le plus proche (date, G4bis.6), pesée incohérente neutralisée, plan compté dès aujourd'hui (G6.2 et G6.2b), mortalité ignorée (G6.1, premier calcul), autres dépenses oubliées (coût engagé), délai et marge de R2 inversés, plafond d'`ExactDecimal` en produit direct (débordement), borne de 9 décimales retirée (lecteur).

Après les décisions : signal d'indice implicite neutralisé, méthode 2 sur `fcr.bad` au lieu de `fcr.target`, morts retirés de la production, reste du jour ignoré (G6.2 le matin), chute de poids non signalée, borne basse sans plancher à zéro (test à 100 jours). Toutes refusées.

## 4bis. Suite : la date au poids cible sur la courbe tenue

Remarque de la Revue après la fusion de la #28 : `CycleCalendar.dateAtWeight` lit `HeldCurve`, comme le poids et le plan. Des alevins de 4 g arrivent à 800 g le 31 décembre 2026 (G4bis.8) ; G4bis garde le 12 janvier 2027. Violation : sans le prolongement sous la courbe, la date des alevins tombe à `null` et G4bis.8 échoue.

## 4ter. Suite : « déjà atteint » plutôt qu'une date passée

Remarque de la Revue sur la #29, traitée dans le moteur plutôt qu'à l'écran. `CycleCalendar.targetDate` rend un `TargetDate` typé : `Expected` (aujourd'hui ou après), `AlreadyReached` si le poids estimé du jour atteint déjà le poids visé, `BeyondCurve` si la courbe n'y va pas. Des alevins de 4 g visant 3 g sont « déjà atteint », là où la courbe seule donnait le 17 juillet, avant la mise en charge. Un lot pesé 900 g pour 800 g est « déjà atteint » le jour de la pesée et après (G4bis.9). Violation : sans la branche « déjà atteint », trois des quatre tests échouent sur des dates passées (17 juillet, 17 décembre).

## 5. Couverture

Moteurs : 100 % des lignes et des branches (Kover, `core:domain`). Gardes R10 et R12 vertes.
