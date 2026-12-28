package tech.foyang.pisca.core.data.entity

import androidx.room3.Embedded
import androidx.room3.Entity
import androidx.room3.ForeignKey
import androidx.room3.Index
import androidx.room3.PrimaryKey

/** La clôture d'un lot (US-13). [remainder] : ce qui restait, ou vide si l'éleveur ne l'a pas dit. Son inverse rouvre le lot. */
@Entity(
    tableName = "closure_event",
    foreignKeys = [ForeignKey(entity = BatchEntity::class, parentColumns = ["id"], childColumns = ["batchId"])],
    indices = [Index(value = ["farmId", "batchId"]), Index(value = ["batchId"]), Index(value = ["reversesId"], unique = true)],
)
public data class ClosureEventEntity(
    @PrimaryKey val id: String,
    val farmId: String,
    val batchId: String,
    val remainder: String?,
    @Embedded val meta: EventMeta,
)
