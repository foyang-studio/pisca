# M2, données, quatrième partie : clôture et réouverture d'un lot

Date : 2026-12-28. Aucun écran. Ni bilan (M4), ni transfert (question ouverte dans `jalons.md`).

## 1. Ce qui est livré

- **`BatchRepository.close`** clôture un lot (US-13), quel que soit son effectif : inconnu ou encore positif, l'éleveuse décide. Elle peut dire ce qui reste : tout vendu, perdu, ou rien (CA-13.1).
- **Le bac est libre** : il reçoit un nouveau lot (CA-11.2). Le lot clôturé reste consultable, avec ses événements et ses totaux.
- **Toute écriture sur un lot clôturé est refusée** avec `BatchClosed`, corrections comprises (CA-13.2).
- **`BatchRepository.reopen`** rouvre le lot. Refusée avec `TankOccupied` si le bac porte déjà un autre lot.
- **Un bac dont tous les lots sont clôturés ne se retire toujours pas** : son histoire y renvoie (ADR-006 §1). Le refus s'appelle `TankHasHistory`, pour que l'écran ne demande pas de clôturer un lot qui l'est déjà. Il se lèvera avec l'archivage des bacs.

## 2. Comment c'est enregistré

La clôture est un événement du journal, table `closure_event`. La réouverture est son événement inverse. Rien n'est modifié ni effacé : chaque clôture et chaque réouverture garde son heure et son appareil, et part dans l'outbox.

## 3. Lectures à confirmer

| Point | Lecture retenue | Pourquoi |
|---|---|---|
| Trace de la réouverture | L'événement inverse. La table `audit_log` de l'ADR-006 n'existe pas encore | La trace est complète et en ajout seul ; `audit_log` pourra la reprendre |
| Reste « perdu » ou « tout vendu » | Noté tel quel, sans écrire de morts ni de vente | L'app n'invente pas de nombre ; le bilan (M4) s'en servira |
| Effectif d'un lot clôturé | Lu au jour de la clôture | Il ne vieillit plus, sinon la mortalité estimée continuerait |
| Date de la clôture | Celle du geste | Pas de clôture antidatée : aucun critère ne la demande |

## 4. Dehors, pour la suite

- Écran de clôture, messages de `BatchClosed`, `BatchNotClosed` et `TankHasHistory`.
- « Gérante » seule autorisée à rouvrir (PRD, tableau des retours) : les rôles arrivent en M6.

## 5. Les tests mordent

- **La base du téléphone** (schéma 1, réelle) passe à 3 par les étapes 1 vers 2 puis 2 vers 3 : ferme, deux bacs et outbox gardés, un lot s'y crée, se clôture et se rouvre. Même contrôle par l'ouverture d'Android, sans le lot.
- **Même heure** : quatre clôtures et trois réouvertures au même instant donnent l'état du dernier geste. Il ne se lit pas sur l'heure : une clôture vaut tant qu'aucun événement inverse ne la cite.
- **Totaux** : faussés à la main puis recalculés depuis le journal, ils reviennent à l'identique.
- **Outbox en panne** : ni la clôture ni la réouverture ne s'enregistrent.
- **Quatorze mutations**, chacune refusée par un test nommé. Deux ont d'abord survécu (deuxième réouverture, clôture écrite par le journal) : elles ont maintenant leur test.
