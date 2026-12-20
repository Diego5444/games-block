package com.example.engine

import androidx.compose.ui.graphics.Color
import com.example.model.ChapterInfo
import com.example.model.GemType
import com.example.model.LevelConfig
import com.example.ui.theme.*
import kotlin.math.roundToInt

/**
 * AdventureLevels holds 315 levels total:
 * - Levels 1..15: Handcrafted introduction & first stage
 * - Levels 16..315: 300 deterministically crafted escalating levels across 10 additional chapters
 */
object AdventureLevels {

    const val TOTAL_LEVELS = 315
    const val MAX_TOTAL_STARS = TOTAL_LEVELS * 3

    val chapters: List<ChapterInfo> = listOf(
        ChapterInfo(1, "Bosque Inicial", 1, 15, EmeraldPrimary),
        ChapterInfo(2, "Sendero de Roble", 16, 45, ObstacleWoodBorder),
        ChapterInfo(3, "Caverna de Hielo", 46, 75, FrozenIce),
        ChapterInfo(4, "Forja de Ámbar", 76, 105, TopazPrimary),
        ChapterInfo(5, "Templo Esmeralda", 106, 135, EmeraldHighlight),
        ChapterInfo(6, "Cumbres de Zafiro", 136, 165, SapphirePrimary),
        ChapterInfo(7, "Ciudadela Rubí", 166, 195, RubyPrimary),
        ChapterInfo(8, "Archivo Amatista", 196, 225, AmethystPrimary),
        ChapterInfo(9, "Bastión Diamante", 226, 255, DiamondPrimary),
        ChapterInfo(10, "Santuario Citrino", 256, 285, CitrinePrimary),
        ChapterInfo(11, "Trono de Leyendas", 286, 315, WoodGoldAccent)
    )

    private val handcraftedLevels: List<LevelConfig> = listOf(
        LevelConfig(1, "Nivel 1: Primeros Pasos", "Destruye líneas hasta llenar la barra con 1000 puntos.", 7, 7, 1000, null, emptyList(), emptyList(), 350, 650, 1000, 1, "Muy Fácil"),
        LevelConfig(2, "Nivel 2: Doble Explosión", "Destruye filas y columnas para sumar 1600 puntos.", 7, 7, 1600, null, emptyList(), emptyList(), 550, 1050, 1600, 1, "Muy Fácil"),
        LevelConfig(3, "Nivel 3: El Arte del Combo", "Encadena líneas consecutivas hasta 2200 puntos.", 7, 7, 2200, null, emptyList(), emptyList(), 750, 1450, 2200, 1, "Fácil"),
        LevelConfig(4, "Nivel 4: El Gran Tablero", "Tablero 8x8. Alcanza 3000 puntos completando líneas.", 8, 8, 3000, null, emptyList(), emptyList(), 1000, 2000, 3000, 1, "Fácil"),
        LevelConfig(5, "Nivel 5: Madera Tallada", "Obstáculos en esquinas. Despeja líneas hasta 3800 pts.", 8, 8, 3800, null, listOf(0 to 0, 0 to 7, 7 to 0, 7 to 7), emptyList(), 1300, 2500, 3800, 1, "Fácil"),
        LevelConfig(6, "Nivel 6: Movimientos Contados", "Consigue 4600 puntos en un máximo de 42 movimientos.", 8, 8, 4600, 42, emptyList(), emptyList(), 1600, 3100, 4600, 1, "Fácil"),
        LevelConfig(7, "Nivel 7: Gemas de Hielo", "Incorpora las gemas heladas en tus líneas para 5500 pts.", 8, 8, 5500, null, emptyList(), listOf(Triple(3, 3, GemType.FROZEN), Triple(3, 4, GemType.FROZEN), Triple(4, 3, GemType.FROZEN), Triple(4, 4, GemType.FROZEN)), 1900, 3700, 5500, 1, "Moderado"),
        LevelConfig(8, "Nivel 8: La Cruz del Bosque", "Obstáculos centrales y 40 movimientos. Llega a 6400 pts.", 8, 8, 6400, 40, listOf(3 to 2, 3 to 5, 4 to 2, 4 to 5), emptyList(), 2200, 4300, 6400, 1, "Moderado"),
        LevelConfig(9, "Nivel 9: Mina de Zafiros", "Gemas en diagonales. Completa líneas hasta 7400 puntos.", 8, 8, 7400, null, emptyList(), listOf(Triple(1, 1, GemType.SAPPHIRE), Triple(1, 6, GemType.SAPPHIRE), Triple(6, 1, GemType.RUBY), Triple(6, 6, GemType.RUBY), Triple(3, 3, GemType.EMERALD), Triple(4, 4, GemType.EMERALD)), 2500, 5000, 7400, 1, "Moderado"),
        LevelConfig(10, "Nivel 10: Precisión del Bosque", "Alcanza 8400 puntos en 42 movimientos con combos.", 8, 8, 8400, 42, listOf(2 to 2, 2 to 5, 5 to 2, 5 to 5), emptyList(), 2800, 5600, 8400, 1, "Moderado"),
        LevelConfig(11, "Nivel 11: Laberinto de Madera", "Obstáculos estratégicos. Llena la barra con 9600 pts.", 8, 8, 9600, null, listOf(1 to 3, 2 to 4, 5 to 3, 6 to 4), emptyList(), 3200, 6400, 9600, 1, "Desafiante"),
        LevelConfig(12, "Nivel 12: Corona de Rubíes", "Supera 10800 puntos en 44 movimientos.", 8, 8, 10800, 44, listOf(0 to 3, 0 to 4, 7 to 3, 7 to 4), listOf(Triple(2, 2, GemType.RUBY), Triple(2, 5, GemType.RUBY), Triple(5, 2, GemType.TOPAZ), Triple(5, 5, GemType.TOPAZ)), 3600, 7200, 10800, 1, "Desafiante"),
        LevelConfig(13, "Nivel 13: Fortaleza Helada", "Gemas congeladas rodeadas de madera fija. 12200 pts.", 8, 8, 12200, null, listOf(1 to 1, 1 to 6, 6 to 1, 6 to 6), listOf(Triple(2, 3, GemType.FROZEN), Triple(2, 4, GemType.FROZEN), Triple(5, 3, GemType.FROZEN), Triple(5, 4, GemType.FROZEN)), 4100, 8200, 12200, 1, "Difícil"),
        LevelConfig(14, "Nivel 14: Maestro Artesano", "Alcanza 13800 puntos en un máximo de 46 movimientos.", 8, 8, 13800, 46, listOf(0 to 2, 0 to 5, 7 to 2, 7 to 5, 3 to 0, 4 to 0, 3 to 7, 4 to 7), emptyList(), 4600, 9200, 13800, 1, "Difícil"),
        LevelConfig(15, "Nivel 15: Leyenda de Gemas", "Llena la barra con 15500 puntos para cerrar el Capítulo 1.", 8, 8, 15500, 48, emptyList(), listOf(Triple(0, 0, GemType.DIAMOND), Triple(7, 7, GemType.DIAMOND), Triple(0, 7, GemType.AMETHYST), Triple(7, 0, GemType.AMETHYST), Triple(3, 3, GemType.CITRINE), Triple(4, 4, GemType.CITRINE)), 5200, 10400, 15500, 1, "Épico")
    )

