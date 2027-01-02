package tech.foyang.pisca.core.data.backup

import okio.BufferedSource
import okio.FileSystem
import okio.HashingSink
import okio.Path
import okio.blackholeSink
import okio.buffer
import okio.use
import tech.foyang.pisca.core.data.PISCA_SCHEMA_VERSION

/** Lit une sauvegarde au format de [BackupFormat]. Un fichier refusé lève [RestoreRefusedException]. */
internal class BackupReader(
    private val files: FileSystem,
) {
    /** Contrôle [file] en entier, sans rien écrire. */
    fun check(file: Path): CheckedBackup {
        val opening = files.source(file).buffer().use { it.opening() } ?: refuse(RestoreRefusal.NotABackup)
        // Avant l'empreinte : un format futur peut ranger la sienne ailleurs.
        if (opening.format > BackupFormat.VERSION) refuse(RestoreRefusal.Newer)
        val signed = checkNotNull(files.metadata(file).size) - HASH_SIZE
        val slices = if (signed >= opening.size && intact(file, signed)) slices(opening, signed) else null
        val header = opening.header
        if (slices == null || header == null) refuse(RestoreRefusal.Damaged)
        if (header.schema > PISCA_SCHEMA_VERSION || opening.encrypted) refuse(RestoreRefusal.Newer)
        return CheckedBackup(file, header, slices)
    }

    /** Copie dans [target] le fichier [name] de la sauvegarde, s'il y est. */
    fun extract(
        backup: CheckedBackup,
        name: String,
        target: Path,
    ) {
        val slice = backup.contents[name] ?: return
        files.source(backup.file).buffer().use { source ->
            source.skip(slice.offset)
            files.sink(target).buffer().use { it.write(source, slice.size) }
        }
    }

    private fun BufferedSource.opening(): BackupOpening? {
        val magic = BackupFormat.MAGIC.encodeToByteArray()
        val known = request(magic.size.toLong()) && readByteArray(magic.size.toLong()).contentEquals(magic)
        return if (known) BackupOpening.of(header = sized(), manifest = sized()) else null
    }

    /** Un texte précédé de sa longueur ; vide si le fichier est coupé ou si la longueur n'a pas de sens. */
    private fun BufferedSource.sized(): ByteArray {
        val length = if (request(Int.SIZE_BYTES.toLong())) readInt().toLong() else 0
        return if (length in 1..TEXT_LIMIT && request(length)) readByteArray(length) else ByteArray(0)
    }

    private fun intact(
        file: Path,
        signed: Long,
    ): Boolean =
        files.source(file).buffer().use { source ->
            val hashing = HashingSink.sha256(blackholeSink())
            hashing.buffer().run {
                write(source, signed)
                flush()
            }
            source.readByteString() == hashing.hash
        }

    private fun slices(
        opening: BackupOpening,
        signed: Long,
    ): Map<String, CheckedBackup.Slice>? {
        var offset = opening.size
        val slices =
            opening.contents.associate { content ->
                content.name to CheckedBackup.Slice(offset, content.size).also { offset += content.size }
            }
        return slices.takeIf { offset == signed && BackupFormat.DATABASE in it }
    }

    private fun refuse(refusal: RestoreRefusal): Nothing = throw RestoreRefusedException(refusal)

    private companion object {
        const val HASH_SIZE = 32
        const val TEXT_LIMIT = 65_536L
    }
}
