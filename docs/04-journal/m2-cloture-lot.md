# M2, données, quatrième partie : clôture d'un lot, archivage d'un bac

Date : 2026-12-28. Aucun écran. Ni bilan (M4), ni transfert (question ouverte dans `jalons.md`).

## 1. Ce qui est livré

- **`BatchRepository.close`** clôture un lot (US-13), quel que soit son effectif : inconnu ou encore positif, l'éleveuse décide. Elle peut dire ce qui reste : tout vendu, perdu, ou rien (CA-13.1).
- **Le bac est libre** : il reçoit un nouveau lot (CA-11.2). Le lot clôturé reste consultable, avec ses événements et ses totaux.
- **Toute écriture sur un lot clôturé est refusée** avec `BatchClosed`, corrections comprises (CA-13.2).
- **`BatchRepository.reopen`** rouvre le lot. Refusée avec `TankOccupied` si le bac porte déjà un autre lot.
- **Un bac dont tous les lots sont clôturés ne se retire toujours pas** : son histoire y renvoie (ADR-006 §1). Le refus s'appelle `TankHasHistory` : l'écran proposera de l'archiver.
- **`TankArchive`** archive un bac et le remet en service (exigé par `jalons.md` avant le gel du schéma). Un bac archivé sort des listes ; ses lots restent consultables. Il ne reçoit ni lot, ni réouverture, ni réglage (`TankArchived`).
- **L'archivage est refusé** si un lot est ouvert (`TankOccupied`) ou si c'est le dernier bac en service (`LastTank`) : sans bac, l'app rouvrirait l'accueil et créerait une seconde ferme (CA-01.5).
- **Corriger la ferme ne touche pas aux bacs archivés**, que l'écran des Paramètres ne montre plus.

## 2. Comment c'est enregistré

La clôture est un événement du journal, table `closure_event`. La réouverture est son événement inverse. Rien n'est modifié ni effacé : chaque clôture et chaque réouverture garde son heure et son appareil, et part dans l'outbox.

L'archivage est une date sur le bac, `tank.archivedAt`. Le bac est une entité : sa ligne d'outbox cite `archivedAt` dans `changedFields`. Remis en service, le champ est cité et absent, donc vidé (ADR-009 §1).

Les deux forment le **schéma 4**, avec une migration automatique depuis le 3. Un premier état de cette PR les ajoutait au schéma 3, créé par la PR #45 : la Revue a montré qu'une base ouverte entre les deux fusions ne s'ouvrait plus. D'où la règle de l'ADR-006 §6 et sa garde en CI.

## 3. Lectures à confirmer

| Point | Lecture retenue | Pourquoi |
|---|---|---|
| Trace de la réouverture | L'événement inverse suffit en M2 (décision de la Coordination, écrite dans l'ADR-006) | La trace est complète et en ajout seul |
| Reste « perdu » ou « tout vendu » | Noté tel quel, sans écrire de morts ni de vente | Décision de la Coordination. L'écran doit dire que l'étiquette ne crée ni mort ni vente |
| Effectif d'un lot clôturé | Lu au jour de la clôture | Il ne vieillit plus, sinon la mortalité estimée continuerait |
| Date de la clôture | Celle du geste | Pas de clôture antidatée : aucun critère ne la demande |

## 4. Dehors, pour la suite

- Écran de clôture, écran des bacs archivés, et messages de `BatchClosed`, `BatchNotClosed`, `TankHasHistory`, `TankArchived` et `LastTank`.
- « Gérante » seule autorisée à rouvrir (PRD, tableau des retours) : les rôles arrivent en M6.

## 5. Les tests mordent

- **La base du téléphone** (schéma 1, réelle) passe à 4 par toutes les étapes : ferme, deux bacs et outbox gardés, un lot s'y crée, se clôture et se rouvre, un bac s'y archive. Même contrôle par l'ouverture d'Android, sans le lot.
- **Une base du schéma 3** avec un lot ouvert et des réglages de bac passe à 4 sans rien perdre ; le lot s'y clôture et le bac s'archive.
- **Garde des schémas** : elle refuse le premier état de cette PR (`3.json` modifié en place), un schéma retiré et un schéma renommé ; elle accepte un schéma ajouté.
- **Même heure** : quatre clôtures et trois réouvertures au même instant donnent l'état du dernier geste. Il ne se lit pas sur l'heure : une clôture vaut tant qu'aucun événement inverse ne la cite.
- **Totaux** : faussés à la main puis recalculés depuis le journal, ils reviennent à l'identique.
- **Outbox en panne** : ni la clôture ni la réouverture ne s'enregistrent.
- **Archivage et `changedFields`** : quinze mutations, chacune refusée par un test nommé.
- **Clôture : quatorze mutations**, chacune refusée par un test nommé. Deux ont d'abord survécu (deuxième réouverture, clôture écrite par le journal) : elles ont maintenant leur test.
