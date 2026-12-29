package tech.foyang.pisca.core.data.entity

import androidx.room3.Embedded
import androidx.room3.Entity
import androidx.room3.ForeignKey
import androidx.room3.Index
import androidx.room3.PrimaryKey

/**
 * Une pesée telle qu'elle a été saisie : un poids total de [count] animaux, les poids un par un ([gramsEach], séparés par
 * des virgules), ou un poids moyen estimé.
 */
@Entity(
    tableName = "weighing_event",
    foreignKeys = [ForeignKey(entity = BatchEntity::class, parentColumns = ["id"], childColumns = ["batchId"])],
    indices = [Index(value = ["farmId", "batchId"]), Index(value = ["batchId"]), Index(value = ["reversesId"], unique = true)],
)
public data class WeighingEventEntity(
    @PrimaryKey val id: String,
    val farmId: String,
    val batchId: String,
    val count: Long?,
    val totalG: Long?,
    val gramsEach: String?,
    val estimatedMeanG: Long?,
    @Embedded val meta: EventMeta,
)
