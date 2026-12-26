package com.revolution.ps5.games

data class Game(
    val displayName: String,
    val uri: String,
    val sizeBytes: Long?,
    val extension: String,
    val originalFileName: String = displayName,
    val packageHeader: String = "Não verificado",
    val recognitionStatus: String = "Arquivo selecionado; formato não validado."
)
