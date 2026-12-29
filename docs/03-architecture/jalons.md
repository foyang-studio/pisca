# Jalons M1 à M7

Le périmètre vient du PRD §2 (colonnes Must et Should) et de `completude.md` (E11 à E14, US-43, US-44, P1 à P15). Les cibles viennent de `qualite.md`. Le niveau exigé de chaque version vient d'ENF-0 (`exigences-non-fonctionnelles.md`), la copie d'avant migration et le retour arrière de l'ADR-015 §5.

**Chaque jalon est livrable, démontrable et indépendant.** À partir de M2, il passe deux contrôles (ENF-0) :
- la **porte de remise**, **avant** de remettre la version à Audrey : la porte commune (§1) et tout ce qui se vérifie sans usage réel, avec des données de test réalistes ou une copie de ses données ;
- la **clôture**, **après** une période d'usage réel : les mesures qui demandent ses données (consommation réelle, une semaine ou un mois de données, objectifs O1 à O4). Un défaut trouvé pendant cette période se corrige par une version corrective (§3).

Le jalon suivant commence dès la porte de remise passée ; il n'attend pas la clôture (§4.5). Le journal du jalon contient toujours une section « Non vérifié à ce stade ».

> **Décisions du fondateur du 2026-12-15.**
> - **Ordre B retenu** : M2 plus court, et un jalon M4b « Comptabilité et import ». L'ordre A est gardé en annexe, pour la trace.
> - **Pisca est une application de production, pas un MVP (ENF-0).** Chaque version remise à Audrey, dès M2, est complète pour ce qu'elle contient. Une fonction qui n'est pas prête n'apparaît pas.
>
> **Estimation : 39,25 à 75 semaines de travail, environ 52,25 probables** (dont 1 / 1,75 / 2,75 pour les graphiques, ajoutés le 2026-12-15 ; dates du §4.3 à recalculer au recalibrage de la fin de M1), plus une demi-semaine de fêtes et les attentes du §4.5. ENF-0 y compte pour environ 5 semaines (§4.2). Ce document remplace le calendrier de `PROJECT_BRIEF.md` (12,5 semaines) et l'estimation précédente de Dev (environ 26 semaines). Aucune fonction validée n'est retirée.
>
> **Tant que la vitesse de M1 n'est pas mesurée, la valeur probable est plutôt une borne basse, et la haute n'est pas un plafond.** L'estimation a déjà doublé une fois (12,5 → 26 semaines), puis pris 74 % avec les ajouts du 2026-12-15 (26 → 45), ENF-0 la porte à 50,5, et les graphiques à 52,25. La disponibilité de 15 à 25 h par semaine porte à elle seule un écart de ± 25 % : 52,25 semaines font environ 785 à 1 305 heures. Les ajouts sont chiffrés par comparaison, sans découpage en tâches.

## 0. Comment lire les estimations

- **Une seule personne développe**, à 15-25 h par semaine, comme pour l'estimation précédente. La revue, les corrections demandées par la Revue et le journal de jalon sont compris.
- Une estimation se lit **basse / probable / haute**, en semaines :
  - **basse** : tout se passe comme prévu ;
  - **probable** : quelques reprises, une porte à refaire ;
  - **haute** : chaque point de la ligne « ce qui la fait varier » coûte cher. La somme des hautes suppose que tout dérape en même temps. Ce n'est pas un plafond : une vitesse plus lente que prévu la dépasse (encadré de tête).
- La ligne de base de chaque jalon est l'estimation précédente (environ 26 semaines au total). Les ajouts du 2026-12-15 et ENF-0 sont chiffrés à part, pour que le fondateur voie ce que chacun coûte.
- **Rien n'est mesuré.** Le spike a compilé le socle, mais il ne dit rien de la vitesse sur du code métier. La vitesse réelle de M1 recalibre tout le reste (§6).

## 1. Porte commune à tous les jalons (porte de remise)

1. **CI verte** sur `main`, avec la vérification Roborazzi (`verifyRoborazziJvm` depuis le spike, `spike-m1-rapport.md`). Toutes les gardes de `tests.md` §2.4 passent, et chacune a été **éprouvée** une fois.
2. **Test de chaîne sans doublure** allongé des fonctions du jalon (`tests.md` §2.1).
3. **Isolation entre fermes** : le test de comportement de l'ADR-015 §1 couvre chaque DAO ajouté au jalon. Deux fermes sont remplies, et aucune lecture pour la ferme A ne rend une ligne de la ferme B.
4. **Articles d'aide** de chaque écran, fonction et réglage livrés au jalon. La garde CA-05.3 est verte. La **recherche unique** trouve chaque fonction et chaque réglage du jalon.
5. **Mode avion** : parcours complet sur un appareil réel (ENF-1.1).
6. **Cibles bloquantes** de `qualite.md` mesurées et consignées.
7. **Scénarios de retour** (PRD §5) des écritures du jalon : testés.
8. **Recherche des modules morts** : chaque module déclaré dans `settings.gradle.kts` est importé quelque part.
9. **Niveau production (ENF-0)**, pour toute version remise à une utilisatrice, à partir de M2, sur chaque cible remise (APK ; desktop quand il est remis) :
   - **migration depuis chaque schéma publié**, à partir de M3 : un test en CI part de la base de chaque version déjà remise et arrive au schéma du jalon, sans perte, sans doublon ni valeur faussée (ENF-0.3, `tests.md` §2.5). Avant la migration, la base est copiée dans `filesDir/pre-migration/` (ADR-015 §5). En M2, le schéma remis est figé et une base plus récente est refusée ;
   - **build `release` signé définitif** : clé et identifiant définitifs, minifié, sans code de débogage ni menu caché ; numéro de version et notes de version en français (ENF-0.4). Le parcours de remise passe sur un build minifié (`tests.md` §2.6), et l'empreinte de la clé est contrôlée sur la PR avec une clé de test et sur l'étiquette avec la clé définitive (`ci.md` §4.1) ;
   - **aucune fonction partielle visible** : chaque fonction livrée remplit tous ses critères d'acceptation et tous ses états (chargement, vide, erreur, hors ligne, succès). Aucun écran ni bouton « bientôt disponible », aucune donnée fictive. Ce qui n'est pas prêt n'apparaît pas (ENF-0.1) ;
   - **procédure de retour arrière** de l'ADR-015 §5, écrite, et jouée sur un appareil de test à partir de M3, de la version du jalon vers la précédente (ENF-0.5, R-16) ;
   - finition au niveau final : design system, mouvement, accessibilité et textes relus (ENF-0.2) ; budgets d'ENF-3 mesurés sur l'appareil de référence, un dépassement bloque la remise (ENF-0.6) ; journal de plantage exportable (US-40).
10. **Journal du jalon**, avec « Non vérifié à ce stade » rempli. Rien de non vérifié n'est présenté comme fait à l'utilisatrice (ENF-0.7).

## 2. Les jalons, dans l'ordre décidé (B)

### M1 — Socle, design system et premier lancement

**Estimation : 2,5 / 3,25 / 4,5 semaines.** M1 n'est pas remis à Audrey : ENF-0 commence en M2.

