# ADR-015 — Plusieurs fermes, import de fichiers, dossier comptable, changement de téléphone

- **Statut** : proposé le 2026-12-15, à la suite des décisions du fondateur du même jour
- **Décideur** : ingénieur principal
- **Exigences** : US-100 et US-101 (E11), US-110 et US-111 (E12), US-43 et US-44 (E5), CA-81.2, ENF-7.2, ENF-7.4, R1, R10
- **Liens** : ADR-006 (données), ADR-008 (plateforme), ADR-009 (synchronisation), ADR-010 (numérotation des reçus), ADR-011 (licence), ADR-014 (chiffrement)

## Contexte

Le fondateur a tranché le 2026-12-15 :
- **plusieurs fermes**, sélecteur et vue consolidée (d'abord « tout en M2 » ; avec l'ordre B retenu le même jour : modèle en M1, bascule en M3, vue consolidée en M5) ;
- **import** de CSV libres et de PDF dont le modèle est connu ;
- **export** des éléments de la comptabilité ;
- **changement ou perte de téléphone** couvert par la sauvegarde automatique d'Android, en plus du fichier de sauvegarde.

Trois de ces choix touchent la structure des données dès M1. Ce sont eux qu'on ne peut pas rattraper plus tard.

## Décision

### 1. Plusieurs fermes

**Périmètre des données.**
- Chaque table métier porte `farmId` (déjà prévu par ADR-006). Ce qui change : **la ferme n'est jamais implicite**. Aucun dépôt ne lit une « ferme courante » globale. Chaque requête reçoit `farmId` en paramètre.
- La ferme active est un `StateFlow<FarmId>` (`ActiveFarm`, dans `core:domain`). Les écrans le lisent et le passent aux cas d'usage.
  - **Écart d'implémentation (M1d, Revue de la #20).** Elle n'est plus persistée dans DataStore, mais dans la base : colonne `installation.activeFarmId`, lue par `RoomActiveFarm`.
    - L'accueil écrit la ferme, ses bacs et la ferme active dans **une** transaction.
    - Avec deux stockages, un arrêt entre les deux écritures laissait une ferme créée mais pas active, et l'accueil en recréait une seconde au redémarrage.
    - Il n'y a pas de cache DataStore à côté : chaque lecture vérifie de toute façon dans la base que la ferme existe encore. Un cache n'y gagnerait aucune lecture, et ce serait une seconde source à tenir d'accord.
- **Garde outillée, en deux couches :**
  - un test Konsist lit le SQL de chaque `@Query` et exige `farmId = :farmId` dès qu'une table qui a `farmId` est citée. `@RawQuery` et le SQL hors littéral sont interdits. Les exemptions sont listées et justifiées : `PortfolioQueries`, purge, sauvegarde, reconstruction des projections. La Revue l'a écrite et éprouvée (PR #7). Elle est **lexicale** : `WHERE farmId = :farmId OR …` la trompe ;
  - donc un **test de comportement** : deux fermes remplies, chaque lecture de DAO appelée pour la ferme A, aucune ligne de la ferme B rendue. C'est lui qui prouve CA-100.3.
- **Contacts partagés :** une table `party` (personne ou entreprise : nom, téléphone), seule table d'entité sans `farmId` (amendement de l'ADR-006 §2), et une table d'entité `party_farm (partyId, farmId, prix habituel, canal, …)`. Le **reste dû** par client et par ferme reste une **projection** des événements (ADR-006 §1), jamais une colonne de `party_farm`. Une dette n'est jamais partagée entre deux fermes (CA-100.4).
- **À qui appartient `party` :**
  - avant M6, à l'installation (il n'y a pas de compte) ;
  - en M6, au compte, avec une règle stricte côté serveur : un `party` n'est servi, et ne se modifie, **qu'à travers un `party_farm` d'une ferme où l'on a un rôle** (CA-80.1, CA-100.3). Un employé de la ferme A ne voit jamais un contact qui n'existe que pour la ferme B.
- **Suppression d'une ferme (ENF-7.6) :** ses `party_farm` partent avec elle ; un `party` qui n'a plus aucun `party_farm` est supprimé.
- **Fichier de sauvegarde (US-40) :** il contient **toutes les fermes** par défaut, ou une seule au choix. Restaurer une seule ferme ne touche pas les autres. La première version du fichier (M2) ne sait faire que toutes les fermes ; une seule viendra ensuite.

