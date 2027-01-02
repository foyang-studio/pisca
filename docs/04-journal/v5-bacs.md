# Bacs : la liste et la fiche

Décisions : [ADR-017](../adr/ADR-017-navigation-flottante.md). Composant : `composants.md` §18. Module : `feature:bacs`.

## Ce qui change

- **Bacs prend sa place dans la barre**, entre Aujourd'hui et Ma ferme.
- **La liste montre une grande vue sous l'eau par bac** : son dessin aux proportions saisies, son nom, son volume, puis son lot en une ligne (« Jour 12 · environ 235 dans le bac »). Seul le bac du milieu bouge ; les autres et l'en-tête attendent.
- **Toucher un bac ouvre sa fiche** : le lot en cours avec sa fourchette et sa source, les réglages de repas, les cinq derniers événements.
- **Un bac sans lot a un vrai écran** : ce que Pisca fera d'un lot, et le bouton qui ouvre la saisie (#65).
- **Rien n'est inventé** : un effectif inconnu se dit « nombre inconnu », une espèce sans modèle n'a pas d'estimation, une reprise n'affiche pas de date.
- **Les deux écrans se relisent à chaque retour**, sur l'écran comme dans l'app : un nouveau jour ou un lot ajouté y sont.
- **Une mise de lot s'ouvre dans Bacs**, au-dessus de la fiche ; le retour y ramène.
- **Dans Ma ferme, deux aides, deux rôles** : le « ? » ouvre l'article de l'écran, comme partout ; la rangée, renommée « Toute l'aide », ouvre le sommaire.

La liste et la fiche sont deux composants séparés : V5c les pose côte à côte sur tablette.

## Suite de la relecture de la #66

- Le nom choisi dans la barre, en gras donc plus large, a son test à la limite exacte d'une rangée.
- Les rangées de Ma ferme ont le leur : chacune ouvre sa rubrique.
- Des images montrent enfin la barre posée sur un écran entier.

