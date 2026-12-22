
package com.revolution.ps5.emulator

object CompatibilityChecker {

    fun inspectFile(name: String): String {
        return when {
            name.endsWith(".pkg", ignoreCase = true) ->
                "Extensão PKG identificada. Isso não confirma compatibilidade PS5."

            else ->
                "Formato de arquivo não reconhecido."
        }
    }

    fun emulatorStatus(): String {
        return "Execução de jogos PS5 não implementada."
    }
}
