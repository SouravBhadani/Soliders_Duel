package com.example

import androidx.compose.ui.graphics.Color
import com.example.game.BoardTheme
import com.example.game.Difficulty
import com.example.game.GameMode
import com.example.game.GameSettings
import com.example.game.GameStats
import com.example.game.GotiColor
import com.example.game.SelfTestRunner
import com.example.game.StatsTracker
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class GameEngineTest {
  @Test
  fun allSelfTestsPass() {
    val results = SelfTestRunner.runAll()
    assertTrue("Expected self-tests to run", results.isNotEmpty())
    val failed = results.filterNot { it.passed }.map { it.name }
    assertTrue("Failed self-tests: $failed", failed.isEmpty())
  }

  @Test
  fun defaultBoardAndGotiColorsMatchSilkAndSky() {
    val defaults = GameSettings()
    assertEquals(BoardTheme.SILK_SKY, defaults.theme)
    assertEquals(Color(0xFFFFFFFF), defaults.theme.boardCenter)
    assertEquals(Color(0xFFFDE2F0), defaults.theme.boardEdge)
    assertEquals(Color(0xFF2F6FD8), defaults.theme.line)
    assertEquals(GotiColor.PINK, defaults.color0)
    assertEquals(GotiColor.SKY_BLUE, defaults.color1)
  }

  @Test
  fun statsTrackerCalculatesWinLossRatiosAndStreaks() {
    var st = GameStats()
    st = StatsTracker.recordMatch(st, GameMode.AI, 0, Difficulty.HIGH, winner = 0, moves = 32, durationSeconds = 90)
    assertEquals(1, st.totalGames)
    assertEquals(1, st.p1Wins)
    assertEquals(1, st.currentStreak)
    assertEquals(1, st.bestStreak)
    assertEquals(32, st.bestWinMoves)
    assertEquals(100, st.highStats.winRatePercent)

    st = StatsTracker.recordMatch(st, GameMode.AI, 0, Difficulty.HIGH, winner = 0, moves = 24, durationSeconds = 60)
    assertEquals(2, st.currentStreak)
    assertEquals(2, st.bestStreak)
    assertEquals(24, st.bestWinMoves)

    st = StatsTracker.recordMatch(st, GameMode.AI, 0, Difficulty.HIGH, winner = 1, moves = 40, durationSeconds = 120)
    assertEquals(3, st.totalGames)
    assertEquals(2, st.p1Wins)
    assertEquals(1, st.p2Wins)
    assertEquals(0, st.currentStreak)
    assertEquals(2, st.bestStreak)
    assertEquals(2, st.highStats.wins)
    assertEquals(1, st.highStats.losses)
    assertEquals(67, st.highStats.winRatePercent)

    st = StatsTracker.recordMatch(st, GameMode.PVP, 0, Difficulty.MEDIUM, winner = -1, moves = 180, durationSeconds = 300)
    assertEquals(4, st.totalGames)
    assertEquals(1, st.draws)
    assertEquals(0, st.currentStreak)
  }
}
