package tech.foyang.pisca.core.domain.engine.meal

import tech.foyang.pisca.core.model.species.FeedingMode
import tech.foyang.pisca.core.model.species.MealParameters

/** « Je ne sais pas » est une réponse (CA-29.4) : trois questions au plus, une méthode proposée, et pourquoi. */
public class MethodAdvisor(
    private val meals: MealParameters,
) {
    /** La suite, d'après les réponses déjà données, dans l'ordre des questions. */
    public fun next(answers: List<Boolean>): AdviceStep {
        val questions = AdviceQuestion.entries
        require(answers.size <= questions.size && answers.dropLast(1).none { it }) { "aucune question ne suit un « oui »" }
        return when {
            answers.lastOrNull() == true -> propose(questions[answers.lastIndex])
            answers.size < questions.size -> AdviceStep.Ask(questions[answers.size])
            else -> propose(null)
        }
    }

    private fun propose(because: AdviceQuestion?): AdviceStep.Propose {
        // Après trois « non », la seule méthode qui ne demande ni nombre ni quantité connue.
        val method = if (because == null) FeedingMode.Satiety else because.method
        return AdviceStep.Propose(method, because, if (method == FeedingMode.Calculated) emptyList() else meals.defaultPreset.times)
    }
}
