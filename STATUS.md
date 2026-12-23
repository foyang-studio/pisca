# STATUS — Pisca
Mis à jour : 2026-12-09
Phase : 3 close — spike M1 fait, M1 en attente de la relecture du fondateur
Jalon courant : M0 — Phases 0-3 (versions, spec, design system, architecture) — 55% — échéance 2026-12-23
Santé : vert — phase 1 close le 2026-12-09, en avance ; les chiffres d'Audrey (au plus tard le 2026-12-16) ajusteront les valeurs par défaut
Type : App
Cibles vérifiées : Android ❌ · iOS hors périmètre · Web ❌ (à partir de M6) · Desktop ❌
Service (SaaS) : sans objet (serveur de synchronisation à partir de M6)
Qualité (dernier jalon) : — — écarts restants : aucun jalon clos

## Fait depuis la dernière mise à jour
- 2026-12-09 : dossier `docs/00-origine/` lu en entier (recherches A à D, conception, brief, prototype).
- 2026-12-09 : versions revérifiées à la source primaire (Maven Central, Google Maven, Gradle, GitHub, kotlinlang.org, developer.android.com) → `docs/adr/ADR-001-versions-et-socle.md`.
  - Socle : Kotlin 2.5.0, Compose Multiplatform 1.13.0, Gradle 9.8.1, Room 3.0.3, KSP 2.3.15, Koin 4.2.2, Navigation3 1.2.0.
  - **Écart corrigé par rapport à la recherche D** : AGP **9.4.1** au lieu de 9.5.3. La table officielle limite KGP 2.5.0 à AGP 9.4.1 au plus.
  - L'ADR est accepté sous réserve d'un spike de compilation le premier jour de M1, avec un ordre de repli défini.
