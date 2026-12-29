"""Génère les couleurs de Pisca et vérifie leurs contrastes.

    python docs/02-design/outils/tokens.py

Produit, à côté de ce script :
- ../tokens.json : la source des tokens (couleurs générées + tokens fixes de base.json) ;
- ../contrastes.md : le tableau de tous les contrastes vérifiés, avec le seuil et le verdict.
- les tokens en Kotlin de core:designsystem, et leurs données de parité (tokens_kotlin.py).

Le script échoue (code 1) si une paire n'atteint pas son seuil : c'est le contrôle ENF-5.1.

Méthode (skill foyang-android, 06-design-system) :
- rampes tonales en OKLCH : la teinte de la couleur clé est conservée, la clarté suit l'échelle
  des tons Material (= L* CIELAB, convertie par la luminance relative), la chroma vise une
  fraction de la limite du gamut sRGB, plafonnée en absolu ;
- neutres teintés vers l'eau (chroma faible mais réelle) ;
- contraste WCAG 2.x calculé sur la luminance relative des couleurs sRGB 8 bits arrondies,
  c'est-à-dire sur les valeurs hexadécimales réellement livrées.

GÉNÉRATEUR : modifier ici, jamais dans tokens.json.
"""
import json
import math
import pathlib
import sys

from tokens_kotlin import export_kotlin

ICI = pathlib.Path(__file__).resolve().parent
DESIGN = ICI.parent

# ─────────────────────────────────────────────────────────────────────────────
#  Conversions (OKLab de Björn Ottosson ; sRGB IEC 61966-2-1)
# ─────────────────────────────────────────────────────────────────────────────

def srgb_to_linear(c):
    return c / 12.92 if c <= 0.04045 else ((c + 0.055) / 1.055) ** 2.4


def linear_to_srgb(c):
    return 12.92 * c if c <= 0.0031308 else 1.055 * (c ** (1 / 2.4)) - 0.055


def hex_to_rgb(h):
    h = h.lstrip('#')
    return [int(h[i:i + 2], 16) / 255 for i in (0, 2, 4)]


def hex_to_oklch(h):
    r, g, b = [srgb_to_linear(v) for v in hex_to_rgb(h)]
    l = 0.4122214708 * r + 0.5363325363 * g + 0.0514459929 * b
    m = 0.2119034982 * r + 0.6806995451 * g + 0.1073969566 * b
    s = 0.0883024619 * r + 0.2817188376 * g + 0.6299787005 * b
    l_, m_, s_ = l ** (1 / 3), m ** (1 / 3), s ** (1 / 3)
    L = 0.2104542553 * l_ + 0.7936177850 * m_ - 0.0040720468 * s_
    a = 1.9779984951 * l_ - 2.4285922050 * m_ + 0.4505937099 * s_
    bb = 0.0259040371 * l_ + 0.7827717662 * m_ - 0.8086757660 * s_
    return L, math.hypot(a, bb), math.atan2(bb, a)


def oklch_to_rgb(L, C, H):
    a, bb = C * math.cos(H), C * math.sin(H)
    l_ = L + 0.3963377774 * a + 0.2158037573 * bb
    m_ = L - 0.1055613458 * a - 0.0638541728 * bb
    s_ = L - 0.0894841775 * a - 1.2914855480 * bb
    l, m, s = l_ ** 3, m_ ** 3, s_ ** 3
    r = 4.0767416621 * l - 3.3077115913 * m + 0.2309699292 * s
    g = -1.2684380046 * l + 2.6097574011 * m - 0.3413193965 * s
    b = -0.0041960863 * l - 0.7034186147 * m + 1.7076147010 * s
    return [linear_to_srgb(max(0.0, v)) if v >= 0 else -linear_to_srgb(-v) for v in (r, g, b)]


def in_gamut(L, C, H, tol=0.0005):
    return all(-tol <= v <= 1 + tol for v in oklch_to_rgb(L, C, H))


def oklch_to_hex(L, C, H):
    return '#%02X%02X%02X' % tuple(round(max(0.0, min(1.0, v)) * 255) for v in oklch_to_rgb(L, C, H))


def max_chroma(L, H):
    lo, hi = 0.0, 0.5
    for _ in range(48):
        mid = (lo + hi) / 2
        if in_gamut(L, mid, H):
            lo = mid
        else:
            hi = mid
    return lo


def tone_to_oklab_l(t):
    """Ton Material (L* CIELAB) vers clarté OKLab, par la luminance relative."""
    y = ((t + 16) / 116) ** 3 if t > 8 else t / 903.3
    return y ** (1 / 3)


def luminance(h):
    r, g, b = [srgb_to_linear(v) for v in hex_to_rgb(h)]
    return 0.2126 * r + 0.7152 * g + 0.0722 * b


def contrast(a, b):
    la, lb = sorted((luminance(a), luminance(b)), reverse=True)
    return (la + 0.05) / (lb + 0.05)


def oklab_distance(a, b):
    La, Ca, Ha = hex_to_oklch(a)
    Lb, Cb, Hb = hex_to_oklch(b)
    return math.dist((La, Ca * math.cos(Ha), Ca * math.sin(Ha)), (Lb, Cb * math.cos(Hb), Cb * math.sin(Hb)))


# ─────────────────────────────────────────────────────────────────────────────
#  Rampes
# ─────────────────────────────────────────────────────────────────────────────

TONES = (0, 4, 6, 10, 12, 17, 20, 22, 24, 30, 35, 40, 50, 60, 70, 80, 87, 90, 92, 94, 95, 96, 98, 100)


def saturation_at(t, peak, floor):
    d = abs(t - 55) / 55.0
    return peak * (floor + (1.0 - floor) * max(0.0, 1.0 - d ** 2))


def cap_taper(t, strength):
    return 1.0 if t <= 60 else 1.0 - 0.5 * strength * ((t - 60) / 40.0)


def ramp(key, peak, floor, shift, cap, taper):
    _, _, H0 = hex_to_oklch(key)
    out = {}
    for t in TONES:
        if t == 0:
            out[t] = '#000000'
        elif t == 100:
            out[t] = '#FFFFFF'
        else:
            L = tone_to_oklab_l(t)
            H = H0 + math.radians(shift) * ((t - 50) / 50.0)
            c = min(saturation_at(t, peak, floor) * max_chroma(L, H), cap * cap_taper(t, taper))
            out[t] = oklch_to_hex(L, c, H)
    return out


def neutral_ramp(key, chroma):
    _, _, H = hex_to_oklch(key)
    out = {}
    for t in TONES:
        if t == 100:
            out[t] = '#FFFFFF'
            continue
        L = tone_to_oklab_l(t)
        fade = 1.0 - max(0.0, (t - 92) / 8.0) ** 2
        out[t] = oklch_to_hex(L, min(chroma * fade, max_chroma(L, H)), H)
    return out


