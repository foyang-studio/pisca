package tech.foyang.pisca.core.data.settings

import kotlinx.coroutines.CoroutineScope
import tech.foyang.pisca.core.domain.FarmClock
import tech.foyang.pisca.core.domain.settings.AppearanceStore
import tech.foyang.pisca.core.domain.settings.OpeningMemory
import tech.foyang.pisca.core.domain.welcome.WelcomeMemory

/** Les réglages de l'appareil. Un seul fichier, donc un seul DataStore pour tous : à créer une fois par processus. */
public class DeviceSettings private constructor(
    public val appearance: AppearanceStore,
    public val opening: OpeningMemory,
    public val welcome: WelcomeMemory,
) {
    public companion object {
        public fun inDirectory(
            directory: String,
            scope: CoroutineScope,
            clock: FarmClock,
            beforeOpening: () -> Unit = {},
        ): DeviceSettings {
            val store = DataStoreAppearance.store(directory, scope, beforeOpening)
            return DeviceSettings(DataStoreAppearance(store, clock), DataStoreOpeningMemory(store), DataStoreWelcomeMemory(store))
        }
    }
}