**Vue consolidée (US-101).**
- Un module de lecture `PortfolioQueries` agrège ferme par ferme, puis **par devise**. Le type de retour est `Map<CurrencyCode, Money>`, jamais un `Money` seul. Il est donc impossible d'additionner du XAF et du XOF par erreur, même en écrivant vite.
- Le conseiller produit ses cartes ferme par ferme ; le tri final se fait sur toutes, et chaque carte garde son `farmId`.

**Interface.**
- Bascule de ferme : retour à Aujourd'hui de la ferme choisie, avec une transition d'éléments partagés sur le nom de la ferme (charte de mouvement, US-06).
- Le splash affiche le nom de la ferme active (CA-00.1).
- La recherche (ADR-013) indexe la ferme active, et offre « dans toutes les fermes » en second niveau.

**Licence (ADR-011).** Les codes sont déjà liés à une ferme ; leur format ne change pas. Deux questions sont **à trancher avant M7** :
- l'essai est « une fois par ferme » (CA-90.1) : créer une ferme redonnerait 30 jours. Il faut lier l'essai à l'installation, ou au compte en M6 ;
- un code lié à une ferme ne peut pas limiter **le nombre** de fermes hors ligne. Il faudra un code de palier lié à l'installation, ou attendre le compte.

Le prix d'une deuxième ferme est une décision commerciale de M7.

**Synchronisation (ADR-009).** `party` est la seule table hors ferme. En M6, elle appartient au **compte**, pas à une ferme. Le curseur de réception devient « par ferme, plus le compte ».

### 2. Import de fichiers

**Chaîne en cinq étapes, toutes dans `core:domain` sauf la lecture des octets :**

1. **Source :** octets et nom du fichier, obtenus par le sélecteur de fichiers du système (ADR-008).
2. **Lecture :**
   - CSV : lecteur RFC 4180 écrit en `commonMain`. Il détecte le BOM, l'UTF-8 et Windows-1252, et devine le séparateur (`,` `;` tabulation) ;
   - PDF : extraction du texte derrière une interface `PdfTextReader` (ADR-008). Le choix de la bibliothèque est un **spike de M3** (voir « Non vérifié »).
3. **Association :** colonnes du fichier → champs de Pisca. Les associations sont retenues par empreinte d'en-tête (`ImportProfile`). Le format d'export de Pisca a un profil intégré.
4. **Validation et doublons :**
   - **montants lus en texte puis convertis en `Long` d'unités mineures**, jamais par `Double` (R1). « 1 500,50 » et « 1,500.50 » sont reconnus ; un montant ambigu (« 1.500 ») fait poser la question une fois par fichier ;
   - **empreinte de doublon** : hachage de `(date, montant, référence normalisée, tiers normalisé)`, comparé aux écritures existantes et aux imports passés **non annulés** (`import_line.fingerprint`, index **simple, non unique**). Une empreinte égale signale un doublon probable, écarté par défaut ; l'utilisatrice peut le garder (deux ventes au comptoir de 5 000 F le même jour, sans référence, sont légitimes).
5. **Engagement :** une seule transaction Room écrit le lot d'import (`import_batch`), ses événements avec `source = import` et `importBatchId`, et leurs lignes d'outbox (ADR-009).

**Annulation (CA-110.5).** Les événements sont en ajout seul (ADR-006). Annuler un import écrit les **événements inverses** de tout le lot, dans une transaction. L'aperçu de l'annulation signale trois cas avant tout :
- une ligne qui a servi à **émettre un reçu** : elle demande un avoir (ADR-010 §2) ;
- une vente importée à crédit qui a reçu depuis un **paiement saisi à la main** : l'annulation de cette vente est refusée tant que le paiement existe ; les autres lignes s'annulent ;
- les **entités créées par l'import** (clients, fournisseurs, `party` et `party_farm`) : supprimées si plus rien ne les cite, gardées sinon, avec la mention « créé par l'import du <date> ».

**Relevés MTN MoMo et Orange Money (CA-111.2).**
- Les modèles sont des données du `CountryPack` (R10) : version, marqueurs qui reconnaissent le relevé, expressions par colonne, correspondance des types d'opération.
- Chaque modèle a ses tests de référence, à partir de **relevés réels anonymisés**. Tant qu'aucun relevé réel n'est disponible, le modèle reste au statut HYPOTHÈSE (ADR-007) et n'est pas proposé à l'utilisatrice.

**PDF produits par Pisca (CA-111.1).** Ils embarquent leurs données en pièce jointe PDF (`/EmbeddedFiles`, JSON versionné comme la sauvegarde). Le réimport lit cette pièce jointe, pas la mise en page.

