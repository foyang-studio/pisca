# M2, données, deuxième partie : réglages d'alimentation du bac et boîte de l'accueil

Date : 2026-12-26. Aucun écran. L'écran « Nourri » en dépend. Le schéma Room passe de la version 2 à la version 3.

## 1. Ce qui est livré

- **`tank_feeding`**, une ligne par bac réglé : heures, rythme (normal ou économie), table de ration, « Mon pourcentage », « Mes quantités », réglages de la carte A11 (CA-29.1, CA-29.2, CA-29.6). La méthode reste sur le bac (`tank.feedingMode`).
- **`ReadTankFeeding`** rend le `TankFeeding` que lit le plan de repas. Un bac jamais réglé suit le pack ; « À satiété » sans heures prend 7 h, 11 h, 15 h et 19 h.
- **La boîte de l'accueil est une unité** (`feeding_unit.measuringBox`), avec son poids en événement. Une ferme enregistrée avant ce lot reçoit la sienne à la première lecture de ses unités.
- **« J'ai une boîte, je ne l'ai pas encore pesée »** : `useMeasuringBox` crée la boîte sans poids. Les repas s'enregistrent en boîtes, leurs grammes attendent le poids. Les écrans d'accueil et de Paramètres viendront après la #43.
- **Une unité peut ne plus servir** (`inUse`) sans que les repas passés perdent leurs grammes.
- **Une unité se renomme.** La boîte n'a pas de nom tant que l'éleveur ne lui en donne pas : l'écran l'appelle « boîte », dans sa langue.

## 2. Lectures à confirmer

| Point | Lecture retenue | Pourquoi |
|---|---|---|
| Réglages d'une autre méthode | Gardés quand l'éleveur en change | Il les retrouve en revenant (CA-29.1) |
| Historique des réglages | Non gardé : un réglage se modifie librement | ADR-006 §1 ; chaque repas porte déjà sa méthode, son rang et son nombre de repas |
| Méthode sans son pourcentage ou ses quantités | Refusée partout : réglages du bac, ajout d'un bac, paramètres de la ferme | Le plan de repas ne pourrait pas la lire |
| Poids de la boîte corrigé dans les paramètres | Vaut à partir de maintenant ; les repas passés gardent leurs grammes | CA-29.3 : l'app propose de l'appliquer au passé, elle ne le fait pas seule |
| Poids de la boîte saisi ou annulé parmi les unités | Écrit aussi sur la ferme (`measuringBoxGrams`), dans la même transaction | Un seul poids, quel que soit l'écran |
| Boîte d'une ferme déjà enregistrée | Reprise à la première lecture des unités, pas dans la migration Room | L'écriture passe par la porte habituelle : rang, outbox et payload sont les mêmes que pour toute unité |
| Boîte retirée dans les paramètres | L'unité et son poids restent : des repas passés s'en servent | Leurs grammes ne doivent pas disparaître |

## 3. Dehors, pour la suite

- `changedFields` dans les lignes d'outbox des entités (ADR-009 §1) : après la fusion du lot de Dev.
- Message de l'écran des paramètres quand une méthode n'est pas réglée. Il ne propose aujourd'hui que « À satiété » et « Ration calculée », qui passent toujours.
- Rappels coupés par bac (CA-25.2), avec les notifications.
- Le plan du jour monté d'un bout à l'autre (effectif, poids, réglages, historique) en un cas d'usage, et le branchement dans `AppModule` : avec l'écran « Nourri ».

## 4. Les tests mordent

Dix-sept mutations, chacune refusée par un test nommé : repas passés changés par une correction de la boîte, poids daté avant le précédent, ferme non alignée sur l'unité, poids propre à un aliment pris pour celui de la boîte, boîte retirée qui revient, qui garde son poids sur la ferme, qui ne se retire pas ou qui n'est pas reprise, ancienne ferme sans boîte, méthode non réglée acceptée par le bac ou par les paramètres, unité inconnue acceptée, méthode du bac non écrite, bac avec lot retiré, lecture sans filtre de ferme, purge incomplète, heures du pack ignorées. La base passe de 1 à 3 sur une vraie ferme de M1, et de 2 à 3 avec une unité pesée.
