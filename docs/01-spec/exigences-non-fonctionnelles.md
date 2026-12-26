# Exigences non fonctionnelles — Pisca

Chaque exigence est vérifiable. Les cibles chiffrées détaillées (méthode de mesure, appareils de référence, budgets) sont arrêtées dans `docs/03-architecture/qualite.md` en phase 3. Elles ne peuvent pas descendre sous les valeurs ci-dessous sans l'accord du fondateur.

## ENF-0 Niveau production (décision du fondateur du 2026-12-15)

Pisca est conçu comme une **application de production, pas comme un MVP**. Toute version remise à une utilisatrice, à partir de M2, remplit les conditions suivantes, **sur chaque cible remise** (APK Android, et application desktop quand elle est remise).

**Deux contrôles distincts par jalon :**
- la **porte de remise** se passe **avant** de remettre la version : tout ce qui se vérifie sans usage réel (ENF-0.1 à 0.7, tests, mesures sur l'appareil de référence avec des données de test réalistes) ;
- la **clôture du jalon** se prononce **après** une période d'usage réel par Audrey : les mesures qui demandent ses données (consommation réelle, données d'une semaine ou d'un mois, objectifs O1 à O4). Un défaut trouvé pendant cette période se corrige par une version corrective.

**Versions correctives** (entre deux jalons) : elles passent une porte allégée : ENF-0.3 (migration et sauvegarde), ENF-0.4 (build), test de chaîne, CI verte, et aucune fonction nouvelle visible.

Les conditions :
- **0.1 Fonctions finies.** Chaque fonction livrée est complète pour son récit : tous ses critères d'acceptation, tous ses états (chargement, vide, erreur, hors ligne, succès), ses retours en arrière (corriger et annuler, par événement inverse quand la donnée est un événement en ajout seul, ADR-006 ; supprimer seulement ce qu'aucun document émis ne cite), son aide (US-05) et sa recherche (US-04). Aucune fonction partielle, aucun écran ni bouton « bientôt disponible », aucune donnée fictive (R8). Une fonction pas prête **n'apparaît pas**.
- **0.2 Finition.** Design system, mouvement (US-06), accessibilité (ENF-5) et textes relus (FR, et EN quand la langue est livrée) au niveau final, pas « à polir plus tard ».
- **0.3 Mises à jour sans perte** (à partir de la deuxième version remise, M3 ; en M2, le schéma remis est figé et l'app refuse proprement une base plus récente qu'elle). Chaque version migre la base de **toutes** les versions déjà remises (test de migration en CI, depuis chaque schéma publié) ; une mise à jour ne perd, ne double ni ne fausse aucune donnée. **Avant chaque migration, une copie de la base** est gardée dans le stockage interne de l'app (survit à la mise à jour ; lieu et retour arrière : ADR-015 §5).
- **0.4 Build de production.** Build `release` signé avec la clé définitive et l'identifiant définitif (dès la première version remise ; sur desktop, installeur signé quand il est remis), minifié, sans code de débogage ni menu caché ; numéro de version et notes de version en français.
- **0.5 Exploitation.** Journal de plantage local exportable (US-40), procédure de retour à la version précédente écrite, et jouée une fois à partir de M3 (ADR-015 §5), canal de support d'Audrey défini.
- **0.6 Budgets tenus.** ENF-3 (performance, taille, démarrage) mesurés sur l'appareil de référence ; un budget dépassé bloque la remise, il n'est pas arrondi.
- **0.7 Honnêteté.** Le journal du jalon liste ce qui n'est pas vérifié ; rien de non vérifié n'est présenté comme fait à l'utilisatrice.

## ENF-1 Hors ligne
- **1.1** Toutes les fonctions de M1 à M5 marchent sans réseau, du premier lancement à la sauvegarde. Test : parcours complet en mode avion à la porte de chaque jalon.
- **1.2** Les packs (espèce, pays, règles) sont embarqués dans l'application. Une mise à jour de pack sans nouvelle version de l'app arrive avec le serveur (M6), et reste facultative.
- **1.3** Aucun écran n'affiche de chargement infini faute de réseau. L'état « hors ligne » est un état normal, signalé discrètement (« Hors ligne · tout est enregistré », comme dans le prototype).

