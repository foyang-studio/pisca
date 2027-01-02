"""Écrit les tokens de Pisca en Kotlin, pour core:designsystem (appelé par tokens.py).

Les fichiers produits sont versionnés. Le job « Packs et tokens » relance tokens.py et échoue
s'ils diffèrent : un token ne se change que dans base.json ou dans le générateur, jamais à la main.

Sortie (package tech.foyang.pisca.core.designsystem.tokens) :
- commonMain : palettes et schémas de couleurs, domaine, marque, table des rôles et paramètres de
  la Dynamique, dimensions, formes, échelle typographique, taille du texte, mouvement, composants ;
- commonTest : les rampes des palettes statiques, des schémas dynamiques calculés ici pour
  quelques couleurs sources, et la liste des paires de contraste. Le test de parité vérifie que
  le générateur porté en Kotlin rend exactement les mêmes couleurs que ce script.

Le code produit respecte ktlint (style officiel) : Spotless le vérifie comme le reste.
"""
import pathlib

RACINE = pathlib.Path(__file__).resolve().parents[3]
PAQUET = 'tech.foyang.pisca.core.designsystem.tokens'
CHEMIN = 'core/designsystem/src/{}/kotlin/tech/foyang/pisca/core/designsystem/tokens'
ENTETE = '// GÉNÉRÉ par docs/02-design/outils/tokens.py depuis tokens.json : ne pas modifier à la main.\n'

# Clés de composants qui ne sont pas des dimensions.
COMP_INT = {'lanes', 'laneGapMinutes', 'axisLabels', 'axisLabelsLarge', 'referenceWidthCm', 'referenceDepthCm', 'rays', 'waves', 'columns'}

# Les tokens de domaine qui ne sont pas un rôle (couleur, conteneur et leurs textes) : leur classe Kotlin.
DOMAINE_A_PART = {'water': 'PiscaWaterColors'}
DECOR = {'header': 'PiscaHeaderColors', 'tank': 'PiscaTankColors', 'tankOnWater': 'PiscaTankColors'}


def pascal(n):
    return n[0].upper() + n[1:]


def screaming(n):
    out = ''
    for ch in n:
        out += ('_' + ch) if ch.isupper() else ch.upper()
    return out


def color(h):
    return f'Color(0xFF{h.lstrip("#").upper()})'


def num(v):
    """Littéral Kotlin Float."""
    s = repr(float(v))
    return f'{s}f'


def dbl(v):
    return repr(float(v))


def fichier(source_set, nom, imports, corps):
    dossier = RACINE / CHEMIN.format(source_set)
    dossier.mkdir(parents=True, exist_ok=True)
    texte = ENTETE + f'package {PAQUET}\n\n'
    if imports:
        texte += ''.join(f'import {i}\n' for i in sorted(imports)) + '\n'
    texte += corps.rstrip('\n') + '\n'
    (dossier / f'{nom}.kt').write_text(texte, encoding='utf-8')
    return dossier / f'{nom}.kt'


def scheme_call(fn, roles, indent='    '):
    lignes = [f'{indent}{fn}(']
    for role, h in roles.items():
        if role == 'shadow':
            continue  # pas de paramètre « shadow » dans ColorScheme : l'ombre douce n'existe pas (tokens.md)
        lignes.append(f'{indent}    {role} = {color(h)},')
    lignes.append(f'{indent})')
    return '\n'.join(lignes)


# ─────────────────────────────────────────────────────────────────────────────
#  Couleurs
# ─────────────────────────────────────────────────────────────────────────────

def palettes(tokens):
    pals = tokens['sys']['palettes']
    noms = [pascal(n) for n in pals['order']]
    corps = '/** Les palettes, dans l\'ordre du sélecteur (tokens.md §2.4). Le choix est enregistré par appareil. */\n'
    corps += 'public enum class PiscaPalette {\n'
    corps += ''.join(f'    {n},\n' for n in noms[:-1]) + f'    {noms[-1]},\n' + '    ;\n\n'
    corps += '    public companion object {\n'
    corps += f'        /** La palette appliquée par défaut, et à la place de la Dynamique quand l\'appareil ne la permet pas. */\n'
    corps += f'        public val Default: PiscaPalette = {pascal(pals["default"])}\n'
    corps += '    }\n}\n'
    return fichier('commonMain', 'PiscaPalette', [], corps)


