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
    var roundLimit: String by mutableStateOf(lastSetup?.roundLimit?.toString().orEmpty())
    var lowWins: Boolean by mutableStateOf(lastSetup?.lowWins ?: false)

    /** Earlier states of the match, newest last, for undo. Kept while the app runs, not saved. */
    private val past = ArrayDeque<Match>()

    var canUndo: Boolean by mutableStateOf(false)
        private set

    /** The player and time of the last +1/-1 tap, so a burst of taps is undone in one go. */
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
        target = digits(text, 7)
    }

    fun setRoundLimitText(text: String) {
        roundLimit = digits(text, 3)
    }

    fun applyPreset(preset: Preset) {
        target = preset.target?.toString().orEmpty()
        roundLimit = preset.roundLimit?.toString().orEmpty()
        lowWins = preset.lowWins
    }

    private fun digits(text: String, max: Int) = text.filter(Char::isDigit).take(max).trimStart('0')

    /** Start scoring the table on the setup screen. Blank names become "Player n". */
    fun start() {
        val players = names.mapIndexed { i, n -> Player(n.trim().ifEmpty { "Player ${i + 1}" }, colors[i]) }
        val m = Match(
            players,
            target = target.toIntOrNull()?.takeIf { it > 0 },
            roundLimit = roundLimit.toIntOrNull()?.takeIf { it > 0 },
            lowWins = lowWins,
        )
        store.saveSetup(m)
        past.clear()
        update(m, remember = false)
    }

    /** Add [points] for [player] to the round in progress. A [quick] tap right after one for the same player undoes with it. */
    fun add(player: Int, points: Int, quick: Boolean = false) {
        val m = match ?: return
        val now = SystemClock.elapsedRealtime()
        val tap = lastTap
        val burst = quick && tap != null && tap.first == player && now - tap.second < BURST_MS
        update(m.add(player, points), remember = !burst)
        lastTap = if (quick) player to now else null
    }

    /** Finish the round in progress with [points], one per player. */
    fun finishRound(points: List<Int>) {
        match?.let { update(it.finishRound(points)) }
    }

    fun editRound(index: Int, points: List<Int>) {
        match?.let { if (index in it.rounds.indices) update(it.editRound(index, points)) }
    }

    fun removeRound(index: Int) {
        match?.let { if (index in it.rounds.indices) update(it.removeRound(index)) }
    }

    fun undo() {
        val previous = past.removeLastOrNull() ?: return
        lastTap = null
        match = previous
        store.saveMatch(previous)
        canUndo = past.isNotEmpty()
    }

    fun rematch() {
        match?.let { update(it.rematch()) }
    }

    /** Leave the match for the setup screen, to change the table. The match is gone. */
    fun newTable() {
        lastTap = null
        past.clear()
        canUndo = false
        match = null
        store.saveMatch(null)
    }

    private fun update(next: Match, remember: Boolean = true) {
        lastTap = null
        match?.let { if (remember && it != next) past.addLast(it) }
        while (past.size > UNDO_DEPTH) past.removeFirst()
        canUndo = past.isNotEmpty()
        match = next
        store.saveMatch(next)
    }

    private companion object {
        const val BURST_MS = 2_000L
        const val UNDO_DEPTH = 100
    }
}
