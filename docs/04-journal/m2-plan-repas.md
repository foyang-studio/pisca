# M2 — Plan de repas et règle A11, en calcul pur

Rien n'est branché sur un écran, une table ni une notification. Les moteurs sont dans `core:domain` (`engine.meal`).

## 1. Ce qui est livré

| Partie | Contenu |
|---|---|
| Repas du jour (US-20, CA-20.1, CA-20.4, CA-20.5) | `MealPlanner` → `MealPlan` : heures, grammes entiers, granulé, référence, alertes de la ration ; température relevée, sinon celle de la ferme, sinon celle du pack, avec un signal |
| « À satiété » (US-20b) | Horaires de l'éleveuse, quantité du dernier jour où ce repas a été donné (`SameMeal`, voir §5), sinon la référence « à ajuster » ; `SatietyAdjustment` : ± une demi-boîte |
| Appétit (US-22) | `AppetiteEngine` : `k` entre `kMin` et `kMax`, borné à chaque pas ; la moitié le lendemain d'un refus |
| Économie (US-23) | `EconomySaving` : grammes et argent par semaine |
| Jeûne avant une pêche (US-24) | `HarvestFast` ; le repas à zéro porte la pêche qui l'arrête |
| Règle A11 (CA-20b.4) | `OverReferenceRule` → `OverReference` : jours de suite, écart sur 7 jours, enjeu, carte ou non |
| Packs | Aucune valeur nouvelle : `MealParameters`, `AppetiteParameters`, `HarvestFastParameters` et `OverReferenceReader` lisent des clés déjà présentes. `core:model` dépend de `kotlinx-datetime`, déjà utilisé, pour les heures |

Goldens **G12.1 à G12.11**, écrits avant le code.

## 2. Lectures : décision de la Coordination

Acceptées toutes par la Coordination le 2026-12-26.

| Point | Lecture retenue | Pourquoi |
|---|---|---|
| CA-24.1, « zéro 24 à 48 h avant » | Un repas à moins de `fastHoursMin` (24 h) de la pêche est à zéro | Le jeûne réel tombe alors entre 24 et 48 h, vérifié pour tous les horaires du pack et une pêche à toute demi-heure. Arrêter dès 48 h ferait jeûner plus que les 48 h de la source |
| Pêche sans heure | Comptée depuis minuit ; tout le jour est à zéro | Le jeûne est d'au moins 24 h ; un bac à un repas par jour pêché tard peut dépasser 48 h, l'écran gagne à demander l'heure |
| « Tout mangé vite » en économie | Ne fait pas monter `k` | Le bac est servi sous sa faim : il mange toujours vite, et l'appétit annulerait le mode |
| « Deux repas de suite » | Un pas tous les deux repas ; un repas non noté coupe la suite | Sinon le troisième repas compterait deux fois |
| Appétit « À satiété » | `k` n'apprend pas de ces repas ; un refus réduit quand même le lendemain de moitié | La quantité ne vient pas de `k` ; CA-22.3 parle d'eau et de santé, dans les deux modes |
| Lendemain d'un refus « À satiété » | Le surlendemain repart du dernier jour plein ; le jour du refus n'en est pas un (§5) | Reprendre « la veille » figerait la moitié pour toujours |
| Référence d'A11 | Ration calculée sans appétit, économie ni jeûne | Sinon un refus la diviserait par deux et la carte se tromperait de cause |
| A11 aujourd'hui | Le jour en cours ne compte que s'il dépasse déjà le seuil | Le premier repas du matin ne doit pas éteindre la carte |

Non couvert : `meals.intensiveDensityFishPerM3` (5 repas en élevage intensif) n'est cité par aucun critère du PRD ; « grosse vente » n'a pas de seuil, l'appelant décide ce qu'il passe ; le pas de 0,1 kg sans boîte (composants.md) n'est pas dans le pack.

## 3. A11 et l'écart G6.1

A11 compare à la ration calculée, celle dont G6.1 doute au granulé de 6 mm. À 600 g et 28 °C, la référence vaut 2,93 % et la table de terrain 1,92 % : le seuil de + 25 % tombe à 3,66 %, soit **1,91 fois la table de terrain**. Si G6.1 se tranche en faveur du terrain, la carte se déclenche trop tard, et son enjeu est sous-estimé. La règle ne change pas : seule la référence bougera.

## 4. Les tests mordent

Treize mutations, chacune refusée par un test nommé : pas compté à chaque repas vite mangé, économie qui monte, hausse non bornée, jeûne à 48 h, 24 h pile à zéro, surlendemain reparti du jour réduit, appétit du soir appliqué au matin, heures choisies ignorées, quantité négative, économie d'un seul jour, 25 % pile déclenché, matin qui éteint la carte, jour en ration calculée compté.

Couverture des moteurs : aucun seuil Kover n'existait à cette date, `koverVerify` ne vérifiait rien (correction du 2026-12-26, `porte-m1.md`). Une branche de `MealPlanner` et une ligne de `HarvestFast` manquaient. Le seuil de 100 % existe depuis le lot des gardes de M1.

## 5. Correction : la quantité habituelle

Trouvé par la Revue sur la PR #32. La première version ne regardait que la veille : un repas non saisi ramenait la proposition à la référence, 1 046 g au lieu de 2 070 g environ, et un tap sur « Nourri » l'aurait enregistrée. Même chute au lendemain d'un refus si l'éleveuse avait cessé de nourrir.

`MealHabit` applique CA-20b.3 : le dernier jour où ce repas a été donné, 7 jours en arrière au plus (`meals.habitLookbackDays`, SpeciesPack 2.4.0). Un jour de refus, son lendemain réduit et tout ce qui précède une pêche prévue ne comptent pas. Goldens **G12.12 à G12.16**.

- **À enregistrer avec chaque repas** : son rang et le nombre de repas prévus ce jour-là (`MealSlot`). Sans eux, le « même rang » ne se retrouve pas un jour où un repas manque.
- **Le nombre de repas a changé** : le total du dernier jour complet, partagé (G12.27 à G12.30, voir m2-libre-choix.md §2). La première lecture gardait la quantité des heures communes : deux repas de 4 000 g passés à quatre auraient proposé 10 092 g.
- **G12.7** garde ses valeurs. Son test part désormais d'une habitude de l'avant-veille, puisque le jour du refus ne compte plus.
- **Trous de test de la #32 comblés** : la référence par repas ne bouge pas au lendemain d'un refus ; l'économie se compte aussi avec un appétit différent de 1.
- **Neuf mutations**, chacune refusée par un test nommé : veille seule, huitième jour accepté, rang ignoré, jour de refus repris, lendemain réduit repris, pêche à venir comptée, pêche passée ignorée, référence réduite par le refus, économie à k = 1.