    private val themeTitles = mapOf(
        2 to listOf("Raíz Antigua", "Sendero Firme", "Tronco Dorado", "Puente de Roble", "Claro del Alba"),
        3 to listOf("Escarcha Viva", "Glaciar Oculto", "Cristal Polar", "Viento Helado", "Grieta Boreal"),
        4 to listOf("Brasa Eterna", "Yunque Solar", "Crisol de Ámbar", "Chispa Real", "Fuego Templado"),
        5 to listOf("Altar Verde", "Cámara de Jade", "Reliquia Oculta", "Pilar Esmeralda", "Sello Ancestral"),
        6 to listOf("Pico Celeste", "Nube de Zafiro", "Mirador Alto", "Risco Brillante", "Cima Helada"),
        7 to listOf("Muralla Carmesí", "Torre del Rubí", "Puerta Imperial", "Bastión Escarlata", "Guardia Real"),
        8 to listOf("Códice Morado", "Bóveda Arcana", "Runa de Amatista", "Tomo Eterno", "Prisma Místico"),
        9 to listOf("Fuerte Cristal", "Escudo Puro", "Estrella Blanca", "Aguja Diamante", "Núcleo Invicto"),
        10 to listOf("Luz Dorada", "Jardín Citrino", "Cúpula del Sol", "Río de Oro", "Halo Sagrado"),
        11 to listOf("Prueba Suprema", "Corona Eterna", "Trono Celestial", "Ascenso Final", "Leyenda Viva")
    )

    private val chapterGems = mapOf(
        2 to GemType.TOPAZ,
        3 to GemType.FROZEN,
        4 to GemType.CITRINE,
        5 to GemType.EMERALD,
        6 to GemType.SAPPHIRE,
        7 to GemType.RUBY,
        8 to GemType.AMETHYST,
        9 to GemType.DIAMOND,
        10 to GemType.CITRINE,
        11 to GemType.DIAMOND
    )

