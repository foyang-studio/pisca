package tech.foyang.pisca.core.data.backup

import okio.Path

/** Une sauvegarde dont l'empreinte est bonne, et où commence chacun de ses fichiers, par nom. */
internal class CheckedBackup(
    val file: Path,
    val header: BackupHeader,
    val contents: Map<String, Slice>,
) {
    class Slice(
        val offset: Long,
        val size: Long,
    )
}
