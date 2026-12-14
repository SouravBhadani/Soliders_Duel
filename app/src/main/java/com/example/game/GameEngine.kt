package com.example.game

import kotlin.math.max
import kotlin.math.min
import kotlin.random.Random

data class Edge(val to: Int, val dr: Int, val dc: Int)

data class Move(val from: Int, val to: Int, val captured: Int = -1)

data class GameResult(val winner: Int) // 0, 1, or -1 for draw

data class GameState(
  val size: Int,
  val board: IntArray, // -1 = empty, 0 = player 0, 1 = player 1
  val turn: Int = 0,
  val captures: Int = 0,
  val moves: Int = 0,
  val cont: Int = -1,
) {
  val maxMoves: Int
    get() = if (size == 5) 180 else 400

  fun stateKey(): String =
    buildString(board.size + 4) {
      for (cell in board) append(if (cell < 0) '_' else ('0' + cell))
      append('|').append(turn).append('|').append(cont)
    }

  override fun equals(other: Any?): Boolean {
    if (this === other) return true
    if (other !is GameState) return false
    return size == other.size &&
      turn == other.turn &&
      captures == other.captures &&
      moves == other.moves &&
      cont == other.cont &&
      board.contentEquals(other.board)
  }

  override fun hashCode(): Int {
    var result = size
    result = 31 * result + board.contentHashCode()
    result = 31 * result + turn
    result = 31 * result + captures
    result = 31 * result + moves
    result = 31 * result + cont
    return result
  }
}

class BoardGraph(val size: Int) {
  val totalPoints: Int = size * size
  val initialBoard: IntArray
  val adjacency: Array<List<Edge>>

  init {
    val init = IntArray(totalPoints) { -1 }
    if (size == 5) {
      for (i in 0 until 12) init[i] = 0
      for (i in 13 until 25) init[i] = 1
    } else {
      for (i in 0 until 4 * size) {
        init[i] = 0
        init[totalPoints - 1 - i] = 1
      }
    }
    initialBoard = init

    val dirs =
      arrayOf(
        0 to 1,
        1 to 0,
        0 to -1,
        -1 to 0,
        1 to 1,
        1 to -1,
        -1 to 1,
        -1 to -1,
      )
    val boardSize = size
    adjacency =
      Array(totalPoints) { i ->
        val r = i / boardSize
        val c = i % boardSize
        buildList {
          for ((dr, dc) in dirs) {
            if (dr != 0 && dc != 0 && (r + c) % 2 != 0) continue
            val nr = r + dr
            val nc = c + dc
            if (nr in 0 until boardSize && nc in 0 until boardSize) {
              this.add(Edge(nr * boardSize + nc, dr, dc))
            }
          }
        }
      }
  }

  fun neighbor(from: Int, dr: Int, dc: Int): Int {
    val edge = adjacency[from].firstOrNull { it.dr == dr && it.dc == dc }
    return edge?.to ?: -1
  }
}

object GameEngine {
  private val graphs = mapOf(5 to BoardGraph(5), 9 to BoardGraph(9))

  fun graph(size: Int): BoardGraph = graphs[size] ?: BoardGraph(size)

  fun newState(size: Int): GameState {
    val g = graph(size)
    return GameState(size = size, board = g.initialBoard.copyOf(), turn = 0, captures = 0, moves = 0, cont = -1)
  }

  fun generateMoves(state: GameState, player: Int = state.turn): List<Move> {
    val g = graph(state.size)
    val b = state.board
    val forced = if (player == state.turn && state.cont >= 0) state.cont else -1
    val result = ArrayList<Move>(16)

    for (i in 0 until g.totalPoints) {
      if (b[i] != player || (forced >= 0 && i != forced)) continue
      for (edge in g.adjacency[i]) {
        val target = b[edge.to]
        if (target == -1) {
          if (forced < 0) {
            result.add(Move(from = i, to = edge.to, captured = -1))
          }
        } else if (target == 1 - player) {
          val landing = g.neighbor(edge.to, edge.dr, edge.dc)
          if (landing >= 0 && b[landing] == -1) {
            result.add(Move(from = i, to = landing, captured = edge.to))
          }
        }
      }
    }
    return result
  }

  fun applyMove(state: GameState, move: Move): GameState {
    val nextBoard = state.board.copyOf()
    nextBoard[move.to] = nextBoard[move.from]
    nextBoard[move.from] = -1
    if (move.captured >= 0) {
      nextBoard[move.captured] = -1
    }
    val next =
      GameState(
        size = state.size,
        board = nextBoard,
        turn = 1 - state.turn,
        captures = state.captures + if (move.captured >= 0) 1 else 0,
        moves = state.moves + 1,
        cont = -1,
      )
    if (move.captured >= 0) {
      val chainCandidate = next.copy(turn = state.turn, cont = move.to)
      if (generateMoves(chainCandidate).isNotEmpty()) {
        return chainCandidate
      }
    }
    return next
  }

