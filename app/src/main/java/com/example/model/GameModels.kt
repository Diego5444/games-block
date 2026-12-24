package com.example.model

import androidx.annotation.DrawableRes
import androidx.compose.ui.graphics.Color
import com.example.R
import com.example.ui.theme.*
import java.util.UUID

enum class GemType(
    val primaryColor: Color,
    val highlightColor: Color,
    val shadowColor: Color,
    val label: String = ""
) {
    RUBY(RubyPrimary, RubyHighlight, RubyShadow, "Rubíes"),
    SAPPHIRE(SapphirePrimary, SapphireHighlight, SapphireShadow, "Zafiros"),
    EMERALD(EmeraldPrimary, EmeraldHighlight, EmeraldShadow, "Esmeraldas"),
    TOPAZ(TopazPrimary, TopazHighlight, TopazShadow, "Topacios"),
    AMETHYST(AmethystPrimary, AmethystHighlight, AmethystShadow, "Amatistas"),
    DIAMOND(DiamondPrimary, DiamondHighlight, DiamondShadow, "Diamantes"),
    CITRINE(CitrinePrimary, CitrineHighlight, CitrineShadow, "Citrinos"),
    OBSTACLE(ObstacleWood, ObstacleWoodBorder, WoodDarkBackground, "Madera"),
    FROZEN(FrozenIce, FrozenIceBorder, SapphireShadow, "Hielo");

    companion object {
        val playableGems = listOf(RUBY, SAPPHIRE, EMERALD, TOPAZ, AMETHYST, DIAMOND, CITRINE)
    }
}

enum class PowerUpType(
    val label: String,
    val shortLabel: String,
    val coinCost: Int,
    val requiresTarget: Boolean,
    val hint: String,
    @param:DrawableRes val iconRes: Int
) {
    HAMMER("Martillo", "Martillo", 60, true, "Toca 1 bloque u obstáculo para romperlo", R.drawable.img_power_hammer),
    BOMB("Bomba 3×3", "Bomba", 110, true, "Toca una casilla para explotar un área 3×3", R.drawable.img_power_bomb),
    ROW_RAY("Rayo Fila", "Rayo", 95, true, "Toca una fila para despejarla completa", R.drawable.img_power_ray),
    REROLL("Barajar", "Barajar", 45, false, "Reemplaza las 3 piezas actuales", R.drawable.img_power_reroll);

    val description: String get() = hint
}

enum class BlockStyle(
    val label: String,
    val description: String,
    val coinCost: Int,
    val starsRequired: Int
) {
    CARTOON_GEM("Gema Clásica", "Cubos biselados estilo Blixora", 0, 0),
    FACETED_CRYSTAL("Cristal Puro", "Facetas en diamante de alto brillo", 180, 0),
    GOLDEN_RUNE("Runa Dorada", "Marco dorado antiguo y símbolo rúnico", 0, 18),
    STARLIGHT_CANDY("Estelar", "Brillo pastel con destello central", 320, 0);

    companion object {
        fun fromNameSafe(raw: String?): BlockStyle =
            entries.firstOrNull { it.name == raw } ?: CARTOON_GEM
    }
}

enum class CharacterSkin(
    val label: String,
    val description: String,
    val tintColor: Color?,
    val tintAlpha: Float,
    val auraColor: Color,
    val coinCost: Int,
    val starsRequired: Int
) {
    CLASSIC("Original", "Atuendo clásico morado y dorado", null, 0f, BlixoraMagentaGlow, 0, 0),
    CELESTIAL("Celestial", "Aura estelar zafiro y brillo lunar", Color(0xFF56C2FF), 0.24f, Color(0xFF42D6FF), 220, 0),
    EMERALD_SAGE("Bosque", "Energía esmeralda de los guardianes", Color(0xFF34E89E), 0.22f, Color(0xFF26E6A4), 0, 15),
    SOLAR_GOLD("Solar", "Resplandor dorado de leyenda", Color(0xFFFFD54F), 0.26f, BlixoraGoldBright, 360, 0),
    POLAR_FROST("Polar", "Escarcha cristalina boreal", Color(0xFFB3F2FF), 0.24f, Color(0xFF7CE8FF), 0, 40);

    companion object {
        fun fromNameSafe(raw: String?): CharacterSkin =
            entries.firstOrNull { it.name == raw } ?: CLASSIC
    }
}

enum class RoundOutcome {
    PLAYING,
    VICTORY,
    DEFEAT
}

