package tech.foyang.pisca.core.data.entity

import androidx.room3.Entity
import androidx.room3.PrimaryKey

/**
 * L'installation : une seule ligne, propre à l'appareil, donc sans `farmId`.
 *
 * @property deviceId l'identifiant de l'installation (ADR-006 §2). Il est régénéré à une
 *   restauration sur un autre appareil (ADR-015 §4, en M2).
 * @property activeFarmId la ferme active (ADR-015 §1). Elle vit dans la base, pas dans un fichier à
 *   part : l'accueil l'écrit dans la transaction qui crée la ferme et ses bacs. Il n'existe donc
 *   jamais de ferme créée par l'accueil sans être active (Revue de la #20).
 */
@Entity(tableName = "installation")
public data class InstallationEntity(
    @PrimaryKey val id: Int,
    val deviceId: String,
    val activeFarmId: String?,
)
