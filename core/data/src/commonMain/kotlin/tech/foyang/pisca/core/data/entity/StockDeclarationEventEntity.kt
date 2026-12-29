package tech.foyang.pisca.core.data.entity

import androidx.room3.Embedded
import androidx.room3.Entity
import androidx.room3.ForeignKey
import androidx.room3.Index
import androidx.room3.PrimaryKey

/** L'effectif déclaré : une fourchette, ou « je ne sais pas » quand les deux bornes sont vides (CA-10.6). */
@Entity(
    tableName = "stock_declaration_event",
    foreignKeys = [ForeignKey(entity = BatchEntity::class, parentColumns = ["id"], childColumns = ["batchId"])],
    indices = [Index(value = ["farmId", "batchId"]), Index(value = ["batchId"]), Index(value = ["reversesId"], unique = true)],
)
public data class StockDeclarationEventEntity(
    @PrimaryKey val id: String,
    val farmId: String,
    val batchId: String,
    val low: Long?,
    val high: Long?,
    @Embedded val meta: EventMeta,
)
