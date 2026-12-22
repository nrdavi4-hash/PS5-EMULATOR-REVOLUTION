
package com.revolution.ps5.games

import android.content.ContentResolver
import android.net.Uri
import android.provider.OpenableColumns

object GameScanner {

    fun inspect(
        resolver: ContentResolver,
        uri: Uri
    ): Game? {

        val cursor = resolver.query(
            uri,
            null,
            null,
            null,
            null
        ) ?: return null

        cursor.use {
            if (!it.moveToFirst()) return null

            val nameIndex =
                it.getColumnIndex(OpenableColumns.DISPLAY_NAME)

            val sizeIndex =
                it.getColumnIndex(OpenableColumns.SIZE)

            if (nameIndex < 0) return null

            val name = it.getString(nameIndex)
                ?: "Arquivo desconhecido"

            val size = if (
                sizeIndex >= 0 && !it.isNull(sizeIndex)
            ) {
                it.getLong(sizeIndex)
            } else {
                null
            }

            val extension = name.substringAfterLast(
                '.',
                ""
            )

            return Game(
                displayName = name,
                uri = uri.toString(),
                sizeBytes = size,
                extension = extension
            )
        }
    }
}