# ─────────────────────────────────────────────────────────────────────────────
#  La palette « Eau profonde » (05-conception-produit §10)
#
#  Ancrage : les bacs hors-sol d'Audrey — l'eau sombre et verte des bacs, la latérite rouge
#  des routes et des murs, l'huile de palme rouge-or des marchés.
#  - primaire : eau profonde. Une sarcelle, teinte « joyau » qui tient au ton 40 comme au 80.
#  - secondaire : vert d'eau éteint, pour les éléments de second rang.
#  - tertiaire : latérite. Accent rare : la saisie (bouton +), le moment présent du ruban.
#  - erreur : framboise. Un rouge pur se confondait avec la latérite (ΔE_ok 0,05 en clair) ;
#    tiré vers le rose, l'écart double (écart mesuré plus bas, dans contrastes.md).
#  - domaine « argent » : or de palme. Pas une primaire : au ton 40 un or est un olive.
#  - domaine « succès » : vert. « attention » N'A PAS de teinte propre : c'est la latérite. Une
#    quatrième teinte chaude (ambre) tombait à ΔE_ok 0,03 de la latérite en sombre, donc
#    indiscernable. La latérite dit « ce qui demande ton geste » : à faire, à surveiller.
#    Statuts toujours avec une icône et un mot (ENF-5.6).
# ─────────────────────────────────────────────────────────────────────────────

# Rampes COMMUNES à toutes les palettes : elles ne changent jamais quand l'utilisatrice choisit
# ses couleurs. tertiary (latérite : la saisie, le « maintenant ») et error portent un sens ;
# money, success, attention (= latérite) et water sont les tokens de domaine (invariants).
# water est l'eau des données (jumeau, courbes) et de la marque (ouverture) : elle ne suit pas la palette. L'eau du décor,
# elle, la suit : rampe « scenery » de chaque palette (ADR-016, V5a).
SHARED = {
    'tertiary':  dict(key='#B9482A', peak=0.92, floor=0.70, shift=6,  cap=0.150, taper=0.80),
    'error':     dict(key='#A8125E', peak=0.92, floor=0.68, shift=0,  cap=0.160, taper=0.60),
    'money':     dict(key='#C79A1E', peak=0.98, floor=0.76, shift=-6, cap=0.150, taper=0.15),
    'success':   dict(key='#1F7A4A', peak=0.90, floor=0.68, shift=0,  cap=0.130, taper=1.00),
    'water':     dict(key='#0E5A57', peak=0.92, floor=0.70, shift=8,  cap=0.110, taper=1.20),
    # Les matières des bacs dessinés (ADR-016) : bâche, béton, terre.
    'tarp':      dict(key='#2F6F9F', peak=0.92, floor=0.70, shift=0,  cap=0.110, taper=0.80),
    'concrete':  dict(key='#6F7672', peak=0.60, floor=0.60, shift=0,  cap=0.012, taper=1.00),
    'earth':     dict(key='#7A5A38', peak=0.90, floor=0.70, shift=0,  cap=0.080, taper=0.90),
}

# Les quatre palettes de marque. Chacune ne fixe que primary, secondary et la teinte des neutres.
# Teintes écartées au maximum dans l'arc libre du cercle : eau (190°), outremer (259°), violet
# (307°), plus un grège presque neutre. Vert (forêt), brun (cacao, latérite), or et mauve rosé
# tombaient à ΔE_ok 0,02-0,06 d'un token de domaine ou de l'erreur (identite.md §2.1).
# Les trois nouvelles palettes poussent la chroma jusque dans les tons clairs (taper 0,3) et
# teintent franchement leurs neutres : la différence se voit en clair comme en sombre, et le
# contrôle DISTINCTION ci-dessous l'exige (demande du fondateur, 2026-12-10).
PALETTES = {
    'eauProfonde': dict(
        label='Eau profonde', terrain="L'eau sombre et verte des bacs hors-sol",
        primary=dict(key='#0E5A57', peak=0.92, floor=0.70, shift=8, cap=0.110, taper=1.20),
        secondary=dict(key='#4F6B66', peak=0.60, floor=0.62, shift=4, cap=0.050, taper=1.00),
        neutral=dict(key='#1E3431', chroma=0.012), neutralVariant=dict(key='#1E3431', chroma=0.022),
        scenery=dict(key='#0E5A57', peak=0.92, floor=0.70, shift=8, cap=0.110, taper=1.20)),
    'lagune': dict(
        label='Lagune', terrain='Le bleu profond des lagunes de la côte, de Kribi à Ebodjé',
        primary=dict(key='#1F4F9A', peak=0.95, floor=0.78, shift=4, cap=0.160, taper=0.30),
        secondary=dict(key='#4A6290', peak=0.70, floor=0.70, shift=2, cap=0.040, taper=0.60),
        neutral=dict(key='#1A2540', chroma=0.034), neutralVariant=dict(key='#1A2540', chroma=0.048),
        scenery=dict(key='#174BA3', peak=0.95, floor=0.78, shift=4, cap=0.160, taper=0.80)),
    'basalte': dict(
        label='Basalte', terrain='La roche volcanique du mont Cameroun, violette au couchant',
        primary=dict(key='#653A8A', peak=0.95, floor=0.78, shift=4, cap=0.150, taper=0.30),
        secondary=dict(key='#6A4E86', peak=0.70, floor=0.70, shift=2, cap=0.040, taper=0.60),
        neutral=dict(key='#2C2238', chroma=0.032), neutralVariant=dict(key='#2C2238', chroma=0.045),
        scenery=dict(key='#4E2C84', peak=0.92, floor=0.76, shift=4, cap=0.150, taper=0.80)),
    'argile': dict(
        label='Argile', terrain='La terre grise des potières : presque sans couleur, pour qui veut la sobriété',
        primary=dict(key='#6B645C', peak=0.95, floor=0.78, shift=4, cap=0.012, taper=1.00),
        secondary=dict(key='#646464', peak=0.70, floor=0.70, shift=2, cap=0.004, taper=0.60),
        neutral=dict(key='#2E2B28', chroma=0.008), neutralVariant=dict(key='#2E2B28', chroma=0.012),
        # Une eau de terre cuite : sa primaire presque grise ferait une eau morte. Plus terne que la latérite, qui alerte.
        scenery=dict(key='#74371F', peak=0.80, floor=0.74, shift=6, cap=0.085, taper=0.80),
        # Décision du fondateur : l'eau des bacs reste celle d'Eau profonde ; en terre cuite, elle paraissait boueuse.
        tankWater=dict(key='#0E5A57', peak=0.92, floor=0.70, shift=8, cap=0.110, taper=1.20)),
}

# DISTINCTION : deux palettes doivent se distinguer d'un coup d'œil, en clair ET en sombre.
# Seuils ΔE_ok par paire de palettes et par mode ; le script échoue s'ils ne sont pas tenus.
DISTINCTION = {'primary': 0.075, 'surfaceContainerHighest': 0.015}
DISTINCTION_REPORT = ['primary', 'primaryContainer', 'secondaryContainer', 'surface', 'surfaceContainerHighest']
DEFAULT_PALETTE = 'eauProfonde'

