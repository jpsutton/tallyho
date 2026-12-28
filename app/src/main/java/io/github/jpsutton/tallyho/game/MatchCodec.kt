package io.github.jpsutton.tallyho.game

import java.net.URLDecoder
import java.net.URLEncoder

/**
 * One-line text form of a [Match], for saving it between launches:
 * `1|target|lowWins|name:color,name:color|player:points,player:points`. Names are URL-encoded, so they can hold
 * any character, the separators included. `target` is empty for no target. The leading `1` is the format version.
 */
object MatchCodec {
    private const val VERSION = "1"

    fun encode(match: Match): String = listOf(
        VERSION,
        match.target?.toString().orEmpty(),
        if (match.lowWins) "1" else "0",
        match.players.joinToString(",") { "${URLEncoder.encode(it.name, "UTF-8")}:${it.color}" },
        match.entries.joinToString(",") { "${it.player}:${it.points}" },
    ).joinToString("|")

    /** The decoded match, or null if [text] is not a valid saved match. */
    fun decode(text: String): Match? = try {
        val parts = text.split("|")
        require(parts.size == 5 && parts[0] == VERSION)
        val target = parts[1].takeIf { it.isNotEmpty() }?.toInt()
        require(parts[2] == "0" || parts[2] == "1")
        val players = parts[3].split(",").map {
            val (name, color) = it.split(":")
            Player(URLDecoder.decode(name, "UTF-8"), color.toInt())
        }
        val entries = if (parts[4].isEmpty()) emptyList() else parts[4].split(",").map {
            val (player, points) = it.split(":")
            Entry(player.toInt(), points.toInt())
        }
        Match(players, entries, target, parts[2] == "1")
    } catch (_: IllegalArgumentException) {
        null
    } catch (_: IndexOutOfBoundsException) {
        null
    }
}
