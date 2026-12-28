package io.github.jpsutton.tallyho.ui

import android.app.Application
import android.os.SystemClock
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import io.github.jpsutton.tallyho.data.Store
import io.github.jpsutton.tallyho.game.Match
import io.github.jpsutton.tallyho.game.Player

class TallyViewModel(app: Application) : AndroidViewModel(app) {
    private val store = Store(app)

    /** The match being scored, or null on the setup screen. */
    var match: Match? by mutableStateOf(store.loadMatch())
        private set

    // The setup screen's form, started from the last table so a regular group only taps Start.
    private val lastSetup = store.loadSetup()
    val names = mutableStateListOf<String>().apply { addAll(lastSetup?.players?.map { it.name } ?: listOf("", "")) }
    val colors = mutableStateListOf<Int>().apply { addAll(lastSetup?.players?.map { it.color } ?: listOf(0, 1)) }
    var target: String by mutableStateOf(lastSetup?.target?.toString().orEmpty())
    var lowWins: Boolean by mutableStateOf(lastSetup?.lowWins ?: false)

    /** The player and time of the last +1/-1 tap, so a burst of taps makes one history entry. */
    private var lastTap: Pair<Int, Long>? = null

    fun addPlayer() {
        if (names.size >= Match.MAX_PLAYERS) return
        names.add("")
        // The first colour nobody has, or the next in turn once all are taken.
        colors.add(Board.Players.indices.firstOrNull { it !in colors } ?: (colors.size % Board.Players.size))
    }

    fun removePlayer(index: Int) {
        if (names.size <= Match.MIN_PLAYERS || index !in names.indices) return
        names.removeAt(index)
        colors.removeAt(index)
    }

    fun rename(index: Int, name: String) {
        if (index in names.indices) names[index] = name.take(Match.MAX_NAME)
    }

    fun nextColor(index: Int) {
        if (index in colors.indices) colors[index] = (colors[index] + 1) % Board.Players.size
    }

    fun setTargetText(text: String) {
        target = text.filter(Char::isDigit).take(7).trimStart('0')
    }

    /** Start scoring the table on the setup screen. Blank names become "Player n". */
    fun start() {
        val players = names.mapIndexed { i, n -> Player(n.trim().ifEmpty { "Player ${i + 1}" }, colors[i]) }
        val m = Match(players, target = target.toIntOrNull()?.takeIf { it > 0 }, lowWins = lowWins)
        store.saveSetup(m)
        update(m)
    }

    /** Add [points] for [player]. A [quick] tap joins the player's last entry if it was a quick tap too. */
    fun add(player: Int, points: Int, quick: Boolean = false) {
        val m = match ?: return
        val now = SystemClock.elapsedRealtime()
        val tap = lastTap
        val merge = quick && tap != null && tap.first == player && now - tap.second < MERGE_MS
        lastTap = if (quick) player to now else null
        update(m.add(player, points, merge))
    }

    fun undo() {
        lastTap = null
        match?.let { update(it.undo()) }
    }

    fun removeEntry(index: Int) {
        lastTap = null
        match?.let { update(it.remove(index)) }
    }

    fun rematch() {
        lastTap = null
        match?.let { update(it.rematch()) }
    }

    /** Leave the match for the setup screen, to change the table. The match is gone. */
    fun newTable() {
        lastTap = null
        match = null
        store.saveMatch(null)
    }

    private fun update(next: Match) {
        match = next
        store.saveMatch(next)
    }

    private companion object {
        const val MERGE_MS = 2_000L
    }
}
