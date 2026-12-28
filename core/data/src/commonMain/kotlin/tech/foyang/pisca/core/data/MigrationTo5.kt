package tech.foyang.pisca.core.data

import androidx.room3.RenameColumn
import androidx.room3.migration.AutoMigrationSpec
import androidx.sqlite.SQLiteConnection
import androidx.sqlite.execSQL

/**
 * Du schéma 4 au schéma 5. Les lots déjà écrits reçoivent l'espèce de leur ferme. Les lignes d'outbox en attente suivent les
 * nouveaux noms : le serveur n'en connaîtra pas d'autres. Un guillemet dans un texte saisi est précédé d'une barre oblique
 * inverse, donc `"fish":` ne peut être qu'une clé.
 */
@RenameColumn(tableName = "batch", fromColumnName = "fingerlingPriceMinor", toColumnName = "unitPriceMinor")
@RenameColumn(tableName = "weighing_event", fromColumnName = "fish", toColumnName = "count")
internal class MigrationTo5 : AutoMigrationSpec {
    override suspend fun onPostMigrate(connection: SQLiteConnection) {
        connection.execSQL("UPDATE batch SET speciesId = (SELECT speciesId FROM farm WHERE farm.farmId = batch.farmId)")
        connection.execSQL(
            """UPDATE outbox SET payload = replace(payload, '"fish":', '"count":') WHERE entityType = 'weighing_event'""",
        )
        connection.execSQL(
            """
            UPDATE outbox SET payload = json_insert(
                replace(payload, '"fingerlingPriceMinor"', '"unitPriceMinor"'),
                '$.speciesId', (SELECT speciesId FROM batch WHERE batch.id = outbox.entityId),
                '$.changedFields[#]', 'speciesId'
            ) WHERE entityType = 'batch'
            """.trimIndent(),
        )
    }
}
