package tech.foyang.pisca.core.model

/**
 * Un nombre décimal exact, tel qu'il est écrit dans un pack : `unscaled × 10^−scale` (0,0005 = 5 × 10^−4).
 *
 * Un `Double` n'écrit pas 0,0005 exactement : 140 × 0,0005 × 100 y vaut 7,000000000000001, et son plafond 8 au
 * lieu de 7. Partout où un moteur arrondit vers un entier ou compare à un seuil, il passe par ce type : les calculs
 * se font en entiers, sans epsilon (revue de la #27). [toDouble] ne sert qu'aux calculs continus et à l'affichage.
 */
public data class ExactDecimal(
    val unscaled: Long,
    val scale: Int,
) : Comparable<ExactDecimal> {
    init {
        require(scale in 0..MAX_SCALE) { "échelle hors de 0..$MAX_SCALE : $scale" }
    }

    public val isNegative: Boolean get() = unscaled < 0

    public fun toDouble(): Double = unscaled.toDouble() / POWERS[scale].toDouble()

    /**
     * ⌈n × ce nombre⌉, en entiers, pour n ≥ 0 et ce nombre ≥ 0. Pour un taux de [0, 1] d'au plus [MAX_RATE_SCALE]
     * décimales, le calcul ne déborde pour aucun `n` : n se coupe en `q × 10^échelle + r`, et `r × unscaled` reste
     * sous 10^18. Au-delà, un débordement lève une [ArithmeticException], jamais un résultat faux.
     */
    public fun ceilTimes(n: Long): Long {
        require(n >= 0 && !isNegative) { "plafond d'un produit négatif : $n × $this" }
        val power = POWERS[scale]
        val whole = timesExact(n / power, unscaled)
        val rest = timesExact(n % power, unscaled)
        val restCeil = rest / power + if (rest % power == 0L) 0 else 1
        if (whole > Long.MAX_VALUE - restCeil) throw ArithmeticException("dépassement : $n × $this")
        return whole + restCeil
    }

    /**
     * La comparaison exacte de la fraction `numerator / denominator` à ce nombre : négatif si elle est plus petite,
     * zéro si elle est égale, positif si elle est plus grande. Le dénominateur est positif.
     */
    public fun compareFraction(
        numerator: Long,
        denominator: Long,
    ): Int {
        require(denominator > 0) { "dénominateur positif attendu : $denominator" }
        require(!isNegative) { "comparaison à un nombre négatif : $this" }
        return if (numerator < 0) -1 else compareRatios(numerator, denominator, unscaled, POWERS[scale])
    }

    override fun compareTo(other: ExactDecimal): Int {
        val scale = maxOf(scale, other.scale)
        return timesExact(unscaled, POWERS[scale - this.scale]).compareTo(timesExact(other.unscaled, POWERS[scale - other.scale]))
    }

    override fun toString(): String {
        val digits = (if (isNegative) -unscaled else unscaled).toString().padStart(scale + 1, '0')
        val text = if (scale == 0) digits else digits.dropLast(scale) + "." + digits.takeLast(scale)
        return if (isNegative) "-$text" else text
    }

    public companion object {
        private const val MAX_SCALE = 18

        /** Le plus de décimales d'un taux lu dans un pack : la moitié de ce qu'un `Long` écrit (voir [ceilTimes]). */
        public const val MAX_RATE_SCALE: Int = MAX_SCALE / 2
        private const val TEN = 10L
        private val POWERS: LongArray =
            LongArray(MAX_SCALE + 1).also { p ->
                p[0] = 1
                for (i in 1..MAX_SCALE) p[i] = p[i - 1] * TEN
            }
        private val LITERAL = Regex("""(-?)(\d+)(?:\.(\d+))?(?:[eE]([+-]?\d+))?""")

        public val ZERO: ExactDecimal = ExactDecimal(0, 0)
        public val ONE: ExactDecimal = ExactDecimal(1, 0)

        /**
         * « 0.0005 », « 1.2 », « 5e-4 », « 32 », en forme réduite (sans zéro final) ; `null` si le texte n'est pas un
         * nombre décimal représentable (plus de 18 décimales, ou plus grand qu'un `Long`).
         */
        public fun parse(text: String): ExactDecimal? =
            LITERAL.matchEntire(text.trim())?.destructured?.let { (sign, whole, fraction, exponent) ->
                val digits = (whole + fraction).trimStart('0').ifEmpty { "0" }.toLongOrNull()
                val shift = if (exponent.isEmpty()) 0 else exponent.toIntOrNull()
                if (digits == null || shift == null) null else reduced(digits, fraction.length - shift, negative = sign == "-")
            }

        /**
         * `digits × 10^−scale` en forme réduite : « 1.20 » et « 1.2 » donnent le même nombre, égal au sens de
         * `equals`. `null` hors de ce qu'un `Long` et 18 décimales écrivent.
         */
        private fun reduced(
            digits: Long,
            scale: Int,
            negative: Boolean,
        ): ExactDecimal? {
            var unscaled = digits
            var exponent = scale
            while (exponent > 0 && unscaled % TEN == 0L) {
                unscaled /= TEN
                exponent--
            }
            while (exponent < 0 && unscaled <= Long.MAX_VALUE / TEN) {
                unscaled *= TEN
                exponent++
            }
            return if (exponent in 0..MAX_SCALE) ExactDecimal(if (negative) -unscaled else unscaled, exponent) else null
        }

        /**
         * Le signe de `a / b − c / d`, pour a, c ≥ 0 et b, d > 0, sans aucun produit : on compare les parties
         * entières, puis les inverses des restes (fraction continue). Aucun débordement possible.
         */
        private fun compareRatios(
            a: Long,
            b: Long,
            c: Long,
            d: Long,
        ): Int {
            var n1 = a
            var d1 = b
            var n2 = c
            var d2 = d
            var sign = 1
            while (true) {
                val r1 = n1 % d1
                val r2 = n2 % d2
                val decided =
                    when {
                        n1 / d1 != n2 / d2 -> (n1 / d1).compareTo(n2 / d2)
                        r1 == 0L || r2 == 0L -> r1.compareTo(r2)
                        else -> null
                    }
                if (decided != null) return sign * decided
                // r1 / d1 contre r2 / d2 revient à d1 / r1 contre d2 / r2, de sens contraire.
                n1 = d1.also { d1 = r1 }
                n2 = d2.also { d2 = r2 }
                sign = -sign
            }
        }

        private fun timesExact(
            a: Long,
            b: Long,
        ): Long {
            val product = a * b
            // Long.MIN_VALUE est tenu pour un dépassement : −1 × MIN_VALUE y retombe sans que la division le voie.
            if (a != 0L && (product / a != b || product == Long.MIN_VALUE)) throw ArithmeticException("dépassement : $a × $b")
            return product
        }
    }
}