# « Dynamique » (Material You, Android 12+) : la teinte vient du fond d'écran (rampes système
# system_accent1 et system_neutral1), mais les tons sont régénérés par CE générateur, avec la
# table de rôles de Pisca. Les contrastes ne dépendent donc que des tons, déjà vérifiés : on le
# prouve en balayant le cercle des teintes (DYNAMIC_SWEEP), deux niveaux de chroma par teinte.
DYNAMIC_TEMPLATE = dict(
    primary=dict(peak=0.92, floor=0.70, shift=6, cap=0.120, taper=1.10),
    secondary=dict(peak=0.60, floor=0.62, shift=4, cap=0.050, taper=1.00),
    neutral=0.012, neutralVariant=0.022)
# Clés tirées de la couleur source : primaire au ton 40 (chroma de la source, bornée au gamut),
# secondaire au même ton et chroma bornée, neutres au ton 20 et chroma fixe, toujours sur sa teinte.
DYNAMIC_KEYS = dict(keyTone=40, secondaryMaxChroma=0.04, neutralKeyTone=20, neutralKeyChroma=0.02)
DYNAMIC_SWEEP = [(h, c) for h in range(0, 360, 15) for c in (0.06, 0.16)]
DYNAMIC_PREVIEW_SEED = '#6E5A8A'   # fond d'écran d'exemple pour les maquettes (aperçu simulé)
# Couleurs sources du test de parité Kotlin (tokens_kotlin.py) : l'aperçu, plus des teintes
# franches réparties sur le cercle, dont un or très clair et un vert proche du succès.
DYNAMIC_PARITY_SEEDS = [DYNAMIC_PREVIEW_SEED, '#B3261E', '#386A20', '#0061A4', '#F4BD48', '#00696E']


def build_shared():
    return {name: ramp(k['key'], k['peak'], k['floor'], k['shift'], k['cap'], k['taper']) for name, k in SHARED.items()}


def build_palette(spec):
    r = {role: ramp(spec[role]['key'], spec[role]['peak'], spec[role]['floor'], spec[role]['shift'],
                    spec[role]['cap'], spec[role]['taper']) for role in ('primary', 'secondary')}
    # La Dynamique n'a pas de rampe d'eau à elle : son eau prend sa primaire, donc la couleur du fond d'écran.
    w = spec.get('scenery')
    r['scenery'] = ramp(w['key'], w['peak'], w['floor'], w['shift'], w['cap'], w['taper']) if w else r['primary']
    if 'tankWater' in spec:
        w = spec['tankWater']
        r['tankWater'] = ramp(w['key'], w['peak'], w['floor'], w['shift'], w['cap'], w['taper'])
    r.update({role: neutral_ramp(spec[role]['key'], spec[role]['chroma']) for role in ('neutral', 'neutralVariant')})
    return r


def dynamic_spec(seed_hex=None, hue=None, chroma=None):
    """Palette Dynamique depuis une couleur source (fond d'écran) : sa teinte, nos tons."""
    if seed_hex:
        L, chroma, H = hex_to_oklch(seed_hex)
    else:
        H = math.radians(hue)
    k = DYNAMIC_KEYS
    Lk = tone_to_oklab_l(k['keyTone'])
    key = oklch_to_hex(Lk, min(chroma, max_chroma(Lk, H)), H)
    sec = oklch_to_hex(Lk, min(chroma, k['secondaryMaxChroma']), H)
    neu = oklch_to_hex(tone_to_oklab_l(k['neutralKeyTone']), k['neutralKeyChroma'], H)
    tp = DYNAMIC_TEMPLATE
    return dict(primary=dict(key=key, **tp['primary']), secondary=dict(key=sec, **tp['secondary']),
                neutral=dict(key=neu, chroma=tp['neutral']), neutralVariant=dict(key=neu, chroma=tp['neutralVariant']))


# Mappage des rôles Material 3 (schéma de 2023, surfaces à conteneurs), ton par ton.
# onXContainer au ton 10 en clair (et non 30) : plus de contraste pour les libellés des cartes,
# lus dehors en plein soleil.
LIGHT = {
    'primary': ('primary', 40), 'onPrimary': ('primary', 100),
    'primaryContainer': ('primary', 90), 'onPrimaryContainer': ('primary', 10),
    'secondary': ('secondary', 40), 'onSecondary': ('secondary', 100),
    'secondaryContainer': ('secondary', 90), 'onSecondaryContainer': ('secondary', 10),
    'tertiary': ('tertiary', 40), 'onTertiary': ('tertiary', 100),
    'tertiaryContainer': ('tertiary', 90), 'onTertiaryContainer': ('tertiary', 10),
    'error': ('error', 40), 'onError': ('error', 100),
    'errorContainer': ('error', 90), 'onErrorContainer': ('error', 10),
    'surface': ('neutral', 98), 'surfaceDim': ('neutral', 87), 'surfaceBright': ('neutral', 98),
    'surfaceContainerLowest': ('neutral', 100), 'surfaceContainerLow': ('neutral', 96),
    'surfaceContainer': ('neutral', 94), 'surfaceContainerHigh': ('neutral', 92),
    'surfaceContainerHighest': ('neutral', 90),
    'onSurface': ('neutral', 10), 'onSurfaceVariant': ('neutralVariant', 30),
    'outline': ('neutralVariant', 50), 'outlineVariant': ('neutralVariant', 80),
    'inverseSurface': ('neutral', 20), 'inverseOnSurface': ('neutral', 95),
    'inversePrimary': ('primary', 80), 'scrim': ('neutral', 0), 'shadow': ('neutral', 0),
    # Le fond d'un écran est sa surface : un seul blanc, celui de la palette.
    'background': ('neutral', 98), 'onBackground': ('neutral', 10),
    'surfaceVariant': ('neutralVariant', 90), 'surfaceTint': ('primary', 40),
}
# Sombre « pensé pour la nuit » : fond laqué au ton 6 teinté d'eau, texte au ton 90 et non au
# blanc pur (le blanc pur éblouit dans le noir), conteneurs étagés de 4 à 22.
DARK = {
    'primary': ('primary', 80), 'onPrimary': ('primary', 20),
    'primaryContainer': ('primary', 30), 'onPrimaryContainer': ('primary', 90),
    'secondary': ('secondary', 80), 'onSecondary': ('secondary', 20),
    'secondaryContainer': ('secondary', 30), 'onSecondaryContainer': ('secondary', 90),
    'tertiary': ('tertiary', 80), 'onTertiary': ('tertiary', 20),
    'tertiaryContainer': ('tertiary', 30), 'onTertiaryContainer': ('tertiary', 90),
    'error': ('error', 80), 'onError': ('error', 20),
    'errorContainer': ('error', 30), 'onErrorContainer': ('error', 90),
    'surface': ('neutral', 6), 'surfaceDim': ('neutral', 6), 'surfaceBright': ('neutral', 24),
    'surfaceContainerLowest': ('neutral', 4), 'surfaceContainerLow': ('neutral', 10),
    'surfaceContainer': ('neutral', 12), 'surfaceContainerHigh': ('neutral', 17),
    'surfaceContainerHighest': ('neutral', 22),
    'onSurface': ('neutral', 90), 'onSurfaceVariant': ('neutralVariant', 80),
    'outline': ('neutralVariant', 60), 'outlineVariant': ('neutralVariant', 30),
    'inverseSurface': ('neutral', 90), 'inverseOnSurface': ('neutral', 20),
    'inversePrimary': ('primary', 40), 'scrim': ('neutral', 0), 'shadow': ('neutral', 0),
    'background': ('neutral', 6), 'onBackground': ('neutral', 90),
    'surfaceVariant': ('neutralVariant', 30), 'surfaceTint': ('primary', 80),
}
# Les couleurs « fixes » de Material 3 : les mêmes en clair et en sombre. Tout rôle non rempli garderait le violet de
# Material (garde ColorSchemeRolesTest).
for _base in ('primary', 'secondary', 'tertiary'):
    _cap = _base.capitalize()
    _fixed = {f'{_base}Fixed': (_base, 90), f'{_base}FixedDim': (_base, 80),
              f'on{_cap}Fixed': (_base, 10), f'on{_cap}FixedVariant': (_base, 30)}
    LIGHT.update(_fixed)
    DARK.update(_fixed)

