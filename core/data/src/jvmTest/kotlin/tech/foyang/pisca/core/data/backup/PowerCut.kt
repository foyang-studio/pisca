package tech.foyang.pisca.core.data.backup

import okio.FileHandle
import okio.FileSystem
import okio.ForwardingFileSystem
import okio.IOException
import okio.Path
import okio.Sink
import java.io.File

/**
 * Un appareil qui s'éteint après [steps] gestes sur le disque : le suivant échoue, et tous ceux d'après aussi, ménage
 * compris. C'est ce qu'une vraie coupure laisse derrière elle.
 */
class PowerCut(
    private var steps: Int,
) : ForwardingFileSystem(FileSystem.SYSTEM) {
    var happened = false
        private set

    private fun step() {
        if (steps == 0) happened = true
        if (happened) throw IOException("coupure")
        steps--
    }

    override fun atomicMove(
        source: Path,
        target: Path,
    ) {
        step()
        super.atomicMove(source, target)
    }

    override fun delete(
        path: Path,
        mustExist: Boolean,
    ) {
        step()
        super.delete(path, mustExist)
    }

    override fun createDirectory(
        dir: Path,
        mustCreate: Boolean,
    ) {
        step()
        super.createDirectory(dir, mustCreate)
    }

    override fun sink(
        file: Path,
        mustCreate: Boolean,
    ): Sink {
        step()
        return super.sink(file, mustCreate)
    }

    override fun openReadWrite(
        file: Path,
        mustCreate: Boolean,
        mustExist: Boolean,
    ): FileHandle {
        step()
        return super.openReadWrite(file, mustCreate, mustExist)
    }
}

/** Joue [block] sur un appareil neuf de [root], coupé au premier geste, puis au deuxième… jusqu'à ce que rien ne soit coupé. */
suspend fun everyCut(
    root: File,
    block: suspend (PowerCut, Phone) -> Unit,
) {
    var steps = 0
    do {
        val cut = PowerCut(steps)
        val at = Phone(File(root, "essai${steps++}"))
        block(cut, at)
        at.directory.deleteRecursively()
    } while (cut.happened)
}
