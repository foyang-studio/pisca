package tech.foyang.pisca.core.data.backup

import okio.Path

/**
 * Une sauvegarde contrôlée en entier, mise au schéma de l'app et prête à prendre la place des données actuelles, qui n'ont
 * pas changé : de quoi demander une confirmation (CA-41.3).
 *
 * @property farmNames le nom de chaque ferme du fichier, vide si elle n'en a pas.
 * @property correctedBatches les lots dont les totaux du fichier ne disaient pas la même chose que leur journal. Le journal
 *   fait foi.
 */
public class PreparedRestore internal constructor(
    public val header: BackupHeader,
    public val farmNames: List<String?>,
    public val correctedBatches: Int,
    internal val work: Path,
)
