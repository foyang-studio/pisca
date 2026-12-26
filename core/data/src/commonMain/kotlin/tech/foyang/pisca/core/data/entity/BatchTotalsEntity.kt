package tech.foyang.pisca.core.data.entity

import androidx.room3.Entity
import androidx.room3.ForeignKey
import androidx.room3.Index
import androidx.room3.PrimaryKey

/** Projection des événements d'un lot (ADR-006 §1) : écrite avec eux, reconstructible, jamais envoyée au serveur. */
@Entity(
    tableName = "batch_totals",
    foreignKeys = [ForeignKey(entity = BatchEntity::class, parentColumns = ["id"], childColumns = ["batchId"])],
    indices = [Index(value = ["farmId"])],
)
public data class BatchTotalsEntity(
    @PrimaryKey val batchId: String,
    val farmId: String,
    val deaths: Long,
    val sold: Long,
    val salesWithoutCount: Long,
    val fedG: Long,
    val mealsWithoutGrams: Long,
)