def schemas(tokens):
    corps = ''
    for nom, modes in tokens['sys']['color'].items():
        for mode, fn in (('light', 'lightColorScheme'), ('dark', 'darkColorScheme')):
            corps += f'internal val {nom}{pascal(mode)}: ColorScheme =\n{scheme_call(fn, modes[mode])}\n\n'
    corps += '/** Schéma statique d\'une palette (la Dynamique se calcule, voir DynamicColorTokens). */\n'
    corps += 'internal fun staticColorScheme(\n    palette: PiscaPalette,\n    dark: Boolean,\n): ColorScheme =\n'
    corps += '    when (palette) {\n'
    for nom in tokens['sys']['color']:
        corps += f'        PiscaPalette.{pascal(nom)} -> if (dark) {nom}Dark else {nom}Light\n'
    defaut = tokens['sys']['palettes']['default']
    corps += f'        PiscaPalette.Dynamic -> if (dark) {defaut}Dark else {defaut}Light\n'
    corps += '    }\n'
    imports = ['androidx.compose.material3.ColorScheme', 'androidx.compose.material3.darkColorScheme',
               'androidx.compose.material3.lightColorScheme', 'androidx.compose.ui.graphics.Color']
    return fichier('commonMain', 'ColorSchemeTokens', imports, corps)


def domaine(tokens):
    corps = ''
    for mode, dom in tokens['sys']['domain'].items():
        corps += f'internal val domain{pascal(mode)}: PiscaDomainColors =\n    PiscaDomainColors(\n'
        for d, spec in dom.items():
            if d in DOMAINE_A_PART:
                corps += f'        {d} =\n            {DOMAINE_A_PART[d]}(\n'
                corps += ''.join(f'                {k} = {color(v)},\n' for k, v in spec.items())
                corps += '            ),\n'
            else:
                corps += f'        {d} =\n            PiscaDomainRole(\n'
                corps += ''.join(f'                {k} = {color(v)},\n' for k, v in spec.items())
                corps += '            ),\n'
        corps += '    )\n\n'
    b = tokens['sys']['brand']
    corps += '/** Couleurs du monogramme et du logotype : fixes dans toutes les palettes et les deux modes. */\n'
    corps += 'internal object BrandColorTokens {\n'
    corps += ''.join(f'    val {k}: Color = {color(v)}\n' for k, v in b.items())
    corps += '}\n'
    imports = ['androidx.compose.ui.graphics.Color', 'tech.foyang.pisca.core.designsystem.color.PiscaDomainColors',
               'tech.foyang.pisca.core.designsystem.color.PiscaDomainRole',
               'tech.foyang.pisca.core.designsystem.color.PiscaWaterColors']
    return fichier('commonMain', 'DomainColorTokens', imports, corps)


