package com.dam.ahorcado.viewmodel

import androidx.lifecycle.ViewModel
import com.dam.ahorcado.data.DEFAULT_WORDS_PER_GAME
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class SettingsUiState(
    val temaOscuro: Boolean = false,
    val palabrasPorPartida: Int = DEFAULT_WORDS_PER_GAME,
    val pistasActivadas: Boolean = true,
    val mostrarCategoria: Boolean = true
)

class SettingsViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(SettingsUiState())
    val uiState: StateFlow<SettingsUiState> = _uiState.asStateFlow()

    fun setTemaOscuro(activado: Boolean) =
        _uiState.update { it.copy(temaOscuro = activado) }

    fun setPalabrasPorPartida(cantidad: Int) {
        if (cantidad == 5 || cantidad == 10) {
            _uiState.update { it.copy(palabrasPorPartida = cantidad) }
        }
    }

    fun setPistasActivadas(activadas: Boolean) =
        _uiState.update { it.copy(pistasActivadas = activadas) }

    fun setMostrarCategoria(mostrar: Boolean) =
        _uiState.update { it.copy(mostrarCategoria = mostrar) }
}