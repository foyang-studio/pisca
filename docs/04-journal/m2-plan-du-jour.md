# M2, données, troisième partie : la journée d'un lot et le geste « Nourri »

Date : 2026-12-28. Aucun écran, aucun changement de schéma. Dépend de la partie « réglages du bac ».

## 1. Ce qui est livré

- **`ReadDayPlan`** monte la journée d'un lot depuis la base : effectif, poids moyen, réglages du bac, repas déjà donnés, puis le plan de repas. L'écran et la notification liront la même chose (CA-27.2).
- **`DayPlan`** rend les repas du jour, chacun avec sa place, la quantité proposée, ce qui a été donné et l'appétit noté. Un repas donné qui n'a plus de place au plan, parce que l'éleveur a réduit leur nombre dans la journée, reste visible dans `outsidePlan`.
- **`MarkFed`** est le geste « Nourri » : la quantité proposée en un tap, ou celle que l'éleveur a corrigée. Le repas garde la méthode du bac et la référence du moment. Il se défait par l'événement inverse déjà livré.
- **Sans quantité à enregistrer** (effectif inconnu, aucune habitude), `MarkFed` refuse avec `NoQuantity` : l'écran demandera la quantité.

## 2. Un défaut corrigé dans le plan de repas

Le plan refusait deux repas du même jour à la même heure. Or l'éleveur peut déplacer ses heures dans la journée : avec 7 h et 18 h, il donne le repas de 7 h, puis passe à 6 h, 7 h et 18 h et donne le deuxième, à 7 h aussi. Le plan levait alors une exception, et la journée ne se lisait plus. Un doublon est maintenant un repas de même jour, même heure **et** même rang. Aucun calcul ne change.

## 3. Lectures à confirmer

| Point | Lecture retenue | Pourquoi |
|---|---|---|
| Repas déjà donnés après un changement d'heures | Reconnus par leur rang : le premier repas donné reste le premier | CA-21.4, un repas par lot, jour et rang |
| Horloge du téléphone qui recule | Le poids se lit au jour de la dernière pesée, comme l'effectif | La journée doit rester lisible |

## 4. Temps mesurés

Sur le poste de développement, 15 essais par case, médiane et maximum. **La base de test est en mémoire** : le geste ne compte pas l'écriture sur disque. **Ce n'est pas le téléphone de référence** : ENF-3 reste à mesurer dessus.

| Événements du lot | Lire la journée | Dont journal | Geste « Nourri » |
|---|---|---|---|
| 1 500 | 35 ms, max 46 | 16 ms, max 21 | 15 ms, max 37 |
| 10 000 | 96 ms, max 205 | 47 ms, max 61 | 22 ms, max 33 |

La lecture relit tout le journal du lot. Si le téléphone est trop lent, la suite logique est de ne lire que les repas utiles à l'habitude et à l'appétit.

## 5. Dehors, pour la suite

- Température relevée et pêches prévues : le plan les accepte, rien ne les enregistre encore. La température est celle du pack, et le plan le signale.
- Stock d'aliment décrémenté par « Nourri » (CA-21.1) : avec les produits et le stock.
- Notification (US-27) et branchement dans `AppModule` : avec l'écran « Nourri ».

## 6. Les tests mordent

`DayPlanChainTest` part de la vraie base, sans doublure. Quinze mutations, chacune refusée par un de ses tests : doublon jugé sur l'heure seule, historique oublié, repas annulé ou de la veille montré, repas hors plan perdu ou compté à tort, appétit non rendu, appétit annulé compté, première pesée prise pour la dernière, horloge reculée, lot lu avec le bac d'un autre, quantité corrigée ignorée, zéro enregistré, méthode du bac non reprise, référence oubliée. Deux ont d'abord survécu (la pesée et l'appétit annulé) : un test de plus les refuse.