def decor(tokens, shared, scenery):
    """Le décor de chaque palette, et la même table depuis une rampe d'eau, pour la Dynamique."""
    corps = ''
    for nom, modes in tokens['sys']['scenery'].items():
        for mode, groupes in modes.items():
            corps += f'internal val {nom}Scenery{pascal(mode)}: PiscaSceneryColors =\n    PiscaSceneryColors(\n'
            for g, tons in groupes.items():
                corps += f'        {g} =\n            {DECOR[g]}(\n'
                corps += ''.join(f'                {k} = {color(v)},\n' for k, v in tons.items()) + '            ),\n'
            corps += '    )\n\n'
    defaut = tokens['sys']['palettes']['default']
    corps += '/** Décor d\'une palette statique (celui de la Dynamique se calcule, voir [sceneryFromRamp]). */\n'
    corps += 'internal fun staticScenery(\n    palette: PiscaPalette,\n    dark: Boolean,\n): PiscaSceneryColors =\n    when (palette) {\n'
    for nom in tokens['sys']['scenery']:
        corps += f'        PiscaPalette.{pascal(nom)} -> if (dark) {nom}SceneryDark else {nom}SceneryLight\n'
    corps += f'        PiscaPalette.Dynamic -> if (dark) {defaut}SceneryDark else {defaut}SceneryLight\n    }}\n\n'
    corps += '/** Le décor depuis une rampe d\'eau : les tons sont ceux des palettes statiques, les matières sont communes. */\n'
    corps += 'internal fun sceneryFromRamp(\n    dark: Boolean,\n    water: (Int) -> Color,\n    tankWater: (Int) -> Color = water,\n'
    corps += '): PiscaSceneryColors = if (dark) darkSceneryFromRamp(water, tankWater) else lightSceneryFromRamp(water, tankWater)\n\n'
    sources = {'scenery': 'water({})', 'tankWater': 'tankWater({})'}
    for mode, groupes in scenery.items():
        corps += f'private fun {mode}SceneryFromRamp(\n    water: (Int) -> Color,\n    tankWater: (Int) -> Color,\n): PiscaSceneryColors =\n    PiscaSceneryColors(\n'
        for g, tons in groupes.items():
            corps += f'        {g} =\n            {DECOR[g]}(\n'
            corps += ''.join(f'                {k} = {sources[r].format(t) if r in sources else color(shared[r][t])},\n' for k, (r, t) in tons.items())
            corps += '            ),\n'
        corps += '    )\n\n'
    imports = ['androidx.compose.ui.graphics.Color'] + [f'tech.foyang.pisca.core.designsystem.color.{c}'
               for c in ('PiscaHeaderColors', 'PiscaSceneryColors', 'PiscaTankColors')]
    return fichier('commonMain', 'SceneryColorTokens', imports, corps.rstrip('\n') + '\n')


def dynamique(tokens, shared, light, dark, template, keys, tones, preview_seed):
    """Table des rôles, rampes communes et paramètres du générateur, pour la Dynamique."""
    rampes_utiles = sorted({r for r, _ in light.values()} | {r for r, _ in dark.values()})
    corps = '/** Les rampes qu\'un schéma lit. tertiary et error sont communes ; les autres viennent de la couleur source. */\n'
    corps += 'internal enum class RampName {\n' + ''.join(f'    {pascal(r)},\n' for r in rampes_utiles) + '}\n\n'
    corps += '/** Tons Material (L* CIELAB) de chaque rampe. */\n'
    corps += 'internal val rampTones: List<Int> =\n    listOf(\n'
    corps += ''.join(f'        {t},\n' for t in tones) + '    )\n\n'
    for nom in ('tertiary', 'error'):
        corps += f'internal val shared{pascal(nom)}Ramp: Map<Int, Color> =\n    mapOf(\n'
        corps += ''.join(f'        {t} to {color(h)},\n' for t, h in shared[nom].items()) + '    )\n\n'
    corps += '/** Table des rôles (schéma Material 3 de 2023), commune à toutes les palettes. */\n'
    corps += 'internal fun schemeFromRamps(\n    dark: Boolean,\n    tone: (RampName, Int) -> Color,\n'
    corps += '): ColorScheme = if (dark) darkSchemeFromRamps(tone) else lightSchemeFromRamps(tone)\n\n'
    for mode, table in (('light', light), ('dark', dark)):
        corps += f'private fun {mode}SchemeFromRamps(tone: (RampName, Int) -> Color): ColorScheme =\n    {mode}ColorScheme(\n'
        corps += ''.join(f'        {k} = tone(RampName.{pascal(r)}, {t}),\n' for k, (r, t) in table.items() if k != 'shadow')
        corps += '    )\n\n'
    dyn = tokens['sys']['palettes']['dynamic']
    corps += '/** Paramètres du générateur pour la Dynamique (tokens.py, DYNAMIC_TEMPLATE et DYNAMIC_KEYS). */\n'
    corps += 'internal object DynamicColorTokens {\n'
    corps += f'    const val MIN_SDK: Int = {dyn["minSdk"]}\n'
    for k, v in keys.items():
        corps += f'    const val {screaming(k)}: {"Int" if isinstance(v, int) else "Double"} = {v if isinstance(v, int) else dbl(v)}\n'
    corps += '\n    /** Fond d\'écran d\'exemple des maquettes : la galerie et les tests d\'image simulent la Dynamique avec lui. */\n'
    corps += f'    val previewSeed: Color = {color(preview_seed)}\n\n'
    corps += f'    const val NEUTRAL_CHROMA: Double = {dbl(template["neutral"])}\n'
    corps += f'    const val NEUTRAL_VARIANT_CHROMA: Double = {dbl(template["neutralVariant"])}\n'
    for role in ('primary', 'secondary'):
        t = template[role]
        corps += (f'    val {role}: RampSpec = RampSpec(peak = {dbl(t["peak"])}, floor = {dbl(t["floor"])}, '
                  f'shiftDegrees = {dbl(t["shift"])}, cap = {dbl(t["cap"])}, taper = {dbl(t["taper"])})\n')
    corps += '}\n'
    imports = ['androidx.compose.material3.ColorScheme', 'androidx.compose.material3.darkColorScheme',
               'androidx.compose.material3.lightColorScheme', 'androidx.compose.ui.graphics.Color',
               'tech.foyang.pisca.core.designsystem.color.RampSpec']
    return fichier('commonMain', 'DynamicColorTokens', imports, corps)