## ENF-2 Intégrité des données
- **2.1** Les événements métier (repas, morts, pesées, ventes, paiements, dépenses, mouvements de stock) sont **en ajout seul**. Toute correction passe par un événement inverse, et un reçu n'est jamais supprimé.
- **2.2** Chaque écriture est atomique : donnée, mise à jour des projections et ligne d'outbox dans une même transaction.
- **2.3** Identifiants UUIDv7 générés sur l'appareil ; suppression logique (`deletedAt`) ; horodatage en heure locale de la ferme, avec le fuseau.
- **2.4** Montants en `Long` d'unités mineures, avec le code ISO 4217 ; arrondi explicite selon la devise (pack pays) ; **aucun `Double` ni `Float` pour un montant** (règle outillée).
- **2.5** Aucune perte de données sur une coupure, une rotation d'écran, une mise en arrière-plan ou la mort du processus. Tests d'instrumentation sur ces quatre cas.
- **2.6** Sauvegarde et restauration complètes, testées automatiquement en CI dès M2.

## ENF-3 Performance (mesurée sur un appareil Android milieu de gamme de référence, désigné en phase 3, idéalement le téléphone d'Audrey)
- **3.1** Démarrage à froid ≤ 1,5 s jusqu'à l'écran Aujourd'hui utilisable, **hors animation d'ouverture** : Aujourd'hui est prêt sous l'ouverture dans ce délai, et un toucher l'affiche aussitôt (ADR-016).
- **3.2** « Nourri » : retour visuel ≤ 100 ms après le tap ; écriture terminée ≤ 300 ms.
- **3.3** Défilement sans image perdue visible sur les listes (historique, clients, ventes) jusqu'à 10 000 événements par lot.
- **3.4** Aucun calcul de moteur ni accès à la base sur le thread principal.
- **3.5** Budget de taille de l'APK fixé en phase 3 et suivi à chaque jalon (indication : ≤ 15 Mo par ABI, HYPOTHÈSE). Web (M6) : temps de premier affichage mesuré et suivi.
- **3.6** Mouvement : toute animation tient le budget d'images de l'appareil de référence (mesure Macrobenchmark `FrameTimingMetric` sur le splash, les transitions principales et la saisie « Nourri ») ; l'ouverture suit les durées de CA-00.2, et un toucher l'abrège.

## ENF-4 Fiabilité
- **4.1** Objectif ≥ 99,5 % de sessions sans plantage après le lancement public. Mesure : Sentry UE avec consentement, à partir de M7 (décision du 2026-12-09).
- **4.2** Avant M7 : un **journal de plantage local** (pile, version, écran) est écrit sur l'appareil, inclus dans la sauvegarde, et envoyable par l'utilisatrice depuis « Aide ». Aucun envoi automatique.
- **4.3** Synchronisation (M6) : délais, réessais avec temporisation croissante, idempotence par `opId`, conflits résolus par « dernière écriture gagnante par champ » pour les entités modifiables.

## ENF-5 Accessibilité (WCAG 2.2 AA)
- **5.1** Contrastes AA en thème clair et sombre : vérifiés par un script sur les tokens.
- **5.2** Cibles tactiles ≥ 48 dp ; ≥ 56 dp pour « Nourri », « Mort » et l'appétit.
- **5.3** Libellés pour TalkBack : un montant se lit en toutes lettres avec sa devise (« deux mille deux cent trente-huit francs CFA ») ; une fourchette se lit « entre 230 et 241 ».
- **5.4** Police système respectée jusqu'à 200 % sans troncature d'information.
- **5.5** Navigation complète au clavier sur desktop et web ; ordre de focus logique ; raccourcis pour la saisie rapide sur desktop.
- **5.6** L'information n'est jamais portée par la couleur seule : une icône ou un mot accompagne chaque état vert, orange ou rouge.
- **5.7** Graphiques (`composants.md` §13) : chacun a une phrase-titre qui dit sa conclusion, un **résumé lu par TalkBack** (tendance, minimum, maximum, dernier point) et un bouton **« Voir en tableau »** qui montre les mêmes données. Vérifié à la porte de remise de M2, M4 et M5.

