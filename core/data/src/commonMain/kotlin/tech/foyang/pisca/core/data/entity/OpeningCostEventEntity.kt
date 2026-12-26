package tech.foyang.pisca.core.data.entity

import androidx.room3.Embedded
import androidx.room3.Entity
import androidx.room3.ForeignKey
import androidx.room3.Index
import androidx.room3.PrimaryKey

/** Ce qui était déjà dépensé à la reprise (CA-10.1). */
@Entity(
    tableName = "opening_cost_event",
    foreignKeys = [ForeignKey(entity = BatchEntity::class, parentColumns = ["id"], childColumns = ["batchId"])],
    indices = [Index(value = ["farmId", "batchId"]), Index(value = ["batchId"]), Index(value = ["reversesId"], unique = true)],
)
public data class OpeningCostEventEntity(
    @PrimaryKey val id: String,
    val farmId: String,
    val batchId: String,
    val feedBags: Long,
    val bagPriceMinor: Long,
    val otherMinor: Long,
    val currency: String,
    @Embedded val meta: EventMeta,
)
