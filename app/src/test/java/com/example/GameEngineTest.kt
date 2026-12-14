package com.example

import com.example.game.SelfTestRunner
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
}
