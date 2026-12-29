package tech.foyang.pisca.core.data.backup

/**
 * Le fichier de sauvegarde (ADR-014, « Format de sauvegarde »), dans l'ordre :
 * 1. [MAGIC], qui le reconnaît ;
 * 2. l'en-tête en JSON ([BackupHeader]), précédé de sa longueur ;
 * 3. le corps : la liste des fichiers en JSON (nom et taille), précédée de sa longueur, puis leurs octets à la suite ;
 * 4. l'empreinte SHA-256 de tout ce qui précède : un fichier coupé ou abîmé, en-tête compris, se reconnaît avant d'être lu.
 *
 * Une longueur est un entier de 32 bits, gros-boutiste. Toute évolution incompatible prend un nouveau [VERSION].
 */
internal object BackupFormat {
    const val MAGIC = "PISCASAV"
    const val VERSION = 1

    const val DATABASE = "database"
    const val SETTINGS = "settings"
    const val CRASH_JOURNAL = "crash-journal"
}
