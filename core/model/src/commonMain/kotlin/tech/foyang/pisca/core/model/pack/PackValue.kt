package tech.foyang.pisca.core.model.pack

/**
 * Un objet valeur de pack (ADR-007 §1) : la valeur et ce qui permet de dire d'où elle vient. L'interface lit
 * [status], [confidence] et [source] pour « D'où vient ce chiffre ? » ; les moteurs ne lisent que [value].
 */
public data class PackValue<T>(
    val value: T,
    val unit: String? = null,
    val source: String? = null,
    val status: PackStatus,
    val confidence: PackConfidence? = null,
    val editable: Boolean = false,
    val note: String? = null,
)
