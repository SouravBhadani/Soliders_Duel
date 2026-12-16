package com.example.game

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

enum class AppDestination {
  MENU,
  PROFILE,
  GAME,
  HOW_TO_PLAY,
  STATS,
}

data class MatchState(
  val game: GameState,
  val selected: Int? = null,
  val destinations: List<Int> = emptyList(),
  val history: List<GameState> = emptyList(),
  val result: GameResult? = null,
  val statsRecorded: Boolean = false,
  val paused: Boolean = false,
  val elapsedSeconds: Int = 0,
  val moveTrail: List<Move> = emptyList(),
  val trailPlayer: Int = -1,
  val lastMoveFrom: Int = -1,
  val lastMoveTo: Int = -1,
  val capturedIndex: Int = -1,
  val capturedPlayer: Int = -1,
  val isAiThinking: Boolean = false,
  val moveSeq: Int = 0,
) {
  val isOver: Boolean
    get() = result != null

  val canUndo: Boolean
    get() = history.isNotEmpty()
}

data class SoldiersUiState(
  val destination: AppDestination = AppDestination.MENU,
  val settings: GameSettings = GameSettings(),
  val stats: GameStats = GameStats(),
  val match: MatchState? = null,
  val testResults: List<SelfTestResult>? = null,
  val isRunningTests: Boolean = false,
)

class GameViewModel(application: Application) : AndroidViewModel(application) {
  private val repo = SettingsRepository(application.applicationContext)
  private val statsRepo = StatsRepository(application.applicationContext)
  private val sound = SoundEffects()

  private val _uiState =
    MutableStateFlow(SoldiersUiState(settings = repo.load(), stats = statsRepo.load()))
  val uiState: StateFlow<SoldiersUiState> = _uiState.asStateFlow()

  private val _toast = MutableSharedFlow<String>(extraBufferCapacity = 4)
  val toast: SharedFlow<String> = _toast.asSharedFlow()

  private var timerJob: Job? = null
  private var aiJob: Job? = null

  fun updateSettings(transform: (GameSettings) -> GameSettings) {
    val current = _uiState.value.settings
    val updated = transform(current)
    if (updated.color0Index == updated.color1Index) {
      _toast.tryEmit("Both players need different colours")
      return
    }
    repo.save(updated)
    _uiState.update { it.copy(settings = updated) }
  }

  fun startGame() {
    sound.play(SoundCue.CLICK, _uiState.value.settings.soundEnabled)
    cancelJobs()
    val size = _uiState.value.settings.size
    val initial = MatchState(game = GameEngine.newState(size))
    _uiState.update { it.copy(destination = AppDestination.GAME, match = initial) }
    startTimer()
    scheduleAiIfNeeded()
  }

  fun restartGame() {
    startGame()
  }

  fun leaveGame() {
    sound.play(SoundCue.CLICK, _uiState.value.settings.soundEnabled)
    cancelJobs()
    _uiState.update { it.copy(destination = AppDestination.MENU, match = null) }
  }

  fun openProfile() {
    sound.play(SoundCue.CLICK, _uiState.value.settings.soundEnabled)
    _uiState.update { it.copy(destination = AppDestination.PROFILE) }
  }

  fun closeProfile() {
    sound.play(SoundCue.CLICK, _uiState.value.settings.soundEnabled)
    _uiState.update { it.copy(destination = AppDestination.MENU) }
  }

  fun openHowToPlay() {
    sound.play(SoundCue.CLICK, _uiState.value.settings.soundEnabled)
    _uiState.update { it.copy(destination = AppDestination.HOW_TO_PLAY) }
  }

  fun closeHowToPlay() {
    sound.play(SoundCue.CLICK, _uiState.value.settings.soundEnabled)
    _uiState.update { it.copy(destination = AppDestination.MENU) }
  }

  fun openStats() {
    sound.play(SoundCue.CLICK, _uiState.value.settings.soundEnabled)
    _uiState.update { it.copy(destination = AppDestination.STATS, stats = statsRepo.load()) }
  }

