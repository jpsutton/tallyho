package io.github.jpsutton.tallyho.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.togetherWith
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.jpsutton.tallyho.game.Match

/**
 * The scoreboard: one card per player with their total. Score a whole round at once with the button at the bottom
 * (any points for everyone), or a player at a time with +1/-1 and the keypad, into the round in progress.
 */
@Composable
fun ScoreScreen(vm: TallyViewModel, match: Match) {
    KeepScreenOn()
    var keypadFor by rememberSaveable { mutableStateOf<Int?>(null) }
    var scoringRound by rememberSaveable { mutableStateOf(false) }
    var editingRound by rememberSaveable { mutableStateOf<Int?>(null) }
    var showSheet by rememberSaveable { mutableStateOf(false) }
    var confirmNewTable by rememberSaveable { mutableStateOf(false) }

    val totals = match.totals
    val places = match.places
    val winners = match.winners

    Column(Modifier.fillMaxSize().safeDrawingPadding(), horizontalAlignment = Alignment.CenterHorizontally) {
        TopBar(
            match = match,
            canUndo = vm.canUndo,
            onUndo = vm::undo,
            onSheet = { showSheet = true },
            onRematch = vm::rematch,
            onNewTable = { confirmNewTable = true },
        )
        AnimatedVisibility(winners.isNotEmpty()) {
            WinnerBanner(winners.joinToString(" & ") { match.players[it].name }, winners.size > 1, onRematch = vm::rematch)
        }
        LazyColumn(
            Modifier.widthIn(max = 640.dp).fillMaxWidth().weight(1f),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            items(match.players.indices.toList(), key = { it }) { i ->
                PlayerCard(
                    name = match.players[i].name,
                    color = match.players[i].color,
                    total = totals[i],
                    thisRound = match.current[i],
                    place = places[i],
                    leading = places[i] == 1 && (match.rounds.isNotEmpty() || match.currentStarted),
                    onMinus = { vm.add(i, -1, quick = true) },
                    onPlus = { vm.add(i, 1, quick = true) },
                    onKeypad = { keypadFor = i },
                )
            }
        }
        Button(
            onClick = { scoringRound = true },
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .widthIn(max = 640.dp)
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp)
                .height(56.dp),
        ) {
            Text(
                (if (match.currentStarted) "Finish round " else "Score round ") + match.roundNumber,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
            )
        }
    }

    keypadFor?.let { i ->
        if (i in match.players.indices) {
            KeypadDialog(
                name = match.players[i].name,
                color = match.players[i].color,
                onDismiss = { keypadFor = null },
                onApply = { points ->
                    vm.add(i, points)
                    keypadFor = null
                },
            )
        }
    }
    if (scoringRound) {
        RoundDialog(
            title = "Round ${match.roundNumber}",
            players = match.players,
            before = totals.mapIndexed { i, t -> t - match.current[i] },
            initial = match.current,
            confirmLabel = "Finish round",
            onSave = { points ->
                vm.finishRound(points)
                scoringRound = false
            },
            onDismiss = { scoringRound = false },
        )
    }
    editingRound?.let { r ->
        if (r in match.rounds.indices) {
            RoundDialog(
                title = "Edit round ${r + 1}",
                players = match.players,
                before = totals.mapIndexed { i, t -> t - match.rounds[r][i] },
                initial = match.rounds[r],
                confirmLabel = "Save",
                onSave = { points ->
                    vm.editRound(r, points)
                    editingRound = null
                },
                onDelete = {
                    vm.removeRound(r)
                    editingRound = null
                },
                onDismiss = { editingRound = null },
            )
        }
    }
    if (showSheet) {
        ScoreSheetDialog(
            match,
            onRound = { editingRound = it },
            onCurrent = { scoringRound = true },
            onDismiss = { showSheet = false },
        )
    }
    if (confirmNewTable) {
        AlertDialog(
            onDismissRequest = { confirmNewTable = false },
            title = { Text("New table?") },
            text = { Text("This game's scores are thrown away. Players and settings stay filled in.") },
            confirmButton = {
                TextButton(onClick = {
                    confirmNewTable = false
                    vm.newTable()
                }) { Text("New table") }
            },
            dismissButton = { TextButton(onClick = { confirmNewTable = false }) { Text("Cancel") } },
        )
    }
}

