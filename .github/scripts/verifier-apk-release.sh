#!/usr/bin/env bash
# Contrôle d'un APK release signé (ci.md §4.1, ENF-0.4), sur une PR comme sur une étiquette v* :
#   1. apksigner verify réussit, avec un seul signataire ;
#   2. le certificat n'est pas celui de débogage (« Android Debug ») ;
#   3. R8 (tests.md §2.4) : aucune classe d'un paquet …demo ni …fake dans le dex ;
#   4. avec un fichier d'empreinte en second argument : l'empreinte SHA-256 du certificat est celle-là.
# Usage : verifier-apk-release.sh <apk> [signing/empreinte-android.txt]
set -euo pipefail

apk="${1:?usage : verifier-apk-release.sh APK [EMPREINTE]}"
empreinte="${2:-}"
sdk="${ANDROID_HOME:-${ANDROID_SDK_ROOT:?ANDROID_HOME absent}}"

# Le premier chemin qui existe : l'outil, ou sa version .bat sous Windows.
outil() {
  for f in "$@"; do [ -f "$f" ] && { echo "$f"; return; }; done
  echo "Outil introuvable : $1" >&2; exit 1
}
# Les build-tools les plus récents qui contiennent apksigner (une installation interrompue laisse un dossier vide).
apksigner=$(outil $(ls "$sdk/build-tools" | grep -v -- '-rc' | sort -rV | sed "s|.*|$sdk/build-tools/&/apksigner $sdk/build-tools/&/apksigner.bat|"))
apkanalyzer=$(outil "$sdk/cmdline-tools/latest/bin/apkanalyzer" "$sdk/cmdline-tools/latest/bin/apkanalyzer.bat")
echec() { echo "::error::$1"; echo "ÉCHEC : $1" >&2; exit 1; }

[ -f "$apk" ] || echec "APK absent : $apk"
certificats=$("$apksigner" verify --verbose --print-certs "$apk") || echec "apksigner verify refuse $apk"
# Selon la version d'apksigner, un signataire s'écrit « Signer #1 », « V2 Signer » ou « Signer (minSdkVersion=…) » : on compte
# les certificats distincts, pas les lignes.
certificats=$(tr -d '\r' <<<"$certificats")
empreintes=$(grep -E 'Signer.* certificate SHA-256 digest: ' <<<"$certificats" | awk '{print $NF}' | tr 'A-F' 'a-f' | sort -u || true)
noms=$(grep -E 'Signer.* certificate DN: ' <<<"$certificats" | sed 's/^.* certificate DN: //' | sort -u || true)
if [ "$(grep -c . <<<"$empreintes")" != 1 ] || [ "$(grep -c . <<<"$noms")" != 1 ]; then
  echo "$certificats" >&2
  echec "un seul certificat signataire attendu, trouvés : $(grep -c . <<<"$empreintes")"
fi
dn=$noms
sha256=$empreintes
grep -qi 'CN=Android Debug' <<<"$dn" && echec "APK release signé avec la clé de débogage ($dn)"
echo "Certificat : $dn"
echo "SHA-256    : $sha256"

donnees_fictives=$("$apkanalyzer" dex packages --defined-only "$apk" | tr -d '\r' | awk '$1 == "P" || $1 == "C" {print $NF}' | grep -E '\.(demo|fake)(\.|$)' || true)
[ -z "$donnees_fictives" ] || echec "R8 : données fictives dans l'APK release : $(head -5 <<<"$donnees_fictives" | tr '\n' ' ')"

if [ -n "$empreinte" ]; then
  [ -f "$empreinte" ] || echec "$empreinte absent : l'empreinte de la clé définitive n'est pas encore versionnée (docs/03-architecture/signature-android.md). Aucun APK n'est publié sans elle."
  attendue=$(grep -v '^[[:space:]]*#' "$empreinte" | tr -d ': \r\n\t' | tr 'A-F' 'a-f')
  [ -n "$attendue" ] || echec "$empreinte ne contient aucune empreinte"
  [ "$sha256" = "$attendue" ] || echec "empreinte du certificat $sha256, attendue $attendue ($empreinte) : ce n'est pas la clé de Pisca"
  echo "Empreinte conforme à $empreinte"
fi

if [ -n "${GITHUB_STEP_SUMMARY:-}" ]; then
  { echo "### APK release signé"; echo "- Certificat : \`$dn\`"; echo "- SHA-256 : \`$sha256\`"; echo "- apksigner, certificat non débogage, R8 : conformes${empreinte:+ ; empreinte conforme}"; } >> "$GITHUB_STEP_SUMMARY"
fi
