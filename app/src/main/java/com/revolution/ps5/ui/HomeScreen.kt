package com.revolution.ps5.ui

import android.app.Activity
import android.app.AlertDialog
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import com.revolution.ps5.MainActivity
import com.revolution.ps5.emulator.CompatibilityChecker
import com.revolution.ps5.emulator.SystemInfo
import com.revolution.ps5.games.Game

class HomeScreen(private val activity: Activity) {
    private val bg = Color.rgb(3, 8, 25)
    private val panel = Color.rgb(14, 25, 53)
    private val muted = Color.rgb(175, 194, 226)
    private val white = Color.WHITE

    fun show(selectedGame: Game? = null) {
        val root = LinearLayout(activity).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(22), dp(14), dp(22), dp(14))
            background = GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                intArrayOf(Color.rgb(8, 28, 72), Color.rgb(4, 9, 27), Color.rgb(2, 5, 16))
            )
        }

        val header = LinearLayout(activity).apply { gravity = Gravity.CENTER_VERTICAL }
        header.addView(TextView(activity).apply {
            text = "◈"
            textSize = 36f
            setTextColor(Color.rgb(91, 170, 255))
            setPadding(0, 0, dp(10), 0)
        })
        val brand = LinearLayout(activity).apply { orientation = LinearLayout.VERTICAL }
        brand.addView(text("PS5 Emulator Revolution", 19f, white, true))
        brand.addView(text("Jogue seus jogos no Android • PROJETO EXPERIMENTAL", 9f, muted))
        header.addView(brand, LinearLayout.LayoutParams(0, -2, 1f))
        header.addView(text("⌕     ⚙     ◉     ANDROID", 15f, white, true))
        root.addView(header, LinearLayout.LayoutParams(-1, dp(42)))

        val nav = LinearLayout(activity).apply {
            gravity = Gravity.CENTER_VERTICAL
            setPadding(0, dp(3), 0, dp(5))
        }
        listOf("⌂  Início", "▣  Jogos", "▤  Arquivos", "⚙  Configurações").forEachIndexed { index, label ->
            val tab = TextView(activity).apply {
                text = label
                textSize = 12f
                gravity = Gravity.CENTER
                setTextColor(if (index == 0) white else muted)
                setPadding(dp(16), dp(10), dp(16), dp(10))
                if (index == 0) background = rounded(Color.rgb(0, 91, 210), 24)
                setOnClickListener {
                    when (index) {
                        0 -> show(selectedGame)
                        1, 2 -> libraryDialog(selectedGame)
                        3 -> settingsDialog()
                    }
                }
            }
            nav.addView(tab, LinearLayout.LayoutParams(0, -2, 1f))
        }
        root.addView(nav, LinearLayout.LayoutParams(-1, dp(42)))

        val games = LinearLayout(activity).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        val gameCards = if (selectedGame != null) listOf(
            Triple(selectedGame.displayName, ".${selectedGame.extension.uppercase()} • ADICIONADO", intArrayOf(Color.rgb(25, 94, 154), Color.rgb(8, 22, 54))),
            Triple("+", "ADICIONAR JOGO", intArrayOf(Color.rgb(24, 39, 73), Color.rgb(9, 17, 38)))
        ) else listOf(
            Triple("BIBLIOTECA VAZIA", "ADICIONE SEUS JOGOS", intArrayOf(Color.rgb(35, 103, 168), Color.rgb(8, 22, 54))),
            Triple("PACOTES PKG", "IDENTIFICAÇÃO", intArrayOf(Color.rgb(42, 68, 112), Color.rgb(15, 26, 55))),
            Triple("CAPAS", "AGUARDANDO METADADOS", intArrayOf(Color.rgb(35, 132, 183), Color.rgb(10, 37, 77))),
            Triple("PS5", "EMULAÇÃO NÃO DISPONÍVEL", intArrayOf(Color.rgb(75, 78, 77), Color.rgb(24, 29, 34))),
            Triple("+", "ADICIONAR JOGO", intArrayOf(Color.rgb(24, 39, 73), Color.rgb(9, 17, 38)))
        )
        gameCards.forEachIndexed { index, card ->
            val tile = LinearLayout(activity).apply {
                orientation = LinearLayout.VERTICAL
                gravity = Gravity.CENTER
                setPadding(dp(5), dp(8), dp(5), dp(8))
                background = GradientDrawable(
                    GradientDrawable.Orientation.TL_BR, card.third
                ).apply {
                    cornerRadius = dp(16).toFloat()
                    if (index == 0) setStroke(dp(2), Color.rgb(0, 190, 255))
                }
                setOnClickListener {
                    if (index == 4) (activity as? MainActivity)?.selectGameFile()
                    else if (index == 0 && selectedGame != null) libraryDialog(selectedGame)
                    else Toast.makeText(activity, "Cartão ilustrativo. Adicione um arquivo para identificá-lo.", Toast.LENGTH_SHORT).show()
                }
            }
            tile.addView(text(if (index == 4) "+" else when (index) {
                0 -> "⚔"; 1 -> "🕷"; 2 -> "◇"; else -> "▰"
            }, if (index == 4) 34f else 26f, white, true))
            tile.addView(text(card.first, 10f, Color.rgb(205, 224, 255), true))
            tile.addView(text(card.second, 11f, white, true))
            games.addView(tile, LinearLayout.LayoutParams(0, dp(138), 1f).apply {
                setMargins(dp(4), dp(3), dp(4), dp(3))
            })
        }
        root.addView(games, LinearLayout.LayoutParams(-1, dp(146)))

        val lower = LinearLayout(activity).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        val feature = LinearLayout(activity).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(18), dp(10), dp(18), dp(10))
        }
        feature.addView(text("▏ EM DESTAQUE", 11f, Color.rgb(0, 174, 255), true))
        feature.addView(text(selectedGame?.displayName ?: "Sua biblioteca de jogos", 23f, white, true))
        feature.addView(text(
            selectedGame?.let { it.recognitionStatus }
                ?: "Adicione seus arquivos, consulte o sistema e explore a interface experimental.",
            12f, muted
        ))
        val buttons = LinearLayout(activity).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        buttons.addView(actionButton("＋ Adicionar") {
            (activity as? MainActivity)?.selectGameFile()
        }, LinearLayout.LayoutParams(0, dp(42), 1f))
        buttons.addView(actionButton("Diagnóstico") {
            AlertDialog.Builder(activity).setTitle("Informações do dispositivo")
                .setMessage(SystemInfo.summary() + "\n\n" + CompatibilityChecker.emulatorStatus())
                .setPositiveButton("OK", null).show()
        }, LinearLayout.LayoutParams(0, dp(42), 1f).apply { leftMargin = dp(8) })
        feature.addView(buttons, LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(12) })
        lower.addView(feature, LinearLayout.LayoutParams(0, -1, 1.45f))

        val controls = LinearLayout(activity).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            setPadding(dp(6), dp(5), dp(6), dp(5))
            background = rounded(Color.argb(125, 8, 17, 39), 18)
        }
        val dpad = LinearLayout(activity).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
        }
        dpad.addView(touch("▲"))
        val horizontal = LinearLayout(activity).apply { gravity = Gravity.CENTER }
        horizontal.addView(touch("◀"))
        horizontal.addView(touch("●"))
        horizontal.addView(touch("▶"))
        dpad.addView(horizontal)
        dpad.addView(touch("▼"))
        controls.addView(dpad, LinearLayout.LayoutParams(0, -2, 1f))

        val face = LinearLayout(activity).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
        }
        face.addView(touch("△"))
        val faceBottom = LinearLayout(activity).apply { gravity = Gravity.CENTER }
        faceBottom.addView(touch("□"))
        faceBottom.addView(touch("×"))
        faceBottom.addView(touch("○"))
        face.addView(faceBottom)
        controls.addView(face, LinearLayout.LayoutParams(0, -2, 1f))
        lower.addView(controls, LinearLayout.LayoutParams(0, -1, 1f))
        root.addView(lower, LinearLayout.LayoutParams(-1, 0, 1f))

        root.addView(text(
            "L2 / L1                                      CONTROLES TOUCH DEMONSTRATIVOS                                      R1 / R2",
            9f, muted
        ).apply { gravity = Gravity.CENTER; setPadding(0, dp(4), 0, 0) })
        activity.setContentView(root)
    }

    private fun text(value: String, size: Float, color: Int, bold: Boolean = false) =
        TextView(activity).apply {
            text = value
            textSize = size
            setTextColor(color)
            if (bold) typeface = Typeface.DEFAULT_BOLD
            maxLines = 2
            gravity = Gravity.CENTER_VERTICAL
        }

    private fun touch(symbol: String): TextView = TextView(activity).apply {
        text = symbol
        textSize = 17f
        gravity = Gravity.CENTER
        setTextColor(white)
        background = rounded(Color.rgb(43, 59, 91), 40)
        setOnClickListener {
            Toast.makeText(activity, "Botão touch: $symbol (demonstração)", Toast.LENGTH_SHORT).show()
        }
        layoutParams = LinearLayout.LayoutParams(dp(40), dp(40)).apply {
            setMargins(dp(2), dp(2), dp(2), dp(2))
        }
    }

    private fun actionButton(label: String, click: () -> Unit) = Button(activity).apply {
        text = label
        textSize = 11f
        isAllCaps = false
        setTextColor(white)
        background = rounded(Color.rgb(0, 103, 224), 12)
        setOnClickListener { click() }
    }

    private fun libraryDialog(game: Game?) {
        val message = game?.let {
            "${it.displayName}\nArquivo: ${it.originalFileName}\nFormato: .${it.extension.uppercase()}\nCabeçalho: ${it.packageHeader}\n\n${it.recognitionStatus}\n\nO aplicativo ainda não possui um motor capaz de executar jogos PS5."
        } ?: "Nenhum arquivo selecionado. Adicione um arquivo para identificá-lo."
        AlertDialog.Builder(activity).setTitle("Biblioteca de jogos").setMessage(message)
            .setPositiveButton("Adicionar") { _, _ -> (activity as? MainActivity)?.selectGameFile() }
            .setNegativeButton("Fechar", null).show()
    }

    private fun settingsDialog() {
        AlertDialog.Builder(activity).setTitle("Configurações")
            .setMessage("Orientação: paisagem\nTema: azul escuro\nControles touch: demonstração\nEmulação PS5: não implementada.")
            .setPositiveButton("OK", null).show()
    }

    private fun rounded(color: Int, radius: Int) =
        GradientDrawable().apply { setColor(color); cornerRadius = dp(radius).toFloat() }

    private fun dp(value: Int) =
        (value * activity.resources.displayMetrics.density).toInt()
}