# Tokens de domaine : même structure pour les deux modes, les mêmes dans toutes les palettes.
# « money » (or de palme) : en clair, le texte d'argent coloré prend le ton 35 (or bruni) pour
# dépasser 4,5:1 ; les grands montants restent en onSurface (7:1, chiffres critiques).
# « water » est l'eau des DONNÉES (fourchettes, courbes) : une mesure garde sa couleur partout.
DOMAIN = {
    'light': {
        'money':   {'color': ('money', 35), 'onColor': ('money', 100), 'container': ('money', 90), 'onContainer': ('money', 10)},
        'success': {'color': ('success', 40), 'onColor': ('success', 100), 'container': ('success', 90), 'onContainer': ('success', 10)},
        'attention': {'color': ('tertiary', 40), 'onColor': ('tertiary', 100), 'container': ('tertiary', 90), 'onContainer': ('tertiary', 10)},
        'water':   {'color': ('water', 50), 'band': ('water', 80), 'deep': ('water', 30)},
    },
    'dark': {
        'money':   {'color': ('money', 80), 'onColor': ('money', 20), 'container': ('money', 30), 'onContainer': ('money', 90)},
        'success': {'color': ('success', 80), 'onColor': ('success', 20), 'container': ('success', 30), 'onContainer': ('success', 90)},
        'attention': {'color': ('tertiary', 80), 'onColor': ('tertiary', 20), 'container': ('tertiary', 30), 'onContainer': ('tertiary', 90)},
        'water':   {'color': ('water', 50), 'band': ('water', 70), 'deep': ('water', 20)},
    },
}

# Le DÉCOR (ADR-016) : l'en-tête d'eau et les bacs dessinés. Il suit la palette : la rampe « scenery » est celle de la
# palette (PALETTES), les matières (bâche, béton, terre) restent communes. Les tons, eux, ne changent pas.
# L'eau des bacs prend la même rampe, sauf si la palette en donne une autre : clé « tankWater », de la même forme.
SCENERY = {
    'light': {
        'header': {'top': ('scenery', 20), 'bottom': ('scenery', 40), 'content': ('scenery', 98), 'fish': ('scenery', 6), 'light': ('scenery', 96)},
        'tank':   {'tarp': ('tarp', 40), 'concrete': ('concrete', 50), 'plastic': ('tankWater', 30), 'pond': ('earth', 40), 'cage': ('concrete', 35),
                   'shallow': ('tankWater', 70), 'depth': ('tankWater', 40), 'shine': ('tankWater', 90), 'fish': ('tankWater', 12)},
        # Le même bac, posé sur l'en-tête d'eau.
        'tankOnWater': {'tarp': ('tarp', 80), 'concrete': ('concrete', 80), 'plastic': ('tankWater', 87), 'pond': ('earth', 80), 'cage': ('concrete', 90),
                   'shallow': ('tankWater', 80), 'depth': ('tankWater', 50), 'shine': ('tankWater', 96), 'fish': ('tankWater', 12)},
    },
    'dark': {
        'header': {'top': ('scenery', 12), 'bottom': ('scenery', 30), 'content': ('scenery', 95), 'fish': ('scenery', 4), 'light': ('scenery', 90)},
        'tank':   {'tarp': ('tarp', 70), 'concrete': ('concrete', 60), 'plastic': ('tankWater', 80), 'pond': ('earth', 60), 'cage': ('concrete', 80),
                   'shallow': ('tankWater', 50), 'depth': ('tankWater', 30), 'shine': ('tankWater', 80), 'fish': ('tankWater', 6)},
        'tankOnWater': {'tarp': ('tarp', 80), 'concrete': ('concrete', 70), 'plastic': ('tankWater', 87), 'pond': ('earth', 70), 'cage': ('concrete', 90),
                   'shallow': ('tankWater', 70), 'depth': ('tankWater', 40), 'shine': ('tankWater', 90), 'fish': ('tankWater', 10)},
    },
}

# Deux eaux doivent se distinguer d'un coup d'œil, et aucune ne doit se prendre pour l'alerte (la latérite).
SCENERY_DISTINCTION = {'top': 0.04, 'bottom': 0.075}
SCENERY_ALERT_MIN = 0.05

SURFACES = ['surface', 'surfaceContainerLowest', 'surfaceContainerLow', 'surfaceContainer',
            'surfaceContainerHigh', 'surfaceContainerHighest']

AA_TEXT, AAA, NON_TEXT = 4.5, 7.0, 3.0


def resolve(ramps, mapping):
    return {role: ramps[r][t] for role, (r, t) in mapping.items()}


