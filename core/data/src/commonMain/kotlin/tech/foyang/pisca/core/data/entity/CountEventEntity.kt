package tech.foyang.pisca.core.data.entity

import androidx.room3.Embedded
import androidx.room3.Entity
import androidx.room3.ForeignKey
import androidx.room3.Index
import androidx.room3.PrimaryKey

/** Un comptage total ou partiel. */
@Entity(
    tableName = "count_event",
    foreignKeys = [ForeignKey(entity = BatchEntity::class, parentColumns = ["id"], childColumns = ["batchId"])],
    indices = [Index(value = ["farmId", "batchId"]), Index(value = ["batchId"]), Index(value = ["reversesId"], unique = true)],
)
public data class CountEventEntity(
    @PrimaryKey val id: String,
    val farmId: String,
    val batchId: String,
    val count: Long,
    val partial: Boolean,
    @Embedded val meta: EventMeta,
)
