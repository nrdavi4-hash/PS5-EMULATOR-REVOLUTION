
package com.revolution.ps5.games

class GameRepository {

    private val games = mutableListOf<Game>()

    fun add(game: Game) {
        games.add(game)
    }

    fun getAll(): List<Game> {
        return games.toList()
    }

    fun clear() {
        games.clear()
    }
}
