package tech.foyang.pisca.core.data.settings

import androidx.datastore.core.DataStore
import androidx.datastore.core.IOException
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import kotlinx.coroutines.flow.first
import tech.foyang.pisca.core.domain.welcome.WelcomeMemory
import tech.foyang.pisca.core.domain.welcome.WelcomeProgress

/** L'accueil en cours, dans le fichier des réglages de l'appareil : la base n'a pas à connaître une ferme inachevée. */
public class DataStoreWelcomeMemory(
    private val store: DataStore<Preferences>,
) : WelcomeMemory {
    override suspend fun read(): WelcomeProgress? =
        try {
            store.data.first()[PROGRESS]?.let(::welcomeProgress)
        } catch (_: IOException) {
            null
        }

    override suspend fun keep(progress: WelcomeProgress) {
        try {
            store.edit { it[PROGRESS] = progress.toJson() }
        } catch (_: IOException) {
            // Non gardé : l'accueil continue, il repartirait du début après une coupure.
        }
    }

    override suspend fun forget() {
        try {
            store.edit { it.remove(PROGRESS) }
        } catch (_: IOException) {
            // Resté là : sans effet tant qu'une ferme existe.
        }
    }

    private companion object {
        val PROGRESS = stringPreferencesKey("welcomeProgress")
    }
}
