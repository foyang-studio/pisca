# ADR-006 — Modèle de données : événements, argent, arrondi, fourchettes

- **Statut** : proposé le 2026-12-10
- **Décideur** : ingénieur principal
- **Exigences** : ENF-2 (intégrité), ENF-6.3, PRD §4 (cas limites) et §5 (ce qui répond à l'erreur), CA-12.1 (fourchette du jumeau), `golden-tests.md` (règle d'arrondi)

## Contexte

Pisca tient une comptabilité : ventes, reçus, caisses, dettes. Elle tient aussi un élevage, dont chaque geste (repas, mort, pesée) modifie des chiffres estimés. Trois contraintes en découlent :
- **une erreur se corrige sans effacer** ;
- **un montant est exact** ;
- **une estimation dit son incertitude**.

## Décision

### 1. Deux sortes de données

| Sorte | Exemples | Écriture | Correction |
|---|---|---|---|
| **Événements**, en ajout seul | Repas, mort, pesée, comptage, relevé d'eau, vente, paiement, avoir, dépense, achat et mouvement d'aliment, transfert entre caisses, événements d'ouverture (reprise) | `INSERT` seulement | **Événement inverse** qui cite l'original (`reversesId`). L'original n'est jamais modifié |
| **Entités de référence**, modifiables | Ferme, bac, lot (en-tête), client, produit d'aliment, caisse, réglages | `INSERT` ou `UPDATE` champ par champ | Modification libre. Suppression **logique** (`deletedAt`) si rien n'y renvoie, archivage sinon |

**`sale_event` est une sortie de lot, pas une vente commerciale** (décision de la Coordination du 2026-12-28, à revoir par le fondateur). Elle dit combien d'animaux ont quitté le lot, et l'effectif en dépend ; le client, le prix, le reçu et le paiement iront dans les tables de vente de M3.

**L'annulation dans les 10 secondes** (« Annuler » après « Nourri ») écrit elle aussi un événement inverse, mais l'historique masque la paire. Il n'y a donc jamais de `DELETE` physique sur un événement. Le seul `DELETE` est la purge d'une ferme demandée par l'utilisatrice (ENF-7.6).

**Projections.** Effectif, stock, soldes de caisse et reste dû par client sont des tables dérivées. Elles sont mises à jour **dans la même transaction** que l'événement, et l'outbox aussi (ENF-2.2). Elles peuvent toujours être reconstruites depuis les événements, et un test le prouve : reconstruire puis comparer.

### 2. Colonnes communes

| Colonne | Type | Règle |
|---|---|---|
| `id` | UUIDv7 (texte de 36 caractères en base) | Généré sur l'appareil (`Uuid.generateV7()`, ADR-001) ; ordonné dans le temps |
| `farmId` | UUIDv7 | Toujours renseigné ; isolation entre fermes (CA-81.2, CA-100.3). **Seule exception : la table `party`** (contacts partagés entre fermes) ; tout ce qui est propre à une ferme vit dans `party_farm` (ADR-015 §1) |
| `occurredAt` | instant UTC + `zoneId` de la ferme | L'heure **du geste**, saisie ou par défaut maintenant. L'horloge est injectée (R7) |
| `recordedAt` | instant UTC | L'heure de l'écriture, telle que l'horloge de l'appareil la donne |
| `seq` | entier, croissant, propre à l'appareil | **Ordre de l'historique.** Il est tiré d'un compteur persistant (table `local_sequence`), incrémenté dans la transaction de l'écriture, et ne recule jamais. Un UUIDv7 prend son horodatage sur l'horloge de l'appareil : après un recul d'horloge, les nouveaux identifiants se classeraient avant les anciens (Revue de la PR #4). L'historique se trie donc par `seq` sur un appareil, puis, en M6, par `(occurredAt, deviceId, seq)` entre appareils |
| `deviceId` | UUIDv7 | Par installation ; sert à la numérotation (ADR-010) et à la synchronisation. **Régénéré** quand l'app détecte une restauration sur un autre appareil (ADR-015 §4) |
| `source` | `saisie`, `reprise`, `notification`, `sms`, `sync`, `restauration`, `import` | CA-10.4 ; `reprise` marque les événements d'ouverture ; `import` (ADR-015 §2) s'accompagne de `importBatchId` |
| `importBatchId` | UUIDv7, facultatif | Renseigné quand `source = import` ; permet d'annuler un import d'un bloc (CA-110.5) |
| `reversesId` | UUIDv7, nullable | Renseigné sur un événement inverse |
| `packVersion` | texte | Version du pack ayant servi à un calcul figé (ration conseillée, prix plancher) |
| `deletedAt` | instant, nullable | Entités seulement |

