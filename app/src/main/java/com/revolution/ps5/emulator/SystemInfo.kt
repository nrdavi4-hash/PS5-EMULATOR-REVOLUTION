
package com.revolution.ps5.emulator

import android.os.Build

object SystemInfo {

    fun summary(): String {
        return """
            Fabricante: ${Build.MANUFACTURER}
            Modelo: ${Build.MODEL}
            Android: ${Build.VERSION.RELEASE}
            SDK: ${Build.VERSION.SDK_INT}
            Arquitetura: ${Build.SUPPORTED_ABIS.joinToString()}
        """.trimIndent()
    }
}
