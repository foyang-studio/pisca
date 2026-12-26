package tech.foyang.pisca.core.packs.species

import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.booleanOrNull
import kotlinx.serialization.json.doubleOrNull
import kotlinx.serialization.json.intOrNull
import tech.foyang.pisca.core.model.ExactDecimal
import tech.foyang.pisca.core.model.pack.PackConfidence
import tech.foyang.pisca.core.model.pack.PackStatus
import tech.foyang.pisca.core.model.pack.PackValue

/**
 * Lecture typée d'un arbre de pack, champ par champ. Chaque champ absent ou d'un autre type est noté avec son
 * chemin, au lieu de lever à la première erreur : le lecteur rend toutes les erreurs du pack d'un coup.
 */
internal class PackFields(
    private val root: JsonObject,
) {
    val errors: MutableList<String> = mutableListOf()

    fun element(path: String): JsonElement? {
        var node: JsonElement = root
        for (key in path.split('.')) {
            node = (node as? JsonObject)?.get(key) ?: return null.also { errors += "$path : absent" }
        }
        return node
    }

    fun obj(path: String): JsonObject? = typed(path) { it as? JsonObject }

    fun array(path: String): JsonArray? = typed(path) { it as? JsonArray }

    fun double(path: String): Double = typed(path) { (it as? JsonPrimitive)?.takeUnless { p -> p.isString }?.doubleOrNull } ?: Double.NaN

    fun int(path: String): Int = typed(path) { (it as? JsonPrimitive)?.takeUnless { p -> p.isString }?.intOrNull } ?: 0

    fun string(path: String): String = typed(path) { (it as? JsonPrimitive)?.takeIf { p -> p.isString }?.content }.orEmpty()

    /** Un objet valeur numérique (`{ value, unit, source, status, … }`). */
    fun doubleValue(path: String): PackValue<Double> = packValue(path, Double.NaN) { double("$path.value") }

    /** Un objet valeur dont le nombre sert à un arrondi ou à un seuil : lu exact ([decimal]). */
    fun decimalValue(path: String): PackValue<ExactDecimal> = packValue(path, ExactDecimal.ZERO) { decimal("$path.value") }

    /** Un objet valeur dont [read] lit la valeur ; [missing] la remplace si l'objet manque (l'erreur est notée). */
    fun <T> packValue(
        path: String,
        missing: T,
        read: () -> T,
    ): PackValue<T> {
        // L'objet d'abord : s'il manque, une seule erreur, pas une de plus pour sa valeur.
        val node = obj(path)
        val value = if (node == null) missing else read()
        val status = node?.text("status")?.let(PackStatus::of)
        if (node != null && status == null) errors += "$path.status : statut inconnu"
        return PackValue(
            value = value,
            unit = node?.text("unit"),
            source = node?.text("source"),
            status = status ?: PackStatus.Invariant,
            confidence = node?.text("confidence")?.let(PackConfidence::of),
            editable = (node?.get("editable") as? JsonPrimitive)?.booleanOrNull ?: false,
            note = node?.text("note"),
        )
    }

    private fun <T> typed(
        path: String,
        read: (JsonElement) -> T?,
    ): T? {
        val node = element(path) ?: return null
        return read(node) ?: null.also { errors += "$path : type inattendu" }
    }

    private fun JsonObject.text(key: String): String? = (get(key) as? JsonPrimitive)?.takeIf { it.isString }?.content
}

/** Les éléments d'un tableau JSON en lecteurs de champs, un par objet ; un élément qui n'en est pas un est noté. */
internal fun PackFields.objects(path: String): List<PackFields> =
    array(path).orEmpty().mapIndexedNotNull { index, item ->
        (item as? JsonObject)?.let(::PackFields) ?: null.also { errors += "$path[$index] : objet attendu" }
    }

/** Un nombre trouvé dans une table imbriquée ; s'il n'en est pas un, l'erreur porte son chemin. */
internal fun PackFields.number(
    element: JsonElement?,
    path: String,
): Double = (element as? JsonPrimitive)?.takeUnless { it.isString }?.doubleOrNull ?: Double.NaN.also { errors += "$path : nombre attendu" }

/** Les nombres d'un tableau JSON ; un élément qui n'en est pas un est noté. */
internal fun PackFields.doubles(path: String): List<Double> =
    array(path).orEmpty().mapIndexed { index, item ->
        (item as? JsonPrimitive)?.takeUnless { it.isString }?.doubleOrNull ?: Double.NaN.also { errors += "$path[$index] : nombre attendu" }
    }

/** Les erreurs d'un lecteur imbriqué remontent dans celui-ci, préfixées par le chemin de l'élément. */
internal fun PackFields.adopt(
    prefix: String,
    child: PackFields,
) {
    child.errors.mapTo(errors) { "$prefix.$it" }
}

internal fun JsonElement.isNullLiteral(): Boolean = this is JsonNull

/**
 * Un nombre décimal exact, lu dans le texte du nombre tel que le pack l'écrit (« 0.0005 »), jamais en passant par un
 * `Double`. Un nombre que le décimal exact n'écrit pas (plus de 18 décimales) est noté comme d'un autre type.
 */
internal fun PackFields.decimal(path: String): ExactDecimal {
    val node = element(path) ?: return ExactDecimal.ZERO
    val decimal = (node as? JsonPrimitive)?.takeUnless { it.isString }?.let { ExactDecimal.parse(it.content) }
    return decimal ?: ExactDecimal.ZERO.also { errors += "$path : type inattendu" }
}
