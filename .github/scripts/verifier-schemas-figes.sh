#!/usr/bin/env bash
# Un schéma Room est figé dès qu'il entre dans main (ADR-006 §6) : un fichier de core/data/schemas présent dans la base
# ne change plus et ne disparaît plus. Un changement prend le numéro suivant, avec sa migration.
# Sans argument, compare HEAD à son premier parent : la tête de main sur une PR (commit de fusion de GitHub), le main
# d'avant sur un push. Il faut donc deux commits d'historique (fetch-depth: 2).
# Usage : verifier-schemas-figes.sh [base] [tête]
set -euo pipefail

base="${1:-HEAD^1}"
tete="${2:-HEAD}"
dossier="core/data/schemas"

git rev-parse --verify --quiet "$base^{commit}" >/dev/null || { echo "::error::Base « $base » introuvable : historique trop court ?"; exit 1; }
nombre=$(git ls-tree -r --name-only "$base" -- "$dossier" | grep -c '\.json$' || true)
# Sans schéma dans la base, la garde ne lirait rien : le dossier a été déplacé, ou le chemin est faux.
[ "$nombre" -gt 0 ] || { echo "::error::Aucun schéma sous $dossier dans $base : la garde ne lit plus rien."; exit 1; }

changes=$(git diff --no-renames --name-status --diff-filter=a "$base" "$tete" -- "$dossier/*.json")
if [ -n "$changes" ]; then
  echo "::error::Schéma Room déjà dans main, modifié ou retiré (ADR-006 §6). Rends le fichier et prends le numéro suivant."
  echo "$changes"
  exit 1
fi
echo "$nombre schéma(s) déjà dans main, inchangé(s)."
