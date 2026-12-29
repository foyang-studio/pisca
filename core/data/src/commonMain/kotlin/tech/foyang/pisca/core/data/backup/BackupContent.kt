package tech.foyang.pisca.core.data.backup

/** Un fichier rangé dans une sauvegarde : son nom, parmi ceux de [BackupFormat], et sa taille en octets. */
internal data class BackupContent(
    val name: String,
    val size: Long,
)
