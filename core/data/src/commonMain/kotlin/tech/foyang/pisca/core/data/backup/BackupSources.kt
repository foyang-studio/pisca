package tech.foyang.pisca.core.data.backup

/**
 * Les fichiers de l'app qui entrent dans une sauvegarde (CA-40.1), par leur chemin : la base, les réglages de l'appareil
 * et le journal de plantage. Les deux derniers peuvent ne pas exister encore.
 */
public class BackupSources(
    public val database: String,
    public val settings: String,
    public val crashJournal: String,
)
