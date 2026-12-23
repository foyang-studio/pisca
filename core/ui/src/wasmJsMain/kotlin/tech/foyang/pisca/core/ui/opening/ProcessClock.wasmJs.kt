package tech.foyang.pisca.core.ui.opening

/** `performance.now()` part de l'ouverture de la page : c'est le lancement de l'application web. */
internal actual fun processUptimeMillis(): Long = performanceNow().toLong()

@OptIn(kotlin.js.ExperimentalWasmJsInterop::class)
private fun performanceNow(): Double = js("performance.now()")
