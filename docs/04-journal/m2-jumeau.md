# M2 — Jumeau du bac et prévision d'aliment, en calcul pur

Rien n'est branché sur un écran ni sur la base. Les moteurs sont dans `core:domain` (`engine.twin`, `engine.feed`) et ne dépendent pas de `core:charts`.

## 1. Ce qui est livré

| Partie | Contenu |
|---|---|
| Poids moyen (ADR-006 §5, CA-12.2, CA-10.3) | `WeightEstimator` : pesée prolongée par le SGR de la courbe, recalée ; ± (dispersion + dérive × jours) ; ± 25 % sans pesée ; poids tenu au bout de la courbe, avec `WeightSignal.BeyondCurve` |
| Biomasse et valeur (CA-12.3) | `StandingStock` : produit des bornes ; valeur en unités mineures, un seul arrondi, demi vers le haut ; `MoneyEstimate` |
| Calendrier (CA-12.3) | `CycleCalendar` : jour du cycle (jour 0 à la mise en charge), date au poids cible au jour le plus proche |
| Courbe (CA-12.4) | `GrowthTracker` → `GrowthTrack` : courbe prévue et sa bande, pesées triées, écart en %, pesée incohérente (PRD §4) |
| Coût engagé (CA-10.1) | `EngagedCost` : alevins + aliment + autres dépenses, exact |
| Aliment (G6, CA-61.1, CA-61.2) | `FeedPlanner` (méthode 1, A §0.6) et `FeedForecaster` : besoin, manque, sacs, rupture, date limite, « commande aujourd'hui » |
| Packs | SpeciesPack **2.3.0** : `weighing.defaultSpreadPct`, `weighing.sampleConfidenceZ`, `growth.driftPctPerDay`, `growth.curveOnlySpreadPct`, `weighing.implausibleGrowthFactor`, `weighing.implausibleWithinDays`. R2 (délai, marge) lue par `OrderTimingReader` |
| Revue de la #27 | survie à 1,5 refusée, 1 acceptée (test) ; taux non déclaré borné à 9 décimales au chargement ; `ExactDecimal` sans débordement possible (plafond coupé en deux, comparaison de fractions par fraction continue) |

## 2. Golden tests

- **G6.2, G6.2b et G6.3** passent, repris à l'identique.
- **G6.1** : premier calcul **825,8 kg** (28 °C, survie 95 % en mortalité journalière constante), 50 % au-dessus des 551 kg d'Oladele. Le test fige ce chiffre sans valider G6.1 ; la tolérance est à fixer (golden-tests.md le prévoit).
- **G4bis** (nouveau) : CA-10.2 en golden complet, sauf le coût engagé, dont 05 §8 ne donne pas toutes les entrées.

## 3. Lectures à confirmer (envoyées à la coordination)

| Point | Lecture | Pourquoi |
|---|---|---|
| G6.2 : d'où part le plan | Du lendemain : la ration du jour est servie, le stock est ce qui reste | Seule lecture où les trois chiffres tombent juste : 61 750 g du 10 au 22 (« 62 kg »), rupture le 14. En partant du 9, la rupture tombe le 13 et le besoin fait 66 kg |
| Fourchette du poids | Dispersion et dérive s'additionnent | L'ADR nomme deux sources sans dire comment les combiner ; la somme est prudente |
| Bande de la courbe prévue | La courbe du pack à ± `growth.curveOnlySpreadPct` | La courbe prévue est celle sans pesée |
| Pesée incohérente | ×3 ou plus, dans les 7 jours qui suivent une pesée antérieure | PRD §4 ; une chute n'est pas signalée |
| Valeur de CA-10.2 | 328 440 F, pas « 329 000 » | 05 §8 multiplie une biomasse déjà arrondie |

## 4. Les tests mordent

Une mutation par moteur, chacune refusée : dérive retirée (poids), arrondi de la valeur tronqué (valeur), plafond au lieu du jour le plus proche (date, G4bis.6), pesée incohérente neutralisée, plan compté dès aujourd'hui (G6.2 et G6.2b), mortalité ignorée (G6.1, premier calcul), autres dépenses oubliées (coût engagé), délai et marge de R2 inversés, plafond d'`ExactDecimal` en produit direct (débordement), borne de 9 décimales retirée (lecteur).

## 5. Couverture

Moteurs : 100 % des lignes et des branches (Kover, `core:domain`). Gardes R10 et R12 vertes.
