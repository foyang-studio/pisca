package tech.foyang.pisca.core.data.entity

import androidx.room3.ColumnInfo
import androidx.room3.Entity
import androidx.room3.ForeignKey
import androidx.room3.Index
import androidx.room3.PrimaryKey

/**
 * Une unité de mesure nommée par l'éleveur (CA-29.3) ; [measuringBox] : celle de l'accueil. Son poids est un
 * événement, [UnitWeightEventEntity].
 */
@Entity(
    tableName = "feeding_unit",
    foreignKeys = [ForeignKey(entity = FarmEntity::class, parentColumns = ["farmId"], childColumns = ["farmId"])],
    indices = [Index(value = ["farmId"])],
)
public data class FeedingUnitEntity(
    @PrimaryKey val id: String,
    val farmId: String,
    val name: String?,
    @ColumnInfo(defaultValue = "0") val measuringBox: Boolean,
    @ColumnInfo(defaultValue = "1") val inUse: Boolean,
    val recordedAt: Long,
    val seq: Long,
    val deviceId: String,
    val source: String,
    val importBatchId: String?,
    val deletedAt: Long?,
)
