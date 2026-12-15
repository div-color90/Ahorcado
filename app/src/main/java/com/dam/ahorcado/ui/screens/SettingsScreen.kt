package com.dam.ahorcado.ui.screens

import android.content.res.Configuration
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.Checkbox
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.dam.ahorcado.R
import com.dam.ahorcado.ui.theme.AhorcadoTheme
import com.dam.ahorcado.viewmodel.SettingsUiState
import com.dam.ahorcado.viewmodel.SettingsViewModel


@Composable
fun SettingsScreen(
    viewModel: SettingsViewModel,
    modifier: Modifier = Modifier
) {
    val ajustes by viewModel.uiState.collectAsStateWithLifecycle()

    SettingsContent(
        ajustes = ajustes,
        onTemaOscuroChange = viewModel::setTemaOscuro,
        onPalabrasChange = viewModel::setPalabrasPorPartida,
        onPistasChange = viewModel::setPistasActivadas,
        onMostrarCategoriaChange = viewModel::setMostrarCategoria,
        modifier = modifier
    )
}

@Composable
fun SettingsContent(
    ajustes: SettingsUiState,
    onTemaOscuroChange: (Boolean) -> Unit,
    onPalabrasChange: (Int) -> Unit,
    onPistasChange: (Boolean) -> Unit,
    onMostrarCategoriaChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = stringResource(R.string.settings_titulo),
            style = MaterialTheme.typography.headlineMedium
        )

        Card(modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {

                FilaSwitch(
                    titulo = stringResource(R.string.settings_tema_oscuro),
                    descripcion = stringResource(R.string.settings_tema_oscuro_desc),
                    activado = ajustes.temaOscuro,
                    onCambio = onTemaOscuroChange
                )

                HorizontalDivider()

                // Switch: pistas
                FilaSwitch(
                    titulo = stringResource(R.string.settings_pistas),
                    descripcion = stringResource(R.string.settings_pistas_desc),
                    activado = ajustes.pistasActivadas,
                    onCambio = onPistasChange
                )

                HorizontalDivider()


                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .toggleable(
                            value = ajustes.mostrarCategoria,
                            onValueChange = onMostrarCategoriaChange,
                            role = Role.Checkbox
                        ),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(checked = ajustes.mostrarCategoria, onCheckedChange = null)
                    Text(
                        text = stringResource(R.string.settings_mostrar_categoria),
                        modifier = Modifier.padding(start = 12.dp)
                    )
                }
            }
        }

        Card(modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp)) {
                Text(
                    text = stringResource(R.string.settings_palabras),
                    style = MaterialTheme.typography.titleMedium
                )
                Column(Modifier.selectableGroup()) {
                    listOf(5, 10).forEach { cantidad ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .selectable(
                                    selected = ajustes.palabrasPorPartida == cantidad,
                                    onClick = { onPalabrasChange(cantidad) },
                                    role = Role.RadioButton
                                )
                                .padding(vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = ajustes.palabrasPorPartida == cantidad,
                                onClick = null
                            )
                            Text(
                                text = stringResource(R.string.settings_palabras_opcion, cantidad),
                                modifier = Modifier.padding(start = 12.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FilaSwitch(
    titulo: String,
    descripcion: String,
    activado: Boolean,
    onCambio: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .toggleable(value = activado, onValueChange = onCambio, role = Role.Switch),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            Text(titulo, style = MaterialTheme.typography.bodyLarge)
            Text(
                text = descripcion,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Switch(checked = activado, onCheckedChange = null)
    }
}

@Preview(showBackground = true)
@Composable
fun SettingsContentPreview() {
    AhorcadoTheme(dynamicColor = false) {
        Surface {
            SettingsContent(
                ajustes = SettingsUiState(),
                onTemaOscuroChange = {}, onPalabrasChange = {},
                onPistasChange = {}, onMostrarCategoriaChange = {}
            )
        }
    }
}

@Preview(showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
fun SettingsContentDarkPreview() {
    AhorcadoTheme(dynamicColor = false) {
        Surface {
            SettingsContent(
                ajustes = SettingsUiState(temaOscuro = true, palabrasPorPartida = 10),
                onTemaOscuroChange = {}, onPalabrasChange = {},
                onPistasChange = {}, onMostrarCategoriaChange = {}
            )
        }
    }
}