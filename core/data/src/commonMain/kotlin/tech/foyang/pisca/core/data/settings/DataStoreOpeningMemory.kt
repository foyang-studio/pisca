package tech.foyang.pisca.core.data.settings

import androidx.datastore.core.DataStore
import androidx.datastore.core.IOException
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import kotlinx.coroutines.flow.first
import tech.foyang.pisca.core.domain.settings.OpeningMemory

/**
 * La dernière ouverture vue, dans le fichier des réglages de l'appareil. Un fichier illisible ne bloque pas le démarrage :
 * l'ouverture longue se rejoue, c'est tout ce qu'on y perd.
 */
public class DataStoreOpeningMemory(
    private val store: DataStore<Preferences>,
) : OpeningMemory {
    override suspend fun lastSeen(): String? =
        try {
            store.data.first()[LAST_SEEN]
        } catch (_: IOException) {
            null
        }

    override suspend fun markSeen(build: String) {
        try {
            store.edit { it[LAST_SEEN] = build }
        } catch (_: IOException) {
            // Non retenu : l'ouverture longue se rejouera.
        }
    }

    private companion object {
        val LAST_SEEN = stringPreferencesKey("lastSeenOpening")
    }
}
