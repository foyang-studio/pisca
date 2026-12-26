package tech.foyang.pisca.core.domain.farm

/**
 * Le nom que lit le splash (CA-00.1) : celui de la ferme active, ou `null` avant le premier accueil
 * ou s'il a été laissé vide. L'emplacement garde alors sa hauteur et reste vide.
 */
public class ReadFarmName(
    private val activeFarm: ActiveFarm,
    private val farms: FarmRepository,
) {
    public suspend operator fun invoke(): String? = activeFarm.current()?.let { farms.farm(it)?.name }
}
