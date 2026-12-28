package io.github.jpsutton.tallyho.game

/** A player at the table. [color] indexes the UI palette, so it survives a theme change. */
data class Player(val name: String, val color: Int)

/**
 * A game being scored, round by round: who plays, each finished round's points, and how the game ends.
 *
 * A round holds any number of points for every player, positive or negative (Shanghai rummy's penalty cards,
 * a Scrabble turn, a bid made or missed). Points can also go into the [current] round a few at a time (the +1/-1
 * buttons) before it is finished with [finishRound].
 *
 * @property rounds the finished rounds, oldest first; each has one entry per player, in player order.
 * @property current the round in progress, one entry per player; all zeros when nothing is scored in it yet.
 * @property target the score that ends the game when a player reaches it, or null for no target.
 * @property roundLimit the number of rounds that ends the game (7 for Shanghai rummy), or null for no limit.
 * @property lowWins true for games where the lowest score wins (Shanghai rummy, golf, Hearts). Reaching [target]
 *   still ends the game, and the lowest total then wins.
 */
data class Match(
    val players: List<Player>,
    val rounds: List<List<Int>> = emptyList(),
    val current: List<Int> = List(players.size) { 0 },
    val target: Int? = null,
    val roundLimit: Int? = null,
    val lowWins: Boolean = false,
) {
    init {
        require(players.size in MIN_PLAYERS..MAX_PLAYERS) { "${players.size} players" }
        require(rounds.all { it.size == players.size }) { "round without one score per player" }
        require(current.size == players.size) { "current round without one score per player" }
        require(target == null || target > 0) { "target $target" }
        require(roundLimit == null || roundLimit > 0) { "round limit $roundLimit" }
    }

    /** Each player's total, the round in progress included, in player order. */
    val totals: List<Int>
        get() = players.indices.map { p -> rounds.sumOf { it[p] } + current[p] }

    /** The number of the round in progress, from 1. */
    val roundNumber: Int
        get() = rounds.size + 1

    /** True once points are scored in the round in progress. */
    val currentStarted: Boolean
        get() = current.any { it != 0 }

    /**
     * Each player's place, in player order: 1 for the lead. Tied players share a place and the next one skips
     * (1, 1, 3), the usual way of ranking.
     */
    val places: List<Int>
        get() {
            val t = totals
            return t.map { mine -> 1 + t.count { better(it, mine) } }
        }

    /**
     * True once a player reached [target] or the last of [roundLimit] rounds is finished. The game can still be
     * scored on: it is up to the table to stop.
     */
    val isOver: Boolean
        get() = (target != null && totals.any { it >= target }) || (roundLimit != null && rounds.size >= roundLimit)

    /** The leading players once [isOver], more than one on a tie; empty while the game is on. */
    val winners: List<Int>
        get() = if (!isOver) emptyList() else places.indices.filter { places[it] == 1 }

    /** True if [a] ranks ahead of [b]. */
    private fun better(a: Int, b: Int) = if (lowWins) a < b else a > b

    /** Add [points] for [player] to the round in progress. */
    fun add(player: Int, points: Int): Match {
        require(player in players.indices)
        return copy(current = current.mapIndexed { i, v -> if (i == player) v + points else v })
    }

    /** Finish the round in progress with [points], one per player (replacing what [current] held). */
    fun finishRound(points: List<Int> = current): Match {
        require(points.size == players.size)
        return copy(rounds = rounds + listOf(points), current = List(players.size) { 0 })
    }

    /** Change the points of the finished round at [index]. */
    fun editRound(index: Int, points: List<Int>): Match {
        require(index in rounds.indices && points.size == players.size)
        return copy(rounds = rounds.mapIndexed { i, r -> if (i == index) points else r })
    }

    /** Remove the finished round at [index]; later rounds move up. */
    fun removeRound(index: Int): Match {
        require(index in rounds.indices)
        return copy(rounds = rounds.filterIndexed { i, _ -> i != index })
    }

    /** The same table, scores back to zero. */
    fun rematch(): Match = copy(rounds = emptyList(), current = List(players.size) { 0 })

    companion object {
        const val MIN_PLAYERS = 2
        const val MAX_PLAYERS = 12
        const val MAX_NAME = 24

        /** The largest number of points one round takes for one player, either way. */
        const val MAX_POINTS = 999_999
    }
}