# ─────────────────────────────────────────────────────────────────────────────
#  Dimensions, formes, typographie, mouvement, composants
# ─────────────────────────────────────────────────────────────────────────────

def dimensions(tokens):
    s = tokens['sys']
    corps = '/** Espacements (grille de 4). */\npublic object PiscaSpacing {\n'
    corps += ''.join(f'    public val space{k}: Dp = {v}.dp\n' for k, v in s['spacing'].items())
    corps += '}\n\n/** Élévations. La profondeur se dit par la teinte de surface. */\npublic object PiscaElevation {\n'
    corps += ''.join(f'    public val {k}: Dp = {v}.dp\n' for k, v in s['elevation'].items() if not k.startswith('$'))
    corps += '}\n\n/** Épaisseurs de trait partagées par plusieurs composants. */\npublic object PiscaStroke {\n'
    corps += ''.join(f'    public val {k}: Dp = {v}.dp\n' for k, v in s['stroke'].items() if not k.startswith('$'))
    lay = s['layout']
    corps += '}\n\n/** Mise en page adaptative. */\npublic object PiscaLayout {\n'
    corps += ''.join(f'    public val margin{pascal(k)}: Dp = {v}.dp\n' for k, v in lay['margin'].items())
    corps += ''.join(f'    public val breakpoint{pascal(k)}: Dp = {v}.dp\n' for k, v in lay['breakpoints'].items())
    corps += f'    public val touchTargetMin: Dp = {lay["touchTarget"]["min"]}.dp\n'
    corps += f'\n    /** ENF-5.2 : 56 dp pour Nourri, Mort et l\'appétit. */\n'
    corps += f'    public val touchTargetCritical: Dp = {lay["touchTarget"]["critical"]}.dp\n'
    corps += f'    public val proseMaxWidth: Dp = {lay["proseMaxWidth"]}.dp\n'
    corps += f'\n    /** La largeur où un contenu passe sur deux colonnes. */\n    public val columnsFrom: Dp = {lay["columnsFrom"]}.dp\n'
    bar = lay['sideBar']
    corps += f'\n    /** La barre passe à gauche dès cette largeur de fenêtre... */\n    public val sideBarFrom: Dp = {bar["from"]}.dp\n'
    corps += f'\n    /** ... ou sous cette hauteur, si la fenêtre fait au moins [sideBarMinWidth] de large (ADR-017). */\n'
    corps += f'    public val sideBarBelowHeight: Dp = {bar["belowHeight"]}.dp\n    public val sideBarMinWidth: Dp = {bar["minWidth"]}.dp\n'
    corps += '}\n'
    return fichier('commonMain', 'DimensionTokens', ['androidx.compose.ui.unit.Dp', 'androidx.compose.ui.unit.dp'], corps)


