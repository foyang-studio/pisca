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
| Commun à tous | ventes, achats, clients, fournisseurs, dettes, dépenses, caisse, stock, inventaire, marge, rapports, import CSV et PDF |
| Poisson | bacs, eau, repas, pesées |
| Poules | bâtiments, bandes, ponte, vaccins |
| Porcs | loges, truies suivies une par une, naissances |
| Commerce | articles et services, prix, comptoir, réapprovisionnement |

1. **Le commerce est de tout type** : boutique, alimentation, quincaillerie, vêtements, restauration, salon, services… Il n'y a pas un code par métier. Un article ou un service se vend à la pièce, au poids, au volume, à la longueur ou au forfait. Le type choisi à l'accueil ne fait que proposer un modèle (unités, catégories, options utiles), modifiable en entier.
2. **Chaque activité a, par défaut, sa caisse, ses reçus et sa marge.** Les clients et les fournisseurs sont communs. L'utilisateur peut réunir les caisses. Un bilan rassemble toutes ses activités.
3. **On ne voit que ses activités.** Une ferme piscicole ne rencontre ni œufs ni codes-barres.
4. **Rien n'est imposé** : les valeurs proposées viennent de sources citées et se modifient. Aucun choix ne dépend des réponses d'un seul utilisateur.
5. **Aucune activité n'est proposée avant de fonctionner.**

## Comptabilité et import, pour toutes les activités

Exigence du fondateur du 2026-12-28 : la comptabilité générale (inventaire, stock, ventes, achats…) est requise pour toute activité, et des CSV ou des PDF peuvent servir à entrer ces données.

1. **Un seul journal de stock** pour l'aliment, les marchandises et les produits de la ferme : entrée, sortie, perte, transfert, écart d'inventaire. La quantité en stock et le coût moyen s'en déduisent ; ils ne se saisissent pas.
2. **L'inventaire** compare le compté au théorique, montre l'écart et l'enregistre avec sa raison. Il peut être partiel et repris plus tard.
3. **Lecture retenue** : une gestion complète et des états à remettre au comptable. La partie double (journal, grand livre, bilan) n'est pas promise ; le fondateur peut la demander. Les écritures gardent de quoi la produire plus tard : date, montant, nature, tiers, caisse.
4. **Import CSV et PDF** : articles, clients et fournisseurs, stock de départ, inventaires, ventes, achats, dépenses. Mêmes garanties que l'ADR-015 : aperçu à corriger avant d'enregistrer, doublons écartés par défaut, annulation d'un import entier par écritures inverses.
5. **PDF inconnu contenant du texte** : accepté, ce qui révise CA-111.3. L'utilisateur désigne les colonnes, comme pour un CSV, et l'app compare la somme des lignes au total du document. Sans total lisible, l'aperçu le dit. **Un PDF scanné ou une photo reste refusé**, avec l'explication (ADR-015).

## Ordre

1. Poisson : M2 (repas et suivi), puis M3, le socle commun à toutes les activités :
   - **M3a** : ventes, achats, clients, fournisseurs, dettes, dépenses, caisse ;
   - **M3b** : stock, inventaire, import CSV ;
   - **M3c** : import des PDF contenant du texte, après l'essai des bibliothèques prévu par l'ADR-015.
   Le stock d'aliment, prévu en M4, et l'import, prévu en M4b, sont donc avancés.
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

**Par migration, plus tard** : surface des bâtiments, production (œufs, lait), entrées et naissances, animaux suivis un par un, type d'activité, auteur d'une vente. Le catalogue minimal et le journal de stock arrivent avec M3b.

**Packs** : les blocs propres à l'eau deviennent facultatifs, et le moteur de ration est choisi selon le pack.

## Foyang Store Intelligence

Cette app de commerce existante sert de **source d'idées** seulement. Aucun code n'en est repris.

## Reste ouvert

- **Le nom et l'identifiant** : « Pisca » évoque le poisson, et `tech.foyang.pisca` ne pourra plus changer après la première publication sur le Play Store. À trancher par le fondateur avant cette publication.
- La partie double, si le fondateur la demande.
- Le PRD, les jalons et la bibliothèque PDF (poids dans l'APK, Android 7) sont à revoir en détail avant M3.
- Les sources zootechniques de la poule et du porc ne sont pas encore étudiées.
- Les métiers réglementés (pharmacie, par exemple) ne sont pas couverts : leurs obligations sont à étudier avant toute promesse.
