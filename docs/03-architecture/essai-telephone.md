# Essayer Pisca sur un téléphone

La variante `essai` est l'app minifiée par R8, comme une version publiée, à installer sur un téléphone pour l'éprouver.

```powershell
./gradlew :androidApp:assembleEssai
```

L'APK est dans `androidApp/build/outputs/apk/essai/`. Il s'installe sans adb : copiez-le sur le téléphone, ouvrez-le depuis « Fichiers », autorisez cette source, puis « Installer ».

**Elle ne peut pas passer pour une version publiée :**

| | Version publiée | Essai |
|---|---|---|
| Identifiant | `tech.foyang.pisca` | `tech.foyang.pisca.essai` |
| Nom affiché | Pisca | Pisca essai |
| Version | `0.1.0` | `0.1.0-essai2`, code 2 |
| Clé | Clé définitive | Clé de débogage du poste |

- `verifier-apk-release.sh` refuse cet APK : « APK release signé avec la clé de débogage » (éprouvé le 2026-12-26).
- Rien ne change pour `release` : sans ses quatre variables de signature, son empaquetage est toujours refusé.
- L'essai et la vraie app s'installent côte à côte, sans partager leurs données.
- **À chaque nouvel APK remis**, montez `pisca.essaiNumber` dans `gradle.properties`. Construit sur le même poste, donc avec la même clé, il s'installe par-dessus le précédent et garde les données.
