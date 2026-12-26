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
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class HomeScreen(private val activity: Activity) {

    private val white = Color.WHITE
    private val whiteSoft = Color.argb(210, 255, 255, 255)
    private val muted = Color.argb(150, 200, 214, 232)
    private val glassBg = Color.argb(38, 255, 255, 255)
    private val glassStroke = Color.argb(65, 255, 255, 255)
    private val psBlue = Color.rgb(0, 112, 209)
    private val darkText = Color.rgb(12, 16, 26)

    fun show(selectedGame: Game? = null) {
        val root = LinearLayout(activity).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(34), dp(14), dp(34), dp(12))
            // Fundo gradiente atmosférico inspirado no tema dinâmico do PS5
            background = GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                intArrayOf(
                    Color.rgb(18, 36, 72),
                    Color.rgb(9, 15, 34),
                    Color.rgb(4, 7, 16)
                )
            )
        }

        // 1. Barra Superior (Games | Media ... ícones ... Hora)
        val topBar = LinearLayout(activity).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }

        val gamesTab = label("Games", 18f, white, true)
        val mediaTab = label("Media", 17f, muted, false).apply {
            setPadding(dp(26), 0, 0, 0)
        }

        val spacer = View(activity)

        val currentTime = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())
        val topIcons = label("⌕    ⚙    ", 16f, whiteSoft, false)
        val clock = label(currentTime, 15f, white, false).apply {
            setPadding(dp(6), 0, dp(12), 0)
        }
        val avatar = label(" P ", 12f, white, true).apply {
            gravity = Gravity.CENTER
            background = GradientDrawable().apply {
                shape = GradientDrawable.OVAL
                setColor(psBlue)
                setStroke(dp(1), whiteSoft)
            }
            setOnClickListener { showSystemDialog() }
        }

        topBar.addView(gamesTab)
        topBar.addView(mediaTab)
        topBar.addView(spacer, LinearLayout.LayoutParams(0, 1, 1f))
        topBar.addView(topIcons)
        topBar.addView(clock)
        topBar.addView(avatar, LinearLayout.LayoutParams(dp(28), dp(28)))

        root.addView(topBar, LinearLayout.LayoutParams(-1, dp(40)))

        // 2. Carrossel de Ícones Quadrados (Estilo PS5 Home)
        val carousel = LinearLayout(activity).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(0, dp(8), 0, dp(6))
        }

        data class TileData(
            val icon: String,
            val label: String,
            val isFocused: Boolean,
            val isAdd: Boolean,
            val colors: IntArray
        )

        val tiles = if (selectedGame != null) {
            listOf(
                TileData("PKG", selectedGame.displayName, true, false, intArrayOf(Color.rgb(24, 96, 178), Color.rgb(10, 30, 68))),
                TileData("+", "Adicionar", false, true, intArrayOf(Color.rgb(34, 42, 62), Color.rgb(18, 24, 38))),
                TileData("⚙", "Sistema", false, false, intArrayOf(Color.rgb(28, 38, 56), Color.rgb(14, 20, 32)))
            )
        } else {
            listOf(
                TileData("+", "Adicionar", true, true, intArrayOf(Color.rgb(22, 92, 170), Color.rgb(9, 28, 62))),
                TileData("▣", "Biblioteca", false, false, intArrayOf(Color.rgb(42, 54, 78), Color.rgb(18, 24, 38))),
                TileData("◈", "Pacotes", false, false, intArrayOf(Color.rgb(36, 48, 70), Color.rgb(16, 22, 34))),
                TileData("⚙", "Sistema", false, false, intArrayOf(Color.rgb(30, 42, 60), Color.rgb(14, 20, 32)))
            )
        }

        tiles.forEach { tile ->
            val size = if (tile.isFocused) dp(74) else dp(56)
            val card = LinearLayout(activity).apply {
                orientation = LinearLayout.VERTICAL
                gravity = Gravity.CENTER
                background = GradientDrawable(GradientDrawable.Orientation.TL_BR, tile.colors).apply {
                    cornerRadius = dp(if (tile.isFocused) 16 else 12).toFloat()
                    if (tile.isFocused) {
                        setStroke(dp(3), white) // Foco característico do PS5
                    } else {
                        setStroke(dp(1), glassStroke)
                    }
                }
                elevation = if (tile.isFocused) dp(8).toFloat() else dp(1).toFloat()
                setOnClickListener {
                    when {
                        tile.isAdd -> (activity as? MainActivity)?.selectGameFile()
                        tile.label == "Sistema" -> showSystemDialog()
                        selectedGame != null && tile.isFocused -> gameInfo(selectedGame)
                        else -> Toast.makeText(activity, "Adicione um arquivo PKG para começar.", Toast.LENGTH_SHORT).show()
                    }
                }
            }

            card.addView(label(tile.icon, if (tile.isFocused) 20f else 15f, white, true).apply {
                gravity = Gravity.CENTER
            })

            val params = LinearLayout.LayoutParams(size, size).apply {
                rightMargin = dp(12)
            }
            carousel.addView(card, params)

            // No PS5, o nome do item selecionado aparece discretamente ao lado direito do ícone
            if (tile.isFocused) {
                carousel.addView(label(tile.label, 12f, whiteSoft, false).apply {
                    setPadding(dp(2), dp(22), dp(18), 0)
                })
            }
        }

        root.addView(carousel, LinearLayout.LayoutParams(-1, dp(90)))

        // 3. Área Hero (Título grande, subtítulo e botões em pílula)
        val hero = LinearLayout(activity).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_VERTICAL
        }

        hero.addView(
            label(
                selectedGame?.displayName?.uppercase() ?: "REVOLUTION PS5",
                30f, white, true
            )
        )
        hero.addView(
            label(
                selectedGame?.recognitionStatus
                    ?: "Adicione um pacote .PKG para inspecionar metadados e status na sua biblioteca.",
                12f, muted, false
            ).apply {
                setPadding(0, dp(4), 0, dp(14))
            }
        )

        val buttonRow = LinearLayout(activity).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }

        // Botão principal branco em formato pílula (padrão PS5)
        val primaryText = if (selectedGame != null) "Detalhes" else "Adicionar Jogo"
        val primaryBtn = pillButton(primaryText, white, darkText, true) {
            if (selectedGame != null) gameInfo(selectedGame)
            else (activity as? MainActivity)?.selectGameFile()
        }
        buttonRow.addView(primaryBtn, LinearLayout.LayoutParams(dp(156), dp(42)))

        // Botão circular secundário de opções (...)
        val moreBtn = pillButton("•••", glassBg, white, true) {
            showSystemDialog()
        }.apply {
            background = GradientDrawable().apply {
                shape = GradientDrawable.OVAL
                setColor(glassBg)
                setStroke(dp(1), glassStroke)
            }
        }
        buttonRow.addView(moreBtn, LinearLayout.LayoutParams(dp(42), dp(42)).apply {
            leftMargin = dp(10)
        })

        hero.addView(buttonRow)
        root.addView(hero, LinearLayout.LayoutParams(-1, 0, 1f))

        // 4. Cards de Atividade Translúcidos (PS5 Activity Cards)
        val activities = LinearLayout(activity).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }

        activities.addView(
            activityCard("BIBLIOTECA", selectedGame?.displayName ?: "Vazia", "Toque no + para adicionar"),
            LinearLayout.LayoutParams(0, dp(72), 1f).apply { rightMargin = dp(10) }
        )
        activities.addView(
            activityCard(
                "FORMATO",
                selectedGame?.let { ".${it.extension.uppercase()}" } ?: "PKG",
                selectedGame?.packageHeader ?: "Aguardando arquivo"
            ),
            LinearLayout.LayoutParams(0, dp(72), 1f).apply { rightMargin = dp(10) }
        )
        activities.addView(
            activityCard("EMULAÇÃO", "Experimental", "Execução PS5 indisponível"),
            LinearLayout.LayoutParams(0, dp(72), 1f)
        )

        root.addView(activities)

        // 5. Legenda inferior de botões
        root.addView(
            label("✕ Selecionar     ○ Voltar     ☰ Opções", 10f, muted, false).apply {
                gravity = Gravity.END
                setPadding(0, dp(8), 0, 0)
            }
        )

        activity.setContentView(root)
    }

    private fun activityCard(tag: String, title: String, subtitle: String) =
        LinearLayout(activity).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(14), dp(8), dp(14), dp(8))
            background = GradientDrawable().apply {
                setColor(glassBg)
                cornerRadius = dp(14).toFloat()
                setStroke(dp(1), glassStroke)
            }
            addView(label(tag, 8f, muted, true).apply { letterSpacing = 0.12f })
            addView(label(title, 13f, white, true).apply { setPadding(0, dp(2), 0, dp(1)) })
            addView(label(subtitle, 9f, whiteSoft, false))
        }

    private fun pillButton(text: String, bgColor: Int, textColor: Int, bold: Boolean, onClick: () -> Unit) =
        Button(activity).apply {
            this.text = text
            textSize = 12f
            isAllCaps = false
            setTextColor(textColor)
            if (bold) typeface = Typeface.create("sans-serif", Typeface.BOLD)
            stateListAnimator = null
            background = GradientDrawable().apply {
                setColor(bgColor)
                cornerRadius = dp(24).toFloat()
            }
            setOnClickListener { onClick() }
        }

    private fun label(value: String, size: Float, color: Int, bold: Boolean) =
        TextView(activity).apply {
            text = value
            textSize = size
            setTextColor(color)
            if (bold) typeface = Typeface.create("sans-serif", Typeface.BOLD)
            maxLines = 2
            gravity = Gravity.CENTER_VERTICAL
        }

    private fun showSystemDialog() {
        AlertDialog.Builder(activity)
            .setTitle("Diagnóstico do dispositivo")
            .setMessage(SystemInfo.summary() + "\n\n" + CompatibilityChecker.emulatorStatus())
            .setPositiveButton("OK", null)
            .show()
    }

    private fun gameInfo(game: Game) {
        AlertDialog.Builder(activity)
            .setTitle(game.displayName)
            .setMessage(
                "Arquivo: ${game.originalFileName}\n" +
                    "Formato: .${game.extension.uppercase()}\n" +
                    "Tamanho: ${game.sizeBytes ?: "Desconhecido"} bytes\n" +
                    "Cabeçalho: ${game.packageHeader}\n\n" +
                    "${game.recognitionStatus}\n\n" +
                    "A execução de jogos PS5 ainda não está implementada."
            )
            .setPositiveButton("OK", null)
            .show()
    }

    private fun dp(value: Int) =
        (value * activity.resources.displayMetrics.density).toInt()
}
