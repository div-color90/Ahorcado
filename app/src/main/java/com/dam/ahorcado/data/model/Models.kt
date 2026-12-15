package com.dam.ahorcado.data.model

enum class Category { ANIMALES, INFORMATICA, DEPORTES }

enum class Difficulty(val maxAttempts: Int) {
    FACIL(8), NORMAL(6), DIFICIL(4)
}