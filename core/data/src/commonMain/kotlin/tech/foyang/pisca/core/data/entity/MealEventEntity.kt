package tech.foyang.pisca.core.data.entity

import androidx.room3.Embedded
import androidx.room3.Entity
import androidx.room3.ForeignKey
import androidx.room3.Index
import androidx.room3.PrimaryKey

/**
 * Un repas donné, avec sa place au plan ([rank] sur [mealsOfDay], ADR-006 §4). [grams] ou bien [halfUnits] et [unitId] : les
 * grammes d'un repas en unités sont absents, jamais à zéro.
 */
@Entity(
    tableName = "meal_event",
    foreignKeys = [ForeignKey(entity = BatchEntity::class, parentColumns = ["id"], childColumns = ["batchId"])],
    indices = [Index(value = ["farmId", "batchId"]), Index(value = ["batchId"]), Index(value = ["reversesId"], unique = true)],
)
public data class MealEventEntity(
    @PrimaryKey val id: String,
    val farmId: String,
    val batchId: String,
    val plannedDate: String,
    val plannedTime: String,
    val rank: Int,
    val mealsOfDay: Int,
    val grams: Long?,
    val halfUnits: Long?,
    val unitId: String?,
    val mode: String,
    val pace: String,
    val feedId: String?,
    val referenceG: Long?,
    val packVersion: String?,
    @Embedded val meta: EventMeta,
)
