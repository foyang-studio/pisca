# Complétude fonctionnelle de Pisca

- **Date** : 2026-12-15
- **Auteur** : Coordination
- **Demande du fondateur** : « une app premium, complète en gestion d'entreprise et en anticipation des risques, complète pour gérer des fermes ».
- **Méthode** : on confronte le PRD (sur `main`, après le lot 3b) à ce qu'une exploitation piscicole doit gérer de bout en bout : produire, acheter, vendre, payer les gens, entretenir le matériel, financer, déclarer, anticiper, transmettre ses données. Chaque manque reçoit une proposition, un jalon et un niveau de priorité.

Statuts :
- **DÉCIDÉ** : tranché par le fondateur le 2026-12-15 et inscrit au PRD (sections E11 à E13).
- **VALIDÉ** : propositions P1 à P15 validées en bloc par le fondateur le 2026-12-15, avec le jalon et la priorité indiqués. P8 (écloserie) reste hors de cette version, et P15 inchangé.

## 1. Décisions du 2026-12-15 (inscrites au PRD)

| # | Fonction | Jalon | PRD |
|---|---|---|---|
| D1 | **Plusieurs fermes**, avec bascule et tableau de bord « Toutes mes fermes » consolidé | M1 (modèle), M3 (bascule), M5 (vue consolidée) — ordre B | E11 |
| D2 | **Import de fichiers** : CSV libre avec assistant de colonnes ; PDF connus (PDF produits par Pisca, relevés MTN MoMo et Orange Money) ; aperçu, doublons, import annulable d'un bloc. Scans et photos plus tard | M4b | E12 |
| D3 | **Dossier comptable** : export par période en CSV et PDF, plan de comptes SYSCOHADA, pièces jointes | M4b | E5 (US-43) |
| D4 | **Changement ou perte de téléphone** : sauvegarde automatique Android (compte Google, chiffrée), en plus du fichier manuel | M2 | E5 (US-44) |
| D5 | **Module Risques** : carte des risques par ferme, chiffrée en F, avec signaux, parade et tests de résistance de la trésorerie | M5 | E13 |

## 2. Manques relevés (VALIDÉ le 2026-12-15)

