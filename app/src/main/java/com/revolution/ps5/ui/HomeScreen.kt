package com.revolution.ps5.ui

import android.app.Activity
import android.app.AlertDialog
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.HorizontalScrollView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import com.revolution.ps5.MainActivity
import com.revolution.ps5.emulator.CompatibilityChecker
import com.revolution.ps5.emulator.SystemInfo
import com.revolution.ps5.games.Game

class HomeScreen(private val activity: Activity) {
    private val bg = Color.rgb(5, 10, 27)
    private val panel = Color.rgb(16, 28, 58)
    private val muted = Color.rgb(166, 190, 226)
    private val accent = Color.rgb(0, 125, 255)
    private val white = Color.WHITE

    fun show(selectedGame: Game? = null) {
        val scroll = ScrollView(activity).apply {
            isFillViewport = true
            setBackgroundColor(bg)
        }
        val root = LinearLayout(activity).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(18), dp(22), dp(18), dp(28))
            background = GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                intArrayOf(Color.rgb(9, 24, 62), bg, Color.rgb(3, 7, 20))
            )
        }

        val header = LinearLayout(activity).apply {
            gravity = Gravity.CENTER_VERTICAL
        }
        header.addView(TextView(activity).apply {
            text = "◉"
            textSize = 31f
            setTextColor(Color.rgb(95, 170, 255))
            typeface = Typeface.DEFAULT_BOLD
            setPadding(0, 0, dp(10), 0)
        })
        header.addView(LinearLayout(activity).apply {
            orientation = LinearLayout.VERTICAL
            addView(TextView(activity).apply {
                text = "PS5 Emulator Revolution"
                textSize = 19f
                setTextColor(white)
                typeface = Typeface.create("sans-serif", Typeface.BOLD)
            })
            addView(TextView(activity).apply {
                text = "CENTRAL EXPERIMENTAL PARA ANDROID"
                textSize = 9f
                letterSpacing = .12f
                setTextColor(muted)
            })
        }, LinearLayout.LayoutParams(0, -2, 1f))
        header.addView(TextView(activity).apply {
            text = "ALPHA"
            textSize = 10f
            setTextColor(white)
            setPadding(dp(11), dp(7), dp(11), dp(7))
            background = rounded(Color.rgb(25, 74, 143), 30)
        })
        root.addView(header)

        val nav = LinearLayout(activity).apply {
            gravity = Gravity.CENTER_VERTICAL
            setPadding(0, dp(18), 0, dp(4))
        }
        listOf("⌂  Início", "▣  Jogos", "▤  Arquivos", "⚙  Ajustes").forEachIndexed { index, label ->
            val item = TextView(activity).apply {
                text = label
                textSize = 11f
                gravity = Gravity.CENTER
                setTextColor(if (index == 0) white else muted)
                setPadding(dp(11), dp(11), dp(11), dp(11))
                if (index == 0) background = rounded(Color.rgb(0, 91, 205), 24)
                setOnClickListener {
                    when (index) {
                        0 -> show(selectedGame)
                        1, 2 -> showLibraryInfo(selectedGame)
                        3 -> showSettings()
                    }
                }
            }
            nav.addView(item, LinearLayout.LayoutParams(0, -2, 1f))
        }
        root.addView(nav)

        val hero = LinearLayout(activity).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(22), dp(20), dp(20))
            background = GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                intArrayOf(Color.rgb(0, 91, 194), Color.rgb(20, 52, 115), Color.rgb(22, 27, 73))
            ).apply { cornerRadius = dp(22).toFloat() }
            elevation = dp(7).toFloat()
        }
        hero.addView(TextView(activity).apply {
            text = "SUA CENTRAL DE JOGOS"
            textSize = 10f
            letterSpacing = .18f
            setTextColor(Color.rgb(194, 222, 255))
        })
        hero.addView(TextView(activity).apply {
            text = selectedGame?.displayName ?: "Bem-vindo ao\nPS5 Emulator Revolution"
            textSize = 25f
            setTextColor(white)
            typeface = Typeface.DEFAULT_BOLD
            setPadding(0, dp(10), 0, dp(7))
        })
        hero.addView(TextView(activity).apply {
            text = if (selectedGame != null)
                "Arquivo identificado: .${selectedGame.extension.uppercase()}. A execução de jogos PS5 ainda não está implementada."
            else
                "Organize seus arquivos e consulte as informações do seu dispositivo em uma interface inspirada no console."
            textSize = 13f
            setTextColor(Color.rgb(220, 234, 255))
        })
        val add = Button(activity).apply {
            text = "＋   Adicionar jogo"
            isAllCaps = false
            textSize = 14f
            setTextColor(white)
            background = rounded(Color.rgb(0, 117, 255), 13)
            setOnClickListener { (activity as? MainActivity)?.selectGameFile() }
        }
        hero.addView(add, LinearLayout.LayoutParams(-1, dp(48)).apply { topMargin = dp(18) })
        root.addView(hero, LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(18) })

        section(root, "JOGOS EM DESTAQUE")
        val gamesRow = LinearLayout(activity).apply { orientation = LinearLayout.HORIZONTAL }
        val horizontal = HorizontalScrollView(activity).apply {
            isHorizontalScrollBarEnabled = false
            addView(gamesRow)
        }
        val cards = listOf(
            Triple("BIBLIOTECA", "Seus arquivos", intArrayOf(Color.rgb(0, 104, 220), Color.rgb(21, 38, 92))),
            Triple("ARQUIVOS", "Adicionar jogo", intArrayOf(Color.rgb(54, 71, 112), Color.rgb(22, 30, 60))),
            Triple("SISTEMA", "Diagnóstico", intArrayOf(Color.rgb(25, 105, 120), Color.rgb(16, 42, 75)))
        )
        cards.forEachIndexed { index, item ->
            val tile = LinearLayout(activity).apply {
                orientation = LinearLayout.VERTICAL
                gravity = Gravity.BOTTOM
                setPadding(dp(14), dp(14), dp(14), dp(14))
                background = GradientDrawable(
                    GradientDrawable.Orientation.TL_BR, item.third
                ).apply { cornerRadius = dp(17).toFloat() }
                setOnClickListener {
                    when (index) {
                        0 -> showLibraryInfo(selectedGame)
                        1 -> (activity as? MainActivity)?.selectGameFile()
                        2 -> showGraphicsInfo()
                    }
                }
            }
            tile.addView(TextView(activity).apply {
                text = when (index) { 0 -> "▣"; 1 -> "+"; else -> "◈" }
                textSize = 34f
                setTextColor(white)
            })
            tile.addView(TextView(activity).apply {
                text = item.first
                textSize = 9f
                letterSpacing = .12f
                setTextColor(Color.rgb(194, 220, 255))
                setPadding(0, dp(9), 0, dp(3))
            })
            tile.addView(TextView(activity).apply {
                text = item.second
                textSize = 15f
                typeface = Typeface.DEFAULT_BOLD
                setTextColor(white)
            })
            gamesRow.addView(tile, LinearLayout.LayoutParams(dp(150), dp(145)).apply {
                rightMargin = dp(10)
            })
        }
        root.addView(horizontal, LinearLayout.LayoutParams(-1, -2))

        section(root, "ACESSO RÁPIDO")
        infoRow(root, "▦", "Biblioteca de jogos", "Consultar arquivo selecionado") {
            showLibraryInfo(selectedGame)
        }
        infoRow(root, "◈", "Desempenho do dispositivo", "CPU, Android e arquitetura") {
            AlertDialog.Builder(activity).setTitle("Informações do dispositivo")
                .setMessage(SystemInfo.summary()).setPositiveButton("OK", null).show()
        }
        infoRow(root, "◇", "Diagnóstico gráfico", "Consulta informativa de recursos Vulkan") {
            showGraphicsInfo()
        }
        infoRow(root, "⚙", "Estado do projeto", "Ver recursos disponíveis e pendentes") {
            AlertDialog.Builder(activity).setTitle("Estado da emulação")
                .setMessage(
                    "Identificação de arquivos: experimental\nBiblioteca: básica\nDiagnóstico: informativo\n\n${CompatibilityChecker.emulatorStatus()}\n\nEsta interface não executa jogos de PS5."
                ).setPositiveButton("Entendi", null).show()
        }

        section(root, "CONTROLES TOUCH • DEMONSTRAÇÃO")
        root.addView(controllerPad())
        root.addView(TextView(activity).apply {
            text = "Os controles são demonstrativos nesta versão. Eles ainda não enviam comandos para um motor de emulação."
            textSize = 10f
            gravity = Gravity.CENTER
            setTextColor(muted)
            setPadding(dp(8), dp(8), dp(8), dp(4))
        })

        root.addView(TextView(activity).apply {
            text = "PS5 EMULATOR REVOLUTION • PROJETO EXPERIMENTAL\nInterface inspirada no PlayStation. Não é um produto oficial da Sony."
            textSize = 9f
            gravity = Gravity.CENTER
            setTextColor(Color.rgb(112, 137, 180))
            setPadding(0, dp(24), 0, dp(8))
        })
        scroll.addView(root)
        activity.setContentView(scroll)
    }

    private fun controllerPad(): View {
        val area = LinearLayout(activity).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(8), dp(12), dp(8), dp(12))
            background = rounded(Color.rgb(10, 18, 40), 20)
        }
        val directions = LinearLayout(activity).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
        }
        directions.addView(touchButton("▲"))
        val middle = LinearLayout(activity).apply {
            gravity = Gravity.CENTER
        }
        middle.addView(touchButton("◀"))
        middle.addView(touchButton("●"))
        middle.addView(touchButton("▶"))
        directions.addView(middle)
        directions.addView(touchButton("▼"))
        area.addView(directions, LinearLayout.LayoutParams(0, -2, 1f))

        val actions = LinearLayout(activity).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
        }
        val top = LinearLayout(activity).apply { gravity = Gravity.CENTER }
        top.addView(touchButton("△"))
        val bottom = LinearLayout(activity).apply { gravity = Gravity.CENTER }
        bottom.addView(touchButton("□"))
        bottom.addView(touchButton("×"))
        bottom.addView(touchButton("○"))
        actions.addView(top)
        actions.addView(bottom)
        area.addView(actions, LinearLayout.LayoutParams(0, -2, 1f))
        return area
    }

    private fun touchButton(symbol: String): TextView = TextView(activity).apply {
        text = symbol
        textSize = 18f
        gravity = Gravity.CENTER
        setTextColor(white)
        background = rounded(Color.rgb(35, 53, 88), 40)
        setOnClickListener {
            Toast.makeText(activity, "Controle demonstrativo: $symbol", Toast.LENGTH_SHORT).show()
        }
        layoutParams = LinearLayout.LayoutParams(dp(42), dp(42)).apply {
            setMargins(dp(3), dp(3), dp(3), dp(3))
        }
    }

    private fun showLibraryInfo(game: Game?) {
        val message = game?.let {
            "${it.displayName}\nFormato: .${it.extension}\n\nO arquivo foi identificado, mas ainda não pode ser executado pelo projeto."
        } ?: "Nenhum arquivo selecionado. Use Adicionar jogo para escolher um arquivo."
        AlertDialog.Builder(activity).setTitle("Biblioteca de jogos")
            .setMessage(message)
            .setPositiveButton("Adicionar arquivo") { _, _ ->
                (activity as? MainActivity)?.selectGameFile()
            }.setNegativeButton("Fechar", null).show()
    }

    private fun showGraphicsInfo() {
        AlertDialog.Builder(activity).setTitle("Diagnóstico Vulkan")
            .setMessage(com.revolution.ps5.graphics.VulkanInfo.summary(activity))
            .setPositiveButton("OK", null).show()
    }

    private fun showSettings() {
        AlertDialog.Builder(activity).setTitle("Configurações")
            .setMessage("Versão experimental\nTema: Azul escuro\nControles touch: demonstração\nMotor de emulação PS5: não implementado.")
            .setPositiveButton("OK", null).show()
    }

    private fun section(root: LinearLayout, title: String) {
        root.addView(TextView(activity).apply {
            text = title
            textSize = 10f
            letterSpacing = .15f
            setTextColor(Color.rgb(111, 183, 255))
            typeface = Typeface.DEFAULT_BOLD
            setPadding(0, dp(22), 0, dp(10))
        })
    }

    private fun infoRow(root: LinearLayout, symbol: String, title: String, detail: String, click: () -> Unit) {
        val row = LinearLayout(activity).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(13), dp(12), dp(12), dp(12))
            background = rounded(panel, 15)
            isClickable = true
            isFocusable = true
            setOnClickListener { click() }
        }
        row.addView(TextView(activity).apply {
            text = symbol
            textSize = 24f
            gravity = Gravity.CENTER
            setTextColor(Color.rgb(126, 190, 255))
            background = rounded(Color.rgb(28, 52, 91), 12)
        }, LinearLayout.LayoutParams(dp(45), dp(45)))
        val labels = LinearLayout(activity).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(12), 0, dp(4), 0)
        }
        labels.addView(TextView(activity).apply {
            text = title
            textSize = 14f
            setTextColor(white)
            typeface = Typeface.DEFAULT_BOLD
        })
        labels.addView(TextView(activity).apply {
            text = detail
            textSize = 10f
            setTextColor(muted)
            setPadding(0, dp(4), 0, 0)
        })
        row.addView(labels, LinearLayout.LayoutParams(0, -2, 1f))
        row.addView(TextView(activity).apply {
            text = "›"
            textSize = 25f
            setTextColor(muted)
        })
        root.addView(row, LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(8) })
    }

    private fun rounded(color: Int, radius: Int) =
        GradientDrawable().apply { setColor(color); cornerRadius = dp(radius).toFloat() }

    private fun dp(value: Int) = (value * activity.resources.displayMetrics.density).toInt()
}
