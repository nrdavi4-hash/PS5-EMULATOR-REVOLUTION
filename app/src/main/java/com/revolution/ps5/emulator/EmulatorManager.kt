
package com.revolution.ps5.emulator

class EmulatorManager(
    private val core: EmulationCore = UnavailableCore()
) {
    fun initialize(): CoreResult {
        return core.initialize()
    }

    fun status(): String {
        return core.name
    }

    fun stop() {
        core.stop()
    }
}
