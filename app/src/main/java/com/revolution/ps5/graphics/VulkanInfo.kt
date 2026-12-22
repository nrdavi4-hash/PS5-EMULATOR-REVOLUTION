
package com.revolution.ps5.graphics

import android.content.Context
import android.os.Build

object VulkanInfo {

    fun summary(context: Context): String {
        val level = context.packageManager
            .getSystemAvailableFeatures()
            .any { it.name?.contains("vulkan") == true }

        return if (level) {
            "O Android informa recursos relacionados ao Vulkan."
        } else {
            "Não foi identificado um recurso Vulkan nessa consulta."
        } + "\nAndroid SDK: ${Build.VERSION.SDK_INT}"
    }
}
