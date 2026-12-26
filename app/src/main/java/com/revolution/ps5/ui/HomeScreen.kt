package com.revolution.ps5.ui

import android.app.Activity
import android.app.AlertDialog
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import com.revolution.ps5.MainActivity
import com.revolution.ps5.emulator.CompatibilityChecker
import com.revolution.ps5.emulator.SystemInfo
import com.revolution.ps5.games.Game

class HomeScreen(private val activity: Activity) {
    private val white = Color.WHITE
    private val muted = Color.rgb(180, 197, 220)
    private val blue = Color.rgb(54, 154, 255)

    fun show(selectedGame: Game? = null) {
        val root = LinearLayout(activity).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(28), dp(12), dp(28), dp(12))
            background = GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                intArrayOf(Color.rgb(5, 24, 48), Color.rgb(5, 12, 29), Color.rgb(3, 7, 18))
            )
        }

        // Top navigation similar to the console library screen.
        val top = LinearLayout(activity).apply { gravity = Gravity.CENTER_VERTICAL }
        top.addView(label("Games", 19f, white, true).apply {
            setPadding(0, 0, 0, dp(5))
            background = GradientDrawable().apply {
                setColor(Color.TRANSPARENT)
                setStroke(0, Color.TRANSPARENT)
            }
        }, LinearLayout.LayoutParams(dp(105), dp(42)))
        top.addView(label("Media", 18f, muted).apply { gravity = Gravity.CENTER_VERTICAL },
            LinearLayout.LayoutParams(0, dp(42), 1f))
        top.addView(label("⌕    ⚙    ●    ♜    ◉", 18f, white, true).apply {
            gravity = Gravity.CENTER
        })
        top.addView(label("  ANDROID", 11f, muted, true))
        root.addView(top, LinearLayout.LayoutParams(-1, dp(46)))

        val underline = LinearLayout(activity).apply {
            addView(LinearLayout(activity).apply { background = solid(white, 2) },
                LinearLayout.LayoutParams(dp(78), dp(2)))
        }
        root.addView(underline)

        // Horizontal game carousel.
        root.addView(label("SUA BIBLIOTECA", 10f, blue, true).apply {
            letterSpacing = .16f
            setPadding(0, dp(9), 0, dp(5))
        })
        val carousel = LinearLayout(activity).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        val cards = if (selectedGame != null) {
            listOf(
                Triple(selectedGame.displayName, ".${selectedGame.extension.uppercase()}  •  SELECIONADO", intArrayOf(Color.rgb(25, 91, 155), Color.rgb(7, 22, 49))),
                Triple("+", "ADICIONAR JOGO", intArrayOf(Color.rgb(28, 48, 76), Color.rgb(10, 19, 36)))
            )
        } else {
            listOf(
                Triple("BIBLIOTECA", "SEUS JOGOS APARECERÃO AQUI", intArrayOf(Color.rgb(23, 89, 153), Color.rgb(7, 22, 49))),
                Triple("PACOTES PKG", "ANÁLISE DE ARQUIVOS", intArrayOf(Color.rgb(38, 70, 116), Color.rgb(12, 26, 48))),
                Triple("CAPAS", "METADADOS PENDENTES", intArrayOf(Color.rgb(28, 99, 131), Color.rgb(10, 32, 53))),
                Triple("PS5", "PROJETO EXPERIMENTAL", intArrayOf(Color.rgb(53, 58, 78), Color.rgb(18, 22, 35))),
                Triple("+", "ADICIONAR JOGO", intArrayOf(Color.rgb(28, 48, 76), Color.rgb(10, 19, 36)))
            )
        }
        cards.forEachIndexed { index, item ->
            val isAdd = item.first == "+"
            val tile = LinearLayout(activity).apply {
                orientation = LinearLayout.VERTICAL
                gravity = Gravity.CENTER
                setPadding(dp(6), dp(8), dp(6), dp(8))
                background = GradientDrawable(GradientDrawable.Orientation.TL_BR, item.third).apply {
                    cornerRadius = dp(13).toFloat()
                    if (index == 0 && !isAdd) setStroke(dp(2), blue)
                }
                elevation = if (index == 0) dp(5).toFloat() else dp(1).toFloat()
                setOnClickListener {
                    if (isAdd) (activity as? MainActivity)?.selectGameFile()
                    else if (selectedGame != null) gameInfo(selectedGame)
                    else Toast.makeText(activity, "Adicione um arquivo para preencher sua biblioteca.", Toast.LENGTH_SHORT).show()
                }
            }
            tile.addView(label(if (isAdd) "+" else if (selectedGame != null) "PKG" else listOf("▣", "◈", "▤", "◇")[index],
                if (isAdd) 34f else 26f, white, true).apply { gravity = Gravity.CENTER })
            tile.addView(label(item.first, 10f, white, true).apply { gravity = Gravity.CENTER })
            tile.addView(label(item.second, 8f, muted).apply { gravity = Gravity.CENTER })
            carousel.addView(tile, LinearLayout.LayoutParams(0, dp(112), 1f).apply {
                setMargins(dp(4), dp(3), dp(4), dp(3))
            })
        }
        root.addView(carousel, LinearLayout.LayoutParams(-1, dp(120)))

        // Main selected-game area; no on-screen controller overlay.
        val detail = LinearLayout(activity).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(16), dp(7), dp(16), dp(7))
        }
        detail.addView(label(selectedGame?.displayName?.uppercase() ?: "EXPLORE SUA BIBLIOTECA",
            27f, white, true))
        detail.addView(label(
            selectedGame?.recognitionStatus
                ?: "Selecione um jogo ou adicione um pacote para visualizar suas informações.",
            11f, muted
        ).apply { setPadding(0, dp(4), 0, dp(9)) })

        val infoRow = LinearLayout(activity).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        infoRow.addView(action("＋  Adicionar jogo") {
            (activity as? MainActivity)?.selectGameFile()
        }, LinearLayout.LayoutParams(dp(150), dp(38)))
        infoRow.addView(action("Detalhes") {
            if (selectedGame != null) gameInfo(selectedGame)
            else AlertDialog.Builder(activity).setTitle("Biblioteca")
                .setMessage("Nenhum jogo foi adicionado ainda.")
                .setPositiveButton("OK", null).show()
        }, LinearLayout.LayoutParams(dp(105), dp(38)).apply { leftMargin = dp(8) })
        infoRow.addView(action("Sistema") {
            AlertDialog.Builder(activity).setTitle("Diagnóstico do dispositivo")
                .setMessage(SystemInfo.summary() + "\n\n" + CompatibilityChecker.emulatorStatus())
                .setPositiveButton("OK", null).show()
        }, LinearLayout.LayoutParams(dp(105), dp(38)).apply { leftMargin = dp(8) })
        detail.addView(infoRow)
        root.addView(detail, LinearLayout.LayoutParams(-1, 0, 1f))

        // Three subtle information panels inspired by the PS5 activity cards.
        val panels = LinearLayout(activity).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        panels.addView(infoPanel("BIBLIOTECA", selectedGame?.displayName ?: "Nenhum jogo adicionado",
            "Os arquivos selecionados aparecem aqui.", intArrayOf(Color.rgb(28, 67, 108), Color.rgb(12, 27, 49))),
            LinearLayout.LayoutParams(0, dp(78), 1f).apply { setMargins(dp(3), 0, dp(5), 0) })
        panels.addView(infoPanel("FORMATO", selectedGame?.let { ".${it.extension.uppercase()}" } ?: "PKG",
            selectedGame?.packageHeader ?: "Aguardando arquivo", intArrayOf(Color.rgb(40, 54, 78), Color.rgb(17, 25, 40))),
            LinearLayout.LayoutParams(0, dp(78), 1f).apply { setMargins(dp(3), 0, dp(5), 0) })
        panels.addView(infoPanel("STATUS", "Experimental",
            "Execução de jogos PS5 indisponível.", intArrayOf(Color.rgb(27, 70, 94), Color.rgb(11, 29, 43))),
            LinearLayout.LayoutParams(0, dp(78), 1f).apply { setMargins(dp(3), 0, dp(3), 0) })
        root.addView(panels)

        root.addView(label("✕ Selecionar     ○ Voltar     ☰ Opções     △ Pesquisar",
            10f, muted, true).apply {
            gravity = Gravity.END
            setPadding(0, dp(8), dp(3), 0)
        })
        activity.setContentView(root)
    }

    private fun infoPanel(title: String, main: String, sub: String, colors: IntArray) =
        LinearLayout(activity).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(12), dp(7), dp(12), dp(7))
            background = GradientDrawable(GradientDrawable.Orientation.TL_BR, colors).apply {
                cornerRadius = dp(12).toFloat()
                setStroke(dp(1), Color.rgb(57, 83, 119))
            }
            addView(label(title, 8f, blue, true))
            addView(label(main, 13f, white, true).apply { setPadding(0, dp(2), 0, dp(1)) })
            addView(label(sub, 8f, muted))
        }

    private fun label(value: String, size: Float, color: Int, bold: Boolean = false) =
        TextView(activity).apply {
            text = value
            textSize = size
            setTextColor(color)
            if (bold) typeface = Typeface.create("sans-serif", Typeface.BOLD)
            maxLines = 2
            gravity = Gravity.CENTER_VERTICAL
        }

    private fun action(value: String, click: () -> Unit) = Button(activity).apply {
        text = value
        textSize = 10f
        isAllCaps = false
        setTextColor(white)
        background = GradientDrawable(
            GradientDrawable.Orientation.LEFT_RIGHT,
            intArrayOf(Color.rgb(0, 126, 240), Color.rgb(0, 76, 174))
        ).apply {
            cornerRadius = dp(9).toFloat()
        }
        setOnClickListener { click() }
    }

    private fun gameInfo(game: Game) {
        AlertDialog.Builder(activity).setTitle(game.displayName)
            .setMessage(
                "Arquivo: ${game.originalFileName}\nFormato: .${game.extension.uppercase()}\nTamanho: ${game.sizeBytes ?: "Desconhecido"} bytes\nCabeçalho: ${game.packageHeader}\n\n${game.recognitionStatus}\n\nA execução de jogos PS5 ainda não está implementada."
            )
            .setPositiveButton("OK", null).show()
    }

    private fun solid(color: Int, radius: Int) =
        GradientDrawable().apply { setColor(color); cornerRadius = dp(radius).toFloat() }

    private fun dp(value: Int) =
        (value * activity.resources.displayMetrics.density).toInt()
}
