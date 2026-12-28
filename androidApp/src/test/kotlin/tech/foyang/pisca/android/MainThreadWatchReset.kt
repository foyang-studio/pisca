package tech.foyang.pisca.android

import android.os.StrictMode
import org.junit.rules.ExternalResource

/**
 * Retire la surveillance du fil principal après un test. Robolectric garde le même fil pour tous : sans cela, l'app du
 * test suivant démarrerait déjà surveillée, ce qui n'arrive jamais sur un téléphone.
 */
class MainThreadWatchReset : ExternalResource() {
    override fun after() = StrictMode.setThreadPolicy(StrictMode.ThreadPolicy.LAX)
}
