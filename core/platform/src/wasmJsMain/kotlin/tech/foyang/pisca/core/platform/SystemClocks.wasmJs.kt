package tech.foyang.pisca.core.platform

/** `performance.now()` part de l'ouverture de la page : c'est le lancement de l'application web. */
internal actual fun platformUptimeMillis(): Long = performanceNow().toLong()

@OptIn(kotlin.js.ExperimentalWasmJsInterop::class)
private fun performanceNow(): Double = js("performance.now()")
