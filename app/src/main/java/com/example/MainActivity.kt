package com.example

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.data.local.BeleprompterDatabase
import com.example.data.local.PrompterPreferencesRepository
import com.example.data.local.PrompterSettings
import com.example.data.repository.ScriptRepository
import com.example.ui.editor.EditorScreen
import com.example.ui.editor.EditorViewModel
import com.example.ui.home.HomeScreen
import com.example.ui.home.HomeViewModel
import com.example.ui.prompter.PrompterScreen
import com.example.ui.prompter.PrompterViewModel
import com.example.ui.theme.BeleprompterTheme

private const val ROUTE_HOME = "home"
private const val ROUTE_EDITOR = "editor/{scriptId}"
private const val ROUTE_PROMPTER = "prompter/{scriptId}"

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT)
        )

        val database = BeleprompterDatabase.getInstance(applicationContext)
        val scriptRepository = ScriptRepository(database.scriptDao())
        val prefsRepository = PrompterPreferencesRepository(applicationContext)

        setContent {
            val settings by prefsRepository.settings.collectAsStateWithLifecycle(
                initialValue = PrompterSettings()
            )

            BeleprompterTheme(appTheme = settings.appTheme) {
                val navController = rememberNavController()

                NavHost(
                    navController = navController,
                    startDestination = ROUTE_HOME
                ) {
                    composable(ROUTE_HOME) {
                        val homeViewModel: HomeViewModel = viewModel(
                            factory = remember {
                                HomeViewModel.Factory(scriptRepository, prefsRepository)
                            }
                        )
                        HomeScreen(
                            viewModel = homeViewModel,
                            onCreateNewScript = {
                                navController.navigate("editor/0")
                            },
                            onEditScript = { id ->
                                navController.navigate("editor/$id")
                            },
                            onStartPrompter = { id ->
                                navController.navigate("prompter/$id")
                            }
                        )
                    }

                    composable(
                        route = ROUTE_EDITOR,
                        arguments = listOf(navArgument("scriptId") { type = NavType.LongType })
                    ) { backStackEntry ->
                        val scriptId = backStackEntry.arguments?.getLong("scriptId") ?: 0L
                        val editorViewModel: EditorViewModel = viewModel(
                            factory = remember(scriptId) {
                                EditorViewModel.Factory(scriptId, scriptRepository)
                            }
                        )
                        EditorScreen(
                            viewModel = editorViewModel,
                            onBack = { navController.popBackStack() },
                            onStartPrompter = { savedId ->
                                navController.navigate("prompter/$savedId") {
                                    popUpTo("editor/$scriptId") { inclusive = true }
                                }
                            }
                        )
                    }

                    composable(
                        route = ROUTE_PROMPTER,
                        arguments = listOf(navArgument("scriptId") { type = NavType.LongType })
                    ) { backStackEntry ->
                        val scriptId = backStackEntry.arguments?.getLong("scriptId") ?: 0L
                        val prompterViewModel: PrompterViewModel = viewModel(
                            factory = remember(scriptId) {
                                PrompterViewModel.Factory(scriptId, scriptRepository, prefsRepository)
                            }
                        )
                        PrompterScreen(
                            viewModel = prompterViewModel,
                            onBack = { navController.popBackStack() }
                        )
                    }
                }
            }
        }
    }
}
