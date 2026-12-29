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
- **Copies de sûreté : les deux dernières sont gardées**, comme les copies d'avant migration (ADR-015 §5). À confirmer.
- **Le journal de plantage restauré remplace celui de l'appareil**, qui reste dans la copie de sûreté.
- **Sans copie de sûreté, pas de restauration** : si la base actuelle est illisible, `commit` échoue et rien ne change. À confirmer : c'est aussi le cas où une restauration est le plus utile.

## 3. Vérifié

- Sur un téléphone neuf, chaque table revient ligne à ligne, avec les réglages et le journal de plantage. Seul le `deviceId` change.
- Une base de schéma 1 se restaure et arrive au schéma courant.
- Coupure simulée avant chaque geste sur le disque, un par un : pendant la préparation et la décision, l'app retrouve l'ancienne ferme ou la nouvelle, en entier ; pendant l'échange, le démarrage suivant le termine, même quand l'ancienne app avait été tuée en laissant son journal.
- Un fichier coupé ou dont un octet change est refusé : chacun des 400 premiers octets, puis un sur 4 001, puis les 40 derniers.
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

**Un défaut de S1 trouvé au passage.** Pendant ces mutations, « deux sauvegardes en même temps finissent toutes les deux » a échoué sans rapport avec le code muté. Mesuré : sous Windows, 5 écritures simultanées sur 240 échouaient au renommage, l'ancienne sauvegarde restant intacte. Les renommages d'un même `BackupWriter` passent maintenant un par un, et le test joue 60 tours au lieu d'un.

## 4. Non vérifié

- Rien n'a été joué sur Android, ni avec une vraie coupure de courant. Les gestes que SQLite fait lui-même ne sont pas coupés un par un.
- Le compteur de reçus qui ne recule pas (ADR-010 §3) : les reçus arrivent en M3.

## 5. Pour les lots suivants

- **S6 : la relance doit arrêter tout le processus**, pas recréer l'écran. Tant qu'il vit, la base remplacée reste ouverte. Rien ne doit pouvoir être saisi entre `commit` et la relance.
- **S6 : effacer tous les restes de Pisca** dans le dossier où les sauvegardes s'écrivent, pas seulement ceux du même nom (Coordination). `finish` le fait déjà pour les restaurations et les copies de sûreté.
- **S4 : exclure de la sauvegarde d'Android** les dossiers `restauration*` et les copies `avant-restauration-*`, qui comptent dans le quota de 25 Mo.
- **S3 :** un fichier chiffré demandera son code au lieu d'être refusé.
