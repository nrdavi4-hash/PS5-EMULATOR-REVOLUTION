
package com.revolution.ps5.emulator

interface EmulationCore {
    val name: String

    fun initialize(): CoreResult
    fun loadTitle(uri: String): CoreResult
    fun start(): CoreResult
    fun stop()
}

data class CoreResult(
    val success: Boolean,
    val message: String
)

class UnavailableCore : EmulationCore {

    override val name = "Experimental Core"

    override fun initialize() =
        CoreResult(false, "Núcleo de emulação ainda não implementado.")

    override fun loadTitle(uri: String) =
        CoreResult(false, "Carregamento de jogos não disponível.")

    override fun start() =
        CoreResult(false, "Execução ainda não disponível.")

    override fun stop() = Unit
}
