package tech.foyang.pisca.core.data.entity

import androidx.room3.ColumnInfo
import androidx.room3.Embedded
import androidx.room3.Entity
import androidx.room3.ForeignKey
import androidx.room3.Index
import androidx.room3.PrimaryKey

/**
 * Des poissons vendus. [countEstimated] : vendus au kilo, le nombre est déduit du poids moyen. Le total n'est rempli qu'à
 * la reprise (CA-10.1) ; l'argent des ventes arrive en M3.
 */
@Entity(
    tableName = "sale_event",
    foreignKeys = [ForeignKey(entity = BatchEntity::class, parentColumns = ["id"], childColumns = ["batchId"])],
    indices = [Index(value = ["farmId", "batchId"]), Index(value = ["batchId"]), Index(value = ["reversesId"], unique = true)],
)
public data class SaleEventEntity(
    @PrimaryKey val id: String,
    val farmId: String,
    val batchId: String,
    val count: Long?,
    val weightG: Long?,
    val totalMinor: Long?,
    val currency: String?,
    @Embedded val meta: EventMeta,
    @ColumnInfo(defaultValue = "0") val countEstimated: Boolean,
)
