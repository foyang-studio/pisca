# Journal de M1e : l'écran Paramètres

Branche `m1e/parametres`, PR #37, tirée de la #20 puis ramenée sur `main` une fois celle-ci fusionnée. Décision de la Coordination (2026-12-26, en l'absence du fondateur) : l'accueil promet que tout se corrige « plus tard dans les paramètres » (CA-01.1) ; ce lot tient cette promesse avant la porte de M1 (ENF-8.4).

## 1. Ce qui est livré
- **Paramètres** : une icône en haut d'Aujourd'hui, et une entrée dans la recherche. Deux rubriques, Ferme et Apparence (l'écran de M1d).
- **Ferme** : le nom, le pays, l'espèce, le cycle déjà commencé ou non, les bacs et leur volume, la boîte de mesure. C'est tout ce que l'accueil a demandé.
- **Recherche et aide** : six réglages de plus, chacun mis en évidence à l'ouverture (CA-04.2), et l'article « Corriger ta ferme ». L'article d'Apparence repasse par Paramètres.

## 2. Un seul formulaire
L'accueil et la rubrique Ferme partagent le formulaire (`FarmForm`), son ViewModel de base (`FarmFormViewModel`) et ses règles (`FarmDraftRules`). Une règle ajoutée à l'un vaut donc pour l'autre.

- Rien n'est écrit avant « Enregistrer ». Le retour, bouton ou geste, demande avant de perdre une correction en attente.
- Après l'enregistrement, le formulaire se relit : un bac neuf reçoit son identifiant, et un second enregistrement ne le crée pas deux fois.
- Sans ferme (la recherche s'ouvre aussi depuis l'accueil), l'écran le dit au lieu de montrer un formulaire vide.

## 3. L'écriture
- `RoomFarmCorrection` écrit la ferme et ses bacs dans une seule transaction, chacun avec sa ligne d'outbox.
- Ce qui n'a pas changé n'est pas réécrit et n'envoie rien.
- Un bac corrigé garde son identifiant, son rang et sa date de création. Un bac retiré est effacé logiquement (ADR-006 §1), et sa ligne d'outbox porte `deletedAt`.
- Aucun changement de schéma.
- Aujourd'hui observe maintenant la base. Il ne la lisait qu'une fois, et aurait gardé l'ancien nom.

## 4. Changer de pays
Le choix d'un autre pays montre ce qu'il change (monnaie, langue, fiscalité, heure) et attend l'accord.

**À revoir en M3 :** en M1, aucun montant n'est enregistré, donc un changement de pays ne touche rien d'autre. Dès qu'un montant existe, cette règle ne suffit plus : un montant garde la monnaie dans laquelle il a été saisi.

## 5. Tests et preuves
- `CorrectFarmChainTest` (`core:data`), sans doublure : accueil, correction de chaque réponse, ce qu'observe Aujourd'hui, l'outbox, puis une relance. Il couvre aussi l'absence de changement, une panne au milieu de l'écriture et le bac d'une autre ferme.
- `RecreationTest` (`androidApp`) : la correction faite sur la vraie activité se lit sur Aujourd'hui, avant et après une recréation. La saisie en attente survit elle aussi à la recréation.
- `FarmSettingsViewModelTest`, `RouteStackTest`, `SettingsSearchContributorTest`.

| Violation | Résultat |
|---|---|
| Aujourd'hui ne lit la ferme qu'une fois | `RecreationTest` : « Ferme du puits » absent d'Aujourd'hui |
| Le formulaire ne se relit pas après l'enregistrement | `FarmSettingsViewModelTest` : le bac neuf reste sans identifiant |

**Images** : 9 nouvelles (Paramètres, Ferme, changement de pays ; en clair, en sombre et à 200 %) et 10 changées, rendues par la CI (run 51932097996) et regardées une par une. Les 95 autres sont identiques, dont l'accueil sans erreur, malgré le formulaire partagé.

## 6. Remarques de la Revue sur la #20, traitées ici
- **La condition `key !in stack` d'`EntryViewModelStores`** n'était gardée par aucun test. Retirée, les quatre scénarios de `RecreationTest` passent encore, dont celui qui relit après la recréation une saisie que seul le ViewModel porte. Navigation 3 1.2.0 n'annonce donc pas la fin des écrans à la recréation. La condition reste, comme précaution, et le code le dit.
- **Messages d'erreur d'un bac et de la boîte** : ils s'affichent sous leur champ, plus en bas de la carte. Un volume hors bornes se dit sous les dimensions.

## 7. Points de la Revue sur la #37, corrigés avant la porte de M1
- **Saisie perdue depuis la recherche.** La pile retient l'écran qui a une correction en attente (`RouteStack.hold`). Tout ce qui le fermerait (le retour, ou une route ouverte par-dessus lui) y ramène et pose la question. C'est enregistré avec la pile, donc vrai aussi après une recréation.
- **Bac neuf créé deux fois.** L'enregistrement rend les réponses telles qu'enregistrées, identifiants compris, depuis sa propre transaction. Le formulaire ne relit plus la base : une relecture en panne ne peut plus faire passer pour perdu ce qui est enregistré.
- **« Quitter »** est joué sur la vraie activité, par le retour et depuis la recherche.
- **`changedFields`** : chaque ligne d’outbox d’une entité dit les champs qu’elle change (ADR-009 §1), par `upsertOutbox`. Les noms sont les clés du JSON ; le `payload` passe à la version 2.
- **Gardes éprouvées** : une seule rubrique Ferme dans la pile, la saisie figée et le second appui pendant l'enregistrement, le nom trop long et le bac impossible refusés par le dépôt lui-même.

## Non vérifié à ce stade
- **Un vrai changement de pays ou d'espèce :** un seul pack pays (Cameroun) et un seul pack espèce (Clarias) sont embarqués. Le changement est éprouvé avec un catalogue de test. Le second pays des images est un exemple, montré par son code.
- **Aucun appareil réel.** Robolectric tourne sur l'image de l'API 36 ; l'app vise l'API 37.
- **La question « Quitter sans enregistrer ? »** est jouée par `RecreationTest`, mais n'a pas d'image. Le geste de retour n'est pas joué, seulement le bouton.
- **Bas des écrans à 200 %** : l'image de la rubrique Ferme s'arrête avant la fin du formulaire.