@Composable
private fun TopBar(
    match: Match,
    canUndo: Boolean,
    onUndo: () -> Unit,
    onSheet: () -> Unit,
    onRematch: () -> Unit,
    onNewTable: () -> Unit,
) {
    var menu by rememberSaveable { mutableStateOf(false) }
    Row(
        Modifier.widthIn(max = 640.dp).fillMaxWidth().padding(start = 20.dp, end = 4.dp, top = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text("Tallyho!", fontSize = 26.sp, fontWeight = FontWeight.Black, color = Board.Gold)
            Text(
                listOfNotNull(
                    "Round ${minOf(match.roundNumber, match.roundLimit ?: Int.MAX_VALUE)}" +
                        (match.roundLimit?.let { " of $it" } ?: ""),
                    match.target?.let { "to $it" },
                    if (match.lowWins) "lowest wins" else "highest wins",
                ).joinToString(" · "),
                style = MaterialTheme.typography.bodySmall,
                color = Board.Muted,
            )
        }
        TextButton(onClick = onUndo, enabled = canUndo) { Text("Undo") }
        TextButton(onClick = onSheet) { Text("Sheet") }
        Box {
            TextButton(onClick = { menu = true }, modifier = Modifier.semantics { contentDescription = "More" }) {
                Text("⋮", fontSize = 22.sp)
            }
            DropdownMenu(expanded = menu, onDismissRequest = { menu = false }) {
                DropdownMenuItem(text = { Text("Rematch (scores to 0)") }, onClick = {
                    menu = false
                    onRematch()
                })
                DropdownMenuItem(text = { Text("New table…") }, onClick = {
                    menu = false
                    onNewTable()
                })
            }
        }
    }
}

@Composable
private fun WinnerBanner(names: String, tie: Boolean, onRematch: () -> Unit) {
    Row(
        Modifier
            .widthIn(max = 640.dp)
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp)
            .background(Board.Gold, RoundedCornerShape(16.dp))
            .padding(start = 16.dp, end = 8.dp, top = 10.dp, bottom = 10.dp)
            .testTag("winner"),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            if (tie) "🏆 Tie: $names!" else "🏆 $names wins!",
            color = Board.GoldInk,
            fontWeight = FontWeight.Bold,
            fontSize = 18.sp,
            modifier = Modifier.weight(1f),
        )
        TextButton(onClick = onRematch) { Text("Rematch", color = Board.GoldInk, fontWeight = FontWeight.Bold) }
    }
}

@Composable
private fun PlayerCard(
    name: String,
    color: Int,
    total: Int,
    thisRound: Int,
    place: Int,
    leading: Boolean,
    onMinus: () -> Unit,
    onPlus: () -> Unit,
    onKeypad: () -> Unit,
) {
    val accent = Board.player(color)
    Row(
        Modifier
            .fillMaxWidth()
            .heightIn(min = 96.dp)
            .background(Board.Panel, RoundedCornerShape(18.dp)),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.width(8.dp).height(96.dp).background(accent, RoundedCornerShape(topStart = 18.dp, bottomStart = 18.dp)))
        Column(
            Modifier
                .weight(1f)
                .clickable(onClick = onKeypad)
                .padding(horizontal = 14.dp, vertical = 10.dp)
                .semantics { contentDescription = "$name: $total. Tap to enter points." },
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    name,
                    color = accent,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 17.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false),
                )
                if (leading) Text("  👑", fontSize = 15.sp)
            }
            Row(verticalAlignment = Alignment.Bottom) {
                AnimatedContent(
                    targetState = total,
                    transitionSpec = {
                        val up = targetState > initialState
                        (slideInVertically { if (up) it else -it } + fadeIn()) togetherWith
                            (slideOutVertically { if (up) -it else it } + fadeOut())
                    },
                    label = "total",
                ) { t ->
                    Text(t.toString(), fontSize = 44.sp, fontWeight = FontWeight.Black, modifier = Modifier.testTag("total-$name"))
                }
                Text(
                    ordinal(place),
                    color = Board.Muted,
                    style = MaterialTheme.typography.labelMedium,
                    modifier = Modifier.padding(start = 8.dp, bottom = 10.dp),
                )
            }
            if (thisRound != 0) {
                Text(
                    "this round ${signed(thisRound)}",
                    color = Board.Muted,
                    style = MaterialTheme.typography.labelMedium,
                    modifier = Modifier.testTag("round-$name"),
                )
            }
        }
        Row(Modifier.padding(end = 12.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            StepButton("−", "Minus one for $name", onMinus)
            StepButton("+", "Plus one for $name", onPlus)
        }
    }
}

