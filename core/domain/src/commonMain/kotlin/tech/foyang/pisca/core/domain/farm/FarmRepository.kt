package tech.foyang.pisca.core.domain.farm

import kotlinx.coroutines.flow.Flow
import tech.foyang.pisca.core.model.Farm
import tech.foyang.pisca.core.model.FarmId

/** Fermes de l'installation. Chaque écriture ajoute sa ligne d'outbox dans la même transaction. */
public interface FarmRepository {
    /** [name] est facultatif : nettoyé par [FarmRules.name] avant l'écriture. */
    public suspend fun create(
        name: String?,
        countryCode: String,
        timeZone: String,
    ): Farm

    public suspend fun farm(farmId: FarmId): Farm?

    /** La ferme, relue à chaque correction ; `null` si elle n'existe pas ou plus. */
    public fun observe(farmId: FarmId): Flow<Farm?>

    /** Toutes les fermes, pour le sélecteur : seule lecture qui traverse les fermes. */
    public suspend fun farms(): List<Farm>
}
