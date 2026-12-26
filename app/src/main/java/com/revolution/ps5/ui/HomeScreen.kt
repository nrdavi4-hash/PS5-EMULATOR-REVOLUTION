package com.revolution.ps5.ui

import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import com.revolution.ps5.MainActivity

class HomeScreen(private val activity: MainActivity) {

    private val bgColor = Color.rgb(16, 20, 28)
    private val cardColor = Color.rgb(26, 32, 44)
    private val accentColor = Color.rgb(0, 140, 255)
    private val textPrimary = Color.WHITE
    private val textSecondary = Color.rgb(170, 180, 195)

    // Exibe a tela inicial, opcionalmente mostrando informações de um jogo recém-selecionado
    fun show(game: Any? = null) {
        val root = LinearLayout(activity).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setBackgroundColor(bgColor)
            setPadding(dp(24), dp(40), dp(24), dp(24))
        }

        // Título do emulador
        root.addView(TextView(activity).apply {
            text = "REVOLUTION PS4/PS5"
            setTextColor(textPrimary)
            textSize = 24f
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
            setPadding(0, 0, 0, dp(8))
        })

        // Subtítulo
        root.addView(TextView(activity).apply {
            text = "Importe a pasta descompactada do jogo (com eboot.bin)"
            setTextColor(textSecondary)
            textSize = 14f
            gravity = Gravity.CENTER
            setPadding(0, 0, 0, dp(32))
        })

        // Botão principal: Importar Pasta do Jogo (ex: Sonic Mania)
        root.addView(createActionButton("Importar Pasta do Jogo", accentColor) {
            activity.selectGameFolder()
        }.apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                dp(54)
            ).apply {
                setMargins(0, 0, 0, dp(16))
            }
        })

        // Botão secundário: Selecionar Arquivo Único (.elf / .bin)
        root.addView(createActionButton("Selecionar Arquivo Único", cardColor) {
            activity.selectGameFile()
        }.apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                dp(54)
            ).apply {
                setMargins(0, 0, 0, dp(24))
            }
        })

        // Área de status / jogo detectado
        if (game != null) {
            val statusCard = LinearLayout(activity).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(dp(16), dp(16), dp(16), dp(16))
                background = GradientDrawable().apply {
                    cornerRadius = dp(12).toFloat()
                    setColor(cardColor)
                    setStroke(dp(1), accentColor)
                }
            }

            statusCard.addView(TextView(activity).apply {
                text = "Arquivo detectado:"
                setTextColor(accentColor)
                textSize = 12f
                typeface = Typeface.DEFAULT_BOLD
            })

            statusCard.addView(TextView(activity).apply {
                text = game.toString()
                setTextColor(textPrimary)
                textSize = 14f
                setPadding(0, dp(4), 0, 0)
            })

            root.addView(statusCard, LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ))
        }

        activity.setContentView(root)
    }

    private fun createActionButton(label: String, color: Int, onClick: () -> Unit): Button {
        return Button(activity).apply {
            text = label
            setTextColor(textPrimary)
            textSize = 15f
            typeface = Typeface.DEFAULT_BOLD
            isAllCaps = false
            background = GradientDrawable().apply {
                cornerRadius = dp(12).toFloat()
                setColor(color)
            }
            setOnClickListener { onClick() }
        }
    }

    private fun dp(value: Int): Int {
        return (value * activity.resources.displayMetrics.density).toInt()
    }
}
