package com.revolution.ps4.ui

import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.MotionEvent
import android.view.Surface
import android.view.SurfaceHolder
import android.view.SurfaceView
import android.view.View
import android.widget.Button
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.TextView

class TouchControlsView(context: Context) : FrameLayout(context) {

    // Carrega a biblioteca nativa C++ (ps4emu)
    companion object {
        init {
            System.loadLibrary("ps4emu")
        }

        // Códigos de mapeamento dos botões
        const val BTN_CROSS = 1     // X
        const val BTN_CIRCLE = 2    // Círculo
        const val BTN_SQUARE = 3    // Quadrado
        const val BTN_TRIANGLE = 4  // Triângulo
    }

    // Declaração das funções nativas (JNI) implementadas no main.cpp
    private external fun sendButtonInput(buttonCode: Int, isPressed: Boolean)
    external fun launchGame(gameTitle: String): Boolean
    external fun setSurface(surface: Surface?)

    // Cores e estilos da interface
    private val whiteSoft = Color.argb(210, 255, 255, 255)
    private val ctrlBg = Color.argb(45, 40, 45, 60)
    private val ctrlStroke = Color.argb(120, 255, 255, 255)

    init {
        layoutParams = LayoutParams(-1, -1)

        // SurfaceView em tela cheia (camada inferior onde o C++ desenha o vídeo)
        val surfaceView = SurfaceView(context).apply {
            layoutParams = LayoutParams(-1, -1)
            holder.addCallback(object : SurfaceHolder.Callback {
                override fun surfaceCreated(holder: SurfaceHolder) {
                    setSurface(holder.surface)
                }

                override fun surfaceChanged(holder: SurfaceHolder, format: Int, width: Int, height: Int) {
                    setSurface(holder.surface)
                }

                override fun surfaceDestroyed(holder: SurfaceHolder) {
                    setSurface(null)
                }
            })
        }
        addView(surfaceView)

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

    // Cria o visual dos analógicos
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

    // Organiza os 4 botões de ação em cruz
    private fun actionButtonsLayout(): View {
        return FrameLayout(context).apply {
            val size = dp(46)

            // Triângulo (Superior)
            addView(createButton("△", Color.rgb(0, 200, 150), BTN_TRIANGLE).apply {
                layoutParams = LayoutParams(size, size).apply {
                    gravity = Gravity.TOP or Gravity.CENTER_HORIZONTAL
                }
            })

            // Círculo (Direita)
            addView(createButton("◯", Color.rgb(255, 100, 100), BTN_CIRCLE).apply {
                layoutParams = LayoutParams(size, size).apply {
                    gravity = Gravity.CENTER_VERTICAL or Gravity.END
                }
            })

            // X (Inferior)
            addView(createButton("✕", Color.rgb(50, 153, 255), BTN_CROSS).apply {
                layoutParams = LayoutParams(size, size).apply {
                    gravity = Gravity.BOTTOM or Gravity.CENTER_HORIZONTAL
                }
            })

            // Quadrado (Esquerda)
            addView(createButton("☐", Color.rgb(180, 100, 255), BTN_SQUARE).apply {
                layoutParams = LayoutParams(size, size).apply {
                    gravity = Gravity.CENTER_VERTICAL or Gravity.START
                }
            })
        }
    }

    // Cria cada botão e conecta o evento de toque ao JNI
    private fun createButton(icon: String, color: Int, buttonCode: Int): Button {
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

            // Captura pressionar e soltar para enviar em tempo real para o C++
            setOnTouchListener { v, event ->
                when (event.action) {
                    MotionEvent.ACTION_DOWN -> {
                        sendButtonInput(buttonCode, true)
                        alpha = 0.6f // Feedback visual ao pressionar
                        true
                    }
                    MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                        sendButtonInput(buttonCode, false)
                        alpha = 1.0f // Restaura opacidade
                        v.performClick()
                        true
                    }
                    else -> false
                }
            }
        }
    }

    // Conversor de DP para Pixels
    private fun dp(value: Int): Int {
        return (value * resources.displayMetrics.density).toInt()
    }
}
