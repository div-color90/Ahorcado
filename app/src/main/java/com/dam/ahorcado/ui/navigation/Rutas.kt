package com.dam.ahorcado.ui.navigation

import android.net.Uri
import com.dam.ahorcado.data.model.Category
import com.dam.ahorcado.data.model.Difficulty

object Rutas {
    const val INICIO = "inicio"
    const val AJUSTES = "ajustes"
    const val JUEGO = "juego/{jugador}/{categoria}/{dificultad}"
    const val RESULTADO = "resultado/{jugador}/{puntuacion}"


    fun juego(jugador: String, categoria: Category, dificultad: Difficulty) =
        "juego/${Uri.encode(jugador)}/${categoria.name}/${dificultad.name}"

    fun resultado(jugador: String, puntuacion: Int) =
        "resultado/${Uri.encode(jugador)}/$puntuacion"
}