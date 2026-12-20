package com.example.model

import androidx.compose.ui.graphics.Color
import com.example.ui.theme.*
import java.util.UUID

enum class GemType(
    val primaryColor: Color,
    val highlightColor: Color,
    val shadowColor: Color
) {
    RUBY(RubyPrimary, RubyHighlight, RubyShadow),
    SAPPHIRE(SapphirePrimary, SapphireHighlight, SapphireShadow),
    EMERALD(EmeraldPrimary, EmeraldHighlight, EmeraldShadow),
    TOPAZ(TopazPrimary, TopazHighlight, TopazShadow),
    AMETHYST(AmethystPrimary, AmethystHighlight, AmethystShadow),
    DIAMOND(DiamondPrimary, DiamondHighlight, DiamondShadow),
    CITRINE(CitrinePrimary, CitrineHighlight, CitrineShadow),
    OBSTACLE(ObstacleWood, ObstacleWoodBorder, WoodDarkBackground),
    FROZEN(FrozenIce, FrozenIceBorder, SapphireShadow);

    companion object {
        val playableGems = listOf(RUBY, SAPPHIRE, EMERALD, TOPAZ, AMETHYST, DIAMOND, CITRINE)
    }
}

enum class DifficultyMode(
    val label: String,
    val shortLabel: String,
    val description: String,
    val easyWeight: Float,
    val mediumWeight: Float,
    val scoreMultiplier: Float
) {
    EASY("Fácil", "Fácil", "Más piezas pequeñas y flexibles", 0.62f, 0.30f, 1.0f),
    NORMAL("Normal", "Normal", "Equilibrio clásico de desafío", 0.42f, 0.40f, 1.0f),
    EXPERT("Experto", "Experto", "Piezas complejas más frecuentes (+15% pts)", 0.25f, 0.45f, 1.15f),
    MASTER("Maestro", "Maestro", "Máximo reto táctico (+30% pts)", 0.14f, 0.43f, 1.30f);

    companion object {
        fun fromNameSafe(raw: String?): DifficultyMode =
            entries.firstOrNull { it.name == raw } ?: NORMAL
    }
}

enum class BoardTheme(
    val label: String,
    val boardBorder: Color,
    val boardInner: Color,
    val cellEmpty: Color,
    val cellBorder: Color,
    val bevelHighlight: Color,
    val grainFiber: Color,
    val accent: Color
) {
    CLASSIC_OAK(
        label = "Roble",
        boardBorder = WoodBoardBorder,
        boardInner = WoodBoardInner,
        cellEmpty = WoodCellEmpty,
        cellBorder = WoodCellEmptyBorder,
        bevelHighlight = WoodBevelHighlight,
        grainFiber = WoodGrainFiber,
        accent = WoodGoldAccent
    ),
    DARK_EBONY(
        label = "Ébano",
        boardBorder = Color(0xFF28282D),
        boardInner = Color(0xFF161619),
        cellEmpty = Color(0xFF0E0E11),
        cellBorder = Color(0xFF2D2D35),
        bevelHighlight = Color(0xFF474752),
        grainFiber = Color(0xFF222228),
        accent = Color(0xFF90CAF9)
    ),
    ROYAL_CHERRY(
        label = "Cerezo",
        boardBorder = Color(0xFF4A181F),
        boardInner = Color(0xFF2D0D12),
        cellEmpty = Color(0xFF1D070B),
        cellBorder = Color(0xFF5A1D26),
        bevelHighlight = Color(0xFF7B2A36),
        grainFiber = Color(0xFF42141B),
        accent = Color(0xFFFFCA28)
    ),
    FOREST_CEDAR(
        label = "Cedro",
        boardBorder = Color(0xFF1E3A2A),
        boardInner = Color(0xFF12231A),
        cellEmpty = Color(0xFF0B1710),
        cellBorder = Color(0xFF274A36),
        bevelHighlight = Color(0xFF39694E),
        grainFiber = Color(0xFF1C3527),
        accent = Color(0xFFA5D6A7)
    );

    companion object {
        fun fromNameSafe(raw: String?): BoardTheme =
            entries.firstOrNull { it.name == raw } ?: CLASSIC_OAK
    }
}

enum class AnimationLevel(val label: String) {
    FULL("Completas"),
    BALANCED("Equilibradas"),
    REDUCED("Básicas");

    companion object {
        fun fromNameSafe(raw: String?): AnimationLevel =
            entries.firstOrNull { it.name == raw } ?: FULL
    }
}

data class ChapterInfo(
    val chapterId: Int,
    val name: String,
    val startLevel: Int,
    val endLevel: Int,
    val badgeColor: Color
)

data class BlockPiece(
    val id: String = UUID.randomUUID().toString(),
    val matrix: List<List<Boolean>>,
    val gemType: GemType
) {
    val rows: Int get() = matrix.size
    val cols: Int get() = matrix.firstOrNull()?.size ?: 0
    val blockCount: Int get() = matrix.sumOf { row -> row.count { it } }
}

data class BoardCell(
    val occupied: Boolean = false,
    val gemType: GemType? = null,
    val isObstacle: Boolean = false,
    val isTargetGoal: Boolean = false,
    val isClearing: Boolean = false
)

sealed class GameMode {
    object Classic : GameMode()
    data class Adventure(val levelId: Int) : GameMode()
}

data class LevelConfig(
    val levelId: Int,
    val title: String,
    val description: String,
    val rows: Int = 8,
    val cols: Int = 8,
    val targetScore: Int,
    val maxMoves: Int? = null,
    val initialObstacles: List<Pair<Int, Int>> = emptyList(),
    val initialGems: List<Triple<Int, Int, GemType>> = emptyList(),
    val star1Score: Int,
    val star2Score: Int,
    val star3Score: Int,
    val chapter: Int = 1,
    val difficultyLabel: String = "Fácil"
)

data class ComboFeedback(
    val linesCleared: Int,
    val streakCount: Int,
    val multiplier: Int,
    val bonusPoints: Int,
    val title: String,
    val id: Long = System.currentTimeMillis()
)

data class Particle(
    val x: Float,
    val y: Float,
    val vx: Float,
    val vy: Float,
    val color: Color,
    val size: Float,
    val alpha: Float = 1f
)

enum class Screen {
    HOME,
    LEVEL_SELECT,
    GAMEPLAY,
    RECORDS,
    SETTINGS
}