Un **journal d'audit** (`audit_log`) tracera les actions sensibles : réouverture d'un lot, modification d'un réglage fiscal, restauration, surcharge d'un pack, activation de licence. **En M2, la table n'existe pas encore : la réouverture d'un lot est tracée par l'événement inverse de sa clôture** (`closure_event`), en ajout seul, avec son heure et son appareil (décision de la Coordination, 2026-12-28). Il est en ajout seul, inclus dans la sauvegarde, et visible en M6 (domaine M).

### 3. Argent

- **Type.** `Money(minor: Long, currency: CurrencyCode)`. `minor` est un nombre d'unités mineures ; pour le XAF (0 décimale), c'est le franc. L'ISO 4217 et le nombre de décimales viennent du pack pays (`locale.currency.code` et `locale.currency.minorUnits`).
- **Interdits** (R1, outillé, voir `modules.md` §3) :
  - un `Double` ou un `Float` pour un montant ;
  - une opération entre deux devises sans conversion explicite. Il n'y a pas de conversion en M1-M5 : une ferme a une seule devise.
- **En base :** deux colonnes, `amountMinor INTEGER` et `currency TEXT`.
- **Calculs intermédiaires.** Ils sont **exacts** : rationnels `(numérateur Long, dénominateur Long)` dans `core:domain`, avec contrôle de dépassement (`Math.multiplyExact`). L'amortissement de 226 000 / 6, les taux en pour cent et la part d'IGS restent des fractions jusqu'au montant final.

### 4. Règle d'arrondi (reprise du lot 2, `golden-tests.md`)

- **Un seul arrondi, à l'unité mineure, sur chaque montant affiché ou enregistré.** Les intermédiaires restent exacts.
- **Sens :** le demi s'arrondit en s'éloignant de zéro (`HALF_UP` sur la valeur absolue). Le pack pays pourra fixer une autre règle par devise (clé `locale.currency.rounding`, à créer quand une devise l'exigera) ; le XAF garde `HALF_UP`.
- **Poste affiché seul.** S'il entre dans un total, il est arrondi pour l'affichage, mais c'est sa valeur exacte qui entre dans le total. Exemple : l'amortissement « 37 667 F » sur un total de 46 041 F (G8.4).
- **Tolérance des golden tests : 0 unité mineure.**
- **Hors argent :**
  - poids en grammes (`Long`), biomasse affichée à 0,1 kg près ;
  - rations affichées à 0,1 kg et à la demi-boîte (CA-03.2), arrondies à la demi-boîte la plus proche, le demi vers le haut ;
  - nombre de sacs : arrondi supérieur (G6.3).

  Ces arrondis sont **d'affichage** : l'événement enregistre la valeur conseillée exacte en grammes.
- **Repas en unités sans poids connu** (CA-29.3, décision de la coordination du 2026-12-26, à revoir par le fondateur) :
  - l'événement enregistre le nombre de demi-unités et l'identifiant de l'unité ; ses grammes sont **absents**, jamais à zéro ;
  - le poids d'une unité est un événement en ajout seul, « poids de l'unité », avec sa date d'effet. L'éleveur choisit s'il vaut aussi pour les repas passés ;
  - les grammes de ces repas se **calculent à la lecture** avec ce poids. Le repas d'origine n'est jamais modifié, et les projections (stock, IC) se reconstruisent ;
  - un repas enregistré avec ses grammes les garde, même si le poids de l'unité change ensuite.
- **Place du repas au plan** (décision de la coordination du 2026-12-26, à revoir par le fondateur) : chaque repas enregistre son rang et le nombre de repas prévus ce jour-là. Un jour où un repas n'a pas été saisi, ils ne se retrouvent plus d'après les heures, et la quantité habituelle (CA-20b.3) en dépend.

### 5. Fourchettes d'estimation (CA-12.1, CA-12.2)

Toute grandeur estimée est un `Estimate(central, min, max, basis)`. `basis` dit d'où elle vient : `count`, `weighing`, `curve`, `default` ou `declared` (fourchette donnée par l'éleveur). L'interface affiche la fourchette, et TalkBack lit « entre 230 et 241 ».

