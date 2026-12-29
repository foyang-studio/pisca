package tech.foyang.pisca.core.domain.welcome

/**
 * L'accueil en cours, gardé sur l'appareil (ENF-2.5) : une coupure, ou le système qui ferme l'app, n'efface pas ce qui est
 * déjà répondu. Un appareil qui ne peut pas le garder ne bloque pas l'accueil.
 */
public interface WelcomeMemory {
    /** L'accueil laissé en route ; `null` s'il n'y en a pas, ou s'il est illisible. */
    public suspend fun read(): WelcomeProgress?

    public suspend fun keep(progress: WelcomeProgress)

    /** La ferme est créée : il n'y a plus rien à reprendre. */
    public suspend fun forget()

    /** Rien n'est gardé : pour un test ou une image. */
    public object None : WelcomeMemory {
        override suspend fun read(): WelcomeProgress? = null

        override suspend fun keep(progress: WelcomeProgress) {}

        override suspend fun forget() {}
    }
}