def formes(tokens):
    sh = {k: v for k, v in tokens['sys']['shape'].items() if not k.startswith('$')}
    corps = '/** Échelle des formes de Material 3 Expressive. Un rayon nul pour [Full] : la pilule. */\n'
    corps += 'public enum class PiscaShapeToken(\n    public val radius: Dp?,\n) {\n'
    for k, v in sh.items():
        corps += f'    {pascal(k)}({"null" if isinstance(v, str) else f"{v}.dp"}),\n'
    corps += '}\n'
    return fichier('commonMain', 'PiscaShapeToken', ['androidx.compose.ui.unit.Dp', 'androidx.compose.ui.unit.dp'], corps)


def type_token(spec):
    return (f'TypeToken(font = FontRole.{pascal(spec["font"])}, weight = {spec["weight"]}, size = {spec["size"]}, '
            f'line = {spec["line"]}, tracking = {num(spec["tracking"])}, tabular = {"true" if "tnum" in spec.get("features", []) else "false"})')


def typographie(tokens):
    s = tokens['sys']
    corps = '/** Échelle typographique (tailles en sp). */\ninternal object TypeScaleTokens {\n'
    corps += ''.join(f'    val {k}: TypeToken =\n        {type_token(v)}\n' for k, v in s['typescale'].items())
    corps += '}\n\n/** Chiffres, nommés par importance. Tous en chiffres tabulaires. */\ninternal object NumericTokens {\n'
    corps += ''.join(f'    val {k}: TypeToken =\n        {type_token(v)}\n' for k, v in s['numeric'].items() if not k.startswith('$'))
    ts = s['textScale']
    corps += '}\n\n/** Taille du texte dans l\'app, multipliée par la taille système ; publique pour les previews à 200 % des autres modules. */\npublic object TextScaleTokens {\n'
    corps += f'    public const val DEFAULT: Float = {num(ts["default"])}\n'
    corps += f'    public const val MAX_COMBINED: Float = {num(ts["maxCombined"])}\n'
    corps += '\n    /** Au-delà de cette taille cumulée, deux cartes côte à côte coupent leurs mots : une par ligne. */\n'
    corps += f'    internal const val SINGLE_COLUMN: Float = {num(ts["singleColumn"])}\n'
    corps += '    internal val steps: List<Float> = listOf(' + ', '.join(num(v) for v in ts['steps']) + ')\n'
    corps += '}\n'
    imports = ['tech.foyang.pisca.core.designsystem.type.FontRole', 'tech.foyang.pisca.core.designsystem.type.TypeToken']
    return fichier('commonMain', 'TypeTokens', imports, corps)


def radical(famille):
    """Nom de fichier d'une famille : « Atkinson Hyperlegible Next » → atkinson_hyperlegible_next."""
    return famille.lower().replace(' ', '_')


def graisses_par_face(tokens):
    """{famille: [graisses]} : ce que chaque police porte, selon la règle de TypeToken.toTextStyle.

    Un style « text » prend la face du texte ; un style « display » à chiffres tabulaires prend la face
    des chiffres de l'accord ; les autres styles « display » prennent la face d'affichage. Lu aussi par
    polices.py : les fichiers embarqués et le code qui les charge viennent de la même liste.
    """
    s = tokens['sys']
    tp = s['typePairings']
    par_face = {}
    for n in tp['order']:
        a = tp[n]
        face_num = a['display'] if a['num'] == 'display' else a['text']
        for groupe in ('typescale', 'numeric'):
            for k, v in s[groupe].items():
                if k.startswith('$'):
                    continue
                if v['font'] == 'text':
                    face = a['text']
                elif 'tnum' in v.get('features', []):
                    face = face_num
                else:
                    face = a['display']
                par_face.setdefault(face, set()).add(v['weight'])
    return {f: sorted(w) for f, w in par_face.items()}


