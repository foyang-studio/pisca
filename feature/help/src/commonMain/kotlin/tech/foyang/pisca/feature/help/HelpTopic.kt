package tech.foyang.pisca.feature.help

import org.jetbrains.compose.resources.StringResource
import tech.foyang.pisca.feature.help.resources.Res
import tech.foyang.pisca.feature.help.resources.help_topic_daily
import tech.foyang.pisca.feature.help.resources.help_topic_settings
import tech.foyang.pisca.feature.help.resources.help_topic_tanks

/** Les rubriques de l'Aide, organisées par tâche, dans l'ordre du sommaire (CA-05.2, composants.md §11). */
public enum class HelpTopic(
    public val title: StringResource,
) {
    Daily(Res.string.help_topic_daily),
    Tanks(Res.string.help_topic_tanks),
    Settings(Res.string.help_topic_settings),
}
