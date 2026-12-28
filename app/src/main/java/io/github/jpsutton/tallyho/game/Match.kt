package io.github.jpsutton.tallyho.game

/** A player at the table. [color] indexes the UI palette, so it survives a theme change. */
data class Player(val name: String, val color: Int)

/** One score change: [points] (negative to take points away) for the player at index [player]. */
data class Entry(val player: Int, val points: Int)

/**
 * A game being scored: who plays, every score change in order, and how it ends.
 *
 * Scores are not stored, only the [entries]; a total is the sum of a player's entries, so undo and deleting an old
 * entry are exact.
 *
 * @property target the score that ends the game when a player reaches it, or null to play without a limit.
 * @property lowWins true for games where the lowest score wins (golf, Hearts): reaching [target] then ends the game
 *   and the player furthest below it wins.
 */
data class Match(
    val players: List<Player>,
    val entries: List<Entry> = emptyList(),
    val target: Int? = null,
    val lowWins: Boolean = false,
) {
    init {
        require(players.size in MIN_PLAYERS..MAX_PLAYERS) { "${players.size} players" }
        require(entries.all { it.player in players.indices }) { "entry for a player who is not playing" }
        require(target == null || target > 0) { "target $target" }
    }

    /** Each player's total, in player order. */
    val totals: List<Int>
        get() = IntArray(players.size).also { t -> entries.forEach { t[it.player] += it.points } }.toList()

    /**
     * Each player's place, in player order: 1 for the lead. Tied players share a place and the next one skips
     * (1, 1, 3), the usual way of ranking.
     */
    val places: List<Int>
        get() {
            val t = totals
            return t.map { mine -> 1 + t.count { better(it, mine) } }
        }

    /** True once a player reached [target]. The game can still be scored on: it is up to the table to stop. */
    val isOver: Boolean
        get() = target != null && totals.any { it >= target }

    /** The leading players once [isOver], more than one on a tie; empty while the game is on. */
    val winners: List<Int>
        get() = if (!isOver) emptyList() else places.indices.filter { places[it] == 1 }

    /** True if [a] ranks ahead of [b]. */
    private fun better(a: Int, b: Int) = if (lowWins) a < b else a > b

    /** Add [points] for [player]. With [merge], the points join the last entry if it is the same player's. */
    fun add(player: Int, points: Int, merge: Boolean = false): Match {
        require(player in players.indices)
        val last = entries.lastOrNull()
        if (merge && last != null && last.player == player) {
            val sum = last.points + points
            return copy(entries = entries.dropLast(1) + listOfNotNull(Entry(player, sum).takeIf { sum != 0 }))
        }
        if (points == 0) return this
        return copy(entries = entries + Entry(player, points))
    }

    /** Remove the latest entry. */
    fun undo(): Match = copy(entries = entries.dropLast(1))

    /** Remove the entry at [index] of [entries]. */
    fun remove(index: Int): Match = copy(entries = entries.filterIndexed { i, _ -> i != index })

    /** The same table, scores back to zero. */
    fun rematch(): Match = copy(entries = emptyList())

    companion object {
        const val MIN_PLAYERS = 2
        const val MAX_PLAYERS = 12
        const val MAX_NAME = 24
    }
}
