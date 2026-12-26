# Signature Android : marche à suivre du fondateur

Ces étapes vous reviennent : la clé, l'environnement `release`, ses secrets et les étiquettes. Le dépôt n'en contient aucun, et aucun autre membre de l'équipe ne les crée. Contexte : `ci.md` §4.1, ENF-0.4, R-5. Faites-les **avant le premier APK remis à Audrey** (porte de M2). Une autre clé, plus tard, ferait perdre à Audrey sa sauvegarde automatique et ses mises à jour.

## 1. Créer la clé définitive, une fois, sur votre poste

```powershell
keytool -genkeypair -keystore pisca-release.jks -storetype PKCS12 -alias pisca -keyalg RSA -keysize 4096 -validity 10000 -dname "CN=Foyang Studio, O=Foyang Studio"
```

- Choisissez un mot de passe long, et gardez-le dans votre gestionnaire de secrets. En PKCS12, le mot de passe de la clé est celui du fichier.
- Gardez `pisca-release.jks` hors du dépôt, avec deux copies hors ligne. Sans elle, plus aucune mise à jour de Pisca ne s'installe par-dessus l'ancienne.

## 2. Versionner l'empreinte publique

```powershell
keytool -list -v -keystore pisca-release.jks -alias pisca
```

Copiez la ligne `SHA256:` telle quelle dans `signing/empreinte-android.txt`, seule, puis proposez-la par une PR. L'empreinte est publique : elle identifie la clé sans permettre de signer. Tant que ce fichier manque, `release.yml` échoue avec un message, et rien n'est publié.

## 3. Créer l'environnement `release`

Dans GitHub, *Settings → Environments → New environment* : nom `release`. Sous *Deployment branches and tags*, choisissez *Selected branches and tags*, puis ajoutez la règle d'étiquette `v*`. Seule une étiquette `v*` atteint alors ses secrets ; une PR n'y a jamais accès.

Sans autre règle, quiconque peut pousser une étiquette `v*` atteint ces secrets. Fermez ce passage de deux façons :

- dans l'environnement `release`, cochez *Required reviewers* et ajoutez-vous : chaque signature attend votre accord ;
- dans *Settings → Rules → Rulesets → New tag ruleset*, visez `v*` et cochez *Restrict creations*, *Restrict updates* et *Restrict deletions*, avec vous seul en *Bypass list*.

## 4. Y ranger les quatre secrets

```powershell
[Convert]::ToBase64String([IO.File]::ReadAllBytes("pisca-release.jks")) | gh secret set PISCA_ANDROID_KEYSTORE_BASE64 --env release --repo foyang-studio/pisca
```

```powershell
gh secret set PISCA_ANDROID_STORE_PASSWORD --env release --repo foyang-studio/pisca
```

```powershell
gh secret set PISCA_ANDROID_KEY_PASSWORD --env release --repo foyang-studio/pisca
```

```powershell
gh secret set PISCA_ANDROID_KEY_ALIAS --env release --repo foyang-studio/pisca --body pisca
```

`gh` demande chaque mot de passe sans l'afficher. Il ne le garde pas dans l'historique.

## 5. Publier une version

Poussez une étiquette `v…` sur un commit de `main`. `release.yml` signe l'APK, puis vérifie la signature, le certificat, R8 et l'empreinte. L'APK se télécharge dans l'artefact `pisca-apk-v…` de l'exécution, gardé 14 jours. Un secret absent ou une empreinte différente font échouer le job, avec la raison.

## Sur le poste : construire un APK release

Sans les quatre variables `PISCA_RELEASE_KEYSTORE`, `PISCA_RELEASE_STORE_PASSWORD`, `PISCA_RELEASE_KEY_ALIAS` et `PISCA_RELEASE_KEY_PASSWORD`, `assembleRelease` refuse de signer. La clé de débogage ne signe plus jamais un build `release`. Pour un essai local, une clé jetable suffit, comme en CI :

```powershell
keytool -genkeypair -keystore "$env:TEMP\pisca-essai.p12" -storetype PKCS12 -alias essai -keyalg RSA -keysize 2048 -validity 1 -dname "CN=Pisca essai" -storepass essai-local -keypass essai-local
```

```powershell
$env:PISCA_RELEASE_KEYSTORE = "$env:TEMP\pisca-essai.p12"; $env:PISCA_RELEASE_STORE_PASSWORD = "essai-local"; $env:PISCA_RELEASE_KEY_ALIAS = "essai"; $env:PISCA_RELEASE_KEY_PASSWORD = "essai-local"; ./gradlew :androidApp:assembleRelease
```

Un APK signé ainsi ne s'installe pas par-dessus celui d'Audrey. Il ne sert qu'aux essais.
