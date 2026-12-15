package com.dam.ahorcado.viewmodel

import com.dam.ahorcado.data.model.Category
import com.dam.ahorcado.data.model.Difficulty

data class PlayedWord(val word: String, val guessed: Boolean)

enum class RoundOutcome { WON, LOST }

data class GameUiState(
    val player: String = "",
    val category: Category = Category.ANIMALES,
    val difficulty: Difficulty = Difficulty.NORMAL,
    val currentWord: String = "",
    val maskedWord: String = "",
    val guessedLetters: List<Char> = emptyList(),
    val mistakes: Int = 0,
    val maxAttempts: Int = Difficulty.NORMAL.maxAttempts,
    val score: Int = 0,
    val wordNumber: Int = 0,
    val totalWords: Int = 5,
    val playedWords: List<PlayedWord> = emptyList(),
    val roundOutcome: RoundOutcome? = null,
    val inputError: Boolean = false,
    val isStarted: Boolean = false,
    val isGameOver: Boolean = false
) {
    val attemptsLeft: Int get() = maxAttempts - mistakes
}