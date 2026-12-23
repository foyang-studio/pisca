package tech.foyang.pisca.core.data.settings

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.MutablePreferences
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import okio.Path.Companion.toPath
import tech.foyang.pisca.core.domain.FarmClock
import tech.foyang.pisca.core.domain.settings.AppearanceStore
import tech.foyang.pisca.core.model.Appearance
import tech.foyang.pisca.core.model.ThemeMode
import kotlin.time.Instant

/**
 * L'apparence dans DataStore, par appareil. Une valeur illisible (taille hors bornes, thème
 * inconnu) se lit comme la valeur par défaut de son champ : un fichier abîmé ne bloque pas l'app.
 */
public class DataStoreAppearance(
    private val store: DataStore<Preferences>,
    private val clock: FarmClock,
) : AppearanceStore {
    override val appearance: Flow<Appearance> = store.data.map { it.toAppearance() }.distinctUntilChanged()

    override suspend fun update(change: (Appearance) -> Appearance): Appearance {
        var saved: Appearance? = null
        store.edit { preferences ->
            val next = change(preferences.toAppearance()).copy(updatedAt = clock.now())
            preferences.write(next)
            saved = next
        }
        return checkNotNull(saved)
    }

    private fun Preferences.toAppearance(): Appearance =
        Appearance(
            theme = ThemeMode.of(this[THEME]),
            palette = this[PALETTE],
            typePairing = this[TYPE_PAIRING],
            textScalePercent = this[TEXT_SCALE]?.takeIf { it in Appearance.TEXT_SCALE_RANGE } ?: Appearance.DEFAULT_TEXT_SCALE_PERCENT,
            updatedAt = this[UPDATED_AT]?.let(Instant::fromEpochMilliseconds),
        )

    private fun MutablePreferences.write(appearance: Appearance) {
        this[THEME] = appearance.theme.code
        appearance.palette?.let { this[PALETTE] = it } ?: remove(PALETTE)
        appearance.typePairing?.let { this[TYPE_PAIRING] = it } ?: remove(TYPE_PAIRING)
        this[TEXT_SCALE] = appearance.textScalePercent
        appearance.updatedAt?.let { this[UPDATED_AT] = it.toEpochMilliseconds() }
    }

    public companion object {
        private val THEME = stringPreferencesKey("theme")
        private val PALETTE = stringPreferencesKey("palette")
        private val TYPE_PAIRING = stringPreferencesKey("typePairing")
        private val TEXT_SCALE = intPreferencesKey("textScalePercent")
        private val UPDATED_AT = longPreferencesKey("updatedAt")

        /** Le fichier DataStore de l'apparence, à inclure dans la sauvegarde. */
        public const val FILE_NAME: String = "appearance.preferences_pb"

        /** Un seul DataStore par fichier tant que [scope] vit : l'app le crée une fois. */
        public fun store(
            directory: String,
            scope: CoroutineScope,
        ): DataStore<Preferences> =
            PreferenceDataStoreFactory.createWithPath(scope = scope, produceFile = { "$directory/$FILE_NAME".toPath() })

        /** L'apparence de l'appareil dans [directory] : à créer une fois, comme [store]. */
        public fun inDirectory(
            directory: String,
            scope: CoroutineScope,
            clock: FarmClock,
        ): DataStoreAppearance = DataStoreAppearance(store(directory, scope), clock)
    }
}
