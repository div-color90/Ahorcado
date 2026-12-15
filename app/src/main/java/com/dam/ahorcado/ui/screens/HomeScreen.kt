package com.dam.ahorcado.ui.screens
import android.content.res.Configuration
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.dam.ahorcado.R
import com.dam.ahorcado.data.model.Category
import com.dam.ahorcado.data.model.Difficulty
import com.dam.ahorcado.ui.theme.AhorcadoTheme

@StringRes
fun Category.labelRes(): Int = when (this) {
    Category.ANIMALES -> R.string.category_animales
    Category.INFORMATICA -> R.string.category_informatica
    Category.DEPORTES -> R.string.category_deportes
}

@StringRes
private fun Difficulty.labelRes(): Int = when (this) {
    Difficulty.FACIL -> R.string.difficulty_facil
    Difficulty.NORMAL -> R.string.difficulty_normal
    Difficulty.DIFICIL -> R.string.difficulty_dificil
}


@Composable
fun HomeScreen(
    onJugar: (String, Category, Difficulty) -> Unit,
    modifier: Modifier = Modifier
) {
    var nombre by rememberSaveable { mutableStateOf("") }
    var categoria by rememberSaveable { mutableStateOf(Category.ANIMALES) }
    var dificultad by rememberSaveable { mutableStateOf(Difficulty.NORMAL) }
    var intentado by rememberSaveable { mutableStateOf(false) }

    HomeContent(
        nombre = nombre,
        onNombreChange = { nombre = it },
        categoria = categoria,
        onCategoriaChange = { categoria = it },
        dificultad = dificultad,
        onDificultadChange = { dificultad = it },
        mostrarError = intentado && nombre.isBlank(),
        onJugar = {
            intentado = true
            if (nombre.isNotBlank()) onJugar(nombre.trim(), categoria, dificultad)
        },
        modifier = modifier
    )
}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeContent(
    nombre: String,
    onNombreChange: (String) -> Unit,
    categoria: Category,
    onCategoriaChange: (Category) -> Unit,
    dificultad: Difficulty,
    onDificultadChange: (Difficulty) -> Unit,
    mostrarError: Boolean,
    onJugar: () -> Unit,
    modifier: Modifier = Modifier
) {
    var expandido by remember { mutableStateOf(false) }


    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = stringResource(R.string.home_titulo),
            style = MaterialTheme.typography.headlineMedium
        )

        OutlinedTextField(
            value = nombre,
            onValueChange = onNombreChange,
            label = { Text(stringResource(R.string.home_nombre)) },
            isError = mostrarError,
            supportingText = {
                if (mostrarError) Text(stringResource(R.string.home_nombre_error))
            },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )


        Text(
            text = stringResource(R.string.home_categoria),
            style = MaterialTheme.typography.titleMedium
        )
        Column(Modifier.selectableGroup()) {
            Category.entries.forEach { opcion ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .selectable(
                            selected = categoria == opcion,
                            onClick = { onCategoriaChange(opcion) },
                            role = Role.RadioButton
                        )
                        .padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RadioButton(selected = categoria == opcion, onClick = null)
                    Text(
                        text = stringResource(opcion.labelRes()),
                        modifier = Modifier.padding(start = 8.dp)
                    )
                }
            }
        }


        ExposedDropdownMenuBox(
            expanded = expandido,
            onExpandedChange = { expandido = it }
        ) {
            OutlinedTextField(
                value = stringResource(dificultad.labelRes()),
                onValueChange = {},
                readOnly = true,
                label = { Text(stringResource(R.string.home_dificultad)) },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandido) },
                modifier = Modifier
                    .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
                    .fillMaxWidth()
            )
            ExposedDropdownMenu(
                expanded = expandido,
                onDismissRequest = { expandido = false }
            ) {
                Difficulty.entries.forEach { opcion ->
                    DropdownMenuItem(
                        text = { Text(stringResource(opcion.labelRes())) },
                        onClick = {
                            onDificultadChange(opcion)
                            expandido = false
                        }
                    )
                }
            }
        }

        Button(onClick = onJugar, modifier = Modifier.fillMaxWidth()) {
            Text(stringResource(R.string.home_jugar))
        }
    }
}

@Preview(showBackground = true)
@Composable
fun HomeContentPreview() {
    AhorcadoTheme(dynamicColor = false) {
        Surface {
            HomeContent(
                nombre = "", onNombreChange = {},
                categoria = Category.ANIMALES, onCategoriaChange = {},
                dificultad = Difficulty.NORMAL, onDificultadChange = {},
                mostrarError = true, onJugar = {}
            )
        }
    }
}

@Preview(showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
fun HomeContentDarkPreview() {
    AhorcadoTheme(dynamicColor = false) {
        Surface {
            HomeContent(
                nombre = "Ana", onNombreChange = {},
                categoria = Category.DEPORTES, onCategoriaChange = {},
                dificultad = Difficulty.DIFICIL, onDificultadChange = {},
                mostrarError = false, onJugar = {}
            )
        }
    }
}
