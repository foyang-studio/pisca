# Plan des phases 1 à 3 (conception avant code)

- **Période** : du 2026-12-10 au 2026-12-23 (jalon M0 de `STATUS.md`), à 15-25 h par semaine.
- **Sortie** : des documents relus et des questions `[DEC]` tranchées. M1 démarre ensuite, le 2026-12-24 au plus tôt, par le spike de compilation de l'ADR-001 §6.
- **Règle** : aucune ligne de code de production avant la fin de la phase 3. Les seules exceptions sont le spike et les fichiers JSON des packs, qui sont des données.

## Ce que la phase 0 a établi (2026-12-09)

- Le dossier d'origine a été lu en entier : signaux, dossier, notation, synthèse, conception produit, brief, recherches A à D et prototype.
- Les versions ont été revérifiées à la source primaire : `docs/adr/ADR-001-versions-et-socle.md`.
  - **Un écart corrigé** : KGP 2.5.0 n'est pleinement compatible qu'avec AGP 9.4.1 au plus, alors que la recherche D retenait AGP 9.5.3. Le socle retenu est Kotlin 2.5.0, CMP 1.13.0, AGP 9.4.1, Gradle 9.8.1 et Room 3.0.3.
- Poste de développement : JDK 17, 21 et 25 présents ; SDK Android présent, mais **la plateforme 37 est à installer** (seules les API 28 à 34 sont là). Il y a des émulateurs API 30 à 35.
- **Écarts relevés entre le prototype et la conception**, à trancher (voir plus bas) :
  1. La barre du bas du prototype (5 onglets) a un style daté, selon le fondateur. La navigation sera repensée en phase 2 (`innovations.md` §1.1), au lieu de choisir entre « Aliment » et « Plus ».
  2. Le paywall du prototype propose « Essayer 30 jours » pour le palier Ferme. Le modèle économique du brief ne prévoit pas d'essai : `[DEC]`.
  3. Le palier gratuit est limité à 2 bacs. Si Audrey en a plus, elle sort du gratuit : `[DEC]` sur son statut de ferme pilote.

## Phase 1 — Spécification (`docs/01-spec/`), du 2026-12-10 au 2026-12-16

| Livrable | Contenu |
|---|---|
| `analyse-concept.md` | Méthode du skill `foyang-android`, adaptée à KMP : le métier réel (les 7 questions), personas, douleurs, différenciateurs, non-objectifs, le moment « aha » |
| `prd.md` | Objectifs mesurables ; périmètre Must, Should et Won't, calé sur la colonne V de la carte fonctionnelle (M1-M5 : V=1 seulement) ; récits utilisateurs avec **critères d'acceptation testables** pour chaque jalon ; cas limites (reprise en cours de cycle incomplète, correction d'une saisie, changement d'heure, panne de batterie pendant une vente, etc.) |
| `exigences-non-fonctionnelles.md` | Hors ligne, performance, accessibilité WCAG 2.2 AA, langues, RGPD et minimisation, sauvegarde |
| `plan-de-mesure.md` | Événements reliés à l'activation (reprise faite, premier « Nourri », premier reçu), à la rétention (jours actifs par semaine, saisies par jour) et à la conversion (M7). Stockage local d'abord, la remontée dépend d'un `[DEC]` |
| `packs/` | Schémas `SpeciesPack`, `CountryPack` et `RulePack`, et premier contenu : silure *Clarias* et Cameroun. Chaque valeur porte sa source, ou la mention HYPOTHÈSE avec un niveau de confiance |
| `golden-tests.md` | Catalogue des cas de référence, à transformer en tests en M2-M5 : table FAO, Oladele, comptes types C §1.3-1.5, bac de 3,4 m³, et la ferme d'Audrey dès que ses chiffres sont connus |
| `conformite-cameroun.md` | **Vérification dans les textes officiels** du barème IGS (CGI 2026), des seuils du système minimal de trésorerie (AUDCIF 2017) et des frais MoMo et OM (grilles des opérateurs). Mentions du reçu ; l'app ne se dit pas « homologuée DGI » |
| `recueil-audrey.md` | **Prêt** : le questionnaire à transmettre à Audrey (annexe §3.7) |

## Phase 2 — Identité et design system (`docs/02-design/`), du 2026-12-15 au 2026-12-19