  fun closeStats() {
    sound.play(SoundCue.CLICK, _uiState.value.settings.soundEnabled)
    _uiState.update { it.copy(destination = AppDestination.MENU) }
  }

  fun resetStats() {
    sound.play(SoundCue.CLICK, _uiState.value.settings.soundEnabled)
    val fresh = statsRepo.reset()
    _uiState.update { it.copy(stats = fresh) }
    _toast.tryEmit("Statistics reset")
  }

  fun togglePause() {
    val m = _uiState.value.match ?: return
    if (m.isOver) return
    sound.play(SoundCue.CLICK, _uiState.value.settings.soundEnabled)
    val nextPaused = !m.paused
    _uiState.update { it.copy(match = m.copy(paused = nextPaused)) }
    if (!nextPaused) scheduleAiIfNeeded()
  }

  fun toggleHints() {
    val updated = _uiState.value.settings.copy(hintsEnabled = !_uiState.value.settings.hintsEnabled)
    repo.save(updated)
    _uiState.update { it.copy(settings = updated) }
  }

  fun toggleSound() {
    val nextEnabled = !_uiState.value.settings.soundEnabled
    val updated = _uiState.value.settings.copy(soundEnabled = nextEnabled)
    repo.save(updated)
    _uiState.update { it.copy(settings = updated) }
    sound.play(SoundCue.CLICK, nextEnabled)
  }

  fun undo() {
    val state = _uiState.value
    val settings = state.settings
    val m = state.match ?: return
    if (!settings.undoEnabled || m.history.isEmpty()) return

    sound.play(SoundCue.CLICK, settings.soundEnabled)
    aiJob?.cancel()

    val stack = m.history.toMutableList()
    var restored = stack.removeAt(stack.lastIndex)
    while (settings.mode == GameMode.AI && restored.turn != settings.humanSide && stack.isNotEmpty()) {
      restored = stack.removeAt(stack.lastIndex)
    }

    val sel = if (restored.cont >= 0) restored.cont else null
    val dests = if (sel != null) GameEngine.generateMoves(restored).map { it.to } else emptyList()

    _uiState.update {
      it.copy(
        match =
          m.copy(
            game = restored,
            selected = sel,
            destinations = dests,
            history = stack,
            result = null,
            moveTrail = emptyList(),
            trailPlayer = -1,
            lastMoveFrom = -1,
            lastMoveTo = -1,
            capturedIndex = -1,
            capturedPlayer = -1,
            isAiThinking = false,
          )
      )
    }
    scheduleAiIfNeeded()
  }

  fun onPointTapped(index: Int) {
    val state = _uiState.value
    val settings = state.settings
    val m = state.match ?: return
    if (m.isOver || m.paused) return
    val isHumanTurn = settings.mode == GameMode.PVP || m.game.turn == settings.humanSide
    if (!isHumanTurn) return

    if (m.selected != null) {
      val move = GameEngine.generateMoves(m.game).firstOrNull { it.from == m.selected && it.to == index }
      if (move != null) {
        executeMove(move)
        return
      }
    }

    if (m.game.cont >= 0) {
      _toast.tryEmit("Keep jumping with the same goti")
      return
    }

    if (m.game.board[index] == m.game.turn) {
      val dests = GameEngine.generateMoves(m.game).filter { it.from == index }.map { it.to }
      sound.play(SoundCue.SELECT, settings.soundEnabled)
      _uiState.update { it.copy(match = m.copy(selected = index, destinations = dests)) }
    } else {
      if (m.selected != null) {
        _toast.tryEmit("Illegal move")
      }
      _uiState.update { it.copy(match = m.copy(selected = null, destinations = emptyList())) }
    }
  }

  fun runSelfTests() {
    if (_uiState.value.isRunningTests) return
    sound.play(SoundCue.CLICK, _uiState.value.settings.soundEnabled)
    _uiState.update { it.copy(isRunningTests = true) }
    viewModelScope.launch {
      val results = withContext(Dispatchers.Default) { SelfTestRunner.runAll() }
      _uiState.update { it.copy(testResults = results, isRunningTests = false) }
    }
  }

