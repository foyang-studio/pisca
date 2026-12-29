package tech.foyang.pisca.core.data.repository

import tech.foyang.pisca.core.data.write.LocalWriter
import tech.foyang.pisca.core.data.write.WriteScope
import tech.foyang.pisca.core.domain.farm.FarmCorrection
import tech.foyang.pisca.core.domain.farm.FarmRules
import tech.foyang.pisca.core.domain.husbandry.HusbandryRefusal
import tech.foyang.pisca.core.domain.tank.TankDraft
import tech.foyang.pisca.core.domain.welcome.FarmDraft
import tech.foyang.pisca.core.model.FarmId

/**
 * La ferme corrigée en une transaction, tout ou rien (ADR-006 §1 : une entité se modifie librement). Seul ce
 * qui change est écrit, avec sa ligne d'outbox ; un bac retiré est effacé logiquement, car le serveur doit
 * l'apprendre.
 */
public class RoomFarmCorrection(
    private val writer: LocalWriter,
) : FarmCorrection {
    override suspend fun correct(
        farmId: FarmId,
        draft: FarmDraft,
    ): FarmDraft {
        require(draft.tanks.isNotEmpty()) { "Une ferme sans bac (CA-01.5)" }
        require(FarmRules.nameFits(draft.name)) { "Nom de ferme trop long (CA-01.1)" }
        return writer.write {
            correctFarm(farmId, draft)
            draft.copy(name = FarmRules.name(draft.name), tanks = correctTanks(farmId, draft.tanks))
        }
    }

    private suspend fun WriteScope.correctFarm(
        farmId: FarmId,
        draft: FarmDraft,
    ) {
        val before = checkNotNull(db.farmDao().farm(farmId.value)) { "Ferme inconnue : ${farmId.value}" }
        val after =
            before.copy(
                name = FarmRules.name(draft.name),
                countryCode = draft.countryCode,
                timeZone = draft.timeZone,
                speciesId = draft.speciesId,
                cycleStarted = draft.cycleStarted,
                measuringBoxGrams = draft.measuringBoxGrams,
            )
        if (after == before) return
        farmWrites.update(after)
        farmOutbox(before, after)
        val grams = after.measuringBoxGrams
        if (grams == before.measuringBoxGrams) return
        if (grams == null) retireMeasuringBox(farmId) else weighMeasuringBox(farmId, grams)
    }

    private suspend fun WriteScope.correctTanks(
        farmId: FarmId,
        drafts: List<TankDraft>,
    ): List<TankDraft> {
        // Lus par la ferme : un brouillon ne peut pas toucher au bac d'une autre. Un bac archivé n'y figure pas, et reste.
        val before = db.activeTanks(farmId).associateBy { it.id }
        val kept = drafts.mapNotNull { it.id?.value }.toSet()
        require(before.keys.containsAll(kept)) { "Bac inconnu dans cette ferme : ${kept - before.keys}" }
        // Une méthode ne s'active que réglée : sans son pourcentage ou ses quantités, le plan de repas ne se lirait plus.
        drafts.forEach { draft ->
            val tankId = draft.id?.value ?: return@forEach
            if (!db.feedingChoices(farmId, tankId).fits(draft.feedingMode)) refuse(HusbandryRefusal.IncompleteFeeding)
        }
        val changed = drafts.mapNotNull { draft -> draft.id?.let { corrected(before.getValue(it.value), draft) } }
        // ADR-006 §1 : un bac ne s'efface que si rien n'y renvoie.
        val lots = db.batchesOf(farmId).filter { it.details.tankId.value in before.keys - kept }
        if (lots.isNotEmpty()) {
            refuse(
                if (lots.any { it.closedOn == null }) HusbandryRefusal.TankOccupied else HusbandryRefusal.TankHasHistory,
            )
        }
        val removed = (before - kept).values.map { it.copy(deletedAt = writtenAt) }
        (changed + removed).filter { it != before[it.id] }.forEach { tank ->
            tankWrites.update(tank)
            tankOutbox(before.getValue(tank.id), tank)
        }
        return drafts.map { draft -> draft.copy(name = draft.name.trim(), id = draft.id ?: insertTank(farmId, draft).id) }
    }
}
