package com.revolution.ps4.ui

import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.TextView

class TouchControlsView(context: Context) : FrameLayout(context) {

    private val whiteSoft = Color.argb(210, 255, 255, 255)
    private val ctrlBg = Color.argb(45, 40, 45, 60)
    private val ctrlStroke = Color.argb(120, 255, 255, 255)

    init {
        layoutParams = LayoutParams(-1, -1)

        // Analógico Esquerdo (L3)
        addView(analogStickView("L").apply {
            layoutParams = LayoutParams(dp(84), dp(84)).apply {
                gravity = Gravity.BOTTOM or Gravity.START
                setMargins(dp(40), 0, 0, dp(40))
            }
        })

        // Analógico Direito (R3)
        addView(analogStickView("R").apply {
            layoutParams = LayoutParams(dp(84), dp(84)).apply {
                gravity = Gravity.BOTTOM or Gravity.END
                setMargins(0, 0, dp(160), dp(40))
            }
        })

        // Botões de Ação (Triângulo, Bola, X, Quadrado)
        addView(actionButtonsLayout().apply {
            layoutParams = LayoutParams(dp(130), dp(130)).apply {
                gravity = Gravity.BOTTOM or Gravity.END
                setMargins(0, 0, dp(20), dp(20))
            }
        })
    }

    private fun analogStickView(label: String): View {
        return LinearLayout(context).apply {
            gravity = Gravity.CENTER
            background = GradientDrawable().apply {
                shape = GradientDrawable.OVAL
                setColor(ctrlBg)
                setStroke(dp(2), ctrlStroke)
            }
            addView(TextView(context).apply {
                text = label
                setTextColor(whiteSoft)
                typeface = Typeface.DEFAULT_BOLD
                textSize = 15f
            })
        }
    }

    private fun actionButtonsLayout(): View {
        return FrameLayout(context).apply {
            val size = dp(46)
            
            // Triângulo (Superior)
            addView(createButton("△", Color.rgb(255, 100, 100)).apply {
                layoutParams = LayoutParams(size, size).apply { gravity = Gravity.TOP or Gravity.CENTER_HORIZONTAL }
            })
            // Círculo (Direita)
            addView(createButton("◯", Color.rgb(255, 100, 100)).apply {
                layoutParams = LayoutParams(size, size).apply { gravity = Gravity.CENTER_VERTICAL or Gravity.END }
            })
            // X (Inferior)
            addView(createButton("✕", Color.rgb(50, 153, 255)).apply {
                layoutParams = LayoutParams(size, size).apply { gravity = Gravity.BOTTOM or Gravity.CENTER_HORIZONTAL }
            })
            // Quadrado (Esquerda)
            addView(createButton("☐", Color.rgb(180, 100, 255)).apply {
                layoutParams = LayoutParams(size, size).apply { gravity = Gravity.CENTER_VERTICAL or Gravity.START }
            })
        }
    }

    private fun createButton(icon: String, color: Int): Button {
        return Button(context).apply {
            text = icon
            setTextColor(color)
            typeface = Typeface.DEFAULT_BOLD
            textSize = 17f
            stateListAnimator = null
            background = GradientDrawable().apply {
                shape = GradientDrawable.OVAL
                setColor(ctrlBg)
                setStroke(dp(2), color)
            }
        }
    }

    private fun dp(value: Int): Int {
        return (value * resources.displayMetrics.density).toInt()
    }
}
