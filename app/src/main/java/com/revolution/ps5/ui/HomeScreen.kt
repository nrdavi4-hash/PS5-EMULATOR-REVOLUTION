package com.revolution.ps5.ui

import android.app.Activity
import android.app.AlertDialog
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import com.revolution.ps5.MainActivity
import com.revolution.ps5.emulator.CompatibilityChecker
import com.revolution.ps5.emulator.SystemInfo
import com.revolution.ps5.games.Game

class HomeScreen(private val activity: Activity) {
    private val bg = Color.rgb(8, 14, 35)
    private val panel = Color.rgb(20, 31, 61)
    private val muted = Color.rgb(166, 185, 220)
    private val accent = Color.rgb(75, 145, 255)

    fun show(selectedGame: Game? = null) {
        val scroll = ScrollView(activity).apply {
            isFillViewport = true
            setBackgroundColor(bg)
        }
        val root = LinearLayout(activity).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(24), dp(20), dp(28))
            background = GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                intArrayOf(Color.rgb(11, 23, 55), bg, Color.rgb(5, 10, 25))
            )
        }

        val top = LinearLayout(activity).apply { gravity = Gravity.CENTER_VERTICAL }
        top.addView(TextView(activity).apply {
            text = "PS5  |  REVOLUTION"
            textSize = 17f
            setTextColor(Color.WHITE)
            typeface = Typeface.create("sans-serif-medium", Typeface.BOLD)
            letterSpacing = .08f
        }, LinearLayout.LayoutParams(0, -2, 1f))
        top.addView(TextView(activity).apply {
            text = "ALPHA 0.2"
            textSize = 10f
            setTextColor(Color.WHITE)
            setPadding(dp(10), dp(7), dp(10), dp(7))
            background = rounded(Color.rgb(31, 66, 119), 30f)
        })
        root.addView(top)

        root.addView(TextView(activity).apply {
            text = "Bem-vindo de volta"
            textSize = 27f
            setTextColor(Color.WHITE)
            typeface = Typeface.DEFAULT_BOLD
            setPadding(0, dp(30), 0, dp(4))
        })
        root.addView(TextView(activity).apply {
            text = "Sua central experimental de jogos no Android."
            textSize = 14f
            setTextColor(muted)
        })

        val hero = LinearLayout(activity).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(20), dp(20), dp(20))
            background = GradientDrawable(
                GradientDrawable.Orientation.LEFT_RIGHT,
                intArrayOf(Color.rgb(27, 75, 143), Color.rgb(25, 43, 91), Color.rgb(31, 31, 72))
            ).apply { cornerRadius = dp(22).toFloat() }
            elevation = dp(5).toFloat()
        }
        hero.addView(TextView(activity).apply {
            text = "PLAY  YOUR  GAMES"
            textSize = 11f
            letterSpacing = .16f
            setTextColor(Color.rgb(190, 218, 255))
        })
        hero.addView(TextView(activity).apply {
            text = "Uma nova experiência\ncomeça aqui."
            textSize = 25f
            setTextColor(Color.WHITE)
            typeface = Typeface.DEFAULT_BOLD
            setPadding(0, dp(10), 0, dp(8))
        })
        hero.addView(TextView(activity).apply {
            text = "Biblioteca, informações do aparelho e ferramentas experimentais em um só lugar."
            textSize = 13f
            setTextColor(Color.rgb(220, 231, 250))
        })
        hero.addView(Button(activity).apply {
            text = "＋  Adicionar arquivo de jogo"
            isAllCaps = false
            setTextColor(Color.WHITE)
            background = rounded(accent, 12f)
            setOnClickListener { (activity as? MainActivity)?.selectGameFile() }
        }, LinearLayout.LayoutParams(-1, dp(48)).apply { topMargin = dp(18) })
        root.addView(hero, LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(24) })

        section(root, "CONTINUAR")
        val gameText = selectedGame?.let {
            "${it.displayName}\nArquivo .${it.extension.uppercase()} identificado. A execução de jogos PS5 ainda não está implementada."
        } ?: "Nenhum jogo selecionado. Adicione um arquivo para identificá-lo."
        card(root, selectedGame?.displayName ?: "Nenhum jogo selecionado", gameText)

        section(root, "CENTRAL DO CONSOLE")
        action(root, "▦", "Biblioteca de jogos", "Identificar arquivos adicionados") {
            AlertDialog.Builder(activity).setTitle("Biblioteca de jogos")
                .setMessage(gameText)
                .setPositiveButton("Adicionar arquivo") { _, _ ->
                    (activity as? MainActivity)?.selectGameFile()
                }.setNegativeButton("Fechar", null).show()
        }
        action(root, "◈", "Desempenho do dispositivo", "CPU, Android e arquitetura") {
            AlertDialog.Builder(activity).setTitle("Informações do dispositivo")
                .setMessage(SystemInfo.summary()).setPositiveButton("OK", null).show()
        }
        action(root, "◇", "Diagnóstico gráfico", "Consulta informativa de recursos Vulkan") {
            AlertDialog.Builder(activity).setTitle("Diagnóstico Vulkan")
                .setMessage(com.revolution.ps5.graphics.VulkanInfo.summary(activity))
                .setPositiveButton("OK", null).show()
        }
        action(root, "⚙", "Estado da emulação", "Ver o que está implementado") {
            AlertDialog.Builder(activity).setTitle("Estado do projeto")
                .setMessage(
                    "Identificação PKG: disponível\nBiblioteca: experimental\nDiagnóstico: disponível\n\n${CompatibilityChecker.emulatorStatus()}\n\nA interface não confirma compatibilidade com jogos PS5."
                ).setPositiveButton("Entendi", null).show()
        }
        root.addView(TextView(activity).apply {
            text = "PS5 EMULATOR REVOLUTION • PROJETO EXPERIMENTAL\nInterface inspirada no PlayStation 5. Não é um produto oficial da Sony."
            textSize = 10f
            gravity = Gravity.CENTER
            setTextColor(Color.rgb(120, 142, 180))
            setPadding(0, dp(28), 0, dp(8))
        })
        scroll.addView(root)
        activity.setContentView(scroll)
    }

    private fun section(root: LinearLayout, title: String) {
        root.addView(TextView(activity).apply {
            text = title
            textSize = 11f
            letterSpacing = .14f
            setTextColor(Color.rgb(145, 177, 226))
            typeface = Typeface.DEFAULT_BOLD
            setPadding(0, dp(24), 0, dp(4))
        })
    }

    private fun card(root: LinearLayout, title: String, detail: String) {
        val box = LinearLayout(activity).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16), dp(15), dp(16), dp(15))
            background = rounded(panel, 16f)
        }
        box.addView(TextView(activity).apply {
            text = title; textSize = 16f; setTextColor(Color.WHITE)
            typeface = Typeface.DEFAULT_BOLD
        })
        box.addView(TextView(activity).apply {
            text = detail; textSize = 12f; setTextColor(muted)
            setPadding(0, dp(6), 0, 0)
        })
        root.addView(box, LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(10) })
    }

    private fun action(root: LinearLayout, symbol: String, title: String, detail: String, click: () -> Unit) {
        val row = LinearLayout(activity).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(15), dp(14), dp(13), dp(14))
            background = rounded(panel, 15f)
            isClickable = true
            isFocusable = true
            setOnClickListener { click() }
        }
        row.addView(TextView(activity).apply {
            text = symbol; textSize = 25f; gravity = Gravity.CENTER
            setTextColor(Color.rgb(132, 184, 255))
            background = rounded(Color.rgb(31, 54, 94), 12f)
        }, LinearLayout.LayoutParams(dp(48), dp(48)))
        val labels = LinearLayout(activity).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(12), 0, dp(6), 0)
        }
        labels.addView(TextView(activity).apply {
            text = title; textSize = 15f; setTextColor(Color.WHITE)
            typeface = Typeface.DEFAULT_BOLD
        })
        labels.addView(TextView(activity).apply {
            text = detail; textSize = 11f; setTextColor(muted)
            setPadding(0, dp(4), 0, 0)
        })
        row.addView(labels, LinearLayout.LayoutParams(0, -2, 1f))
        row.addView(TextView(activity).apply {
            text = "ABRIR"; textSize = 10f
            setTextColor(Color.rgb(143, 190, 255))
            typeface = Typeface.DEFAULT_BOLD
        })
        root.addView(row, LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(9) })
    }

    private fun rounded(color: Int, radius: Float) =
        GradientDrawable().apply { setColor(color); cornerRadius = dp(radius.toInt()).toFloat() }

    private fun dp(value: Int) = (value * activity.resources.displayMetrics.density).toInt()
}