# Décisions d'architecture (ADR)

Un ADR court par choix structurant : contexte, options, décision, conséquences.

| N° | Titre | Statut | Date |
|---|---|---|---|
| [ADR-001](ADR-001-versions-et-socle.md) | Versions et socle technique | Accepté, sous réserve du spike de M1 | 2026-12-09 |
| [ADR-002](ADR-002-gitlab-ci.md) | Hébergement du code et CI sur GitLab (runner auto-hébergé) | Remplacé par l'ADR-003 | 2026-12-09 |
| [ADR-003](ADR-003-github-ci.md) | GitHub (`foyang-studio/pisca`, public), auteur Foyang Studio, GitHub Actions | Accepté | 2026-12-09 |
| [ADR-004](ADR-004-ecran-ouverture.md) | Écran d'ouverture : splash système puis ouverture Compose sur l'horloge du processus | Accepté : concept A « Goutte » | 2026-12-10 |
| [ADR-005](ADR-005-modularisation.md) | Modularisation : `core:*` par responsabilité, `feature:*` par destination | Proposé, sous réserve du spike de M1 | 2026-12-10 |
| [ADR-006](ADR-006-donnees.md) | Données : événements en ajout seul, argent en Long et ISO 4217, règle d'arrondi, fourchettes d'estimation | Proposé | 2026-12-10 |
| [ADR-007](ADR-007-packs.md) | Packs : statuts, versions, surcharges, validation par schéma en CI | Proposé | 2026-12-10 |
| [ADR-008](ADR-008-plateforme.md) | Plateforme : PDF, partage, notifications, fichiers, haptique derrière des interfaces | Proposé | 2026-12-10 |
| [ADR-009](ADR-009-synchronisation.md) | Synchronisation (M6) : outbox dès M1, `SyncEngine`, plan B PowerSync | Proposé | 2026-12-10 |
| [ADR-010](ADR-010-numerotation-recus.md) | Numérotation des reçus : une série par appareil | Proposé | 2026-12-10 |
| [ADR-011](ADR-011-codes-activation.md) | Codes d'activation signés (Ed25519), essai, licence pilote | Proposé | 2026-12-10 |
| [ADR-012](ADR-012-raccord-ration-800g.md) | Raccord de la ration de 550 à 900 g (constat C9) | Accepté (option 1) ; ration = référence en mode « À satiété » | 2026-12-10 |
| [ADR-013](ADR-013-recherche-hors-ligne.md) | Recherche hors ligne : index en mémoire et FTS4 | Proposé | 2026-12-10 |
| [ADR-014](ADR-014-chiffrement-au-repos.md) | Chiffrement au repos : système et sauvegarde chiffrée, pas de SQLCipher en M1-M5 | Proposé | 2026-12-10 |
| [ADR-015](ADR-015-fermes-import-changement-telephone.md) | Plusieurs fermes (ferme jamais implicite, totaux par devise), import CSV et PDF connus, dossier comptable, sauvegarde automatique Android | Proposé | 2026-12-15 |
| [ADR-016](ADR-016-direction-visuelle-vivier.md) | Direction visuelle « Le vivier » : bacs dessinés, en-tête d'eau, une question par écran ; ouverture « Goutte » avec des silures, 3,2 s puis 2 s | **Accepté** | 2026-12-26 |
| [ADR-017](ADR-017-navigation-flottante.md) | Navigation : barre flottante, quatre destinations stables, une pile par destination, « Noter » à part | **Accepté** | 2026-12-28 |
| [ADR-018](ADR-018-une-app-plusieurs-activites.md) | Une app, plusieurs activités : poisson, poules, porcs, commerce de tout type ; socle commun de ventes et d'argent. | **Accepté** | 2026-12-28 |