def checks():
    """(premier plan, fond, seuil, usage) — toutes les paires que l'interface emploie."""
    c = []
    for base in ('primary', 'secondary', 'tertiary', 'error'):
        cap = base[0].upper() + base[1:]
        c.append((f'on{cap}', base, AA_TEXT, 'libellé sur bouton plein'))
        c.append((f'on{cap}Container', f'{base}Container', AAA if base != 'error' else AA_TEXT, 'texte de carte'))
    for s in SURFACES:
        c.append(('onSurface', s, AAA, 'texte et chiffres critiques'))
        c.append(('onSurfaceVariant', s, AA_TEXT, 'texte secondaire'))
    c.append(('onBackground', 'background', AAA, 'texte sur le fond de l\'écran'))
    c.append(('onSurfaceVariant', 'surfaceVariant', AA_TEXT, 'texte secondaire'))
    for base in ('primary', 'secondary', 'tertiary'):
        cap = base.capitalize()
        for fond in (f'{base}Fixed', f'{base}FixedDim'):
            c.append((f'on{cap}Fixed', fond, AA_TEXT, 'texte sur couleur fixe'))
            c.append((f'on{cap}FixedVariant', fond, AA_TEXT, 'texte secondaire sur couleur fixe'))
    for fg in ('primary', 'tertiary', 'error'):
        for s in ('surface', 'surfaceContainerHighest'):
            c.append((fg, s, AA_TEXT, 'texte ou icône coloré'))
    c.append(('outline', 'surface', NON_TEXT, 'bordure interactive (WCAG 1.4.11)'))
    c.append(('outline', 'surfaceContainerHighest', NON_TEXT, 'bordure interactive (WCAG 1.4.11)'))
    c.append(('inverseOnSurface', 'inverseSurface', AA_TEXT, 'message éphémère (snackbar)'))
    c.append(('inversePrimary', 'inverseSurface', AA_TEXT, 'action du message éphémère'))
    for d in ('money', 'success', 'attention'):
        c.append((f'{d}.color', 'surface', AA_TEXT, f'texte {d}'))
        c.append((f'{d}.color', 'surfaceContainerHighest', AA_TEXT, f'texte {d} sur carte'))
        c.append((f'{d}.onColor', f'{d}.color', AA_TEXT, f'libellé sur pastille {d}'))
        c.append((f'{d}.onContainer', f'{d}.container', AAA, f'texte sur conteneur {d}'))
    c.append(('onSurface', 'tertiaryContainer', AAA, 'ligne « maintenant » du ruban et des tâches'))
    c.append(('onSurfaceVariant', 'tertiaryContainer', AA_TEXT, 'détail de la ligne « maintenant »'))
    c.append(('water.color', 'surface', NON_TEXT, 'niveau d\'eau du jumeau (objet graphique)'))
    c.append(('water.deep', 'water.band', NON_TEXT, 'limite de la fourchette sur le jumeau'))
    for fond in ('header.top', 'header.bottom'):
        c.append(('header.content', fond, AA_TEXT, 'texte sur l\'en-tête d\'eau'))
    for m in ('tarp', 'concrete', 'plastic', 'pond', 'cage'):
        for s in ('surface', 'surfaceContainerHighest'):
            c.append((f'tank.{m}', s, NON_TEXT, 'bord du bac dessiné (objet graphique)'))
        for fond in ('header.top', 'header.bottom'):
            c.append((f'tankOnWater.{m}', fond, NON_TEXT, 'bord du bac dessiné sur l\'en-tête d\'eau'))
    return c


def lookup(name, scheme, domain):
    if '.' in name:
        d, k = name.split('.')
        return domain[d][k]
    return scheme[name]


def kebab(n):
    return ''.join('-' + ch.lower() if ch.isupper() else ch for ch in n)


def evaluate(ramps):
    """Schémas, domaine, décor et contrôles d'une palette (rampes de la palette + rampes communes)."""
    schemes, domains, sceneries, rows = {}, {}, {}, []
    ramps = {'tankWater': ramps['scenery'], **ramps}
    for mode, mapping in (('light', LIGHT), ('dark', DARK)):
        sch = resolve(ramps, mapping)
        dom = {d: {k: ramps[r][t] for k, (r, t) in spec.items()} for d, spec in DOMAIN[mode].items()}
        scn = {d: {k: ramps[r][t] for k, (r, t) in spec.items()} for d, spec in SCENERY[mode].items()}
        schemes[mode], domains[mode], sceneries[mode] = sch, dom, scn
        for fg, bg, need, usage in checks():
            a, b = lookup(fg, sch, {**dom, **scn}), lookup(bg, sch, {**dom, **scn})
            ratio = contrast(a, b)
            rows.append((mode, fg, a, bg, b, ratio, need, ratio >= need, usage))
    return schemes, domains, sceneries, rows


SEPARATION_MIN = 0.08


def separations_of(schemes, domains):
    """Écarts entre la primaire de la palette et les teintes qui portent un sens."""
    out = []
    for mode in ('light', 'dark'):
        s, d = schemes[mode], domains[mode]
        pairs = [(('primary', s['primary']), ('success.color', d['success']['color'])),
                 (('primary', s['primary']), ('money.color', d['money']['color'])),
                 (('primary', s['primary']), ('attention.color', d['attention']['color'])),
                 (('primary', s['primary']), ('error', s['error'])),
                 (('tertiary', s['tertiary']), ('error', s['error'])),
                 (('tertiary', s['tertiary']), ('money.color', d['money']['color'])),
                 (('error', s['error']), ('money.color', d['money']['color'])),
                 (('tertiaryContainer', s['tertiaryContainer']), ('errorContainer', s['errorContainer']))]
        for (na, a), (nb, b) in pairs:
            out.append((mode, na, a, nb, b, oklab_distance(a, b)))
    return out


