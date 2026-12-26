package tech.foyang.pisca.core.domain.search

import tech.foyang.pisca.core.model.Route

/**
 * Une entrée de la recherche. Ses textes sont déjà traduits : le contributeur les lit dans ses
 * ressources (R2), l'index ne connaît aucune langue.
 *
 * @property id unique dans tout l'index, stable d'une version à l'autre (la garde de l'aide le cite).
 * @property keywords mots-clés, en français et en anglais (« couleurs colors palette »).
 * @property text texte secondaire (sous-titre, première phrase d'un article), le moins pesé.
 * @property route ce que le résultat ouvre.
 */
public data class SearchEntry(
    val id: String,
    val group: SearchGroup,
    val title: String,
    val keywords: String,
    val text: String,
    val route: Route,
)
