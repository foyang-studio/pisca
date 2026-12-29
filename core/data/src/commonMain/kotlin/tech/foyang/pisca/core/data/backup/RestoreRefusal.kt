package tech.foyang.pisca.core.data.backup

/** Pourquoi un fichier ne se restaure pas (CA-41.2). Dans tous les cas, rien n'a changé sur l'appareil. */
public enum class RestoreRefusal {
    /** Ce n'est pas une sauvegarde de Pisca. */
    NotABackup,

    /** Le fichier est coupé ou abîmé : il faut en reprendre une autre copie. */
    Damaged,

    /** Le fichier vient d'une version plus récente de Pisca : il faut mettre l'app à jour. */
    Newer,
}
