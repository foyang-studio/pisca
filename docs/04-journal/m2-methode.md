# M2 : choisir comment nourrir un bac

Date : 2027-01-02. US-29 (CA-29.1, 29.2, 29.4, 29.5 ; CA-29.3 en partie). Aucun changement de schéma.

## 1. Ce qui est livré

- **Un écran par bac**, ouvert depuis sa fiche (« Changer la méthode ou les heures »), `Route.FeedingMethod(tankId)`.
- **Quatre méthodes et « Je ne sais pas »**, qui pose trois questions au plus et dit pourquoi elle propose.
- **Une proposition reste une proposition.** Tant que l'éleveur n'a rien enregistré, l'écran le dit. Enregistrer tel quel est un choix : les heures s'écrivent, et l'app ne parle plus de proposition.
- **Les heures sont libres** : une par une, à la minute près, ou « Remplir la journée » (premier repas, dernier, intervalle). Avec les deux méthodes qui calculent, Pisca peut aussi choisir les heures d'après le poids.
- **Changer de méthode n'efface rien** : ni les heures de l'éleveur, ni ses quantités, ni son pourcentage. Une réponse incomplète d'une autre méthode ne remplace pas celle déjà enregistrée.
- **Un effectif inconnu n'interdit aucune méthode** (CA-29.5) : l'écran dit que Pisca ne proposera pas de quantité.
- Les pièces de formulaire de la mise d'un lot (question, réponse, message, « Quitter sans enregistrer ? ») sont passées dans `core:ui/form` : les deux écrans les partagent.

## 2. Où est le calcul

`FeedingDesk` (`core:domain`) propose, juge et traduit la saisie ; `SaveFeeding` l'enregistre. `FeedingChainTest` vérifie sur une vraie base et le vrai pack que le plan du jour suit la méthode enregistrée.

## 3. Lectures à confirmer

| Point | Lecture retenue | Pourquoi |
|---|---|---|
| Trois « non » à « Je ne sais pas » | « À satiété », avec le geste expliqué | CA-29.4 |
| Changer d'unité | Vide les quantités | Trois bols ne font pas trois kilos |
| Une seule unité par bac à l'écran | Des quantités enregistrées dans une autre unité se montrent vides, à redire | La base en permet plusieurs ; l'écran reste simple |
| Espèce sans modèle | L'écran ne propose rien et le dit | Aucune valeur inventée |

## 4. Dehors, pour la suite

- **Créer, renommer ou peser une unité** (CA-29.3) : l'écran ne montre que celles de la ferme. Sans unité, les quantités se disent en kilos.
- **L'alerte de dépassement** (CA-29.6) : ses réglages existent et sont gardés tels quels, mais la carte n'est affichée nulle part.
- **Proposer l'écran dès la mise d'un lot** : on y va aujourd'hui depuis la fiche du bac.
- La saisie se perd si Android ferme l'app pendant le formulaire, comme pour la mise d'un lot.
- Pas vérifié : Android, TalkBack réel.

## 5. Quatre retouches attendues sur « Aujourd'hui »

À faire à la réunion des écrans, pour ne refaire les images qu'une fois : contraste des repas donnés (4,5:1), « Maintenant » en carte d'eau, trois réponses sur une rangée à 360 dp, vides resserrés.
