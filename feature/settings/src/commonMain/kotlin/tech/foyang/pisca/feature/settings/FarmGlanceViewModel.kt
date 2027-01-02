package tech.foyang.pisca.feature.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import tech.foyang.pisca.core.domain.farm.ReadFarmName
import tech.foyang.pisca.core.domain.tank.ReadTanks

/** La ferme en tête de Ma ferme, relue chaque fois que l'écran se montre : un bac ajouté ou un lot démarré y est alors. */
public class FarmGlanceViewModel(
    private val readName: ReadFarmName,
    private val readTanks: ReadTanks,
    /** Reçoit la panne d'une lecture ratée, pour le journal de plantage local (ENF-7). */
    private val onFailure: (Throwable) -> Unit = {},
) : ViewModel() {
    private val mutableFarm = MutableStateFlow<FarmGlance?>(null)

    /** `null` tant que rien n'est lu. Une lecture ratée laisse ce qui était affiché : les rubriques, dessous, marchent toujours. */
    public val farm: StateFlow<FarmGlance?> = mutableFarm.asStateFlow()

    private var reading: Job? = null

    /** Toute panne du stockage est rattrapée : ses types vivent dans `core:data`, que ce module ne voit pas. */
    @Suppress("TooGenericExceptionCaught")
    public fun refresh() {
        reading?.cancel()
        reading =
            viewModelScope.launch {
                try {
                    mutableFarm.value = FarmGlance(readName(), readTanks())
                } catch (cancelled: CancellationException) {
                    throw cancelled
                } catch (failure: Exception) {
                    onFailure(failure)
                }
            }
    }
}
