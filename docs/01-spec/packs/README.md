# Packs de données — format et règles

Toute valeur métier de Pisca (ration, seuil, dose, taux, barème, mention de reçu) vit dans un pack JSON versionné. Aucune constante métier dans le code (annexe §3.1, règle R10 de la méthode).

| Pack | Fichier (phase 1) | Contenu |
|---|---|---|
| `SpeciesPack` | `species/clarias-gariepinus.json` | Tables de ration et de température, repas, granulés, protéines, courbes de croissance, IC, densité, eau, mortalité, santé et doses, tri, récolte |
| `CountryPack` | `country/CM.json` | Devise, langue, fiscalité (IGS), mentions de reçu, moyens de paiement et frais, prix de marché par défaut, catégories de dépenses |
| `RulePack` | `rules/advisor-rules.json` | Les règles du conseiller (C §8 et A) : déclencheur, calcul, message, action, source, paramètres |

En M1, ces fichiers deviennent des ressources du module `core:packs`. Les fichiers de ce dossier sont la **source** relue en phase 1. Le module de M1 les copie ; un test vérifie que les deux copies sont identiques.

## Enveloppe commune

```json
{
  "packType": "SpeciesPack",
  "id": "clarias-gariepinus",
  "version": "1.0.0",
  "schemaVersion": 1,
  "updated": "2026-12-09",
  "status": "complete | provisional",
  "sources": { "<cléSource>": { "title": "...", "url": "...", "consulted": "2026-12-09" } },
  "...": "contenu propre au type"
}
```

## Une valeur

Toute valeur scalaire qu'un utilisateur ou un conseiller pourrait contester est écrite sous la forme d'un **objet valeur** :

```json
{ "value": 40, "unit": "kg/m3", "source": "A§0.8", "status": "HYPOTHESIS", "confidence": "medium", "editable": true }
```

- `status`, l'une de cinq valeurs :

  | Statut | Sens | `editable` | `confidence` |
  |---|---|---|---|
  | `SOURCED` | Citée telle quelle dans la source. La force de la preuve est le `sourceGrade` de la source (ci-dessous) | libre | — |
  | `CALCULATED` | Calculée à partir d'une source citée ; le calcul est dans `note` | libre | — |
  | `HYPOTHESIS` | Choix ou estimation de Pisca, défendable mais contestable | **toujours `true`** (annexe §3.1) | obligatoire |
  | `TO_CONFIRM` | Lue dans une source indirecte ; à confirmer dans le texte qui fait foi | libre | — |
  | `INVARIANT` | Règle d'intégrité, de sécurité ou de conception du produit. Ce n'est pas une affirmation sur le monde, donc ni une hypothèse ni une valeur sourcée. `note` dit pourquoi elle est figée | **toujours `false`** | — |

- `sourceGrade`, porté par **chaque entrée de `sources`** (une valeur SOURCED prend le grade de sa source) :

  | Grade | Sens | Exemples |
  |---|---|---|
  | `official` | Publié par l'autorité ou l'éditeur qui en répond, lu sur son propre canal | CGI sur impots.cm, tarifs MoMo sur mtn.cm, FAO sur fao.org |
  | `primary` | Le document d'origine, mais lu sur un hébergement tiers ; ou une publication scientifique primaire | Brochure IGS de la DGI lue sur lefisk.cm, projet de loi de finances sur rfp.cm, article de revue |
  | `secondary` | Résumé, synthèse ou document interne de Pisca | Recherches A et C, `conformite-cameroun.md`, résumé de l'AUDCIF |

  L'interface ne dit « source officielle » que pour le grade `official`. Ainsi, le barème IGS (brochure de la DGI lue sur lefisk.cm) est `SOURCED`, de grade `primary` : il est présenté comme « barème de la DGI (brochure de mars 2025) ».
- `confidence` : `low`, `medium` ou `high`, pour les HYPOTHÈSES.
- `editable` : `true` si la valeur est modifiable dans les paramètres avancés. **Toute HYPOTHÈSE est modifiable** (annexe §3.1) et l'interface la signale comme telle. **Aucun INVARIANT ne l'est.**
- `source` : une clé de `sources`, éventuellement suivie d'une précision (« A§0.8 », « hecht2013:p474 »).
- Les grandes tables (ration, courbes, listes de termes) portent `source` et `status` au niveau de la table, pas à chaque cellule. Quand une partie de la table n'a pas le statut de la table (par exemple les seuils d'alerte de l'eau), cette partie est écrite en objets valeur.

### Invariants (schéma 2)

| Pack | Clé | Pourquoi elle est figée |
|---|---|---|
| CountryPack CM | `receipt.numbering.sequentialNoGaps` | Intégrité de la numérotation des reçus |
| CountryPack CM | `receipt.numbering.cancellation` | Un reçu émis s'annule par un avoir, jamais par un effacement |
| CountryPack CM | `receipt.forbiddenClaims` | Formules que l'app ne doit jamais employer (`conformite-cameroun.md` §7) |
| SpeciesPack | `health.blacklist` | Produits jamais proposés comme traitement (golden G9.4) |
| RulePack | `ranking.maxCardsOnToday` | Le fil Aujourd'hui montre 3 cartes au plus (PRD, domaine K) |

Une clé ne devient `INVARIANT` que si la modifier casserait une garantie du produit. Un seuil métier, même très sûr, reste `SOURCED` ou `HYPOTHESIS`.

