package tech.foyang.pisca.core.ui.opening

import android.os.Process
import android.os.SystemClock

internal actual fun processUptimeMillis(): Long = SystemClock.uptimeMillis() - Process.getStartUptimeMillis()
