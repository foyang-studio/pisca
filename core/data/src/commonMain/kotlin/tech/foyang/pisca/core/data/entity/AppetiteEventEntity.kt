package tech.foyang.pisca.core.data.entity

import androidx.room3.Embedded
import androidx.room3.Entity
import androidx.room3.ForeignKey
import androidx.room3.Index
import androidx.room3.PrimaryKey

/** L'appétit noté après un repas (CA-22.1). */
@Entity(
    tableName = "appetite_event",
    foreignKeys = [ForeignKey(entity = BatchEntity::class, parentColumns = ["id"], childColumns = ["batchId"])],
    indices = [Index(value = ["farmId", "batchId"]), Index(value = ["batchId"]), Index(value = ["reversesId"], unique = true)],
)
public data class AppetiteEventEntity(
    @PrimaryKey val id: String,
    val farmId: String,
    val batchId: String,
    val mealId: String,
    val appetite: String,
    @Embedded val meta: EventMeta,
)
