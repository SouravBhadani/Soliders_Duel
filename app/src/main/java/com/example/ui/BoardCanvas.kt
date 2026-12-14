package com.example.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.example.game.BoardTheme
import com.example.game.GameEngine
import com.example.game.GotiColor
import com.example.game.MatchState
import com.example.game.Move
import kotlin.math.hypot
import kotlin.math.max

@Composable
fun PreviewBoardCanvas(
  theme: BoardTheme,
  color0: GotiColor,
  color1: GotiColor,
  modifier: Modifier = Modifier,
) {
  val initial = remember { GameEngine.newState(5).board }
  Canvas(
    modifier =
      modifier
        .aspectRatio(1f)
        .semantics { contentDescription = "Preview of 5 by 5 game board" }
  ) {
    drawBoardBase(size = 5, theme = theme)
    val layout = BoardLayout.fromCanvasSize(this.size, 5)
    for (i in initial.indices) {
      val v = initial[i]
      if (v >= 0) {
        val c = if (v == 0) color0 else color1
        drawGoti(
          center = layout.point(i),
          radius = layout.pieceRadius,
          gotiColor = c,
          selected = false,
          alpha = 1f,
        )
      }
    }
  }
}

@Composable
fun GameBoardCanvas(
  match: MatchState,
  theme: BoardTheme,
  color0: GotiColor,
  color1: GotiColor,
  animationsEnabled: Boolean,
  hintsEnabled: Boolean,
  onPointTap: (Int) -> Unit,
  modifier: Modifier = Modifier,
) {
  val boardSize = match.game.size
  val moveProgress = remember { Animatable(1f) }
  val burstProgress = remember { Animatable(1f) }

  LaunchedEffect(match.moveSeq, animationsEnabled) {
    if (animationsEnabled && match.lastMoveFrom >= 0 && match.lastMoveTo >= 0) {
      moveProgress.snapTo(0f)
      moveProgress.animateTo(
        targetValue = 1f,
        animationSpec = tween(durationMillis = 360, easing = FastOutSlowInEasing),
      )
    } else {
      moveProgress.snapTo(1f)
    }
  }

  LaunchedEffect(match.moveSeq, animationsEnabled) {
    if (animationsEnabled && match.capturedIndex >= 0) {
      burstProgress.snapTo(0f)
      burstProgress.animateTo(
        targetValue = 1f,
        animationSpec = tween(durationMillis = 550, easing = FastOutSlowInEasing),
      )
    } else {
      burstProgress.snapTo(1f)
    }
  }

  val pulseTransition = rememberInfiniteTransition(label = "hintPulse")
  val pulseAlpha by
    pulseTransition.animateFloat(
      initialValue = 1f,
      targetValue = 0.42f,
      animationSpec =
        infiniteRepeatable(
          animation = tween(durationMillis = 700),
          repeatMode = RepeatMode.Reverse,
        ),
      label = "pulseAlpha",
    )

  Canvas(
    modifier =
      modifier
        .fillMaxWidth()
        .aspectRatio(1f)
        .testTag("game_board_canvas")
        .semantics { contentDescription = "12 Soldiers Duel interactive game board" }
        .pointerInput(boardSize, match.isOver, match.paused) {
          detectTapGestures { offset ->
            val layout = BoardLayout.fromCanvasSize(Size(size.width.toFloat(), size.height.toFloat()), boardSize)
            val hitIndex = layout.findNearestPoint(offset)
            if (hitIndex >= 0) {
              onPointTap(hitIndex)
            }
          }
        }
  ) {
    val layout = BoardLayout.fromCanvasSize(this.size, boardSize)
    drawBoardBase(size = boardSize, theme = theme)

    if (hintsEnabled) {
      val destAlpha = if (animationsEnabled) pulseAlpha else 1f
      for (dest in match.destinations) {
        val p = layout.point(dest)
        drawCircle(
          color = Color(0xFF10B981).copy(alpha = 0.28f * destAlpha),
          radius = layout.destRadius * 1.45f,
          center = p,
        )
        drawCircle(
          color = Color(0xFF34D399).copy(alpha = destAlpha),
          radius = layout.destRadius,
          center = p,
        )
        drawCircle(
          color = Color(0xFFECFDF5).copy(alpha = 0.95f * destAlpha),
          radius = layout.destRadius * 0.45f,
          center = p,
        )
        drawCircle(
          color = Color(0xFF059669).copy(alpha = destAlpha),
          radius = layout.destRadius,
          style = Stroke(width = 2.4f * layout.scale),
          center = p,
        )
      }
    }

    if (animationsEnabled && match.capturedIndex >= 0 && burstProgress.value < 1f) {
      val cp = layout.point(match.capturedIndex)
      val ghostColor = if (match.capturedPlayer == 0) color0 else color1
      drawGoti(
        center = cp,
        radius = layout.pieceRadius,
        gotiColor = ghostColor,
        selected = false,
        alpha = (1f - burstProgress.value).coerceIn(0f, 1f),
      )
    }

    for (i in match.game.board.indices) {
      val occupant = match.game.board[i]
      if (occupant < 0) continue

      val center =
        if (
          animationsEnabled &&
            i == match.lastMoveTo &&
            match.lastMoveFrom >= 0 &&
            moveProgress.value < 1f
        ) {
          val fromPt = layout.point(match.lastMoveFrom)
          val toPt = layout.point(match.lastMoveTo)
          Offset(
            x = fromPt.x + (toPt.x - fromPt.x) * moveProgress.value,
            y = fromPt.y + (toPt.y - fromPt.y) * moveProgress.value,
          )
        } else {
          layout.point(i)
        }

      drawGoti(
        center = center,
        radius = layout.pieceRadius,
        gotiColor = if (occupant == 0) color0 else color1,
        selected = i == match.selected,
        alpha = 1f,
      )
    }

    if (match.moveTrail.isNotEmpty()) {
      drawMoveTrail(match.moveTrail, layout)
    }

    if (animationsEnabled && match.capturedIndex >= 0 && burstProgress.value < 1f) {
      val cp = layout.point(match.capturedIndex)
      val burstRadius = (10f + 38f * burstProgress.value) * layout.scale
      drawCircle(
        color = Color(0xFFFF3D2E).copy(alpha = (1f - burstProgress.value).coerceIn(0f, 1f)),
        radius = burstRadius,
        center = cp,
        style = Stroke(width = 5.5f * layout.scale),
      )
    }
  }
}

