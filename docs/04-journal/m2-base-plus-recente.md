# M2 : une base plus récente que l'app est refusée proprement

Date : 2026-12-28. Critère : ENF-0.3, `tests.md` §2.5, porte de remise de M2 (`jalons.md`).

## 1. Ce qui se passe

Avant d'ouvrir la base, l'app lit son numéro de schéma, en lecture seule. S'il dépasse le sien, Room n'est jamais ouvert : l'app montre « Mets Pisca à jour ». Le message dit d'abord que la ferme est toujours là, puis pourquoi elle ne s'ouvre pas, puis quoi faire, et de **ne pas désinstaller** : sur Android, désinstaller efface la ferme (R-16).

L'écran n'a aucun bouton, ni recherche ni aide : tous mènent à des écrans qui ouvriraient la base.
Un article d'aide, « Mets Pisca à jour », explique le message : il se trouve par la recherche une fois l'app à jour.

Le numéro que l'app sait lire est `PISCA_SCHEMA_VERSION`, celui que Room utilise aussi : ils ne peuvent pas diverger. **La pile de M2 (#40, #45, #47, #50, puis le schéma 5) devra le porter à sa valeur** en intégrant `main`.

## 2. Limites

- **Une base illisible ou abîmée** n'est pas traitée ici : l'échec reste celui d'avant. L'écran de secours arrive en M3 (ADR-015 §5).
- **Une sauvegarde d'une version future** (CA-41.2) suivra la même règle, avec la restauration.
- L'écran n'a pas encore d'image de référence, et n'a pas été joué sur un téléphone.

## 3. Les tests

- Base absente, de cette version, d'avant, d'une version de plus ; version encore dans le journal WAL. Le fichier est comparé octet par octet.
- L'app entière sur JVM, et la vraie activité Android sous Robolectric, sur une base au schéma 9999 : le message, aucun plantage, fichier intact. Sur JVM, aucun bouton non plus.
