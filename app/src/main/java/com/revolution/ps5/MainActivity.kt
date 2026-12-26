package com.revolution.ps5

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import com.revolution.ps5.games.GameScanner
import com.revolution.ps5.ui.HomeScreen
import com.revolution.ps4.ui.TouchControlsView

class MainActivity : Activity() {

    private var touchControlsView: TouchControlsView? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        HomeScreen(this).show()
    }

    // Abre o seletor de arquivos do Android para escolher um jogo (.elf, .bin, etc.)
    fun selectGameFile() {
        val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
            addCategory(Intent.CATEGORY_OPENABLE)
            type = "*/*"
        }
        startActivityForResult(intent, 100)
    }

    // Troca a tela atual para os controles virtuais + SurfaceView e tenta iniciar o jogo
    fun openGameScreen(gamePath: String) {
        val controls = TouchControlsView(this)
        touchControlsView = controls
        setContentView(controls)

        val started = controls.launchGame(gamePath)
        if (!started) {
            Toast.makeText(
                this,
                "Falha ao iniciar o executável: $gamePath",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    @Deprecated("Legacy activity result API")
    override fun onActivityResult(
        requestCode: Int,
        resultCode: Int,
        data: Intent?
    ) {
        super.onActivityResult(requestCode, resultCode, data)

        if (requestCode == 100 && resultCode == RESULT_OK) {
            val uri: Uri = data?.data ?: return
            val game = GameScanner.inspect(contentResolver, uri)

            Toast.makeText(
                this,
                game?.displayName ?: "Não foi possível ler o arquivo",
                Toast.LENGTH_LONG
            ).show()
            HomeScreen(this).show(game)
        }
    }
}