## Versionnement
- `version` suit SemVer : **majeure** quand le schéma ou le sens d'une valeur change ; **mineure** pour de nouvelles valeurs ; **corrective** pour la correction d'une valeur.
- Une ferme enregistre la version du pack avec chaque calcul figé (par exemple, la ration conseillée enregistrée dans `FeedingEvent`). Un changement de pack ne réécrit pas l'historique.
- Les surcharges de l'utilisateur sont stockées à part (`PackOverride` : clé, valeur, date). Elles survivent aux mises à jour de pack.

## Validation
- Schéma JSON par type de pack, dans `schema/` (draft 2020-12, écrits en phase 3, ADR-007), vérifié en CI.
- Contrôle de cohérence : `outils/verifier.py --strict`, lancé en CI à chaque push (job `packs`). Il vérifie aussi les **références entre packs** (`countryPack.x.y`, `speciesPack.x.y`).
- Tests de cohérence : chaque `source` existe dans `sources` ; chaque entrée de `sources` a un `sourceGrade` ; les tables sont monotones quand elles doivent l'être (la courbe de croissance croît) ; aucune valeur `HYPOTHESIS` n'est marquée `editable: false` ; toute valeur `INVARIANT` est marquée `editable: false`, et la liste des invariants est celle du tableau ci-dessus.

## Historique du schéma
- **Schéma 1** (packs 1.0.0, 2026-12-09) : statuts SOURCED, CALCULATED, HYPOTHESIS, TO_CONFIRM.
- **Schéma 2** (packs 2.0.0, 2026-12-10) : ajout de `sourceGrade` sur les sources et du statut `INVARIANT` (rapport de revue de la phase 1, C5 et C7). Clés déplacées ou restructurées :
  - `receipt.numbering.cancellation` et `receipt.forbiddenClaims` deviennent des objets ;
  - les seuils d'alerte de température et de pH (`water.thresholds`) deviennent des objets valeur ;
  - les coefficients d'enjeu de A1, A5, A6 et R19 passent dans `params.stakeShare` ;
  - les valeurs de `ranking` deviennent des objets valeur.
- **RulePack 2.0.1** (2026-12-10, phase 3) : R18 cite `countryPack.payments.mobileMoney`, la clé réelle, au lieu de `countryPack.mobileMoney`, qui n'existe pas. L'erreur a été trouvée par le vérificateur.
- **SpeciesPack 2.1.0 et RulePack 2.1.0** (2026-12-10, lot 3b) :
  - `ration.blend` : raccord de la ration de 550 à 900 g (ADR-012, accepté) ;
  - `ration.above800g.bandMembership` : la convention `fromG ≤ W < toG` est écrite ;
  - `meals.feedingModes`, `meals.defaultMode`, `meals.satietySchedulePresets` (« toutes les 4 h de 7 h à 19 h »), `meals.satietyPrefill` et `meals.satietyAdjustStepBoxes` : mode « À satiété » (PRD US-20b) ;
  - règle **A11** : quantité donnée au-delà de la référence de plus de `overReferencePct` (25 %) pendant `consecutiveDays` (3) jours. Les seuils sont des HYPOTHÈSES.

- **SpeciesPack 2.2.0** (2026-12-26, lot des moteurs d'élevage de M2) : `mortality.undeclaredDailyRate`, HYPOTHÈSE de confiance basse (ADR-006 §5), lue par l'estimation de l'effectif.

- **SpeciesPack 2.3.0** (2026-12-26, lot du jumeau du bac de M2) : `weighing.defaultSpreadPct` (10 %), `weighing.sampleConfidenceZ` (1,96), `growth.driftPctPerDay` (1 %/j), `growth.curveOnlySpreadPct` (25 %, CA-10.3), lues par l'estimation du poids moyen (ADR-006 §5) ; `weighing.implausibleGrowthFactor` (×3) et `weighing.implausibleWithinDays` (7 j), pesée incohérente du PRD §4. HYPOTHÈSES, sauf z (calculé).

- **SpeciesPack 2.4.0** (2026-12-26, quantité habituelle) : `meals.habitLookbackDays` (7 jours), HYPOTHÈSE de confiance basse ; `meals.satietyPrefill` devient `same_meal_last_given_day` (CA-20b.3).

- **SpeciesPack 2.5.0 et RulePack 2.2.0** (2026-12-26, libre choix de l'éleveur, US-29) : `meals.feedingModes` compte quatre méthodes ; la règle A11 vaut pour toutes sauf « Ration calculée » (CA-29.6). Aucune valeur nouvelle.

- **SpeciesPack 2.6.0** (2026-12-26, remplissage automatique des heures, CA-29.2) : `meals.minIntervalMinutes` (60 min), HYPOTHÈSE de confiance basse, décision de la coordination à revoir par le fondateur.

## Clés annoncées par les ADR, à créer

Une seule liste, pour n'en perdre aucune (Revue de la PR #4). Chaque clé entre dans le pack au jalon qui l'utilise, avec son statut.

| Clé | Pack | Annoncée par | Jalon |
|---|---|---|---|
| ~~`mortality.undeclaredDailyRate`~~ | SpeciesPack | ADR-006 §5 | **Créée** (2.2.0) |
| ~~`weighing.defaultSpreadPct`~~ | SpeciesPack | ADR-006 §5 | **Créée** (2.3.0) |
| ~~`growth.driftPctPerDay`~~ | SpeciesPack | ADR-006 §5 | **Créée** (2.3.0) |
| `receipt.numbering.seriesFormat` | CountryPack | ADR-010 | M3 |
| `locale.currency.rounding` | CountryPack | ADR-006 §4 (si une devise l'exige) | — |
| ~~`ration.blend`~~ | SpeciesPack | ADR-012 | **Créée** (2.1.0) |
