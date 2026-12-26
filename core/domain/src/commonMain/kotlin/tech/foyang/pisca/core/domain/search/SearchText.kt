package tech.foyang.pisca.core.domain.search

/**
 * La normalisation et la tolérance de la recherche, mêmes règles que la maquette (`norm` et `near`,
 * `directions/commun/pisca.js`) : minuscules, accents retirés, ponctuation changée en espace,
 * distance d'édition ≤ 1.
 *
 * Les accents sont retirés par une table, pas par une décomposition Unicode : `java.text.Normalizer`
 * n'existe pas en Kotlin commun, et la table couvre le français, l'anglais et les lettres des noms
 * camerounais (ɛ, ɔ, ŋ). Les diacritiques déjà décomposés (U+0300 à U+036F) sont retirés aussi.
 */
internal object SearchText {
    private const val COMBINING_FIRST = '\u0300'
    private const val COMBINING_LAST = '\u036F'

    private val folds: Map<Char, String> =
        buildMap {
            fun fold(
                letters: String,
                to: String,
            ) = letters.forEach { put(it, to) }
            fold("àáâãäåāăą", "a")
            fold("çćĉċč", "c")
            fold("ďđ", "d")
            fold("èéêëēĕėęěɛ", "e")
            fold("ĝğġģ", "g")
            fold("ĥħ", "h")
            fold("ìíîïĩīĭįı", "i")
            fold("ĵ", "j")
            fold("ķ", "k")
            fold("ĺļľŀł", "l")
            fold("ñńņňŋ", "n")
            fold("òóôõöøōŏőɔ", "o")
            fold("ŕŗř", "r")
            fold("śŝşš", "s")
            fold("ţťŧ", "t")
            fold("ùúûüũūŭůűų", "u")
            fold("ŵ", "w")
            fold("ýÿŷ", "y")
            fold("źżž", "z")
            put('œ', "oe")
            put('æ', "ae")
            put('ß', "ss")
        }

    fun normalize(text: String): String =
        buildString(text.length) {
            for (char in text.lowercase()) {
                when {
                    char in COMBINING_FIRST..COMBINING_LAST -> Unit
                    char.isLetterOrDigit() -> append(folds[char] ?: char)
                    else -> append(' ')
                }
            }
        }

    fun words(text: String): List<String> = normalize(text).split(' ').filter { it.isNotEmpty() }

    /** Vrai si [a] et [b] diffèrent d'au plus une insertion, une suppression ou une substitution. */
    fun withinOneEdit(
        a: String,
        b: String,
    ): Boolean {
        if (kotlin.math.abs(a.length - b.length) > 1) return false
        var i = 0
        var j = 0
        var edits = 0
        while (i < a.length && j < b.length && edits <= 1) {
            if (a[i] != b[j]) {
                edits++
                if (a.length > b.length) {
                    j--
                } else if (b.length > a.length) {
                    i--
                }
            }
            i++
            j++
        }
        return edits + (a.length - i) + (b.length - j) <= 1
    }
}