- 2026-12-09 : plan des phases 1 à 3 écrit (`docs/00-plan-phases-1-3.md`) ; questionnaire pour Audrey prêt (`docs/01-spec/recueil-audrey.md`).
- 2026-12-09 : dépôt git local initialisé.
- 2026-12-09 : les 4 décisions du fondateur sont reportées ; ADR-002 (GitLab et CI) écrit.
- 2026-12-09 : phase 1 écrite dans `docs/01-spec/` : analyse du concept, PRD (récits et critères d'acceptation, cas limites, scénarios de retour), exigences non fonctionnelles, plan de mesure, **innovations au-delà du prototype** (navigation repensée, jumeau vivant, Nourri depuis la notification, widget, affiche WhatsApp, reçu à QR…), format des packs, pack silure sourcé, pack de règles (30 règles de C et 10 de A), catalogue des golden tests.
- 2026-12-09 : golden tests recalculés. Les comptes types de C §1.3-1.5 se retrouvent exactement, **à condition de recalculer l'IGS selon le barème à chaque scénario** (c'est donc un test d'intégration coût + fiscalité). Un écart reste ouvert : survie de 70 % → 2 380 F/kg recalculés contre 2 352 dans la source.
- 2026-12-09 : vérification fiscale dans les textes (officiels ou primaires, voir le grade de chaque source) → `docs/01-spec/conformite-cameroun.md`, puis pack pays `packs/country/CM.json`.
  - **Barème IGS de la DGI (brochure de mars 2025)**, loi n° 2024/020, fiscalité locale ; document de la DGI lu sur lefisk.cm, source de grade `primary` : 10 classes, **la classe 1 n'est pas exonérée** (20 000 F). Audrey paiera 30 000 à 40 000 F par an (moitié avec un CGA), et non « 0 à 40 000 ».
  - **Échéances** : déclaration au **15 mars** (pas au 15 avril) ; paiement **trimestriel obligatoire**.
  - **Comptabilité OHADA exigée de tout contribuable IGS** (fermeture et 1 M F d'amende sinon) : les journaux de Pisca prennent de la valeur, mais l'app ne prétendra pas constituer cette comptabilité.
  - Nouveau : retenue AIR de 2,2 % par certains clients ; amende de 50 000 F pour défaut de déclaration.
  - Mobile money : transfert entre abonnés à 0 F (taxes seules : 0,2 % + 4 F), retrait à 1 %.
  - Restent à confirmer : liste libératoire de l'art. C38, contenu du SMT, mention « TVA non applicable – IGS » (formule de l'app, pas légale).
- 2026-12-09 : golden tests G7 recalculés avec le barème de la DGI (brochure de mars 2025) (300 poissons, base : +8 374 F, 2 261 F/kg). Le modèle de coût est validé : avec l'IGS de la recherche C, il retrouve exactement ses six comptes types.
- 2026-12-09 : retour sur GitHub (ADR-003) : dépôt privé https://github.com/Foyang-Studio/pisca créé, `main` poussé ; historique réécrit au nom de Foyang Studio.
- **Phase 1 close.**
- 2026-12-09 : équipe à trois sessions en place (`docs/equipe.md`) et cockpit en panneau. Relecture de la phase 1 par la Revue : 1 bloquant (PRD en retard sur G7), 13 à corriger, 14 remarques → lot « corrections phase 1 » confié à Dev, après la PR de la phase 2.
- 2026-12-10 : lot 2 (corrections de la phase 1 : B1, C1-C13 sauf C9) relu `revue:ok` et fusionné dans `main` (PR #2).
- 2026-12-10 : demandes du fondateur inscrites au PRD (E0) : 5 palettes dont 1 dynamique (ajoutées à la PR #1), splash signé avec version et nom de la ferme, recherche unique, rubrique d'aide complète avec garde outillée, mouvement sur toute l'app (ENF-3.6), onboarding de découverte en M7.

- 2026-12-10 : **spike M1 réussi et fusionné** (PR #5) : socle de l'ADR-001 sans repli, Android, desktop et web compilés, CI Gradle verte, APK release de 5,93 Mo. Non vérifié : desktop et web jamais lancés, Room et FTS5 jamais exécutés sur Android.

## Prochaines étapes
- **Nuit du 2026-12-09 au 10, mandat du fondateur** : l'équipe avance seule jusqu'au spike de compilation M1 (phase 2 avec choix de direction par ADR, révisable ; corrections de la phase 1 ; phase 3 ; spike). Pas de code métier avant sa relecture.
- Reportées de la phase 1 : instruire l'écart de survie à 70 % (G7) ; intégrer les réponses d'Audrey aux valeurs par défaut.
- Phase 2 (avancée au 2026-12-10, fin au 2026-12-19) : identité, tokens, composants, 2-3 directions de navigation et de signature visuelle en maquettes HTML interactives, au-delà du prototype ; arbitrage du fondateur.
- Lot 1b, après la PR #1 : splash « waouh » et charte du mouvement (`.team/briefs/lot1b-splash-mouvement.md`).
- 2026-12-10 : PR #1 (phase 2 et 5 palettes), #3 (splash, mouvement, aide, typographie) et #4 (phase 3 et CI) relues `revue:ok` et fusionnées. **Phases 2 et 3 closes sur le papier** ; spike M1 en cours chez Dev (S1 : le build se configure avec les versions de l'ADR-001).
- Phase 3 (du 2026-12-19 au 2026-12-23) : modules, ADR, `qualite.md`, tests, CI, plan des jalons M1-M7.
- Poste : `platforms;android-37.0` déjà installé dans `D:\mobile\Android\Sdk` (vérifié le 2026-12-09, licences déjà acceptées).

## Blocages / décisions attendues du fondateur
- **Action** : transmettre `docs/01-spec/recueil-audrey.md` à Audrey (appel de 20 min ou réponses vocales WhatsApp) et rapporter ses réponses **avant le 2026-12-16**. Sans elles, les valeurs par défaut restent celles de la recherche (aliment à 1 300 F/kg, 26 °C, délai fournisseur de 2-3 jours).
- **Action, plus tard** : archiver ou supprimer la copie GitLab `foyangtech/android-projects/pisca` (elle n'est plus la référence).

## Décisions tranchées
- 2026-12-09 — Hébergement du code et CI : **GitHub privé `Foyang-Studio/pisca`** (renommé **`foyang-studio/pisca`**, public, constaté le 2026-12-15 ; GitHub redirige l'ancien nom) (le fondateur est revenu sur GitLab le jour même) ; GitHub Actions sur runners hébergés, plus le PC du fondateur pour les tests sur émulateur → ADR-003.
- 2026-12-09 — Auteur des commits : **Foyang Studio** (noreply GitHub) ; seul co-auteur autorisé : Cyrille Foyang ; historique réécrit en ce sens.
- 2026-12-09 — Plantages et analytics : **option (a)**. Aucun service tiers avant M7 ; journal de plantage local joint à la sauvegarde ; Sentry UE avec consentement au lancement public.
- 2026-12-09 — Essai gratuit : **30 jours du palier Ferme, activés par un code gratuit** (à intégrer au PRD).
- 2026-12-09 — Licence d'Audrey : **licence Ferme offerte sans limite de durée**, en échange de son accord pour publier un cas chiffré.
- 2026-12-10 — Couleurs : **5 palettes au choix, dont 1 dynamique** (Material You) ; les couleurs de domaine ne changent jamais.
- 2026-12-10 — Typographie premium : **3 à 4 accords de polices au choix** et taille du texte réglable (rubrique Apparence).
- 2026-12-10 — Écran d'ouverture : **concept A « Goutte »** (ADR-004 accepté).
- 2026-12-15 — **Plusieurs fermes, import CSV et PDF connus, dossier comptable, sauvegarde automatique Android (M2), module Risques (M5)** ; jalons de chaque fonction fixés par l'ordre B (`jalons.md`) → PRD E11 à E13, US-43, US-44, ADR-015 (PR #7).
- 2026-12-15 — **Propositions de complétude P1 à P15 validées** (`completude.md`, PRD E14).
- 2026-12-15 — **Identifiant d'application confirmé : `tech.foyang.pisca`** (définitif ; irréversible dès la première publication, ENF-0.4).
- 2026-12-15 — **Pisca est une application de production, pas un MVP** : chaque version remise à Audrey, dès M2, est complète pour ce qu'elle contient (ENF-0). Les jalons ajoutent des modules au même niveau.
- 2026-12-15 — **Calendrier : ordre B** (M2 plus court). Avec ENF-0 : 38,25 / 50,5 / 72,25 semaines ; Audrey reçoit sa première version de production vers le 2027-03-01 en probable ; remise de M7 vers le 2027-12-15, clôtures d'usage comprises entre fin décembre 2027 et mi-février 2028 → `jalons.md` (PR #8).
- 2026-12-10 — Dépôt **public** jusqu'à la fin du développement (confirmé par le fondateur), repassage en privé ensuite. `main` protégée : ni force-push ni suppression, historique linéaire, check « Packs et tokens » requis sur les PR ; admins non bloqués (fusion locale pour garder l'auteur Foyang Studio). Analyse des secrets et protection au push activées.
- 2026-12-10 — Alimentation : Audrey nourrit **à satiété toutes les 4 h de 7 h à 19 h** → mode « À satiété » (PRD US-20b) : l'app enregistre la quantité réellement donnée, et la ration calculée devient une référence. ADR-012 accepté (option 1) par délégation du fondateur.
- 2026-12-10 — Polices : **tous les accords embarqués**, aucun module téléchargé (hors ligne d'abord) ; budget d'environ 700 Ko après réduction ; au-delà de 1 Mo mesuré en M1, un accord est retiré (Net en premier). Décision de la Coordination, révisable.
- 2026-12-15 — **Graphiques** : module `core:charts` (seul propriétaire de Vico), 5 graphiques (`composants.md` §13), en M2, M4 et M5 ; +1 / +1,75 / +2,75 semaines, total 39,25 / 52,25 / 75. Décision du fondateur.
- 2026-12-15 — Polices : **instances statiques seules** (Android 7 compris, aucune graisse perdue), les 4 accords gardés, plafond porté à **1,1 Mo** (1 064 232 octets mesurés). Décision du fondateur ; remplace le seuil de 1 Mo du 2026-12-10.
- 2026-12-10 — Splash spectaculaire signé (éditeur, version, nom de la ferme) ; aide et recherche complètes ; animations partout ; **onboarding conçu en dernier** (M7).
- 2026-12-09 — Prototype : **source d'inspiration, pas plafond**. Pisca doit dépasser le prototype en design (navigation actuelle, Material 3 Expressive) et en fonctions → `docs/01-spec/innovations.md`.

## Métriques (si lancé)
- Non lancé.
