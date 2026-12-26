
package com.revolution.ps5

import android.app.Activity
import android.os.Bundle
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import com.revolution.ps5.ui.HomeScreen
import com.revolution.ps5.games.GameScanner

class MainActivity : Activity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        HomeScreen(this).show()
    }

    fun selectGameFile() {
        val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
            addCategory(Intent.CATEGORY_OPENABLE)
            type = "*/*"
        }
        startActivityForResult(intent, 100)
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
