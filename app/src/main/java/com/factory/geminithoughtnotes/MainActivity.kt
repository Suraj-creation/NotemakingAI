package com.factory.geminithoughtnotes

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.material3.Surface
import com.factory.geminithoughtnotes.ui.NoteViewModel
import com.factory.geminithoughtnotes.ui.navigation.AppNavGraph
import com.factory.geminithoughtnotes.ui.theme.GeminiThoughtNotesTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val app = application as GeminiThoughtNotesApplication
        val viewModel: NoteViewModel by viewModels {
            NoteViewModel.provideFactory(app.container.noteRepository)
        }

        setContent {
            GeminiThoughtNotesTheme {
                Surface {
                    AppNavGraph(viewModel = viewModel)
                }
            }
        }
    }
}
