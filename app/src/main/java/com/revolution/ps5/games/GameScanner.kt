package com.revolution.ps5.games

import android.content.ContentResolver
import android.net.Uri
import android.provider.OpenableColumns
import java.util.Locale

object GameScanner {

    fun inspect(resolver: ContentResolver, uri: Uri): Game? {
        val cursor = resolver.query(uri, null, null, null, null) ?: return null

        cursor.use {
            if (!it.moveToFirst()) return null

            val nameIndex = it.getColumnIndex(OpenableColumns.DISPLAY_NAME)
            val sizeIndex = it.getColumnIndex(OpenableColumns.SIZE)
            if (nameIndex < 0) return null

            val name = it.getString(nameIndex) ?: "Arquivo desconhecido.pkg"
            val size = if (sizeIndex >= 0 && !it.isNull(sizeIndex)) it.getLong(sizeIndex) else null
            val extension = name.substringAfterLast('.', "").lowercase(Locale.ROOT)
            val title = name.substringBeforeLast('.', name)
                .replace('_', ' ')
                .replace('.', ' ')
                .replace(Regex("\\s+"), " ")
                .trim()
                .ifBlank { "Jogo sem nome" }

            val header = readHeader(resolver, uri)
            val isPkg = extension == "pkg"
            val sonyPkgSignature = header == "7F434E54"

            val status = when {
                !isPkg -> "Arquivo selecionado. Este protótipo prioriza pacotes .pkg."
                sonyPkgSignature -> "Assinatura PKG Sony reconhecida. A geração PS4/PS5 ainda não foi confirmada."
                else -> "Extensão .pkg detectada, mas a assinatura do pacote não foi confirmada."
            }

            return Game(
                displayName = title,
                uri = uri.toString(),
                sizeBytes = size,
                extension = extension,
                originalFileName = name,
                packageHeader = header,
                recognitionStatus = status
            )
        }
    }

    private fun readHeader(resolver: ContentResolver, uri: Uri): String {
        return try {
            resolver.openInputStream(uri)?.use { input ->
                val bytes = ByteArray(4)
                var offset = 0
                while (offset < bytes.size) {
                    val count = input.read(bytes, offset, bytes.size - offset)
                    if (count <= 0) break
                    offset += count
                }
                if (offset == 4) bytes.joinToString("") { "%02X".format(it) }
                else "Cabeçalho incompleto"
            } ?: "Indisponível"
        } catch (_: Exception) {
            "Não foi possível ler"
        }
    }
}
