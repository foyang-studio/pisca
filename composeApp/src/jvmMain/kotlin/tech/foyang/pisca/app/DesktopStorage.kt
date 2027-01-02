package tech.foyang.pisca.app

import tech.foyang.pisca.core.data.PISCA_DATABASE_FILE
import tech.foyang.pisca.core.data.newerPiscaDatabase
import tech.foyang.pisca.core.data.piscaDatabase

/** Les données de l'app dans [directory], le dossier de données du poste. */
public fun appStorage(directory: String): AppStorage =
    AppStorage(
        directory,
        "$directory/$PISCA_DATABASE_FILE",
        { newerPiscaDatabase(directory) },
    ) { piscaDatabase(directory, AppDispatchers.io) }
