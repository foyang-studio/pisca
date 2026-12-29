# M2, sauvegarde, première partie : écrire le fichier (S1)

Date : 2026-12-29. Aucun écran : ils viennent au lot S6. Critère visé : CA-40.1.

## 1. Ce qui est livré

- **`BackupWriter`** écrit dans un seul fichier la base entière (toutes les fermes), les réglages de l'appareil et le journal de plantage. Le format est versionné (ADR-014, « Format 1 »).
- **La base est copiée pendant que l'app sert** : `VACUUM INTO`, depuis une connexion en lecture seule. La copie est celle d'un instant.
- **Le fichier ne prend son nom qu'une fois complet et rendu au disque.** Un échec ou une app tuée laisse la sauvegarde précédente telle quelle. Une app tuée laisse un dossier `….partiel`, effacé à la sauvegarde suivante du même nom.
- **Une empreinte SHA-256 couvre tout le fichier**, en-tête compris : la restauration (S2) reconnaîtra un fichier coupé ou abîmé avant de toucher à quoi que ce soit.

## 2. Décisions

- Copie de la base plutôt qu'export table par table, et nouveau `deviceId` à chaque restauration d'un fichier : Coordination, 2026-12-29 (ADR-006, ADR-015).
- **Okio plutôt que kotlinx-io, à confirmer.** L'ADR-001 prévoyait kotlinx-io. Okio est déjà dans l'app, apporté par DataStore ; il a l'empreinte SHA-256 et le rendu au disque dans son code commun. Aucune bibliothèque ne s'ajoute.
- Les réglages partent avec tout leur fichier : l'apparence, la dernière ouverture vue et un accueil inachevé.

## 3. Vérifié

- Vingt copies prises pendant que Room écrivait sans arrêt : toutes intègres, chaque ferme avec sa ligne d'outbox. Un test en garde cinq.
- Le test relit le fichier avec un lecteur écrit d'après le format, sans le code qui l'écrit, et compare toutes les tables ligne à ligne.
- Sept mutations, sept détectées.

## 4. Non vérifié, et suite

- Le rendu au disque avant le renommage n'est gardé par aucun test : il faudrait une vraie coupure de courant.
- Rien n'a été joué sur Android. Le pilote SQLite est le même, mais la place libre demandée (environ deux fois la base, le temps d'écrire) et la durée restent à mesurer.
- Le code n'est pas encore branché dans l'app : ce sera fait avec les écrans.
- Suite : S2, restaurer.
