# M2 — Libre choix de l'éleveur, en calcul pur

US-29, CA-10.6 et ENF-8.4 : l'app propose, l'éleveur décide. Aucun écran, aucune table, aucune notification. Les moteurs sont dans `core:domain` (`engine.meal` et `engine.stock`).

## 1. Ce qui est livré

| Partie | Contenu |
|---|---|
| Quatre méthodes (CA-29.1) | `FeedingMode` : `Satiety`, `Calculated`, `OwnPercent`, `OwnQuantities`. `TankFeeding` garde les réglages de chacune quand l'éleveur en change |
| Table de terrain seule (ADR-012) | `RationTable.Field`, ajustée à la température à tous les poids |
| Heures libres (CA-29.2) | `TankFeeding.times`, en nombre libre ; `MealTimes.every` remplit la journée. Sans choix, `nb_repas(W)` propose |
| Unité de l'éleveur (CA-29.3) | `FeedQuantity` : grammes ou demi-unités. `UnitWeights` calcule les grammes à la lecture, sans toucher au repas |
| « Je ne sais pas » (CA-29.4) | `MethodAdvisor` : trois questions au plus, puis une méthode et la question qui l'a décidée. Aucun texte |
| « Inconnu » (CA-10.6, CA-29.5) | `Reading` : un résultat connu, ou ce qui manque (`FishCount`, `MeanWeight`, `UnitWeight`) |
| Effectif approximatif, inconnu, comptages (ADR-006 §5) | `StockEstimator.read` → `StockReading` : la formule unique, dont l'ancienne règle est le cas `a = b` |
| Règle A11 (CA-29.6) | Toutes les méthodes sauf « Ration calculée » ; réglable, coupable par bac, « inconnue » s'il manque un nombre |
| Packs | SpeciesPack 2.5.0 et RulePack 2.2.0. Aucune valeur nouvelle |

Goldens écrits avant le code : **G12.17 à G12.30**, et **G4.11 à G4.20**, le tableau de l'ADR-006 §5. G4.1 à G4.10 et leurs tests n'ont pas changé.

## 2. Lectures

Trois sont des décisions de la Coordination (2026-12-26) ; les autres restent à confirmer.

| Point | Lecture retenue | Pourquoi |
|---|---|---|
| « Mes quantités » après un refus | La moitié est proposée le lendemain ; la quantité choisie n'est pas modifiée et revient le surlendemain. **Décision de la Coordination** | CA-22.3 ne distingue pas les méthodes |
| Heures choisies en « Ration calculée » | Elles restent quand le poids change ; l'app pourra suggérer un autre nombre de repas, jamais l'appliquer seule. **Décision de la Coordination** | CA-29.2 : le nombre de repas est celui de l'éleveur |
| Table de terrain seule | Elle sert aussi de référence aux autres méthodes, si l'éleveur la choisit | Une seule référence par bac |
| A11 et jours inconnus | Inconnue si aujourd'hui ou l'un des derniers jours comptés l'est, sauf si les autres suffisent à déclencher la carte | « Jamais tout va bien », sans taire une carte certaine |
| Écart d'A11 sur 7 jours | Un jour inconnu en sort, comme un jour sans saisie | Compter zéro fausserait l'écart et l'enjeu |
| Le nombre de repas change « À satiété » | Le total du dernier jour complet se partage à parts égales, « à ajuster » ; le reste va aux premiers repas. Sans jour complet, ou si la part est nulle (3 g pour 4 repas), la référence, ou un champ vide sans effectif. **Décision de la Coordination** (G12.27 à G12.30) | L'habitude compte plus qu'une référence dont G6.1 doute, et cela marche sans effectif |
| Reprise du rythme après un changement | Le plus récent l'emporte, du repas de même rang ou du jour complet | Un jour à deux repas hier compte plus qu'un jour à quatre la semaine passée |
| Jour complet en unités | Il se partage en demi-unités ; un jour qui mêle deux unités, ou unités et grammes, n'a pas de total | Aucun poids inventé |
| De « Ration calculée » à « À satiété » | Les quantités données servent d'habitude : de 2 à 4 repas, elles se partagent | C'est ce qui a été réellement donné |
| Poids d'unité | Le dernier par date d'effet, puis par ordre d'enregistrement ; celui de l'aliment avant le poids général | L'ADR-006 dit « avec sa date d'effet », sans départager |
| Remplissage automatique des heures | Un intervalle d'une heure au moins, `meals.minIntervalMinutes`, HYPOTHÈSE réglable (SpeciesPack 2.6.0). Chaque heure reste libre ensuite. **Décision de la Coordination** | Ni la spec ni les sources ne donnent de borne |
| Sans poids moyen et sans heures choisies | Les heures du préréglage du pack | `nb_repas(W)` ne se calcule pas |

## 3. Pour la suite

- **Table des repas** : la quantité (grammes, ou demi-unités et identifiant de l'unité) et la place au plan (`MealSlot`).
- **Moteurs qui dépendent de l'effectif** (densité, IC entre deux pesées, prévision d'aliment, valeur sur pied, coût prévu) : ils gardent un nombre en entrée. L'appelant passe par `StockReading.fish.map { … }`, qui rend « inconnu » sans appeler le moteur.
- **Prévision d'aliment** : elle suit la ration calculée raccordée, pas encore la table ni la méthode du bac.
- **Écran d'accueil (US-01)** : il propose toujours les deux méthodes qu'il sait régler. « Mon pourcentage » et « Mes quantités » y entreront avec la saisie de leur réglage.
- **Ordre du journal** : `StockEstimator` attend les événements dans l'ordre `occurredAt`, puis `seq`. C'est à la lecture de la base de le garantir.

## 4. Les tests mordent

Trente-six mutations, chacune refusée par un test nommé : table, heures, appétit et refus du plan de repas ; date, aliment et arrondi du poids d'unité ; seuil, fenêtre et « inconnu » d'A11 ; bornes, preuves, signaux et base de l'effectif ; repas du jour, jour complet, partage et reste de l'habitude.

Revue de la #38 : trois mutations avaient survécu (signal d'effectif sans les poissons comptés en partie, moitié d'une demi-unité, carte coupée un jour inconnu). Chacune a maintenant son test, comme la part nulle.
