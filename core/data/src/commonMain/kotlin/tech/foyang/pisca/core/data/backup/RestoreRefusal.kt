package tech.foyang.pisca.core.data.backup

/** Pourquoi une restauration est refusée (CA-41.2). Dans tous les cas, rien n'a changé sur l'appareil. */
public enum class RestoreRefusal {
    /** Ce n'est pas une sauvegarde de Pisca. */
    NotABackup,

    /** Le fichier est coupé ou abîmé : il faut en reprendre une autre copie. */
    Damaged,

    /** Le fichier vient d'une version plus récente de Pisca : il faut mettre l'app à jour. */
    Newer,

    /** Les données actuelles viennent d'une version plus récente de Pisca : elles ne se remplacent pas, il faut mettre l'app à jour. */
    CurrentNewer,

    /** Les données actuelles ne se lisent plus, et l'éleveur n'a pas accepté qu'une copie brute en soit mise de côté. */
    CurrentUnreadable,
}
