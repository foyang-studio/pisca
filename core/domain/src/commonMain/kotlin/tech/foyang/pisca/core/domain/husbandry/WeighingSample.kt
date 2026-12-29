package tech.foyang.pisca.core.domain.husbandry

/** Ce que l'éleveur a pesé (CA-31.1), tel qu'il l'a saisi. */
public sealed interface WeighingSample {
    /** [count] animaux pesés ensemble : [totalG] grammes. */
    public data class Together(
        val count: Long,
        val totalG: Long,
    ) : WeighingSample {
        init {
            require(count > 0 && totalG > 0) { "pesée de $count animaux pour $totalG g" }
        }
    }

    /** Chaque poisson pesé seul. */
    public data class OneByOne(
        val gramsEach: List<Long>,
    ) : WeighingSample {
        init {
            require(gramsEach.isNotEmpty() && gramsEach.all { it > 0 }) { "poids positifs attendus : $gramsEach" }
        }
    }

    /** Un poids moyen estimé, sans pesée : celui de la reprise (CA-10.1). */
    public data class Estimated(
        val meanG: Long,
    ) : WeighingSample {
        init {
            require(meanG > 0) { "poids moyen positif attendu : $meanG" }
        }
    }
}
