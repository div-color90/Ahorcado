package com.dam.ahorcado

import android.content.res.Configuration
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.dam.ahorcado.ui.navigation.AppNavHost
import com.dam.ahorcado.ui.navigation.Rutas
import com.dam.ahorcado.ui.theme.AhorcadoTheme
import com.dam.ahorcado.viewmodel.SettingsViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val settingsViewModel: SettingsViewModel = viewModel()
            val ajustes by settingsViewModel.uiState.collectAsStateWithLifecycle()


            // El tema depende del ajuste, así que cambia en vivo
            AhorcadoTheme(darkTheme = ajustes.temaOscuro, dynamicColor = false) {
                AppPrincipal(settingsViewModel)
            }
        }
    }
}

@Composable
fun AppPrincipal(settingsViewModel: SettingsViewModel) {
    val navController = rememberNavController()
    val entrada by navController.currentBackStackEntryAsState()
    val enAjustes = entrada?.destination?.route == Rutas.AJUSTES

    AppScaffold(
        enAjustes = enAjustes,
        onJugar = {
            navController.navigate(Rutas.INICIO) {
                popUpTo(Rutas.INICIO) { inclusive = true }
            }
        },
        onAjustes = {
            navController.navigate(Rutas.AJUSTES) { launchSingleTop = true }
        }
    ) { modifier ->
        AppNavHost(
            navController = navController,
            settingsViewModel = settingsViewModel,
            modifier = modifier
        )
    }
}

// consumeWindowInsets evita que un Scaffold interno repita el padding de las barras
@Composable
fun AppScaffold(
    enAjustes: Boolean,
    onJugar: () -> Unit,
    onAjustes: () -> Unit,
    content: @Composable (Modifier) -> Unit
) {
    Scaffold(
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    selected = !enAjustes,
                    onClick = onJugar,
                    icon = { Icon(Icons.Filled.PlayArrow, contentDescription = null) },
                    label = { Text(stringResource(R.string.nav_jugar)) }
                )
                NavigationBarItem(
                    selected = enAjustes,
                    onClick = onAjustes,
                    icon = { Icon(Icons.Filled.Settings, contentDescription = null) },
                    label = { Text(stringResource(R.string.nav_ajustes)) }
                )
            }
        }
    ) { padding ->
        content(Modifier.padding(padding).consumeWindowInsets(padding))
    }
}

@Preview(showBackground = true)
@Composable
fun AppScaffoldPreview() {
    AhorcadoTheme(dynamicColor = false) {
        AppScaffold(enAjustes = false, onJugar = {}, onAjustes = {}) { modifier ->
            Box(modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("Contenido de la pantalla")
            }
        }
    }
}

@Preview(showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
fun AppScaffoldDarkPreview() {
    AhorcadoTheme(dynamicColor = false) {
        AppScaffold(enAjustes = true, onJugar = {}, onAjustes = {}) { modifier ->
            Box(modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("Contenido de la pantalla")
            }
        }
    }
}