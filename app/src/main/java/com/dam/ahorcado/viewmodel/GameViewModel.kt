package com.dam.ahorcado.viewmodel

import androidx.lifecycle.ViewModel
import com.dam.ahorcado.data.BONUS_PER_ATTEMPT
import com.dam.ahorcado.data.SCORE_INCREASE
import com.dam.ahorcado.data.model.Category
import com.dam.ahorcado.data.model.Difficulty
import com.dam.ahorcado.data.words.animalWords
import com.dam.ahorcado.data.words.computerWords
import com.dam.ahorcado.data.words.sportWords
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

// Único responsable de la lógica del juego. La UI solo llama a sus funciones.
class GameViewModel : ViewModel() {

    // MutableStateFlow privado: solo el ViewModel puede modificar el estado
    private val _uiState = MutableStateFlow(GameUiState())
    val uiState: StateFlow<GameUiState> = _uiState.asStateFlow()

    // Palabras ya usadas en esta partida, para no repetir (como usedWords en Unscramble)
    private val usedWords = mutableSetOf<String>()

    /** Solo arranca si no hay partida: así rotar la pantalla no la reinicia. */
    fun startGame(player: String, category: Category, difficulty: Difficulty, totalWords: Int) {
        if (_uiState.value.isStarted) return
        usedWords.clear()
        _uiState.value = GameUiState(
            player = player,
            category = category,
            difficulty = difficulty,
            maxAttempts = difficulty.maxAttempts,
            totalWords = totalWords,
            isStarted = true
        )
        loadNewWord()
    }

    fun guessLetter(input: String) {
        val state = _uiState.value
        if (state.roundOutcome != null) return
        val letter = input.trim().uppercase().firstOrNull() ?: return
        if (!letter.isLetter()) return
        if (letter in state.guessedLetters) {
            _uiState.update { it.copy(inputError = true) }
            return
        }
        applyLetter(letter, isHint = false)
    }

    //  revela una letra a cambio de un intento. La UI solo muestra el botón si Ajustes lo permite. */

    fun useHint() {
        val s = _uiState.value
        if (s.roundOutcome != null || s.attemptsLeft <= 1) return
        val letter = s.currentWord.filter { it !in s.guessedLetters }.randomOrNull() ?: return
        applyLetter(letter, isHint = true)
    }

    fun nextWord() {
        val s = _uiState.value
        if (s.roundOutcome == null) return
        if (s.wordNumber >= s.totalWords) {
            _uiState.update { it.copy(isGameOver = true) }
        } else {
            loadNewWord()
        }
    }

    fun resetGame() {
        usedWords.clear()
        _uiState.value = GameUiState()
    }


    private fun applyLetter(letter: Char, isHint: Boolean) {
        _uiState.update { s ->
            val guessed = s.guessedLetters + letter
            val mistakes = if (letter !in s.currentWord || isHint) s.mistakes + 1 else s.mistakes
            val won = s.currentWord.all { it in guessed }
            val lost = !won && mistakes >= s.maxAttempts
            val finished = won || lost
            val outcome = when {
                won -> RoundOutcome.WON
                lost -> RoundOutcome.LOST
                else -> null
            }
            s.copy(
                guessedLetters = guessed,
                mistakes = mistakes,
                maskedWord = mask(s.currentWord, guessed, revealAll = lost),
                inputError = false,
                roundOutcome = outcome,
                score = if (won) s.score + SCORE_INCREASE + BONUS_PER_ATTEMPT * (s.maxAttempts - mistakes) else s.score,
                playedWords = if (finished) s.playedWords + PlayedWord(s.currentWord, won) else s.playedWords
            )
        }
    }

    private fun loadNewWord() {
        val pool = wordsOf(_uiState.value.category)
        val word = (pool - usedWords).ifEmpty { pool }.random()
        usedWords.add(word)
        _uiState.update {
            it.copy(
                currentWord = word,
                maskedWord = mask(word, emptyList()),
                guessedLetters = emptyList(),
                mistakes = 0,
                roundOutcome = null,
                inputError = false,
                wordNumber = it.wordNumber + 1
            )
        }
    }

    private fun wordsOf(category: Category): Set<String> = when (category) {
        Category.ANIMALES -> animalWords
        Category.INFORMATICA -> computerWords
        Category.DEPORTES -> sportWords
    }

    private fun mask(word: String, guessed: List<Char>, revealAll: Boolean = false): String =
        word.map { if (revealAll || it in guessed) it else '_' }.joinToString(" ")
}