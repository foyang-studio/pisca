# Analyse du concept — Pisca

Méthode FOYANG (skill `foyang-android`, étape 1), adaptée à Kotlin Multiplatform : Android et Desktop JVM dès M1, Web en M6.
Sources : `docs/00-origine/` (dossier, conception 05, recherches A à D, prototype). Les renvois du type « A §0.3 » désignent ces recherches.

---

## 1. Les mécanismes, sans vocabulaire métier

L'énoncé « gérer un élevage piscicole » recouvre ces mécanismes :

1. Un **stock vivant** qui grossit chaque jour, diminue avec les morts et les ventes, et **qu'on ne peut pas compter** sans le sortir de l'eau.
2. Un **intrant consommé chaque jour**, l'aliment, dont la dose dépend du poids, de la température et de l'appétit, et qui pèse 69 à 85 % du coût (C §0, B §0).
3. Un **cycle long** (5 à 7 mois) où l'argent sort chaque jour et ne rentre qu'à la fin (410 000 F de sorties avant la première vente pour 300 poissons, C §1.6).
4. Une **vente fractionnée, souvent à crédit**, à des acheteurs connus par leur nom, payée en espèces ou par mobile money.
5. Un **risque sanitaire** qui peut détruire le stock en quelques jours (pH extrêmes, Aeromonas : jusqu'à 100 % de mortalité, A §3-4).

## 2. Le métier qui combine déjà ces mécanismes

Ce n'est pas de la comptabilité : c'est de la **gestion de production à stock vivant estimé**, le métier d'un chef d'atelier d'engraissement. Il pilote un stock qu'il ne voit pas, à partir de modèles (une courbe de croissance, une table de ration) **recalés par des mesures partielles** (des pesées d'échantillons, des comptages). Il finance ensuite ce stock jusqu'à la récolte.

Ce déplacement change le produit. L'objet central n'est ni la facture ni la dépense : c'est un **jumeau numérique du bac**, qui dit combien de poissons il contient, ce qu'ils pèsent et ce qu'ils valent, **avec une marge d'incertitude**. Le jumeau est ce qui manque aujourd'hui. Tout le reste en découle : ration, achats, prix plancher, détection du vol, trésorerie.

Et ce métier est **le même pour la volaille et le porc** (lots, aliment, mortalité, ventes, coûts). C'est pour cela que le moteur est un actif réutilisable (dossier §15).

## 3. Positionnement en une phrase

> **Pisca est le jumeau financier du bac : il dit chaque jour à l'éleveur combien nourrir, combien il a, combien ça lui coûte et qui lui doit, en francs CFA.**

Le test de cette phrase : une fonction qui ne nourrit pas le jumeau, ou qui ne se traduit pas en francs, n'entre pas dans le socle d'Audrey (M1-M5). Exemples de « non » qu'elle permet de dire :
- le carnet de contacts générique ;
- la comptabilité en partie double ;
- le fil d'actualités piscicoles ;
- la marketplace.

## 4. Personas

| | **Audrey, la gérante** — persona directeur | Le nourrisseur | Le fondateur, ou un comptable | Plus tard : le technicien d'un programme |
|---|---|---|---|---|
| Rôle | Décide, achète, vend, encaisse | Nourrit, change l'eau, signale les morts | Suit, analyse, prépare les dossiers | Suit 20 à 500 fermes |
| Terminal | Android milieu de gamme ; modèle, version et stockage **à relever** (`recueil-audrey.md`, question 20) | Android d'entrée de gamme, parfois partagé | PC Windows, navigateur | Navigateur |
| Connexion | Intermittente à la ferme (HYPOTHÈSE, question 21) | Souvent nulle | Bonne | Bonne |
| Geste quotidien | Au moins 2 repas (8 h et 17-18 h, A §0.5), regard sur l'eau, une vente quand un client appelle, un achat d'aliment toutes les 1 à 2 semaines | Repas aux heures fixes | Hebdomadaire ou mensuel | Mensuel |
| Ce que le problème lui coûte | Pour 300 poissons, l'écart entre cycle mal conduit et cycle bien conduit vaut **environ 100 000 F par cycle** (C §1.3-1.4). Elle ne le mesure pas : **elle le paie.** | Des reproches ; il ne sait pas quoi faire | Des décisions prises à l'aveugle (agrandir ? emprunter ?) | Des fermes qui abandonnent sans qu'il le voie venir |
| Ce qu'il faut lui cacher | — | Les montants (mode nourrisseur, M6) | — | Les données nominatives des clients |

**Audrey arbitre toutes les priorités du socle de production (M1-M5).** Les autres personas valident que le modèle reste général : rôles et synchronisation en M6, licences de programme ensuite.

## 5. Douleurs → fonctions → jalons

| Douleur réelle (source) | Traduction produit | Jalon |
|---|---|---|
| « Combien je donne ? » Au jugé, souvent trop ; l'aliment fait 69-85 % du coût (C §0) | `RationEngine` : ration par repas en kg **et en boîtes** ; « Nourri » en un geste ; appétit en 3 boutons | M2 |
| « Combien j'en ai ? » Inconnu ; le vol est cité par 60 % des éleveurs du Centre (A §6) | Jumeau du bac : effectif et poids **avec fourchette** (`StockEstimator`, `GrowthModel`) ; plus tard, comptage et écart chiffré en F | M2 (jumeau), M6 (anti-vol) |
| « J'ai commencé sans rien noter » | **Reprise en cours de cycle** : l'app reconstitue le lot et ses coûts à partir de quelques totaux | M2 |
| « Je tombe en rupture et j'achète au prix fort » ; livraisons retardées jusqu'à un mois (B §6) | Jours d'autonomie par granulé, plan d'achat jusqu'à la récolte, date limite de commande (`FeedForecaster`) | M4 |
| « Est-ce que je gagne ? » Su à la fin du cycle seulement (B §6) | Coût de revient au kg **en direct**, marge prévue du lot, simulateur (`CostEngine`, `Simulator`) | M4 |
| Crédit oral, 40 % d'impayés (B §6) | Reçus numérotés, carnet de crédit, relances WhatsApp préremplies, plafond conseillé | M3 |
| Prix bradé sous le coût | Prix plancher et conversion pièce → kg à la vente (R12-R14) | M3 |
| Manque d'argent aux mois 4 à 6 (C §1.6) | Trésorerie à 12 mois, mois le plus tendu, lien avec le plan d'achat (R1-R3, R7) | M4 |
| Mortalité, panique, produits interdits (A §4) | Mort en un geste chiffré en F ; alertes de mortalité ; guide signes → gestes ; dose de sel calculée pour le bac ; renvoi vers un vétérinaire | M2 (morts), M5 (guide) |
| Eau : pH extrêmes, mortalités totales (A §3) | Relevé en 10 secondes par pictogrammes, seuils FAO, rappel de renouvellement | M5 |
| Perte des données d'une app qui ferme (Kippa, B §2) | Hors ligne, sauvegarde en un fichier, export CSV, restauration testée | M2 |
| Saisie abandonnée au bout de 3 semaines (dossier §12) | Un geste par action ; tâches à l'heure ; 3 cartes au plus ; bilan du dimanche | M2 → M5 |

Aucune douleur n'est sans traduction. Fonctions présentes dans la carte de 05 sans douleur directe : la polyculture et les sondes. Elles restent en V2, et ce n'est pas un hasard.

## 6. Différenciateurs défendables (jamais coupés lors d'un arbitrage de délai)

1. **Le jumeau du bac avec fourchette honnête.**
   - Révèle : l'effectif et la valeur sur pied.
   - Ne s'improvise pas : il faut les modèles du pack espèce et l'historique des pesées.
   - Résiste à la copie : il faut une modélisation zootechnique sourcée.
2. **Le prix de chaque geste.**
   - Un mort à « −1 450 F », un repas en trop chiffré, une remise chiffrée.
   - Révèle une fuite que l'éleveur ne mesure pas.
3. **La reprise en cours de cycle.**
   - Utile le premier jour, sans historique.
   - C'est ce qui permet qu'Audrey utilise l'app en M2.
4. **Le plan d'achat d'aliment relié à la trésorerie.**
   - Croise la courbe de croissance, le stock par granulé, le délai fournisseur et la caisse.
   - Aucun concurrent trouvé ne le fait (B §8).
5. **Le conseiller qui chiffre l'enjeu.**
   - Il dit « tu gaspilles environ 2 300 F par semaine », plutôt que « IC élevé ».
   - Il classe les cartes par francs × urgence.
6. **Les reçus WhatsApp numérotés sans trou**, avec le carnet de crédit et les relances préremplies.
7. **La santé sûre.** Doses de sel calculées pour ce bac ; molécules interdites refusées.

## 7. Non-objectifs

> **Élargi le 2026-12-28 (ADR-018)** : Pisca devient une app à plusieurs activités (poisson, poules, porcs, commerce de tout type). Les limites ci-dessous restent valables.

Pisca **n'est pas** :
- une comptabilité générale en partie double. Il produit des journaux de recettes et de dépenses et un état annuel qui **aident** à tenir la comptabilité OHADA exigée de tout contribuable IGS (`conformite-cameroun.md`), sans prétendre la constituer ;
- une plateforme de paiement. Il enregistre les paiements sans encaisser (pas d'API mobile money avant la V2) ;
- un dispositif de facturation « homologué DGI » ;
- un produit connecté (sondes, nourrisseurs automatiques) ;
- une marketplace d'intrants ou de poisson ;
- un outil de diagnostic vétérinaire. Il ne propose que des gestes sûrs et sourcés, et renvoie vers un vétérinaire.

## 8. Le marché traduit en exigences techniques

| Réalité | Exigence opposable |
|---|---|
| Réseau intermittent à la ferme | **Hors ligne d'abord** : aucune fonction de M1 à M5 ne requiert le réseau. La synchronisation (M6) est un ajout, jamais une condition |
| Android d'entrée et de milieu de gamme | Budget APK chiffré en phase 3 ; démarrage à froid ≤ 1,5 s ; `minSdk` 24 (ADR-001) |
| Stockage souvent saturé | Pas de média lourd embarqué ; sauvegarde compacte ; taille de la base surveillée |
| WhatsApp, canal de vente réel (80 %, C §3) | Partage natif en une intention : reçu en PDF et en image, relance en texte prérempli. **L'envoi est toujours fait par l'utilisatrice** |
| Le franc CFA n'a pas de décimale ; d'autres devises en ont | Montants en `Long` d'unités mineures, avec le code ISO 4217 et un arrondi par devise (pack pays) |
| Français d'abord, puis anglais (Nigeria) | Toutes les chaînes en ressources dès M1 ; anglais complet en M7 ; **la langue des reçus est un réglage distinct** de la langue de l'interface (une ferme francophone peut vendre à un hôtel anglophone) |
| Fiscalité et valeurs métier qui changent | Packs JSON versionnés et sourcés ; aucune constante métier dans le code ; les HYPOTHÈSES sont modifiables |
| Plusieurs appareils (gérante, nourrisseur, desktop) | Événements en ajout seul, UUIDv7, outbox dès M2, même avant le serveur |
| Lecture en plein soleil, mains mouillées | Grandes cibles (≥ 48 dp, 56 dp pour « Nourri »), contrastes AA, chiffres en gros |
| Ambition régionale | Pays, devise et espèce en paramètres d'accueil. Pas d'exigence RTL : aucune langue RTL n'est visée, réévalué si le Maghreb entre dans le périmètre |

## 9. Critères de réussite (vérifiables, dans l'ordre où le produit doit les prouver)

1. **Reprise en ≤ 5 minutes** : depuis l'installation, Audrey voit l'effectif, la biomasse, la valeur et le coût du kg de son lot réel. Chronométré en M2.
2. **« Nourri » en ≤ 2 secondes** depuis l'ouverture de l'app : un tap sur la tâche à l'heure, sans aucun champ. Mesuré en M2.
3. **Une semaine de saisie complète** : chaque repas, chaque mort et chaque vente de la semaine 1 de M2 sont dans l'app, à comparer avec le cahier d'Audrey.
4. **Une vente avec reçu WhatsApp en ≤ 30 secondes**, 4 champs au plus. M3.
5. **Prévision d'aliment juste à ±15 %** sur 2 semaines face à la consommation réelle. M4. La valeur de 15 % est une HYPOTHÈSE à confirmer en phase 3.

**Signaux d'alerte** :
- plus de 2 jours sans « Nourri » saisi alors que le lot est actif ;
- des ventes notées dans le cahier mais pas dans l'app ;
- une carte du conseiller ignorée 3 fois de suite (elle est sans doute fausse ou inutile) ;
- un écart de plus de 20 % entre l'effectif estimé et un comptage ;
- Audrey qui demande « comment on fait pour… » sur un geste de base.