def polices(tokens):
    faces = graisses_par_face(tokens)
    corps = '/**\n * Les polices embarquées : une instance statique par famille et par graisse que l\'échelle lui demande\n'
    corps += ' * (fichiers produits par docs/02-design/outils/polices.py). Statiques, et non variables, pour qu\'Android 7\n'
    corps += ' * (API 24 et 25), qui ignore les réglages de variation, rende les mêmes graisses que les autres plateformes.\n */\n'
    corps += 'internal val embeddedFonts: Map<FontFace, Map<Int, FontResource>> =\n    mapOf(\n'
    imports = ['org.jetbrains.compose.resources.FontResource', 'tech.foyang.pisca.core.designsystem.resources.Res',
               'tech.foyang.pisca.core.designsystem.type.FontFace']
    for famille in sorted(faces, key=lambda f: list(faces).index(f)):
        corps += f'        FontFace.{"".join(m[:1].upper() + m[1:] for m in famille.split())} to\n            mapOf(\n'
        for w in faces[famille]:
            res = f'{radical(famille)}_{w}'
            corps += f'                {w} to Res.font.{res},\n'
            imports.append(f'tech.foyang.pisca.core.designsystem.resources.{res}')
        corps += '            ),\n'
    corps += '    )\n'
    return fichier('commonMain', 'EmbeddedFonts', imports, corps)


def accords(tokens):
    tp = tokens['sys']['typePairings']
    face = lambda nom: 'FontFace.' + ''.join(m[:1].upper() + m[1:] for m in nom.split())
    corps = '/**\n * Les accords typographiques, dans l\'ordre du sélecteur (identite.md §6.1). Les rôles de l\'échelle\n'
    corps += ' * ne changent pas ; seules les familles s\'échangent. [num] porte tous les chiffres : il a des chiffres tabulaires.\n */\n'
    corps += 'public enum class PiscaTypePairing(\n    internal val display: FontFace,\n    internal val text: FontFace,\n    internal val num: FontRole,\n) {\n'
    for n in tp['order']:
        a = tp[n]
        corps += f'    {pascal(n)}(display = {face(a["display"])}, text = {face(a["text"])}, num = FontRole.{pascal(a["num"])}),\n'
    corps += '    ;\n\n    public companion object {\n'
    corps += f'        public val Default: PiscaTypePairing = {pascal(tp["default"])}\n'
    corps += '    }\n}\n'
    imports = ['tech.foyang.pisca.core.designsystem.type.FontFace', 'tech.foyang.pisca.core.designsystem.type.FontRole']
    return fichier('commonMain', 'PiscaTypePairing', imports, corps)


def valeur_mouvement(k, v):
    """(nom Kotlin, type, littéral) selon le suffixe du token."""
    if k.endswith('Dp'):
        return k[:-2], 'Dp', f'{v}.dp'
    if k.endswith('Sp'):
        return k[:-2], 'TextUnit', f'{v}.sp'
    if isinstance(v, float):
        return k, 'Float', num(v)
    return k, 'Int', str(v)


