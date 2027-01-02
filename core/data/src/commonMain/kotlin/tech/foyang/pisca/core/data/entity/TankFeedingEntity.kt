package tech.foyang.pisca.core.data.entity

import androidx.room3.Entity
import androidx.room3.ForeignKey
import androidx.room3.Index
import androidx.room3.PrimaryKey

/**
 * Les réglages d'alimentation d'un bac (US-29) ; sa méthode est dans [TankEntity.feedingMode]. Sans ligne, l'app propose.
 * [times] et [ownQuantities] sont des tableaux JSON : ils se lisent et se remplacent toujours en entier. Chaque
 * quantité porte l'heure de son repas. `null` dans
 * [overReferencePct] et [overReferenceDays] garde la valeur du pack ; dans [rationTable], l'éleveur n'a pas choisi, et la
 * table suit la proposition de l'app.
 */
@Entity(
    tableName = "tank_feeding",
    foreignKeys = [
        ForeignKey(entity = FarmEntity::class, parentColumns = ["farmId"], childColumns = ["farmId"]),
        ForeignKey(entity = TankEntity::class, parentColumns = ["id"], childColumns = ["tankId"]),
    ],
    indices = [Index(value = ["farmId"])],
)
public data class TankFeedingEntity(
    @PrimaryKey val tankId: String,
    val farmId: String,
    val times: String,
    val pace: String,
    val rationTable: String?,
    val ownPct: Double?,
    val ownQuantities: String,
    val overReferenceEnabled: Boolean,
    val overReferencePct: String?,
    val overReferenceDays: Int?,
    val recordedAt: Long,
    val seq: Long,
    val deviceId: String,
    val source: String,
    val importBatchId: String?,
    val deletedAt: Long?,
)
