package com.example.game

import android.content.Context
import androidx.compose.ui.graphics.Color
import org.json.JSONObject

enum class GameMode(val id: String, val label: String) {
  PVP("pvp", "2 Players"),
  AI("ai", "Play vs AI");

  companion object {
    fun fromId(id: String): GameMode = entries.firstOrNull { it.id == id } ?: AI
  }
}

enum class Difficulty(val id: String, val label: String) {
  EASY("easy", "Easy"),
  MEDIUM("medium", "Medium"),
  HIGH("high", "High (minimax)");

  companion object {
    fun fromId(id: String): Difficulty = entries.firstOrNull { it.id == id } ?: MEDIUM
  }
}

enum class GotiColor(
  val label: String,
  val shade: Color,
  val main: Color,
  val highlight: Color,
) {
  RED("Crimson", Color(0xFF5C1212), Color(0xFFA62626), Color(0xFFE07A7A)),
  BLUE("Cobalt", Color(0xFF162954), Color(0xFF294B8E), Color(0xFF7E9FE0)),
  GREEN("Jade", Color(0xFF123D28), Color(0xFF236B48), Color(0xFF72B592)),
  YELLOW("Ochre", Color(0xFF7D540E), Color(0xFFC48B23), Color(0xFFECC878)),
  ORANGE("Sienna", Color(0xFF7A320E), Color(0xFFC25923), Color(0xFFEB9E6E)),
  PURPLE("Plum", Color(0xFF3B1E57), Color(0xFF643A8C), Color(0xFFB48CD6)),
  BLACK("Onyx", Color(0xFF12100F), Color(0xFF292624), Color(0xFF6E6965)),
  WHITE("Ivory", Color(0xFFC7BFB0), Color(0xFFF3EDE2), Color(0xFFFFFFFF)),
  PINK("Pink", Color(0xFFB8336A), Color(0xFFF46AA3), Color(0xFFFFC2DF)),
  GOLDEN("Brass", Color(0xFF6E5212), Color(0xFFB58E2E), Color(0xFFEFE0A8)),
  SKY_BLUE("Sky Blue", Color(0xFF1A62AD), Color(0xFF3EA4F4), Color(0xFFA8E0FF));

  val isLight: Boolean
    get() =
      (0.3f * main.red + 0.59f * main.green + 0.11f * main.blue) > 0.55f
}

enum class BoardTheme(
  val id: String,
  val label: String,
  val frameTop: Color,
  val frameBottom: Color,
  val boardCenter: Color,
  val boardEdge: Color,
  val line: Color,
  val point: Color,
) {
  SILK_SKY(
    id = "silk_sky",
    label = "Silk & Sky",
    frameTop = Color(0xFFDCEBFB),
    frameBottom = Color(0xFFF9D8E9),
    boardCenter = Color(0xFFFFFFFF),
    boardEdge = Color(0xFFFDE2F0),
    line = Color(0xFF2F6FD8),
    point = Color(0xFFFFFFFF),
  ),
  VILLAGE(
    id = "village",
    label = "Teakwood",
    frameTop = Color(0xFF744926),
    frameBottom = Color(0xFF4B2D14),
    boardCenter = Color(0xFFE8C99B),
    boardEdge = Color(0xFFCF9F64),
    line = Color(0xFF4B2D14),
    point = Color(0xFF8C582B),
  ),
  WOOD(
    id = "wood",
    label = "Walnut",
    frameTop = Color(0xFF4B2E19),
    frameBottom = Color(0xFF2A170A),
    boardCenter = Color(0xFFD1A06B),
    boardEdge = Color(0xFFA8743E),
    line = Color(0xFF2A170A),
    point = Color(0xFF6E431E),
  ),
  ROYAL(
    id = "royal",
    label = "Royal Plum",
    frameTop = Color(0xFF3D1A5B),
    frameBottom = Color(0xFF240D38),
    boardCenter = Color(0xFF633987),
    boardEdge = Color(0xFF462266),
    line = Color(0xFFE5C46D),
    point = Color(0xFFE5C46D),
  ),
  NATURE(
    id = "nature",
    label = "Botanical",
    frameTop = Color(0xFF2E5433),
    frameBottom = Color(0xFF1B361F),
    boardCenter = Color(0xFFB4CF9A),
    boardEdge = Color(0xFF8AA870),
    line = Color(0xFF1E3E22),
    point = Color(0xFF3A6940),
  ),
  MARBLE(
    id = "marble",
    label = "Carrara",
    frameTop = Color(0xFF8A919B),
    frameBottom = Color(0xFF626973),
    boardCenter = Color(0xFFFAFBFD),
    boardEdge = Color(0xFFE2E6EC),
    line = Color(0xFF58606B),
    point = Color(0xFF9198A3),
  ),
  MODERN(
    id = "modern",
    label = "Slate",
    frameTop = Color(0xFF2B3442),
    frameBottom = Color(0xFF181E28),
    boardCenter = Color(0xFF3A4657),
    boardEdge = Color(0xFF252E3B),
    line = Color(0xFFC9D4E3),
    point = Color(0xFF93A5BD),
  ),
  FESTIVAL(
    id = "festival",
    label = "Terracotta",
    frameTop = Color(0xFF8E2B20),
    frameBottom = Color(0xFF5D1911),
    boardCenter = Color(0xFFF0CB7B),
    boardEdge = Color(0xFFD6A44B),
    line = Color(0xFF6A1D14),
    point = Color(0xFFB23A2B),
  ),
  PAPER(
    id = "paper",
    label = "Parchment",
    frameTop = Color(0xFFC5B492),
    frameBottom = Color(0xFFA2906C),
    boardCenter = Color(0xFFFCF8EE),
    boardEdge = Color(0xFFEDE4CE),
    line = Color(0xFF4A4030),
    point = Color(0xFF6E6049),
  );

  companion object {
    fun fromId(id: String): BoardTheme = entries.firstOrNull { it.id == id } ?: SILK_SKY
  }
}

