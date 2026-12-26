# Intégration continue

Décision : ADR-003 (GitHub Actions ; runners hébergés Ubuntu et Windows ; tests sur émulateur lancés à la main sur le PC du fondateur, §3). Les workflows sont dans `.github/workflows/`. Les versions des actions sont vérifiées à la source (API GitHub Releases, le 2026-12-10) :
- `actions/checkout` v7.0.1 ;
- `actions/setup-java` v6.3.0 ;
- `gradle/actions/setup-gradle` v6.4.1 ;
- `actions/upload-artifact` v7.0.2.

## 1. Workflows

| Fichier | Job | Runner | Déclenchement | Ce qu'il fait | Bloque une PR |
|---|---|---|---|---|---|
| `ci.yml` | `packs` | `ubuntu-latest` | Push sur `main` et chaque PR (une seule exécution par push de PR) | Schémas et cohérence des packs (`verifier.py --strict`, ADR-007) ; régénération des tokens et des contrastes de la phase 2, puis contrôle que les fichiers générés sont à jour | Oui, **dès maintenant** |
| `ci.yml` | `build-test` | `ubuntu-latest` | Push sur `main` et chaque PR (une seule exécution par push de PR) | Si le projet Gradle existe :<br>• catalogue contre l'ADR-001 ;<br>• `check` : tests JVM, Konsist, detekt, Spotless ;<br>• `verifyRoborazziJvm` ;<br>• `koverVerify` ;<br>• Android Lint ;<br>• compilation web ;<br>• restauration aller-retour (M2) ;<br>• tests de migration depuis chaque schéma publié (`tests.md` §2.5, à partir de M3) ;<br>• APK `release` minifié, signé avec une clé jetable et contrôlé (§4.1), et sa taille | Oui, à partir du spike de M1 |
| `release.yml` | `apk` | `ubuntu-latest` | Étiquette `v*` | APK `release` signé avec la clé définitive (environnement `release`), contrôle de l'empreinte de la clé (§4.1). Le workflow existe ; il échoue avec un message tant que la clé, l'environnement et l'empreinte manquent (`signature-android.md`) | Non ; exigé avant toute remise |
| `package-msi.yml` | `msi` | `windows-latest` | Étiquette `v*`, ou manuel | MSI du desktop, avec JDK 25 | Non |
| — | Tests sur émulateur | **Poste du fondateur, hors GitHub** | À la main, avant chaque porte de jalon | `./gradlew :androidApp:connectedDebugAndroidTest`, puis Macrobenchmark P1-P9 | Non ; exigé à la porte de jalon |

**Avant le spike de M1**, les étapes Gradle se signalent et passent, sans échouer : le dépôt n'a pas encore de projet Gradle. Le job `packs` est, lui, réel dès ce lot.

**Les images de référence sont le rendu Linux de la CI**, car le texte se rend légèrement autrement sous Windows (constat du spike). Pour enregistrer ou changer une image : lancer le workflow manuel `roborazzi-record` (Ubuntu), télécharger l'artefact `images-de-reference`, relire chaque image, puis la versionner. **La vérification des images ne fait foi qu'en CI** : sur un poste Windows, `verifyRoborazziJvm` échoue sur des références pourtant justes. La porte locale se lance donc avec `-x verifyRoborazziJvm`, et c'est la CI qui tranche.

**Rien ne se vérifie en enregistrant.** `gradle test` *enregistre* les images Roborazzi, il ne les compare pas. La CI lance `verifyRoborazziJvm` (constat du spike). Les images de référence sont versionnées, et une image changée se valide en PR en regardant le diff.

## 2. Protection de `main` : en place depuis que le dépôt est public

