package tech.foyang.pisca.core.domain.husbandry

import tech.foyang.pisca.core.model.BatchId
import tech.foyang.pisca.core.model.FarmId
import tech.foyang.pisca.core.model.RecordSource
import kotlin.time.Instant

/** Le journal d'un lot, en ajout seul. Une écriture impossible lève [HusbandryRefusedException] et n'enregistre rien. */
public interface HusbandryJournal {
    /**
     * Enregistre [entry], arrivé à [at] ; `null` : maintenant. Pour corriger un événement d'ouverture : l'annuler, puis
     * le réécrire à la même heure avec [RecordSource.Takeover].
     */
    public suspend fun record(
        farmId: FarmId,
        batchId: BatchId,
        entry: HusbandryEntry,
        at: Instant? = null,
        source: RecordSource = RecordSource.Entry,
    ): HusbandryEvent

    /** Annule [event] par un événement inverse. L'original reste écrit. */
    public suspend fun reverse(
        farmId: FarmId,
        batchId: BatchId,
        event: HusbandryEvent,
    )

    /** Les événements de ces [kinds], annulés compris, dans l'ordre du journal : `occurredAt`, puis `seq`. */
    public suspend fun events(
        farmId: FarmId,
        batchId: BatchId,
        kinds: Set<EntryKind> = EntryKind.entries.toSet(),
    ): List<HusbandryEvent>
}
