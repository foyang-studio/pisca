package tech.foyang.pisca.core.domain.settings

import kotlinx.coroutines.flow.Flow
import tech.foyang.pisca.core.model.Appearance

/** L'apparence enregistrée sur l'appareil. Un changement s'applique sans redémarrage (CA-01b.4). */
public interface AppearanceStore {
    /** L'apparence courante, puis chaque changement. La première valeur attend la lecture du fichier. */
    public val appearance: Flow<Appearance>

    /**
     * Applique [change] à l'apparence courante, en une transaction, et date le changement.
     *
     * @throws IllegalArgumentException si le résultat sort des bornes (taille du texte).
     */
    public suspend fun update(change: (Appearance) -> Appearance): Appearance
}