private data class BoardLayout(
  val totalPx: Float,
  val boardSize: Int,
  val margin: Float,
  val step: Float,
  val scale: Float,
  val pieceRadius: Float,
  val pointRadius: Float,
  val destRadius: Float,
) {
  fun point(index: Int): Offset {
    val r = index / boardSize
    val c = index % boardSize
    return Offset(margin + c * step, margin + r * step)
  }

  fun findNearestPoint(tap: Offset): Int {
    val maxDist = step * 0.48f
    var bestIdx = -1
    var bestDist = maxDist
    val total = boardSize * boardSize
    for (i in 0 until total) {
      val p = point(i)
      val d = hypot(tap.x - p.x, tap.y - p.y)
      if (d <= bestDist) {
        bestDist = d
        bestIdx = i
      }
    }
    return bestIdx
  }

  companion object {
    fun fromCanvasSize(canvasSize: Size, boardSize: Int): BoardLayout {
      val side = minOf(canvasSize.width, canvasSize.height)
      val unit = side / 440f
      val margin = 50f * unit
      val span = 340f * unit
      val step = span / (boardSize - 1)
      val k = (340f / (boardSize - 1)) / 85f * unit
      return BoardLayout(
        totalPx = side,
        boardSize = boardSize,
        margin = margin,
        step = step,
        scale = k,
        pieceRadius = 27f * k,
        pointRadius = 8.5f * k,
        destRadius = 15f * k,
      )
    }
  }
}

private fun DrawScope.drawBoardBase(size: Int, theme: BoardTheme) {
  val side = minOf(this.size.width, this.size.height)
  val u = side / 440f
  val layout = BoardLayout.fromCanvasSize(this.size, size)

  // Outer frame with subtle drop shadow & linear gradient
  drawRoundRect(
    color = Color.Black.copy(alpha = 0.20f),
    topLeft = Offset(7f * u, 9f * u),
    size = Size(428f * u, 428f * u),
    cornerRadius = CornerRadius(28f * u, 28f * u),
  )
  drawRoundRect(
    brush = Brush.linearGradient(listOf(theme.frameTop, theme.frameBottom)),
    topLeft = Offset(5f * u, 5f * u),
    size = Size(430f * u, 430f * u),
    cornerRadius = CornerRadius(28f * u, 28f * u),
  )

  // Inner playing board
  drawRoundRect(
    brush =
      Brush.radialGradient(
        colors = listOf(theme.boardCenter, theme.boardEdge),
        center = Offset(205f * u, 185f * u),
        radius = 300f * u,
      ),
    topLeft = Offset(25f * u, 25f * u),
    size = Size(390f * u, 390f * u),
    cornerRadius = CornerRadius(14f * u, 14f * u),
  )
  drawRoundRect(
    color = theme.line,
    topLeft = Offset(25f * u, 25f * u),
    size = Size(390f * u, 390f * u),
    cornerRadius = CornerRadius(14f * u, 14f * u),
    style = Stroke(width = 2.6f * u),
  )

  val graph = GameEngine.graph(size)
  for (i in 0 until graph.totalPoints) {
    val a = layout.point(i)
    for (edge in graph.adjacency[i]) {
      if (edge.to > i) {
        val b = layout.point(edge.to)
        drawLine(
          color = theme.line,
          start = a,
          end = b,
          strokeWidth = 3.2f * u,
          cap = StrokeCap.Round,
        )
      }
    }
  }

  for (i in 0 until graph.totalPoints) {
    val p = layout.point(i)
    drawCircle(
      color = theme.point,
      radius = layout.pointRadius,
      center = p,
    )
    drawCircle(
      color = theme.line,
      radius = layout.pointRadius,
      center = p,
      style = Stroke(width = 2f * layout.scale),
    )
  }
}

