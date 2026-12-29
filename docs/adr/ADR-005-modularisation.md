# ADR-005 — Modularisation

- **Statut** : proposé le 2026-12-10, sous réserve du spike de M1
- **Décideur** : ingénieur principal
- **Détail** : `docs/03-architecture/modules.md`

## Contexte

- L'ADR-001 §5 impose un module d'application Android séparé : AGP 9 ne laisse pas `com.android.application` cohabiter avec le plugin KMP.
- La phase 2 a retenu la navigation de la direction A : quatre destinations, plus la saisie et deux entrées transverses. **L'ADR-017 change ces destinations** (Aujourd'hui, Bacs, Argent, Ma ferme) ; le découpage en modules ne change pas.
- La méthode exige qu'aucune feature ne dépende d'une autre (R3), avec une garde outillée.

## Options

| Option | Pour | Contre |
|---|---|---|
| 1. Un seul module partagé | Build simple | R3 impossible à outiller ; tout recompile à chaque changement |
| 2. Modules par couche (`ui`, `domain`, `data`) | Simple | Les features se mélangent dans `ui` ; R3 n'a pas de sens |
| **3. `core:*` par responsabilité, `feature:*` par destination, un module d'assemblage** | R3 outillable ; compilation incrémentale ; le domaine reste en Kotlin pur | Plus de fichiers de build : compensé par les plugins de convention |

## Décision

**Option 3.** Le graphe et la liste des modules sont dans `modules.md` :
- trois points d'entrée : `androidApp`, `desktopApp` et `webApp` (M6) ;
- un module d'assemblage, `composeApp` ;
- huit features : Aujourd'hui, Bacs, Ventes, Argent, saisie, paramètres, aide, et onboarding en M7 ;
- neuf modules `core:*` ;
- `server` en M6.

La navigation entre features passe par des clés (`Route`) déclarées dans `core:model`. La recherche unique passe par un registre alimenté par chaque feature.

## Conséquences

- **R3 est gardée deux fois :**
  - à la configuration, par le plugin `pisca.kmp.feature` ;
  - aux tests, par Konsist.

  La preuve qu'elle mord est faite au jour 2 de M1.
- **Le domaine se teste sur la JVM**, sans émulateur : 100 % de couverture visée sur les moteurs (ENF-9.1).
- **Une seule source de versions :** le catalogue, contrôlé contre l'ADR-001.
- **À revoir :**
  - si le build à froid dépasse 10 s de configuration, deux features sont regroupées ;
  - si une feature dépasse environ 40 écrans ou 8 000 lignes, elle est scindée.
