package tech.foyang.pisca.feature.help

import org.jetbrains.compose.resources.StringResource
import tech.foyang.pisca.core.model.Route
import tech.foyang.pisca.core.model.SettingKey
import kotlin.reflect.KClass

/**
 * L'index d'un article d'aide (modules.md §6) : son texte est dans les ressources (R2, CA-05.4),
 * une chaîne par paragraphe. L'index permet la garde CA-05.3 sans lire le texte.
 *
 * @property screens les écrans dont c'est l'article contextuel (bouton « ? », CA-05.1).
 * @property settings les réglages qu'il explique et ouvre.
 * @property seeAlso identifiants d'autres articles, 1 à 3.
 */
public data class HelpArticle(
    val id: String,
    val topic: HelpTopic,
    val title: StringResource,
    val keywords: StringResource,
    val brief: StringResource,
    val steps: List<StringResource>,
    val tip: StringResource?,
    val screens: Set<KClass<out Route>> = emptySet(),
    val settings: Set<SettingKey> = emptySet(),
    val seeAlso: List<String> = emptyList(),
)
