package com.example.game

import android.content.Context
import kotlin.math.max
import kotlin.math.roundToInt
import org.json.JSONObject

data class DifficultyRecord(
  val wins: Int = 0,
  val losses: Int = 0,
  val draws: Int = 0,
) {
  val decided: Int
    get() = wins + losses

  val winRatePercent: Int
    get() = if (decided > 0) ((wins * 100f) / decided).roundToInt() else 0
}

data class GameStats(
  val totalGames: Int = 0,
  val totalDurationSeconds: Int = 0,
  val p1Wins: Int = 0,
  val p2Wins: Int = 0,
  val draws: Int = 0,
  val bestWinMoves: Int? = null,
  val currentStreak: Int = 0,
  val bestStreak: Int = 0,
  val easyStats: DifficultyRecord = DifficultyRecord(),
  val mediumStats: DifficultyRecord = DifficultyRecord(),
  val highStats: DifficultyRecord = DifficultyRecord(),
) {
  val avgDurationSeconds: Int
    get() = if (totalGames > 0) (totalDurationSeconds.toFloat() / totalGames).roundToInt() else 0

  val overallDecided: Int
    get() = p1Wins + p2Wins

  val overallWinRatePercent: Int
    get() = if (overallDecided > 0) ((p1Wins * 100f) / overallDecided).roundToInt() else 0

  fun statsFor(difficulty: Difficulty): DifficultyRecord =
    when (difficulty) {
      Difficulty.EASY -> easyStats
      Difficulty.MEDIUM -> mediumStats
      Difficulty.HIGH -> highStats
    }
}

object StatsTracker {
  fun recordMatch(
    current: GameStats,
    mode: GameMode,
    humanSide: Int,
    difficulty: Difficulty,
    winner: Int,
    moves: Int,
    durationSeconds: Int,
  ): GameStats {
    val isDraw = winner < 0
    val p1Won = !isDraw && (if (mode == GameMode.AI) winner == humanSide else winner == 0)

    val nextTotalGames = current.totalGames + 1
    val nextTotalDuration = current.totalDurationSeconds + max(0, durationSeconds)

    var nextP1Wins = current.p1Wins
    var nextP2Wins = current.p2Wins
    var nextDraws = current.draws
    var nextCurrentStreak = current.currentStreak
    var nextBestStreak = current.bestStreak
    var nextBestWinMoves = current.bestWinMoves

    when {
      isDraw -> {
        nextDraws += 1
        nextCurrentStreak = 0
      }
      p1Won -> {
        nextP1Wins += 1
        nextCurrentStreak += 1
        if (nextCurrentStreak > nextBestStreak) {
          nextBestStreak = nextCurrentStreak
        }
        if (moves > 0 && (nextBestWinMoves == null || moves < nextBestWinMoves)) {
          nextBestWinMoves = moves
        }
      }
      else -> {
        nextP2Wins += 1
        nextCurrentStreak = 0
      }
    }

    fun updateDiff(rec: DifficultyRecord): DifficultyRecord =
      when {
        isDraw -> rec.copy(draws = rec.draws + 1)
        p1Won -> rec.copy(wins = rec.wins + 1)
        else -> rec.copy(losses = rec.losses + 1)
      }

    val nextEasy = if (mode == GameMode.AI && difficulty == Difficulty.EASY) updateDiff(current.easyStats) else current.easyStats
    val nextMedium = if (mode == GameMode.AI && difficulty == Difficulty.MEDIUM) updateDiff(current.mediumStats) else current.mediumStats
    val nextHigh = if (mode == GameMode.AI && difficulty == Difficulty.HIGH) updateDiff(current.highStats) else current.highStats

    return GameStats(
      totalGames = nextTotalGames,
      totalDurationSeconds = nextTotalDuration,
      p1Wins = nextP1Wins,
      p2Wins = nextP2Wins,
      draws = nextDraws,
      bestWinMoves = nextBestWinMoves,
      currentStreak = nextCurrentStreak,
      bestStreak = nextBestStreak,
      easyStats = nextEasy,
      mediumStats = nextMedium,
      highStats = nextHigh,
    )
  }

  fun formatDurationMmSs(totalSeconds: Int): String {
    val safe = max(0, totalSeconds)
    val mm = (safe / 60).toString().padStart(2, '0')
    val ss = (safe % 60).toString().padStart(2, '0')
    return "$mm:$ss"
  }
}

class StatsRepository(context: Context) {
  private val prefs = context.getSharedPreferences("soldiers_duel_stats", Context.MODE_PRIVATE)

  fun load(): GameStats {
    val raw = prefs.getString(KEY, null) ?: return GameStats()
    return try {
      val json = JSONObject(raw)
      val aiObj = json.optJSONObject("aiByDiff")
      fun parseDiff(key: String): DifficultyRecord {
        val d = aiObj?.optJSONObject(key) ?: return DifficultyRecord()
        return DifficultyRecord(
          wins = max(0, d.optInt("wins", 0)),
          losses = max(0, d.optInt("losses", 0)),
          draws = max(0, d.optInt("draws", 0)),
        )
      }
      val bestMovesRaw = if (json.isNull("bestWinMoves")) -1 else json.optInt("bestWinMoves", -1)
      GameStats(
        totalGames = max(0, json.optInt("totalGames", 0)),
        totalDurationSeconds = max(0, json.optInt("totalDurationSeconds", 0)),
        p1Wins = max(0, json.optInt("p1Wins", 0)),
        p2Wins = max(0, json.optInt("p2Wins", 0)),
        draws = max(0, json.optInt("draws", 0)),
        bestWinMoves = if (bestMovesRaw > 0) bestMovesRaw else null,
        currentStreak = max(0, json.optInt("currentStreak", 0)),
        bestStreak = max(0, json.optInt("bestStreak", 0)),
        easyStats = parseDiff("easy"),
        mediumStats = parseDiff("medium"),
        highStats = parseDiff("high"),
      )
    } catch (_: Exception) {
      GameStats()
    }
  }

  fun save(stats: GameStats) {
    fun encodeDiff(rec: DifficultyRecord): JSONObject =
      JSONObject().apply {
        put("wins", rec.wins)
        put("losses", rec.losses)
        put("draws", rec.draws)
      }

    val json =
      JSONObject().apply {
        put("totalGames", stats.totalGames)
        put("totalDurationSeconds", stats.totalDurationSeconds)
        put("p1Wins", stats.p1Wins)
        put("p2Wins", stats.p2Wins)
        put("draws", stats.draws)
        put("bestWinMoves", stats.bestWinMoves ?: JSONObject.NULL)
        put("currentStreak", stats.currentStreak)
        put("bestStreak", stats.bestStreak)
        put(
          "aiByDiff",
          JSONObject().apply {
            put("easy", encodeDiff(stats.easyStats))
            put("medium", encodeDiff(stats.mediumStats))
            put("high", encodeDiff(stats.highStats))
          },
        )
      }
    prefs.edit().putString(KEY, json.toString()).apply()
  }

  fun recordMatch(
    mode: GameMode,
    humanSide: Int,
    difficulty: Difficulty,
    winner: Int,
    moves: Int,
    durationSeconds: Int,
  ): GameStats {
    val updated =
      StatsTracker.recordMatch(
        current = load(),
        mode = mode,
        humanSide = humanSide,
        difficulty = difficulty,
        winner = winner,
        moves = moves,
        durationSeconds = durationSeconds,
      )
    save(updated)
    return updated
  }

  fun reset(): GameStats {
    val fresh = GameStats()
    save(fresh)
    return fresh
  }

  companion object {
    private const val KEY = "soldiersduel.stats.v1"
  }
}
