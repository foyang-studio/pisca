package tech.foyang.pisca.core.ui.format

/**
 * L'écriture des nombres de Pisca (composants.md §1) : espace fine insécable (U+202F) entre les milliers,
 * vrai signe moins (U+2212), virgule décimale. Aucune dépendance à la locale de l'appareil : un téléphone
 * réglé en anglais écrit les montants de la ferme comme la ferme les écrit.
 */
public object PiscaNumbers {
    /** L'espace fine insécable des milliers. */
    public const val THIN_SPACE: Char = ' '

    /** L'espace insécable avant une unité (« 2,1 kg »). Devant une devise, voir MoneyFormatter.CURRENCY_BREAK. */
    public const val NO_BREAK_SPACE: Char = ' '

    /** Le signe plus, pour une variation. */
    public const val PLUS: Char = '+'

    /** Le signe moins typographique. */
    public const val MINUS: Char = '−'

    /** La virgule décimale. */
    public const val DECIMAL_SEPARATOR: Char = ','

    /** 194000 → « 194 000 » ; −12300 → « −12 300 ». */
    public fun group(value: Long): String = sign(value) + groupDigits(magnitude(value))

    /**
     * Un entier d'unités mineures écrit avec [decimals] décimales : (123456, 2) → « 1 234,56 ». Les décimales
     * ne sont jamais arrondies : elles sont toutes écrites.
     */
    public fun decimal(
        minor: Long,
        decimals: Int,
    ): String {
        require(decimals in 0..MAX_DECIMALS) { "décimales hors bornes : $decimals" }
        if (decimals == 0) return group(minor)
        val digits = magnitude(minor).padStart(decimals + 1, '0')
        val whole = digits.dropLast(decimals)
        return sign(minor) + groupDigits(whole) + DECIMAL_SEPARATOR + digits.takeLast(decimals)
    }

    /** Les chiffres seuls, sans séparateur ni signe : la forme que TalkBack lit en toutes lettres. */
    public fun spoken(
        minor: Long,
        decimals: Int,
    ): String {
        val digits = magnitude(minor)
        if (decimals == 0) return digits
        val padded = digits.padStart(decimals + 1, '0')
        return padded.dropLast(decimals) + DECIMAL_SEPARATOR + padded.takeLast(decimals)
    }

    /** 8 → « 8 % » : l'espace insécable avant le signe, comme le veut l'écriture française. */
    public fun percent(value: Long): String = group(value) + NO_BREAK_SPACE + PERCENT

    private fun sign(value: Long): String = if (value < 0) MINUS.toString() else ""

    /** La valeur absolue en chiffres, Long.MIN_VALUE compris. */
    private fun magnitude(value: Long): String = value.toString().removePrefix("-")

    private fun groupDigits(digits: String): String =
        digits
            .reversed()
            .chunked(GROUP)
            .joinToString(THIN_SPACE.toString())
            .reversed()

    private const val PERCENT = '%'
    private const val GROUP = 3
    private const val MAX_DECIMALS = 4
}