def main():
    shared = build_shared()
    base = json.loads((ICI / 'base.json').read_text(encoding='utf-8'))
    pal_ramps, pal_schemes, pal_sceneries, pal_rows, pal_seps, failures, domain_ref = {}, {}, {}, {}, {}, 0, None
    for name, spec in PALETTES.items():
        own = build_palette(spec)
        schemes, domains, sceneries, rows = evaluate({**own, **shared})
        if domain_ref is None:
            domain_ref = domains
        assert domains == domain_ref, 'les tokens de domaine doivent être identiques dans toutes les palettes'
        pal_ramps[name], pal_schemes[name], pal_sceneries[name], pal_rows[name] = own, schemes, sceneries, rows
        pal_seps[name] = separations_of(schemes, domains)
        failures += sum(1 for r in rows if not r[7])

    # Distinction entre palettes, par paire et par mode.
    import itertools
    distinct_rows = []
    for a, b in itertools.combinations(PALETTES, 2):
        for mode in ('light', 'dark'):
            d = {role: oklab_distance(pal_schemes[a][mode][role], pal_schemes[b][mode][role]) for role in DISTINCTION_REPORT}
            ok = all(d[role] >= need for role, need in DISTINCTION.items())
            failures += 0 if ok else 1
            distinct_rows.append((a, b, mode, d, ok))

    # Les eaux du décor : distinctes entre elles, et jamais prises pour l'alerte.
    water_rows = []
    for mode in ('light', 'dark'):
        for a, b in itertools.combinations(PALETTES, 2):
            d = {k: oklab_distance(pal_sceneries[a][mode]['header'][k], pal_sceneries[b][mode]['header'][k]) for k in SCENERY_DISTINCTION}
            water_rows.append((f'{PALETTES[a]["label"]} / {PALETTES[b]["label"]}', mode, d, all(d[k] >= v for k, v in SCENERY_DISTINCTION.items())))
        for a in PALETTES:
            d = {k: oklab_distance(pal_sceneries[a][mode]['header'][k], domain_ref[mode]['attention']['color']) for k in SCENERY_DISTINCTION}
            water_rows.append((f'{PALETTES[a]["label"]} / alerte', mode, d, min(d.values()) >= SCENERY_ALERT_MIN))
    failures += sum(1 for r in water_rows if not r[3])

    # Dynamique : balayage du cercle des teintes.
    dyn_pairs, dyn_fail, dyn_worst, dyn_min_sep = 0, [], None, None
    for hue, chroma in DYNAMIC_SWEEP:
        _, doms, _, rows = evaluate({**build_palette(dynamic_spec(hue=hue, chroma=chroma)), **shared})
        assert doms == domain_ref
        dyn_pairs += len(rows)
        for r in rows:
            if not r[7]:
                dyn_fail.append((hue, chroma) + r)
            margin = r[5] / r[6]
            if dyn_worst is None or margin < dyn_worst[0]:
                dyn_worst = (margin, hue, chroma, r)
    failures += len(dyn_fail)
    preview = build_palette(dynamic_spec(seed_hex=DYNAMIC_PREVIEW_SEED))
    preview_schemes, _, preview_sceneries, preview_rows = evaluate({**preview, **shared})
    preview_seps = separations_of(preview_schemes, domain_ref)

    tokens = {
        '$schema': 'Pisca tokens v2',
        '$generated': 'GÉNÉRÉ par docs/02-design/outils/tokens.py — ne pas modifier à la main',
        'ref': {
            'palette': {
                'shared': {n: {str(t): v for t, v in r.items()} for n, r in shared.items()},
                **{n: {role: {str(t): v for t, v in r.items()} for role, r in rs.items()} for n, rs in pal_ramps.items()},
            },
            'keys': {
                'shared': {k: v['key'] for k, v in SHARED.items()},
                **{n: {role: spec[role]['key'] for role in ('primary', 'secondary', 'neutral', 'neutralVariant', 'scenery', 'tankWater') if role in spec}
                   for n, spec in PALETTES.items()},
            },
        },
        'sys': {
            'palettes': {
                'default': DEFAULT_PALETTE,
                'order': list(PALETTES) + ['dynamic'],
                'static': {n: {'label': s['label'], 'terrain': s['terrain']} for n, s in PALETTES.items()},
                'dynamic': {'label': 'Dynamique', 'minSdk': 31,
                            'source': 'teinte et chroma de system_accent1 (primary et secondary) et system_neutral1 (neutres)',
                            'generation': 'mêmes rampes et même table de rôles que les palettes statiques ; tertiary, error et domaine communs ; le décor (scenery) prend la rampe primary',
                            'fallback': DEFAULT_PALETTE,
                            'sweep': {'hues': 24, 'chromas': [0.06, 0.16], 'pairs': dyn_pairs, 'failures': len(dyn_fail)}},
                'invariant': ['tertiary', 'error', 'sys.domain', 'sys.typeface', 'sys.typescale', 'sys.numeric', 'sys.shape', 'sys.motion'],
            },
            'color': {n: {'light': s['light'], 'dark': s['dark']} for n, s in pal_schemes.items()},
            'domain': {'light': domain_ref['light'], 'dark': domain_ref['dark']},
            # L'eau de l'en-tête et des bacs dessinés : une par palette.
            'scenery': pal_sceneries,
            # Couleurs du monogramme et du logotype : fixes (rampes communes), identiques dans toutes
            # les palettes et les deux modes. C'est la marque, pas l'habillage de l'interface.
            'brand': {'mark': shared['tertiary'][40], 'onMark': shared['money'][98], 'gold': shared['money'][80],
                      'deepWater': shared['water'][20], 'water': shared['water'][50], 'foam': shared['water'][90],
                      # Les silures de l'ouverture (ADR-016), dans la même eau.
                      'fishShadow': shared['water'][4], 'fishFin': shared['water'][12], 'fishEdge': shared['water'][17],
                      'fishBack': shared['water'][40], 'fishBarbel': shared['water'][70]},
            'roleMapping': {'light': {k: f'{r}{t}' for k, (r, t) in LIGHT.items()},
                            'dark': {k: f'{r}{t}' for k, (r, t) in DARK.items()}},
            **base['sys']},
        'comp': base['comp'],
    }
    (DESIGN / 'tokens.json').write_text(json.dumps(tokens, ensure_ascii=False, indent=2) + '\n', encoding='utf-8')
    export_css(tokens, preview_schemes, preview_sceneries)
    samples = [(seed, *evaluate({**build_palette(dynamic_spec(seed_hex=seed)), **shared})[0:3:2]) for seed in DYNAMIC_PARITY_SEEDS]
    export_kotlin(tokens, shared, pal_ramps, LIGHT, DARK, SCENERY, DYNAMIC_TEMPLATE, DYNAMIC_KEYS, TONES, samples,
                  checks(), DYNAMIC_PREVIEW_SEED)

    total = sum(len(r) for r in pal_rows.values())
    lines = ['# Contrastes vérifiés', '',
             '> GÉNÉRÉ par `docs/02-design/outils/tokens.py`. Ratio WCAG 2.x calculé sur les valeurs hexadécimales livrées.',
             '> Seuils : 4,5 texte (AA), 7 chiffres critiques et texte de carte (AAA), 3 objets graphiques et bordures (WCAG 1.4.11).',
             f'> Séparation (ΔE_ok, informative, comme au lot 1) : sous {SEPARATION_MIN:g}, deux aplats voisins se confondent facilement. La couleur ne porte jamais seule l’information (ENF-5.6). La dernière colonne du sommaire donne, pour chaque palette, l’écart minimal entre sa primaire et une teinte qui porte un sens.', '',
             f'**{len(PALETTES)} palettes statiques : {total} paires. Dynamique : {dyn_pairs} paires simulées sur {len(DYNAMIC_SWEEP)} couleurs sources. '
             f'{failures} échec(s) au total.**', '',
             '## Sommaire', '', '| Palette | Paires | Échecs | Plus petite marge | Primaire ↔ teintes de sens, ΔE_ok min |', '|---|---:|---:|---|---:|']
    for n, rows in pal_rows.items():
        w = min(rows, key=lambda r: r[5] / r[6])
        lines.append(f'| {PALETTES[n]["label"]} | {len(rows)} | {sum(1 for r in rows if not r[7])} | '
                     f'{w[0]} `{w[1]}` sur `{w[3]}` : {w[5]:.2f} pour {w[6]:g} | {min(s[5] for s in pal_seps[n] if s[1] == 'primary'):.3f} |')
    m, h, c, r = dyn_worst
    lines.append(f'| Dynamique (simulée) | {dyn_pairs} | {len(dyn_fail)} | {r[0]} `{r[1]}` sur `{r[3]}` : {r[5]:.2f} pour {r[6]:g} '
                 f'(teinte {h}°, chroma {c}) | voir la note |')
    need_txt = ' et '.join(f'`{k}` ≥ {v:g}' for k, v in DISTINCTION.items())
    lines += ['', '## Différences entre palettes', '',
              f'Deux palettes doivent se distinguer d\'un coup d\'œil, en clair comme en sombre. Contrôle bloquant : {need_txt} (ΔE_ok), pour chaque paire et chaque mode.', '',
              '| Palettes | Mode | ' + ' | '.join(f'`{r}`' for r in DISTINCTION_REPORT) + ' | Verdict |',
              '|---|---|' + '---:|' * len(DISTINCTION_REPORT) + '---|']
    for a, b, mode, d, ok in distinct_rows:
        lines.append(f'| {PALETTES[a]["label"]} / {PALETTES[b]["label"]} | {mode} | ' + ' | '.join(f'{d[r]:.3f}' for r in DISTINCTION_REPORT)
                     + f' | {"OK" if ok else "**ÉCHEC**"} |')
    lines += ['', '## Différences entre eaux', '',
              f'L\'en-tête d\'eau suit la palette (V5a). Contrôle bloquant : entre deux palettes, `header.top` ≥ {SCENERY_DISTINCTION["top"]:g} et `header.bottom` ≥ {SCENERY_DISTINCTION["bottom"]:g} (ΔE_ok) ; '
              f'entre une eau et la couleur d\'alerte (`attention.color`), ≥ {SCENERY_ALERT_MIN:g}.', '',
              '| Eaux | Mode | `header.top` | `header.bottom` | Verdict |', '|---|---|---:|---:|---|']
    lines += [f'| {n} | {mode} | {d["top"]:.3f} | {d["bottom"]:.3f} | {"OK" if ok else "**ÉCHEC**"} |' for n, mode, d, ok in water_rows]
    lines += ['', '**Dynamique.** Les contrastes ne dépendent que de la luminance, donc du ton : la teinte du fond d\'écran ne les change pas. '
              'Le balayage le vérifie sur 24 teintes × 2 chromas. La séparation, elle, dépend de la teinte : un fond d\'écran vert '
              'rapproche la primaire du succès. C\'est accepté parce que la couleur ne porte jamais seule l\'information (ENF-5.6) ; '
              'la séparation n\'est donc pas une condition pour la Dynamique.', '']
    for n, rows in pal_rows.items():
        lines += [f'## {PALETTES[n]["label"]}', '', f'*{PALETTES[n]["terrain"]}.*', '',
                  '| Mode | Premier plan | Fond | Ratio | Seuil | Verdict | Usage |', '|---|---|---|---:|---:|---|---|']
        for mode, fg, a, bg, b, ratio, need, ok, usage in rows:
            lines.append(f'| {mode} | `{fg}` {a} | `{bg}` {b} | {ratio:.2f} | {need:g} | {"OK" if ok else "**ÉCHEC**"} | {usage} |')
        lines += ['', f'Séparation ({PALETTES[n]["label"]})', '', '| Mode | A | B | ΔE_ok | Note |', '|---|---|---|---:|---|']
        for mode, na, a, nb, b, dist in pal_seps[n]:
            lines.append(f'| {mode} | `{na}` {a} | `{nb}` {b} | {dist:.3f} | {"—" if dist >= SEPARATION_MIN else "à surveiller"} |')
        lines.append('')
    lines += [f'## Aperçu Dynamique des maquettes (fond d\'écran d\'exemple {DYNAMIC_PREVIEW_SEED})', '',
              f'{len(preview_rows)} paires, {sum(1 for r in preview_rows if not r[7])} échec(s). '
              f'Primaire ↔ teintes de sens, ΔE_ok min : {min(s[5] for s in preview_seps if s[1] == 'primary'):.3f}.', '']
    (DESIGN / 'contrastes.md').write_text('\n'.join(lines) + '\n', encoding='utf-8')

    print(f'{len(PALETTES)} palettes, {total} paires ; Dynamique {dyn_pairs} paires ; {failures} échec(s)')
    for n, rows in pal_rows.items():
        for r in rows:
            if not r[7]:
                print('ÉCHEC', n, r[0], r[1], r[2], 'sur', r[3], r[4], f'{r[5]:.2f} < {r[6]}')
        for s in pal_seps[n]:
            if s[5] < SEPARATION_MIN:
                print('séparation à surveiller', n, s[0], s[1], s[3], f'{s[5]:.3f}')
        print(n, 'séparation min', f'{min(s[5] for s in pal_seps[n] if s[1] == 'primary'):.3f}')
    for a, b, mode, d, ok in distinct_rows:
        if not ok:
            print('DISTINCTION insuffisante', a, b, mode, {k: round(v, 3) for k, v in d.items()})
    for n, mode, d, ok in water_rows:
        if not ok:
            print('EAUX trop proches', n, mode, {k: round(v, 3) for k, v in d.items()})
    for f in dyn_fail[:10]:
        print('ÉCHEC dynamique', f[:2], f[2:6], f'{f[7]:.2f} < {f[8]}')
    print('dynamique marge min', f'{dyn_worst[0]:.3f}', dyn_worst[1:3], dyn_worst[3][:2], dyn_worst[3][3])
    return 1 if failures else 0


