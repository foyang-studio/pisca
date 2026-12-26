package tech.foyang.pisca.core.model

import kotlin.time.Instant

/**
 * La rubrique Apparence (US-01a, US-01b, composants.md §12), enregistrée par appareil : elle ne
 * suit pas la ferme et ne part pas au serveur.
 *
 * @property palette le nom d'une palette du design system ; `null` : la palette par défaut. Le
 *   modèle ne connaît pas le design system : c'est l'écran qui confronte ce nom aux palettes livrées,
 *   et un nom inconnu (palette retirée) revient au défaut.
 * @property typePairing le nom d'un accord typographique, même règle.
 * @property textScalePercent la taille du texte de l'app, cumulée avec celle du système (CA-01b.3).
 * @property updatedAt le dernier changement, à l'horloge injectée (R7) ; `null` tant que rien n'a
 *   été réglé.
 */
public data class Appearance(
    val theme: ThemeMode = ThemeMode.System,
    val palette: String? = null,
    val typePairing: String? = null,
    val textScalePercent: Int = DEFAULT_TEXT_SCALE_PERCENT,
    val updatedAt: Instant? = null,
) {
    init {
        require(textScalePercent in TEXT_SCALE_RANGE) { "Taille du texte hors bornes : $textScalePercent %" }
    }

    public companion object {
        public const val DEFAULT_TEXT_SCALE_PERCENT: Int = 100

        /** Les bornes de CA-01b.3 ; les crans du curseur sont ceux des tokens (tokens.md §6.2). */
        public val TEXT_SCALE_RANGE: IntRange = 85..130
    }
}