| Livrable | Contenu |
|---|---|
| `identite.md` | Nom (vérification de disponibilité : Play Store, domaines, marque à l'OAPI), logotype, **3 concepts d'icône**, palette « eau profonde, latérite, or de palme » (05 §10), typographie (le prototype utilise Sora et Figtree ; licences et poids de police à vérifier), ton de voix (tutoiement, « grande sœur qui sait compter ») |
| `tokens.md` et `tokens.json` | Couleurs claires et sombres, avec des contrastes AA vérifiés ; typographie, espacements, formes, élévations, mouvement. Les tokens seront implémentés en M1 dans `core:designsystem` |
| `composants.md` | Composants de base : carte du conseiller, tâche à l'heure, bouton « Nourri », chiffre avec fourchette, montant en FCFA, jauge de coût, saisie rapide |
| `directions/` | **Au-delà du prototype** (consigne du fondateur du 2026-12-09) : 2 ou 3 directions de navigation et de signature visuelle (barre d'outils flottante et menu de saisie, rail large et palette de commandes, jumeau vivant, ruban de la journée), en maquettes HTML interactives sur téléphone et desktop ; critique design, puis choix par ADR. Voir `docs/01-spec/innovations.md` |
| `maquettes/` | Les écrans du socle (M1-M5) alignés sur le prototype, chacun avec ses états (chargement, vide, erreur, hors ligne, succès), pour le téléphone, la tablette et le desktop. La version web suit en M6. Nouveaux écrans : reprise en cours de cycle détaillée, sauvegarde et restauration, paramètres |

## Phase 3 — Architecture (`docs/03-architecture/`), du 2026-12-19 au 2026-12-23

| Livrable | Contenu |
|---|---|
| `modules.md` + ADR | `androidApp`, `desktopApp`, `webApp` (M6) ; `core:model`, `core:domain` (les 10 moteurs, Kotlin pur), `core:data` (Room 3, dépôts, outbox), `core:packs`, `core:designsystem`, `core:ui`, `core:testing` ; `feature:*` par onglet ; plugins de convention Gradle et catalogue de versions |
| ADR données | Événements en ajout seul, corrections par événement inverse, UUIDv7, suppression logique, journal d'audit, **argent en entiers dans l'unité mineure avec le code ISO 4217**, arrondis explicites, fourchettes d'estimation |
| ADR packs | Format, versionnement, chargement, surcharge des HYPOTHÈSES dans les paramètres avancés |
| ADR plateforme | PDF (`ReceiptRenderer`), partage WhatsApp, notifications, fichiers : `expect/actual` isolés derrière des interfaces |
| ADR synchronisation (pour M6) | Outbox écrite dans la même transaction, interface `SyncEngine`, plan B PowerSync |
| `qualite.md` | Cibles chiffrées de la barre de qualité : démarrage à froid ≤ 1,5 s, **budget de taille de l'APK**, ≥ 99,5 % de sessions sans plantage, couverture de tests, accessibilité |
| `tests.md`, `ci.md` | Pyramide de tests (moteurs à 100 %, golden tests, Turbine, tests UI, Roborazzi), restauration testée en CI, workflows GitHub Actions (ADR-003 : runners hébergés Ubuntu et Windows ; runner du PC pour les tests sur émulateur) |
| `jalons.md` | M1 à M7 : périmètre, critères d'acceptation et porte de qualité de chaque jalon. **M2 garde son objectif** : Audrey utilise l'app sur son vrai élevage |

## Ce qui conditionne la suite (questions au fondateur)

Le détail des `[DEC]` est dans `STATUS.md`. En résumé :
1. **Les chiffres d'Audrey** (action, pas décision) : transmettre `docs/01-spec/recueil-audrey.md` à Audrey et rapporter ses réponses **avant le 2026-12-16**. Sans eux, les valeurs par défaut restent celles de la recherche.
2. ~~Dépôt distant et CI~~ : **tranché le 2026-12-09 : GitHub privé `Foyang-Studio/pisca`** (renommé **`foyang-studio/pisca`**, public, constaté le 2026-12-15 ; GitHub redirige l'ancien nom) (ADR-003, qui remplace le passage par GitLab de l'ADR-002).
3. ~~Plantages et analytics~~ : **tranché, option (a)**. Rien de tiers avant M7 ; Sentry UE avec consentement au lancement public.
4. ~~Essai gratuit et statut d'Audrey~~ : **tranché**. Essai de 30 jours du palier Ferme par code gratuit ; licence Ferme offerte à Audrey sans limite de durée, contre un cas chiffré publié.
