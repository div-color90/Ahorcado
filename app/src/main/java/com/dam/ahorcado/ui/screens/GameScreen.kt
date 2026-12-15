package com.dam.ahorcado.ui.screens

import android.content.res.Configuration
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.dam.ahorcado.R
import com.dam.ahorcado.data.model.Category
import com.dam.ahorcado.data.model.Difficulty
import com.dam.ahorcado.ui.theme.AhorcadoTheme
import com.dam.ahorcado.viewmodel.GameUiState
import com.dam.ahorcado.viewmodel.GameViewModel
import com.dam.ahorcado.viewmodel.RoundOutcome
import com.dam.ahorcado.viewmodel.SettingsUiState

private val ahorcadoDrawables = listOf(
    R.drawable.hangman_0, R.drawable.hangman_1, R.drawable.hangman_2,
    R.drawable.hangman_3, R.drawable.hangman_4, R.drawable.hangman_5,
    R.drawable.hangman_6, R.drawable.hangman_7, R.drawable.hangman_8
)


private fun etapaAhorcado(fallos: Int, maxIntentos: Int): Int =
    (fallos * 8 / maxIntentos).coerceIn(0, 8)

@Composable
fun GameScreen(
    jugador: String,
    categoria: Category,
    dificultad: Difficulty,
    ajustes: SettingsUiState,
    viewModel: GameViewModel,
    onFinish: (Int) -> Unit,
    onAbandonar: () -> Unit,
    modifier: Modifier = Modifier
) {
    val estado by viewModel.uiState.collectAsStateWithLifecycle()
    var letra by rememberSaveable { mutableStateOf("") }
    var mostrarDialogo by rememberSaveable { mutableStateOf(false) }


    LaunchedEffect(Unit) {
        viewModel.startGame(jugador, categoria, dificultad, ajustes.palabrasPorPartida)
    }


    LaunchedEffect(estado.isGameOver) {
        if (estado.isGameOver) onFinish(estado.score)
    }


    BackHandler { mostrarDialogo = true }

    GameContent(
        estado = estado,
        ajustes = ajustes,
        letra = letra,
        onLetraChange = { letra = it.takeLast(1) },
        onProbar = {
            viewModel.guessLetter(letra)
            letra = ""
        },
        onPista = viewModel::useHint,
        onSiguiente = viewModel::nextWord,
        onAbandonar = { mostrarDialogo = true },
        mostrarDialogo = mostrarDialogo,
        onConfirmarAbandono = {
            mostrarDialogo = false
            onAbandonar()
        },
        onCancelarAbandono = { mostrarDialogo = false },
        modifier = modifier
    )
}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GameContent(
    estado: GameUiState,
    ajustes: SettingsUiState,
    letra: String,
    onLetraChange: (String) -> Unit,
    onProbar: () -> Unit,
    onPista: () -> Unit,
    onSiguiente: () -> Unit,
    onAbandonar: () -> Unit,
    mostrarDialogo: Boolean,
    onConfirmarAbandono: () -> Unit,
    onCancelarAbandono: () -> Unit,
    modifier: Modifier = Modifier
) {
    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = {
                    Text(stringResource(R.string.game_palabra, estado.wordNumber, estado.totalWords))
                },
                actions = {
                    TextButton(onClick = onAbandonar) {
                        Text(stringResource(R.string.game_abandonar))
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {

            Card(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    if (ajustes.mostrarCategoria) {
                        Text(stringResource(R.string.game_categoria, stringResource(estado.category.labelRes())))
                    }
                    Text(
                        text = stringResource(R.string.game_puntuacion, estado.score),
                        fontWeight = FontWeight.Bold
                    )
                    Text(stringResource(R.string.game_intentos, estado.attemptsLeft))
                    LinearProgressIndicator(
                        progress = { estado.attemptsLeft.toFloat() / estado.maxAttempts },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }


            Image(
                painter = painterResource(ahorcadoDrawables[etapaAhorcado(estado.mistakes, estado.maxAttempts)]),
                contentDescription = stringResource(R.string.game_ahorcado_desc, estado.mistakes),
                colorFilter = ColorFilter.tint(MaterialTheme.colorScheme.onSurface),
                modifier = Modifier.height(200.dp)
            )


            Text(
                text = estado.maskedWord,
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )

            if (estado.roundOutcome != null) {
                ResultadoRonda(
                    estado = estado,
                    onSiguiente = onSiguiente
                )
            } else {
                EntradaLetra(
                    letra = letra,
                    onLetraChange = onLetraChange,
                    onProbar = onProbar,
                    hayError = estado.inputError
                )
                if (ajustes.pistasActivadas) {
                    OutlinedButton(
                        onClick = onPista,
                        enabled = estado.attemptsLeft > 1
                    ) {
                        Text(stringResource(R.string.game_pista))
                    }
                }
            }

            val sinLetras = stringResource(R.string.game_sin_letras)

            Text(
                text = stringResource(
                    R.string.game_letras_usadas,
                    estado.guessedLetters.joinToString(", ").ifEmpty { sinLetras }
                ),
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }

    if (mostrarDialogo) {
        AlertDialog(
            onDismissRequest = onCancelarAbandono,
            title = { Text(stringResource(R.string.game_dialogo_titulo)) },
            text = { Text(stringResource(R.string.game_dialogo_texto)) },
            confirmButton = {
                TextButton(onClick = onConfirmarAbandono) {
                    Text(stringResource(R.string.game_dialogo_confirmar))
                }
            },
            dismissButton = {
                TextButton(onClick = onCancelarAbandono) {
                    Text(stringResource(R.string.game_dialogo_cancelar))
                }
            }
        )
    }
}


@Composable
private fun EntradaLetra(
    letra: String,
    onLetraChange: (String) -> Unit,
    onProbar: () -> Unit,
    hayError: Boolean,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        OutlinedTextField(
            value = letra,
            onValueChange = onLetraChange,
            label = { Text(stringResource(R.string.game_letra)) },
            isError = hayError,
            supportingText = {
                if (hayError) Text(stringResource(R.string.game_letra_repetida))
            },
            singleLine = true,
            keyboardOptions = KeyboardOptions(
                capitalization = KeyboardCapitalization.Characters,
                imeAction = ImeAction.Done
            ),
            keyboardActions = KeyboardActions(onDone = { if (letra.isNotBlank()) onProbar() }),
            modifier = Modifier.weight(1f)
        )
        Button(onClick = onProbar, enabled = letra.isNotBlank()) {
            Text(stringResource(R.string.game_probar))
        }
    }
}


@Composable
private fun ResultadoRonda(
    estado: GameUiState,
    onSiguiente: () -> Unit,
    modifier: Modifier = Modifier
) {
    val acertada = estado.roundOutcome == RoundOutcome.WON
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = if (acertada) MaterialTheme.colorScheme.primaryContainer
            else MaterialTheme.colorScheme.errorContainer
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = if (acertada) stringResource(R.string.game_acierto)
                else stringResource(R.string.game_fallo, estado.currentWord),
                style = MaterialTheme.typography.titleMedium,
                textAlign = TextAlign.Center
            )
            Button(onClick = onSiguiente) {
                Text(
                    stringResource(
                        if (estado.wordNumber >= estado.totalWords) R.string.game_ver_resultado
                        else R.string.game_siguiente
                    )
                )
            }
        }
    }
}

