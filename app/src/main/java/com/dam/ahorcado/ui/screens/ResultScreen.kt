package com.dam.ahorcado.ui.screens

import android.content.Intent
import android.content.res.Configuration
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.dam.ahorcado.R
import com.dam.ahorcado.ui.theme.AhorcadoTheme
import com.dam.ahorcado.viewmodel.GameViewModel
import com.dam.ahorcado.viewmodel.PlayedWord


@Composable
fun ResultScreen(
    jugador: String,
    puntuacion: Int,
    viewModel: GameViewModel,
    onJugarOtraVez: () -> Unit,
    modifier: Modifier = Modifier
) {

    val estado by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val textoCompartir = stringResource(R.string.result_compartir_texto, jugador, puntuacion)
    val tituloChooser = stringResource(R.string.result_compartir_chooser)

    ResultContent(
        jugador = jugador,
        puntuacion = puntuacion,
        palabras = estado.playedWords,
        onCompartir = {
            // Intent implícito: Android ofrece las apps que saben enviar texto
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, textoCompartir)
            }
            context.startActivity(Intent.createChooser(intent, tituloChooser))
        },
        onJugarOtraVez = onJugarOtraVez,
        modifier = modifier
    )
}


@Composable
fun ResultContent(
    jugador: String,
    puntuacion: Int,
    palabras: List<PlayedWord>,
    onCompartir: () -> Unit,
    onJugarOtraVez: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = stringResource(R.string.result_titulo),
            style = MaterialTheme.typography.headlineMedium
        )

        Card(modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp)) {
                Text(stringResource(R.string.result_jugador, jugador))
                Text(
                    text = stringResource(R.string.result_puntuacion, puntuacion),
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Text(
            text = stringResource(R.string.result_resumen),
            style = MaterialTheme.typography.titleMedium
        )


        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(palabras, key = { it.word }) { palabra ->
                FilaPalabra(palabra)
            }
        }

        Button(onClick = onCompartir, modifier = Modifier.fillMaxWidth()) {
            Text(stringResource(R.string.result_compartir))
        }
        OutlinedButton(onClick = onJugarOtraVez, modifier = Modifier.fillMaxWidth()) {
            Text(stringResource(R.string.result_jugar_otra_vez))
        }
    }
}


@Composable
private fun FilaPalabra(palabra: PlayedWord, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = if (palabra.guessed) MaterialTheme.colorScheme.primaryContainer
            else MaterialTheme.colorScheme.errorContainer
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text = palabra.word, fontWeight = FontWeight.Bold)
            Text(
                text = stringResource(
                    if (palabra.guessed) R.string.result_acertada else R.string.result_fallada
                )
            )
        }
    }
}

private val palabrasEjemplo = listOf(
    PlayedWord("JIRAFA", true),
    PlayedWord("TIBURON", false),
    PlayedWord("CANGURO", true),
    PlayedWord("PINGUINO", true),
    PlayedWord("CARACOL", false)
)

@Preview(showBackground = true)
@Composable
fun ResultContentPreview() {
    AhorcadoTheme(dynamicColor = false) {
        Surface {
            ResultContent(
                jugador = "Ana", puntuacion = 135, palabras = palabrasEjemplo,
                onCompartir = {}, onJugarOtraVez = {}
            )
        }
    }
}

@Preview(showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
fun ResultContentDarkPreview() {
    AhorcadoTheme(dynamicColor = false) {
        Surface {
            ResultContent(
                jugador = "Ana", puntuacion = 135, palabras = palabrasEjemplo,
                onCompartir = {}, onJugarOtraVez = {}
            )
        }
    }
}