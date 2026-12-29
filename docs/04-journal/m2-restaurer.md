# M2, sauvegarde, deuxième partie : restaurer (S2)

Date : 2026-12-29. Suite de `m2-sauvegarde-fichier.md`. Aucun écran : ils viennent au lot S6. Critères visés : CA-41.1 à CA-41.3.

## 1. Comment une restauration se passe

1. **`Restorer.prepare`** contrôle le fichier en entier, le range dans un dossier à part et y ouvre la base : mise au schéma de l'app, nouveau `deviceId`, totaux recalculés depuis le journal. Il rend de quoi demander la confirmation : l'en-tête, le nom des fermes, et le nombre de lots dont les totaux ont changé. Les données actuelles n'ont pas bougé.
2. **`Restorer.commit`** garde une copie de sûreté des données actuelles, puis décide la restauration : un seul renommage de dossier. `cancel` l'abandonne.
3. **`RestoreFolder.finish`**, au démarrage suivant, met les fichiers en place **avant que rien n'ouvre la base ni les réglages**. `AppStorage` l'appelle, quel que soit ce que l'app lit en premier.

Coupée avant la décision, la restauration n'a pas eu lieu. Coupée après, le démarrage suivant la termine.

## 2. Décisions

- **Trois refus, sans rien changer** (`RestoreRefusal`) : ce n'est pas une sauvegarde ; le fichier est abîmé ; il vient d'une version plus récente. Un fichier chiffré est dit « plus récent » jusqu'au lot S3.
- **Les fichiers `-wal`, `-shm` et `-journal` de l'ancienne base sont effacés avant l'échange.** Sinon SQLite verserait l'ancien journal dans la base restaurée.
- **Les totaux du journal font foi** ; un écart avec ceux du fichier est compté, pas refusé.
- **Copies de sûreté : les deux dernières sont gardées**, comme les copies d'avant migration (ADR-015 §5). Leur ordre vient d'un numéro croissant, jamais de l'heure : si l'horloge recule, la copie qui vient d'être prise porte encore le plus grand numéro, et le tri ne l'efface pas. La date à montrer se lit dans l'en-tête du fichier.
- **Le journal de plantage restauré remplace celui de l'appareil**, qui reste dans la copie de sûreté.
- **Sans copie, pas de restauration.** Si la base actuelle ne se lit plus, `prepare` le signale (`currentUnreadable`) et `commit` exige un accord distinct (`acceptRawCopy`). Ses fichiers sont alors copiés tels quels dans `avant-restauration-illisible-…`, puis relus et comparés. Une seule copie brute est gardée, hors des deux copies saines.
- **« Illisible » veut dire que Pisca ne sait plus en tirer une copie saine** : SQLite la refuse, la trouve abîmée, ou n'y trouve pas les tables.
- **Une base plus récente que l'app est refusée** (`CurrentNewer`), avant comme après la préparation.
- **Une base vide n'est jamais ouverte pour la contrôler** : SQLite efface alors le `-wal` posé à côté, même en lecture seule, et il peut garder les dernières saisies.

## 3. Vérifié

- Sur un téléphone neuf, chaque table revient ligne à ligne, avec les réglages et le journal de plantage. Seul le `deviceId` change.
- Une base de schéma 1 se restaure et arrive au schéma courant.
- Coupure simulée avant chaque geste sur le disque, un par un : pendant la préparation et la décision, l'app retrouve l'ancienne ferme ou la nouvelle, en entier ; pendant l'échange, le démarrage suivant le termine, même quand l'ancienne app avait été tuée en laissant son journal.
- Un fichier coupé ou dont un octet change est refusé : chacun des 400 premiers octets, puis un sur 4 001, puis les 40 derniers.
- Base actuelle coupée, en-tête abîmé, page abîmée, vide ou sans table : signalée, copiée telle quelle, puis remplacée. Seul l'index `-shm`, sans donnée, peut être refait par SQLite avant la copie.
- Copie brute qui échoue (disque plein à trois moments) ou infidèle (un disque qui change un octet sans le dire) : rien ne change. Coupure avant chaque geste, celui entre la copie brute et le renommage compris : la base illisible reste ou la sauvegarde est là, et la copie est entière.
- Le lot supprimé, absent du compte de l'en-tête (demandé par la Coordination).

**Mutations : 18 jouées, 18 détectées.**