### 3. Dossier comptable (US-43)

- Le dossier est une archive ZIP : CSV par journal, PDF lisible, reçus émis, pièces justificatives.
- L'écriture du ZIP est derrière une interface d'ADR-008 : `java.util.zip` sur Android et desktop, à décider pour le web en M6.
- La correspondance avec le plan SYSCOHADA (`accounting.chartMapping`) est une donnée du `CountryPack`, au statut HYPOTHÈSE jusqu'à sa relecture par un comptable (R10).

### 4. Changement ou perte de téléphone (US-44)

**Sauvegarde automatique d'Android.**
- `android:allowBackup="true"` :
  - `fullBackupContent` pour Android 11 et moins ;
  - `dataExtractionRules` pour Android 12 et plus, avec deux sections : `cloud-backup` (compte Google) et `device-transfer` (transfert direct à la mise en route du nouveau téléphone, par câble ou sans fil).
- **Inclus :** la base Room **avec ses fichiers `-wal` et `-shm`**, et les fichiers DataStore. La base contient aussi l'index FTS (ADR-013), l'outbox (ADR-009) et les projections : ils **ne s'excluent pas** sans exclure la base, et comptent dans le quota.
- **Exclus :** caches, et le dossier des **pièces justificatives** (photos et PDF, P3 et US-43). À 200 Ko la photo, cent photos feraient 20 Mo : le quota tomberait en quelques mois. Les pièces ne sont donc **pas couvertes par US-44** ; elles partent dans le fichier de sauvegarde (US-40) et le dossier comptable. L'app le dit sur l'écran des pièces.
- **Chiffrement :**
  - à partir d'Android 9, la sauvegarde Google est chiffrée de bout en bout quand le téléphone a un verrouillage d'écran ;
  - **Android 7 et 8** (`minSdk` 24) n'ont pas ce chiffrement : la base part chiffrée seulement en transit et chez Google ;
  - on écrit explicitement `disableIfNoEncryptionCapabilities="false"` (sa valeur par défaut n'est pas documentée). Pour Audrey, perdre ses données est un risque plus grave que leur exposition dans son propre compte Google (ADR-014). Paramètres conseille d'activer un verrouillage d'écran si aucun n'est actif.
- **`BackupAgent` avec `fullBackupOnly="true"`** : il garde le comportement de la sauvegarde automatique, et donne deux rappels qu'aucune autre API publique ne donne :
  - `onFullBackup` : Pisca note la date de la **dernière sauvegarde commencée** (pas forcément arrivée) ;
  - `onQuotaExceeded` : Pisca le note et affiche la carte du fichier de sauvegarde.

  L'app ne sait pas si la sauvegarde du système est désactivée : elle ne prétend pas le savoir. Sans sauvegarde commencée depuis 7 jours, une carte le signale et propose le fichier.

**Détection d'une restauration.**
- Un marqueur d'installation est écrit dans `noBackupFilesDir`, qu'Android n'inclut jamais dans une sauvegarde.
- Si une base existe au démarrage mais que le marqueur manque, l'app sait qu'elle a été **restaurée sur un autre appareil**. Elle :
  1. **régénère `deviceId`** (ADR-006 §2), sinon deux téléphones vivants partageraient le même ;
  2. applique ADR-010 §3 : nouvelle série de reçus, sauf si l'utilisatrice déclare l'ancien téléphone perdu ou remis à zéro (choix écrit au journal d'audit) ;
  3. vérifie l'intégrité de la base et reconstruit les projections (ADR-006) ;
  4. affiche « Ferme retrouvée : données du <date de la dernière écriture> ».

**Restauration d'un fichier (US-41).** Elle donne **toujours un nouveau `deviceId`**, même sur le téléphone d'origine (décision de la Coordination, 2026-12-29) : l'app ne peut pas savoir si une autre copie de la ferme vit encore ailleurs. Conséquence sur les reçus : la suite de la numérotation relève d'ADR-010 §3, « restaurer sur un autre téléphone », donc une nouvelle série, sauf si l'utilisatrice déclare que l'ancienne copie ne sert plus. La restauration se prépare à part, se décide d'un seul renommage après une copie de sûreté des données actuelles, et s'achève au démarrage suivant, avant toute ouverture de la base et des réglages : une coupure laisse les anciennes données ou les nouvelles, jamais un mélange (lot S2).

**Copies gardées avant une restauration** (décisions de la Coordination, 2026-12-29) :
- **Copies de sûreté : les deux dernières**, comme avant une migration (§5). Leur ordre vient d'un numéro croissant, pas de l'heure : la copie qui vient d'être prise n'est jamais effacée, même si l'horloge du téléphone a reculé.
- **Base actuelle illisible : la restauration reste possible**, après une copie brute de ses fichiers (base, `-wal`, `-shm`, réglages, journal de plantage), octet par octet, relue et comparée. Elle demande un accord distinct : l'écran dit que la ferme actuelle ne s'ouvre plus et qu'une copie est mise de côté. Une seule copie brute est gardée, et elle ne compte pas parmi les deux copies saines. Si cette copie échoue aussi, la restauration est refusée et rien ne change.
- **Une base plus récente que l'app n'est pas illisible** : elle n'est jamais remplacée.

**Limites, dites à l'utilisatrice.**
- La sauvegarde automatique passe au plus une fois par 24 h, quand le téléphone est inactif et **en Wi-Fi**. Sans Wi-Fi, et sans autorisation des données mobiles dans les réglages de sauvegarde du téléphone, **elle ne part jamais**. Pour une éleveuse qui n'a que la donnée mobile, c'est le cas courant : l'aide l'explique, et le rappel hebdomadaire du fichier (CA-40.3) reste le filet principal.
- La restauration a lieu **à l'installation de l'app**, depuis la sauvegarde choisie pendant la mise en route du nouveau téléphone. Sur un téléphone déjà configuré sans restauration (téléphone d'occasion, téléphone d'un proche), Pisca ne retrouve que les sauvegardes **de ce téléphone-là** : il faut passer par le fichier de sauvegarde.
- Le transfert à la mise en route (`device-transfer`) laisse l'ancien téléphone utilisable. Si les deux servent, **deux copies de la ferme divergent**, et rien ne les réunit avant M6. L'écran de restauration le dit, et conseille de n'en garder qu'un.
- Le quota est de **25 Mo**. Au-delà, Android cesse de sauvegarder l'app **sans rien dire**. Pisca mesure la taille de ses fichiers sauvegardés et, à 80 % du quota, affiche une carte qui invite au fichier de sauvegarde.

**Desktop :** le fichier de sauvegarde (US-40) reste le moyen de transfert jusqu'au compte de M6.

### 5. Copie d'avant migration et retour à la version précédente (ENF-0.3, ENF-0.5)

- **Avant chaque migration**, Pisca copie la base dans le **stockage interne** de l'app (`filesDir/pre-migration/`, une copie par version de schéma, les deux plus récentes gardées). Ce dossier survit à une mise à jour. Il est exclu de la sauvegarde automatique (quota).
- **Retour arrière sur Android.** Le système refuse d'installer un `versionCode` inférieur sans désinstaller, et la désinstallation efface le stockage interne (R-16, confirmé par la Revue). La procédure est donc, dans l'ordre :
  1. **correctif à numéro supérieur** : le cas normal ;
  2. sinon, **avant de désinstaller**, Pisca exporte la copie d'avant migration par le sélecteur de documents du système (`ACTION_CREATE_DOCUMENT`, aucune permission, Android 7 compris), **chiffrée par un code** saisi à ce moment-là par l'utilisatrice (ADR-014 option D) ; puis désinstallation, installation de l'ancienne version, restauration du fichier (US-41).
- Une migration ne demande jamais de code : la copie interne n'est pas chiffrée par l'app, comme la base elle-même (ADR-014 option B). Seule la copie exportée l'est.
- **Version qui plante à l'ouverture.** L'export doit rester possible même si la nouvelle version ne démarre pas.
  - **Ce qui compte.** Seules les **ouvertures d'écran** comptent : l'activité principale écrit le marqueur (`noBackupFilesDir/ouverture`) dans son `onCreate`, **avant toute autre initialisation** (injection, base, packs), et l'efface après la première image de l'écran d'accueil. Les réveils sans écran (rappel de repas, « Nourri » depuis la notification, sauvegarde automatique, travaux de fond) n'y touchent pas : ils ne peuvent pas mener à l'écran de secours.
  - **Déclenchement.** Le marqueur porte un compteur et le `versionCode`. À la **deuxième ouverture ratée de suite sur la même version**, l'écran de secours s'ouvre, sans ouvrir la base ni la migrer. Une nouvelle version (correctif) remet le compteur à zéro.
  - **Ce qu'il propose.** Exporter la copie d'avant migration (chiffrée par un code) ; **sans migration** (correctif sans changement de schéma), exporter la base courante, chiffrée de même ; partager le journal de plantage ; la marche à suivre.
  - **Sortie.** Un bouton **« Réessayer »** remet le compteur à zéro et relance l'ouverture normale ; un faux positif se règle donc en un geste. Toute ouverture réussie remet aussi le compteur à zéro.
  - **Réalisation.** L'écran n'utilise que le design system et des ressources, aucun dépôt ni injection. C'est une fonction visible (ENF-0.1) : écran fini, aide, tests (`tests.md` §2.5), construite en M3 avec l'export chiffré (`jalons.md` M3).
- **Non vérifié :** le retour arrière complet, y compris par l'écran de secours après un plantage provoqué, joué une fois sur appareil à la porte de M3.

## Options écartées

- **Ferme implicite globale** (singleton « ferme courante » lu par les dépôts). Plus court à écrire, mais une seule requête oubliée mélange deux fermes, et rien ne le voit avant un client.
- **Total consolidé converti dans une devise.** Il faudrait un taux de change, donc une donnée externe datée. Les fermes du même pays ont la même devise ; un total par devise suffit.
- **Lecture de PDF quelconques ou scannés** (révisé par l'ADR-018 pour les PDF contenant du texte)**.** Taux d'erreur incompatible avec des chiffres comptables. Repoussé (décision du fondateur).
- **Sauvegarde dans Google Drive par l'API.** Il faut une connexion OAuth, un écran de consentement Google et une revue de l'app par Google, ce qui va contre ENF-7.2. La sauvegarde automatique du système donne l'essentiel sans compte.
- **Transfert direct par QR et Wi-Fi local.** Non retenu par le fondateur pour l'instant. Le transfert à la mise en route (`device-transfer`) en couvre une partie.

## Conséquences

- **M1** : `ActiveFarm`, `party` et `party_farm`, la colonne de portée de l'outbox (ADR-009), `source = import` et `importBatchId` dans les colonnes communes (ADR-006), la garde Konsist et le test de comportement sur `farmId` entrent dans le schéma initial. Ils coûtent peu maintenant ; une migration les coûterait beaucoup.
- `import_batch` et `import_line` sont des tables ajoutées, sans rien à migrer : elles arrivent **en M4b** avec l'import (ordre B).
- **M2** (ordre B) : sauvegarde automatique et détection de restauration. La bascule de ferme arrive en M3, la vue consolidée en M5.
- **Révisé par l'ADR-018 (2026-12-28)** : l'import passe en M3b (CSV) et M3c (PDF), et un PDF inconnu contenant du texte est accepté.
- **M4b** : import CSV, PDF de Pisca, relevés MoMo, pièces justificatives et dossier comptable.
- Les jalons sont à réestimer (`completude.md` §4).

## Non vérifié

- **Extraction de texte PDF.** Trois pistes pour le spike de M3, aucune mesurée :
  - API de texte de `PdfRenderer` ou d'`androidx.pdf` : versions d'Android couvertes **à vérifier**, probablement pas Android 7 à 14 ;
  - PdfBox-Android : complet, mais son poids dans l'APK n'est pas mesuré et pèse sur le budget de 15 Mo par ABI ;
  - un lecteur minimal limité aux PDF texte non compressés : léger, mais peut-être insuffisant pour les relevés réels.
- **Formats réels des relevés MoMo et Orange Money** : aucun exemplaire en main. À demander à Audrey (`recueil-audrey.md`).
- **Sauvegarde automatique :** restauration réelle (`bmgr backupnow`, désinstallation, réinstallation) et transfert à la mise en route, à faire sur un appareil à la porte de M2. Robolectric ne l'exerce pas.
- **`BackupAgent` avec `fullBackupOnly`** : que `onFullBackup` et `onQuotaExceeded` se déclenchent comme la documentation le laisse penser, à vérifier sur appareil en M2.
- **APK installé hors du Play Store** (cas d'Audrey en M2) : la documentation dit que la restauration a lieu à l'installation, y compris par `adb install`, mais rien d'un APK installé à la main. À vérifier sur appareil, avec **la même clé de signature** d'un APK à l'autre.
- **Taille de la base** au bout d'un an d'usage par rapport au quota de 25 Mo : HYPOTHÈSE de quelques Mo, à mesurer en M2.
- **Comportement de la sauvegarde avec une base ouverte en WAL :** Android arrête l'app avant de copier ses fichiers, ce qui devrait donner une copie cohérente. À prouver par le test de restauration de M2.
