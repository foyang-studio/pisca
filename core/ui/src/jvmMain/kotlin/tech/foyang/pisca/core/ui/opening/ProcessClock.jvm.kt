package tech.foyang.pisca.core.ui.opening

import java.lang.management.ManagementFactory

internal actual fun processUptimeMillis(): Long = ManagementFactory.getRuntimeMXBean().uptime
