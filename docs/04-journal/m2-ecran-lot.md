# M2, écran E1 : mettre un lot dans un bac

Date : 2026-12-29. US-10 et US-11. Aucun changement de schéma, aucune image de référence existante modifiée.

## 1. Ce qui est livré

- **Un seul écran** pour un lot qui commence ou un lot déjà en cours (`feature:stocking`, `Route.Stocking(tankId)`). La réponse de l'accueil (« un cycle est-il en cours ? ») est proposée d'avance.
- **L'effectif se dit de trois façons** : entre deux nombres, d'après le nombre de départ, ou « Je ne sais pas » (CA-10.6). Aucune n'exige un nombre exact.
- **Le reste est facultatif et replié** : achat, morts, ventes en nombre ou en kilos, sacs, autres dépenses (CA-10.1). La partie s'ouvre seule s'il faut y corriger quelque chose. Repliée mais remplie, elle se résume : « 150 F l'un ».
- **« Ce que Pisca comprend »** se met à jour à chaque lettre : effectif et fourchette, poids total, dépenses, charge prévue à la récolte avec le volume conseillé (CA-10.2, CA-10.3, CA-11.3).
- **Rien n'est écrit à la place de l'éleveur.** Une valeur du modèle est montrée sous le champ (« Vide : Pisca compte avec 800 g ») et n'est jamais enregistrée.

## 2. Où est le calcul

`StockingDesk` (`core:domain`) juge la saisie et la lit avec les moteurs existants ; `StockTank` l'enregistre. Le ViewModel garde les réponses, rien de plus (R5). `StockingChainTest` vérifie sur une vraie base que l'effectif annoncé avant l'enregistrement est celui que l'app relit ensuite du journal, dans les trois façons de le dire et pour un lot neuf.

## 3. Lectures à confirmer

| Point | Lecture retenue | Pourquoi |
|---|---|---|
| Ventes connues en kilos seulement, effectif déduit du départ | Accepté, effectif inconnu ; l'écran dit pourquoi et propose « À peu près » | On ne devine pas un nombre |
| Sacs sans prix, ou prix sans sacs | À corriger | La base garde les deux ensemble ; un prix à zéro mentirait |
| Total des ventes sans nombre ni kilos | À corriger | Une vente a un nombre ou un poids |
| Densité d'un lot déjà en cours | Pas affichée ici | CA-11.3 ne vise que le lot neuf ; la fiche du bac la donnera (CA-12.5) |
| Eau du bac | Toujours comptée comme renouvelée une ou deux fois par semaine | CA-11.3 cite ce maximum ; le bac n'a pas encore ce réglage |

## 4. Dehors, pour la suite

- **Rien n'ouvre encore cet écran** : la liste des bacs (Dev) y mènera.
- **Valeur sur pied** (CA-10.2) : elle attend le prix de vente habituel, qui n'est enregistré nulle part avant M3.
- **Clôturer le lot en place** (CA-11.2) : l'écran le dit, sans bouton, tant que l'écran de clôture n'existe pas.
- **Méthode d'alimentation à la reprise** (CA-20b.1, CA-29.4) : avec E2.
- **Le poids des jeunes à l'achat compte dans le poids annoncé**, comme dans celui que l'app relit ensuite (G4bis.10). Une pesée le remplace.
- Reprise chronométrée en cinq minutes au plus (CA-10.5) : sur téléphone.
- **La saisie se perd si Android ferme l'app pendant le formulaire.** Elle vit dans le `ViewModel` seulement : elle survit à une rotation, pas à la mort du processus. Relevé par la Revue ; à traiter pour tous les longs formulaires.
- **« Il est déjà en cours » reste la réponse proposée même quand la ferme a déjà des lots.** Elle vient de l'accueil (`cycleStarted`). Dès le deuxième lot, mieux vaudrait proposer « Il commence ».

## 5. Les tests mordent

Dix-sept violations volontaires, une à la fois, sur le calcul, l'enregistrement et l'écran. Seize refusées du premier coup. Une a survécu, un prix à l'unité sans nombre compté comme une dépense de zéro : une vérification de plus la refuse.