  fun checkResult(state: GameState): GameResult? {
    var count0 = 0
    var count1 = 0
    for (cell in state.board) {
      if (cell == 0) count0++ else if (cell == 1) count1++
    }
    if (count1 == 0) return GameResult(0)
    if (count0 == 0) return GameResult(1)
    if (generateMoves(state).isEmpty()) return GameResult(1 - state.turn)
    if (state.moves >= state.maxMoves) return GameResult(-1)
    return null
  }
}

object MinimaxAi {
  private fun evaluate(state: GameState): Int {
    var diff = 0
    for (cell in state.board) {
      if (cell == 0) diff++ else if (cell == 1) diff--
    }
    return 100 * diff +
      3 * GameEngine.generateMoves(state, 0).size -
      3 * GameEngine.generateMoves(state, 1).size
  }

  private fun minimax(state: GameState, depth: Int, alphaInit: Int, betaInit: Int): Int {
    val res = GameEngine.checkResult(state)
    if (res != null) {
      return when (res.winner) {
        0 -> 10_000 + depth
        1 -> -10_000 - depth
        else -> 0
      }
    }
    if (depth == 0) return evaluate(state)

    val moves =
      GameEngine.generateMoves(state).sortedByDescending { if (it.captured >= 0) 1 else 0 }
    var alpha = alphaInit
    var beta = betaInit

    if (state.turn == 0) {
      var best = Int.MIN_VALUE
      for (m in moves) {
        best = max(best, minimax(GameEngine.applyMove(state, m), depth - 1, alpha, beta))
        alpha = max(alpha, best)
        if (alpha >= beta) break
      }
      return best
    } else {
      var best = Int.MAX_VALUE
      for (m in moves) {
        best = min(best, minimax(GameEngine.applyMove(state, m), depth - 1, alpha, beta))
        beta = min(beta, best)
        if (alpha >= beta) break
      }
      return best
    }
  }

  fun pickMove(
    state: GameState,
    difficulty: Difficulty,
    history: List<GameState> = emptyList(),
    random: Random = Random.Default,
  ): Move? {
    val moves = GameEngine.generateMoves(state)
    if (moves.isEmpty()) return null

    val seen = HashMap<String, Int>(history.size + 1)
    for (h in history) {
      val k = h.stateKey()
      seen[k] = (seen[k] ?: 0) + 1
    }
    fun repeatPenalty(m: Move): Int {
      val nextKey = GameEngine.applyMove(state, m).stateKey()
      return min(3, seen[nextKey] ?: 0)
    }

    if (difficulty == Difficulty.EASY) {
      val captures = moves.filter { it.captured >= 0 }
      if (captures.isNotEmpty() && random.nextDouble() < 0.7) {
        return captures[random.nextInt(captures.size)]
      }
      val fresh = moves.filter { repeatPenalty(it) == 0 }
      val pool = fresh.ifEmpty { moves }
      return pool[random.nextInt(pool.size)]
    }

    val depth =
      when (difficulty) {
        Difficulty.MEDIUM -> 2
        Difficulty.HIGH -> if (state.size > 5) 3 else 5
        Difficulty.EASY -> 1
      }
    val noiseScale = if (difficulty == Difficulty.MEDIUM) 3.0 else 0.01

    var bestMove: Move? = null
    var bestScore = Double.NEGATIVE_INFINITY

    for (m in moves) {
      var score =
        minimax(
          GameEngine.applyMove(state, m),
          depth - 1,
          Int.MIN_VALUE / 2,
          Int.MAX_VALUE / 2,
        ).toDouble() + random.nextDouble() * noiseScale
      if (state.turn == 1) score = -score
      score -= 25.0 * repeatPenalty(m)
      if (bestMove == null || score > bestScore) {
        bestMove = m
        bestScore = score
      }
    }
    return bestMove
  }
}

data class SelfTestResult(val name: String, val passed: Boolean)

