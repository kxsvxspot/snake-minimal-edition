package com.snakeminimal.edition.ui.game

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.snakeminimal.edition.SnakeApplication
import com.snakeminimal.edition.domain.Cell
import com.snakeminimal.edition.domain.Economy
import com.snakeminimal.edition.domain.GameReport
import com.snakeminimal.edition.domain.Difficulty
import com.snakeminimal.edition.domain.Direction
import com.snakeminimal.edition.domain.GameState
import com.snakeminimal.edition.domain.GameStatus
import com.snakeminimal.edition.domain.SnakeEngine
import com.snakeminimal.edition.domain.UserDataRepository
import java.util.UUID
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class GameUiState(
    val game: GameState,
    val isNewRecord: Boolean = false,
    /** Posición anterior, para interpolar el movimiento. */
    val previousSnake: List<Cell> = game.snake,
    val previousFood: Cell? = game.food,
    /** Cambia en cada paso del motor. */
    val tick: Long = 0,
    val coinsEarned: Int = 0,
)

/** Dueño del bucle de juego. Sobrevive a rotaciones de pantalla. */
class GameViewModel(
    private val repository: UserDataRepository,
    private val engine: SnakeEngine = SnakeEngine(),
) : ViewModel() {

    // Empieza en pausa: el bucle solo corre tras llamar a start().
    private val _uiState = MutableStateFlow(GameUiState(engine.pause(engine.newGame())))
    val uiState: StateFlow<GameUiState> = _uiState.asStateFlow()

    /** Si se muestra la partida. Al morir el proceso vuelve a false (menú). */
    var isPlaying by mutableStateOf(false)
        private set

    private var loop: Job? = null
    private var bestAtStart = 0
    private var recorded = true
    private var gameId = ""

    fun start(bestScore: Int) {
        stopLoop()
        bestAtStart = bestScore
        recorded = false
        gameId = UUID.randomUUID().toString()
        isPlaying = true
        _uiState.value = GameUiState(engine.newGame())
        startLoop()
    }

    fun restart() {
        val best = maxOf(bestAtStart, _uiState.value.game.score)
        recordIfNeeded()
        start(best)
    }

    fun turn(direction: Direction) = update { engine.turn(it, direction) }

    fun pause() {
        stopLoop()
        update(engine::pause)
    }

    fun resume() {
        if (_uiState.value.game.status != GameStatus.PAUSED) return
        update(engine::resume)
        startLoop()
    }

    /** Abandona la partida y conserva la puntuación obtenida. */
    fun quit() {
        pause()
        recordIfNeeded()
        isPlaying = false
    }

    private fun startLoop() {
        stopLoop()
        loop = viewModelScope.launch {
            while (_uiState.value.game.status == GameStatus.RUNNING) {
                delay(Difficulty.tickMillis(_uiState.value.game.level))
                step()
            }
            if (_uiState.value.game.isFinished) recordIfNeeded()
        }
    }

    private fun stopLoop() {
        loop?.cancel()
        loop = null
    }

    private fun step() {
        val before = _uiState.value
        val after = engine.tick(before.game)
        _uiState.value = before.copy(
            game = after,
            previousSnake = before.game.snake,
            previousFood = before.game.food,
            tick = before.tick + 1,
        )
        // Las monedas se guardan al comer: no se pierden si se cierra la app.
        if (after.foodEaten > before.game.foodEaten && !after.isFinished) settle(ended = false)
    }

    private fun recordIfNeeded() {
        val game = _uiState.value.game
        if (recorded || (!game.isFinished && game.score == 0)) return
        recorded = true
        _uiState.value = _uiState.value.copy(isNewRecord = game.score > bestAtStart)
        settle(ended = true)
    }

    private fun settle(ended: Boolean) {
        val game = _uiState.value.game
        val report = GameReport(
            gameId = gameId,
            score = game.score,
            level = game.level,
            foodEaten = game.foodEaten,
            ended = ended,
            completed = ended && game.isFinished,
            won = game.status == GameStatus.WON,
        )
        _uiState.value = _uiState.value.copy(coinsEarned = Economy.rewardFor(report))
        viewModelScope.launch { repository.settleGame(report) }
    }

    private inline fun update(change: (GameState) -> GameState) {
        _uiState.value = _uiState.value.copy(game = change(_uiState.value.game))
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val app = this[APPLICATION_KEY] as SnakeApplication
                GameViewModel(app.userDataRepository)
            }
        }
    }
}
