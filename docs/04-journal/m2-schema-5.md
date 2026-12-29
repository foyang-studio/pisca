# M2, données, cinquième partie : schéma 5

Date : 2026-12-28. Empilée sur `m2-cloture-lot.md`. Aucun écran. Décisions de la Coordination, **à revoir par le fondateur**.

## 1. Ce qui change

- **`tank_feeding.rationTable` est facultative.** Vide, l'éleveur n'a rien choisi : le bac suit la table que propose l'app, et la suivra si elle change. Une table choisie reste, même quand c'est celle que l'app propose.
- **`sale_event.countEstimated`** dit que le nombre vendu est déduit du poids.
- **`RecordSale`** enregistre une vente du jour pesée. Le nombre est facultatif, prérempli par « poids vendu ÷ poids moyen du jour », au moins un poisson. Laissé tel quel ou effacé, il est enregistré comme estimé ; donné par l'éleveur, il fait foi.
- **`batch.speciesId`** : le lot reçoit l'espèce de sa ferme à sa création et la garde. `farm.speciesId` n'est plus que l'espèce proposée. Avant, corriger la ferme aurait fait relire ses anciens lots avec le pack d'une autre espèce.
- **Deux noms sans poisson** : `weighing_event.fish` devient `count`, `batch.fingerlingPriceMinor` devient `unitPriceMinor`, dans la base comme dans l'outbox.
- **`sale_event` est une sortie de lot, pas une vente commerciale** (ADR-006 §1).
- **L'effectif qui en dépend porte le signal `EstimatedSale`**, jusqu'au comptage total ou à la déclaration qui suit. L'écran doit alors l'afficher comme estimé, même quand sa fourchette est réduite à un nombre.

## 2. Les lignes déjà écrites

- **Table de ration** : aux schémas 3 et 4, la colonne était toujours remplie, que l'éleveur ait choisi ou non. **Rien ne permet de le savoir après coup : la valeur reste en place**, et compte comme un choix. Aucun APK remis ne contient ces schémas ; seules des bases de développement sont concernées.
- **Ventes** : leur nombre avait été saisi. Il n'est pas marqué estimé.
- **Espèce** : les lots reçoivent celle de leur ferme ; vide si la ferme n'en avait pas.
- **Outbox** : les lignes en attente de `batch` et `weighing_event` sont réécrites aux nouveaux noms, et celles des lots portent leur espèce. **Aucune base de schéma 1 n'est concernée** : ce schéma n'a ni lot ni pesée, et son code n'écrit que des lignes `farm`, `tank`, `party` et `party_farm`. Un test compare ces lignes au caractère près.

## 3. Lectures à confirmer

| Point | Lecture retenue | Pourquoi |
|---|---|---|
| Fourchette de l'effectif après une vente estimée | Elle ne s'élargit pas ; seul le signal le dit | La décision demande un affichage « estimé », pas une marge. Les poissons vendus sont souvent les plus gros : le nombre estimé est alors trop haut |
| Vente au kilo antidatée | `RecordSale` enregistre maintenant, au poids moyen du jour | Aucun critère de M2 ne demande une vente antidatée |
| Ventes d'avant la reprise, en kg seulement (CA-10.1) | Inchangé : l'effectif devient inconnu | Le poids moyen de ces jours-là n'est pas connu |

## 4. Dehors, pour la suite

- L'écran de vente, et l'affichage « estimé » de l'effectif.
- **Ne sont pas dans ce schéma**, sur décision de la Coordination : la licence pilote et `audit_log`, après le gel ; le transfert d'un lot vers un autre bac, hors de M2 ; le stock d'aliment, en M3 (avancé par le fondateur le 2026-12-29), dans un journal de mouvements que ce schéma ne gêne pas : un repas peut déjà citer son aliment (`feedId`).