Le dépôt est **public** depuis le 2026-12-10 (révision de l'ADR-003). La protection de branche, refusée par l'API pour un dépôt privé en offre gratuite (HTTP 403), est donc devenue possible. Elle est active.

**État relu par l'API**, le 2026-12-10 (`GET /repos/Foyang-Studio/pisca/branches/main/protection` ; le dépôt s'appelle depuis `foyang-studio/pisca`, et c'est ce nom que prennent les commandes `gh --repo`) :
- historique linéaire exigé ;
- ni force-push, ni suppression ;
- check **« Packs et tokens »** requis sur les PR.

**À ajouter quand le projet Gradle sera sur `main`** (fusion du spike, PR #5) : le check « Build et tests (Android, JVM) » comme check requis. Sans cela, une PR qui casse la compilation peut être fusionnée.

La discipline d'équipe reste : seule la Coordination fusionne, après `revue:ok` et une CI verte (`docs/equipe.md`).

## 3. Tests sur émulateur : sur le poste, jamais par un runner attaché au dépôt

Le dépôt est **public** depuis le 2026-12-10 (révision de l'ADR-003). Un runner auto-hébergé attaché à un dépôt public peut exécuter le code d'une PR venue d'un fork **sur le PC du fondateur**. **Aucun runner auto-hébergé n'est donc attaché au dépôt**, et le workflow `ui-test.yml` est retiré (spike de M1).

Les tests d'instrumentation et les mesures Macrobenchmark se lancent à la main sur le poste, avant chaque porte de jalon. Les résultats sont consignés dans le journal du jalon.

## 4. Secrets

| Secret | Où | Utilisé par |
|---|---|---|
| Clé de signature Android (keystore en base64, mot de passe, alias) | Secrets d'**environnement** `release`, accessibles seulement depuis une étiquette `v*` (règle de déploiement de l'environnement). **Environnement à créer avant M2** : l'API n'en montre aucun (`GET …/environments` : 0, le 2026-12-10). Sur un dépôt public, les environnements et leurs règles sont disponibles sans offre payante ; à revérifier à la création | `assembleRelease` signé (M2) |
| Certificat de signature Windows | Idem | MSI signé (M7) |
| Clé privée des licences (ADR-011) | **Jamais en CI.** Gestionnaire de secrets du fondateur | Outil `tools/licence`, en local |

### 4.1 Contrôle du build signé (ENF-0.4)

La clé définitive ne sert qu'aux étiquettes `v*`. Une PR ne peut donc pas signer avec elle. Le contrôle se fait en deux temps :

- **Sur chaque PR**, le job `build-test` génère une **clé de test jetable** (`keytool`, valable le temps du job) et la passe à la configuration de signature `release` par les mêmes variables que l'étiquette. Le build `release` minifié passe donc par le vrai chemin de signature, sans aucun secret. Contrôles :
  - `apksigner verify` réussit ;
  - le certificat n'est pas celui de débogage (« Android Debug ») ;
  - R8 : la garde de `tests.md` §2.4 sur l'APK `release`.
- **Sur l'étiquette `v*`**, le job `apk` de `release.yml` signe avec la clé définitive, puis compare l'empreinte SHA-256 du certificat à celle versionnée dans `signing/empreinte-android.txt`. Cette empreinte est publique : elle identifie la clé sans permettre de signer. Une empreinte différente fait échouer le job. Une autre clé ferait perdre à Audrey sa sauvegarde automatique (ADR-015 §4) et ses mises à jour.

Le parcours de remise se joue sur une variante minifiée (`tests.md` §2.6), sur l'appareil de référence et pas en CI.

**En place** (M2, branche `m2/build-release`) :
- la signature `release` se lit par quatre variables (`PISCA_RELEASE_KEYSTORE`, `PISCA_RELEASE_STORE_PASSWORD`, `PISCA_RELEASE_KEY_ALIAS`, `PISCA_RELEASE_KEY_PASSWORD`, dans `pisca.android.application.gradle.kts`) ; sans elles, tout empaquetage `release` échoue avec la liste de ce qui manque. La clé de débogage ne signe plus jamais un build `release` ;
- sur chaque PR, `build-test` crée la clé jetable avec `keytool` dans le dossier temporaire du runner, l'efface en fin de job, et ne la publie jamais en artefact ;
- les trois contrôles et la comparaison d'empreinte sont dans `.github/scripts/verifier-apk-release.sh`, le même script pour la PR et l'étiquette ;
- `release.yml` existe. **Reste au fondateur** : la clé définitive, l'environnement `release` et ses quatre secrets, puis l'empreinte versionnée dans `signing/empreinte-android.txt` (`signature-android.md`). D'ici là, une étiquette `v*` fait échouer le job avec un message clair.

Preuves par violation (le 2026-12-26) : un APK signé par la clé de débogage, passée par les mêmes variables, est refusé (« CN=Android Debug ») ; une empreinte différente est refusée, et l'absence du fichier d'empreinte aussi ; une classe `tech.foyang.pisca.demo` de `main`, créée et lue au démarrage **sans règle de conservation**, est refusée. R8 la fusionne dans d'autres classes : le dex n'en montre plus le paquet, `mapping.txt` garde son nom d'origine, et c'est lui que la garde lit (revue de la #30). Une constante, que le compilateur recopie, échappe aux deux : Konsist refuse tout paquet `…demo` ou `…fake` hors d'un jeu de sources `debug`. La clé jetable et une empreinte conforme passent, y compris la ligne `SHA256:` de keytool copiée telle quelle.

`release.yml` épingle ses actions par SHA de commit, puisqu'il tient la clé définitive, et refuse une étiquette posée hors de `main`. La clé n'est sur le disque que pendant le build : posée après la dernière action de préparation, effacée avant les contrôles et la publication.

Le même schéma vaudra pour l'installeur desktop signé, quand il sera remis.

Aucun secret n'est dans le dépôt (ENF-7.1). Les journaux de CI masquent les secrets, et les builds de PR n'y ont pas accès.

## 5. Budget

Le dépôt est public : **les minutes des runners hébergés par GitHub sont gratuites** (ADR-003 révisée). Il n'y a plus de plafond de 12 $ à surveiller.

Deux règles restent :
- **une seule exécution par push de PR** (§1) : chaque échec arrive une fois, pas deux ;
- `package-msi` (Windows) reste sur étiquette ou à la main, parce qu'il est lent et qu'on n'en a pas besoin à chaque PR.

L'estimation de l'ancien budget (1 500 min par mois) était fausse, comme l'a relevé la Revue de la PR #4 : 36 exécutions × 12 min × 4,33 semaines donnent environ 1 870 min, et le doublon d'exécution les doublait. Elle n'a plus d'objet.

## 6. Non vérifié à ce stade

- **Les workflows n'ont tourné que pour le job `packs`.** Les étapes Gradle n'ont jamais été exécutées : les noms de tâches (`checkVersionsAgainstAdr`, `reportApkSize`, `:benchmark`) sont ceux que M1 doit créer.
- **`release.yml` n'a jamais tourné** : il ne se déclenche que sur une étiquette `v*`, et ni la clé définitive ni l'environnement n'existent. Son premier passage se fait avec le fondateur, à la porte de M2.
- **Le chemin du MSI** dépend de la configuration de Compose Desktop. À ajuster au spike.