**Effectif N du jumeau, quand le nombre de départ est connu** (cas `a = b` de la formule fermée plus bas, qui fait foi ; le code ne suit qu'elle) :
- `brut = N0 − morts déclarés − vendus − écarts de comptage`, `central = max(0, brut)` ;
- **après un comptage total**, la fourchette est nulle (`min = max = central`) ;
- **ensuite**, elle s'élargit du côté bas seulement, avec les morts non vues : `min = central − ⌈central × u × j⌉`, où `j` est le nombre de jours depuis le dernier comptage, et `u` le taux journalier de mortalité non déclarée [pack : `mortality.undeclaredDailyRate`, HYPOTHÈSE à créer, éditable ; valeur initiale reprise de `mortality.defaultDailyRate`, 0,0005]. `max = central`, puisqu'on ne gagne pas de poissons, **sauf excédent** (ligne suivante). Le plafond est **exact** : `u` se lit comme le décimal écrit dans le pack et `⌈N × u × j⌉` se calcule en entiers, sans virgule flottante ni epsilon (140 poissons, 100 jours : ⌈7⌉ = 7, min 133 ; G4.9 et G4.10). Même règle partout où un moteur arrondit vers un entier ou compare un résultat calculé à un seuil du pack : l'indice de consommation se classe sur la fraction aliment / gain en grammes entiers ;
- **une vente supérieure à l'effectif estimé** (PRD §4, « Vente supérieure à l'effectif estimé ») n'est jamais refusée : les poissons vendus existaient, c'est l'estimation qui était trop basse. Avec `excédent = max(0, −brut)` :
  - `central = max(0, brut)`, et `min` suit la règle ci-dessus sur ce central (0 quand il vaut 0) ;
  - `max = central + excédent` : c'est la seule exception à `max = central` ;
  - le résultat porte un signal typé « comptage conseillé » tant que l'excédent est positif. La carte « compte ton bac » s'en sert ; le moteur n'a aucun texte ;
  - un comptage total remet l'excédent à zéro, par l'écart de comptage ;
  - `max = central + excédent` est une **convention d'incertitude, pas une borne** : les poissons vendus en trop sont partis. L'excédent prouve que l'estimation était trop basse d'au moins autant, pas qu'il reste au plus autant de poissons. La vraie réponse est le signal « comptage conseillé » ;
  - l'excédent **se cumule** tant qu'aucun comptage n'a lieu : une vente de 12 sur 10 poissons, puis 3 morts, donne central 0 et max 5.

  **Des morts déclarés au-dessus de l'effectif** suivent la même règle : c'est un fait constaté, on ne le refuse pas. Ce point **étend le PRD**, qui ne parle que de la vente.

  La **reprise en cours de cycle**, dont les totaux sont saisis d'un coup, garde son refus (PRD §4, « Reprise avec plus de morts et de ventes que le nombre de départ ») : morts + vendus > N0 est refusé, avec les nombres du calcul ; égal à N0 est accepté (G4.4).

  *Décision de la coordination du 2026-12-26, prise en l'absence du fondateur, à revoir par lui* (goldens G4.6 à G4.8).

**Effectif approximatif, inconnu, et comptages** (CA-10.6, CA-82.1, décision de la coordination du 2026-12-26, à revoir par le fondateur). Une seule formule fermée, recalculée à chaque lecture. **Elle fait foi** : la règle ci-dessus (`brut = N0 − …`) en est le cas `a = b`, et le code ne suit que celle-ci.

