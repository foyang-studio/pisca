# M2 : choisir comment nourrir un bac

Date : 2027-01-02. US-29 (CA-29.1, 29.2, 29.4, 29.5 ; CA-29.3 en partie). Aucun changement de schéma : dans la colonne `ownQuantities`, chaque quantité porte en plus son heure (`at`). Détail au §2.

## 1. Ce qui est livré

- **Un écran par bac**, ouvert depuis sa fiche (« Changer la méthode ou les heures »), `Route.FeedingMethod(tankId)`.
- **Quatre méthodes et « Je ne sais pas »**, qui pose trois questions au plus et dit pourquoi elle propose.
- **Une proposition reste une proposition.** Tant que l'éleveur n'a rien enregistré, l'écran le dit. Enregistrer tel quel est un choix : les heures s'écrivent, et l'app ne parle plus de proposition.
- **Les heures sont libres** : une par une, à la minute près, ou « Remplir la journée » (premier repas, dernier, intervalle). Avec les deux méthodes qui calculent, Pisca peut aussi choisir les heures d'après le poids.
- **Changer de méthode n'efface rien** : ni les heures de l'éleveur, ni ses quantités, ni son pourcentage. Chaque quantité est enregistrée avec l'heure de son repas : un repas ajouté reste vide, et une quantité dont l'heure disparaît n'est jamais donnée à un autre. Elle est oubliée avec l'heure retirée, mais « Pisca choisit » garde tout, même ce qui vient d'être tapé. Des quantités incomplètes s'enregistrent aussi sous une autre méthode ; seule exception, elles ne remplacent pas celles déjà enregistrées dans une autre unité.
- **Un effectif inconnu n'interdit aucune méthode** (CA-29.5) : l'écran dit que Pisca ne proposera pas de quantité.
- Les pièces de formulaire de la mise d'un lot (question, réponse, message, « Quitter sans enregistrer ? ») sont passées dans `core:ui/form` : les deux écrans les partagent.

- **Aujourd'hui mène ici** : sous « tant que tu n'as pas choisi ta méthode », un bouton par bac ouvre le choix. Une fois enregistrée, la phrase et le bouton partent.
- **Dans Aujourd'hui, chaque carte de bac dit l'état de son lot** en une ligne, la même que dans Bacs (`batchInBrief`, `core:ui`) : le jour et le nombre, « nombre inconnu » sans lui, ou « Aucun lot en cours ». Sur une grande carte, le vide sous le volume est parti : elle réservait la hauteur d'un dessin aussi large qu'elle.

## 2. Où est le calcul

`FeedingDesk` (`core:domain`) propose, juge et traduit la saisie ; `SaveFeeding` l'enregistre. `FeedingChainTest` vérifie sur une vraie base et le vrai pack que le plan du jour suit la méthode enregistrée.

**Pourquoi l'ancienne forme, sans `at`, n'est pas relue.** Aucune base installée ne peut la contenir, vérifié le 2027-01-02 :

- APK d'essai 1 à 3 : la colonne `ownQuantities` est absente de leur code (recherche dans les fichiers `.dex`).
- `main` (b9641e4) : `TankFeedingSettings.save` est le seul chemin d'écriture, et seuls des tests l'appellent. La correction de la ferme change la méthode, jamais les quantités.
- Tout l'historique : le premier appelant hors tests est cette PR, dans son premier commit (`98fdebc`), jamais remis à personne.

## 3. Lectures à confirmer

| Point | Lecture retenue | Pourquoi |
|---|---|---|
| Trois « non » à « Je ne sais pas » | « À satiété », avec le geste expliqué | CA-29.4 |
| Changer d'unité | Vide les quantités | Trois bols ne font pas trois kilos |
| Une seule unité par bac à l'écran | Des quantités enregistrées dans une autre unité se montrent vides, à redire | La base en permet plusieurs ; l'écran reste simple |
| Quitter au milieu de « Je ne sais pas » | Aucune question : rien n'est perdu | Seule une réponse changée retient |
| Espèce sans modèle | L'écran ne propose rien et le dit | Aucune valeur inventée |

## 4. Dehors, pour la suite

- **Créer, renommer ou peser une unité** (CA-29.3) : l'écran ne montre que celles de la ferme. Sans unité, les quantités se disent en kilos.
- **L'alerte de dépassement** (CA-29.6) : ses réglages existent et sont gardés tels quels, mais la carte n'est affichée nulle part.
- **Proposer l'écran dès la mise d'un lot** : on y va depuis Aujourd'hui ou la fiche du bac.
- La saisie se perd si Android ferme l'app pendant le formulaire, comme pour la mise d'un lot.
- Pas vérifié : Android, TalkBack réel.

## 5. Les tests mordent

Neuf violations volontaires au premier jet, toutes refusées. La Revue en a joué vingt-six : quatre passaient, chacune a maintenant son test. Elle a aussi trouvé les quantités qui glissaient d'un repas à l'autre ; son essai est dans `FeedingChainTest`. À sa deuxième lecture, trois violations passaient encore : chacune a son test, pas encore rejoué contre elle. En les écrivant, deux vraies pertes de saisie sont apparues et sont corrigées : « Pisca choisit » oubliait les quantités tapées, et des premières quantités incomplètes, en unités de l'éleveur, n'étaient pas enregistrées.

Une limite connue : `proposed` se déduit de l'absence de réglage. Pour une espèce dont la méthode par défaut n'aurait pas d'heures, enregistrer tel quel ne se distinguerait pas d'une proposition. Le pack actuel n'est pas dans ce cas.

Les gardes de l'état du lot, du vide des cartes, du bouton d'Aujourd'hui et de la pliure (`FoldTest`) ne sont pas encore éprouvées par des violations volontaires.