def mouvement(tokens):
    mo = tokens['sys']['motion']
    corps = '/** Ressorts et chorégraphie (mouvement.md). Les durées sont des plafonds, jamais des attentes. */\n'
    corps += 'internal object MotionTokens {\n'
    for groupe, nom in (('spring', 'Expressive'), ('standardSpring', 'Standard')):
        corps += f'    object {nom} {{\n'
        corps += ''.join(f'        val {k}: SpringToken = SpringToken(dampingRatio = {num(v["damping"])}, stiffness = {num(v["stiffness"])})\n'
                         for k, v in mo[groupe].items())
        corps += '    }\n\n'
    for groupe, nom in (('choreography', 'Choreography'), ('waits', 'Waits'), ('splash', 'Splash'), ('goutte', 'Goutte'), ('silures', 'Silures'), ('vivier', 'Vivier')):
        corps += f'    object {nom} {{\n'
        for k, v in mo[groupe].items():
            if k.startswith('$'):
                continue
            n, t, lit = valeur_mouvement(k, v)
            if t in ('Int', 'Float'):
                corps += f'        const val {screaming(n)}: {t} = {lit}\n'
            else:
                corps += f'        val {n}: {t} = {lit}\n'
        corps += '    }\n\n'
    corps += '    object Haptics {\n'
    corps += ''.join(f'        val {k}: HapticKind = HapticKind.{v}\n' for k, v in mo['haptics'].items() if not k.startswith('$'))
    corps += '    }\n}\n'
    imports = ['androidx.compose.ui.unit.Dp', 'androidx.compose.ui.unit.TextUnit', 'androidx.compose.ui.unit.dp',
               'androidx.compose.ui.unit.sp', 'tech.foyang.pisca.core.designsystem.motion.HapticKind',
               'tech.foyang.pisca.core.designsystem.motion.SpringToken']
    return fichier('commonMain', 'MotionTokens', imports, corps)


def composants(tokens):
    corps = '/** Tokens de composants (composants.md). */\npublic object PiscaComponentTokens {\n'
    blocs = []
    for comp, spec in tokens['comp'].items():
        b = f'    public object {pascal(comp)} {{\n'
        for k, v in spec.items():
            if isinstance(v, str):
                b += f'        public val {k}: PiscaShapeToken = PiscaShapeToken.{pascal(v)}\n'
            elif isinstance(v, float):
                b += f'        public const val {screaming(k)}: Float = {num(v)}\n'
            elif k in COMP_INT:
                b += f'        public const val {screaming(k)}: Int = {v}\n'
            else:
                b += f'        public val {k}: Dp = {v}.dp\n'
        blocs.append(b + '    }\n')
    corps += '\n'.join(blocs) + '}\n'
    return fichier('commonMain', 'PiscaComponentTokens', ['androidx.compose.ui.unit.Dp', 'androidx.compose.ui.unit.dp'], corps)


# ─────────────────────────────────────────────────────────────────────────────
#  Données de test : parité entre ce script et le générateur porté en Kotlin
# ─────────────────────────────────────────────────────────────────────────────

