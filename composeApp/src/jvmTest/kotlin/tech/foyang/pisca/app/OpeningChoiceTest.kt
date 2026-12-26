package tech.foyang.pisca.app

import tech.foyang.pisca.core.designsystem.opening.OpeningVersion
import kotlin.test.Test
import kotlin.test.assertEquals

/** Quelle ouverture jouer, d'après la dernière vue (ADR-004). */
class OpeningChoiceTest {
    @Test
    fun `premier lancement ou memoire illisible, l'ouverture longue`() = assertEquals(OpeningVersion.Long, openingFor("2", lastSeen = null))

    @Test
    fun `deja vue pour ce versionCode, l'ouverture courte`() = assertEquals(OpeningVersion.Short, openingFor("2", lastSeen = "2"))

    @Test
    fun `apres une mise a jour, la longue de nouveau`() = assertEquals(OpeningVersion.Long, openingFor("3", lastSeen = "2"))
}