object SelfTestRunner {
  fun runAll(): List<SelfTestResult> {
    val results = mutableListOf<SelfTestResult>()
    fun test(name: String, block: () -> Boolean) {
      val ok = runCatching(block).getOrDefault(false)
      results.add(SelfTestResult(name, ok))
    }

    fun empty5() = IntArray(25) { -1 }
    fun state5(board: IntArray, turn: Int = 0) = GameState(5, board, turn = turn)
    val g5 = GameEngine.graph(5)
    val s5Init = GameEngine.newState(5)

    test("initial: 25 points, 12 Sher, 12 Bakri, centre empty") {
      s5Init.board.size == 25 &&
        s5Init.board.count { it == 0 } == 12 &&
        s5Init.board.count { it == 1 } == 12 &&
        s5Init.board[12] == -1
    }
    test("adjacency: corner 3, edge 3, centre 8") {
      g5.adjacency[0].size == 3 && g5.adjacency[1].size == 3 && g5.adjacency[12].size == 8
    }
    test("opening: Player 1 has 4 moves, all into centre") {
      val m = GameEngine.generateMoves(s5Init)
      m.size == 4 && m.all { it.to == 12 }
    }
    test("Player 2 cannot move onto occupied/disconnected points") {
      val b = empty5().apply {
        this[0] = 1
        this[1] = 1
      }
      GameEngine.generateMoves(state5(b, 1)).filter { it.from == 0 }.all { it.to != 1 && it.to != 2 }
    }
    test("odd points have no diagonal moves") {
      val b = empty5().apply { this[1] = 0 }
      GameEngine.generateMoves(state5(b)).map { it.to }.sorted() == listOf(0, 2, 6)
    }
    test("captures straight, landing empty") {
      val b = empty5().apply {
        this[0] = 0
        this[1] = 1
      }
      GameEngine.generateMoves(state5(b)).any { it.from == 0 && it.to == 2 && it.captured == 1 }
    }
    test("diagonal capture along a drawn diagonal") {
      val b = empty5().apply {
        this[0] = 0
        this[6] = 1
      }
      GameEngine.generateMoves(state5(b)).any { it.to == 12 && it.captured == 6 }
    }
    test("no capture onto occupied landing or over two pieces") {
      val b = empty5().apply {
        this[0] = 0
        this[1] = 1
        this[2] = 1
      }
      GameEngine.generateMoves(state5(b)).none { it.captured >= 0 }
    }
    test("both sides can capture") {
      val b = empty5().apply {
        this[0] = 1
        this[1] = 0
      }
      GameEngine.generateMoves(state5(b, 1)).any { it.from == 0 && it.to == 2 && it.captured == 1 }
    }
    test("apply removes captured piece, no mutation") {
      val b = empty5().apply {
        this[0] = 0
        this[1] = 1
      }
      val st = state5(b)
      val next = GameEngine.applyMove(st, Move(0, 2, 1))
      next.board[1] == -1 && next.board[2] == 0 && next.captures == 1 && st.board[1] == 1 && next.turn == 1
    }
    test("multi-jump: same goti keeps the turn, then it passes") {
      val b = empty5().apply {
        this[0] = 0
        this[1] = 1
        this[3] = 1
        this[24] = 1
      }
      val st = GameEngine.applyMove(state5(b), Move(0, 2, 1))
      val chain = GameEngine.generateMoves(st)
      if (!(st.turn == 0 && st.cont == 2 && chain.size == 1 && chain[0].to == 4 && chain[0].captured == 3)) {
        false
      } else {
        val done = GameEngine.applyMove(st, chain[0])
        done.turn == 1 && done.cont == -1 && done.captures == 2
      }
    }
    test("no goti left = loss") {
      val b = empty5().apply { this[0] = 0 }
      GameEngine.checkResult(state5(b, 1))?.winner == 0
    }
    test("no legal moves = loss") {
      val b = empty5().apply {
        this[0] = 0
        listOf(1, 5, 6, 2, 10, 12).forEach { this[it] = 1 }
      }
      GameEngine.checkResult(state5(b))?.winner == 1
    }
    test("move limit = draw") {
      val st = GameEngine.newState(5).copy(moves = 180)
      GameEngine.checkResult(st)?.winner == -1
    }

    for (lvl in Difficulty.entries) {
      for (side in 0..1) {
        test("AI ${lvl.id} plays legal moves as ${if (side == 0) "Player 1" else "Player 2"}") {
          var st = GameEngine.newState(5)
          var played = 0
          for (step in 0 until 10) {
            if (GameEngine.checkResult(st) != null) break
            val ms = GameEngine.generateMoves(st)
            val m = if (st.turn == side) MinimaxAi.pickMove(st, lvl) else ms.random()
            if (m == null || m !in ms) return@test false
            st = GameEngine.applyMove(st, m)
            played++
          }
          played > 0
        }
      }
    }

    val g9 = GameEngine.graph(9)
    val s9Init = GameEngine.newState(9)
    test("9x9: 81 points, 36 goti each, centre empty") {
      s9Init.board.size == 81 &&
        s9Init.board.count { it == 0 } == 36 &&
        s9Init.board.count { it == 1 } == 36 &&
        s9Init.board[40] == -1 &&
        g9.adjacency[40].size == 8 &&
        g9.adjacency[0].size == 3
    }
    test("9x9: opening moves exist, no captures") {
      val ms = GameEngine.generateMoves(s9Init)
      ms.isNotEmpty() && ms.all { it.captured < 0 }
    }
    test("9x9: capture and chain work") {
      val b = IntArray(81) { -1 }.apply {
        this[0] = 0
        this[1] = 1
        this[3] = 1
        this[80] = 1
      }
      val st = GameEngine.applyMove(GameState(9, b), Move(0, 2, 1))
      st.turn == 0 && st.cont == 2 && GameEngine.generateMoves(st).firstOrNull()?.to == 4
    }
    for (lvl in Difficulty.entries) {
      test("9x9: AI ${lvl.id} plays legal moves") {
        var st = GameEngine.newState(9)
        var played = 0
        for (step in 0 until 8) {
          if (GameEngine.checkResult(st) != null) break
          val ms = GameEngine.generateMoves(st)
          val m = if (st.turn == 1) MinimaxAi.pickMove(st, lvl) else ms.random()
          if (m == null || m !in ms) return@test false
          st = GameEngine.applyMove(st, m)
          played++
        }
        played > 0
      }
    }
    return results
  }
}
