# Porte de M1 : relevé

Relevé du 2026-12-26, sur la tête `c1278a8` (M1e, PR #37). Il dit ce qui est mesuré, ce qui demande un appareil et ce qui manque. **La porte n'est pas franchie.**

## 1. Les cinq points de `jalons.md`

| Point | État | Relevé |
|---|---|---|
| Accueil en moins de 2 minutes, sans réseau | **Non prouvé** | Sans réseau : tenu, parcours réussi en mode avion, et l'APK release ne demande pas la permission `INTERNET`. Durée : environ 5 min 45 s au premier essai réel. Voir §7 |
| Démarrage mesuré (non bloquant) | **Mesuré** | Médiane 428,5 ms, maximum 492 ms, jusqu'à la première image. Voir §7 |
| Taille de l'APK (alerte) | **Tenu** | 7,28 Mo pour les quatre architectures (CI, run 51935314768). Environ 3,65 Mo pour arm64 seul, calculé en retirant les trois autres. Cible : 15 Mo |
| Contrastes à 0 échec | **Tenu** | 6 240 paires vérifiées par `tokens.py`, 0 échec |
| Vitesse réelle consignée, calendrier recalculé | **À décider** | Voir §4 |

## 2. Les cibles de `qualite.md` bloquantes dès M1

| Cible | État | Relevé |
|---|---|---|
| Q5, rien sur le fil principal | **Manque** | Pas de StrictMode en debug, et aucune garde Konsist n'exige des DAO `suspend` ou `Flow`. À la lecture, les DAO le sont tous. La recherche, elle, calcule sur le fil principal (déclaré dans M1d) |
| Q6, polices ≤ 1,1 Mo | **Tenu** | 1 064 232 octets embarqués, gardés par `EmbeddedFontsTest`. Voir §3 |
| Q9, couverture | **Garde absente** | Mesurée à la main : moteurs 99,8 % des lignes et 99,2 % des branches, donc **sous les 100 % exigés**. Détail au-dessous |
| Q10, accessibilité | **En partie** | Contrastes et images à 200 % : faits. Aucun test ne vérifie la hauteur des cibles tactiles. TalkBack n'a été écouté sur aucun appareil |
| Q11, zéro avertissement, zéro `TODO` | **Tenu, en partie gardé** | `allWarningsAsErrors`, detekt et lint cassent le build. Aucun `TODO` dans le code, mais aucune garde ne les cherche |
| Q14, parcours en mode avion | **À faire sur un appareil** | Exigé à chaque porte |

**`koverVerify` ne vérifie rien.** La CI l'exécute à chaque PR, mais aucun seuil n'est écrit, ni maintenant ni dans l'historique du dépôt. Il ne peut donc pas échouer. La phrase « seuil de 100 % des moteurs vert (Kover) » de `m2-plan-repas.md` est fausse : il n'y a pas de seuil.

**Couverture mesurée** (rapports Kover de chaque module, 2026-12-26) :

| Code | Lignes | Branches |
|---|---|---|
| Moteurs (`core.domain.engine`) | 99,8 % (620/621) | 99,2 % (480/484) |
| Reste de `core:domain`, par ses propres tests | 62,2 % (143/230) | 75,3 % (113/150) |
| `core:data`, code écrit à la main | 98,1 % (462/471) | 81,9 % (118/144) |
| `core:data`, code généré par Room compris | 88,0 % (1450/1648) | 76,0 % (263/346) |

- **Moteurs :** il manque 3 branches dans `HeldCurve` (#29), 1 branche dans `MealPlanner` et 1 ligne dans `HarvestFast` (#34). Reste à voir s'il s'agit de code inatteignable.
- **Reste du domaine :** la plupart des manques sont des cas d'usage éprouvés depuis `core:data` (`CompleteWelcome`, `CorrectFarm`, `ReadFarmDraft`…). Le rapport du module ne les compte pas. Le seuil devra réunir les deux modules, sinon il refuserait du code testé.

## 3. Polices
**Tenu, rien ne change** (rappel de la Coordination, 2026-12-26). Le premier relevé citait un seuil périmé : 700 Ko, avec une alerte à 1 Mo. Le fondateur l'a remplacé le 2026-12-15 par **1,1 Mo de fichiers embarqués** (`m1a.md` §2 et §6). Les polices font 1 064 232 octets : l'accord Net reste. `jalons.md` et `qualite.md` sont mis à jour.

## 4. Vitesse
- Premier commit de M1a : 2026-12-15. Au 2026-12-26, cela fait 11 jours, soit 1,6 semaine, contre 3,25 prévues. M1 n'est pas clos.
- Pris au pied de la lettre, le §6 de `jalons.md` (écart de plus de 20 %) demande de multiplier toutes les durées restantes par ce rapport.
- **Ce rapport n'est pas fiable tel quel.** L'estimation suppose une personne seule. Plusieurs sessions ont travaillé en parallèle, et des moteurs de M2 sont déjà sur `main`. Il ne dit rien non plus du temps à passer sur un appareil.

**Décision de la Coordination (2026-12-26) :** le calendrier est recalculé à la clôture de M1, puis soumis au fondateur comme le §6 le prévoit.

## 5. Ce qu'il faut pour franchir la porte

**Sur ce poste :** fait, voir §6.

**Sur un téléphone Android, avec le fondateur :**
1. Installer l'APK, activer le mode avion et effacer les données de l'app.
2. Chronométrer l'accueil, du premier écran à Aujourd'hui, avec un bac et des dimensions tapées. Cible : moins de 2 minutes.
3. Refaire le parcours : corriger la ferme dans Paramètres, changer l'apparence, chercher, tourner le téléphone.
4. Écouter l'accueil avec TalkBack.
5. Relever le démarrage à froid : dix lancements, app arrêtée entre chaque.

Aucun de ces cinq points n'a été simulé. L'émulateur n'a pas été lancé : le poste manquait de mémoire, et `qualite.md` ne lui reconnaît qu'une valeur de tendance.

## 6. Le lot des gardes (décision de la Coordination, 2026-12-26)
Les §1 et §2 décrivent l'état d'avant ce lot. Depuis :

| Garde | Où | Violation refusée |
|---|---|---|
| Moteurs à 100 %, lignes et branches | `koverVerify` de `core:domain` | Un test de moteur retiré : « branches covered percentage is 99.706700, but expected minimum is 100 » |
| `core:domain` et `core:data` réunis à 80 %, sans le code de Room | `koverVerify` de la racine | Seuils portés à 99 pour l'essai, l'un après l'autre : « lines covered percentage is 98.452600, but expected minimum is 99 », puis « branches covered percentage is 96.161600, but expected minimum is 99 » |
| Fil principal surveillé en débogage | `watchMainThread`, `MainThreadWatchTest` | Surveillance retirée : « expected RuntimeException to be thrown, but nothing was thrown » |
| Un DAO est `suspend` ou rend un `Flow` | `DataRulesTest` | « fonctions de DAO bloquantes : [TankDao.tanksNow] » |
| Cibles de 48 dp qui ne se recouvrent pas, à 100 % et à 200 % | `TouchTargetTest` de chaque feature | Ligne de choix deux fois plus basse : « se recouvrent : Pas encore et Oui, il a commencé » |
| Aucun `TODO` | `TodoRulesTest` | « travail en attente dans le code : […/TodayUiState.kt:1] », et le même marqueur ajouté seul dans `ci.yml` |
| Un test qui lance l'app retire ensuite la surveillance du fil principal | `MainThreadWatchRulesTest` | Règle retirée de `SystemMarginsTest`, puis placée à l'intérieur de l'autre : « tests sans MainThreadWatchReset […] [SystemMarginsTest] » |

**Une garde que Gradle ne rejouait pas.** Les tests de `konsist` ne déclaraient comme entrées que les fichiers `.kt` des dossiers `src`. Un marqueur ajouté seul dans `ci.yml` rendait donc l'ancien résultat, vert. Tout ce que les gardes lisent est maintenant une entrée.

**Mesure des branches corrigée** : une première version de ce journal disait 95 %, sans l'avoir éprouvé. La mesure est 96,16 %.

**La recherche** se calcule maintenant hors du fil principal. StrictMode ne l'aurait pas vue : il signale le disque et le réseau, pas un calcul long. `SearchViewModelTest` le garde (violation refusée).

**Moteurs : ce qui a changé, sans toucher à un calcul ni à un golden.**
- `HeldCurve` : le cas « modèle absent sans pesée » n'existe pas, le modèle n'est absent que pour une pesée au-dessus de la courbe.
- `MealPlanner` : les `?:` après une valeur jamais nulle (les alertes, les heures du préréglage, l'habitude trouvée) ; et le pourcentage absent, que `TankFeeding` refuse déjà.
- `StockEstimator` : deux `checkNotNull` sur une base que la ligne d'avant vient de trouver.
- `MethodAdvisor` : la méthode d'une question n'est jamais nulle.
- `StockReading.gapTo` et l'heure de début de jour de `HarvestFast` : Kotlin générait un accès que personne n'appelle.
- Tests ajoutés : un jour négatif, un repas noté après l'heure du plan, un second comptage partiel plus fort, et plus de sorties qu'un comptage partiel n'en prouvait. Ces deux derniers sont calculés à la main avec l'ADR-006 §5.

## 7. Mesures sur téléphone (faites par la Coordination, 2026-12-26)
Xiaomi 2607DRA18G, Android 16, 8 Go de mémoire, écran 1280 × 2772, police du système à 1,15. APK `0.1.0-essai` (sha256 `83b4919f…`), mode avion, câble branché, batterie à 26 %, profil `speed-profile`.

- **Démarrage à froid**, `am force-stop` puis `am start -W`, `TotalTime` en ms : 490, 414, 476, 436, 412, 421, 465, 492, 419, 421. **Médiane 428,5, maximum 492.** Cible de Q1 : 1,5 s.
- **Mémoire :** 74 Mo (PSS) après le dernier démarrage.
- **Aucun plantage** : c'est le premier lancement de la version minifiée.
- **Défaut trouvé :** les barres du système recouvraient l'app, en haut et en bas. Corrigé dans une PR à part.

**Limites.** Mesuré sur l'accueil d'une base vide, pas sur Aujourd'hui avec une ferme. `TotalTime` s'arrête à la première image, pas à l'écran prêt à servir ; Q1 demande l'écran utilisable. Le téléphone d'Audrey peut être plus lent.

**Première configuration réelle**, par le fondateur, en mode avion. Premier affichage à 15:25:32, Aujourd'hui à 15:31:17 : **environ 5 min 45 s**, pauses comprises, à 3 s près (captures d'écran régulières). Aucun plantage.
- **Les 2 minutes de l'US-01 ne sont pas prouvées.** Rien n'est retiré du total.
- Ce n'était pas le scénario prévu : deux bacs au lieu d'un, l'un par son volume (1 000 L), l'autre rond (80 × 100 cm, 503 L).
- Deux longs arrêts pendant la saisie du bac rond, d'environ 1 min et 1 min 15 s. Leur cause n'est pas connue.
- L'essai a montré quatre défauts de l'accueil : l'app glissait sous l'heure à l'ouverture du clavier, un champ vide était traité comme une faute, une boîte sans poids était refusée, et un petit volume s'affichait « 0,0 m³ ».

**Ce téléphone porte une vraie ferme**, dans la version 1 de la base. Tout changement de table demande désormais une migration éprouvée.

**Pas encore fait :** une configuration chronométrée au scénario prévu, le parcours complet, TalkBack.

## 8. Contrôle de l'APK d'essai n° 2 (2026-12-28)
Construit depuis `c82f572`, sans aucune table de M2 : 7 293 058 octets, sha256 `df86d24c…b1bf3`, `versionCode` 2, `0.1.0-essai2`.

- **`verifier-apk-release.sh` refuse cet APK, et c'est attendu** : « APK release signé avec la clé de débogage ». Le script garde la version publiée ; on ne l'assouplit pas pour l'essai.
- **Données fictives.** Le script s'arrête à la clé, avant de les chercher. La recherche a donc été faite à part, avec ses motifs (paquets `demo` et `fake`) : 0 dans `mapping.txt`, 0 dans le dex.
- **Mise à jour.** Même identifiant et même certificat que l'essai 1 (`94108930…9ef5f3`), `versionCode` plus haut. Le schéma de la base est toujours le 1, même empreinte.
- **StrictMode** ne peut pas arrêter l'app : l'APK n'est pas débogable, et la surveillance ne se pose que sur une app débogable.

## 9. Trous relevés par la Revue, fermés (2026-12-28)
| Ce que rien n'éprouvait | Test | Violation refusée |
|---|---|---|
| L'ouverture courte dès la deuxième fois, dans l'app entière | `OpeningMemoryWiringTest` | `onSeen` vide, puis mémoire jamais lue |
| Une saisie retenue quand la porte change de premier écran | `RouteStackTest` | `held` et `leaving` gardés dans `resetTo` |
| Un recalage refusé à l'intérieur de la courbe, remplacé sans un mot par la courbe du pack | `HeldCurveTest` | Dernier point de la courbe refusé |
| La version courte fait fuir les silures moins loin | `SilureTest` | `SCATTER_SHORT` à 1 |
| Les silures entrent peu à peu | `SilureTest` | Présence à 1 dès le départ |

**Reste ouvert :** `remember` à la place de `rememberSaveable` pour la version de l'ouverture n'est refusé par aucun test.

## Non vérifié à ce stade
- Tout ce qui demande un appareil, listé au §5.
- **StrictMode sur un appareil.** Sur la JVM, il ne voit que les accès qui passent par Android, et pas la recherche d'un dossier qui existe déjà (violation jouée, non refusée). L'app de débogage n'a été lancée sur aucun téléphone avec cette surveillance : un accès au disque au démarrage l'arrêterait.
- Le seuil commun a été éprouvé en le relevant à 99, pas en retirant des tests jusqu'à passer sous 80 %.
- La taille d'arm64 seul est calculée, pas mesurée sur un APK découpé.