private fun DrawScope.drawGoti(
  center: Offset,
  radius: Float,
  gotiColor: GotiColor,
  selected: Boolean,
  alpha: Float,
) {
  // Drop shadow
  drawCircle(
    color = Color.Black.copy(alpha = 0.28f * alpha),
    radius = radius,
    center = Offset(center.x + radius * 0.08f, center.y + radius * 0.12f),
  )

  // Selected glow ring
  if (selected) {
    drawCircle(
      color = Color(0xFFD4A024).copy(alpha = 0.36f * alpha),
      radius = radius * 1.24f,
      center = center,
    )
  }

  // 3D radial body
  drawCircle(
    brush =
      Brush.radialGradient(
        colorStops =
          arrayOf(
            0.0f to gotiColor.highlight.copy(alpha = alpha),
            0.48f to gotiColor.main.copy(alpha = alpha),
            1.0f to gotiColor.shade.copy(alpha = alpha),
          ),
        center = Offset(center.x - radius * 0.28f, center.y - radius * 0.30f),
        radius = radius * 1.35f,
      ),
    radius = radius,
    center = center,
  )

  // Rim stroke
  drawCircle(
    color = if (selected) Color(0xFFE5B93B) else Color.Black.copy(alpha = 0.45f * alpha),
    radius = radius,
    center = center,
    style = Stroke(width = if (selected) radius * 0.18f else radius * 0.09f),
  )

  // Gloss specular dot
  drawOval(
    color = Color.White.copy(alpha = 0.32f * alpha),
    topLeft = Offset(center.x - radius * 0.46f, center.y - radius * 0.56f),
    size = Size(radius * 0.62f, radius * 0.34f),
  )
}

private fun DrawScope.drawMoveTrail(trail: List<Move>, layout: BoardLayout) {
  val u = layout.totalPx / 440f
  val kw = max(0.55f, layout.scale / u) * u
  val lightGreen = Color(0xFF34D399)
  val red = Color(0xFFFF2D2D)

  for (m in trail) {
    val a = layout.point(m.from)
    val b = layout.point(m.to)
    val dx = b.x - a.x
    val dy = b.y - a.y
    val len = hypot(dx, dy)
    if (len < 1f) continue
    val ux = dx / len
    val uy = dy / len
    val vx = -uy
    val vy = ux

    val tip = Offset(b.x - ux * 30f * layout.scale, b.y - uy * 30f * layout.scale)
    val base = Offset(tip.x - ux * 18f * layout.scale, tip.y - uy * 18f * layout.scale)
    val start = Offset(a.x + ux * 13f * layout.scale, a.y + uy * 13f * layout.scale)

    val arrowHead =
      Path().apply {
        moveTo(tip.x, tip.y)
        lineTo(base.x + vx * 12f * layout.scale, base.y + vy * 12f * layout.scale)
        lineTo(base.x - vx * 12f * layout.scale, base.y - vy * 12f * layout.scale)
        close()
      }

    // Dashed origin ring
    drawCircle(
      color = Color.Black,
      radius = 20f * layout.scale,
      center = a,
      style =
        Stroke(
          width = 7f * kw,
          pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f * kw, 5f * kw)),
        ),
    )
    drawCircle(
      color = lightGreen,
      radius = 20f * layout.scale,
      center = a,
      style =
        Stroke(
          width = 3.5f * kw,
          pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f * kw, 5f * kw)),
        ),
    )

    // Target ring
    drawCircle(
      color = Color.Black,
      radius = 33f * layout.scale,
      center = b,
      style = Stroke(width = 8f * kw),
    )
    drawCircle(
      color = lightGreen,
      radius = 33f * layout.scale,
      center = b,
      style = Stroke(width = 4.5f * kw),
    )

    // Arrow shaft & head
    drawLine(Color.Black, start, base, strokeWidth = 10f * kw, cap = StrokeCap.Round)
    drawPath(
      arrowHead,
      color = Color.Black,
      style = Stroke(width = 5f * kw, join = StrokeJoin.Round),
    )
    drawLine(lightGreen, start, base, strokeWidth = 5f * kw, cap = StrokeCap.Round)
    drawPath(arrowHead, color = lightGreen)

    // Capture X mark
    if (m.captured >= 0) {
      val c = layout.point(m.captured)
      val o = 15f * layout.scale
      val p1 = Offset(c.x - o, c.y - o)
      val p2 = Offset(c.x + o, c.y + o)
      val p3 = Offset(c.x + o, c.y - o)
      val p4 = Offset(c.x - o, c.y + o)
      drawLine(Color.Black, p1, p2, strokeWidth = 9.5f * kw, cap = StrokeCap.Round)
      drawLine(Color.Black, p3, p4, strokeWidth = 9.5f * kw, cap = StrokeCap.Round)
      drawLine(red, p1, p2, strokeWidth = 5f * kw, cap = StrokeCap.Round)
      drawLine(red, p3, p4, strokeWidth = 5f * kw, cap = StrokeCap.Round)
    }
  }
}