private val estadoEjemplo = GameUiState(
    player = "Ana",
    category = Category.ANIMALES,
    difficulty = Difficulty.NORMAL,
    currentWord = "JIRAFA",
    maskedWord = "_ I R A _ A",
    guessedLetters = listOf('I', 'R', 'A', 'Z'),
    mistakes = 2,
    maxAttempts = 6,
    score = 45,
    wordNumber = 2,
    totalWords = 5,
    isStarted = true
)

@Preview(showBackground = true)
@Composable
fun GameContentPreview() {
    AhorcadoTheme(dynamicColor = false) {
        GameContent(
            estado = estadoEjemplo, ajustes = SettingsUiState(), letra = "",
            onLetraChange = {}, onProbar = {}, onPista = {}, onSiguiente = {},
            onAbandonar = {}, mostrarDialogo = false,
            onConfirmarAbandono = {}, onCancelarAbandono = {}
        )
    }
}

@Preview(showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
fun GameContentDarkPreview() {
    AhorcadoTheme(dynamicColor = false) {
        GameContent(
            estado = estadoEjemplo.copy(
                maskedWord = "J I R A F A", mistakes = 6, roundOutcome = RoundOutcome.LOST
            ),
            ajustes = SettingsUiState(), letra = "",
            onLetraChange = {}, onProbar = {}, onPista = {}, onSiguiente = {},
            onAbandonar = {}, mostrarDialogo = false,
            onConfirmarAbandono = {}, onCancelarAbandono = {}
        )
    }
}