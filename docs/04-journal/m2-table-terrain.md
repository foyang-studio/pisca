# M2 : la table de terrain devient la proposition (écart G6.1)

Date : 2026-12-28. Moteurs et textes seulement : ni base, ni écran. Décisions de la Coordination, **à revoir par le fondateur**.

## 1. Ce qui change

- **Sans choix de l'éleveur, la ration se calcule sur la table de terrain** (`RationTable.Proposed`). La table mélangée de l'ADR-012 reste au choix, avec la même formule et les mêmes nombres.
- **La carte « au-dessus de la référence » garde son seuil** : sa référence (`MealPlan.referenceG`) se lit sur la table mélangée. Le plan calcule donc deux rations, celle qu'il propose et celle qu'il compare.
- **La prévision d'aliment** suit la table donnée à `FeedPlanner`, celle de terrain sans choix.
- **PRD** : le stock d'aliment arrive en M3 (avancé de M4 par le fondateur le 2026-12-29) ; CA-21.1 et CA-27.1 disent ce que M2 ne montre pas.

## 2. Les nombres

500 poissons depuis 6 g, 168 jours, 28 °C, survie 95 %. Oladele : 551 kg.

| Table | Aliment | Écart | Indice implicite |
|---|---|---|---|
| Mélangée | 825 753 g | +50 % | 1,94, avec signal |
| Terrain, proposée | 611 714 g | +11 % | 1,44 |

Les nombres de la table de terrain ont été calculés par un script à part avant d'être figés en test. G6.1 garde les siens. **Ce n'est pas une preuve** : la table de terrain et le cycle d'Oladele ont la même source. L'écart reste écrit, mais ne bloque plus la porte de M2 : aucun critère de sortie n'attend plus les quantités réelles d'Audrey.

**Alevins de quelques grammes** (trouvé par la Revue) : là, la table de terrain donne plus que la table mélangée, 13,5 % contre 10,0 % à 1 g et 28 °C. La carte se déclenchait contre la proposition de l'app, jusqu'à 2 g environ. La référence est donc la plus haute des deux rations, celle de la table mélangée et celle de la table du bac. Au-delà de quelques grammes, rien ne change. Un test parcourt les deux tables, onze poids et dix-sept températures : suivre la proposition ne déclenche jamais la carte.

## 3. Lectures à confirmer

| Point | Lecture | Pourquoi |
|---|---|---|
| Éleveur qui choisit lui-même la table de terrain | La carte compare quand même à la table mélangée, sauf si la sienne donne plus | Une seule règle pour la carte. Avant ce lot, elle suivait son choix |
| Première quantité proposée à satiété, sans historique | Sur la table proposée : 684 g au lieu de 1 046 g par repas dans le cas de base | C'est une proposition ; dès le lendemain, son habitude la remplace |