| Mutation | Test qui échoue |
|---|---|
| Empreinte non contrôlée | coupé n'importe où, ou un octet changé n'importe où, le fichier est refusé |
| Format futur accepté | un fichier plus récent, étranger, coupé ou abîmé est refusé, et rien ne change |
| Schéma futur accepté | un fichier plus récent, étranger, coupé ou abîmé est refusé, et rien ne change |
| Fichier chiffré accepté | un fichier plus récent, étranger, coupé ou abîmé est refusé, et rien ne change |
| Base illisible non vérifiée | un fichier plus récent, étranger, coupé ou abîmé est refusé, et rien ne change |
| DeviceId gardé | sur un téléphone neuf, tout revient à l'identique, sous un nouveau deviceId |
| Totaux non recalculés | les totaux se recalculent depuis le journal, et un écart est dit |
| Pas de copie de sûreté | les deux dernières copies de sûreté sont gardées ; les données remplacées restent dans une copie, qui se restaure à son tour |
| Copies de sûreté jamais triées | les deux dernières copies de sûreté sont gardées |
| Journal de l'ancienne base laissé | coupé pendant l'échange, le démarrage suivant le termine, sans rien de l'ancien journal |
| Restes d'une coupure laissés | coupée pendant la préparation ou la décision, la restauration a lieu en entier ou pas du tout |
| Copie de sûreté inachevée laissée | coupée pendant la préparation ou la décision, la restauration a lieu en entier ou pas du tout |
| Reprise impossible après un échange partiel | coupé pendant l'échange, le démarrage suivant le termine, sans rien de l'ancien journal ; une sauvegarde de schéma 1 se met au schéma de l'app |
| Seconde décision refusée | une seconde décision avant la relance remplace la première |
| Décision fichier par fichier | coupée pendant la préparation ou la décision, la restauration a lieu en entier ou pas du tout |
| Lots supprimés comptés | un lot supprimé n'est plus compté |
| Réglages lus avant l'échange | la base et les réglages restaurés sont là, que l'app lise d'abord l'une ou les autres |
| Base ouverte avant l'échange | la base et les réglages restaurés sont là, que l'app lise d'abord l'une ou les autres |

**À la relecture : 15 mutations de plus, 15 détectées.** Les 18 premières ont été jouées sur la première tête, c00a891.

| Mutation | Test qui échoue |
|---|---|
| Numéro de copie qui ne croît pas | si l'horloge recule ou s'arrête, la dernière copie de sûreté reste, et n'en écrase aucune ; les deux dernières copies de sûreté sont gardées |
| Tailles des fichiers non vérifiées | un fichier plus récent, étranger, coupé ou abîmé est refusé, et rien ne change |
| Base préparée laissée en mode WAL | la base préparée tient en un seul fichier |
| Accord distinct non exigé | sans l'accord distinct, rien ne change, et l'accord peut encore être donné |
| Base plus récente remplacée à la décision | une base plus récente que l'app n'est pas illisible, et n'est jamais remplacée |
| Base plus récente acceptée à la préparation | une base plus récente que l'app n'est pas illisible, et n'est jamais remplacée |
| Base illisible non signalée | coupée, abîmée ou vide, la base est signalée, copiée telle quelle, puis remplacée |
| Base vide ouverte, son `-wal` perdu | coupée, abîmée ou vide, la base est signalée, copiée telle quelle, puis remplacée |
| Intégrité de la base actuelle non contrôlée | coupée, abîmée ou vide, la base est signalée, copiée telle quelle, puis remplacée |
| Base sans table dite saine | coupée, abîmée ou vide, la base est signalée, copiée telle quelle, puis remplacée |
| Copie brute non relue | si la copie brute échoue ou n'est pas fidèle, rien ne change |
| Fichiers à côté de la base non copiés | coupée, abîmée ou vide, la base est signalée, copiée telle quelle, puis remplacée |
| Copie brute visible avant d'être complète | une seule copie brute est gardée, la dernière, sans compter parmi les copies saines |
| Copie brute inachevée laissée | si la copie brute échoue ou n'est pas fidèle, rien ne change |
| Toutes les copies brutes gardées | une seule copie brute est gardée, la dernière, sans compter parmi les copies saines |

**Un défaut de S1 trouvé au passage.** Pendant ces mutations, « deux sauvegardes en même temps finissent toutes les deux » a échoué sans rapport avec le code muté. Mesuré : sous Windows, 5 écritures simultanées sur 240 échouaient au renommage, l'ancienne sauvegarde restant intacte. Les renommages d'un même `BackupWriter` passent maintenant un par un, et le test joue 60 tours au lieu d'un.

## 4. Non vérifié

- Rien n'a été joué sur Android, ni avec une vraie coupure de courant. Les gestes que SQLite fait lui-même ne sont pas coupés un par un.
- Le compteur de reçus qui ne recule pas (ADR-010 §3) : les reçus arrivent en M3.

## 5. Pour les lots suivants

- **S6 : la relance doit arrêter tout le processus**, pas recréer l'écran. Tant qu'il vit, la base remplacée reste ouverte. Rien ne doit pouvoir être saisi entre `commit` et la relance.
- **S6 : effacer tous les restes de Pisca** dans le dossier où les sauvegardes s'écrivent, pas seulement ceux du même nom (Coordination). `finish` le fait déjà pour les restaurations et les copies de sûreté.
- **Hors de S2 : un journal de plantage abîmé empêche toute sauvegarde**, donc aussi la copie de sûreté, alors que la ferme se lit bien. À corriger à part.
- **Hors de S2 : au démarrage, le contrôle « base plus récente » ouvre la base.** Illisible, elle empêche l'app de démarrer ; vide, elle y perd son `-wal`. L'écran de secours devra arriver avant, et mener à la restauration.
- **S4 : exclure de la sauvegarde d'Android** les dossiers `restauration*` et les copies `avant-restauration-*`, qui comptent dans le quota de 25 Mo.
- **S6 : un octet abîmé dans le champ `format` donne « plus récent »**, pas « abîmé » : ce champ se lit avant l'empreinte, qu'un format futur peut ranger ailleurs. Le message doit donc aussi proposer de reprendre une autre copie du fichier.
- **S3 :** un fichier chiffré demandera son code au lieu d'être refusé.
