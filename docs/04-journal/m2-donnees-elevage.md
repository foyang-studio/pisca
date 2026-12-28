# M2, données, première partie : lots et événements d'élevage

Date : 2026-12-26. Aucun écran. Le schéma Room passe de la version 1 à la version 2, par des tables ajoutées ; celles de M1 ne changent pas.

## 1. Ce qui est livré

| Table | Contenu | Exigence |
|---|---|---|
| `batch` | L'en-tête du lot : bac, date, nombre de départ facultatif, poids et prix d'un alevin, poids visé | US-11, CA-10.1, CA-10.6 |
| `feeding_unit` | L'unité que l'éleveur nomme | CA-29.3 |
| `meal_event` | Le repas : jour, heure et rang au plan, nombre de repas du jour, grammes **ou** demi-unités, méthode, référence et version du pack | ADR-006 §4 |
| `appetite_event` | L'appétit noté après le repas | CA-22.1 |
| `death_event`, `sale_event`, `weighing_event` | Morts, ventes, pesées telles que saisies | CA-30.1, CA-31.1 |
| `count_event`, `stock_declaration_event` | Comptage total ou partiel ; fourchette ou « je ne sais pas » | CA-10.6, CA-82.1 |
| `unit_weight_event` | Le poids d'une unité, avec sa date d'effet | ADR-006 §4 |
| `opening_cost_event` | Sacs × prix et autres dépenses d'avant la reprise | CA-10.1 |
| `batch_totals` | Projection : morts, vendus, grammes donnés, ventes sans nombre, repas sans grammes | ADR-006 §1 |

- **Écriture.** L'événement, ses totaux et sa ligne d'outbox partent dans une seule transaction. Une correction est un événement inverse, qui répète les valeurs de l'original et le cite (`reversesId`, unique : on n'annule pas deux fois).
- **Lecture.** `ReadBatchStock` rend l'effectif, `fedMeals()` l'historique du plan de repas, `weighings()` les pesées. L'ordre est `occurredAt`, puis `seq`.
- **Reprise.** L'en-tête et les totaux connus s'écrivent ensemble, en `source = reprise`.

## 2. Lectures

Celles sans mention sont à confirmer.