enum class LeaderboardSort(val label: String) {
    CLASSIC("Clásico"),
    STARS("Estrellas"),
    LEVEL("Nivel")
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
    val accent: Color,
    val panelTop: Color,
    val panelBottom: Color,
    val frameTop: Color,
    val frameMid: Color,
    val frameBottom: Color,
    val glowColor: Color,
    val cornerGemCore: Color,
    val lanternGlow: Color,
    val potionGlow: Color,
    val moonColor: Color,
    val moonPosY: Float,
    val progressStart: Color,
    val progressMid: Color,
    val progressEnd: Color,
    val musicPitch: Float = 1.0f,
    val coinCost: Int = 0,
    val description: String = ""
) {
    MAGIC_CASTLE(
        label = "Castillo",
        boardBorder = Color(0xFF4C187C),
        boardInner = Color(0xFF1C0933),
        cellEmpty = Color(0xFF15072A),
        cellBorder = Color(0xFF4B2475),
        bevelHighlight = Color(0xFF7B3CB8),
        grainFiber = Color(0xFF2B104B),
        accent = BlixoraGoldBright,
        panelTop = Color(0xFF2A0D44),
        panelBottom = Color(0xFF150624),
        frameTop = Color(0xFF42126D),
        frameMid = Color(0xFF21083B),
        frameBottom = Color(0xFF390F60),
        glowColor = Color(0xFFE040FB),
        cornerGemCore = Color(0xFFE040FB),
        lanternGlow = Color(0xFFFFDE3B),
        potionGlow = Color(0xFFE040FB),
        moonColor = Color(0xFFFFF4C2),
        moonPosY = 0.115f,
        progressStart = Color(0xFFB33CFF),
        progressMid = Color(0xFFFFC116),
        progressEnd = Color(0xFFFFF394),
        musicPitch = 1.00f,
        coinCost = 0,
        description = "Reino púrpura bajo la luna dorada"
    ),
    ENCHANTED_FOREST(
        label = "Bosque",
        boardBorder = Color(0xFF16523E),
        boardInner = Color(0xFF0A241B),
        cellEmpty = Color(0xFF071A14),
        cellBorder = Color(0xFF1E6E52),
        bevelHighlight = Color(0xFF32A077),
        grainFiber = Color(0xFF103A2C),
        accent = Color(0xFFFFE066),
        panelTop = Color(0xFF0E3A2C),
        panelBottom = Color(0xFF071F17),
        frameTop = Color(0xFF14523D),
        frameMid = Color(0xFF09281D),
        frameBottom = Color(0xFF114633),
        glowColor = Color(0xFF26E6A4),
        cornerGemCore = Color(0xFF26E6A4),
        lanternGlow = Color(0xFFFFD84D),
        potionGlow = Color(0xFF1CF09A),
        moonColor = Color(0xFFFFEFA8),
        moonPosY = 0.095f,
        progressStart = Color(0xFF10B981),
        progressMid = Color(0xFF6EF7C8),
        progressEnd = Color(0xFFFFF099),
        musicPitch = 0.96f,
        coinCost = 180,
        description = "Arboleda esmeralda con luciérnagas"
    ),
    CRYSTAL_CAVERN(
        label = "Cristales",
        boardBorder = Color(0xFF124E87),
        boardInner = Color(0xFF08203F),
        cellEmpty = Color(0xFF06162D),
        cellBorder = Color(0xFF1B6DB2),
        bevelHighlight = Color(0xFF42A8F5),
        grainFiber = Color(0xFF0F3561),
        accent = Color(0xFF7CE8FF),
        panelTop = Color(0xFF0D3661),
        panelBottom = Color(0xFF061B36),
        frameTop = Color(0xFF124D8A),
        frameMid = Color(0xFF08254A),
        frameBottom = Color(0xFF104178),
        glowColor = Color(0xFF38D9FF),
        cornerGemCore = Color(0xFF4CE5FF),
        lanternGlow = Color(0xFF70F3FF),
        potionGlow = Color(0xFF22D3EE),
        moonColor = Color(0xFFD9FBFF),
        moonPosY = 0.11f,
        progressStart = Color(0xFF0EA5E9),
        progressMid = Color(0xFF67E8F9),
        progressEnd = Color(0xFFFFFFFF),
        musicPitch = 1.05f,
        coinCost = 240,
        description = "Palacio de hielo con nieve brillante"
    ),
    VOLCANO_FORGE(
        label = "Volcán",
        boardBorder = Color(0xFF692017),
        boardInner = Color(0xFF280B08),
        cellEmpty = Color(0xFF1B0705),
        cellBorder = Color(0xFF943220),
        bevelHighlight = Color(0xFFD9532F),
        grainFiber = Color(0xFF42140D),
        accent = Color(0xFFFFCE3B),
        panelTop = Color(0xFF4A150E),
        panelBottom = Color(0xFF210805),
        frameTop = Color(0xFF6B2114),
        frameMid = Color(0xFF2E0B07),
        frameBottom = Color(0xFF56190F),
        glowColor = Color(0xFFFF6D2B),
        cornerGemCore = Color(0xFFFF4D2D),
        lanternGlow = Color(0xFFFFC13B),
        potionGlow = Color(0xFFFF5A24),
        moonColor = Color(0xFFFFCB66),
        moonPosY = 0.11f,
        progressStart = Color(0xFFE11D48),
        progressMid = Color(0xFFFF8C24),
        progressEnd = Color(0xFFFFEE88),
        musicPitch = 0.92f,
        coinCost = 380,
        description = "Forja ardiente con chispas y lava"
    ),
    GOLDEN_DESERT(
        label = "Desierto",
        boardBorder = Color(0xFF6B4718),
        boardInner = Color(0xFF261A0A),
        cellEmpty = Color(0xFF1B1206),
        cellBorder = Color(0xFF9E6A24),
        bevelHighlight = Color(0xFFD99A3B),
        grainFiber = Color(0xFF452D10),
        accent = Color(0xFFFFD84D),
        panelTop = Color(0xFF123640),
        panelBottom = Color(0xFF0A1F26),
        frameTop = Color(0xFF6E4716),
        frameMid = Color(0xFF193038),
        frameBottom = Color(0xFF5B3B12),
        glowColor = Color(0xFF2DE0D0),
        cornerGemCore = Color(0xFF2DE0D0),
        lanternGlow = Color(0xFFFFCF4A),
        potionGlow = Color(0xFF2BE8D5),
        moonColor = Color(0xFFFFE59A),
        moonPosY = 0.11f,
        progressStart = Color(0xFF14B8A6),
        progressMid = Color(0xFFFFB72B),
        progressEnd = Color(0xFFFFF1A8),
        musicPitch = 1.02f,
        coinCost = 300,
        description = "Dunas doradas y oasis turquesa"
    ),
    SKY_CITADEL(
        label = "Nubes",
        boardBorder = Color(0xFF57448F),
        boardInner = Color(0xFF231947),
        cellEmpty = Color(0xFF1A1238),
        cellBorder = Color(0xFF7B65C2),
        bevelHighlight = Color(0xFFB4A1F5),
        grainFiber = Color(0xFF392B68),
        accent = Color(0xFFFFD9EC),
        panelTop = Color(0xFF3A296B),
        panelBottom = Color(0xFF1D143D),
        frameTop = Color(0xFF5C4699),
        frameMid = Color(0xFF281C54),
        frameBottom = Color(0xFF4D3A85),
        glowColor = Color(0xFFFF88E8),
        cornerGemCore = Color(0xFFFF88E8),
        lanternGlow = Color(0xFFFFD2E8),
        potionGlow = Color(0xFF9DF7FF),
        moonColor = Color(0xFFF3ECFF),
        moonPosY = 0.095f,
        progressStart = Color(0xFF67E8F9),
        progressMid = Color(0xFFF472B6),
        progressEnd = Color(0xFFFFF4B8),
        musicPitch = 1.08f,
        coinCost = 460,
        description = "Ciudadela celestial sobre las nubes"
    );

    companion object {
        fun fromNameSafe(raw: String?): BoardTheme = when (raw) {
            "MAGIC_CASTLE" -> MAGIC_CASTLE
            "ENCHANTED_FOREST", "FOREST_CEDAR" -> ENCHANTED_FOREST
            "CRYSTAL_CAVERN", "DARK_EBONY" -> CRYSTAL_CAVERN
            "VOLCANO_FORGE", "ROYAL_CHERRY" -> VOLCANO_FORGE
            "GOLDEN_DESERT", "CLASSIC_OAK" -> GOLDEN_DESERT
            "SKY_CITADEL" -> SKY_CITADEL
            else -> MAGIC_CASTLE
        }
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
    val badgeColor: Color,
    val realmTheme: BoardTheme = BoardTheme.MAGIC_CASTLE,
    val tagline: String = ""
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
    val isClearing: Boolean = false,
    val iceLayers: Int = 0,
    val hasCoin: Boolean = false,
    val bombCountdown: Int? = null
)

sealed class GameMode {
    object Classic : GameMode()
    data class Adventure(val levelId: Int) : GameMode()
    data class DailyChallenge(val epochDay: Long) : GameMode()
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
    val difficultyLabel: String = "Fácil",
    val gemGoal: Pair<GemType, Int>? = null,
    val doubleIceCoords: List<Pair<Int, Int>> = emptyList(),
    val coinCoords: List<Pair<Int, Int>> = emptyList(),
    val bombCoords: List<Triple<Int, Int, Int>> = emptyList(),
    val isDailyChallenge: Boolean = false,
    val dailyRealm: BoardTheme? = null
)

data class MissionDef(
    val id: String,
    val title: String,
    val description: String,
    val target: Int,
    val coinReward: Int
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

data class PowerUpAnimEvent(
    val id: Long = System.nanoTime(),
    val type: PowerUpType,
    val targetRow: Int,
    val targetCol: Int,
    val affectedCoords: List<Pair<Int, Int>> = emptyList(),
    val boardRows: Int = 8,
    val boardCols: Int = 8,
    val impactMs: Long = 450L,
    val durationMs: Long = 1000L
)

enum class Screen {
    HOME,
    LEVEL_SELECT,
    GAMEPLAY,
    RECORDS,
    SETTINGS
}
