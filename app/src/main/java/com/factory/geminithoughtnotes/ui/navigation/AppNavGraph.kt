package com.factory.geminithoughtnotes.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.factory.geminithoughtnotes.ui.NoteViewModel
import com.factory.geminithoughtnotes.ui.screens.NoteEditorScreen
import com.factory.geminithoughtnotes.ui.screens.NoteListScreen

object Destinations {
    const val HOME = "home"
    const val EDITOR = "editor/{noteId}"
    const val NEW_NOTE = "editor/new"
}

@Composable
fun AppNavGraph(
    navController: NavHostController = rememberNavController(),
    viewModel: NoteViewModel
) {
    NavHost(navController = navController, startDestination = Destinations.HOME) {
        composable(Destinations.HOME) {
            val notesState by viewModel.notesUiState.collectAsState()
            NoteListScreen(
                state = notesState,
                onNoteSelected = { id ->
                    viewModel.selectNote(id)
                    navController.navigate("editor/$id")
                },
                onCreateNew = {
                    viewModel.selectNote(null)
                    navController.navigate(Destinations.NEW_NOTE)
                }
            )
        }
        composable(Destinations.NEW_NOTE) {
            val editorState by viewModel.editorUiState.collectAsState()
            NoteEditorScreen(
                state = editorState,
                onBack = { navController.popBackStack() },
                onSave = { viewModel.saveNote() },
                onDelete = {
                    viewModel.deleteNote()
                    navController.popBackStack()
                },
                onTitleChanged = viewModel::updateTitle,
                onRawChanged = viewModel::updateRawContent,
                onPolishedChanged = viewModel::updatePolishedContent,
                onTagsChanged = viewModel::updateTags,
                onPolish = viewModel::requestPolish,
                onToggleAi = viewModel::toggleAi,
                onToastConsumed = viewModel::clearToast
            )
        }
        composable(
            route = "editor/{noteId}",
            arguments = listOf(navArgument("noteId") { type = NavType.LongType })
        ) { backStackEntry ->
            val noteId = backStackEntry.arguments?.getLong("noteId")
            val editorState by viewModel.editorUiState.collectAsState()
            NoteEditorScreen(
                state = editorState,
                onBack = { navController.popBackStack() },
                onSave = { viewModel.saveNote() },
                onDelete = {
                    viewModel.deleteNote()
                    navController.popBackStack()
                },
                onTitleChanged = viewModel::updateTitle,
                onRawChanged = viewModel::updateRawContent,
                onPolishedChanged = viewModel::updatePolishedContent,
                onTagsChanged = viewModel::updateTags,
                onPolish = viewModel::requestPolish,
                onToggleAi = viewModel::toggleAi,
                onToastConsumed = viewModel::clearToast
            )
            LaunchedEffect(noteId) {
                if (noteId != null) {
                    viewModel.selectNote(noteId)
                }
            }
        }
    }
}
