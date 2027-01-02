package tech.foyang.pisca.core.domain.husbandry

/**
 * Défait un « Nourri » par un événement inverse (CA-21.3) : le repas redevient à donner, son appétit ne compte plus, et le
 * journal garde les deux écritures. Pendant les dix secondes d'« Annuler » comme après, l'écriture est la même.
 */
public class UndoFed(
    private val journal: HusbandryJournal,
) {
    /** @throws HusbandryRefusedException si [fed] est déjà défait ; rien n'est alors écrit. */
    public suspend operator fun invoke(
        batch: Batch,
        fed: HusbandryEvent,
    ): Unit = journal.reverse(batch.farmId, batch.id, fed)
}
