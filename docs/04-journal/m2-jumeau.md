# M2 — Jumeau du bac et prévision d'aliment, en calcul pur

Rien n'est branché sur un écran ni sur la base. Les moteurs sont dans `core:domain` (`engine.twin`, `engine.feed`) et ne dépendent pas de `core:charts`.

## 1. Ce qui est livré

| Partie | Contenu |
|---|---|
| Poids moyen (ADR-006 §5, CA-12.2, CA-10.3) | `WeightEstimator` : pesée prolongée par le SGR de la courbe, recalée ; ± (dispersion + dérive × jours) ; ± 25 % sans pesée ; poids tenu au bout de la courbe, avec `WeightSignal.BeyondCurve` |
| Biomasse et valeur (CA-12.3) | `StandingStock` : produit des bornes ; valeur en unités mineures, un seul arrondi, demi vers le haut ; `MoneyEstimate` |
| Calendrier (CA-12.3) | `CycleCalendar` : jour du cycle (jour 0 à la mise en charge), date au poids cible au jour le plus proche |
| Courbe (CA-12.4) | `GrowthTracker` → `GrowthTrack` : courbe prévue et sa bande, pesées triées, écart en %, pesée à vérifier : ×3 ou ÷3 en 7 jours (PRD §4, la chute en extension) |
| Coût engagé (CA-10.1) | `EngagedCost` : alevins + aliment + autres dépenses, exact |
| Aliment (G6, CA-61.1, CA-61.2) | `FeedPlanner` (méthode 1, A §0.6) ; `FeedNeedEstimator` (méthode 2 : production × `fcr.target`) → `FeedNeed` : les deux besoins, leur fourchette, l'indice implicite de la méthode 1 et `FeedNeedSignal.ImpliedFcrAboveBad` au-delà de `fcr.bad` ; `FeedForecaster`, qui reçoit « reste à servir aujourd'hui » : besoin, manque, sacs, rupture, date limite, « commande aujourd'hui », sur la méthode 1 |
| Packs | SpeciesPack **2.3.0** : `weighing.defaultSpreadPct`, `weighing.sampleConfidenceZ`, `growth.driftPctPerDay`, `growth.curveOnlySpreadPct`, `weighing.implausibleGrowthFactor`, `weighing.implausibleWithinDays`. R2 (délai, marge) lue par `OrderTimingReader` |
| Revue de la #27 | survie à 1,5 refusée, 1 acceptée (test) ; taux non déclaré borné à 9 décimales au chargement ; `ExactDecimal` sans débordement possible (plafond coupé en deux, comparaison de fractions par fraction continue) |

## 2. Golden tests

- **G6.2, G6.2b et G6.3** passent, repris à l'identique, avec « reste à servir aujourd'hui » à zéro (lecture du soir). Le matin, avec 4,4 kg à servir : rupture le 13, besoin de 66 150 g, 4 sacs (testé aussi).
- **G6.1 : écart ouvert, 825,8 contre 551 kg.** Pas de tolérance élargie. Méthode 1 : 825 753 g (28 °C, survie 95 % en mortalité journalière constante). Méthode 2 : production 425 430 g × 1,2 = 510 516 g. Les deux sont figés en non-régression ; l'écart se tranche à la porte de M2 avec les quantités réelles d'Audrey ou l'avis d'un technicien (jalons.md).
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

## 5. Couverture

Moteurs : 100 % des lignes et des branches (Kover, `core:domain`). Gardes R10 et R12 vertes.
