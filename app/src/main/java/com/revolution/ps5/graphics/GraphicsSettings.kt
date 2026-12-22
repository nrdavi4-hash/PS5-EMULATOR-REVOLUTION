
package com.revolution.ps5.graphics

data class GraphicsSettings(
    val resolutionScale: Float = 1.0f,
    val frameLimit: Int = 30,
    val useVulkanWhenAvailable: Boolean = true
)
