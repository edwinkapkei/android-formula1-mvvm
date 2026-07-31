package com.edwinkapkei.formula1.utilities

import co.touchlab.kermit.Logger
import co.touchlab.kermit.Severity

object AppLogger {
    fun init(debug: Boolean) {
        Logger.setMinSeverity(if (debug) Severity.Debug else Severity.Info)
    }

    fun i(tag: String, message: String) {
        Logger.i(tag = tag) { message }
    }
}
