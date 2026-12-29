package tech.foyang.pisca.core.data.backup

import kotlinx.serialization.json.addJsonObject
import kotlinx.serialization.json.buildJsonArray
import kotlinx.serialization.json.put

/**
 * Le fichier de sauvegarde (ADR-014, « Format 1 »), dans l'ordre :
 * 1. [MAGIC], qui le reconnaît ;
 * 2. l'en-tête en JSON ([BackupHeader]), précédé de sa longueur ;
 * 3. le corps : la liste des fichiers en JSON ([BackupContent]), précédée de sa longueur, puis leurs octets à la suite ;
 * 4. l'empreinte SHA-256 de tout ce qui précède : un fichier coupé ou abîmé, en-tête compris, se reconnaît avant d'être lu.
 *
 * Une longueur est un entier de 32 bits, gros-boutiste. Un lecteur ignore un champ d'en-tête qu'il ne connaît pas ; toute
 * évolution incompatible prend un nouveau [VERSION]. Rien ici ne dépend de l'accès aux fichiers, qui change sur le web (M6).
 */
internal object BackupFormat {
    const val MAGIC = "PISCASAV"
    const val VERSION = 1

    const val DATABASE = "database"
    const val SETTINGS = "settings"
    const val CRASH_JOURNAL = "crash-journal"

    /** Tout ce qui précède les octets des fichiers [contents], qui doivent suivre dans cet ordre. */
    fun opening(
        header: BackupHeader,
        contents: List<BackupContent>,
    ): ByteArray = MAGIC.encodeToByteArray() + sized(header.toJson()) + sized(manifest(contents))

    private fun manifest(contents: List<BackupContent>): String =
        buildJsonArray {
            contents.forEach { content ->
                addJsonObject {
                    put("name", content.name)
                    put("size", content.size)
                }
            }
        }.toString()

    private fun sized(text: String): ByteArray {
        val bytes = text.encodeToByteArray()
        return ByteArray(Int.SIZE_BYTES) { (bytes.size shr (Int.SIZE_BITS - Byte.SIZE_BITS * (it + 1))).toByte() } + bytes
    }
}
