package tech.foyang.pisca.core.platform

import java.lang.management.ManagementFactory

internal actual fun platformUptimeMillis(): Long = ManagementFactory.getRuntimeMXBean().uptime
