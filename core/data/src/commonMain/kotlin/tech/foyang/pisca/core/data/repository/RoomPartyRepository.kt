package tech.foyang.pisca.core.data.repository

import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import tech.foyang.pisca.core.data.PiscaDatabase
import tech.foyang.pisca.core.data.entity.PartyEntity
import tech.foyang.pisca.core.data.entity.PartyFarmEntity
import tech.foyang.pisca.core.data.write.ENTITY_PAYLOAD_VERSION
import tech.foyang.pisca.core.data.write.LocalWriter
import tech.foyang.pisca.core.data.write.OutboxScope
import tech.foyang.pisca.core.data.write.WriteScope
import tech.foyang.pisca.core.data.write.upsertOutbox
import tech.foyang.pisca.core.domain.farm.PartyRepository
import tech.foyang.pisca.core.model.FarmId
import tech.foyang.pisca.core.model.Party
import tech.foyang.pisca.core.model.PiscaId

/**
 * Le contact part dans l'outbox du compte, le lien dans celle de la ferme (ADR-015 §1) : en M6, un
 * contact n'est servi qu'à travers un lien d'une ferme où l'on a un rôle.
 */
public class RoomPartyRepository(
    private val db: PiscaDatabase,
    private val writer: LocalWriter,
) : PartyRepository {
    override suspend fun add(
        farmId: FarmId,
        name: String,
        phone: String?,
    ): Party =
        writer.write {
            requireFarm(farmId)
            val party = Party(PiscaId.new(), name, phone)
            val stamp = stamp()
            partyWrites.insert(
                PartyEntity(
                    id = party.id.value,
                    name = name,
                    phone = phone,
                    recordedAt = stamp.recordedAt,
                    seq = stamp.seq,
                    deviceId = stamp.deviceId,
                    source = stamp.source.code,
                    importBatchId = null,
                    deletedAt = null,
                ),
            )
            upsertOutbox(
                scope = OutboxScope.Account,
                entityType = PARTY,
                entityId = party.id.value,
                before = null,
                after =
                    buildJsonObject {
                        put("v", ENTITY_PAYLOAD_VERSION)
                        put("id", party.id.value)
                        put("name", name)
                        put("phone", phone)
                        put("seq", stamp.seq)
                    },
            )
            insertLink(party.id, farmId)
            party
        }

    override suspend fun link(
        partyId: PiscaId,
        farmId: FarmId,
    ) {
        writer.write {
            requireFarm(farmId)
            requireNotNull(db.partyDao().party(partyId.value)) { "Contact inconnu : ${partyId.value}" }
            val existing = db.partyDao().link(partyId.value, farmId.value)
            when {
                existing == null -> insertLink(partyId, farmId)
                existing.deletedAt != null -> reviveLink(existing)
            }
        }
    }

    override suspend fun partiesOf(farmId: FarmId): List<Party> =
        db.partyDao().partiesOf(farmId.value).map { Party(PiscaId.of(it.id), it.name, it.phone) }

    private suspend fun WriteScope.requireFarm(farmId: FarmId) {
        requireNotNull(db.farmDao().farm(farmId.value)) { "Ferme inconnue : ${farmId.value}" }
    }

    private suspend fun WriteScope.insertLink(
        partyId: PiscaId,
        farmId: FarmId,
    ) {
        val stamp = stamp()
        val link =
            PartyFarmEntity(
                id = PiscaId.new().value,
                partyId = partyId.value,
                farmId = farmId.value,
                recordedAt = stamp.recordedAt,
                seq = stamp.seq,
                deviceId = stamp.deviceId,
                source = stamp.source.code,
                importBatchId = null,
                deletedAt = null,
            )
        partyWrites.insert(link)
        linkOutbox(before = null, after = link)
    }

    private suspend fun WriteScope.linkOutbox(
        before: PartyFarmEntity?,
        after: PartyFarmEntity,
    ) {
        upsertOutbox(OutboxScope.Farm(FarmId.of(after.farmId)), LINK, after.id, before?.payload(), after.payload())
    }

    /** `deletedAt` n'y figure que si le lien est effacé. */
    private fun PartyFarmEntity.payload(): JsonObject =
        buildJsonObject {
            put("v", ENTITY_PAYLOAD_VERSION)
            put("id", id)
            put("partyId", partyId)
            put("farmId", farmId)
            put("seq", seq)
            deletedAt?.let { put("deletedAt", it) }
        }

    /** Un lien effacé puis relié : la même ligne revit, l'index unique (partyId, farmId) l'impose. */
    private suspend fun WriteScope.reviveLink(link: PartyFarmEntity) {
        val stamp = stamp()
        val revived =
            link.copy(
                recordedAt = stamp.recordedAt,
                seq = stamp.seq,
                deviceId = stamp.deviceId,
                source = stamp.source.code,
                deletedAt = null,
            )
        partyWrites.update(revived)
        linkOutbox(before = link, after = revived)
    }

    private companion object {
        const val PARTY = "party"
        const val LINK = "party_farm"
    }
}
