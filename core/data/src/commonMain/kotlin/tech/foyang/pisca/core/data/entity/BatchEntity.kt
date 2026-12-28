package tech.foyang.pisca.core.data.entity

import androidx.room3.Entity
import androidx.room3.ForeignKey
import androidx.room3.Index
import androidx.room3.PrimaryKey

/**
 * L'en-tête d'un lot (US-11). Ce qui n'a pas été donné reste vide : ni zéro, ni valeur du pack. [speciesId] est l'espèce de
 * la ferme à la création du lot : corriger la ferme ensuite ne change pas ses anciens lots. [unitPriceMinor] : le prix d'un animal.
 */
@Entity(
    tableName = "batch",
    foreignKeys = [
        ForeignKey(entity = FarmEntity::class, parentColumns = ["farmId"], childColumns = ["farmId"]),
        ForeignKey(entity = TankEntity::class, parentColumns = ["id"], childColumns = ["tankId"]),
    ],
    indices = [Index(value = ["farmId"]), Index(value = ["tankId"])],
)
public data class BatchEntity(
    @PrimaryKey val id: String,
    val farmId: String,
    val tankId: String,
    val stockedOn: String,
    val stockedCount: Long?,
    val stockedWeightG: Long?,
    val unitPriceMinor: Long?,
    val currency: String?,
    val targetWeightG: Long?,
    val recordedAt: Long,
    val seq: Long,
    val deviceId: String,
    val source: String,
    val importBatchId: String?,
    val deletedAt: Long?,
    val speciesId: String?,
)
