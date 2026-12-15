package com.dam.ahorcado.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.dam.ahorcado.data.model.Category
import com.dam.ahorcado.data.model.Difficulty
import com.dam.ahorcado.ui.screens.GameScreen
import com.dam.ahorcado.ui.screens.HomeScreen
import com.dam.ahorcado.ui.screens.ResultScreen
import com.dam.ahorcado.ui.screens.SettingsScreen
import com.dam.ahorcado.viewmodel.GameViewModel
import com.dam.ahorcado.viewmodel.SettingsViewModel



@Composable
fun AppNavHost(
    navController: NavHostController,
    settingsViewModel: SettingsViewModel,
    modifier: Modifier = Modifier
) {
    val gameViewModel: GameViewModel = viewModel()
    val ajustes by settingsViewModel.uiState.collectAsStateWithLifecycle()

    NavHost(
        navController = navController,
        startDestination = Rutas.INICIO,
        modifier = modifier
    ) {
        composable(Rutas.INICIO) {
            HomeScreen(
                onJugar = { jugador, categoria, dificultad ->
                    gameViewModel.resetGame()
                    navController.navigate(Rutas.juego(jugador, categoria, dificultad))
                }
            )
        }

        composable(
            route = Rutas.JUEGO,
            arguments = listOf(
                navArgument("jugador") { type = NavType.StringType },
                navArgument("categoria") { type = NavType.StringType },
                navArgument("dificultad") { type = NavType.StringType }
            )
        ) { entrada ->
            val jugador = entrada.arguments?.getString("jugador").orEmpty()
            val categoria = Category.valueOf(
                entrada.arguments?.getString("categoria") ?: Category.ANIMALES.name
            )
            val dificultad = Difficulty.valueOf(
                entrada.arguments?.getString("dificultad") ?: Difficulty.NORMAL.name
            )

            GameScreen(
                jugador = jugador,
                categoria = categoria,
                dificultad = dificultad,
                ajustes = ajustes,
                viewModel = gameViewModel,
                onFinish = { puntuacion ->
                    navController.navigate(Rutas.resultado(jugador, puntuacion)) {
                        popUpTo(Rutas.INICIO)
                    }
                },
                onAbandonar = { navController.popBackStack(Rutas.INICIO, inclusive = false) }
            )
        }

        composable(
            route = Rutas.RESULTADO,
            arguments = listOf(
                navArgument("jugador") { type = NavType.StringType },
                navArgument("puntuacion") { type = NavType.IntType }
            )
        ) { entrada ->
            ResultScreen(
                jugador = entrada.arguments?.getString("jugador").orEmpty(),
                puntuacion = entrada.arguments?.getInt("puntuacion") ?: 0,
                viewModel = gameViewModel,
                onJugarOtraVez = { navController.popBackStack(Rutas.INICIO, inclusive = false) }
            )
        }

        composable(Rutas.AJUSTES) {
            SettingsScreen(viewModel = settingsViewModel)
        }
    }
}