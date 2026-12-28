package tech.foyang.pisca.core.domain.settings

/** Ce que l'appareil retient de l'écran d'ouverture : la version longue se voit une fois par version de l'app (ADR-004). */
public interface OpeningMemory {
    /** La dernière version de l'app dont l'ouverture a été vue ; `null` si aucune, ou si elle est illisible. */
    public suspend fun lastSeen(): String?

    /** L'ouverture de [build] a été vue : elle s'est terminée, ou un toucher l'a abrégée. */
    public suspend fun markSeen(build: String)
}
