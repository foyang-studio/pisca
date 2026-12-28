package tech.foyang.pisca.android

import android.os.StrictMode

/**
 * En débogage, le fil principal ne lit ni n'écrit le disque, ne va pas sur le réseau et n'annonce pas d'appel lent :
 * l'app s'arrête aussitôt, sur la ligne fautive (ENF-3.4, Q5). Ajouter `penaltyLog` différerait l'arrêt.
 *
 * StrictMode ne voit pas tout : le pilote SQLite embarqué lit en code natif, et un calcul long ne se signale pas. Les
 * DAO sont donc gardés à part, par `DataRulesTest`.
 */
internal fun watchMainThread() {
    StrictMode.setThreadPolicy(
        StrictMode.ThreadPolicy
            .Builder()
            .detectDiskReads()
            .detectDiskWrites()
            .detectNetwork()
            .detectCustomSlowCalls()
            .penaltyDeath()
            .build(),
    )
}
