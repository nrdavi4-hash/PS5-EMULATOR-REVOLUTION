
package com.revolution.ps5.ui

import android.app.Activity
import android.view.Gravity
import android.widget.LinearLayout
import android.widget.TextView
import com.revolution.ps5.games.GameRepository

class GameLibraryScreen(
    private val activity: Activity,
    private val repository: GameRepository
) {

    fun createView(): LinearLayout {
        val layout = LinearLayout(activity).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(24, 24, 24, 24)
        }

        layout.addView(TextView(activity).apply {
            text = "Biblioteca de jogos"
            textSize = 22f
        })

        val games = repository.getAll()

        if (games.isEmpty()) {
            layout.addView(TextView(activity).apply {
                text = "Nenhum arquivo adicionado."
            })
        } else {
            games.forEach { game ->
                layout.addView(TextView(activity).apply {
                    text = game.displayName
                    textSize = 16f
                })
            }
        }

        return layout
    }
}
