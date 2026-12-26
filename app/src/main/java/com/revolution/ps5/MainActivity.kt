package com.revolution.ps5

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.DocumentsContract
import android.widget.Toast
import com.revolution.ps5.games.GameScanner
import com.revolution.ps5.ui.HomeScreen
import com.revolution.ps4.ui.TouchControlsView
import java.io.File
import java.io.FileOutputStream

class MainActivity : Activity() {

    private var touchControlsView: TouchControlsView? = null
    private val REQ_SELECT_FILE = 100
    private val REQ_SELECT_FOLDER = 101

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
        startActivityForResult(intent, REQ_SELECT_FILE)
    }

    // Abre o seletor de PASTA para importar jogos descompactados do PS4 (ex: Sonic Mania)
    fun selectGameFolder() {
        val intent = Intent(Intent.ACTION_OPEN_DOCUMENT_TREE).apply {
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            addFlags(Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION)
        }
        startActivityForResult(intent, REQ_SELECT_FOLDER)
    }

    // Copia um arquivo de uma URI do Android para o diretório interno do app (para o C++ ler)
    private fun copyUriToInternal(uri: Uri, destFile: File): Boolean {
        return try {
            contentResolver.openInputStream(uri)?.use { input ->
                FileOutputStream(destFile).use { output ->
                    input.copyTo(output)
                }
            }
            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    // Procura o eboot.bin dentro da pasta selecionada e prepara para o C++
    private fun importUnpackedGameFolder(treeUri: Uri) {
        val docId = DocumentsContract.getTreeDocumentId(treeUri)
        val childrenUri = DocumentsContract.buildChildDocumentsUriUsingTree(treeUri, docId)
        val gameDir = File(filesDir, "games/imported_game").apply { mkdirs() }
        var ebootPath: String? = null

        contentResolver.query(
            childrenUri,
            arrayOf(
                DocumentsContract.Document.COLUMN_DOCUMENT_ID,
                DocumentsContract.Document.COLUMN_DISPLAY_NAME,
                DocumentsContract.Document.COLUMN_MIME_TYPE
            ),
            null, null, null
        )?.use { cursor ->
            while (cursor.moveToNext()) {
                val childDocId = cursor.getString(0)
                val name = cursor.getString(1) ?: continue
                val childUri = DocumentsContract.buildDocumentUriUsingTree(treeUri, childDocId)

                if (name.equals("eboot.bin", ignoreCase = true) || name.endsWith(".elf", true)) {
                    val dest = File(gameDir, name)
                    if (copyUriToInternal(childUri, dest)) {
                        ebootPath = dest.absolutePath
                    }
                }
            }
        }

        if (ebootPath != null) {
            Toast.makeText(this, "Jogo importado! Iniciando: $ebootPath", Toast.LENGTH_LONG).show()
            openGameScreen(ebootPath!!)
        } else {
            Toast.makeText(
                this,
                "Pasta importada, mas 'eboot.bin' não foi encontrado na raiz.",
                Toast.LENGTH_LONG
            ).show()
        }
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

        if (resultCode != RESULT_OK || data?.data == null) return
        val uri: Uri = data.data!!

        when (requestCode) {
            REQ_SELECT_FILE -> {
                val game = GameScanner.inspect(contentResolver, uri)
                Toast.makeText(
                    this,
                    game?.displayName ?: "Não foi possível ler o arquivo",
                    Toast.LENGTH_LONG
                ).show()
                HomeScreen(this).show(game)
            }
            REQ_SELECT_FOLDER -> {
                contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
                importUnpackedGameFolder(uri)
            }
        }
    }
}
