# PRD — Pisca (application de production : socle d'Audrey M1-M5, puis version commerciale M6-M7)

> **Décision du fondateur du 2026-12-15 : Pisca n'est pas un MVP.** Chaque version remise à Audrey, dès M2, est une **version de production** complète pour ce qu'elle contient : rien d'à moitié fait, aucune fonction « bientôt », aucune perte de données d'une mise à jour à l'autre. Les jalons ajoutent des modules, chacun au même niveau. Le niveau exigé est défini par ENF-0.

- **Version** : 1.0, rédigée le 2026-12-09
- **Persona directeur** : Audrey, la gérante (`analyse-concept.md` §4)
- **Sources** : conception produit (`docs/00-origine/05`), recherches A à D, prototype validé, décisions du fondateur du 2026-12-09 (`STATUS.md`)
- **Le prototype** fixe les promesses (parcours, moment « aha », paywall), **pas les formes**. Sur consigne du fondateur, Pisca va au-delà, en design comme en fonctions : voir `innovations.md`
- **Conventions** :
  - `US-xx` = récit utilisateur ; `CA-xx.n` = critère d'acceptation, testable et vérifié en exécution à la porte du jalon.
  - Toute valeur métier citée ici (taux, seuil, dose, barème) vit dans un **pack** (`packs/`), jamais dans le code. Les valeurs entre crochets `[pack: …]` désignent la clé de pack correspondante.
  - Les exemples chiffrés reprennent ceux de la conception (05 §8) ; ils deviennent des tests.

---

## 1. Objectifs mesurables

| # | Objectif | Mesure | Cible | Quand |
|---|---|---|---|---|
| O1 | Audrey gère son vrai lot dans Pisca | Jours avec au moins un « Nourri » saisi / jours du lot actif | ≥ 85 % sur les 4 premières semaines | Dès M2 |
| O2 | Le cahier devient inutile | Ventes, morts et achats du cahier retrouvés dans l'app (comparaison hebdomadaire) | 100 % à partir de la semaine 2 de M3 | M3 |
| O3 | Les calculs sont justes | Golden tests au vert ; écart de prévision d'aliment sur 2 semaines | 100 % au vert ; ≤ ±15 % (HYPOTHÈSE) | M2 et M4 |
| O4 | L'app fait gagner de l'argent | IC du cycle, coût de revient au kg et marge, comparés au scénario de base de G7.1 (IC 1,3 ; 2 261 F/kg au barème IGS du pack ; C §1.3 donnait 2 238 avec son propre IGS) | IC ≤ 1,25 ; coût du kg en dessous du scénario de base | Bilan du cycle |
| O5 | Le conseiller est crédible | Cartes marquées « pas pertinent » / cartes affichées | ≤ 10 % ; aucun faux positif sur les données d'Audrey | M5 |
| O6 | Le produit se vend (commercial) | Expérience de validation (dossier §13) ; puis passage de l'essai au payant | ≥ 6/10 « je l'utiliserais », ≥ 3/10 paieraient ; conversion de l'essai ≥ 20 % (HYPOTHÈSE) | M6-M7 |

## 2. Périmètre

Légende : **Must** = le jalon n'est pas clos sans ; **Should** = prévu, déplaçable d'un jalon par décision écrite ; **Won't** = hors de cette version. Seules les fonctions V=1 de la carte de 05 entrent dans M1-M5 (annexe, risque 5).