  private fun executeMove(move: Move) {
    val state = _uiState.value
    val settings = state.settings
    val m = state.match ?: return

    val mover = m.game.turn
    val nextTrail = if (m.trailPlayer == mover) m.moveTrail + move else listOf(move)
    val nextGame = GameEngine.applyMove(m.game, move)
    val nextHistory = m.history + m.game
    val nextSel = if (nextGame.cont >= 0) nextGame.cont else null
    val nextDests = if (nextSel != null) GameEngine.generateMoves(nextGame).map { it.to } else emptyList()
    val result = GameEngine.checkResult(nextGame)

    if (move.captured >= 0) {
      sound.play(SoundCue.CAPTURE, settings.soundEnabled)
    } else {
      sound.play(SoundCue.MOVE, settings.soundEnabled)
    }

    var nextStats = state.stats
    var nextStatsRecorded = m.statsRecorded
    if (result != null) {
      val humanWon =
        result.winner >= 0 && (settings.mode == GameMode.PVP || result.winner == settings.humanSide)
      sound.play(if (result.winner < 0 || humanWon) SoundCue.WIN else SoundCue.LOSE, settings.soundEnabled)
      if (!nextStatsRecorded) {
        nextStats =
          statsRepo.recordMatch(
            mode = settings.mode,
            humanSide = settings.humanSide,
            difficulty = settings.difficulty,
            winner = result.winner,
            moves = nextGame.moves,
            durationSeconds = m.elapsedSeconds,
          )
        nextStatsRecorded = true
      }
    }

    _uiState.update {
      it.copy(
        stats = nextStats,
        match =
          m.copy(
            game = nextGame,
            selected = nextSel,
            destinations = nextDests,
            history = nextHistory,
            result = result,
            statsRecorded = nextStatsRecorded,
            moveTrail = nextTrail,
            trailPlayer = mover,
            lastMoveFrom = move.from,
            lastMoveTo = move.to,
            capturedIndex = move.captured,
            capturedPlayer = if (move.captured >= 0) 1 - mover else -1,
            isAiThinking = false,
            moveSeq = m.moveSeq + 1,
          ),
      )
    }
    scheduleAiIfNeeded()
  }

  private fun scheduleAiIfNeeded() {
    val state = _uiState.value
    val settings = state.settings
    val m = state.match ?: return
    if (m.isOver || settings.mode != GameMode.AI || m.game.turn == settings.humanSide) return

    aiJob?.cancel()
    aiJob =
      viewModelScope.launch {
        _uiState.update { curr -> curr.copy(match = curr.match?.copy(isAiThinking = true)) }
        delay(650L)
        while (_uiState.value.match?.paused == true) {
          delay(250L)
        }
        val latest = _uiState.value.match ?: return@launch
        if (latest.isOver || latest.game.turn == _uiState.value.settings.humanSide) return@launch
        val move =
          withContext(Dispatchers.Default) {
            MinimaxAi.pickMove(latest.game, _uiState.value.settings.difficulty, latest.history)
          }
        if (move != null) {
          executeMove(move)
        } else {
          _uiState.update { curr -> curr.copy(match = curr.match?.copy(isAiThinking = false)) }
        }
      }
  }

  private fun startTimer() {
    timerJob?.cancel()
    timerJob =
      viewModelScope.launch {
        while (true) {
          delay(1000L)
          _uiState.update { state ->
            val m = state.match ?: return@update state
            if (m.paused || m.isOver) state
            else state.copy(match = m.copy(elapsedSeconds = m.elapsedSeconds + 1))
          }
        }
      }
  }

  private fun cancelJobs() {
    timerJob?.cancel()
    aiJob?.cancel()
  }

  override fun onCleared() {
    super.onCleared()
    cancelJobs()
  }
}
