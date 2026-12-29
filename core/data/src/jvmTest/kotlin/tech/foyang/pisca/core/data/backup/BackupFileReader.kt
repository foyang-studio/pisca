package tech.foyang.pisca.core.data.backup

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.long
import java.io.File
import java.nio.ByteBuffer
import java.security.MessageDigest
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals

/** Relit une sauvegarde d'après la description de son format seule, sans le code qui l'écrit. */
class BackupFileReader(
    file: File,
) {
    val header: String
    val contents: Map<String, ByteArray>

    init {
        val bytes = file.readBytes()
        val signed = bytes.copyOf(bytes.size - HASH_SIZE)
        assertContentEquals(MessageDigest.getInstance("SHA-256").digest(signed), bytes.copyOfRange(signed.size, bytes.size))
        val buffer = ByteBuffer.wrap(signed)
        assertEquals("PISCASAV", buffer.take(8).decodeToString())
        header = buffer.take(buffer.getInt()).decodeToString()
        val manifest = Json.parseToJsonElement(buffer.take(buffer.getInt()).decodeToString()).jsonArray
        contents =
            manifest.map { it.jsonObject }.associate {
                it.getValue("name").jsonPrimitive.content to
                    buffer.take(
                        it
                            .getValue("size")
                            .jsonPrimitive.long
                            .toInt(),
                    )
            }
        assertEquals(0, buffer.remaining())
    }

    private fun ByteBuffer.take(count: Int) = ByteArray(count).also(::get)

    private companion object {
        const val HASH_SIZE = 32
    }
}
