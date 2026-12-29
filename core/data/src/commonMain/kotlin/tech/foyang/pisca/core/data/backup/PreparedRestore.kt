package tech.foyang.pisca.core.data.backup

import okio.Path

/**
 * Une sauvegarde contrôlée en entier, mise au schéma de l'app et prête à prendre la place des données actuelles, qui n'ont
 * pas changé : de quoi demander une confirmation (CA-41.3).
 *
 * @property farmNames le nom de chaque ferme du fichier, vide si elle n'en a pas.
 * @property correctedBatches les lots dont les totaux du fichier ne disaient pas la même chose que leur journal. Le journal
 *   fait foi.
 * @property currentUnreadable les données actuelles ne se lisent plus. L'écran le dit, et demande un accord distinct pour en
 *   mettre une copie brute de côté : `Restorer.commit` l'exige.
 */
public class PreparedRestore internal constructor(
    public val header: BackupHeader,
    public val farmNames: List<String?>,
    public val correctedBatches: Int,
    public val currentUnreadable: Boolean,
    internal val work: Path,
)
