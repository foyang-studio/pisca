# M2, sauvegarde, première partie : écrire le fichier (S1)

Date : 2026-12-29. Aucun écran : ils viennent au lot S6. Critère visé : CA-40.1.

## 1. Ce qui est livré

- **`BackupWriter`** écrit dans un seul fichier la base entière (toutes les fermes), les réglages de l'appareil et le journal de plantage. Le format est versionné (ADR-014, « Format 1 »).
- **La base est copiée pendant que l'app sert** : `VACUUM INTO`, depuis une connexion en lecture seule. La copie est celle d'un instant.
- **Le fichier ne prend son nom qu'une fois complet et rendu au disque.** Un échec ou une app tuée laisse la sauvegarde précédente telle quelle. Chaque sauvegarde travaille dans son propre dossier, au nom unique (`….partiel`) : deux à la fois ne se gênent pas. Celui qu'une app tuée laisse est effacé par une sauvegarde suivante du même nom, un jour plus tard au moins.
- **Une empreinte SHA-256 couvre tout le fichier**, en-tête compris : la restauration (S2) reconnaîtra un fichier coupé ou abîmé avant de toucher à quoi que ce soit.

## 2. Décisions

- Copie de la base plutôt qu'export table par table, et nouveau `deviceId` à chaque restauration d'un fichier : Coordination, 2026-12-29 (ADR-006, ADR-015).
- **Okio plutôt que kotlinx-io** : Coordination, 2026-12-29 (ADR-001). Déclaré à 3.17.0, la version que DataStore apporte déjà. Il n'a pas d'accès aux fichiers dans le navigateur ; `BackupFormat` n'en dépend pas, seul l'accès sera à refaire pour le web (M6).
- **L'en-tête compte les fermes et les lots, sans les nommer** (Coordination, 2026-12-29) : il reste lisible sans le code. Les comptes sont lus dans la copie, sans ce qui a été supprimé. Un lot clôturé compte.
- Les réglages partent avec tout leur fichier : l'apparence, la dernière ouverture vue et un accueil inachevé.

## 3. Vérifié

- Vingt copies prises pendant que Room écrivait sans arrêt : toutes intègres, chaque ferme avec sa ligne d'outbox. Un test en garde cinq.
- Le test relit le fichier avec un lecteur écrit d'après le format, sans le code qui l'écrit, et compare toutes les tables ligne à ligne.
- Un disque qui se remplit, à cinq moments de l'écriture : la sauvegarde précédente reste identique octet pour octet, et rien d'autre ne reste.
- Onze mutations, onze détectées. Le test cité est dans `BackupWriterTest` ; d'autres échouent parfois aussi.

| Mutation | Test qui la refuse |
|---|---|
| Copie brute du fichier de la base | « le fichier contient toutes les tables… », « une sauvegarde prise pendant une saisie… » |
| Base source ouverte en écriture | « sauvegarder la base d'une app tuée ne la touche pas… » |
| Journal de plantage oublié | « le fichier contient toutes les tables… » |
| Réglages oubliés | « le fichier contient toutes les tables… » |
| Empreinte qui ne couvre pas l'en-tête | Tous ceux qui relisent le fichier, par `BackupFileReader` |
| Fermes supprimées comptées | « l'en-tête dit le format… » |
| Écriture directe sous le nom final | « un disque plein laisse la sauvegarde précédente… » |
| Dossier de travail laissé | « un disque plein… », « une nouvelle sauvegarde remplace l'ancienne… » |
| Dossier de travail au nom fixe | « deux sauvegardes en même temps… » |
| Restes d'une app tuée jamais effacés | « ce qu'une app tuée a laissé est effacé un jour plus tard… » |
| Sauvegarde en cours effacée | « ce qu'une app tuée a laissé… pas une sauvegarde en cours » |

## 4. Non vérifié, et suite

- Le rendu au disque avant le renommage n'est gardé par aucun test : il faudrait une vraie coupure de courant.
- Le disque plein est simulé sur les fichiers qu'écrit Pisca, pas pendant la copie que SQLite fait lui-même. Une copie que SQLite refuse est couverte par un autre cas (« un échec en cours de route… »).
- Rien n'a été joué sur Android. Le pilote SQLite est le même, mais la place libre demandée (environ deux fois la base, le temps d'écrire) et la durée restent à mesurer.
- Le code n'est pas encore branché dans l'app : ce sera fait avec les écrans.
- Suite : S2, restaurer.
