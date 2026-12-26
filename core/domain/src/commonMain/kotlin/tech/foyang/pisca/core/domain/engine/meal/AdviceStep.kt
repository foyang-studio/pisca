package tech.foyang.pisca.core.domain.engine.meal

import kotlinx.datetime.LocalTime
import tech.foyang.pisca.core.model.species.FeedingMode

/** La suite de « Je ne sais pas » (CA-29.4) : une question, ou une méthode proposée, que l'éleveur accepte ou non. */
public sealed interface AdviceStep {
    public data class Ask(
        val question: AdviceQuestion,
    ) : AdviceStep

    /**
     * [because] est la question à laquelle il a dit oui ; `null` après trois « non » : l'app explique alors le geste et
     * invite à compter le bac. [times] sont les heures proposées ; vides, elles suivent le poids (`nb_repas(W)`).
     */
    public data class Propose(
        val method: FeedingMode,
        val because: AdviceQuestion?,
        val times: List<LocalTime>,
    ) : AdviceStep {
        public val invitesToCount: Boolean get() = because == null
    }
}
