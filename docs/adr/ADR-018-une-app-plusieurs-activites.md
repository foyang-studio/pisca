# ADR-018 : une app, plusieurs activités

- **Statut** : accepté par le fondateur le 2026-12-28
- **Portée** : produit, modèle de données, accueil, navigation, packs
- **Numéro** : l'ADR-017 est réservé à la navigation flottante

## Contexte

Pisca a été conçue pour une ferme piscicole. Le fondateur veut une app qui réponde à tous types d'exigences : toutes les fermes (poisson, poules, porcs…), et les commerces de tout type. Le multi-élevage était prévu comme extension (dossier d'origine, §14) ; le commerce est nouveau.

## Décision

Une seule app. À l'accueil, chacun choisit une ou plusieurs **activités**, et peut en ajouter plus tard.

| Partie | Contenu |
|---|---|
| Commun à tous | ventes, clients, dettes, dépenses, stock, marge, rapports |
| Poisson | bacs, eau, repas, pesées |
| Poules | bâtiments, bandes, ponte, vaccins |
| Porcs | loges, truies suivies une par une, naissances |
| Commerce | articles et services, prix, caisse, réapprovisionnement |

1. **Le commerce est de tout type** : boutique, alimentation, quincaillerie, vêtements, restauration, salon, services… Il n'y a pas un code par métier. Un article ou un service se vend à la pièce, au poids, au volume, à la longueur ou au forfait. Le type choisi à l'accueil ne fait que proposer un modèle (unités, catégories, options utiles), modifiable en entier.
2. **Chaque activité a, par défaut, sa caisse, ses reçus et sa marge.** Les clients et les fournisseurs sont communs. L'utilisateur peut réunir les caisses. Un bilan rassemble toutes ses activités.
3. **On ne voit que ses activités.** Une ferme piscicole ne rencontre ni œufs ni codes-barres.
4. **Rien n'est imposé** : les valeurs proposées viennent de sources citées et se modifient. Aucun choix ne dépend des réponses d'un seul utilisateur.
5. **Aucune activité n'est proposée avant de fonctionner.**

## Ordre

1. Poisson : M2 (repas et suivi), puis M3 (argent, socle commun à toutes les activités).
2. Poulets de chair, puis pondeuses, puis porcs. Les truies suivies une par une viennent en dernier.
3. Commerce.

Les dates des jalons après M3 sont à recalculer. Cet ordre reste celui du fondateur ; il peut le changer.

## Conséquences sur les données

**Avant la fusion de M2** : l'espèce est portée par le lot, et celle de la ferme devient l'espèce proposée. Les noms propres au poisson dans les événements envoyés au serveur sont rendus neutres.

**Dès la première version de M3** :
- une vente et ses lignes, dans deux tables ; une ligne désigne un lot, un article ou un libellé libre, et recopie le nom et le prix du jour ;
- des quantités entières dans la plus petite unité, avec l'unité du prix ; le total de la ligne est arrondi une seule fois, puis enregistré ;
- le paiement à part de la vente, un ou plusieurs par vente ;
- une dépense dont le lot est facultatif.

`sale_event` reste une **sortie de lot**, pas une vente commerciale. Une vente au comptoir n'y passe pas. Une ligne qui vend les animaux d'un lot écrit aussi sa sortie de lot, dans la même transaction.

**Par migration, plus tard** : surface des bâtiments, production (œufs, lait), entrées et naissances, animaux suivis un par un, catalogue, stock de marchandises (un seul journal avec l'aliment de M4), type d'activité, auteur d'une vente.

**Packs** : les blocs propres à l'eau deviennent facultatifs, et le moteur de ration est choisi selon le pack.

## Foyang Store Intelligence

Cette app de commerce existante sert de **source d'idées** seulement. Aucun code n'en est repris.

## Reste ouvert

- **Le nom et l'identifiant** : « Pisca » évoque le poisson, et `tech.foyang.pisca` ne pourra plus changer après la première publication sur le Play Store. À trancher par le fondateur avant cette publication.
- Les sources zootechniques de la poule et du porc ne sont pas encore étudiées.
- Les métiers réglementés (pharmacie, par exemple) ne sont pas couverts : leurs obligations sont à étudier avant toute promesse.