def spring_curve(damping, stiffness, samples=48):
    """Courbe CSS `linear()` d'un ressort de masse 1, et sa durée d'établissement (ms).

    Les maquettes HTML jouent ainsi les vrais tokens de mouvement, pas une courbe de Bézier
    approchée : x(t) = 1 - e^(-ζω t)(cos ω_d t + ζω/ω_d sin ω_d t), et x(t) = 1 - e^(-ω t)(1 + ω t)
    au cas critique (ζ = 1).
    """
    w0, z = math.sqrt(stiffness), damping

    def x(t):
        if z < 1:
            wd = w0 * math.sqrt(1 - z * z)
            return 1 - math.exp(-z * w0 * t) * (math.cos(wd * t) + z * w0 / wd * math.sin(wd * t))
        return 1 - math.exp(-w0 * t) * (1 + w0 * t)

    t, dt, settle = 0.0, 0.0005, 0.0
    while t < 5:
        if abs(1 - x(t)) > 0.002:
            settle = t
        t += dt
    settle = max(settle, 0.05)
    pts = ', '.join(f'{x(settle * i / samples):.4f}' for i in range(samples + 1))
    return f'linear({pts})', round(settle * 1000)


def export_css(tokens, preview, preview_scenery):
    """directions/commun/tokens.css : les mêmes tokens, en variables CSS, pour les maquettes.

    [data-theme] porte le domaine (invariant) et la palette par défaut ; [data-palette] sur le même
    élément remplace les rôles et le décor (--s-…) de la palette. « dynamic » est l'aperçu simulé des maquettes.
    """
    def decor(spec):
        return [f'  --s-{kebab(d)}-{kebab(k)}: {v};' for d, tons in spec.items() for k, v in tons.items()]

    out = ['/* GÉNÉRÉ par docs/02-design/outils/tokens.py depuis tokens.json : ne pas modifier à la main. */']
    default = tokens['sys']['palettes']['default']
    for mode in ('light', 'dark'):
        out.append(f'[data-theme="{mode}"] {{')
        out.append(f'  color-scheme: {mode};')
        for role, v in tokens['sys']['color'][default][mode].items():
            out.append(f'  --c-{kebab(role)}: {v};')
        for d, spec in tokens['sys']['domain'][mode].items():
            for k, v in spec.items():
                out.append(f'  --d-{d}-{kebab(k)}: {v};')
        out += decor(tokens['sys']['scenery'][default][mode])
        out.append(f'  --shadow: {"0 1px 2px rgba(0,0,0,.08), 0 4px 12px rgba(16,40,38,.10)" if mode == "light" else "none"};')
        out.append('}')
    palettes = dict(tokens['sys']['color'])
    palettes['dynamic'] = preview
    sceneries = {**tokens['sys']['scenery'], 'dynamic': preview_scenery}
    for name, modes in palettes.items():
        for mode in ('light', 'dark'):
            out.append(f'[data-theme="{mode}"][data-palette="{kebab(name)}"] {{')
            for role, v in modes[mode].items():
                out.append(f'  --c-{kebab(role)}: {v};')
            out += decor(sceneries[name][mode])
            out.append('}')
    out.append(':root {')
    for k, v in tokens['sys']['shape'].items():
        if not k.startswith('$'):
            out.append(f'  --shape-{kebab(k)}: {"999px" if k == "full" else str(v) + "px"};')
    for k, v in tokens['sys']['spacing'].items():
        out.append(f'  --sp-{k}: {v}px;')
    for k, v in tokens['sys']['stroke'].items():
        if not k.startswith('$'):
            out.append(f'  --stroke-{kebab(k)}: {v}px;')
    for k, v in tokens['sys']['motion']['spring'].items():
        curve, ms = spring_curve(v['damping'], v['stiffness'])
        out.append(f'  --ease-{kebab(k)}: {curve};')
        out.append(f'  --dur-{kebab(k)}: {ms}ms;')
    for k, v in tokens['sys']['motion']['standardSpring'].items():
        curve, ms = spring_curve(v['damping'], v['stiffness'])
        out.append(f'  --ease-std-{kebab(k)}: {curve};')
        out.append(f'  --dur-std-{kebab(k)}: {ms}ms;')
    for k, v in tokens['sys']['brand'].items():
        out.append(f'  --brand-{kebab(k)}: {v};')
    for k, v in tokens['sys']['motion']['choreography'].items():
        if k.startswith('$'):
            continue
        unit = 'ms' if k.endswith('Ms') else 'px' if k.endswith('Dp') else ''
        out.append(f'  --ch-{kebab(k)}: {v}{unit};')
    for name, comp in tokens.get('comp', {}).items():
        for k, v in comp.items():
            if k.startswith('$') or isinstance(v, (dict, list)):
                continue
            if isinstance(v, str):
                out.append(f'  --comp-{kebab(name)}-{kebab(k)}: var(--shape-{kebab(v)});')
            else:
                # Un rapport ou une opacité n'a pas d'unité ; seules les tailles entières sont des px.
                unitless = isinstance(v, float) or any(w in k.lower() for w in ('opacity', 'aspect', 'lanes', 'minutes', 'ratio', 'labels', 'columns'))
                out.append(f'  --comp-{kebab(name)}-{kebab(k)}: {v}{"" if unitless else "px"};')
    faces = tokens['sys']['typeface']
    # Les rôles typographiques sont redéclarés sur chaque conteneur [data-police] : une variable
    # qui en cite une autre se résout là où elle est déclarée, et la police comme la taille du
    # texte (--text-scale) changent sur le conteneur, pas sur :root.
    out.append('}')
    out.append(':root, [data-police] {')
    for k, v in tokens['sys']['typescale'].items():
        if k.startswith('$'):
            continue
        fam = 'var(--font-display)' if v['font'] == 'display' else 'var(--font-text)'
        out.append(f'  --ts-{kebab(k)}: {v["weight"]} calc({v["size"]}px * var(--text-scale, 1))/calc({v["line"]}px * var(--text-scale, 1)) {fam};')
        out.append(f'  --ts-{kebab(k)}-tracking: {v["tracking"]}px;')
    tp = tokens['sys']['typePairings']
    fb = f'{faces["text"]["fallback"]}, sans-serif'
    out.append(f'  --font-display: "{faces["display"]["family"]}", {fb};')
    out.append(f'  --font-text: "{faces["text"]["family"]}", {fb};')
    out.append('  --font-num: var(--font-display);')
    out.append('}')
    # Accords typographiques : un attribut data-police sur le conteneur change les trois faces.
    for pid in tp['order']:
        pr = tp[pid]
        out.append(f'[data-police="{pid}"] {{ --font-display: "{pr["display"]}", {fb}; --font-text: "{pr["text"]}", {fb}; --font-num: var(--font-{pr["num"]}); }}')
    target = DESIGN / 'directions' / 'commun' / 'tokens.css'
    target.parent.mkdir(parents=True, exist_ok=True)
    target.write_text('\n'.join(out) + '\n', encoding='utf-8')
    # La liste des palettes pour le sélecteur des maquettes (mêmes noms que tokens.json).
    pals = tokens['sys']['palettes']
    meta = [{'id': kebab(n), 'label': s['label'], 'terrain': s['terrain']} for n, s in pals['static'].items()]
    meta.append({'id': 'dynamic', 'label': pals['dynamic']['label'], 'terrain': "Les couleurs de ton fond d'écran",
                 'minSdk': pals['dynamic']['minSdk']})
    js = ('/* GÉNÉRÉ par docs/02-design/outils/tokens.py : ne pas modifier à la main. */\n'
          f'window.PISCA_PALETTES = {json.dumps({"default": kebab(pals["default"]), "list": meta}, ensure_ascii=False)};\n'
          f'window.PISCA_TYPE = {json.dumps({"default": tp["default"], "list": [dict(id=i, **tp[i]) for i in tp["order"]], "textScale": tokens["sys"]["textScale"]}, ensure_ascii=False)};\n')
    (target.parent / 'palettes.js').write_text(js, encoding='utf-8')
    # Le mouvement pour les animations dessinées (canvas) des maquettes : mêmes ressorts que Compose.
    mo = tokens['sys']['motion']
    motion = {'spring': mo['spring'], 'standardSpring': mo['standardSpring'], 'splash': mo['splash'], 'goutte': mo['goutte'], 'choreography': mo['choreography'],
              'haptics': mo['haptics'], 'brand': tokens['sys']['brand']}
    js = ('/* GÉNÉRÉ par docs/02-design/outils/tokens.py : ne pas modifier à la main. */\n'
          f'window.PISCA_MOTION = {json.dumps(motion, ensure_ascii=False)};\n')
    (target.parent / 'motion.js').write_text(js, encoding='utf-8')


if __name__ == '__main__':
    sys.exit(main())
