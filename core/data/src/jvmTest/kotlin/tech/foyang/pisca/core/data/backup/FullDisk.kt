package tech.foyang.pisca.core.data.backup

import okio.Buffer
import okio.FileSystem
import okio.ForwardingFileSystem
import okio.ForwardingSink
import okio.IOException
import okio.Path
import okio.Sink

/** Un disque où il reste [room] octets : l'écriture qui dépasse échoue, après avoir écrit ce qui tenait. */
class FullDisk(
    private var room: Long,
) : ForwardingFileSystem(FileSystem.SYSTEM) {
    override fun sink(
        file: Path,
        mustCreate: Boolean,
    ): Sink =
        object : ForwardingSink(super.sink(file, mustCreate)) {
            override fun write(
                source: Buffer,
                byteCount: Long,
            ) {
                val fits = minOf(room, byteCount)
                super.write(source, fits)
                room -= fits
                if (fits < byteCount) throw IOException("disque plein")
            }
        }
}