@Composable
private fun StepButton(label: String, description: String, onClick: () -> Unit) {
    FilledTonalButton(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        contentPadding = PaddingValues(0.dp),
        modifier = Modifier.size(56.dp).semantics { contentDescription = description },
    ) { Text(label, fontSize = 28.sp, fontWeight = FontWeight.Bold) }
}

/** A keypad for any amount, added or taken away, so the system keyboard never covers the board. */
@Composable
private fun KeypadDialog(name: String, color: Int, onDismiss: () -> Unit, onApply: (Int) -> Unit) {
    var digits by rememberSaveable { mutableStateOf("") }
    val amount = digits.toIntOrNull() ?: 0
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(name, color = Board.player(color), maxLines = 1, overflow = TextOverflow.Ellipsis) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    digits.ifEmpty { "0" },
                    fontSize = 40.sp,
                    fontWeight = FontWeight.Black,
                    textAlign = TextAlign.End,
                    modifier = Modifier.fillMaxWidth().testTag("keypad-amount"),
                )
                listOf(listOf("1", "2", "3"), listOf("4", "5", "6"), listOf("7", "8", "9"), listOf("C", "0", "⌫")).forEach { row ->
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        row.forEach { key ->
                            OutlinedButton(
                                onClick = {
                                    digits = when (key) {
                                        "C" -> ""
                                        "⌫" -> digits.dropLast(1)
                                        else -> if (digits.length < 6) (digits + key).trimStart('0') else digits
                                    }
                                },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(1f).height(52.dp),
                            ) { Text(key, fontSize = 22.sp) }
                        }
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(top = 4.dp)) {
                    FilledTonalButton(
                        onClick = { onApply(-amount) },
                        enabled = amount > 0,
                        modifier = Modifier.weight(1f).height(52.dp),
                    ) { Text("− Take", fontSize = 17.sp) }
                    Button(
                        onClick = { onApply(amount) },
                        enabled = amount > 0,
                        modifier = Modifier.weight(1f).height(52.dp),
                    ) { Text("+ Add", fontSize = 17.sp, fontWeight = FontWeight.Bold) }
                }
            }
        },
        confirmButton = {},
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
    )
}

/** [n] with its sign, a real minus for negatives: "+5", "−3", "0". */
internal fun signed(n: Int): String = when {
    n > 0 -> "+$n"
    n < 0 -> "−${-n.toLong()}"
    else -> "0"
}

private fun ordinal(n: Int): String {
    val suffix = if (n % 100 in 11..13) "th" else when (n % 10) {
        1 -> "st"
        2 -> "nd"
        3 -> "rd"
        else -> "th"
    }
    return "$n$suffix"
}

/** Keep the screen on while the board is up: it sits on the table between turns. */
@Composable
private fun KeepScreenOn() {
    val view = LocalView.current
    DisposableEffect(view) {
        view.keepScreenOn = true
        onDispose { view.keepScreenOn = false }
    }
}
