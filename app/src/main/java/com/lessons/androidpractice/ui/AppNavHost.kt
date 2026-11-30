package com.lessons.androidpractice.ui

import android.content.Intent
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.navigation
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import androidx.navigation.NavBackStackEntry
import com.lessons.androidpractice.SecondActivity

@Composable
fun AppNavHost(modifier: Modifier = Modifier)
{
    val navController = rememberNavController()
    val context = LocalContext.current

    Column(modifier = modifier) {
        Row {
            TextButton(onClick = { navController.navigate("notes") }) { Text("Notes") }
            TextButton(onClick = { navController.navigate("users") }) { Text("Users") }
            TextButton(onClick = { navController.navigate("edit") }) { Text("Draft") }
            TextButton(onClick = { context.startActivity(Intent(context, SecondActivity::class.java)) }) {
                Text("Second")
            }
        }

        NavHost(navController = navController, startDestination = "notes") {
            composable("notes") {
                NoteScreen(onNoteClick = { id -> navController.navigate("note/$id") })
            }
            composable(
                route = "note/{noteId}",
                arguments = listOf(navArgument("noteId") { type = NavType.LongType })
            ) {
                NoteDetailScreen()
            }
            composable("users") {
                UsersScreen()
            }

            // Nested graph: both screens share one DraftViewModel scoped to the "edit" entry
            navigation(startDestination = "edit_title", route = "edit") {
                composable("edit_title") { entry ->
                    EditTitleScreen(
                        viewModel = hiltViewModel(navController.editGraphEntry(entry)),
                        onNext = { navController.navigate("edit_body") }
                    )
                }
                composable("edit_body") { entry ->
                    EditBodyScreen(
                        viewModel = hiltViewModel(navController.editGraphEntry(entry)),
                        onDone = { navController.popBackStack("edit", inclusive = true) }
                    )
                }
            }
        }
    }
}

// Back stack entry of the "edit" graph, remembered per destination entry
@Composable
private fun NavHostController.editGraphEntry(entry: NavBackStackEntry): NavBackStackEntry =
    remember(entry) { getBackStackEntry("edit") }
