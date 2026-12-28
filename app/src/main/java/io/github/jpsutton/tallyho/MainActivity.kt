package io.github.jpsutton.tallyho

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.material3.Surface
import io.github.jpsutton.tallyho.ui.ScoreScreen
import io.github.jpsutton.tallyho.ui.SetupScreen
import io.github.jpsutton.tallyho.ui.TallyViewModel
import io.github.jpsutton.tallyho.ui.TallyhoTheme

class MainActivity : ComponentActivity() {
    private val vm: TallyViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            TallyhoTheme {
                Surface {
                    // A match in progress opens straight onto the board; back then leaves the app, scores kept.
                    when (val match = vm.match) {
                        null -> SetupScreen(vm)
                        else -> ScoreScreen(vm, match)
                    }
                }
            }
        }
    }
}