data class GameSettings(
  val size: Int = 5,
  val mode: GameMode = GameMode.AI,
  val humanSide: Int = 0,
  val difficulty: Difficulty = Difficulty.MEDIUM,
  val player0Name: String = "Player 1",
  val player1Name: String = "Player 2",
  val color0Index: Int = GotiColor.PINK.ordinal,
  val color1Index: Int = GotiColor.SKY_BLUE.ordinal,
  val theme: BoardTheme = BoardTheme.SILK_SKY,
  val soundEnabled: Boolean = true,
  val animationsEnabled: Boolean = true,
  val undoEnabled: Boolean = true,
  val hintsEnabled: Boolean = true,
) {
  val color0: GotiColor
    get() = GotiColor.entries.getOrElse(color0Index) { GotiColor.PINK }

  val color1: GotiColor
    get() = GotiColor.entries.getOrElse(color1Index) { GotiColor.SKY_BLUE }

  fun displayName(player: Int): String =
    when (mode) {
      GameMode.PVP -> if (player == 0) player0Name.ifBlank { "Player 1" } else player1Name.ifBlank { "Player 2" }
      GameMode.AI -> if (player == humanSide) player0Name.ifBlank { "Player 1" } else "Computer"
    }
}

class SettingsRepository(context: Context) {
  private val prefs = context.getSharedPreferences("soldiers_duel_prefs", Context.MODE_PRIVATE)

  fun load(): GameSettings {
    val raw = prefs.getString(KEY, null) ?: return GameSettings()
    return try {
      val json = JSONObject(raw)
      val size = if (json.optInt("size", 5) == 9) 9 else 5
      val c0 = json.optInt("c0", GotiColor.PINK.ordinal).coerceIn(0, GotiColor.entries.lastIndex)
      var c1 = json.optInt("c1", GotiColor.SKY_BLUE.ordinal).coerceIn(0, GotiColor.entries.lastIndex)
      if (c1 == c0) c1 = (c0 + 1) % GotiColor.entries.size
      GameSettings(
        size = size,
        mode = GameMode.fromId(json.optString("mode", "ai")),
        humanSide = if (json.optInt("side", 0) == 1) 1 else 0,
        difficulty = Difficulty.fromId(json.optString("diff", "medium")),
        player0Name = json.optString("n0", "Player 1").ifBlank { "Player 1" },
        player1Name = json.optString("n1", "Player 2").ifBlank { "Player 2" },
        color0Index = c0,
        color1Index = c1,
        theme = BoardTheme.fromId(json.optString("theme", BoardTheme.SILK_SKY.id)),
        soundEnabled = json.optBoolean("snd", true),
        animationsEnabled = json.optBoolean("anim", true),
        undoEnabled = json.optBoolean("undo", true),
        hintsEnabled = json.optBoolean("hints", true),
      )
    } catch (_: Exception) {
      GameSettings()
    }
  }

  fun save(s: GameSettings) {
    val json =
      JSONObject().apply {
        put("size", s.size)
        put("mode", s.mode.id)
        put("side", s.humanSide)
        put("diff", s.difficulty.id)
        put("n0", s.player0Name)
        put("n1", s.player1Name)
        put("c0", s.color0Index)
        put("c1", s.color1Index)
        put("theme", s.theme.id)
        put("snd", s.soundEnabled)
        put("anim", s.animationsEnabled)
        put("undo", s.undoEnabled)
        put("hints", s.hintsEnabled)
      }
    prefs.edit().putString(KEY, json.toString()).apply()
  }

  companion object {
    private const val KEY = "sherbakri.v1"
  }
}
