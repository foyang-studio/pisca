package tech.foyang.pisca.core.data.entity

import androidx.room3.Embedded
import androidx.room3.Entity
import androidx.room3.ForeignKey
import androidx.room3.Index
import androidx.room3.PrimaryKey

/** Le poids d'une unité pleine, à partir de sa date d'effet (ADR-006 §4). [appliesToPast] : il vaut aussi pour les repas d'avant. */
@Entity(
    tableName = "unit_weight_event",
    foreignKeys = [ForeignKey(entity = FeedingUnitEntity::class, parentColumns = ["id"], childColumns = ["unitId"])],
    indices = [Index(value = ["farmId"]), Index(value = ["unitId"]), Index(value = ["reversesId"], unique = true)],
)
public data class UnitWeightEventEntity(
    @PrimaryKey val id: String,
    val farmId: String,
    val unitId: String,
    val fullG: Long,
    val effectiveFrom: String,
    val feedId: String?,
    val appliesToPast: Boolean,
    @Embedded val meta: EventMeta,
)
