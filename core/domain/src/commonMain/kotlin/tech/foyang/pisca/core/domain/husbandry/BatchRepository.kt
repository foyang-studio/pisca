package tech.foyang.pisca.core.domain.husbandry

import tech.foyang.pisca.core.model.BatchId
import tech.foyang.pisca.core.model.FarmId

/** Les lots d'une ferme. Une écriture impossible lève [HusbandryRefusedException] et n'enregistre rien. */
public interface BatchRepository {
    /** Démarre un lot (US-11). Un bac a au plus un lot actif (CA-11.2). */
    public suspend fun start(
        farmId: FarmId,
        draft: BatchDraft,
    ): Batch

    /** Reprend un lot en cours (US-10) : l'en-tête et ses événements d'ouverture, en une transaction. */
    public suspend fun takeOver(
        farmId: FarmId,
        takeover: Takeover,
    ): Batch

    /**
     * Clôture un lot (US-13), quel que soit son effectif : l'éleveur décide. Le bac est libre, le lot reste consultable et
     * n'accepte plus d'écriture (CA-13.2).
     */
    public suspend fun close(
        farmId: FarmId,
        batchId: BatchId,
        remainder: BatchRemainder? = null,
    ): Batch

    /** Rouvre un lot clôturé, par un événement inverse : la clôture reste écrite. Refusé si le bac a un autre lot actif. */
    public suspend fun reopen(
        farmId: FarmId,
        batchId: BatchId,
    ): Batch

    public suspend fun batch(
        farmId: FarmId,
        batchId: BatchId,
    ): Batch?

    /** Les lots de la ferme, clôturés compris, dans l'ordre de leur création. */
    public suspend fun batches(farmId: FarmId): List<Batch>

    public suspend fun totals(
        farmId: FarmId,
        batchId: BatchId,
    ): BatchTotals?
}