- **La base** est le dernier, par `occurredAt` puis `seq`, de ces événements : départ du lot (`a = b = N0`), comptage total de `c` poissons (`a = b = c`), déclaration « entre `a` et `b` » (`basis = declared`), déclaration « je ne sais pas ». L'éleveur peut en déclarer une nouvelle à tout moment. Ce qui précède la base ne compte plus. Si une déclaration contredit la fourchette d'avant (aucune valeur commune), l'écart est signalé, jamais refusé.
- **Les sorties** `S` : morts et ventes placées après la base dans ce même ordre, donc aussi celles du même jour.
- **Un comptage partiel** de `n` poissons, placé après la base, prouve un minimum : `p = n + sorties entre la base et lui`. Placé avant la base, il est ignoré. S'il y en a plusieurs, `P` est le plus grand `p` ; sans comptage partiel, `P = 0`. Il n'enregistre pas d'écart.
- **Bornes** : `bas = max(a, S, P)` et `haut = max(b, P)`.
  - si `S ≤ haut` : `central = ⌊(bas + haut) / 2⌋ − S` et `max = haut − S` ;
  - si `S > haut` : `central = 0` et `max = S − haut` (règle de l'excédent).
- **`min`** est la plus haute des preuves, chacune diminuée de ses propres morts non vues, avec `perte(m, j) = m − ⌈m × u × j⌉`, au moins 0 :
  - la base : `perte(max(0, a − S), jours depuis la base)` ;
  - chaque comptage partiel : `perte(max(0, p − S), jours depuis ce comptage)`.
- **« Jours depuis »** compte des jours de calendrier dans le fuseau de la ferme, pas des tranches de 24 heures.
- **Signal « comptage conseillé »** : dès que `S > max(a, P)` ou que `P > b`.
- **Effectif inconnu** : la projection « Effectif » a un état « sans valeur », distinct de zéro, et tout moteur qui en dépend rend un résultat typé « inconnu ». Morts et ventes s'additionnent quand même. Après un comptage partiel, l'écran dit « au moins `min` », calculé comme ci-dessus.
- **L'écart d'un comptage total** (CA-82.1) se mesure contre le central d'avant ; il n'y en a pas si l'effectif était inconnu.

| Cas | min | central | max | Signal |
|---|---|---|---|---|
| « 150 à 200 », rien d'autre | 150 | 175 | 200 | non |
| « 150 à 200 », 100 jours | 142 | 175 | 200 | non |
| « 150 à 200 », 180 vendus | 0 | 10 | 20 | oui |
| « 150 à 200 », 210 vendus | 0 | 0 | 10 | oui |
| « 150 à 200 », 160 comptés en partie, puis 30 vendus | 130 | 150 | 170 | non |
| « 150 à 200 », 160 comptés en partie au jour 100, le jour même | 160 | 180 | 200 | non |
| Même cas, lu au jour 200 | 152 | 180 | 200 | non |
| Même cas, lu au jour 200, avec 30 vendus au jour 150 | 123 | 150 | 170 | non |
| Comptage total 100, partiel 120, puis 5 vendus | 115 | 115 | 115 | oui |
| Inconnu, 160 comptés en partie, puis 30 vendus | 130 | — | — | — |

Sauf mention contraire, tout se passe le même jour. Chaque ligne est un golden (G4.11 à G4.20).

**Poids moyen W :**
- dernière pesée prolongée par le taux de croissance spécifique de la courbe, recalée sur cette pesée ;
- la fourchette vient de deux sources :
  - la dispersion de l'échantillon pesé : ± 1,96 × écart-type / √n quand on a les poids individuels ; sinon ± 10 % [pack : `weighing.defaultSpreadPct`, HYPOTHÈSE] ;
  - une dérive de ± 1 % par jour depuis la pesée [pack : `growth.driftPctPerDay`, HYPOTHÈSE].
- **sans aucune pesée**, la courbe du pack s'applique avec ± 25 % [pack : `growth.curveOnlySpreadPct`] (CA-10.3, « estimé, pèse 10 poissons ») ;
- **le poids dit à la mise en charge** (`batch.stockedWeightG`) recale cette courbe, comme une pesée du jour 0. Personne n'a pesé : la base reste « courbe », la fourchette reste ± 25 %, sans dérive ni signal « trop ancienne ». La première pesée le remplace. Sans poids dit, la courbe du pack. Goldens G4bis.10 à G4bis.12 (décision de la Coordination du 2026-12-29 pour le recalage).
- avec une pesée, les deux sources s'**additionnent**, en % : `± (dispersion + dérive × jours depuis la pesée)`. C'est la lecture prudente : une pesée de 10 % de dispersion vue 7 jours plus tard donne ± 17 %. z vient du pack (`weighing.sampleConfidenceZ` = 1,96) ;
- sans pesée, ± 25 % fixes autour de la courbe, sans dérive ajoutée ;
- la borne basse ne descend jamais sous zéro : 100 jours après une pesée sans poids individuels, 10 + 100 × 1 = 110 % donnerait une borne négative, elle vaut 0. Aucun plafond n'est ajouté à la fourchette ;
- au-delà de la courbe (jour après son dernier point, pesée au-dessus de ses poids), le poids est **tenu** au dernier connu, sans extrapolation, avec un signal. Le plan d'aliment fait de même : un lot en retard gardé après la fin de la courbe, ou en avance sur elle, garde sa ration, sa rupture et sa date de commande, et chaque jour porte le même signal. Le jumeau et le plan lisent le poids au même endroit ;
- une pesée **sous le premier point** (alevins plus petits que le départ de la courbe) suit le taux de croissance spécifique du premier segment jusqu'à rejoindre la courbe, puis la courbe ; signalée « sous la courbe » tant qu'elle est en dessous. Golden G4bis.7 ;
- une pesée de `sampling.reminderDays` jours ou plus (10, le délai de la règle R10 « Pesée oubliée ») est signalée **trop ancienne**. La fourchette ne change pas.

*Lot hors de la courbe, pesée sous la courbe et pesée trop ancienne : décisions de la coordination du 2026-12-26 sur la revue de la #28, prises en l'absence du fondateur, à revoir par lui.*

*Addition des sources, ± 25 % sans pesée et borne basse à zéro : décision de la coordination du 2026-12-26, prise en l'absence du fondateur, à revoir par lui.*

**Pesée à vérifier :** une pesée est signalée quand son poids moyen est multiplié par `weighing.implausibleGrowthFactor` (3) ou plus par rapport à une pesée antérieure d'au plus `weighing.implausibleWithinDays` (7) jours, le septième jour compris, comme le dit le PRD §4 (« en une semaine »). La **chute** est signalée de même : un poids divisé par 3 ou plus dans la même fenêtre, avec les mêmes clés. Cette chute étend le PRD (même décision de la coordination).

**Biomasse et valeur sur pied :** produit des bornes, `min × min` et `max × max`. Le central est le produit des centraux. La biomasse s'arrondit au gramme ; la valeur est `grammes × prix du kilo / 1 000`, exacte en entiers jusqu'au seul arrondi (§4). Cas de reprise de CA-10.2 : G4bis.

**Date au poids cible :** lue sur la même courbe que le poids et le plan (sous le premier point comprise, G4bis.8), au jour le plus proche de celui qu'elle donne. 176,2 donne le jour 176, où le poids prévu est encore un peu sous le poids visé : l'écran dit « vers le 12 janvier », jamais « le 12 janvier ». Vue d'aujourd'hui (`CycleCalendar.targetDate`), elle n'est jamais passée : si le poids estimé du jour atteint déjà le poids visé, le moteur rend « déjà atteint », sans date (G4bis.9).

Les clés de pack nommées ci-dessus sont **créées** dans le SpeciesPack 2.3.0 (lot du jumeau, M2).

### 6. Schémas de la base

**Un schéma est figé dès qu'il entre dans `main`. Tout changement prend le numéro suivant, avec sa migration** (décision de la Coordination, 2026-12-28). Être absent des APK remis ne suffit pas : l'app de bureau et tout APK construit depuis `main` laissent des bases à ce numéro, et Room refuse d'ouvrir une base dont le schéma a changé sans changer de numéro.

Une garde de la CI le vérifie à chaque PR (`verifier-schemas-figes.sh`) : un fichier de `core/data/schemas` déjà dans `main` ne change plus et ne disparaît plus. Deux PR empilées ne partagent pas un numéro : la garde ne le voit qu'une fois la première fusionnée.

## Options écartées

- **CRUD avec historique en colonnes** (`updatedAt`, `previousValue`). Un reçu modifié ne se prouve pas, et une correction efface la trace. Contraire à ENF-2.1.
- **Event sourcing pur, sans projections stockées.** Il faut tout recalculer à chaque ouverture. Le démarrage à froid de 1,5 s (ENF-3.1) n'est pas tenable à 10 000 événements par lot.
- **`BigDecimal` pour les montants.** Il n'existe pas en `commonMain`, et Wasm n'en a pas. Les rationnels sur `Long` suffisent pour des montants en francs, et on détecte le dépassement.
- **Intervalle de confiance statistique complet pour N.** Il suppose une loi de mortalité qu'on ne connaît pas ; la borne simple ci-dessus est vérifiable et se resserre à chaque comptage.

## Conséquences

- **Tests :**
  - chaque type d'événement a son inverse, testé ;
  - le test de chaîne sans doublure (`tests.md`) part d'une base vide et relit ce que l'étape suivante lit ;
  - la reconstruction des projections est testée.
- **Garde :** Konsist interdit `@Delete` et `DELETE FROM` sur les tables d'événements, en dehors de `FarmPurge`.
- **Sauvegarde :** le fichier porte une copie entière de la base SQLite, projections comprises (décision de la Coordination, 2026-12-29). Aucune table ne peut être oubliée, et une vieille sauvegarde se met à niveau par les migrations déjà testées. À la restauration, les projections sont **toujours** recalculées depuis le journal, puis comparées à celles du fichier : la restauration prouve la reconstruction.
- **Ouvert :** la répartition mensuelle de la provision d'IGS (G8.4) est fixée avec le moteur fiscal en M3. Ce n'est pas une question de modèle de données.