    val levels: List<LevelConfig> by lazy {
        val all = ArrayList<LevelConfig>(TOTAL_LEVELS)
        all.addAll(handcraftedLevels)
        for (id in 16..TOTAL_LEVELS) {
            all.add(generateProceduralLevel(id))
        }
        all
    }

    private fun generateProceduralLevel(levelId: Int): LevelConfig {
        val chapterInfo = chapters.firstOrNull { levelId in it.startLevel..it.endLevel } ?: chapters.last()
        val chapter = chapterInfo.chapterId
        val localIndex = levelId - chapterInfo.startLevel // 0..29
        val isBossLevel = (levelId % 15 == 0) || (levelId == TOTAL_LEVELS)

        // Progressive board size scaling for real tactical variety
        val size = when {
            levelId <= 90 -> 8
            levelId <= 180 -> if (localIndex % 3 == 0 && levelId < 120) 8 else 9
            else -> if (localIndex % 4 == 0 && levelId < 210) 9 else 10
        }

        // Longer, more rewarding target score curve (from ~16,000 up to ~220,000+)
        val step = levelId - 15
        val baseCurve = 15500.0 + step * 340.0 + (step * step) * 1.15
        val bossFactor = if (isBossLevel) 1.18 else 1.0
        val roundedTarget = (((baseCurve * bossFactor) / 100.0).roundToInt() * 100).coerceAtLeast(16000)

        // Balanced generous move limits so longer levels stay fun and solvable
        val hasMoveLimit = isBossLevel || (chapter >= 3 && (levelId % 2 == 0 || chapter >= 6))
        val estimatedMoves = when {
            !hasMoveLimit -> null
            chapter <= 3 -> (46 - localIndex / 8).coerceAtLeast(40)
            chapter <= 5 -> (48 - localIndex / 7).coerceAtLeast(42)
            chapter <= 7 -> (52 - localIndex / 6).coerceAtLeast(44)
            chapter <= 9 -> (56 - localIndex / 6).coerceAtLeast(46)
            else -> (60 - localIndex / 6).coerceAtLeast(48)
        }?.let { if (isBossLevel) it + 6 else it }

        // Deterministic symmetric obstacle & gem layout (always keeps plenty of open space)
        val obstacleCountTarget = when {
            chapter <= 2 -> 4 + (localIndex / 10) * 2
            chapter <= 4 -> 4 + (localIndex / 8) * 2
            chapter <= 7 -> 6 + (localIndex / 7) * 2
            else -> 8 + (localIndex / 6) * 2
        }.coerceAtMost(if (size == 8) 10 else if (size == 9) 12 else 14)

        val patternIndex = (levelId * 7 + chapter * 3) % 6
        val obstacles = buildObstaclePattern(size, patternIndex, obstacleCountTarget)
        val primaryGem = chapterGems[chapter] ?: GemType.RUBY
        val secondaryGem = if (chapter >= 3 && levelId % 3 == 0) GemType.FROZEN else GemType.playableGems[levelId % GemType.playableGems.size]
        val gems = buildGemPattern(size, levelId, obstacles.toSet(), primaryGem, secondaryGem, chapter)

        val titlePool = themeTitles[chapter] ?: listOf("Desafío")
        val titleSuffix = titlePool[localIndex % titlePool.size]
        val title = if (isBossLevel) "Nivel $levelId: ★ $titleSuffix" else "Nivel $levelId: $titleSuffix"

        val diffLabel = when {
            isBossLevel -> "Jefe"
            chapter <= 2 -> "Desafiante"
            chapter <= 4 -> "Difícil"
            chapter <= 6 -> "Experto"
            chapter <= 8 -> "Maestro"
            chapter <= 10 -> "Gran Maestro"
            else -> "Legendario"
        }

        val descParts = mutableListOf("Alcanza $roundedTarget pts completando líneas.")
        if (estimatedMoves != null) descParts.add("Límite: $estimatedMoves mov.")
        if (obstacles.isNotEmpty()) descParts.add("${obstacles.size} obstáculos de madera.")
        if (gems.any { it.third == GemType.FROZEN }) descParts.add("Incluye gemas heladas.")

        val star1 = ((roundedTarget * 0.35) / 50.0).roundToInt() * 50
        val star2 = ((roundedTarget * 0.68) / 50.0).roundToInt() * 50

        return LevelConfig(
            levelId = levelId,
            title = title,
            description = descParts.joinToString(" "),
            rows = size,
            cols = size,
            targetScore = roundedTarget,
            maxMoves = estimatedMoves,
            initialObstacles = obstacles,
            initialGems = gems,
            star1Score = star1.coerceAtLeast(100),
            star2Score = star2.coerceAtLeast(star1 + 50),
            star3Score = roundedTarget,
            chapter = chapter,
            difficultyLabel = diffLabel
        )
    }

