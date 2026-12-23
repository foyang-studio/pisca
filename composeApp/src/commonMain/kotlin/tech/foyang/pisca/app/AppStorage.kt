package tech.foyang.pisca.app

import tech.foyang.pisca.core.data.PiscaDatabase

/**
 * Où l'app garde ses données : le dossier des fichiers (apparence, journal de plantage) et la base de
 * la ferme, ouverte à la première demande. Chaque plateforme fournit le sien (`appStorage`).
 */
public class AppStorage internal constructor(
    internal val directory: String,
    internal val database: () -> PiscaDatabase,
)
