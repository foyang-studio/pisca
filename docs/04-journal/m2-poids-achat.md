# M2, le poids à l'achat compte

Date : 2026-12-29. Demandé par la Coordination avant l'écran des repas. Aucun changement de schéma : le poids était déjà enregistré avec le lot, rien ne le lisait.

- **Avant :** un lot mis à 15 g était estimé comme un lot de 6 g, le premier point de la courbe ; ses premières rations étaient trop faibles.
- **Après :** le poids dit recale la courbe, comme une pesée du jour 0. La première vraie pesée prend le relais. Sans poids dit, la courbe du pack.
- **Goldens** G4bis.10 (15 g), G4bis.11 (4 g), G4bis.12 (sans poids).

## Lecture à confirmer

Le poids dit recale le **centre** comme une pesée, mais il n'en prend ni le nom ni la fourchette : base « courbe », ± 25 % fixes. Traité tout à fait comme une pesée, il s'afficherait « pesé » alors que personne n'a pesé, et sa fourchette (± 10 %, plus 1 % par jour) dépasserait 25 % dès le seizième jour : dire un poids rendrait l'estimation plus floue que se taire.

## Suite

- L'aperçu de l'écran « Mettre un lot dans un bac » (E1) lit maintenant ce poids, comme le plan du jour.
- Un poids dit au-dessus du dernier point de la courbe est tenu tel quel et signalé « au-delà de la courbe » : testé.

## Dehors

- **Les prévisions d'aliment et de date de récolte devront lire ce poids dès qu'un écran les emploiera.** Elles prennent leur point de départ de l'appelant. Sans lui, elles ne diraient pas la même chose que le plan du jour pour un lot mis à 15 g.