    private fun buildObstaclePattern(size: Int, pattern: Int, maxCount: Int): List<Pair<Int, Int>> {
        val last = size - 1
        val mid = size / 2
        val candidates: List<Pair<Int, Int>> = when (pattern) {
            // Corners + outer anchors
            0 -> listOf(
                0 to 0, 0 to last, last to 0, last to last,
                1 to 1, 1 to (last - 1), (last - 1) to 1, (last - 1) to (last - 1),
                0 to mid, last to mid, mid to 0, mid to last,
                2 to mid, (last - 2) to mid
            )
            // Symmetric diamond ring
            1 -> listOf(
                1 to mid, (last - 1) to mid, mid to 1, mid to (last - 1),
                2 to 2, 2 to (last - 2), (last - 2) to 2, (last - 2) to (last - 2),
                0 to 2, 0 to (last - 2), last to 2, last to (last - 2),
                2 to 0, (last - 2) to 0
            )
            // Split pillars
            2 -> listOf(
                1 to 2, 1 to (last - 2), (last - 1) to 2, (last - 1) to (last - 2),
                3 to 1, 3 to (last - 1), (last - 3) to 1, (last - 3) to (last - 1),
                mid to 3, mid to (last - 3), 0 to 1, last to (last - 1),
                0 to (last - 1), last to 1
            )
            // Diagonal fortress
            3 -> listOf(
                0 to 0, 1 to 1, last to last, (last - 1) to (last - 1),
                0 to last, 1 to (last - 1), last to 0, (last - 1) to 1,
                2 to mid, (last - 2) to mid, mid to 2, mid to (last - 2),
                3 to 3, (last - 3) to (last - 3)
            )
            // Outer gate
            4 -> listOf(
                0 to 2, 0 to (last - 2), last to 2, last to (last - 2),
                2 to 0, (last - 2) to 0, 2 to last, (last - 2) to last,
                3 to 3, (last - 3) to (last - 3), 3 to (last - 3), (last - 3) to 3,
                1 to mid, (last - 1) to mid
            )
            // Offset tactical scatter
            else -> listOf(
                1 to 1, 2 to (last - 2), (last - 2) to 2, (last - 1) to (last - 1),
                0 to 3, last to (last - 3), 3 to 0, (last - 3) to last,
                2 to 3, (last - 2) to (last - 3), 3 to (last - 2), (last - 3) to 2,
                1 to (last - 1), (last - 1) to 1
            )
        }
        return candidates
            .distinct()
            .filter { (r, c) -> r in 0 until size && c in 0 until size }
            .take(maxCount)
    }

    private fun buildGemPattern(
        size: Int,
        levelId: Int,
        obstacles: Set<Pair<Int, Int>>,
        primary: GemType,
        secondary: GemType,
        chapter: Int
    ): List<Triple<Int, Int, GemType>> {
        val last = size - 1
        val mid = size / 2
        val targetCount = (4 + (chapter / 2)).coerceAtMost(8)
        val candidates = listOf(
            Triple(mid - 1, mid - 1, primary),
            Triple(mid - 1, mid, secondary),
            Triple(mid, mid - 1, secondary),
            Triple(mid, mid, primary),
            Triple(1, mid, primary),
            Triple(last - 1, mid, primary),
            Triple(mid, 1, secondary),
            Triple(mid, last - 1, secondary),
            Triple(2, 2, primary),
            Triple(last - 2, last - 2, primary),
            Triple(2, last - 2, secondary),
            Triple(last - 2, 2, secondary)
        )
        return candidates
            .filter { (r, c, _) -> r in 0 until size && c in 0 until size && (r to c) !in obstacles }
            .take(targetCount)
            .let { list ->
                if (levelId % 5 == 0) list else list.dropLast((levelId % 2).coerceAtMost(list.size))
            }
    }

    fun getLevel(levelId: Int): LevelConfig {
        val clamped = levelId.coerceIn(1, TOTAL_LEVELS)
        return levels[clamped - 1]
    }

    fun getLevelsForChapter(chapterId: Int): List<LevelConfig> {
        return levels.filter { it.chapter == chapterId }
    }

    fun getChapterForLevel(levelId: Int): ChapterInfo {
        return chapters.firstOrNull { levelId in it.startLevel..it.endLevel } ?: chapters.first()
    }
}