| # | Domaine | Ce que le PRD a | Ce qui manque | Proposition | Jalon | Priorité |
|---|---|---|---|---|---|---|
| P1 | **Fournisseurs et achats** | Stock d'aliment, plan d'achat, délai fournisseur | Fiche fournisseur (aliment, alevins, matériel), achats à crédit et **dettes fournisseurs**, historique des prix payés | Carnet fournisseurs ; achat à crédit avec échéance ; « ce que je dois » à côté de « ce qu'on me doit » ; évolution du prix du sac | M3 | Must |
| P2 | **Personnel** | Rôle de nourrisseur (M6), salaire de l'exploitante conseillé | Employés, salaires, avances, présence, tâches assignées | Fiche employé ; salaire mensuel ou journalier en **dépense récurrente** ; avances déduites ; tâches du jour attribuées à une personne | M4 (paie), M6 (tâches par personne, avec les rôles) | Must |
| P3 | **Pièces justificatives** | Reçus émis | Facture d'achat ou de dépense photographiée et rattachée | Photo ou PDF joint à une dépense ou à un achat ; repris dans le dossier comptable (D3) | M4b | Must |
| P4 | **Matériel et entretien** | Investissements et amortissement (Should) | Pompes, groupe électrogène, bâches, filets : entretien, pannes, renouvellement | Inventaire du matériel, rappel d'entretien, coût des pannes ; alimente le module Risques (D5) | M5 | Should |
| P5 | **Financement** | Dossier de crédit en PDF (Should) | Suivi d'un prêt, d'une **tontine**, d'une aide : échéances, intérêts, reste dû | Échéancier de prêt ou de tontine, intégré à la trésorerie 12 mois et aux alertes | M4 | Should |
| P6 | **Budget de cycle** | Simulateur, compte du lot | Budget prévu en début de cycle comparé au réel | Budget prévisionnel par lot, prérempli par le simulateur ; écarts affichés pendant le cycle | M4 | Must |
| P7 | **Transformation** | Vente de poisson « fumé » ou « braisé » | Rendement frais → fumé, coût du bois et du travail, stock de produits transformés | Opération de transformation qui convertit des kg frais en kg fumés, avec son coût ; marge par produit | M5 | Should |
| P8 | **Écloserie** (production de ses propres alevins) | Achat d'alevins | Reproduction artificielle, géniteurs, éclosions, alevinage | Exploration seulement : à confirmer avec Audrey (`recueil-audrey.md`) avant toute spec | Après M7 | Won't (cette version) |
| P9 | **Traçabilité** | Lot d'origine d'une vente | Fiche de traçabilité client : origine des alevins, aliment, traitements, date de pêche | Fiche partageable, ou QR sur le reçu (prolonge I5) | M5 | Should |
| P10 | **Verrouillage de l'app** | Rien (ENF-7) | Code ou biométrie pour ouvrir l'app, masquer les montants dans le sélecteur d'apps | Verrouillage facultatif par code ou empreinte ; écran flouté dans les apps récentes | M3 | Must |
| P11 | **Rapports périodiques** | Bilan du dimanche, bilan de cycle, journal | Rapport mensuel prêt à envoyer (comptable, associé, banque) | Rapport mensuel PDF par ferme et consolidé (D1) : production, ventes, charges, trésorerie, risques | M5 | Should |
| P12 | **Partage en lecture** | Export | Donner accès à un comptable ou à un associé sans lui confier le téléphone | Rôle « observateur » (déjà en M6) + export du dossier comptable (D3) d'ici là | M6 | Should |
| P13 | **Agenda de la ferme** | Rappels de repas, pesées, renouvellement d'eau | Vue calendrier unique de tout ce qui est prévu : repas, pêches, échéances fiscales, entretiens, paies, échéances de prêt | Agenda unique, alimenté par toutes les fonctions | M5 | Should |
| P14 | **Objectifs** | Indicateurs (IC, coût du kg) | Objectifs fixés par l'éleveuse et progression | Objectifs par cycle (IC cible, survie, marge) suivis sur Aujourd'hui et Argent | M5 | Should |
| P15 | **Multi-espèces** | Pack tilapia en Should | — | Tilapia en M6-M7. Autres élevages et commerce : ADR-018, après M3 | M6-M7 | Should |

## 3. Ce qui reste volontairement hors de Pisca

- Comptabilité légale complète (bilan, liasse fiscale) : Pisca **aide** la comptabilité OHADA, il ne la constitue pas (`conformite-cameroun.md` §7). Le dossier comptable (D3) se remet à un comptable.
- Encaissement par API mobile money, paiement in-app : inchangé (Won't).
- Diagnostic vétérinaire et molécules autres que le sel : inchangé (Won't).

## 4. Effet sur le calendrier

**Effet sur M1 et M2 (ordre B).** M1 porte le modèle multi-fermes : `ActiveFarm`, `party` et `party_farm`, garde et test d'isolation, colonne de portée de l'outbox. M2 garde US-44 (sauvegarde automatique et détection de restauration) et la première version de production (ENF-0). La bascule de ferme, P10 et I2 passent en M3 ; la vue consolidée en M5 ; l'import, les pièces et le dossier comptable en M4b.

L'estimation de Dev (environ 26 semaines pour M1 à M7, contre 12,5 dans le brief) ne comptait **aucun** de ces ajouts : E11, E12, E13, US-43, US-44 et les propositions P1 à P15 validées le 2026-12-15. Le total dépasse donc 26 semaines, sans chiffre fiable à ce jour (avis de la Revue, PR #7).

**Décision de méthode :** le calendrier est réestimé **avant de démarrer M2**, par Dev, relu par la Revue, puis soumis au fondateur. C'est fait le 2026-12-15 (PR #8). Le fondateur a retenu l'**ordre B** et le **niveau production** (ENF-0), le même jour (PR #9) : 38,25 / 50,5 / 72,25 semaines, première version de production remise à Audrey vers le 2027-03-01 en probable. Dans l'ordre B, le verrouillage (P10), l'écran de bascule de ferme et les raccourcis (I2) passent en M3, et la vue consolidée (US-101) arrive entière en M5, car ENF-0 interdit de la livrer colonne par colonne (`jalons.md`).
