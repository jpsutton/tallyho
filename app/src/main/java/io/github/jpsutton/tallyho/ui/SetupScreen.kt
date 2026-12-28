package io.github.jpsutton.tallyho.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.jpsutton.tallyho.game.Match

/** Who plays and how the game ends. Starts from the last table, so a regular group only taps Start. */
@Composable
fun SetupScreen(vm: TallyViewModel) {
    Box(Modifier.fillMaxSize().safeDrawingPadding().imePadding(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            Modifier.widthIn(max = 560.dp).fillMaxWidth(),
            contentPadding = PaddingValues(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                Column(Modifier.padding(bottom = 8.dp)) {
                    Text("Tallyho!", fontSize = 44.sp, fontWeight = FontWeight.Black, color = Board.Gold)
                    Text("Who's playing?", style = MaterialTheme.typography.titleMedium, color = Board.Muted)
                }
            }
            itemsIndexed(vm.names, key = { i, _ -> i }) { i, name ->
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Box(
                        Modifier
                            .size(40.dp)
                            .background(Board.player(vm.colors[i]), CircleShape)
                            .clickable { vm.nextColor(i) }
                            .semantics { contentDescription = "Change colour of player ${i + 1}" },
                    )
                    OutlinedTextField(
                        value = name,
                        onValueChange = { vm.rename(i, it) },
                        placeholder = { Text("Player ${i + 1}") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(
                            capitalization = KeyboardCapitalization.Words,
                            imeAction = ImeAction.Next,
                        ),
                        modifier = Modifier.weight(1f),
                    )
                    TextButton(
                        onClick = { vm.removePlayer(i) },
                        enabled = vm.names.size > Match.MIN_PLAYERS,
                        modifier = Modifier.semantics { contentDescription = "Remove player ${i + 1}" },
                    ) { Text("✕", fontSize = 20.sp) }
                }
            }
            item {
                OutlinedButton(
                    onClick = vm::addPlayer,
                    enabled = vm.names.size < Match.MAX_PLAYERS,
                    modifier = Modifier.fillMaxWidth(),
                ) { Text("+ Add player") }
            }
            item {
                Column(
                    Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp)
                        .background(Board.Panel, RoundedCornerShape(16.dp))
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Text("How it ends", style = MaterialTheme.typography.titleSmall)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.horizontalScroll(rememberScrollState())) {
                        Presets.forEach { preset ->
                            SuggestionChip(onClick = { vm.applyPreset(preset) }, label = { Text(preset.name) })
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        OutlinedTextField(
                            value = vm.target,
                            onValueChange = vm::setTargetText,
                            label = { Text("Play to") },
                            placeholder = { Text("Any score") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Next),
                            modifier = Modifier.weight(1f),
                        )
                        OutlinedTextField(
                            value = vm.roundLimit,
                            onValueChange = vm::setRoundLimitText,
                            label = { Text("Rounds") },
                            placeholder = { Text("No limit") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Done),
                            modifier = Modifier.weight(1f),
                        )
                    }
                    Row(
                        Modifier.fillMaxWidth().clickable { vm.lowWins = !vm.lowWins },
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text("Lowest score wins")
                            Text(
                                "Shanghai rummy, golf, Hearts and the like",
                                style = MaterialTheme.typography.bodySmall,
                                color = Board.Muted,
                            )
                        }
                        Switch(checked = vm.lowWins, onCheckedChange = { vm.lowWins = it })
                    }
                }
            }
            item {
                Spacer(Modifier.height(4.dp))
                Button(onClick = vm::start, modifier = Modifier.fillMaxWidth().height(56.dp)) {
                    Text("Let's play", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

/** A common way to end a game, filled into the setup form by its chip. The form stays editable. */
data class Preset(val name: String, val target: Int?, val roundLimit: Int?, val lowWins: Boolean)

val Presets = listOf(
    Preset("Shanghai rummy", target = null, roundLimit = 7, lowWins = true),
    Preset("Golf (9 holes)", target = null, roundLimit = 9, lowWins = true),
    Preset("Hearts", target = 100, roundLimit = null, lowWins = true),
    Preset("First to 500", target = 500, roundLimit = null, lowWins = false),
    Preset("Open-ended", target = null, roundLimit = null, lowWins = false),
)
