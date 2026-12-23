package tech.foyang.pisca.core.domain.farm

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

    /** Toutes les fermes, pour le sélecteur : seule lecture qui traverse les fermes. */
    public suspend fun farms(): List<Farm>
}
