# ADR-013 — Index de la recherche unique, hors ligne

- **Statut** : proposé le 2026-12-10
- **Décideur** : ingénieur principal
- **Exigences** : US-04 (CA-04.1 tolérance aux fautes et aux accents, résultats groupés ; CA-04.2 un réglage est mis en évidence ; CA-04.3 entièrement hors ligne). Cadrage : `docs/02-design/composants.md` §9 (lot 1b)

## Contexte

La recherche trouve deux familles d'entrées :
- **du contenu fixe**, connu à la compilation : actions, réglages, articles d'aide, glossaire. Il y en a moins de 300 ;
- **des données** qui grandissent : clients, lots, bacs, ventes et reçus. Il peut y en avoir des milliers.

Elle doit tolérer une faute de frappe (« coleurs ») et ignorer les accents (« depense »).

## Options

| Option | Pour | Contre |
|---|---|---|
| A. Tout en mémoire, recherche linéaire | Simple | Charge toutes les données ; lent à 10 000 ventes |
| B. Tout en FTS de Room | Rapide | La tolérance aux fautes n'existe pas en FTS (préfixes seulement) ; le contenu fixe n'a rien à faire en base |
| **C. Hybride** | Chaque famille a l'outil qui lui va | Deux chemins, fusionnés à l'affichage |

## Décision : option C

1. **Contenu fixe : index en mémoire** dans `core:domain`, construit au démarrage depuis le registre `SearchContributor` (`modules.md` §3).
   - **Normalisation :** minuscules, accents retirés (décomposition Unicode puis retrait des diacritiques), mots-clés français et anglais. C'est la même règle que la maquette (`norm` dans `directions/commun/pisca.js`).
     *Écart d'implémentation (M1d) :* Kotlin commun n'a pas `java.text.Normalizer`. Les accents sont donc retirés par une table (français, anglais, et ɛ, ɔ, ŋ des noms camerounais), et les diacritiques déjà décomposés (U+0300 à U+036F) sont retirés aussi. Code : `core:domain`, `search/SearchText.kt`.
   - **Correspondance :**
     - préfixe d'un mot ;
     - ou distance d'édition ≤ 1 pour les termes de 4 lettres et plus ;
     - ou mot-clé.
   - **Score :** titre > mot-clé > texte.
2. **Données : table FTS4 de Room** (`search_fts`), alimentée **dans la même transaction** que l'entité ou l'événement (nom du client, numéro de reçu, nom du lot). Elle stocke le texte **déjà normalisé**, et les requêtes portent sur les préfixes (`MATCH 'term*'`). La tolérance aux fautes s'applique ensuite, sur les 50 premiers candidats, par la même fonction de distance. Pour les données, on cherche par préfixe : un nom de client mal tapé à la première lettre ne sera pas trouvé. C'est une limite assumée.
3. **Fusion :** groupes dans l'ordre Actions, Réglages, Données, Aide, avec **5 résultats au plus par groupe**, et une commande en langage libre en tête (« Vendre 3 kg à Mama Ngo »), comme dans la maquette.
4. **Réglage trouvé :** l'écran s'ouvre et le réglage est mis en évidence (CA-04.2), par un `Route.Settings(highlight = id)`.

## Options écartées
- **FTS5 :** son tokenizer `trigram` aurait permis des correspondances au milieu d'un mot. Sa disponibilité dans `sqlite-bundled` 2.7.1 et dans `sqlite-web` (M6) n'est **pas vérifiée**. FTS4 est garanti partout. À réévaluer au spike de M1, en exécutant `CREATE VIRTUAL TABLE … USING fts5` sur les trois cibles.
- **Bibliothèque de recherche externe** (Lucene, etc.) : trop lourde pour l'APK, et absente en Wasm.

## Conséquences
- **Reconstruction :** l'index FTS est reconstruit à la restauration, comme les projections (ADR-006).
- **Performance :** test de performance avec 10 000 ventes et 500 clients ; cible ≤ 50 ms par frappe sur l'appareil de référence (`qualite.md`). **Non mesuré.**
- **Garde de l'aide** (CA-05.3, `tests.md`) : elle s'appuie sur le même registre. Toute fonction ou tout réglage déclaré sans article d'aide fait échouer le test.
