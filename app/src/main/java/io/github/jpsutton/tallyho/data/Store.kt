package io.github.jpsutton.tallyho.data

import android.content.Context
import io.github.jpsutton.tallyho.game.Match
import io.github.jpsutton.tallyho.game.MatchCodec

/** What survives between launches: the match being scored, and the last table set up, to start the next one from. */
class Store(context: Context) {
    private val prefs = context.getSharedPreferences("tallyho", Context.MODE_PRIVATE)

    fun loadMatch(): Match? = prefs.getString(MATCH, null)?.let(MatchCodec::decode)

    fun saveMatch(match: Match?) {
        prefs.edit().apply { if (match == null) remove(MATCH) else putString(MATCH, MatchCodec.encode(match)) }.apply()
    }

    /** The last table set up (players, target, low wins), without its scores. */
    fun loadSetup(): Match? = prefs.getString(SETUP, null)?.let(MatchCodec::decode)

    fun saveSetup(match: Match) {
        prefs.edit().putString(SETUP, MatchCodec.encode(match.rematch())).apply()
    }

    private companion object {
        const val MATCH = "match"
        const val SETUP = "setup"
    }
}
