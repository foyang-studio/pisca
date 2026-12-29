# ADR-014 — Chiffrement des données au repos

- **Statut** : proposé le 2026-12-10
- **Décideur** : ingénieur principal
- **Exigences** : ENF-7.3 (la base est dans le stockage privé de l'app ; le chiffrement au repos est arbitré par ADR en phase 3, selon son coût en taille et en performance), ENF-7.4 (sauvegarde protégeable par un code), ENF-3.1 et ENF-3.5

## Contexte

**Données sensibles :**
- montants et dettes des clients ;
- noms et téléphones des clients ;
- aucune donnée de santé humaine, aucun moyen de paiement.

**Menaces réalistes :**
- un téléphone perdu ou volé, non déverrouillé ;
- un téléphone partagé dans la famille ;
- une sauvegarde envoyée sur WhatsApp ou laissée sur une carte SD.

## Options

| Option | Protège contre | Coût |
|---|---|---|
| A. Rien de plus que le stockage privé d'Android | Les autres apps | Aucun |
| B. **Chiffrement du système** (chiffrement par fichier d'Android, actif par défaut depuis Android 10 ; BitLocker sur Windows si activé) | Un téléphone volé verrouillé | Aucun dans l'app |
| C. SQLCipher sur toute la base | Un téléphone déverrouillé dont on copie la base (racine, ADB) | Environ 3 à 4 Mo par ABI (**HYPOTHÈSE, non mesurée**) ; 5 à 15 % de lecture en plus (**HYPOTHÈSE**) ; pas de version Wasm vérifiée ; incompatible avec `sqlite-bundled` sans pilote dédié |
| D. **Sauvegarde chiffrée par un code** (AES-256-GCM, clé dérivée du code par PBKDF2 ou Argon2) | La sauvegarde qui circule | Négligeable |

## Décision

**B et D :**
- la base locale compte sur le chiffrement du système et le stockage privé ;
- la sauvegarde est chiffrée par un code **si l'utilisatrice le choisit** (ENF-7.4). L'avertissement est explicite : « Si tu oublies ce code, personne ne pourra ouvrir cette sauvegarde, même pas nous ».

**C (SQLCipher) est écartée en M1-M5.** Le surcoût de taille consommerait environ un quart du budget de l'APK (15 Mo par ABI) pour une menace qui suppose un téléphone déverrouillé et un attaquant outillé. Ce choix sera réexaminé en M6, quand des données de plusieurs personnes (rôles) seront sur un même appareil.

## Conséquences

- **`minSdk` 24 :** Android 7 à 9 peuvent avoir un chiffrement complet du disque désactivé selon l'appareil. Si `Build.VERSION.SDK_INT < 29` et que le stockage n'est pas chiffré (`DevicePolicyManager.getStorageEncryptionStatus`), Paramètres affiche une ligne d'information discrète. **Non vérifié** sur un appareil réel.
- **Format de sauvegarde :**
  - en-tête versionné ;
  - drapeau `encrypted` ;
  - sel et paramètres de dérivation dans l'en-tête ;
  - corps chiffré en AES-GCM.

  Une sauvegarde chiffrée se restaure sur les trois cibles (test de CI).

  **Format 1, tel qu'écrit (lot S1, 2026-12-29)**, dans l'ordre :
  1. `PISCASAV`, huit octets ASCII ;
  2. la longueur de l'en-tête (entier de 32 bits, gros-boutiste), puis l'en-tête en JSON : `format`, `schema`, `app`, `createdAt` (millisecondes UTC), `encrypted`, `farms` et `batches` (nombre de fermes et de lots, sans ceux qui ont été supprimés). **Aucun nom de ferme** : l'en-tête reste lisible sans le code. Un lecteur ignore un champ qu'il ne connaît pas ;
  3. le corps : la longueur de la liste des fichiers, cette liste en JSON (`name`, `size`), puis leurs octets à la suite. Les fichiers sont `database`, `settings` et `crash-journal` ; les deux derniers manquent s'ils n'existent pas encore ;
  4. l'empreinte SHA-256 de tout ce qui précède. Elle dit qu'un fichier est coupé ou abîmé, pas qui l'a écrit.

  Le chiffrement (lot S3) ne porte que sur le corps : la liste des fichiers n'est donc pas lisible sans le code, l'en-tête si. L'écran lit les noms des fermes dans le corps, une fois ouvert ; ce qui sera remplacé (CA-41.3) se lit dans la base actuelle, jamais dans le fichier.
- **Dérivation :** PBKDF2-HMAC-SHA256 à 310 000 itérations par défaut, en attendant de vérifier une implémentation d'Argon2 multiplateforme. Ce choix est à confirmer en M2, sur le temps de calcul de l'appareil de référence (≤ 1 s).
