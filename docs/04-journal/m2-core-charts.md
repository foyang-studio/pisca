# Journal du lot core:charts (M2)

- Demandé par la coordination le 2026-12-25 : module `core:charts`, thème Vico tiré des tokens, `GrowthChart` (composants.md §13, ENF-5.7), garde Konsist, previews et images. Branché sur aucun écran.
- Branche `m2/core-charts`, partie en local de `4291a02` (PR #24) avant sa fusion, puis replacée sur `main`.

## 1. Ce qui est fait

| Étape | Contenu | Preuve |
|---|---|---|
| Vico 3.4.0 (ADR-001) | `compose-m3` compilé sur Android, JVM et Wasm. Gradle retient material3 1.13.0 (1.9.0 demandé), Kotlin 2.5.0, foundation, runtime et ui 1.13.0. Poids mesuré avec une courbe branchée pour la mesure puis retirée : APK +98 Ko, `.wasm` +1,18 Mo. Retenu par la coordination | ADR-001, ligne Vico |
| Formateurs (`core:ui`) | `WeightFormatter` (« 235 g », « 1,24 kg », lecture « 1,24 kilogramme »), `CycleDayFormatter` (« J12 », « jour 12 »), `PiscaNumbers.percent`, et leurs enveloppes composables | `WeightFormatterTest` |
| Tokens | `comp.growthChart` dans `base.json`, régénérés en Kotlin, CSS et JSON. `TextScaleTokens` devient public pour que les previews des autres modules montent à 200 % | `tokens.py` |
| `core:charts` | `PiscaChartTheme` (thème Vico depuis les tokens, chiffres tabulaires), `GrowthChart` : phrase-titre, tracé (bande de fourchette en décoration, courbe prévue, pesées, anneau pour une pesée à vérifier, ligne « Hors table »), légende, repère au toucher, « Voir en tableau », résumé TalkBack, tracé progressif coupé par la réduction des animations | 7 previews × 3 modes : 21 images ; `GrowthChartSemanticsTest` (3 tests) |
| Garde Konsist | Vico n'est importé que sous `tech.foyang.pisca.core.charts` | Une violation volontaire dans `feature:today` refusée, puis retirée |
| Porte M6 | `wasmJsBrowserDistribution` échoue à la configuration (dépôt de binaryen refusé par `settings`) : ligne ajoutée à la porte de M6, sans contournement | `jalons.md` |

## 2. Ce qui a coincé

- Sans pesée, la couche de pesées n'existe pas et l'espacement des points valait zéro : le zoom « tout le contenu » divisait par zéro et le test d'image tombait en manque de mémoire. L'espacement vaut maintenant la taille d'un point.
- Les images de référence viennent du workflow `roborazzi-record` sous Ubuntu ; celles enregistrées sous Windows pendant le travail ne sont pas versionnées.

## 2 bis. Reprise après la revue

| Point de la revue | Correction | Preuve |
|---|---|---|
| Barre oblique devant l'apostrophe | Apostrophe typographique « ’ » dans les textes de `core:charts`. Garde `ResourceRulesTest` : aucun `\'` dans un `strings.xml` de `composeResources` | La garde a d'abord refusé les deux lignes fautives ; aucun autre module touché (la #20 vérifiée aussi : rien) |
| Signe perdu sous le kilo | La lecture dit le mot « moins », tiré des ressources (`weight_spoken_minus`), au-dessus comme au-dessous du kilo. Montants : déjà « moins » (`money_spoken_negative`) ; jours de cycle : refus d'un jour négatif | `WeightFormatterTest`, `WeightTextTest` (ressources réelles) ; mutation « signe retiré » refusée |
| « 2 kilogramme » | Pluriel décidé sur la valeur arrondie lue : 1 994 g « 1,99 kilogramme » ; 1 995, 1 999 et 2 000 g « 2 kilogrammes » | Mutation « pluriel sur les grammes bruts » refusée |
| Deux pesées le même jour | Le tableau en donne deux lignes, dans l'ordre de saisie, la valeur prévue du jour sur chacune ; l'anneau suit la pesée, pas le jour | `tableLines`, `flaggedWeighings`, lecture des deux lignes ; mutations « une ligne par jour » et « anneau par jour » refusées |
| Une seule pesée | Le titre donne le poids et le jour (« Première pesée : 228 g, J12 »), lu « 228 grammes, jour 12 » ; plus de vitesse annoncée | `oneWeighingTitleGivesTheWeightAndTheDayNotASpeed` |

`WeightNotation` regroupe les noms lus par unité (`SpokenUnit`) : avec le mot « moins », le constructeur dépassait la limite de paramètres de detekt.

## 3. Non vérifié

- Le repère au toucher et le tracé progressif sur un vrai téléphone ; la lecture du résumé par TalkBack lui-même (le test vérifie le texte, pas la voix).
- Le contraste de la bande de fourchette au soleil.
