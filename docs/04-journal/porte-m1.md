# Porte de M1 : relevé

Relevé du 2026-12-26, sur la tête `c1278a8` (M1e, PR #37). Il dit ce qui est mesuré, ce qui demande un appareil et ce qui manque. **La porte n'est pas franchie.**

## 1. Les cinq points de `jalons.md`

| Point | État | Relevé |
|---|---|---|
| Accueil en moins de 2 minutes, sans réseau | **À faire sur un appareil** | Sans réseau : l'APK release ne demande aucune permission `INTERNET`, il ne peut donc pas joindre le réseau. La durée ne se mesure qu'avec une personne et un téléphone |
| Démarrage mesuré (non bloquant) | **À faire sur un appareil** | Rien n'est mesuré depuis le spike (2 619 ms sur émulateur, une tendance). Le code n'appelle pas `reportFullyDrawn()`, et il n'y a ni module Macrobenchmark ni Baseline Profile |
| Taille de l'APK (alerte) | **Tenu** | 7,28 Mo pour les quatre architectures (CI, run 51935314768). Environ 3,65 Mo pour arm64 seul, calculé en retirant les trois autres. Cible : 15 Mo |
| Contrastes à 0 échec | **Tenu** | 4 784 paires vérifiées par `tokens.py`, 0 échec |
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

**Sur ce poste, un lot court :**
1. Kover : combler les cinq manques des moteurs ou les justifier, puis poser les seuils (100 % sur les moteurs, 80 % sur `core:domain` et `core:data` réunis, sans le code généré), avec une violation qui les prouve.
2. StrictMode en debug, et la garde Konsist sur les DAO.
3. Un test des hauteurs de cibles sur les écrans de M1.
4. La garde `TODO`.

**Sur un téléphone Android, avec le fondateur :**
1. Installer l'APK, activer le mode avion et effacer les données de l'app.
2. Chronométrer l'accueil, du premier écran à Aujourd'hui, avec un bac et des dimensions tapées. Cible : moins de 2 minutes.
3. Refaire le parcours : corriger la ferme dans Paramètres, changer l'apparence, chercher, tourner le téléphone.
4. Écouter l'accueil avec TalkBack.
5. Relever le démarrage à froid : dix lancements, app arrêtée entre chaque.

Aucun de ces cinq points n'a été simulé. L'émulateur n'a pas été lancé : le poste manquait de mémoire, et `qualite.md` ne lui reconnaît qu'une valeur de tendance.

## Non vérifié à ce stade
- Tout ce qui demande un appareil, listé au §5.
- La taille d'arm64 seul est calculée, pas mesurée sur un APK découpé.