def fixtures(pal_ramps, dyn_samples, checks, roles, domain_names, scenery_names):
    corps = '/** Valeurs calculées par tokens.py, que le générateur Kotlin doit retrouver à l\'identique. */\n'
    corps += 'internal object TokenFixtures {\n'
    corps += '    val staticRamps: Map<PiscaPalette, Map<RampName, Map<Int, Color>>> =\n        mapOf(\n'
    for nom, ramps in pal_ramps.items():
        corps += f'            PiscaPalette.{pascal(nom)} to\n                mapOf(\n'
        for role, r in ramps.items():
            if role in ('scenery', 'tankWater'):
                continue
            corps += f'                    RampName.{pascal(role)} to\n                        mapOf(\n'
            corps += ''.join(f'                            {t} to {color(h)},\n' for t, h in r.items())
            corps += '                        ),\n'
        corps += '                ),\n'
    corps += '        )\n\n'
    for val, quoi, role in (('sceneryRamps', 'l\'eau de l\'en-tête', 'scenery'), ('tankWaterRamps', 'l\'eau des bacs', 'tankWater')):
        corps += f'    /** La rampe de {quoi}, par palette. */\n    val {val}: Map<PiscaPalette, Map<Int, Color>> =\n        mapOf(\n'
        for nom, ramps in pal_ramps.items():
            corps += f'            PiscaPalette.{pascal(nom)} to\n                mapOf(\n'
            rampe = ramps.get(role, ramps['scenery'])
            corps += ''.join(f'                    {t} to {color(h)},\n' for t, h in rampe.items()) + '                ),\n'
        corps += '        )\n\n'
    corps += '    /** Couleur source, puis rôle → couleur attendue, en clair et en sombre. */\n'
    corps += '    val dynamicSamples: List<DynamicSample> =\n        listOf(\n'
    for seed, schemes, sceneries in dyn_samples:
        corps += f'            DynamicSample(\n                seed = {color(seed)},\n'
        for mode in ('light', 'dark'):
            corps += f'                {mode} =\n                    mapOf(\n'
            corps += ''.join(f'                        "{k}" to {color(v)},\n' for k, v in schemes[mode].items() if k != 'shadow')
            corps += ''.join(f'                        "{d}.{k}" to {color(v)},\n' for d, tons in sceneries[mode].items() for k, v in tons.items())
            corps += '                    ),\n'
        corps += '            ),\n'
    corps += '        )\n\n'
    corps += '    /** Les paires de contraste de tokens.py (premier plan, fond, seuil). */\n'
    corps += '    val contrastChecks: List<ContrastCheck> =\n        listOf(\n'
    corps += ''.join(f'            ContrastCheck("{fg}", "{bg}", {dbl(need)}),\n' for fg, bg, need, _ in checks)
    corps += '        )\n}\n\n'
    corps += 'internal class DynamicSample(\n    val seed: Color,\n    val light: Map<String, Color>,\n    val dark: Map<String, Color>,\n)\n\n'
    corps += 'internal class ContrastCheck(\n    val foreground: String,\n    val background: String,\n    val minimum: Double,\n)\n\n'
    corps += '/** Couleur d\'un rôle du schéma ou d\'un token de domaine, par son nom dans tokens.json. */\n'
    corps += 'internal fun colorOf(\n    scheme: ColorScheme,\n    domain: PiscaDomainColors,\n    scenery: PiscaSceneryColors,\n    name: String,\n): Color =\n'
    corps += '    when (name) {\n'
    corps += ''.join(f'        "{r}" -> scheme.{r}\n' for r in roles if r != 'shadow')
    corps += ''.join(f'        "{d}.{k}" -> domain.{d}.{k}\n' for d, k in domain_names)
    corps += ''.join(f'        "{d}.{k}" -> scenery.{d}.{k}\n' for d, k in scenery_names)
    corps += '        else -> error("rôle inconnu : $name")\n    }\n'
    imports = ['androidx.compose.material3.ColorScheme', 'androidx.compose.ui.graphics.Color',
               'tech.foyang.pisca.core.designsystem.color.PiscaDomainColors',
               'tech.foyang.pisca.core.designsystem.color.PiscaSceneryColors']
    return fichier('commonTest', 'TokenFixtures', imports, corps)


def export_kotlin(tokens, shared, pal_ramps, light, dark, scenery, template, keys, tones, dyn_samples, checks, preview_seed):
    domain_names = [(d, k) for d, spec in tokens['sys']['domain']['light'].items() for k in spec]
    scenery_names = [(d, k) for d, tons in scenery['light'].items() for k in tons]
    ecrits = [
        palettes(tokens), schemas(tokens), domaine(tokens), decor(tokens, shared, scenery),
        dynamique(tokens, shared, light, dark, template, keys, tones, preview_seed),
        dimensions(tokens), formes(tokens), typographie(tokens), accords(tokens), polices(tokens), mouvement(tokens), composants(tokens),
        fixtures(pal_ramps, dyn_samples, checks, list(light), domain_names, scenery_names),
    ]
    refuser_fichiers_en_trop(ecrits)
    return ecrits


def refuser_fichiers_en_trop(ecrits):
    """Échoue si un dossier de tokens contient un fichier que ce générateur n'écrit pas.

    Les gardes Konsist exemptent ces dossiers par leur chemin (R4, R12) : un fichier écrit à la main
    et posé là échapperait aux règles. La liste du générateur fait référence, le disque est comparé à elle.
    """
    attendus = {f.resolve() for f in ecrits}
    dossiers = {f.parent for f in attendus}
    en_trop = sorted(f.relative_to(RACINE).as_posix() for d in dossiers for f in d.iterdir() if f.resolve() not in attendus)
    if en_trop:
        raise SystemExit('Fichiers que tokens.py n\'écrit pas, dans un dossier de tokens générés :\n  ' + '\n  '.join(en_trop))