| Point | Lecture retenue | Pourquoi |
|---|---|---|
| L'effectif n'est pas dans la projection | Il dépend du jour de lecture ; le moteur le calcule depuis les événements | L'ADR-006 §1 le cite parmi les projections, mais son §5 le recalcule à chaque lecture |
| Ventes d'avant la reprise connues en kg seulement (CA-10.1) | L'effectif devient « inconnu » jusqu'au comptage total ou à la déclaration qui suit. Une fourchette donnée pendant la reprise sert de base : rien n'est inconnu. **Décision de la Coordination** | Aucun nombre inventé |
| Heure des totaux de reprise | Une milliseconde avant la reprise ; l'effectif déclaré et le poids estimé sont à l'heure de la reprise | Une vente corrigée plus tard, à la même heure, reste avant l'effectif déclaré, qui fait foi |
| Repas déjà marqué (CA-21.4) | Un repas par lot, jour de la ferme et rang, relu dans la transaction ; un repas annulé redevient libre. **Décision de la Coordination**. Conséquence : passer de 2 à 4 repas en cours de journée ne redonne pas les rangs déjà marqués | Un horaire déplacé garde son rang (CA-20b.3) |
| Appétit d'un repas annulé | Il ne compte plus, même si le repas est marqué de nouveau. **Décision de la Coordination** | Il parlait d'un repas qui n'a pas eu lieu |
| Geste daté après maintenant, ou avant l'empoissonnement | Refusé | Le moteur ne sait pas lire un événement hors de la période du lot |
| Horloge qui recule ensuite | L'effectif se lit au jour du dernier événement | Un recul d'horloge ne doit pas empêcher de lire (PRD §4) |
| Retirer un bac dans les paramètres de la ferme (#37) | Refusé si le bac porte un lot, et rien n'est modifié. L'écran devra le dire, avec un message | ADR-006 §1 : un bac ne s'efface que si rien n'y renvoie |
| Argent d'une vente | Accepté seulement en `source = reprise` | L'argent des ventes est en M3 |

### Tranché depuis : la vente du jour au kilo, sans nombre

**L'option 2 est retenue** (décision de la Coordination du 2026-12-28, à revoir par le fondateur), livrée avec le schéma 5 : `m2-schema-5.md`. Le raisonnement d'origine reste ci-dessous.

`sale_event` garde le nombre et les grammes, chacun facultatif, au moins un des deux présent. Aucune règle n'est écrite pour une vente du jour sans nombre : le journal la refuse pour l'instant, la base saurait la garder. « Inconnu » à chaque vente au kilo ferait perdre l'effectif en permanence. Trois options :

1. **Estimer le nombre** : kilos ÷ poids moyen du jour, avec sa fourchette, marqué « estimé ». L'effectif reste connu, sa fourchette s'élargit à chaque vente. Il faut un poids moyen, et les poissons vendus sont souvent les plus gros : le nombre serait surestimé.
2. **Demander le nombre à la vente**, facultatif, prérempli par cette estimation. Un geste de plus, un effectif plus juste. C'est l'option que je recommande, avec la première quand le champ reste tel quel.
3. **Laisser l'effectif « inconnu »** jusqu'au prochain comptage. Exact, mais inutilisable pour qui vend au kilo chaque jour.

## 3. Migration

Le schéma 1 est figé : un téléphone porte une vraie ferme. `1.json` ne change pas, et aucune migration ne détruit de données.

`core/testing/fixtures/base-schema-1.sql` est une base écrite par le code de M1, vidée en SQL : une ferme nommée, sa boîte de 180 g, un bac de 1 000 L, un bac rond de 80 × 100 cm et leurs trois lignes d'outbox. Elle ne se régénère pas. Deux tests l'ouvrent comme l'app et la relisent par les dépôts réels : `MigrationTest` sur JVM, `SchemaOneMigrationTest` par le contexte et le dossier des bases d'Android (Robolectric, pas un téléphone). La migration retirée, les deux échouent.

L'artefact de test de migration de Room n'est pas une dépendance du projet : l'ouverture réelle fait le même contrôle des tables. La copie d'avant migration (ADR-015 §5) reste prévue pour M3.

## 4. Dehors, pour la suite

- Écran de reprise : si les ventes passées sont en kg, sans nombre, demander la fourchette de l'effectif du jour ; sinon l'effectif sera inconnu.
- Clôture et transfert d'un lot (US-13). Tant qu'ils n'existent pas, un bac garde son lot.
- Réglages d'alimentation du bac (heures, pourcentage, quantités, réglages d'A11) : PR suivante.
- Produits d'aliment et stock, relevés d'eau, récolte prévue.
- La boîte de l'accueil (`farm.measuringBoxGrams`) n'est pas encore une unité de `feeding_unit` : PR suivante aussi.
- Les dépôts ne sont pas branchés dans l'application (`AppModule`) : ils le seront avec le premier écran qui les lit.
- Les événements d'un lot se lisent en entier. À 10 000 événements par lot (ENF-3.3), le temps de lecture n'est pas mesuré.

## 5. Les tests mordent

Dix-sept mutations, chacune refusée par un test nommé : purge incomplète, totaux de reprise à l'heure de la reprise, vente en kg ignorée, ordre sans `seq`, inverse ajouté aux totaux, poids d'unité sans recalcul, repas marqué deux fois, rang comparé avec le nombre de repas, lecture sans filtre de ferme, base sans migration, jour en UTC, reprise refusée malgré une déclaration, grammes à zéro dans l'outbox, horloge reculée, événement modifiable, événement annulé compté dans l'effectif, appétit d'un repas annulé. L'avant-dernière avait d'abord survécu : son test a été ajouté.