| Domaine | Must (socle de production d'Audrey, M1-M5) | Should (commercial, M6-M7) | Won't (cette version) |
|---|---|---|---|
| A. Accueil et paramètres | Accueil pays → devise, langue et fiscalité ; espèce ; bacs et volume ; unités ; boîte de mesure | Packs Côte d'Ivoire, Sénégal, Bénin, Nigeria, Kenya ; pack tilapia ; anglais | Autres espèces |
| B. Bacs et lots | Fiche bac, lot, jumeau avec fourchette, courbe, valeur sur pied, densité, **reprise en cours de cycle** | Tri et dédoublement, transferts | Plusieurs lots par bac (polyculture) |
| C. Alimentation | Plan de repas, « Nourri » en un geste, appétit, mode économie, jeûne avant récolte, rappels, IC en continu | — | Nourrisseurs automatiques |
| D. Stock d'aliment | Stock par produit, jours d'autonomie, plan d'achat, lien avec la trésorerie | Comparateur de fournisseurs, fraîcheur | — |
| E. Eau | Relevé en 10 s, seuils et alertes, plan de renouvellement | Mode coupure d'eau | Sondes connectées |
| F. Santé | Mort en un geste, alertes de mortalité, guide signes → gestes, dose de sel, journal des traitements | Tri contre le cannibalisme | Diagnostic, molécules autres que le sel |
| G. Pesées | Pesée d'échantillon, rappel | **Comptage anti-vol** | Pesée par photo |
| H. Ventes | Vente rapide, prix conseillé et plancher, paiements, reçu numéroté, crédit, relances, réservations | Affiche « poissons disponibles », canaux avancés | Encaissement par API |
| I. Caisses | Caisses, dépense en 3 champs, perso ou pro | Rapprochement MoMo, investissements et amortissement | — |
| J. Argent | Compte du lot, coût d'un poisson, trésorerie 12 mois, simulateur, bilan de cycle | Point mort, score de la ferme | — |
| K. Conseiller | Moteur de règles, fil priorisé (3 cartes), bilan du dimanche | Échéances fiscales (R26-R28) | Conseiller en langage naturel |
| L. Planification | — | Calendrier des récoltes, empoissonnements décalés, capacité | — |
| M. Équipe et données | **Plusieurs fermes** (modèle de données M1, écran de bascule M3, vue consolidée M5), sauvegarde, **sauvegarde automatique Android** (M2), restauration, export CSV, **import CSV et PDF connus** (M4b), journal de plantage local | Synchronisation, rôles, mode nourrisseur, journal d'audit visible, web | — |
| N. Rapports | Journal des recettes et des dépenses (aide à la comptabilité OHADA exigée de tout contribuable IGS), **dossier comptable par période (SYSCOHADA, M4b)**, exports | Dossier de crédit en PDF | — |
| Innovations (`innovations.md`) | I1 Nourri depuis la notification, I2 raccourcis (M3) ; I6 SMS MoMo (M3) ; I8 « et si » sur le jumeau (M4) ; I3 widget, I9 bilan partageable, I10 ration qui apprend (M5) | I4 affiche et I5 QR du reçu (Should M3 ; vérification en ligne du QR en M6), I7 photo d'étiquette (M4), I11 palette de commandes et I13 mode marché (M3), I12 vocal (exploration), I14 comparaison | Pesée et comptage par photo, conseiller en langage naturel |
| O. Aide et recherche | Recherche unique (fonctions, réglages, données, articles d'aide), aide contextuelle sur chaque écran, rubrique d'aide complète et hors ligne, tenue à jour à chaque jalon | Aide en anglais | Assistant conversationnel |
| P. Première impression | Splash animé signé (éditeur, version, nom de la ferme), rubrique Apparence (5 palettes dont 1 dynamique, accords typographiques, taille du texte), mouvement sur toute l'app | **Onboarding de découverte** (M7, quand toutes les fonctions sont établies) | — |
| Q. Risques | **Module Risques** (M5) : carte des risques par ferme chiffrée en F, signaux, parades, tests de résistance de la trésorerie | Partage du plan de risques | Assurance |
| Abonnement | Licence pilote d'Audrey (palier Ferme, sans limite) | Paliers, **essai de 30 jours par code**, codes d'activation payés en mobile money, paywall | Paiement in-app par le store |

**Écart assumé avec la carte de 05 :** le score de la ferme est classé V=1+ par 05, mais le jalon M5 du brief le cite. Il est donc **Should en M5**. S'il manque de temps, il passe en M7 sans retarder la clôture de M5.

## 3. Récits utilisateurs et critères d'acceptation

### E0 — Expérience transverse (toutes les phases ; demandes du fondateur du 2026-12-10)

**US-00** — En tant qu'éleveuse, à chaque ouverture, je vois un splash qui me stupéfie, signé et à mon nom, sans attendre plus que nécessaire.
- CA-00.1 : le splash affiche la signature de l'éditeur (Foyang Studio, un studio de Foyang Tech), le **numéro de version** et le **nom de l'entreprise de pisciculture** de l'utilisatrice (ex. « Audrey Aqua Fish »), lu dans les paramètres de la ferme. Avant le premier accueil, l'emplacement du nom reste vide, sans texte de remplissage.
- CA-00.2 : animation signature, novatrice et futuriste, composée sur les tokens de mouvement. Elle se laisse voir : 3,2 s au premier lancement et après une mise à jour, 2 s ensuite, comptées depuis la fin du démarrage (décision du fondateur du 2026-12-26, ADR-016 ; elle remplace la règle « sans jamais allonger le démarrage »). Des silures y nagent.
- CA-00.3 : un tap l'abrège. Ouverte depuis une notification (« Nourri », I1) ou un raccourci (I2), l'app saute l'animation longue.
- CA-00.4 : avec « Réduire les animations » du système, une version statique s'affiche d'un coup.
- CA-00.5 : fluide sur l'appareil de référence (aucune image perdue au-delà du budget d'ENF-3) ; mesurée par un test de performance, pas au jugé.

**US-01a** — En tant qu'utilisatrice, je choisis l'une des 5 palettes de couleurs, dont une dynamique, et l'app change de couleurs aussitôt.
- CA-01a.1 : 4 palettes de marque et « Dynamique » (Material You, Android 12+). Repli sur la palette par défaut ailleurs, avec une explication.
- CA-01a.2 : les couleurs de domaine (argent, réussite, attention, eau des mesures et des courbes) ne changent avec aucune palette. L'eau du décor (en-têtes, bacs dessinés) suit la palette (V5a, 2026-12-29).

**US-01b** — En tant qu'utilisatrice, je lis l'app dans une typographie premium, je choisis ma police et j'ajuste la taille du texte.
- CA-01b.1 : 3 à 4 **accords typographiques** au choix (titres et texte), sélectionnés parmi les meilleures familles sous licence libre (OFL ou équivalent, vérifiée et consignée). Chacun doit avoir les **chiffres tabulaires** (`tnum`) pour les montants, une couverture latine complète (français, anglais, noms propres camerounais) et une bonne lisibilité sur un petit écran d'entrée de gamme. L'accord actuel (Sora et Figtree) est le choix par défaut, sauf meilleure proposition justifiée.
- CA-01b.2 : polices **embarquées** (hors ligne). Budget de poids fixé et suivi dans ENF-3.5. Polices variables quand elles allègent.
- CA-01b.3 : **taille du texte** réglable dans l'app (au moins 85 % à 130 %), cumulée avec la taille système. Aucun texte tronqué ni chevauché jusqu'à 200 % au total (ENF-5), vérifié par des tests d'image aux tailles extrêmes.
- CA-01b.4 : aperçu en direct dans le réglage « Texte » ; le changement s'applique sans redémarrage. Les couleurs, la police et la taille forment ensemble la rubrique « Apparence ».

**US-04** — En tant qu'utilisatrice, je trouve n'importe quoi depuis une seule recherche : une fonction, un réglage, un bac, un client, une vente ou un article d'aide.
- CA-04.1 : une recherche unique, accessible de partout (icône de l'en-tête ; Ctrl+K sur grand écran), tolérante aux fautes et aux accents, en français et en anglais quand la langue est disponible ; résultats groupés (Actions, Réglages, Données, Aide).
- CA-04.2 : un résultat « Réglage » ouvre l'écran **et met en évidence** le réglage ; un résultat « Action » lance la saisie.
- CA-04.3 : entièrement hors ligne.

**US-05** — En tant qu'utilisatrice, je comprends chaque fonction et chaque réglage grâce à une rubrique d'aide complète, et à une aide contextuelle là où je suis.
- CA-05.1 : chaque écran a une entrée d'aide contextuelle qui ouvre l'article de cet écran.
- CA-05.2 : rubrique « Aide » organisée par tâche (« Enregistrer un repas », « Émettre un reçu »…), avec la référence des réglages et un glossaire (IC, densité, valeur sur pied, IGS…). Articles courts, illustrés, en langage d'éleveuse.
- CA-05.3 : **garde outillée** : un test échoue si une fonction, un écran ou un réglage livré n'a pas d'article d'aide. La rubrique grandit donc à chaque jalon, et la fin de jalon l'exige.
- CA-05.4 : les articles sont des ressources traduisibles (R2), jamais du texte dans le code.

**US-06** — En tant qu'utilisatrice, toute l'app me paraît vivante et « magique » : chaque geste répond par un mouvement juste.
- CA-06.1 : charte du mouvement (design system) : transitions à éléments partagés entre liste et fiche, ressorts expressifs M3, micro-interactions sur chaque saisie (« Nourri », mort, vente, dépense), chiffres qui s'animent quand ils changent, états vides animés.
- CA-06.2 : le mouvement **dit quelque chose** (d'où vient un élément, ce qui a changé, ce qui est confirmé) ; aucun mouvement décoratif qui retarde une saisie (ENF-3.2 reste prioritaire).
- CA-06.3 : « Réduire les animations » respecté partout ; mêmes informations sans mouvement.

**US-07** (M7) — En tant que nouvelle utilisatrice, je découvre l'app par un onboarding de découverte.
- CA-07.1 : conçu **en dernier**, quand toutes les fonctions sont établies (décision du fondateur du 2026-12-10). Il ne remplace pas l'accueil de configuration d'US-01, qui reste en M1.
- CA-07.2 : passable à tout moment, rejouable depuis l'Aide.

### E1 — Accueil et paramètres (M1)

**US-01** — En tant que nouvelle éleveuse, je configure ma ferme en moins de 2 minutes pour que les calculs parlent ma langue et ma monnaie.
- CA-01.1 : l'accueil pose 3 questions (pays, espèce, cycle déjà commencé ou non), comme le prototype, plus le nom de la ferme, facultatif, que lit le splash (CA-00.1) et plus tard le reçu (CA-51.2). Chacune des 3 questions a une réponse par défaut ; le nom n'en a pas et peut rester vide. Tout peut être corrigé plus tard dans les paramètres. Le nom de la ferme est facultatif, 60 caractères au plus ; au-delà, un message le dit et la saisie est gardée.
- CA-01.2 : choisir « Cameroun » règle sans autre saisie la devise XAF (0 décimale), le français, le régime fiscal « IGS » et les moyens de paiement (espèces, MTN MoMo, Orange Money), tous lus depuis le `CountryPack` CM.
- CA-01.3 : sans réseau, l'accueil se termine entièrement (les packs sont embarqués).
- CA-01.4 : une espèce marquée « données provisoires » dans son pack (hybride, *Heterobranchus*) l'affiche à côté de son nom.
- CA-01.5 : je ne peux pas atteindre l'écran Aujourd'hui sans avoir au moins une ferme et un bac.

**US-02** — En tant qu'éleveuse, je décris mes bacs par leur forme et leurs dimensions pour que l'app connaisse le volume d'eau.
- CA-02.1 : formes rectangulaire (L × l × hauteur d'eau) et ronde (diamètre × hauteur d'eau) ; le volume s'affiche en m³ et en litres, arrondi à 0,1 m³ ; sous 0,1 m³, en litres seulement.
- CA-02.2 : une saisie directe du volume est possible, si je le connais.
- CA-02.3 : type de bac au choix : bâche, béton, plastique, étang, cage.
- CA-02.4 : dimensions hors bornes (≤ 0, ou volume > 1 000 m³) → message qui dit quoi corriger ; aucun enregistrement.

**US-03** — En tant qu'éleveuse, j'étalonne ma boîte de mesure (« 1 boîte = 180 g ») pour voir les rations en boîtes.
- CA-03.1 : la boîte est facultative. Sans elle, les rations s'affichent en kg seulement.
- CA-03.2 : avec elle, chaque ration s'affiche en kg et en boîtes, arrondie à la demi-boîte.

### E2 — Bacs, lots et reprise en cours de cycle (M2)

**US-10** — En tant qu'Audrey, je reprends mon lot en cours avec les totaux que je connais pour que l'app soit utile dès aujourd'hui.
- CA-10.1 : champs demandés : date d'empoissonnement, nombre de départ, poids des alevins (facultatif, 10 g par défaut [pack: `stocking.defaultWeightG`]), prix d'un alevin, morts connus, poissons vendus connus (en pièces, ou en kg avec le prix total), poids moyen estimé aujourd'hui (facultatif), aliment déjà acheté (sacs × prix), autres dépenses déjà faites (un total).
- CA-10.2 : avec l'exemple de 05 §8 (bac de 4 m³, 300 alevins le 20 juillet, 22 morts, 40 vendus, 600 g estimés, 9 sacs à 19 500 F), l'app affiche **238 poissons** (ou une fourchette qui le contient), environ **143 kg**, la valeur sur pied au prix habituel et le coût engagé. Ce cas devient un golden test.
- CA-10.3 : sans poids estimé, l'app prend la courbe terrain du pack au jour du cycle et affiche une **fourchette plus large**, avec la mention « estimé, pèse 10 poissons pour préciser ».
- CA-10.4 : les totaux repris sont enregistrés comme **événements d'ouverture** (`source = reprise`), distincts des saisies au jour le jour. Ils sont visibles et corrigeables dans l'historique du lot.
- CA-10.5 : la reprise prend ≤ 5 minutes, chronométrée avec Audrey à la porte de M2.
- CA-10.6 : l'effectif d'aujourd'hui peut être **approximatif** (« entre 150 et 200 ») ou **inconnu** (décision du fondateur du 2026-12-26 : avec les ventes, Audrey ne connaît pas son nombre exact). Dans ces deux cas, le nombre de départ de CA-10.1 devient facultatif.
  - **Approximatif** : la fourchette de départ est celle qu'il donne (ADR-006 §5).
  - **Inconnu** : les repas, les ventes, les morts et les dépenses s'enregistrent quand même, et l'app propose de compter le bac. Ce qui dépend de l'effectif **attend un nombre et le dit, sans chiffre inventé** : effectif, biomasse, valeur sur pied, densité (CA-12.5), IC entre deux pesées (CA-26.1), référence de ration et sa carte (CA-20b.4), prévision d'aliment, coût de revient prévu à la récolte (CA-62.1) et alerte du prix plancher (CA-50.3).
  - Le coût engagé reste affiché. L'IC du cycle se calcule à la clôture, par les kg vendus.

**US-11** — En tant qu'éleveuse, je crée un nouveau lot (empoissonnement) pour suivre un cycle depuis le début.
- CA-11.1 : champs : bac, date, nombre, poids moyen, prix d'un alevin, poids de vente visé [pack: `species.harvest.defaultTargetWeightG`].
- CA-11.2 : un bac a au plus un lot actif (la polyculture est hors périmètre). Tenter d'en créer un second → message qui propose de clôturer ou de transférer le lot actif.
- CA-11.3 : la densité prévue à la récolte est calculée. Si elle dépasse `D_max` [pack: `density.maxKgPerM3Static` = 40, HYPOTHÈSE], l'app l'affiche avant l'enregistrement, avec le volume conseillé (golden : 300 poissons visés à 500 g → ≥ 3,4 m³).

**US-12** — En tant qu'éleveuse, je vois le jumeau de mon bac pour savoir combien j'ai et ce que ça vaut.
- CA-12.1 : effectif `N = N0 − morts − vendus − écarts de comptage`, affiché avec une fourchette [min ; max]. La fourchette se resserre à chaque comptage et s'élargit avec le temps écoulé depuis le dernier comptage. Le modèle exact de l'incertitude est arrêté par ADR en phase 3.
- CA-12.2 : poids moyen issu de la dernière pesée, prolongé par la courbe (interpolation par taux de croissance spécifique, A §0.4) **recalée** sur les pesées. Fourchette affichée.
- CA-12.3 : biomasse, valeur sur pied (biomasse × prix habituel de vente), jour du cycle, date prévue au poids cible.
- CA-12.4 : courbe prévue (terrain par défaut, ou optimale) contre les pesées réelles, avec l'écart en %.
- CA-12.5 : densité en kg/m³, comparée au maximum du pack.

**US-13** — En tant qu'éleveuse, je clôture un lot pour obtenir son bilan.
- CA-13.1 : la clôture demande ce qui reste (vendu en totalité, ou pertes déclarées). Le bilan s'affiche ensuite (US-64).
- CA-13.2 : un lot clôturé reste consultable. Toute écriture qui le vise est refusée, avec un message qui explique pourquoi.

### E3 — Alimentation (M2)

**US-20** — En tant qu'éleveuse, je vois chaque matin les repas du jour pour chaque bac.
- CA-20.1 : pour chaque repas : l'heure, le bac, la ration en kg (et en boîtes), le granulé (mm). Calcul : `biomasse × %ration(W, T) × k_appétit / nb_repas(W)`, à partir des tables du pack (A §0.2-0.5).
- CA-20.2 : golden, table FAO : aux points d'appui (milieux de classe), le % est exactement celui de la table ; entre deux points, interpolation bilinéaire (poids × température).
- CA-20.3 : exemple de 05 §8 : 142,8 kg à 600 g et 28 °C, 2 repas. Table de terrain, proposée : 1,92 % → **1,4 kg par repas** (2,74 kg par jour), soit 7,5 boîtes de 180 g (golden G12.31). Table mélangée, au choix : 2,93 % (raccord de l'ADR-012) → 2,1 kg par repas (4,19 kg par jour), soit 11,5 boîtes (golden G1.9 et G1.11).
- CA-20.4 : température : relevé du jour s'il existe, sinon la température par défaut de la ferme [pack: `water.defaultTempC` = 26, HYPOTHÈSE]. Au-dessus de 32 °C, la ligne 32 °C s'applique et une alerte s'affiche ; à 16 °C ou moins, « alimentation très réduite ».
- CA-20.5 : horaires par défaut [pack: `meals.defaultTimes`], modifiables par bac.
- CA-20.6 : avec la table mélangée, de 550 à 900 g, la ration passe progressivement de la table FAO à la table de terrain (Oladele, A §0.3b), sans marche d'un jour à l'autre ; au-delà de 900 g, la table de terrain seule, ajustée à la température (ADR-012, pack `ration.blend`).

**US-20b** — En tant qu'éleveuse qui nourrit « jusqu'à ce qu'ils soient rassasiés », je garde mon rythme et l'app apprend de ce que je donne réellement (décision du fondateur du 2026-12-10 : c'est la pratique d'Audrey, qui nourrit toutes les 4 h, de 7 h à 19 h, à satiété).
- CA-20b.1 : **« À satiété »** est l'une des quatre méthodes d'alimentation d'un bac (CA-29.1), et le défaut pour la ferme d'Audrey. La méthode se choisit à la création du bac ou à la reprise du lot, et se change dans les paramètres du bac.
- CA-20b.2 : en mode « À satiété », le plan de repas suit **les horaires de l'éleveuse**. Pour Audrey : 07:00, 11:00, 15:00, 19:00, préréglés à la création du bac ou à la reprise du lot, quand elle choisit « toutes les 4 h de 7 h à 19 h », sans saisie heure par heure. Le nombre de repas ne vient pas de `nb_repas(W)`.
- CA-20b.3 : « Nourri » enregistre **la quantité réellement donnée**. Le champ est prérempli avec la quantité habituelle de ce repas, en boîtes et en kg. Un tap valide ; un réglage en ± demi-boîte corrige. La quantité habituelle est celle du **dernier jour où ce repas a été donné**, la veille en général :
  - on remonte de 7 jours au plus [pack: `meals.habitLookbackDays`, HYPOTHÈSE à créer], sans compter un jour de refus ni son lendemain réduit ;
  - un horaire déplacé garde l'habitude du repas de même rang, si le nombre de repas n'a pas changé ;
  - si le nombre de repas change, l'app partage **le total du dernier jour complet** à parts égales entre les nouveaux repas, marqué « à ajuster » : 8 000 g en 2 repas deviennent 4 fois 2 000 g (décision de la coordination du 2026-12-26). Dès qu'un nouveau repas a été donné, sa propre quantité le remplace, repas par repas. Un partage ne propose jamais zéro : une part nulle laisse la place à la référence, ou à un champ vide sans effectif ;
  - une vente courante ne l'efface pas. Après une pêche prévue (US-24), ou sans historique, l'app propose la ration calculée sur la table du bac, marquée « à ajuster » ; sans effectif connu, le champ reste vide.
- CA-20b.4 : la ration calculée (US-20, ADR-012) devient **une référence**, pas une consigne. Cette référence se lit sur la table mélangée, même si l'app propose la table de terrain : une éleveuse à satiété verrait sinon la carte sans cesse. Une exception : quand la table du bac donne plus que la table mélangée (alevins de quelques grammes), la référence est la sienne, pour que l'app ne reproche jamais à l'éleveur de suivre sa proposition (golden G12.34) (décision de la Coordination du 2026-12-28, à revoir par le fondateur). L'app montre l'écart entre la quantité donnée sur 7 jours et la référence. Si elle dépasse la référence de plus de 25 % trois jours de suite, une carte du conseiller parle de l'IC et de l'eau, sans jamais bloquer [pack : seuils en HYPOTHÈSE].
- CA-20b.5 : la quantité réelle alimente l'IC (US-26), le stock, le coût du lot, et l'innovation I10 (ration qui apprend).
- CA-20b.6 : la notification « Nourri » (US-27) enregistre, en mode « À satiété », la quantité habituelle de ce repas ; elle se corrige ensuite dans l'app.

**US-21** — En tant qu'éleveuse ou nourrisseur, je marque un repas « Nourri » en un seul geste.
- CA-21.1 : un tap sur « Nourri » enregistre la ration conseillée (en mode « À satiété » : la quantité habituelle de ce repas, US-20b). Pas de dialogue ; retour haptique (mobile) et confirmation visuelle (« Nourri ✓ »). **En M3**, avec les produits d'aliment et le stock (E8), il décrémente aussi le stock. En M2, le repas s'enregistre avec sa quantité, et aucun écran ne montre de stock, de jours d'autonomie ni d'alerte de rupture (décision de la Coordination du 2026-12-28 ; stock avancé de M4 à M3 par le fondateur le 2026-12-29).
- CA-21.2 : un appui long (ou le menu, sur desktop) ouvre la correction de quantité, dans un seul champ prérempli.
- CA-21.3 : un « Nourri » se défait pendant 10 secondes (« Annuler »). Passé ce délai, la correction se fait par un **événement inverse** visible dans l'historique, jamais par un effacement.
- CA-21.4 : un repas déjà marqué ne peut pas être marqué une deuxième fois. Le bouton devient « Nourri ✓ », avec l'heure.

**US-22** — En tant qu'éleveuse, je note l'appétit en un geste pour que la ration s'ajuste.
- CA-22.1 : trois boutons après le repas : « tout mangé vite », « reste d'aliment », « n'a pas mangé ».
- CA-22.2 : « tout mangé vite » deux repas de suite → `k_appétit × 1,10` ; « reste » → `× 0,90` ; bornes de `k` dans le pack [pack: `ration.appetite.*`, HYPOTHÈSES].
- CA-22.3 : « n'a pas mangé » → carte d'alerte « eau ou santé » avec les gestes à faire, et ration du lendemain à 50 %.

**US-23** — En tant qu'éleveuse, j'active le mode économie d'aliment pour améliorer mon IC.
- CA-23.1 : `k = 0,75` de la satiété (Jauncey 2007) ; affichage de l'économie estimée en kg et en F par semaine.

**US-24** — En tant qu'éleveuse, l'app arrête la ration avant une pêche prévue.
- CA-24.1 : une récolte ou une grosse vente prévue à une date met la ration à zéro 24 à 48 h avant [pack: `harvest.fastHoursMin` et `harvest.fastHoursMax`], et le dit sur la tâche.

**US-25** — En tant qu'éleveuse, je reçois un rappel à l'heure de chaque repas.
- CA-25.1 : notification locale aux heures du plan, sans réseau, sur Android et sur desktop. Elle affiche le bac et la ration ; la toucher ouvre Aujourd'hui.
- CA-25.2 : les rappels se coupent par bac et globalement. Sur Android 13 et plus, la permission est demandée au premier rappel, avec une explication avant la demande système.

**US-26** — En tant qu'éleveuse, je vois mon IC entre deux pesées.
- CA-26.1 : `IC = aliment distribué / (B_fin − B_début + B_morts + B_vendue)`, classé bon (≤ 1,2), moyen ou mauvais (> 1,6) [pack: `fcr.good` et `fcr.bad`, HYPOTHÈSES].
- CA-26.2 : golden Oladele : 551,07 kg d'aliment pour 500 juvéniles et 498,75 kg produits → IC ≈ 1,11.

**US-27** (innovation I1) — En tant qu'éleveuse, je marque « Nourri » depuis la notification du repas, sans ouvrir l'app.
- CA-27.1 : sur Android, la notification du repas porte un bouton « Nourri » qui enregistre la ration conseillée et remplace la notification par une confirmation (« Nourri ✓ · 2,1 kg » en M2 ; « Nourri ✓ · stock 18,8 kg » à partir de M3, CA-21.1).
- CA-27.2 : l'écriture passe par le même cas d'usage que l'écran (même transaction, outbox comprise). Un test vérifie que les deux chemins produisent le même événement.
- CA-27.3 : sur desktop, la notification ouvre Aujourd'hui sur la tâche concernée (les actions de notification n'existent pas partout).

**US-28** (innovation I2) — En tant qu'éleveuse, j'atteins « Nourri », « Mort » et « Vente » par un appui long sur l'icône de l'app.
- CA-28.1 : trois raccourcis d'app Android qui ouvrent directement la saisie correspondante, sur le bac du prochain repas.

**US-29** — En tant qu'éleveur, je nourris selon ma méthode, et l'app m'en propose une si je n'en ai pas (décision du fondateur du 2026-12-26, ENF-8.4).
- CA-29.1 : quatre méthodes par bac, à changer à tout moment sans perdre l'historique :
  - **« À satiété »** (US-20b) ;
  - **« Ration calculée »** (US-20), avec la table au choix : FAO raccordée au terrain (ADR-012), ou table de terrain seule. Sans choix, l'app propose la table de terrain (décision de la Coordination du 2026-12-28, à revoir par le fondateur ; écart G6.1). Elle s'ajuste à la température comme dans l'ADR-012, à tous les poids, et garde les alertes de CA-20.4 ;
  - **« Mon pourcentage »** : un % du poids total du bac par jour. Ni l'appétit ni le mode économie ne le modifient ; après un refus, l'app propose la moitié le lendemain (CA-22.3) ;
  - **« Mes quantités »** : une quantité fixe par repas.
- CA-29.2 : heures et nombre de repas libres, avec des préréglages (« toutes les 4 h de 7 h à 19 h »). Une première heure, un intervalle et une dernière heure suffisent à remplir la journée ; chaque heure se corrige ensuite. En « Ration calculée » et en « Mon pourcentage », la ration du jour se divise par le nombre de repas de l'éleveur ; `nb_repas(W)` (CA-20.1) n'est que la valeur proposée.
- CA-29.3 : l'unité de mesure porte le nom que l'éleveur lui donne (bol, boîte, gobelet, seau) et son poids plein en grammes, par aliment si besoin. Sans poids connu, les repas s'enregistrent en nombre d'unités ; les kg, le stock et l'IC attendent ce poids et le disent, sans chiffre inventé. Une fois le poids saisi, l'app propose de l'appliquer aux repas passés, sans modifier leurs enregistrements (ADR-006 §4). Cette unité est la « boîte » de CA-03.1, CA-03.2 et CA-20b.3.
- CA-29.4 : « Je ne sais pas » est une réponse. L'app pose alors au plus trois questions, propose une méthode et dit pourquoi. Ces questions se posent à la création du bac ou à la reprise du lot, jamais dans les trois questions de l'accueil (CA-01.1) : ses 2 minutes ne changent pas. Dans l'ordre, le premier « oui » décide :
  1. « Restes-tu voir les poissons manger ? » → « À satiété » ;
  2. « Connais-tu leur nombre, même à peu près ? » → « Ration calculée » ;
  3. « Donnes-tu toujours la même quantité ? » → « Mes quantités » ;
  - trois « non » → « À satiété » : c'est la seule méthode qui ne demande ni nombre ni quantité connue. L'app explique alors le geste (donner peu à peu, arrêter quand ils ne viennent plus) et invite à compter le bac.
- CA-29.5 : les méthodes « À satiété » et « Mes quantités » marchent **sans connaître le nombre de poissons**. Les autres demandent un effectif, même approximatif, et un poids moyen, pesé ou lu sur la courbe.
- CA-29.6 : la carte « au-dessus de la référence » (CA-20b.4) vaut pour « À satiété », « Mes quantités » et « Mon pourcentage ». Elle se règle et se coupe, par bac. Sans effectif, sans poids moyen ou sans poids d'unité, elle est « inconnue », jamais « tout va bien ».

### E4 — Morts, pesées, comptages (M2)

**US-30** — En tant qu'éleveuse ou nourrisseur, je signale un mort en un geste.
- CA-30.1 : un tap ajoute 1 mort ; un appui long ouvre le nombre et une cause facultative (liste du pack).
- CA-30.2 : la perte s'affiche en F : coût de l'alevin plus aliment déjà consommé par poisson, à la date.
- CA-30.3 : seuils de mortalité du pack (A §4.3, HYPOTHÈSES) : alerte au-delà de 0,5 %/jour ou de 3 morts/jour pour 300 ; crise au-delà de 2 %/jour. L'alerte apparaît comme carte du conseiller.
- CA-30.4 : correction par événement inverse uniquement.

**US-31** — En tant qu'éleveuse, je saisis une pesée d'échantillon.
- CA-31.1 : saisie du poids total de N poissons, ou des poids individuels.
- CA-31.2 : avec des poids individuels, le coefficient de variation est calculé ; au-delà de 30 %, ou si le plus gros pèse plus de 2 fois la moyenne, une carte « tri conseillé » s'affiche (M5).
- CA-31.3 : la courbe se recale, et l'IC de la période se calcule (US-26).
- CA-31.4 : rappel de pesée au bout de 10 jours sans pesée [pack: `sampling.reminderDays` = 10 ; Hecht 2013 : « chaque semaine ou tous les 10 jours »] (règle R10).

### E5 — Sauvegarde, restauration, export (M2)

**US-40** — En tant qu'éleveuse, je sauvegarde toute ma ferme dans un seul fichier, pour ne jamais perdre mes données.
- CA-40.1 : un fichier unique contient toutes les données, les paramètres et le **journal de plantage local**. Le format est versionné.
- CA-40.2 : sur Android, le fichier se partage (WhatsApp à soi-même, Drive, carte SD) ; sur desktop, il s'enregistre où je veux.
- CA-40.3 : rappel de sauvegarde hebdomadaire, désactivable.

**US-41** — En tant qu'éleveuse, je restaure une sauvegarde sur un nouveau téléphone.
- CA-41.1 : après restauration, tous les écrans affichent les mêmes chiffres qu'avant (test automatique en CI, et test manuel à la porte de M2).
- CA-41.2 : un fichier d'une version plus récente de l'app, ou corrompu → message clair et aucune modification des données actuelles.
- CA-41.3 : la restauration remplace les données après une confirmation qui dit ce qui sera remplacé. Une sauvegarde automatique des données actuelles est faite d'abord.

**US-42** — En tant qu'éleveuse ou comptable, j'exporte mes données en CSV.
- CA-42.1 : un CSV par type (repas, morts, pesées, ventes, paiements, dépenses, mouvements d'aliment), en UTF-8 avec BOM (ouverture correcte dans Excel), montants en unités de la devise.

**US-43** (M4b) — En tant qu'éleveuse ou comptable, j'exporte un **dossier comptable** complet pour une période.
- CA-43.1 : période au choix (mois, trimestre, année, ou dates libres), par ferme ou pour toutes les fermes de même devise.
- CA-43.2 : contenu : journal des recettes et des dépenses, journal de caisse par caisse, ventes et créances clients, achats et dettes fournisseurs, stock d'aliment au début et à la fin de la période, avec chaque écriture rattachée à un compte du plan **SYSCOHADA** (table de correspondance dans le `CountryPack` [pack: `accounting.chartMapping`, HYPOTHÈSE à valider par un comptable]).
- CA-43.3 : formats : CSV (un par journal, UTF-8 avec BOM) et PDF lisible, réunis dans **une archive ZIP** avec les reçus émis et les pièces justificatives jointes.
- CA-43.4 : la page de garde du PDF reprend `accounting.claimPolicy` : le dossier **aide** la tenue de la comptabilité OHADA, il ne la constitue pas.

**US-44** (M2) — En tant qu'éleveuse, je retrouve toute ma ferme sur un nouveau téléphone, même si l'ancien est perdu ou volé.
- CA-44.1 : sur Android, Pisca s'inscrit à la **sauvegarde automatique du système** (compte Google ; chiffrée de bout en bout à partir d'Android 9 quand l'écran est verrouillé par un code). Elle couvre la base et les réglages, pas les pièces justificatives (ADR-015 §4). Si le nouveau téléphone restaure le compte Google pendant sa mise en route, Pisca retrouve ses données en s'installant, sans autre action.
- CA-44.2 : l'aide dit honnêtement les limites : la sauvegarde ne part qu'en **Wi-Fi** (sauf réglage du téléphone), au plus une fois par jour ; un téléphone déjà configuré sans restauration ne retrouve rien ; les pièces justificatives n'y sont pas. Le fichier de sauvegarde (US-40) reste le filet principal.
- CA-44.3 : l'app reconnaît qu'elle a été restaurée sur un autre appareil (ADR-015 §4) : nouvel identifiant d'appareil, nouvelle série de reçus sauf si l'ancien téléphone est déclaré perdu ou remis à zéro (ADR-010 §3) ; aucun numéro en double ; la licence, liée à la ferme, reste active (ADR-011). Si l'ancien téléphone reste utilisable, l'écran prévient que deux copies divergeraient.
- CA-44.4 : l'app affiche la date de la **dernière sauvegarde automatique commencée** (rappel du système). Si aucune n'a commencé depuis 7 jours, ou si le système signale le dépassement du quota de 25 Mo, une carte invite au fichier de sauvegarde.
- CA-44.5 : sur desktop, le fichier de sauvegarde (US-40) reste le moyen de transfert. Le compte en ligne arrive en M6 (US-81).

### E6 — Ventes, reçus, crédit (M3)

**US-50** — En tant qu'Audrey, j'enregistre une vente en 4 champs au plus.
- CA-50.1 : client (liste + nouveau), quantité (pièces ou kg), prix (au kg ou à la pièce, prérempli avec le prix habituel du client ou du canal), paiement (espèces, MoMo, OM, mixte, crédit). Le lot d'origine est choisi automatiquement s'il n'y a qu'un lot vendable.
- CA-50.2 : à la pièce, le prix au kg équivalent s'affiche, à partir du poids moyen du lot (R13).
- CA-50.3 : prix sous le coût de revient prévu → l'alerte du prix plancher dit la perte en F (R12) ; l'enregistrement reste possible.
- CA-50.4 : exemple de 05 §8 : 3 pièces de 600 g à 1 500 F → 2 500 F/kg ; marge affichée par rapport au coût prévu.
- CA-50.5 : saisie en ≤ 30 secondes, chronométrée à la porte de M3.

**US-51** — En tant qu'Audrey, j'envoie un reçu numéroté par WhatsApp.
- CA-51.1 : numérotation continue **sans trou**, par ferme et par série [pack: `receipt.numbering`] ; un numéro n'est jamais réutilisé.
- CA-51.2 : mentions du `CountryPack` CM : nom de la ferme, téléphone, NIU **obligatoire si la ferme en a un** (`receipt.fields.niu` = `required_if_vendor_has_one`, sans validation stricte du format), RCCM s'il existe, numéro, date, client, désignation, quantité, prix, total, mode de paiement et référence, reste dû, mention « TVA non applicable – IGS » (texte du pack : formule de clarté choisie par l'app, **pas une mention légale** ; `conformite-cameroun.md` §3). Le reçu ne dit jamais « conforme DGI », « certifié » ni « homologué » (liste `receipt.forbiddenClaims.terms` du pack, INVARIANT).
- CA-51.7 : si la ferme n'a pas de nom et que le pack l'exige sur le reçu (`receipt.fields.required` contient `farm_name`), le parcours le demande avant d'émettre ; le nom saisi va dans les paramètres de la ferme. Le nom est facultatif à l'accueil (CA-01.1).
- CA-51.3 : le reçu se partage en PDF et en image. Le message WhatsApp est prérempli ; **l'envoi est fait par l'utilisatrice**.
- CA-51.4 : un reçu ne se supprime jamais. Une annulation produit un **avoir** numéroté qui cite le reçu ; les deux restent visibles.
- CA-51.5 : l'app ne mentionne nulle part une homologation DGI.

**US-52** — En tant qu'Audrey, je suis qui me doit de l'argent.
- CA-52.1 : liste des clients avec reste dû et ancienneté de la plus vieille dette, triée par montant × ancienneté.
- CA-52.2 : encaissement partiel ou total, rattaché aux reçus concernés (le plus ancien d'abord par défaut).
- CA-52.3 : plafond conseillé par client [pack: R15 `params.ceilingWeeks` = 1 semaine d'achats habituels, HYPOTHÈSE] ; une vente à crédit qui le dépasse affiche R15 (acompte conseillé).
- CA-52.4 : relance WhatsApp ou SMS préremplie à J+3 et J+7 (R16) ; l'envoi est fait par l'utilisatrice, et la date de la relance est notée.

**US-53** — En tant qu'Audrey, je note les commandes à venir (réservations).
- CA-53.1 : client, quantité, date souhaitée ; plus de 90 % de la biomasse réservée → alerte R22.
- CA-53.2 : une réservation se transforme en vente en un geste.

**US-54** (innovation I4, Should M3) — En tant qu'Audrey, je publie une affiche « poissons disponibles » sur mon statut WhatsApp.
- CA-54.1 : une image générée avec les tailles disponibles (à partir du jumeau), le prix, la date de pêche et le contact, aux couleurs de Pisca, en un geste.
- CA-54.2 : la quantité annoncée ne dépasse pas la biomasse estimée moins les réservations.

**CA-51.6** (innovation I5, Should M3) : le reçu porte un QR code qui contient le numéro, la date, le montant et une empreinte signée par la ferme. La vérification en ligne arrive en M6.

### E7 — Caisses et dépenses (M3)

**US-55** — En tant qu'Audrey, je sépare mes caisses : espèces, MoMo pro, OM pro, banque.
- CA-55.1 : solde de chaque caisse = ouverture + entrées − sorties ± transferts.
- CA-55.2 : un transfert entre caisses n'est ni une recette ni une dépense.

**US-56** — En tant qu'Audrey, j'enregistre une dépense en 3 champs au plus.
- CA-56.1 : montant, catégorie (liste du pack), lot (proposé automatiquement). La caisse par défaut est la dernière utilisée.
- CA-56.2 : un achat d'aliment (catégorie « aliment ») demande en plus le produit et le nombre de sacs, et alimente le stock. C'est l'exception assumée à la règle des 3 champs, parce qu'il remplace une saisie de stock séparée.
- CA-56.3 : une dépense peut être marquée « personnelle » ; la règle R4 s'applique.

### E8 — Aliment et pilotage (M4)

**US-60** — En tant qu'Audrey, je sais pour combien de jours j'ai de l'aliment, par taille de granulé.
- CA-60.1 : `jours = stock / consommation prévue`, par granulé, en suivant la courbe : la taille de granulé change avec la croissance.

**US-61** — En tant qu'Audrey, je sais quand commander, combien de sacs, et si j'aurai l'argent.
- CA-61.1 : besoin jusqu'à la récolte = somme des rations sur la courbe (A §0.6, méthode 1), ventilé par granulé ; sacs à acheter = arrondi supérieur de (besoin − stock) / poids du sac.
- CA-61.2 : date limite de commande = date de rupture − délai du fournisseur − marge [pack: R2 `params.supplierLeadDays` = 2 par défaut, remplacé par le délai du fournisseur s'il est saisi, et R2 `params.safetyDays` = 7, HYPOTHÈSES ; golden G6.2].
- CA-61.3 : comparaison avec les caisses pro : « il te manque X F » ou « l'achat est couvert, il te restera Y F » (R1-R3).
- CA-61.4 : porte de M4 : la prévision est comparée à la consommation réelle sur 2 semaines.

**US-62** — En tant qu'Audrey, je vois le compte de mon lot et le coût du kg en direct.
- CA-62.1 : chiffre d'affaires, charges par poste, marge, coût de revient au kg (engagé et prévu à la récolte), part de l'aliment.
- CA-62.2 : golden **G7.1** : 300 poissons, scénario de base → coût de revient de **2 261 F/kg** et résultat de **+8 374 F** (IGS 15 000 F, classe 2, barème du `CountryPack`). Golden **G7.4** (C §1.4) : 1 970 F/kg et +114 585 F. **Écart assumé avec le brief** : l'annexe §3.2 cite les 2 238 F/kg de C §1.3, calculés avec l'IGS de C (10 000 F). Le modèle de coût est le même ; seul le barème diffère (`golden-tests.md`, G7, contrôle de cohérence).

**US-63** — En tant qu'Audrey, je vois ma trésorerie sur 12 mois et je teste des scénarios.
- CA-63.1 : solde mensuel prévu et mois le plus tendu (golden C §1.6 : cumul de −411 970 F à la fin du mois 6 pour 300 poissons).
- CA-63.2 : simulateur avec des curseurs (IC, prix de l'aliment, prix de vente, survie, poids de vente) → résultat du cycle en direct (golden : la grille de sensibilité de **G7**, au barème du pack ; elle remplace celle de C §1.5, décalée de 5 000 F par l'IGS de C).

**US-65** (innovation I8) — En tant qu'Audrey, je fais glisser le poids de vente ou la date de récolte sur le jumeau et je vois en direct la marge, l'aliment restant et l'effet sur la trésorerie.
- CA-65.1 : le recalcul s'affiche en ≤ 100 ms pendant le geste. Le calcul est fait par le même `Simulator` que l'écran « Et si ».

**US-64** — En tant qu'Audrey, j'obtiens le bilan de fin de cycle.
- CA-64.1 : kg vendus, coût de revient au kg, IC, survie, marge, rendement au m³, comparés au lot précédent (R25).

### E9 — Conseiller, eau, santé (M5)

**US-70** — En tant qu'Audrey, je vois au plus 3 cartes du conseiller, classées par enjeu.
- CA-70.1 : chaque carte dit l'**action**, la **quantité ou le montant**, l'**échéance** et la **source** (« pourquoi ? » ouvre la règle et sa référence).
- CA-70.2 : classement par enjeu en F × urgence ; les cartes suivantes sont dans le fil complet.
- CA-70.3 : actions « fait », « plus tard » (rappel le lendemain) et « pas pertinent » (règle muette pour ce contexte pendant une durée du pack).
- CA-70.4 : les 30 règles de C §8 et les règles zootechniques de A sont des **données** du `RulePack`. Chaque règle a un test de déclenchement et un test de message.
- CA-70.5 : porte de M5 : aucun faux positif sur une semaine de données réelles d'Audrey.

**US-71** — En tant qu'Audrey, je reçois le bilan du dimanche.
- CA-71.1 : 6 lignes (ventes, dépenses, IC, morts, créances, et l'action n° 1 de la semaine suivante), sous forme de notification locale le dimanche à une heure réglable.

**US-72** — En tant qu'éleveuse, je fais un relevé d'eau en 10 secondes.
- CA-72.1 : pictogrammes (odeur, couleur, mousse, comportement en surface) ; mesures facultatives (T°, pH, NH₃, NO₂, O₂).
- CA-72.2 : seuils FAO du pack (A §0.9). Odeur putride, eau noire ou mousse persistante → « renouvelle 30 à 50 % de l'eau, et ration réduite de moitié pendant 24 h ».
- CA-72.3 : plan de renouvellement par bac, rappel et journal.

**US-73** — En tant qu'éleveuse, je sais quoi faire quand mes poissons vont mal.
- CA-73.1 : guide hors ligne signes → causes possibles → gestes (A §4.1), illustré par des pictogrammes.
- CA-73.2 : dose de sel calculée pour le volume choisi (bac ou fût) et le stade (A §4.2). Exemple : bain à 2 % dans un fût de 200 L → **4 kg**, 60 min, 3 jours. Avertissement : « teste d'abord sur 3 poissons ».
- CA-73.3 : **aucune** mention d'une molécule interdite ni d'un antibiotique comme traitement à faire soi-même. La liste noire (vert de malachite, furazolidone, chloramphénicol, antibiotiques) vit dans le pack et un test vérifie qu'aucun texte affiché ne la contient. Le formol (A §4.2) n'est **pas** proposé dans cette version ; un renvoi vers un vétérinaire s'affiche au-delà du sel.
- CA-73.4 : un traitement saisi est enregistré au journal et son coût est affecté au lot.

**US-74** (innovation I3) — En tant qu'éleveuse, je vois le prochain repas et mon stock d'aliment sur l'écran d'accueil de mon téléphone, et je marque « Nourri » depuis le widget.
- CA-74.1 : widget Android (taille 2 × 2 et 4 × 2) ; même cas d'usage que US-21 ; mise à jour après chaque saisie.

**US-75** (innovation I10) — En tant qu'éleveuse, la ration et la courbe se calent sur l'historique de mon bac, et l'app me dit comment il se situe par rapport à la courbe de référence.
- CA-75.1 : le message dit l'écart en % et sa base (nombre de pesées) ; aucun calage avec moins de 2 pesées.

### E10 — Multi-appareils et commercial (M6-M7, Should)

**US-80** (M6) — En tant que gérante, j'ajoute un nourrisseur qui voit Aujourd'hui sans aucun montant.
- CA-80.1 : rôles gérante, nourrisseur et observateur, vérifiés **côté serveur**.
- CA-80.2 : en mode nourrisseur, aucun montant n'est visible (test automatique sur chaque écran du rôle) ; gros boutons, pictogrammes.

**US-81** (M6) — En tant que fondateur, je consulte la ferme sur desktop et sur le web, synchronisée.
- CA-81.1 : les saisies hors ligne se synchronisent à la reconnexion, sans perte ni doublon (idempotence par `opId`).
- CA-81.2 : l'isolation entre fermes est prouvée par des tests automatisés.

**US-82** (M6) — En tant que gérante, je compte mes poissons et je vois l'écart chiffré.
- CA-82.1 : comptage partiel ou total ; écart en poissons et en F ; historique des écarts.

**US-90** (M7) — En tant que nouvelle éleveuse, j'essaie le palier Ferme pendant 30 jours.
- CA-90.1 : l'essai s'active par un **code gratuit** (décision du 2026-12-09), une seule fois par ferme.
- CA-90.2 : à la fin de l'essai, **aucune donnée n'est perdue ni bloquée** en lecture. Les fonctions du palier Ferme passent en lecture seule, et les bacs au-delà de 2 restent consultables.
- CA-90.3 : le paywall reprend les promesses du prototype : paliers Découverte, Ferme et Programme, prix, paiement par MoMo ou OM, « sans engagement », et l'économie estimée par Pisca ce mois-ci.

**US-91** (M7) — En tant qu'éleveuse, j'active mon abonnement avec un code acheté en mobile money.
- CA-91.1 : code saisi hors ligne, vérifié localement (format signé ; mécanisme arrêté par ADR en phase 3), avec une durée.
- CA-91.2 : **licence pilote d'Audrey** : palier Ferme sans limite de durée (décision du 2026-12-09), émise par un code dédié.

### E11 — Plusieurs fermes (décision du fondateur du 2026-12-15 ; calendrier en ordre B)

Modèle de données et isolation dès M1 (ADR-015 §1) ; création et bascule de ferme (US-100) en **M3** ; vue consolidée (US-101) **entière en M5**, car elle s'appuie sur le conseiller et les risques de M5, et ENF-0 interdit de la livrer par morceaux.

**US-100** — En tant qu'exploitante de plusieurs fermes, je les gère toutes dans Pisca et je passe de l'une à l'autre en un geste.
- CA-100.1 : création de fermes sans limite technique ; chacune a son nom (affiché sur le splash quand elle est active, US-00), son pays et donc sa devise et sa fiscalité, ses bacs, ses caisses, ses clients, ses fournisseurs et sa série de reçus. L'abonnement peut limiter le nombre de fermes (paliers, M7).
- CA-100.2 : un sélecteur de ferme toujours accessible (en-tête ; sur grand écran, par la recherche unique, Ctrl+K, CA-04.1, qui propose « Aller à la ferme … ») ; la ferme active se reconnaît partout (nom et couleur d'accent facultative).
- CA-100.3 : **isolation stricte** : aucune donnée d'une ferme n'apparaît dans une autre, sauf dans la vue consolidée. Tests automatiques sur chaque requête (déjà exigé par CA-81.2, avancé en M2).
- CA-100.4 : un client ou un fournisseur peut être partagé entre fermes (même personne, comptes séparés par ferme).

**US-101** — En tant qu'exploitante, je vois **toutes mes fermes ensemble**.
- CA-101.1 : tableau de bord « Toutes mes fermes » : biomasse, valeur sur pied, ventes et charges du mois, trésorerie, créances, stock d'aliment en jours, risques ouverts, par ferme et en total.
- CA-101.2 : les totaux ne mélangent jamais deux devises : un total par devise, sans conversion implicite.
- CA-101.3 : le conseiller trie ses cartes sur toutes les fermes ; chaque carte dit de quelle ferme elle parle.

### E12 — Import de fichiers (M4b ; décision du fondateur du 2026-12-15)

> **Révisé le 2026-12-28 (ADR-018)** : l'import CSV passe en M3b et l'import PDF en M3c, pour toutes les activités. S'ajoutent les articles, les clients et fournisseurs, le stock de départ et les inventaires. Un PDF inconnu contenant du texte est accepté : l'utilisateur en désigne les colonnes. Ceci remplace la première partie de CA-111.3 ; les scans et les photos restent refusés.

**US-110** (M4b) — En tant qu'éleveuse, j'importe mes ventes, mes dépenses et mes achats depuis un fichier CSV, séparés ou tous réunis.
- CA-110.1 : un assistant associe les colonnes du fichier aux champs de Pisca (date, montant, type, catégorie, client ou fournisseur, caisse, bac ou lot, référence) ; il reconnaît seul le **format d'export de Pisca** (aller-retour sans réglage) et retient les associations par fichier.
- CA-110.2 : un fichier qui mélange plusieurs types est accepté : une colonne « type » (ou une règle de l'assistant) répartit les lignes.
- CA-110.3 : **aperçu avant tout enregistrement** : lignes valides, lignes en erreur avec la raison, **doublons probables** (même date, même montant, même référence, ou déjà importés) écartés par défaut.
- CA-110.4 : séparateurs, encodages (UTF-8, Windows-1252), formats de date et de nombre français et anglais reconnus.
- CA-110.5 : un import est un **lot d'import** : il s'annule d'un bloc par des événements inverses (ADR-015 §2), et chaque écriture garde `source = import` et le nom du fichier. L'aperçu de l'annulation signale ce qui ne s'annule pas seul : reçu émis (avoir), paiement saisi depuis, client créé par l'import et déjà cité.

**US-111** (M4b) — En tant qu'éleveuse, j'importe des PDF dont Pisca connaît le modèle.
- CA-111.1 (M4b) : un PDF produit par Pisca (rapport, dossier comptable, reçus) porte ses données en pièce jointe lisible par machine ; le réimporter ne perd rien.
- CA-111.2 (M4b) : relevés **MTN MoMo** et **Orange Money** au format PDF texte : chaque opération devient une ligne proposée (encaissement, paiement, frais), rapprochée des ventes et dépenses existantes (prolonge le rapprochement MoMo).
- CA-111.3 : un PDF d'un modèle inconnu, ou scanné sans texte, est refusé avec une explication et la proposition d'un CSV ; la lecture de scans et de photos (reconnaissance de texte) est hors de cette version.
- CA-111.4 : les modèles de relevés reconnus vivent dans le `CountryPack` (versionnés, testés par des relevés de référence anonymisés).

### E13 — Risques (M5 ; décision du fondateur du 2026-12-15)

**US-120** — En tant qu'exploitante, je vois les risques qui menacent chaque ferme, ce qu'ils me coûteraient et comment m'en protéger.
- CA-120.1 : carte des risques par ferme : eau (coupure, qualité), maladie et mortalité, prix de l'aliment, rupture ou retard fournisseur, vol, trésorerie, panne de matériel, marché (prix de vente, mévente), climat (chaleur).
- CA-120.2 : chaque risque a une probabilité (faible, moyenne, forte), un **impact chiffré en F** calculé sur les données de la ferme (ex. « 3 jours sans eau sur le bac B : 210 000 F de poissons exposés »), ses **signaux** suivis par le conseiller et un **plan de parade** (gestes, réserves, contacts).
- CA-120.3 : **tests de résistance** de la trésorerie : « aliment +20 % », « mortalité ×2 », « vente retardée d'un mois », « prix de vente −15 % », appliqués au plan de 12 mois ; résultat : le mois où la caisse passe sous zéro, s'il existe.
- CA-120.4 : le niveau de chaque risque se recalcule à chaque événement ; un risque qui monte crée une carte du conseiller (règles du `RulePack`, seuils en HYPOTHÈSE).
- CA-120.5 : vue consolidée sur toutes les fermes (US-101).

### E14 — Complétude (validée par le fondateur le 2026-12-15)

Les propositions P1 à P15 de `completude.md` §2 sont **validées**, avec leur jalon et leur priorité. Chacune reçoit ses critères d'acceptation détaillés au plus tard au lancement de son jalon :

| Jalon | Fonctions |
|---|---|
| M3 | P10 verrouillage de l'app (code ou empreinte, écran masqué dans les apps récentes) ; P1 fournisseurs, achats à crédit et dettes fournisseurs |
| M4b | P3 pièces justificatives jointes |
| M4 | P2 employés et paie ; P5 prêts et tontines dans la trésorerie ; P6 budget de cycle comparé au réel |
| M5 | P4 matériel et entretien ; P7 transformation (fumé, braisé) ; P9 traçabilité ; P11 rapport mensuel ; P13 agenda unique ; P14 objectifs par cycle |
| M6 | P2 tâches par personne ; P12 partage en lecture (rôle observateur) |
| M6-M7 | P15 multi-espèces (inchangé) |
| Hors version | P8 écloserie, à confirmer avec Audrey |

## 4. Cas limites (à couvrir par des tests)

| Cas | Comportement attendu |
|---|---|
| Reprise avec plus de morts et de ventes que le nombre de départ | Refus, avec un message qui montre le calcul. Sans objet si l'effectif du jour est donné approximatif ou inconnu (CA-10.6) : un écart avec le nombre de départ est signalé, jamais refusé |
| Pesée incohérente (poids moyen ×3 en une semaine, ou divisé par 3 en une semaine) | Enregistrée, mais confirmation demandée (« es-tu sûre ? ») et signalée sur la courbe. La chute est une extension décidée par la coordination le 2026-12-26, en l'absence du fondateur (ADR-006 §5) |
| Changement de date ou de fuseau du téléphone | Les événements gardent leur horodatage d'origine ; l'horloge est injectée ; un recul d'heure ne crée pas de « repas manqué » fantôme |
| Batterie vide pendant une vente | Rien n'est enregistré à moitié : chaque écriture est une transaction, outbox comprise. Au retour, le brouillon de vente est proposé |
| Mort du processus pendant « Nourri » | Soit l'événement est écrit, soit il ne l'est pas. Jamais de stock décrémenté sans repas |
| Deux lots partagent un même produit d'aliment | Le stock est commun ; la consommation est attribuée par lot |
| Stock d'aliment négatif (repas saisi sans achat enregistré) | Autorisé, mais affiché en rouge avec la carte « enregistre ton achat d'aliment » ; jamais bloquant pour « Nourri » |
| Deux fermes de devises différentes dans la vue consolidée | Un total par devise, jamais additionnés ni convertis |
| Bascule de ferme pendant une saisie en cours | Le brouillon reste attaché à sa ferme d'origine et est proposé au retour ; rien n'est écrit dans l'autre ferme |
| Import d'un fichier déjà importé | Toutes les lignes signalées en doublons probables et écartées par défaut |
| Montant ambigu dans un CSV (« 1.500 ») | Question posée une fois pour le fichier ; jamais de conversion par nombre à virgule flottante |
| Restauration automatique alors que l'ancien téléphone vit encore | Nouvel identifiant d'appareil et nouvelle série de reçus ; avertissement sur les deux copies qui divergent |
| Vente supérieure à l'effectif estimé | Autorisée ; l'estimation est recalée et la fourchette élargie ; carte « compte ton bac » |
| Client supprimé avec des reçus | Suppression logique ; les reçus gardent son nom tel qu'il était à l'émission |
| Numéro de reçu en cas de restauration d'une vieille sauvegarde | Le compteur reprend au plus grand numéro connu ; jamais de doublon. Le risque de trou entre deux appareils est traité en M6 |
| Température non saisie depuis 30 jours | Valeur par défaut, et carte de rappel « mesure la température » |
| Poids au-delà de la courbe (au-delà de 2 kg) | Plafond de la dernière classe ; avertissement « hors table » |
| Lot sans aucun prix de vente connu | Valeur sur pied au prix habituel du pack pays [pack: `market.defaultSalePricePerKg`], signalée comme estimation |
| Client qui retient l'acompte IR de 2,2 % (hôtel, société listée par l'arrêté du 5/01/2026) | Le reçu porte le montant facturé ; l'encaissement est enregistré pour 97,8 % avec une ligne « retenue AIR » rattachée à la vente. La créance n'affiche pas un reste dû fantôme [pack: `tax.igs.withholdingAirRate`] |
| CA sur 12 mois qui change de classe IGS | La provision trimestrielle est recalculée (règle R26) ; le barème utilisé et sa date sont affichés ; l'estimation n'est jamais présentée comme l'impôt officiel |

## 5. Ce qui répond à l'erreur (scénarios de retour)

| Écriture | Ce qui a été engagé | Ce qui répond |
|---|---|---|
| Ferme, bac, client, produit d'aliment (paramètres) | Rien d'émis | Modification libre ; suppression logique si rien n'y fait référence, sinon archivage |
| « Nourri », mort, pesée, relevé d'eau | Une donnée qu'aucun document émis ne cite | « Annuler » pendant 10 s, puis événement inverse daté |
| Dépense, achat d'aliment, transfert entre caisses | Un solde de caisse | Événement inverse (contre-passation), visible dans le journal |
| Vente avec reçu partagé | Un numéro remis au client | **Avoir** numéroté ; le reçu reste |
| Paiement d'une dette | Un reçu de paiement | Annulation par paiement inverse ; trace conservée |
| Lot clôturé | Un bilan | Réouverture explicite par la gérante, tracée au journal d'audit |

## 6. Hors du PRD, renvoyé ailleurs
- Exigences non fonctionnelles : `exigences-non-fonctionnelles.md`.
- Événements analytiques : `plan-de-mesure.md`.
- Valeurs et sources : `packs/`.
- Cas de référence chiffrés : `golden-tests.md`.
- Textes fiscaux confirmés : `conformite-cameroun.md`.
- Décisions techniques (modèle d'incertitude, mécanisme des codes d'activation, numérotation multi-appareils) : ADR de la phase 3.