| Poste | Basse | Probable | Haute |
|---|---|---|---|
| Base (estimation précédente) | 2,5 | 3 | 4 |
| Spike de compilation déjà fait (PR #5) | −0,25 | −0,25 | −0,25 |
| Schéma multi-fermes : `ActiveFarm`, `party` et `party_farm`, portée de l'outbox, `source = import` et `importBatchId` ; garde Konsist `farmId` intégrée ; test de comportement d'isolation | 0,25 | 0,5 | 0,75 |

Ce qui la fait varier : le design system complet (5 palettes, 4 accords typographiques, mouvement), les gardes R2, R4 et R9 encore à écrire et à éprouver.

- **Socle :**
  - modules de `modules.md` ;
  - plugins de convention et catalogue contrôlé contre l'ADR-001 (faits au spike) ;
  - gardes R1, R2, R3, R4, R6, R7 et R9, éprouvées (R1, R3, R6 et R7 le sont depuis le spike).
- **Design system :**
  - tokens générés depuis `tokens.json` ;
  - 5 palettes, dont la dynamique ;
  - 4 accords typographiques réduits aux caractères utiles ; poids mesuré, **retrait de l'accord Net au-delà de 1,1 Mo** de fichiers embarqués (décision du fondateur du 2026-12-15, qui remplace celle du 2026-12-10 ; `m1a.md` §2 et §6) ;
  - taille du texte ;
  - mouvement (`PiscaMotion`) ;
  - composants de `composants.md` avec previews et tests d'image.
- **Écran d'ouverture :** les deux étages de l'ADR-004, concept A « Goutte » seulement.
- **Accueil (E1)** : pays, espèce, bacs et volume, boîte de mesure (US-01 à US-03). Packs embarqués et validés.
- **Paramètres :** rubrique **Ferme** (tout ce que l'accueil a demandé se corrige, ENF-8.4 ; ajoutée par la Coordination le 2026-12-26, lot M1e) et rubrique **Apparence** (couleurs, police, taille, aperçu en direct).
- **Recherche unique et aide contextuelle sur les écrans de M1.** Index en mémoire (ADR-013) ; l'index FTS arrive avec les premières données, en M2.
- **Base Room avec outbox** (ADR-006, ADR-009 §1), dans sa forme multi-fermes de l'ADR-015 §1 ; **export du schéma Room activé** dès la première version de la base, pour que les tests de migration d'ENF-0 aient leur point de départ ; journal de plantage local.
- **Porte de M1 :**
  - accueil en moins de 2 minutes, sans réseau ;
  - démarrage mesuré (non bloquant) ;
  - taille de l'APK mesurée (alerte) ;
  - contrastes à 0 échec ;
  - **vitesse réelle consignée** dans le journal, et le §4 recalculé (§6).

### M2 — Le vrai élevage d'Audrey

**Estimation : 5,25 / 6,75 / 9,75 semaines** (graphiques ajoutés le 2026-12-15 : +0,5 / +0,75 / +1,25). Les fonctions pèsent 4,75 / 5,75 / 8,25 ; ENF-0 ajoute 0,5 / 1 / 1,5, parce que M2 est la première version remise.

| Poste | Basse | Probable | Haute |
|---|---|---|---|
| Base (estimation précédente), sans les raccourcis (I2, en M3) | 3,25 | 3,75 | 4,75 |
| Plusieurs fermes, partie données : sauvegarde de toutes les fermes ou d'une seule, recherche limitée à la ferme active, isolation des DAO de M2 | 0,5 | 0,5 | 0,75 |
| Sauvegarde automatique Android et détection de restauration (US-44) | 0,5 | 0,75 | 1,5 |
| Graphiques : module `core:charts`, intégration de Vico (première compilation avec CMP 1.13), thème tiré des tokens, résumé TalkBack et vue en tableau, états ; premier graphique `GrowthChart` de la fiche bac (`composants.md` §13) | 0,5 | 0,75 | 1,25 |
| ENF-0, première version remise : build `release` signé et minifié, contrôlé en CI (`ci.md` §4.1) ; parcours de remise sur build minifié ; schéma publié figé ; refus propre d'une base plus récente que l'app, avant l'ouverture par Room (R-16) | 0,25 | 0,5 | 0,75 |
| ENF-0 : tous les états et la finition finale des écrans de M2 | 0,25 | 0,5 | 0,75 |

Ce qui la fait varier :
- la reprise en cours de cycle et le jumeau à fourchettes ;
- la sauvegarde automatique, qui ne s'éprouve que sur appareil (§5) ;
- la carte A11, qui demande un premier fil de cartes du conseiller trois jalons avant son moteur (M5) ;
- la minification du build `release` : une règle de conservation manquante ne se voit qu'à l'exécution.

- **Objectif : Audrey utilise l'app sur son vrai élevage, dans une version de production.** C'est ce dont elle a besoin chaque jour pour ses 300 poissons.
- **Fonctions :**
  - bacs, lots, **reprise en cours de cycle**, jumeau avec fourchettes (ADR-006 §5) ;
  - alimentation : plan de repas, « Nourri » en un geste, appétit, rappels, **action Nourri depuis la notification** (I1) ;
  - **mode « À satiété » (US-20b)**, le défaut d'Audrey :
    - horaires préréglés « toutes les 4 h de 7 h à 19 h » (`meals.satietySchedulePresets`) ;
    - quantité réellement donnée, préremplie avec celle de la veille ;
    - ration calculée affichée comme référence ;
    - carte A11 au-delà de +25 % trois jours de suite. Cette carte est complète pour son critère ; le fil des autres cartes arrive avec le moteur, en M5 ;
  - **méthode d'alimentation au choix (US-29) et effectif approximatif ou inconnu (CA-10.6)**, décision du fondateur du 2026-12-26. Poste non chiffré : il entre dans le recalage des dates à la fin de M1 ;
  - morts, pesées, comptages ;
  - **clôture d'un lot et réouverture explicite, tracée (US-13)**, sans bilan : le bilan de fin de cycle (US-64) arrive en M4. Décision de la Coordination du 2026-12-28, **à revoir par le fondateur** : sans clôture, un bac dont le lot est vendu ne peut pas en recevoir un nouveau (CA-11.2). Côté données d'abord ; poste non chiffré.
    - **Question ouverte : le transfert d'un lot vers un autre bac.** CA-11.2 le cite, aucun critère ne le décrit. Deux cas à trancher avant de l'écrire : le bac d'arrivée porte déjà un lot ; une partie seulement des poissons change de bac. **Hors de M2** (décision de la Coordination du 2026-12-28, à revoir par le fondateur) ;
  - sauvegarde, restauration (chiffrée en option, ADR-014) et export CSV ;
  - **plusieurs fermes, partie données (E11)** : le modèle, l'isolation et la sauvegarde multi-fermes. Rien n'est visible tant que l'écran de création d'une autre ferme n'est pas livré (M3) ;
  - **sauvegarde automatique Android (US-44)** et détection d'une restauration sur un autre appareil (ADR-015 §4).
- **Préalable levé :** le raccord de la ration (ADR-012) est accepté (option 1), et ses golden tests sont modifiés (G1.5 à G1.12, lot 3b).
- **Licence pilote d'Audrey :** un code permanent (ADR-011). L'outil d'émission minimal est prêt en M2, même si les paliers payants viennent en M7. Ses tables, comme `audit_log`, viennent après le gel du schéma, par une migration (décision de la Coordination du 2026-12-28, à revoir par le fondateur).
- **Porte de remise de M2 :**
  - `GrowthChart` conforme à ENF-5.7 (phrase-titre, résumé TalkBack, « Voir en tableau »), joué avec TalkBack sur l'appareil de référence ;
  - Q1, Q2, Q3, Q6, Q13 et Q15 bloquants ;
  - reprise en cours de cycle chronométrée sur l'appareil de référence, avec un cycle de test semblable à celui d'Audrey (≤ 5 min, CA-10.5) ;
  - **restauration testée en CI** ;
  - **restauration automatique réussie sur le même appareil** : `bmgr backupnow`, désinstallation, réinstallation d'un APK signé avec la même clé ;
  - **restauration réussie sur un autre téléphone**, le cas réel d'US-44 : compte Google restauré pendant la mise en route du nouveau téléphone, Pisca installé avec la même clé ; marqueur d'installation absent, donc `deviceId` régénéré et nouvelle série de reçus (CA-44.3) ; message « Ferme retrouvée » affiché ;
  - isolation entre fermes prouvée sur les DAO de M2 ;
  - **bac : colonne d'archivage ajoutée avant le gel, dès qu'un cycle cite un bac** (suppression franche impossible ; ADR-006 §1, journal de M1d §4) ;
  - **écart G6.1 : la table proposée vient d'une source du pack et reste au choix de l'éleveur.** Fait le 2026-12-28 : l'app propose la table de terrain (611,7 kg, indice 1,44). Aucun critère de sortie n'attend plus de réponse d'Audrey (décision de la Coordination du 2026-12-28, à revoir par le fondateur). Pour mémoire, l'écart concerne la table mélangée (825,8 kg par la ration contre 551 kg chez Oladele, `golden-tests.md` G6 ; ajouté par la coordination le 2026-12-26, en l'absence du fondateur). L'écart ne porte pas que sur le nombre de sacs : la **ration quotidienne** affichée à Audrey vient du même moteur, et au granulé de 6 mm elle suppose un indice de consommation de 2,23 sur la courbe terrain. Soit la ration est trop forte au-delà de 200 g, soit la courbe est trop lente : des quantités réelles le diront, à la porte ou plus tard ;
  - **packs lus en classes typées** (retour à l'ADR-007 §1, écart de M1b) : chaque moteur de M2 lit sa partie du pack en `PackValue<T>` et en types dédiés, et un test charge chaque pack réel dans ces classes ;
  - **ENF-0, première remise** :
    - identifiant de l'app et clé de signature définitifs, confirmés par le fondateur **avant** la construction de l'APK (R-5) ;
    - l'APK remis est un build `release` minifié, et le parcours complet passe sur lui, pas seulement sur le build de débogage ;
    - une base d'une version future est refusée avec un message, sans plantage ni effacement (préalable au retour arrière de M3) ;
    - journal de plantage exportable ; canal de support d'Audrey écrit dans le journal du jalon.
- **Clôture de M2** (usage réel) :
  - reprise de son vrai cycle chronométrée avec Audrey, au rendez-vous de remise (≤ 5 min, CA-10.5) ;
  - O1 commence à se mesurer (≥ 85 % des jours avec un « Nourri » sur 4 semaines) ; le résultat des quatre semaines est consigné à la clôture de M3.

### M3 — Ventes, reçus, caisses, fournisseurs

**Estimation : 6,25 / 8 / 11,75 semaines.**

| Poste | Basse | Probable | Haute |
|---|---|---|---|
| Base (estimation précédente) | 3,5 | 4 | 5,5 |
| Spike d'extraction et d'écriture PDF (ADR-015, Non vérifié), en ouverture du jalon | 0,25 | 0,25 | 0,5 |
| Fournisseurs, achats à crédit, dettes fournisseurs (P1) | 0,75 | 1 | 1,5 |
| Verrouillage de l'app (P10) | 0,25 | 0,5 | 0,75 |
| Plusieurs fermes, partie écran : création d'une autre ferme, sélecteur, bascule animée, nom sur le splash (US-100) | 0,25 | 0,5 | 0,75 |
| Raccourcis (I2) | 0,25 | 0,25 | 0,25 |
| ENF-0, première mise à jour : tests de migration depuis chaque schéma publié (`tests.md` §2.5), copie d'avant migration, procédure de retour arrière | 0,5 | 0,75 | 1,25 |
| ENF-0 : export chiffré de la copie d'avant migration et écran de secours après deux ouvertures ratées (ADR-015 §5), fonction visible et donc finie : écran, code, aide, recherche, tests (écran de secours ajouté le 2026-12-15 : chiffrage à revoir au recalcul de la porte de M1) | 0,25 | 0,25 | 0,5 |
| ENF-0 : migration du jalon, états et finition des écrans de M3, contrôles de remise | 0,25 | 0,5 | 0,75 |

Ce qui la fait varier :
- les reçus en PDF et en image sur deux plateformes ;
- le choix de la bibliothèque PDF, qui doit aussi **écrire** une pièce jointe (`/EmbeddedFiles`, CA-111.1, livré en M4b) et tenir dans le budget de 15 Mo par ABI (Q6). On ne la choisit qu'une fois, ici ;
- les séries de numérotation ;
- la première migration d'une base réelle, celle d'Audrey.

- **Spike PDF en ouverture**, avant tout écran (R-2). Son résultat est consigné au journal.
- **Ventes :** vente rapide en 4 champs, prix conseillé et plancher, **reçu numéroté** (ADR-010), avoir, partage WhatsApp, crédit et relances, réservations.
- **Caisses et dépenses** ; SMS MoMo (I6).
- **Fournisseurs (P1)** : carnet, achats à crédit avec échéance, « ce que je dois » à côté de « ce qu'on me doit », prix du sac dans le temps.
- **Stock et inventaire** (avancés de M4 par le fondateur le 2026-12-29) : un seul journal de mouvements, aliment compris (ADR-018). « Nourri » décrémente le stock (CA-21.1). L'estimation du jalon ne le compte pas encore.
- **Verrouillage de l'app (P10)** : il arrive avec les premiers montants sensibles (ventes, caisses, créances).
- **Plusieurs fermes, partie écran (US-100)** : création d'une autre ferme, sélecteur, bascule. **À confirmer avant M2 :** si Audrey tient déjà deux fermes, ce poste revient en M2 (§4.1).
- **Raccourcis (I2).**
- **Should :** affiche « poissons disponibles » (I4), QR du reçu (I5), palette de commandes et mode marché (I11, I13).
- **Index FTS** des clients, fournisseurs, reçus et ventes.
- **Porte de remise de M3 :**
  - vente en ≤ 30 s (CA-50.5) ;
  - Q4 et Q7 bloquants ;
  - formules interdites absentes de tous les textes (test) ;
  - partage WhatsApp de bout en bout sur deux appareils de test ;
  - **fournisseurs P1** : un achat à crédit puis un paiement partiel donnent le bon « ce que je dois », par fournisseur et par ferme, prouvé par le test de chaîne ; l'échéance dépassée crée une alerte ;
  - **bascule de ferme** en un geste, retour à Aujourd'hui de la ferme choisie ; un brouillon commencé reste attaché à sa ferme d'origine (PRD §4) ;
  - **ferme créée sans bac** (US-100) : la porte de l'app rouvre l'accueil pour une ferme active sans bac (CA-01.5), et l'accueil créerait une seconde ferme. La création de ferme doit donc mener à la création du premier bac, jamais à l'accueil, test de chaîne à l'appui. Aucun chemin de M1 n'y mène : l'accueil écrit la ferme et ses bacs dans une seule transaction (journal de M1d §8). Si US-100 revient en M2 (§4.1), cette ligne part avec elle ;
  - **verrouillage P10** : l'app ne s'ouvre qu'avec le code ou l'empreinte, et l'écran est masqué dans les apps récentes, vérifié sur un appareil réel ;
  - **première mise à jour (ENF-0.3)** : la version de M2 d'Audrey, avec une copie de ses vraies données, passe en version de M3 sans perte ; la copie d'avant migration existe dans `filesDir/pre-migration/` ; la procédure de retour arrière vers M2 de l'ADR-015 §5 est jouée une fois sur un appareil de test, export chiffré compris.
- **Clôture de M3** (usage réel) :
  - partage WhatsApp d'un vrai reçu par Audrey à un client ;
  - O1 sur les quatre premières semaines de M2 consigné.

### M4 — Aliment et pilotage : le quotidien d'Audrey complet

**Estimation : 4,5 / 6 / 8,25 semaines** (graphiques ajoutés le 2026-12-15 : +0,25 / +0,5 / +0,75).

| Poste | Basse | Probable | Haute |
|---|---|---|---|
| Base (estimation précédente) | 2,5 | 3 | 4 |
| Employés et paie (P2, partie paie) | 0,5 | 0,75 | 1 |
| Prêts et tontines dans la trésorerie (P5) | 0,5 | 0,75 | 1 |
| Budget de cycle comparé au réel (P6) | 0,5 | 0,5 | 0,75 |
| Graphiques `CashflowChart` (trésorerie sur 12 mois) et `FeedStockChart` (stock et autonomie) | 0,25 | 0,5 | 0,75 |
| ENF-0 : migration du jalon, états et finition, contrôles de remise | 0,25 | 0,5 | 0,75 |

Ce qui la fait varier :
- la prévision d'aliment, qu'on ne valide qu'avec deux semaines de données réelles ;
- la trésorerie sur 12 mois, qui reçoit maintenant la paie, les prêts et les tontines.

- **Fonctions :** jours d'autonomie sur le stock tenu depuis M3, plan d'achat lié à la trésorerie, compte du lot, coût d'un poisson, trésorerie sur 12 mois, simulateur, « et si » sur le jumeau (I8).
- **Complétude :** paie en dépense récurrente avec avances déduites (P2) ; échéancier de prêt ou de tontine dans la trésorerie et les alertes (P5) ; budget prévisionnel par lot, prérempli par le simulateur (P6).
- **Should :** photo d'étiquette (I7).
- **Porte de remise de M4 :**
  - `CashflowChart` et `FeedStockChart` conformes à ENF-5.7, joués avec TalkBack sur l'appareil de référence ;
  - prévision d'aliment calculée sur un jeu de test de deux semaines, et comparée à la main au résultat attendu ;
  - **paie P2** : un salaire mensuel avec une avance déduite apparaît une seule fois dans la trésorerie sur 12 mois et dans le compte du lot ;
  - **prêts et tontines P5** : un échéancier de test se retrouve, échéance par échéance, dans la trésorerie sur 12 mois, et une échéance proche crée une alerte ;
  - **budget de cycle P6** : un budget prérempli par le simulateur, puis l'écart au réel affiché sur une copie du lot en cours d'Audrey.
- **Clôture de M4** (usage réel) :
  - prévision d'aliment comparée à la consommation réelle d'Audrey sur 2 semaines, avec un écart ≤ ± 15 % (CA-61.4, O3). En mode « À satiété », la consommation réelle est la somme des quantités données ;
  - **le quotidien d'Audrey est complet** (`PROJECT_BRIEF.md`) : elle n'a plus besoin du cahier. Le socle de production d'Audrey au sens du PRD (M1 à M5) se termine en M5.

### M4b — Comptabilité et import

**Estimation : 3,5 / 5,25 / 8,25 semaines.** Ce jalon regroupe tout ce qui lit ou produit des fichiers comptables. Le dossier comptable y sort d'un seul tenant, puisque le stock d'aliment existe depuis M3 (§4.1).

| Poste | Basse | Probable | Haute |
|---|---|---|---|
| Pièces justificatives jointes (P3) | 0,5 | 0,75 | 1 |
| Import CSV : assistant, aperçu, doublons, annulation d'un bloc (US-110) | 1 | 1,5 | 2 |
| Réimport des PDF de Pisca (CA-111.1) | 0,25 | 0,5 | 1 |
| Relevés MTN MoMo et Orange Money (CA-111.2) | 0,75 | 1 | 2 |
| Dossier comptable (US-43) | 0,75 | 1 | 1,5 |
| ENF-0 : migration du jalon, états et finition, contrôles de remise | 0,25 | 0,5 | 0,75 |

Ce qui la fait varier :
- les formats réels des CSV ;
- les relevés MoMo, dont aucun exemplaire réel n'est en main (§5) ;
- la correspondance SYSCOHADA, en HYPOTHÈSE jusqu'à la relecture d'un comptable (R-7).

- **Pièces justificatives (P3)** : photo ou PDF joint à une dépense ou à un achat.
- **Import (E12)** : CSV libre (US-110), PDF produits par Pisca (CA-111.1), relevés MoMo et Orange Money (CA-111.2). Un modèle de relevé non vérifié sur un exemplaire réel reste en HYPOTHÈSE et **n'est pas proposé** (ADR-015 §2, ENF-0.1).
- **Dossier comptable (US-43)** : archive ZIP de la période, avec un CSV par journal, le PDF, les reçus, les pièces et le stock d'aliment au début et à la fin (CA-43.2).
- **Porte de remise de M4b :**
  - un aller-retour export-import sans perte (CSV et PDF de Pisca) ;
  - un import annulé d'un bloc, avec l'aperçu des trois cas de l'ADR-015 §2 ;
  - une pièce justificative jointe retrouvée dans le fichier de sauvegarde et dans le dossier ;
  - un dossier comptable produit sur une copie des données d'Audrey, avec le stock d'aliment, et contrôlé à la main ;
  - un relevé MoMo réel reconnu, si Audrey en a fourni un. Sinon, le modèle reste en HYPOTHÈSE et non proposé, et le journal le dit.
- **Clôture de M4b** (usage réel) : le dossier comptable d'un mois réel, produit par Audrey, remis à un comptable, et son retour consigné. Le stock d'aliment existe depuis la remise de M3, avant M4 : un mois complet est donc disponible à la remise de M4b.

### M5 — Conseiller, eau, santé, risques, toutes les fermes

**Estimation : 8 / 11,25 / 16 semaines, dont 5,5 / 7,5 / 10,75 pour les Must** (graphiques ajoutés le 2026-12-15 : +0,25 / +0,5 / +0,75).

| Poste | Priorité | Basse | Probable | Haute |
|---|---|---|---|---|
| Base (estimation précédente) | Must | 2,5 | 3 | 4 |
| Module Risques : carte, impacts chiffrés, tests de résistance, recalcul à chaque événement (E13) | Must | 1,5 | 2 | 3 |
| Inventaire du matériel critique : pompe, groupe, bâches, avec leur coût de remplacement (partie de P4 dont le module Risques a besoin) ; créer, corriger, retirer, aide, recherche, tests | Must | 0,25 | 0,5 | 0,75 |
| Vue consolidée « Toutes mes fermes » (US-101), entière | Must | 0,75 | 1 | 1,5 |
| Graphiques `StressTestChart` (risques) et `FarmsChart` (toutes les fermes) | Must | 0,25 | 0,5 | 0,75 |
| ENF-0 : migration du jalon, états et finition, contrôles de remise | Must | 0,25 | 0,5 | 0,75 |
| Entretien, rappels, coût des pannes, renouvellement (reste de P4) | Should | 0 | 0,25 | 0,5 |
| Transformation, fumé et braisé (P7) | Should | 0,5 | 0,75 | 1 |
| Traçabilité (P9) | Should | 0,25 | 0,5 | 0,75 |
| Rapport mensuel en PDF (P11) | Should | 0,5 | 0,75 | 1 |
| Agenda unique (P13) | Should | 0,75 | 1 | 1,25 |
| Objectifs par cycle (P14) | Should | 0,5 | 0,5 | 0,75 |

Ce qui la fait varier :
- les 41 règles, chacune testée (déclencheur et message) ;
- les impacts chiffrés en F, qui lisent presque toutes les projections ;
- l'agenda, alimenté par toutes les fonctions déjà livrées ;
- la vue consolidée, qui lit les données de tous les jalons précédents.

- **Fonctions :**
  - moteur de règles et fil des 3 cartes ;
  - bilan du dimanche ;
  - eau (relevé en 10 s, seuils, renouvellement) ;
  - santé : guide, dose de sel, journal ;
  - widget (I3) ;
  - bilan partageable (I9) ;
  - ration qui apprend (I10) ;
  - **module Risques (E13)** : carte par ferme, impact chiffré en F, signaux, parade, tests de résistance de la trésorerie ;
  - **vue consolidée (US-101)** : les huit colonnes de CA-101.1, un total par devise, et les cartes du conseiller triées sur toutes les fermes.
- **Pourquoi la vue consolidée arrive entière en M5.** Elle a besoin de données de M2 (biomasse, valeur sur pied), de M3 (ventes, créances, stock), de M4 (trésorerie) et de M5 (risques ouverts). La livrer colonne par colonne montrerait une fonction qui ne remplit pas CA-101.1, ce qu'ENF-0.1 interdit (§4.1).
- **Dépendance de Risques à P4.** La carte des risques chiffre la « panne de matériel » (CA-120.1). Il lui faut donc l'inventaire du matériel critique et son coût de remplacement. Cette partie de P4 passe en **Must** avec le module Risques, et elle est livrée comme une fonction finie : créer, corriger, retirer un équipement, avec son aide et sa recherche. Le reste de P4 (rappels d'entretien, coût des pannes) reste Should : s'il glisse, il glisse entier, le risque « panne » se chiffre sur le coût de remplacement seul, et la carte le dit.
- **Should :** score de la ferme ; reste de P4, P7, P9, P11, P13 et P14. Un Should qui manque de temps glisse en M7 par décision écrite au journal (§3), sans retarder la clôture de M5.
- **Porte de remise de M5 :**
  - `StressTestChart` et `FarmsChart` conformes à ENF-5.7, joués avec TalkBack sur l'appareil de référence ;
  - les 41 règles rejouées sur une copie des données d'Audrey, chaque carte relue à la main ;
  - liste noire de molécules testée contre tous les textes ;
  - un test de résistance (« aliment +20 % ») vérifié à la main sur la trésorerie d'Audrey ;
  - l'impact chiffré de la panne d'une pompe recalculé après l'ajout d'un équipement à l'inventaire ;
  - **vue consolidée** : les huit colonnes par ferme et en total (CA-101.1) ; deux fermes de devises différentes donnent deux totaux, jamais additionnés ni convertis (CA-101.2), prouvé par un test ; les cartes triées sur toutes les fermes, chacune nommant sa ferme (CA-101.3).
- **Clôture de M5** (usage réel) : aucun faux positif sur une semaine de données réelles d'Audrey (CA-70.5).

### M6 — Multi-appareils et web (Should)

**Estimation : 5,25 / 6,75 / 9,75 semaines.**

| Poste | Basse | Probable | Haute |
|---|---|---|---|
| Base (estimation précédente) | 4 | 5 | 7 |
| `party` au compte, curseur de réception « par ferme, plus le compte » (ADR-009, ADR-015 §1) | 0,25 | 0,5 | 0,75 |
| Tâches par personne (P2) | 0,5 | 0,5 | 0,75 |
| Rôle observateur (P12) | 0,25 | 0,25 | 0,5 |
| ENF-0 : migration du jalon, états et finition, contrôles de remise | 0,25 | 0,5 | 0,75 |

Ce qui la fait varier :
- le serveur : Supabase est choisi (ADR-009 §2 bis), mais son partage avec le serveur Ktor reste à trancher et ses limites gratuites à revérifier ;
- la cible web : elle est compilée à chaque CI depuis le spike, mais ses tests sont désactivés et elle n'a pas encore de base de données (`spike-m1-rapport.md`).

- **Fonctions :**
  - serveur : Supabase (ADR-009 §2 bis), et du code côté serveur là où il ne suffit pas ;
  - **synchronisation** (ADR-009), avec `party` servi seulement à travers une ferme où l'on a un rôle ;
  - séries de reçus attribuées par le serveur (ADR-010 §4) ;
  - rôles vérifiés côté serveur, dont l'**observateur** (P12) ;
  - tâches du jour attribuées à une personne (P2) ;
  - mode nourrisseur sans aucun montant ;
  - comptage anti-vol ;
  - cible **web** (Wasm, `sqlite-web`) ;
  - vérification en ligne du QR des reçus.
- **Porte de M6 :**
  - synchronisation sans perte ni doublon (test d'idempotence) ;
  - isolation entre fermes prouvée côté serveur ;
  - la version de M5 d'Audrey, avec ses données, passe à la version synchronisée sans perte, et sa première synchronisation n'envoie chaque ligne qu'une fois ;
  - temps de premier affichage web mesuré.
  - le paquet web de production se construit : `./gradlew :webApp:wasmJsBrowserDistribution` échoue à la configuration depuis M2 (relevé au lot `core:charts`, le 2026-12-25), sur `Could not determine the dependencies of task ':webApp:kotlinWasmBinaryenSetup'. > Build was configured to prefer settings repositories over project repositories but repository 'Distributions at https://github.com/WebAssembly/binaryen/releases/download' was added by unknown code`. La CI ne compile que `compileKotlinWasmJs` et ne le voit pas.

### M7 — Pré-lancement (Should)

**Estimation : 4 / 5 / 6,75 semaines.**

| Poste | Basse | Probable | Haute |
|---|---|---|---|
| Base (estimation précédente) | 3,5 | 4 | 5 |
| Licence et plusieurs fermes : essai lié à l'installation ou au compte, palier qui limite le nombre de fermes (ADR-015 §1) | 0,25 | 0,5 | 1 |
| ENF-0 : migration du jalon, états et finition, contrôles de remise | 0,25 | 0,5 | 0,75 |

Ce qui la fait varier : les publications (Play Store, MSI signé), dont les délais de validation ne dépendent pas de Dev.

- **Fonctions :**
  - paliers, **essai de 30 jours par code**, codes payés en mobile money (ADR-011), paywall ;
  - les deux questions de licence de l'ADR-015 §1, tranchées avant M7 ;
  - anglais, relu au même niveau que le français (ENF-0.2) ;
  - packs tilapia (P15, donné « M6-M7 » par le PRD : le pack est livré ici, M6 peut l'avancer), Côte d'Ivoire et Nigeria (Should) ;
  - dossier de crédit en PDF ;
  - journal du système minimal de trésorerie (SMT) ;
  - empoissonnements décalés ;
  - Sentry UE avec consentement ;
  - page de confidentialité.
- **Onboarding de découverte, en dernier**, une fois toutes les fonctions établies (demande du 2026-12-10).
- **Publication :** fiche Play Store, MSI Windows signé.
- **Porte de remise de M7 :**
  - **audit qualité final** : la barre de qualité complète ;
  - parcours nouvel utilisateur jusqu'à l'abonnement.
- **Clôture de M7** (usage réel, après publication) :
  - Q8 (≥ 99,5 % de sessions sans plantage) suivi dans Sentry ;
  - expérience de validation commerciale (O6).

**Hors de cette version :** P8, l'écloserie, à confirmer avec Audrey.

## 3. Ce qui fait glisser un jalon

- **Un Must manquant :** le jalon n'est pas clos.
- **Un Should :** il glisse d'un jalon, par décision écrite dans le journal.
- **Une porte de remise non tenue :** la version n'est pas remise, le jalon reste ouvert. On ne baisse pas une cible sans l'accord du fondateur (`qualite.md`).
- **Une clôture non tenue :** le défaut se corrige par une version corrective, qui passe la porte allégée d'ENF-0 (migration et copie d'avant migration, build signé, test de chaîne, CI verte, aucune fonction nouvelle visible). Le jalon reste ouvert jusqu'à la clôture ; le suivant continue.
- **Une fonction pas finie** (ENF-0.1) : elle ne paraît pas dans la version remise. Elle glisse entière, jamais à moitié montrée.

## 4. Calendrier

### 4.1 Ce que l'ordre B a déplacé

L'ordre B, retenu le 2026-12-15, garde en M2 ce dont Audrey a besoin chaque jour pour ses 300 poissons :
- ses bacs et la reprise en cours de cycle ;
- le mode « À satiété » toutes les 4 h de 7 h à 19 h, avec « Nourri » depuis la notification ;
- les morts et les pesées ;
- sa sauvegarde, en fichier et automatique ;
- le modèle multi-fermes et son isolation.

**Ce qui a glissé :**

| # | Fonction | De → vers | Gain sur M2 | Pourquoi l'usage d'Audrey ne casse pas |
|---|---|---|---|---|
| 1 | Vue consolidée (US-101) | M2 → M5, entière | 1 sem. | En M2, la vue n'aurait que deux colonnes sur huit. ENF-0 interdit de la livrer colonne par colonne (CA-101.1 non rempli) : elle arrive entière quand les risques existent |
| 2 | Verrouillage de l'app (P10) | M2 → M3 | 0,5 sem. | Les montants sensibles (ventes, caisses, créances) arrivent en M3. En M2, seule la valeur sur pied est un montant |
| 3 | Création d'une autre ferme, sélecteur, bascule (partie écran d'US-100) | M2 → M3 | 0,5 sem. | Le modèle, l'isolation et la sauvegarde multi-fermes restent en M1 et M2 ; seul l'écran attend. **À confirmer avant M1 :** le recueil (`recueil-audrey.md`, question 0) demande depuis le 2026-12-15 combien de fermes Audrey tient ; réponse attendue. Si elle en tient deux, ce point reste en M2, et elle n'aura de vue d'ensemble qu'en M5 (vers septembre 2027) |
| 4 | Raccourcis (I2) | M2 → M3 | 0,25 sem. | La notification (I1) porte déjà l'action « Nourri » |

Les fonctions de M2 passent ainsi de 7,25 à **5 semaines probables**, puis à 5,75 avec les graphiques (2026-12-15). ENF-0 en rajoute 1 (§4.2) : **M2 fait 6,75 semaines probables.** Il ne peut être plus court qu'en retirant une fonction entière ; le seul candidat restant est l'écran du mode calculé (environ 0,5 semaine), que je ne recommande pas : c'est le seul mode que le PRD décrit pour les autres éleveuses.

**Le jalon M4b « Comptabilité et import »** suit M4, qui complète le quotidien d'Audrey. Le dossier comptable (US-43, CA-43.2) contient « le stock d'aliment au début et à la fin de la période ». Le stock existe depuis M3 (avancé de M4 par le fondateur le 2026-12-29). Le dossier dépend aussi de P1 (M3) et de P3. M4b le livre d'un seul tenant, avec tout ce qui lit ou produit des fichiers comptables. Sans M4b, M3 durerait 9 semaines probables.

Le **spike PDF reste en ouverture de M3** (R-2) : la bibliothèque qui écrit les reçus de M3 doit aussi savoir écrire la pièce jointe de CA-111.1, livrée en M4b. On ne la choisit qu'une fois.

### 4.2 Ce que coûte ENF-0

**Oui, ENF-0 change l'estimation : environ 5 semaines probables (2,75 à 7,75).** Une partie de ce qu'il exige était déjà dans la porte commune (aide, recherche, retours, cibles de qualité). Le reste est nouveau :

| Poste | Jalon | Basse | Probable | Haute |
|---|---|---|---|---|
| Première remise : build `release` signé et minifié, contrôlé en CI, parcours complet passé sur ce build ; schéma publié figé ; refus propre d'une base plus récente | M2 | 0,25 | 0,5 | 0,75 |
| Tous les états et finition finale des écrans de M2 | M2 | 0,25 | 0,5 | 0,75 |
| Première mise à jour : test de migration depuis chaque schéma publié en CI, copie d'avant migration, procédure de retour arrière écrite et jouée | M3 | 0,5 | 0,75 | 1,25 |
| Export chiffré de la copie d'avant migration (ADR-015 §5) : il réutilise le chiffrement de la sauvegarde (ADR-014), mais c'est une fonction visible, donc finie (écran, aide, recherche, tests) | M3 | 0,25 | 0,25 | 0,5 |
| Chaque remise suivante : migration du jalon et son test depuis tous les schémas déjà publiés, états et finition des écrans du jalon, budgets mesurés sur l'appareil de référence, notes de version, retour arrière rejoué | M3, M4, M4b, M5, M6, M7 (6 fois) | 1,5 | 3 | 4,5 |
| **Total** | | **2,75** | **5** | **7,75** |

- **Les tests de migration grossissent à chaque version.** À M7, ils partent d'au moins six schémas publiés (M2, M3, M4, M4b, M5, M6), plus ceux des correctifs remis entre deux jalons. Je n'ai pas chiffré la croissance à part : l'outil de Room rejoue la même chaîne de migrations depuis chaque point de départ, et le coût est surtout d'écrire chaque migration une fois.
- **Un correctif remis entre deux jalons** publie lui aussi un schéma, s'il en change. Chaque correctif de ce genre ajoute un point de départ aux tests. Les correctifs ne sont pas chiffrés.
- **Je n'ai rien déduit de l'audit qualité de M7.** La finition étant faite au fil des jalons, l'audit devrait trouver moins, mais il reste dû entier.
- **ENF-0 retarde l'arrivée d'Audrey d'une semaine** (fin de M2 le 2027-03-01 au lieu du 2027-02-22).

### 4.3 Dates

**Départ :** M1 commence le **jeudi 2026-12-24**, au plus tôt.

**Jours fériés de fin d'année :**
- vendredi 2026-12-25 ;
- vendredi 2027-01-01.

Avec les jours qui les entourent, je compte **une demi-semaine perdue**, ajoutée à M1. Le calendrier fait donc 51 semaines probables, avant les attentes du §4.5.

Ce sont des dates de **porte de remise**. Les dates sont calculées sur le cumul des semaines depuis le 2026-12-24, puis arrondies au jour. Elles supposent que chaque jalon commence le lendemain de la fin du précédent, **sans les attentes du §4.5**. Les colonnes « basse » et « haute » enchaînent des jalons tous bas ou tous hauts.

| Jalon | Probable (sem.) | Début | Fin probable | Fin basse | Fin haute |
|---|---|---|---|---|---|
| M1 | 3,25 + 0,5 de fêtes | 2026-12-24 | 2027-01-18 | 2027-01-13 | 2027-01-27 |
| M2 | 6 | 2027-01-19 | **2027-03-01** | 2027-02-15 | 2027-03-27 |
| M3 | 8 | 2027-03-02 | 2027-04-26 | 2027-03-31 | 2027-06-18 |
| M4 | 5,5 | 2027-04-27 | **2027-06-04** | 2027-04-30 | 2027-08-09 |
| M4b | 5,25 | 2027-06-05 | 2027-07-11 | 2027-05-24 | 2027-10-06 |
| M5 | 10,75 | 2027-07-12 | 2027-09-24 | 2027-07-17 | 2028-01-21 |
| M6 | 6,75 | 2027-09-25 | 2027-11-10 | 2027-08-23 | 2028-03-29 |
| M7 | 5 | 2027-11-11 | **2027-12-15** | 2027-09-20 | 2028-05-15 |
| **Total** | **50,5** | | | 38,25 sem. | 72,25 sem. |

**Graphiques ajoutés le 2026-12-15** (+1 / +1,75 / +2,75 semaines : M2, M4, M5) : nouveau total **39,25 / 52,25 / 75 semaines**. Les dates du tableau ci-dessus ne les comptent pas encore. En probable, elles reculent d'environ 5 jours à partir de M2 (remise de M2 vers le 2027-03-06), de 9 jours à partir de M4 (2027-06-13), et de 12 jours à partir de M5 (fin de M7 vers le 2027-12-27). Le tableau entier sera recalculé au recalibrage de la fin de M1 (§6), qui part aussi du vrai départ de M1 (2026-12-15, et non 2026-12-24).

**Jours fériés du Cameroun pendant les jalons.** Ils comptent pour les portes faites avec Audrey (reprise chronométrée, partage WhatsApp, semaine de données réelles). La liste est **à confirmer par le fondateur**, et les fêtes musulmanes dépendent de l'observation de la lune :
- 11 février (Fête de la jeunesse) : pendant M2 ;
- vers le 10 mars (Aïd el-Fitr) et 26 mars (Vendredi saint) : M3 ;
- 1er mai, 6 mai (Ascension), vers le 17 mai (Aïd el-Kébir), 20 mai (Fête nationale) : M4 ;
- 15 août : M5.

### 4.4 Comparaison avec les calendriers précédents

| | Brief | Estimation précédente de Dev | Réestimation (PR #8) | Avec ENF-0 |
|---|---|---|---|---|
| Périmètre | PRD avant le 2026-12-10 | PRD et demandes du 2026-12-10 | Tout, y compris le 2026-12-15 | Même périmètre, au niveau production |
| M1 à M7 | 12,5 sem. | environ 26 sem. | 35,5 à 64,25 sem., environ 45,25 | 39,25 à 75 sem., environ 52,25 (graphiques compris), plus 0,5 de fêtes et les attentes du §4.5 |
| Audrey utilise l'app (fin de M2, fêtes comprises) | environ 3,5 sem. | environ 7 sem. | 7,25 à 12 sem., environ 8,75 | 7,75 à 13,5 sem., environ 9,75 |

Les ajouts du 2026-12-15 pèsent environ **19,75 semaines probables** (l'inventaire du matériel passe de 0,25 à 0,5), moins le quart de semaine du spike déjà fait ; ENF-0 en ajoute 5 :

| Jalon | Ajouts du 2026-12-15 (sem. probables) | ENF-0 (sem. probables) |
|---|---|---|
| M1 | 0,5 | 0 |
| M2 | 1,25 | 1 |
| M3 | 2,25 | 1,5 |
| M4 | 2 | 0,5 |
| M4b | 4,75 | 0,5 |
| M5 | 7,25 | 0,5 |
| M6 | 1,25 | 0,5 |
| M7 | 0,5 | 0,5 |

La colonne des ajouts compte, dans chaque jalon, ce qui n'était pas dans l'estimation précédente, y compris ce qui y est arrivé par glissement (I2 compte avec la base, puisqu'il y était déjà).

Si le total paraît trop long, il ne faut pas retirer de fonctions validées. Les leviers sont, dans l'ordre :
1. les **Should de M5** (3,75 semaines probables), qui glissent en M7 ou après le lancement. L'inventaire du matériel, dont dépend le module Risques, n'en fait pas partie : il est Must (§2, M5) ;
2. **M6** (Should en entier), qui peut suivre le lancement ;
3. une seconde personne en M6, pour le serveur.

ENF-0 n'est pas un levier : c'est une décision du fondateur.

### 4.5 Attentes qui s'ajoutent aux dates

Le §4.3 enchaîne les portes de remise sans délai. Deux sortes d'attentes s'y ajoutent, que le code ne raccourcit pas.

**Attentes de clôture.** Elles courent après la remise, au rythme de la ferme. Le jalon suivant avance pendant ce temps (§3) :

| Attente | Jalon | Durée (sem.) |
|---|---|---|
| Rendez-vous de remise avec Audrey : reprise de son vrai cycle | M2 | 0,5 |
| Partage WhatsApp d'un vrai reçu | M3 | 0,25 |
| Deux semaines de consommation réelle d'aliment (CA-61.4) | M4 | 2 |
| Retour du comptable sur le dossier d'un mois réel | M4b | 1 |
| Une semaine de données réelles sans faux positif (CA-70.5) | M5 | 1 |

**Attentes avant la remise.** La revue de la dernière PR de chaque jalon, environ une demi-semaine par jalon : **4 semaines** sur huit jalons. Les congés de Dev ne sont pas chiffrés.

Ces attentes totalisent **8,75 semaines**.

**Si rien n'est mené en parallèle**, elles s'ajoutent entièrement : M7 finirait vers **mi-février 2028** au lieu du 2027-12-15.

**En parallèle**, ce qui reste sur le chemin de Dev se décompose ainsi :

| Ce qui reste | Pourquoi | Durée (sem.) |
|---|---|---|
| Attentes de clôture | Le jalon suivant avance pendant qu'Audrey utilise la version | 0 |
| Attente de la revue | Dev commence le jalon suivant sur une branche pendant la relecture | 0 |
| Corrections demandées par la Revue, et la reprise du jalon interrompu | Environ un quart de semaine par jalon, sur huit jalons | 2 |
| Versions correctives issues des clôtures | Une ou deux sur le projet, d'après le nombre de mesures d'usage ; non mesuré | 0 à 1 |
| **Total** | | **2 à 3** |

M7 finirait alors **vers fin décembre 2027 ou tout début janvier 2028** (2027-12-29 à 2028-01-05).

Je recommande le parallèle. Le fondateur doit savoir qu'il laisse deux jalons ouverts en même temps : celui qui attend sa clôture, et celui qui avance. Une version n'est remise à Audrey qu'une fois sa porte de remise passée ; le jalon suivant avance sur une branche à part, pas sur son téléphone.

## 5. Risques et points non vérifiés

| # | Risque | Effet | Ce qui le réduit |
|---|---|---|---|
| R-1 | **La vitesse n'est pas mesurée.** Le spike a compilé le socle, rien de plus | Toutes les dates bougent ; la probable est plutôt une borne basse (encadré de tête) | Porte de M1 : vitesse consignée, §4 recalculé (§6) |
| R-2 | **Spike PDF de M3** : aucune piste mesurée (API de texte de `PdfRenderer` ou d'`androidx.pdf`, PdfBox-Android, lecteur minimal). Il faut aussi écrire une pièce jointe PDF (CA-111.1) | Reçus PDF (M3), puis réimport, dossier comptable et relevés MoMo (M4b). Une bibliothèque lourde menace le budget de 15 Mo par ABI (Q6) | Spike en ouverture de M3, avant tout écran |
| R-3 | **Relevés MoMo et Orange Money réels** : aucun exemplaire en main | CA-111.2 reste en HYPOTHÈSE et n'est pas proposé à l'utilisatrice (ADR-015 §2) | Relevés anonymisés demandés à Audrey dans le recueil (question 17, 2026-12-15) ; relancer en M2 si aucun n'est arrivé |
| R-4 | **Sauvegarde automatique sur appareil** : restauration réelle sur un autre téléphone, APK installé hors du Play Store, `onFullBackup` et `onQuotaExceeded`, base ouverte en WAL, taille au bout d'un an face au quota de 25 Mo. Robolectric n'exerce rien de tout cela | US-44 ne passe pas la porte de M2 ; M2 s'allonge (haute à 1,5 sem. pour ce poste) | Essai sur deux appareils dès le début de M2, pas à la porte |
| R-5 | **Clé de signature et identifiant de l'APK d'Audrey.** La restauration exige la même clé d'un APK à l'autre, et ENF-0.4 exige la clé et l'identifiant définitifs dès le premier APK remis. L'identifiant `tech.foyang.pisca` est confirmé (fondateur, 2026-12-15), et l'environnement `release` n'existe pas (`ci.md` §4). Le contrôle qui refuse une signature de débogage sur une étiquette de version vaut aussi pour le paquet Windows | Sans eux, la porte de M2 ne passe pas. Un changement après M2 fait perdre la sauvegarde automatique d'Audrey | Identifiant confirmé, clé Android et signature Windows réglées **avant** la construction du premier APK remis (porte de M2) |
| R-6 | **Carte A11 en M2, moteur de règles en M5** | Un premier fil de cartes est écrit en M2, puis repris | Écrire en M2 l'interface de carte du conseiller ; le moteur s'y branche en M5 |
| R-7 | **Plan SYSCOHADA** (`accounting.chartMapping`) en HYPOTHÈSE jusqu'à la relecture d'un comptable (R10) | Le dossier comptable sort sans correspondance validée | Trouver le comptable avant M4b |
| R-8 | **Disponibilité d'Audrey** pour les rendez-vous de porte : reprise chronométrée (M2), partage WhatsApp (M3) | Une porte reste ouverte sans que le code soit en cause | Fixer ces rendez-vous au début de chaque jalon, hors jours fériés (§4.3) |
| R-9 | **Délai de revue** entre la fin d'un jalon et sa fusion | Chiffré au §4.5, absent des dates du §4.3 | Revue au fil du jalon, par PR courtes |
| R-10 | **Garde `farmId` lexicale** : `WHERE farmId = :farmId OR …` la trompe (ADR-015 §1) | Une fuite entre fermes passerait la garde Konsist | Test de comportement exigé à chaque porte (§1, point 3) |
| R-11 | **Offre gratuite de Supabase** (ADR-009 §2 bis) : taille limitée, pause après inactivité, conditions qui peuvent changer | M6 haute à 9,75 sem. | Limites et prix revérifiés à la fin de M5 ; un autre hébergeur PostgreSQL en repli |
| R-12 | **Cible web** : compilée à chaque CI, mais tests désactivés et sans base de données jusqu'en M6 (`spike-m1-rapport.md`) | Les écarts de comportement web apparaissent tous en M6 | Lancer l'app web une fois par jalon, sans attendre M6 |
| R-13 | **Questions de licence** de l'ADR-015 §1 (essai par ferme, nombre de fermes hors ligne) | M7 ne peut pas fixer ses paliers | Trancher avant M7 |
| R-14 | **Temps d'usage imposés par les portes** : deux semaines de consommation réelle (M4), une semaine de données réelles (M5), retour d'un comptable (M4b). Ces durées courent au rythme de la ferme, pas du code | Jusqu'à 8,75 semaines de plus si rien n'est mené en parallèle (§4.5) | Séparer porte de remise et clôture : la collecte commence à la remise, et le jalon suivant démarre pendant l'attente (§4.5) |
| R-15 | **Une seule personne développe, sans relais.** Une maladie, un empêchement ou une indisponibilité prolongée arrête tout le projet. Aucune autre personne ne connaît le code | Le calendrier glisse de toute la durée de l'arrêt ; Audrey reste sans correctif si un défaut bloque son usage | Code et décisions entièrement documentés (journaux, ADR) pour qu'un relais puisse reprendre ; garder une version stable installable chez Audrey et le fichier de sauvegarde comme filet ; décider tôt d'une seconde personne si M1 dérape (§4.4, levier 3) |
| R-16 | **Retour arrière sur Android.** Le système refuse d'installer un `versionCode` inférieur sans désinstaller, et la désinstallation efface le stockage interne, copie d'avant migration comprise (confirmé par la Revue dans la documentation Android). La sauvegarde automatique ne garde que la plus récente, celle de la nouvelle version, et `restoreAnyVersion` vaut `false` | Un retour arrière mal préparé perd les données d'Audrey, l'inverse de ce qu'ENF-0 demande | Procédure de l'**ADR-015 §5** : d'abord un correctif à numéro supérieur ; sinon, avant de désinstaller, export de la copie d'avant migration par le sélecteur de documents, chiffrée par un code saisi à ce moment-là, puis ancienne version et restauration. L'ancienne version refuse une base plus récente avant que Room l'ouvre (porte de M2). L'export chiffré coûte 0,25 / 0,25 / 0,5 semaine en M3 (§4.2). Procédure jouée à chaque porte de remise, à partir de M3 |

**Non vérifié dans cette réestimation :**
- **Chaque chiffre est une estimation, pas une mesure.** Les postes ajoutés, ENF-0 compris, ont été chiffrés par comparaison avec la base, sans découpage en tâches.
- Le nombre de fermes d'Audrey n'est pas connu (glissement n° 3 du §4.1). La question est à lui poser avant le début de M1.
- Le retour arrière complet de l'ADR-015 §5 (R-16) n'a été joué sur aucun appareil. La Revue a confirmé le comportement d'Android dans sa documentation ; il reste à l'éprouver à la porte de remise de M3.
- La liste des jours fériés du Cameroun n'a pas été vérifiée auprès d'une source officielle, et les dates des fêtes musulmanes sont approximatives.
- Les attentes du §4.5 sont des ordres de grandeur, et le nombre de versions correctives n'est pas mesuré. Les congés de Dev ne sont pas comptés.

## 6. Recalibrage à la fin de M1

La porte de M1 consigne la vitesse réelle : semaines passées, rapportées à l'estimation probable de M1 (3,25 semaines).

- **Écart de moins de 20 %** : le calendrier du §4.3 tient.
- **Écart de plus de 20 %** : toutes les durées restantes sont multipliées par ce rapport. Le §4.3 est réécrit et soumis au fondateur avant le début de M2.

C'est aussi à ce moment que le fondateur confirme les glissements du §4.1. Le nombre de fermes d'Audrey, lui, est connu avant M1.

## Annexe — L'ordre A, pour la trace

L'ordre A était l'ordre décidé avant le 2026-12-15. Le fondateur a retenu l'ordre B ce jour-là. Seul ce qui distingue A est gardé ici ; les chiffres sont ceux d'avant ENF-0.

**Ce que A faisait autrement :**
- **M2** portait aussi la partie écran de plusieurs fermes (US-100), la vue consolidée entière (US-101), le verrouillage (P10) et les raccourcis (I2) : **5,75 / 7,25 / 10,25 semaines**. Sa porte ajoutait la bascule de ferme, le total par devise et le verrouillage.
- **M3** portait aussi les pièces justificatives (P3), l'import CSV (US-110), le réimport des PDF (CA-111.1) et le dossier comptable (US-43) : **7 / 9 / 13 semaines**, sans P10, US-100 ni I2.
- **M4** portait aussi les relevés MoMo (CA-111.2) et la reprise du dossier comptable : **4,75 / 6 / 8,75 semaines**.
- **Pas de M4b.** M5 : 6,75 / 9 / 12,5. M1, M6 et M7 étaient les mêmes.
- **Total : 35,5 / 45,25 / 64 semaines.** Audrey recevait l'app vers le 2027-03-10 ; M4 finissait vers le 2027-06-23 ; M7 vers le 2027-11-08.

**Ce qu'ENF-0 aurait changé dans A.** Le dossier comptable sortait en M3 sans le stock d'aliment, prévu alors en M4, et devait être repris en M4. ENF-0.1 interdit de remettre une fonction qui ne remplit pas tous ses critères (CA-43.2) : dans A, US-43 aurait dû attendre M4 en entier. La vue consolidée en M2 n'aurait montré que deux colonnes sur huit, ce qu'ENF-0.1 interdit aussi.
