# ADR-003 — Retour sur GitHub : dépôt, auteur et intégration continue

- **Statut** : accepté le 2026-12-09
- **Remplace** : ADR-002 (GitLab)
- **Décideur** : le fondateur, le 2026-12-09 : « on va utiliser GitHub et créer un groupe Foyang Studio où sera le dépôt pisca en privé ; l'auteur, c'est Foyang Studio de Foyang Tech ».

## Décision

### Dépôt
- Organisation GitHub **`Foyang-Studio`**, créée par le fondateur le 2026-12-09 (GitHub ne permet pas de la créer par l’API, hors Enterprise).
- Dépôt **`Foyang-Studio/pisca`**, **privé** à sa création (renommé **`foyang-studio/pisca`**, public, constaté le 2026-12-15 ; GitHub redirige l'ancien nom), branche par défaut `main`, créé avec la CLI `gh` (compte `90fermat`, droits `repo` et `workflow`).
- La copie GitLab (`foyangtech/android-projects/pisca`, créée le même jour) garde l'ancien historique ; elle n'est plus la référence. L'archiver ou la supprimer revient au fondateur ou au Cockpit.

### Auteur
- Auteur et committer de chaque commit : **Foyang Studio** <4543231+90fermat@users.noreply.github.com>. C'est l'adresse noreply GitHub du compte du fondateur : les commits lui sont rattachés sans exposer d'adresse personnelle. Réglé dans la configuration **locale** du dépôt.
- **Seul co-auteur autorisé : Cyrille Foyang**, par la ligne `Co-authored-by: Cyrille Foyang <4543231+90fermat@users.noreply.github.com>`. Aucune mention d'outil ni de co-auteur automatique (règle R11 de la méthode FOYANG).
- **Exception assumée à R11**, qui exclut tout co-auteur : le fondateur répond du projet ; sa ligne de co-auteur nomme une personne qui répond du code, ce que R11 protège. Aucune autre ligne de co-auteur n'est admise.
- Les 5 commits antérieurs ont été **réécrits** dans ce sens avant le premier push sur GitHub, sur décision du fondateur. Le contenu est identique (diff vide). Une branche locale `backup/avant-reecriture` garde l'ancien historique ; elle n'est pas poussée.
- « Foyang Studio, un studio de FOYANG TECH » figure dans le README, la licence (propriétaire) et l'écran À propos de l'app.

### Intégration continue : GitHub Actions
Faits vérifiés le 2026-12-09 (https://docs.github.com/en/billing/concepts/product-billing/github-actions) :
- **GitHub Free for organizations** inclut 12 $ de calcul par mois et 500 Mo de stockage d'artefacts. Linux 2 cœurs coûte 0,006 $/min (environ 2 000 minutes incluses), Windows 2 cœurs 0,010 $/min. Les runners hébergés sont gratuits pour les dépôts publics, mais `pisca` est privé.
- Versions des actions : `actions/checkout` v7.0.1, `actions/setup-java` v6.3.0, `gradle/actions/setup-gradle` v6.4.1 (ADR-001).

Organisation retenue (détaillée dans `ci.md` en phase 3) :
| Job | Runner | Déclenchement |
|---|---|---|
| `build-test` : compilation Android, JVM et (M6) Wasm ; tests ; Kover ; lint ; Roborazzi ; test de restauration | `ubuntu-latest` (hébergé) | Chaque push et chaque PR |
| `package-msi` | `windows-latest` (hébergé) | Étiquettes de version et déclenchement manuel seulement (ce sont les minutes les plus chères) |
| `ui-test` sur émulateur (à partir de M2) | Runner **auto-hébergé sur le PC du fondateur**, en session utilisateur (la consigne « utilise mon PC » reste valable pour ce qui a besoin d'un émulateur ou d'un appareil) | Manuel et nocturne |

- Le budget est suivi en M1 : si les 12 $ ne suffisent pas, `build-test` bascule aussi sur le runner du PC (avenant à cet ADR).
- Runner auto-hébergé : il est rattaché **au dépôt** (pas à toute l'organisation) et ne sert pas les PR venant de forks. Le jeton d'enregistrement est généré et collé par le fondateur ; il n'est écrit dans aucun fichier du dépôt.
- Secrets (clé de signature Android, plus tard le certificat Windows) : secrets d'environnement GitHub, protégés par la règle de la branche `main`.

## Conséquences
- `.github/workflows/` remplace `.gitlab-ci.yml` dans le plan de la phase 3.
- Protection de `main` (PR et CI au vert) dès que la CI existe (M1).
- Aucun connecteur GitHub n'est nécessaire : la CLI `gh` suffit.

## Révision du 2026-12-10 : dépôt public

Le fondateur rend le dépôt **public** jusqu'à la fin du développement, puis le repassera en privé. Conséquences :
- **Actions** : les minutes des runners hébergés sont gratuites et illimitées pour un dépôt public. Le budget de 12 $ ne s'applique plus tant que le dépôt reste public.
- **Protection de `main`** (possible gratuitement en public) : force-push et suppression interdits, historique linéaire, check « Packs et tokens » requis. Les admins ne sont pas bloqués, car la Coordination fusionne en local pour que l'auteur reste Foyang Studio.
- **Sécurité** : analyse des secrets et protection au push activées.
- **Runner auto-hébergé** (job `ui-test`, à partir de M2) : **ne jamais l'attacher à un dépôt public**. Une PR venue d'un fork pourrait exécuter du code sur le PC du fondateur. Jusqu'au retour en privé, `ui-test` se lance à la main sur le poste ; il ne passe pas par Actions.
- **Contenu exposé**, accepté par le fondateur : données de la ferme pilote, recherches de marché, stratégie de prix.
