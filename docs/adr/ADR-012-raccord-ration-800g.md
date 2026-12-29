# ADR-012 — Raccord de la ration autour de 800 g (constat C9)

- **Statut** : **accepté le 2026-12-10, option 1**, par délégation du fondateur (« fais au mieux »). Le fondateur a précisé qu'Audrey nourrit à satiété toutes les 4 h, de 7 h à 19 h : pour elle, la ration calculée est une **référence** qui sert à comparer et à alerter (PRD US-20b), pas une consigne. L'option 1 retenue donne la référence la plus juste sur sa zone de 550 à 700 g
- **Décideur** : ingénieur principal pour la règle ; **le fondateur** pour le changement des exemples chiffrés du PRD (§4)
- **Origine** : rapport de revue de la phase 1, constat C9. Pack : `ration.faoTable`, `ration.above800g`, `feedingTable`

## Contexte

Aujourd'hui, la ration en pourcentage de la biomasse vient :
- **jusqu'à 800 g**, de la table FAO (poids × température, interpolation bilinéaire, valeur de bord au-delà du dernier point d'appui de 550 g) ;
- **au-delà**, de la table Oladele (milieu de bande, sans température).

D'où deux défauts relevés par la Revue :
1. **Une marche :** à 28 °C, la ration vaut 3,1 % à 799 g, puis 1,5 % à 801 g. Elle est **divisée par deux d'un jour à l'autre**.
2. **Un écart sur la zone d'Audrey :** entre 500 et 800 g, la FAO donne 3,1 % ; la table de terrain (`feedingTable`, Oladele) donne 1,6 à 2,1 %, soit environ **+55 % à 550 g**. L'écart croît avec le poids : **+77 % à 700 g** et **+91 % à 800 g** (calcul de la Revue de la PR #4). Une ration trop haute dégrade l'IC, que l'objectif O4 mesure.

## Options

| Option | Règle | Effet à 600 g et 28 °C | Continuité |
|---|---|---|---|
| 0. Statu quo | FAO puis Oladele à 800 g | 3,10 % | Marche de 3,1 à 1,5 % |
| **1. Raccord progressif de 550 à 900 g** | Moyenne pondérée de la FAO et de la table de terrain ; le poids de la table de terrain croît linéairement de 0 à 550 g jusqu'à 1 à 900 g | **2,93 %** | Continue |
| 2. Raccord tardif de 700 à 900 g | Même formule, mais FAO pure jusqu'à 700 g | 3,10 % | Continue ; pente deux fois plus forte |
| 3. Plafond par la table de terrain | `min(FAO, plafond de la table de terrain)` sur toute la plage | 1,9 % | Marche à l'endroit où le plafond s'applique ; ration divisée d'un tiers dès 300 g |

## Décision proposée : option 1

**Définitions.**
- `T` : température de l'eau.
- `FAO(W, T)` : la table FAO actuelle.
- `Terrain(W)` : interpolation linéaire entre les **milieux de classe** de `feedingTable`, chaque classe prise à la valeur milieu de sa fourchette.

**Formule.**

```
α(W)       = clamp((W − 550) / (900 − 550), 0, 1)
facteurT   = FAO(550, T) / FAO(550, 28)
pct(W, T)  = (1 − α) × FAO(W, T) + α × Terrain(W) × facteurT
```

**Choix de paramètres (HYPOTHÈSES).**
- **550 g** est le dernier point d'appui de la FAO : on ne quitte la FAO que là où elle cesse d'avoir des données propres.
- **900 g** est le milieu de la première bande d'Oladele. Au-delà, la table de terrain s'applique seule, comme aujourd'hui.
- **Température :** la table de terrain n'a pas de colonne de température. On la suppose donnée à 28 °C, et on l'ajuste par le même rapport que la FAO au bord de sa table. Sans cet ajustement, une eau froide recevrait la même ration qu'une eau chaude au-delà de 900 g.

**Valeurs** (% de la biomasse par jour, calculées par script le 2026-12-10 sur les packs de `main`) :

| Poids (g) | 28 °C, avant | 28 °C, après | 26 °C, avant | 26 °C, après |
|---|---|---|---|---|
| 500 | 3,16 | 3,16 | 2,86 | 2,86 |
| 550 | 3,10 | 3,10 | 2,80 | 2,80 |
| 600 | 3,10 | 2,93 | 2,80 | 2,65 |
| 700 | 3,10 | 2,52 | 2,80 | 2,28 |
| 799 | 3,10 | 2,05 | 2,80 | 1,85 |
| 801 | **1,50** | 2,04 | **1,50** | 1,84 |
| 900 | 1,50 | 1,50 | 1,50 | 1,35 |
| 1 000 | 1,30 | 1,44 | 1,30 | 1,30 |
| 1 250 | 1,30 | 1,30 | 1,30 | 1,17 |

**Continuité :** de 300 à 1 500 g à 28 °C, un gain de 7 g (une journée de croissance rapide) change la ration de **2,6 % au plus**, contre −52 % aujourd'hui au passage de 800 g.

**Pourquoi pas l'option 2 ?** Elle garde les exemples du PRD intacts, mais laisse l'écart de +55 % sur 550-700 g, exactement la zone d'Audrey. **Pourquoi pas l'option 3 ?** Elle abandonne la FAO là où elle est la meilleure source (classes 100-300 et 300-800 g, avec température), et crée une marche ailleurs.

## Conséquences

### Pack (SpeciesPack, version mineure 2.1.0, en M2)

Nouvel objet `ration.blend` :
- `fromG` : 550 ;
- `toG` : 900 ;
- `fieldReferenceC` : 28.

Les trois valeurs sont des HYPOTHÈSES, de confiance moyenne et modifiables. La note dit d'où vient chaque borne. `above800g` reste dans le pack, comme source de la table de terrain au-delà de 900 g.

### Golden tests et PRD à changer : décision du fondateur

| Réf. | Aujourd'hui | Après |
|---|---|---|
| G1.5 | 600 g, 28 °C : 3,1 % | **2,93 %** |
| G1.6 | 900 g : 1,5 % | 1,5 % à 28 °C ; **1,35 % à 26 °C** |
| G1.9 et CA-20.3 | 238 poissons à 600 g, 28 °C : 4,43 kg/j, **2,2 kg par repas** | 4,19 kg/j, **2,1 kg par repas**. Avec une boîte de 180 g : **11,5 boîtes** au lieu de 12,5, arrondies à la demi-boîte. L'exemple de 05 §8 affichait « 12 boîtes » |
| CA-20.6 | « au-delà de 800 g, la table Oladele s'applique » | « de 550 à 900 g, raccord progressif (ADR-012) ; au-delà, la table de terrain » |
| Nouveau G1.12 | — | Continuité : pour tout W de 300 à 1 500 g, `|pct(W+7) − pct(W)| / pct(W) ≤ 3 %` à 26 et 28 °C |

### Ce qui reste à valider sur le terrain
- **Les chiffres d'Audrey** (`recueil-audrey.md` : ration réellement donnée, sacs consommés) sont la seule preuve qui départagera la FAO et la table de terrain sur sa ferme. Si ses chiffres sont proches de la FAO, on rapproche `fromG` de 800 g.
- **La ration qui apprend** (I10, M5) ajuste ensuite `k_appétit` sur les restes. Elle corrige une erreur de table, mais lentement : elle ne remplace pas ce raccord.

### Non vérifié
- La justesse biologique du raccord n'est pas prouvée. C'est une règle de continuité entre deux sources, pas une mesure.
- L'ajustement de la table de terrain à la température est une extrapolation.

## Complément du 2026-12-26 : table de terrain seule

L'éleveur peut choisir la table de terrain à tous les poids (CA-29.1, ENF-8.4). Elle garde alors l'ajustement de température de cet ADR, y compris sous 550 g. Le raccord FAO et terrain reste la proposition par défaut. Décision de la coordination, à revoir par le fondateur.

## Complément du 2026-12-28 : la table de terrain devient la proposition

Décision de la Coordination, à revoir par le fondateur. À qui n'a pas choisi, l'app propose la table de terrain ; le raccord, dont la formule ne change pas, reste au choix.

- **Pourquoi :** sur le cycle d'Oladele (551 kg d'aliment), le raccord demande 825,8 kg (+50 %, indice 1,94) et la table de terrain 611,7 kg (+11 %, indice 1,44). L'excès vient des mois 4 à 6 (G6.1, G6.1b).
- **Ce qui ne bouge pas :** la carte « au-dessus de la référence » compare toujours au raccord (CA-20b.4), quelle que soit la table du bac.
- **Ce n'est pas une preuve :** la table de terrain et le cycle d'Oladele ont la même source. L'écart qui reste (+11 %) est écrit dans `golden-tests.md`. Il ne bloque plus la porte de M2 : le défaut vient d'une source du pack et reste modifiable. Des quantités réelles pourront le corriger plus tard.
