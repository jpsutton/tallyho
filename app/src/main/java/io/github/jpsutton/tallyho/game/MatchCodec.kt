package io.github.jpsutton.tallyho.game

import java.net.URLDecoder
import java.net.URLEncoder

/**
 * One-line text form of a [Match], for saving it between launches:
 * `2|target|roundLimit|lowWins|name:color,name:color|round;round|current`, a round being its points in player
 * order (`5,-3,0`). Names are URL-encoded, so they can hold any character, the separators included. `target` and
 * `roundLimit` are empty when not set. The leading `2` is the format version.
 *
 * Version 1 (Tallyho 0.1.0, no rounds: `1|target|lowWins|players|player:points,...`) still decodes, its points
 * going into the round in progress.
 */
object MatchCodec {
    private const val VERSION = "2"

    fun encode(match: Match): String = listOf(
        VERSION,
        match.target?.toString().orEmpty(),
        match.roundLimit?.toString().orEmpty(),
        if (match.lowWins) "1" else "0",
        match.players.joinToString(",") { "${URLEncoder.encode(it.name, "UTF-8")}:${it.color}" },
        match.rounds.joinToString(";") { it.joinToString(",") },
        match.current.joinToString(","),
    ).joinToString("|")

    /** The decoded match, or null if [text] is not a valid saved match. */
    fun decode(text: String): Match? = try {
        val parts = text.split("|")
        when (parts[0]) {
            "1" -> decodeV1(parts)
            VERSION -> {
                require(parts.size == 7)
                val players = players(parts[4])
                val rounds = if (parts[5].isEmpty()) emptyList() else parts[5].split(";").map(::ints)
                Match(players, rounds, ints(parts[6]), optional(parts[1]), optional(parts[2]), flag(parts[3]))
            }
            else -> null
        }
    } catch (_: IllegalArgumentException) {
        null
    } catch (_: IndexOutOfBoundsException) {
        null
    }

    private fun decodeV1(parts: List<String>): Match {
        require(parts.size == 5)
        val players = players(parts[3])
        val current = IntArray(players.size)
        if (parts[4].isNotEmpty()) parts[4].split(",").forEach {
            val (player, points) = it.split(":")
            current[player.toInt()] += points.toInt()
        }
        return Match(players, current = current.toList(), target = optional(parts[1]), lowWins = flag(parts[2]))
    }

    private fun players(text: String) = text.split(",").map {
        val (name, color) = it.split(":")
        Player(URLDecoder.decode(name, "UTF-8"), color.toInt())
    }

    private fun ints(text: String) = text.split(",").map { it.toInt() }

    private fun optional(text: String) = text.takeIf { it.isNotEmpty() }?.toInt()

    private fun flag(text: String): Boolean {
        require(text == "0" || text == "1")
        return text == "1"
    }
}