## ENF-6 Langues et formats
- **6.1** Aucune chaîne visible en dur dans le code (règle outillée). Français complet en M1, anglais en M7.
- **6.2** Pluriels gérés par les ressources (« 1 mort », « 3 morts »).
- **6.3** Nombres, dates et devises formatés selon la locale de la ferme ; « F » ou « FCFA » selon le pack ; espace insécable avant l'unité.
- **6.4** La langue des reçus est un réglage distinct de la langue de l'interface (à partir de M7).
- **6.5** Ton : tutoiement en français, phrases courtes, verbes d'action. Le guide du ton est défini en phase 2.

## ENF-7 Sécurité et vie privée (OWASP MASVS, RGPD)
- **7.1** Aucun secret dans le dépôt ; variables CI protégées et masquées (ADR-003).
- **7.2** Minimisation : pas de compte, pas d'e-mail ni de téléphone demandé avant M6. Les données des clients se limitent à un nom, un téléphone et un canal, saisis par l'éleveuse.
- **7.3** La base locale est dans le stockage privé de l'app. Le chiffrement au repos (SQLCipher ou chiffrement du système) est arbitré par ADR en phase 3, en fonction du coût en taille et en performance.
- **7.4** Le fichier de sauvegarde peut être protégé par un code (option). Le risque est expliqué : un code oublié rend la sauvegarde inutilisable.
- **7.5** Aucun service tiers de collecte avant M7. Au lancement : consentement explicite, révocable, et page de confidentialité.
- **7.6** Export complet à tout moment ; suppression de la ferme (et, à partir de M6, du compte serveur) en libre-service.
- **7.7** Partage WhatsApp : l'app prépare, l'utilisatrice envoie. L'app n'accède jamais aux contacts sans un geste explicite (sélecteur de contact système).

## ENF-8 Sûreté du conseil
- **8.1** Seuls les traitements sourcés et sûrs (le sel, doses de A §4.2) sont calculés. Une liste noire de molécules est testée automatiquement contre tous les textes affichés.
- **8.2** La mention « aide à la décision » et le renvoi vers un vétérinaire figurent sur chaque écran santé.
- **8.3** Chaque valeur HYPOTHÈSE est signalée comme telle dans les paramètres avancés et modifiable.
- **8.4 Libre choix de l'éleveur** (décision du fondateur du 2026-12-26). L'app propose, l'éleveur décide :
  - toute pratique d'élevage se règle : mode d'alimentation, heures et nombre de repas, quantités d'aliment, unité de mesure, seuils d'alerte, rappels ;
  - qui ne sait pas reçoit une **proposition** prête à l'emploi, avec sa raison et sa source, qu'il accepte, modifie ou ignore. Un réglage modifié se remet à la valeur proposée en un geste ;
  - un conseil ne bloque jamais une saisie, et un conseil d'élevage se coupe carte par carte. Les alertes de santé et d'eau et le stock d'aliment négatif ne sont pas des conseils au sens de cette règle : ils ne se coupent pas, et ne bloquent rien non plus ;
  - **ne se règlent pas** : la liste noire des molécules et les doses de traitement (8.1), la mention des écrans santé (8.2), l'exactitude des montants, la numérotation des reçus et la trace des corrections.

## ENF-9 Portabilité et maintenabilité
- **9.1** Moteurs en Kotlin pur dans `commonMain`, **100 % couverts** ; domaine et données ≥ 80 %.
- **9.2** `expect/actual` limité aux vrais besoins de plateforme (PDF, partage, notifications, fichiers), derrière des interfaces.
- **9.3** Zéro avertissement de compilation ou de lint sans justification écrite ; zéro `TODO` sur `main`.
- **9.4** Les packs sont validés par un schéma JSON en CI.
