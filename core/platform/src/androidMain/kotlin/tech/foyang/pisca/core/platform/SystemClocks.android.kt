package tech.foyang.pisca.core.platform

import android.os.Process
import android.os.SystemClock

internal actual fun platformUptimeMillis(): Long = SystemClock.uptimeMillis() - Process.getStartUptimeMillis()
