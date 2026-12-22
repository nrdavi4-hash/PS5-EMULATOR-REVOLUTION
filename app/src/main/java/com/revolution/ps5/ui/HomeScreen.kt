
package com.revolution.ps5.ui

import android.app.Activity
import android.app.AlertDialog
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import com.revolution.ps5.MainActivity
import com.revolution.ps5.emulator.SystemInfo

class HomeScreen(private val activity: Activity) {

    fun show() {
        val layout = LinearLayout(activity).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(24, 32, 24, 32)
        }

        val title = TextView(activity).apply {
            text = "PS5 EMULATOR REVOLUTION"
            textSize = 24f
            gravity = Gravity.CENTER
        }

        val subtitle = TextView(activity).apply {
            text = "Android Experimental Project • v0.1.0"
            textSize = 14f
            gravity = Gravity.CENTER
        }

        layout.addView(title)
        layout.addView(subtitle)

        layout.addView(Button(activity).apply {
            text = "Selecionar arquivo PKG"
            setOnClickListener {
                (activity as MainActivity).selectGameFile()
            }
        })

        layout.addView(Button(activity).apply {
            text = "Informações do dispositivo"
            setOnClickListener {
                AlertDialog.Builder(activity)
                    .setTitle("Hardware")
                    .setMessage(SystemInfo.summary())
                    .setPositiveButton("OK", null)
                    .show()
            }
        })

        layout.addView(Button(activity).apply {
            text = "Sobre o projeto"
            setOnClickListener {
                AlertDialog.Builder(activity)
                    .setTitle("PS5 Revolution")
                    .setMessage(
                        "Protótipo experimental. Ainda não executa jogos PS5."
                    )
                    .setPositiveButton("OK", null)
                    .show()
            }
        })

        activity.setContentView(layout)
    }
}
