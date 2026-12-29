package tech.foyang.pisca.core.data.entity

import androidx.room3.Entity
import androidx.room3.ForeignKey
import androidx.room3.Index
import androidx.room3.PrimaryKey

/**
 * Un bac. Sa forme fixe les colonnes renseignées : longueur et largeur pour un bac rectangulaire,
 * diamètre pour un bac rond, aucune pour un volume connu. Le volume est figé à l'enregistrement.
 * Colonnes du modèle documenté (conception-produit §7 : forme, dimensions, volume, type), plus le
 * mode d'alimentation du bac (CA-20b.1). [archivedAt] : le bac ne sert plus, son histoire reste (ADR-006 §1).
 */
@Entity(
    tableName = "tank",
    foreignKeys = [ForeignKey(entity = FarmEntity::class, parentColumns = ["farmId"], childColumns = ["farmId"])],
    indices = [Index(value = ["farmId"])],
)
public data class TankEntity(
    @PrimaryKey val id: String,
    val farmId: String,
    val name: String,
    val type: String,
    val shape: String,
    val lengthCm: Int?,
    val widthCm: Int?,
    val diameterCm: Int?,
    val waterDepthCm: Int?,
    val volumeLiters: Long,
    val feedingMode: String,
    val recordedAt: Long,
    val seq: Long,
    val deviceId: String,
    val source: String,
    val importBatchId: String?,
    val deletedAt: Long?,
    val archivedAt: Long? = null,
)
