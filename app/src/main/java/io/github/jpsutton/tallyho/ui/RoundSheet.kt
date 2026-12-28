package io.github.jpsutton.tallyho.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.DialogProperties
import io.github.jpsutton.tallyho.game.Match
import io.github.jpsutton.tallyho.game.Player

/**
 * Text in a round's points field: digits with an optional leading "-". A minus typed anywhere makes it negative,
 * since the cursor may sit before the "-" the sign button put in.
 */
internal fun pointsText(raw: String): String {
    val negative = '-' in raw || '−' in raw
    val digits = raw.filter(Char::isDigit).trimStart('0').take(Match.MAX_POINTS.toString().length)
    return if (negative) "-$digits" else digits
}

/** The points a field holds; blank (or a lone "-") is 0. */
internal fun pointsOf(text: String): Int = text.toIntOrNull()?.coerceIn(-Match.MAX_POINTS, Match.MAX_POINTS) ?: 0

/**
 * Points for every player in one round, any amount each, positive or negative: Shanghai rummy's cards left in
 * hand, a hand of Hearts, a turn of Scrabble. A blank field is 0.
 *
 * @param before each player's total without this round, to show what the round makes it.
 * @param onDelete shown as "Delete round" when set (editing a finished round).
 */
@Composable
fun RoundDialog(
    title: String,
    players: List<Player>,
    before: List<Int>,
    initial: List<Int>,
    confirmLabel: String,
    onSave: (List<Int>) -> Unit,
    onDismiss: () -> Unit,
    onDelete: (() -> Unit)? = null,
) {
    var texts by rememberSaveable { mutableStateOf(initial.map { if (it == 0) "" else it.toString() }) }
    fun set(i: Int, text: String) {
        texts = texts.mapIndexed { j, t -> if (j == i) text else t }
    }
    AlertDialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
        modifier = Modifier.widthIn(max = 520.dp).fillMaxWidth().padding(horizontal = 16.dp),
        title = { Text(title) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                players.forEachIndexed { i, p ->
                    val points = pointsOf(texts[i])
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.size(12.dp).background(Board.player(p.color), RoundedCornerShape(6.dp)))
                        Column(Modifier.weight(1f).padding(start = 10.dp, end = 8.dp)) {
                            Text(p.name, color = Board.player(p.color), maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(
                                "→ ${before[i] + points}",
                                color = Board.Muted,
                                fontSize = 12.sp,
                                modifier = Modifier.testTag("round-after-$i"),
                            )
                        }
                        TextButton(
                            onClick = {
                                val t = texts[i]
                                set(i, if (t.startsWith("-")) t.drop(1) else "-$t")
                            },
                            modifier = Modifier.semantics { contentDescription = "Change sign for ${p.name}" },
                        ) { Text("±", fontSize = 22.sp) }
                        OutlinedTextField(
                            value = texts[i],
                            onValueChange = { set(i, pointsText(it)) },
                            placeholder = { Text("0", textAlign = TextAlign.End, modifier = Modifier.fillMaxWidth()) },
                            singleLine = true,
                            textStyle = LocalTextStyle.current.copy(
                                textAlign = TextAlign.End,
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold,
                            ),
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Number,
                                imeAction = if (i == players.lastIndex) ImeAction.Done else ImeAction.Next,
                            ),
                            keyboardActions = KeyboardActions(onDone = { onSave(texts.map(::pointsOf)) }),
                            modifier = Modifier.width(120.dp).testTag("round-points-$i"),
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = { onSave(texts.map(::pointsOf)) }) { Text(confirmLabel, fontWeight = FontWeight.Bold) }
        },
        dismissButton = {
            Row {
                if (onDelete != null) TextButton(onClick = onDelete) { Text("Delete round", color = Board.Players[0]) }
                TextButton(onClick = onDismiss) { Text("Cancel") }
            }
        },
    )
}

/**
 * The score sheet: one row per round, one column per player, totals at the bottom. Tap a finished round to fix
 * or delete it; tap the round in progress to finish it.
 */
@Composable
fun ScoreSheetDialog(match: Match, onRound: (Int) -> Unit, onCurrent: () -> Unit, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
        modifier = Modifier.widthIn(max = 720.dp).fillMaxWidth().padding(horizontal = 12.dp),
        title = { Text("Score sheet") },
        text = {
            Box(Modifier.horizontalScroll(rememberScrollState())) {
                Column {
                    Row(Modifier.padding(vertical = 6.dp)) {
                        Text("Round", color = Board.Muted, fontSize = 12.sp, modifier = label)
                        match.players.forEach {
                            Text(
                                it.name,
                                color = Board.player(it.color),
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                textAlign = TextAlign.End,
                                modifier = cell,
                            )
                        }
                    }
                    HorizontalDivider()
                    Column(Modifier.heightIn(max = 380.dp).verticalScroll(rememberScrollState())) {
                        if (match.rounds.isEmpty() && !match.currentStarted) {
                            Text("No rounds yet.", color = Board.Muted, modifier = Modifier.padding(vertical = 12.dp))
                        }
                        match.rounds.forEachIndexed { r, points ->
                            SheetRow("${r + 1}", points, Modifier.clickable { onRound(r) }.testTag("sheet-round-$r"))
                        }
                        if (match.currentStarted) {
                            SheetRow("${match.roundNumber}…", match.current, Modifier.clickable(onClick = onCurrent))
                        }
                    }
                    HorizontalDivider()
                    Row(Modifier.padding(vertical = 8.dp)) {
                        Text("Total", color = Board.Chalk, fontWeight = FontWeight.Bold, modifier = label)
                        match.totals.forEach {
                            Text(
                                it.toString(),
                                color = Board.Chalk,
                                fontWeight = FontWeight.Black,
                                textAlign = TextAlign.End,
                                modifier = cell,
                            )
                        }
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("Done") } },
    )
}

/** Score sheet columns: the round label, then one cell per player. */
private val label = Modifier.width(56.dp)
private val cell = Modifier.width(72.dp).padding(horizontal = 4.dp)

@Composable
private fun SheetRow(name: String, points: List<Int>, modifier: Modifier = Modifier) {
    Row(modifier.heightIn(min = 40.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(name, color = Board.Muted, modifier = label)
        points.forEach {
            Text(
                if (it == 0) "–" else it.toString(),
                color = if (it == 0) Board.Muted else Board.Chalk,
                textAlign = TextAlign.End,
                modifier = cell,
            )
        }
    }
}
