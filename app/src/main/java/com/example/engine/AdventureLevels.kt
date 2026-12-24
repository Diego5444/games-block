package com.example.engine

import androidx.compose.ui.graphics.Color
import com.example.model.BoardTheme
import com.example.model.ChapterInfo
import com.example.model.GemType
import com.example.model.LevelConfig
import com.example.ui.theme.*
import kotlin.math.roundToInt
import kotlin.random.Random

/**
 * AdventureLevels holds 315 levels total across 11 visually distinct chapters
 * mapped across all 6 illustrated Blixora realms:
 * - Levels 1..15: Handcrafted introduction & first realm duel
 * - Levels 16..315: 300 deterministically crafted levels with 12 obstacle formations,
 *   6 starting gem layouts, and rotating challenge archetypes (Jefe, Relámpago,
 *   Mina de Gemas, Hielo Arcano, Fortaleza, and Open Breathing Stages).
 */
object AdventureLevels {

    const val TOTAL_LEVELS = 315
    const val MAX_TOTAL_STARS = TOTAL_LEVELS * 3

    val chapters: List<ChapterInfo> = listOf(
        ChapterInfo(1, "Castillo de la Luna", 1, 15, BlixoraGoldBright, BoardTheme.MAGIC_CASTLE, "Duelos mágicos bajo la luna llena"),
        ChapterInfo(2, "Bosque Encantado", 16, 45, EmeraldHighlight, BoardTheme.ENCHANTED_FOREST, "Senderos de jade y luciérnagas"),
        ChapterInfo(3, "Caverna de Cristales", 46, 75, FrozenIce, BoardTheme.CRYSTAL_CAVERN, "Escarcha viva y nieve eterna"),
        ChapterInfo(4, "Forja del Volcán", 76, 105, TopazHighlight, BoardTheme.VOLCANO_FORGE, "Brasas ardientes y yunques de oro"),
        ChapterInfo(5, "Oasis Dorado", 106, 135, Color(0xFF4CE8D8), BoardTheme.GOLDEN_DESERT, "Dunas míticas y reliquias turquesa"),
        ChapterInfo(6, "Ciudadela de Nubes", 136, 165, Color(0xFFFFA9E7), BoardTheme.SKY_CITADEL, "Torres celestiales entre auroras"),
        ChapterInfo(7, "Torreón Carmesí", 166, 195, RubyHighlight, BoardTheme.MAGIC_CASTLE, "Hechizos antiguos de gran poder"),
        ChapterInfo(8, "Archivo Polar", 196, 225, SapphireHighlight, BoardTheme.CRYSTAL_CAVERN, "Bóvedas heladas de precisión"),
        ChapterInfo(9, "Bastión Esmeralda", 226, 255, EmeraldPrimary, BoardTheme.ENCHANTED_FOREST, "Laberintos vivos de gemas"),
        ChapterInfo(10, "Santuario Solar", 256, 285, CitrineHighlight, BoardTheme.GOLDEN_DESERT, "Templos bañados en oro eterno"),
        ChapterInfo(11, "Trono de Leyendas", 286, 315, BlixoraGoldHighlight, BoardTheme.SKY_CITADEL, "El desafío final de los brujitos")
    )

    private val handcraftedLevels: List<LevelConfig> = listOf(
        LevelConfig(1, "Nivel 1: Primeros Pasos", "Destruye líneas hasta llenar la barra con 1000 puntos.", 7, 7, 1000, null, emptyList(), emptyList(), 350, 650, 1000, 1, "Muy Fácil"),
        LevelConfig(2, "Nivel 2: Doble Explosión", "Destruye filas y columnas para sumar 1600 puntos.", 7, 7, 1600, null, emptyList(), emptyList(), 550, 1050, 1600, 1, "Muy Fácil"),
        LevelConfig(3, "Nivel 3: El Arte del Combo", "Encadena líneas consecutivas hasta 2200 puntos.", 7, 7, 2200, null, emptyList(), emptyList(), 750, 1450, 2200, 1, "Fácil"),
        LevelConfig(4, "Nivel 4: El Gran Tablero", "Tablero 8x8. Alcanza 3000 puntos completando líneas.", 8, 8, 3000, null, emptyList(), emptyList(), 1000, 2000, 3000, 1, "Fácil"),
        LevelConfig(5, "Nivel 5: Madera Tallada", "Obstáculos en esquinas. Despeja líneas hasta 3800 pts.", 8, 8, 3800, null, listOf(0 to 0, 0 to 7, 7 to 0, 7 to 7), emptyList(), 1300, 2500, 3800, 1, "Fácil"),
        LevelConfig(6, "Nivel 6: Movimientos Contados", "Consigue 4600 puntos en un máximo de 42 movimientos.", 8, 8, 4600, 42, emptyList(), emptyList(), 1600, 3100, 4600, 1, "Fácil"),
        LevelConfig(7, "Nivel 7: Gemas de Hielo", "Incorpora las gemas heladas en tus líneas para 5500 pts.", 8, 8, 5500, null, emptyList(), listOf(Triple(3, 3, GemType.FROZEN), Triple(3, 4, GemType.FROZEN), Triple(4, 3, GemType.FROZEN), Triple(4, 4, GemType.FROZEN)), 1900, 3700, 5500, 1, "Moderado"),
        LevelConfig(8, "Nivel 8: La Cruz Lunar", "Obstáculos centrales y 40 movimientos. Llega a 6400 pts.", 8, 8, 6400, 40, listOf(3 to 2, 3 to 5, 4 to 2, 4 to 5), emptyList(), 2200, 4300, 6400, 1, "Moderado"),
        LevelConfig(9, "Nivel 9: Mina de Zafiros", "Gemas en diagonales. Completa líneas hasta 7400 puntos.", 8, 8, 7400, null, emptyList(), listOf(Triple(1, 1, GemType.SAPPHIRE), Triple(1, 6, GemType.SAPPHIRE), Triple(6, 1, GemType.RUBY), Triple(6, 6, GemType.RUBY), Triple(3, 3, GemType.EMERALD), Triple(4, 4, GemType.EMERALD)), 2500, 5000, 7400, 1, "Moderado"),
        LevelConfig(10, "Nivel 10: Precisión Arcana", "Alcanza 8400 puntos en 42 movimientos con combos.", 8, 8, 8400, 42, listOf(2 to 2, 2 to 5, 5 to 2, 5 to 5), emptyList(), 2800, 5600, 8400, 1, "Moderado"),
        LevelConfig(11, "Nivel 11: Laberinto Real", "Obstáculos estratégicos. Llena la barra con 9600 pts.", 8, 8, 9600, null, listOf(1 to 3, 2 to 4, 5 to 3, 6 to 4), emptyList(), 3200, 6400, 9600, 1, "Desafiante"),
        LevelConfig(12, "Nivel 12: Corona de Rubíes", "Supera 10800 puntos en 44 movimientos.", 8, 8, 10800, 44, listOf(0 to 3, 0 to 4, 7 to 3, 7 to 4), listOf(Triple(2, 2, GemType.RUBY), Triple(2, 5, GemType.RUBY), Triple(5, 2, GemType.TOPAZ), Triple(5, 5, GemType.TOPAZ)), 3600, 7200, 10800, 1, "Desafiante"),
        LevelConfig(13, "Nivel 13: Fortaleza Helada", "Gemas congeladas rodeadas de madera fija. 12200 pts.", 8, 8, 12200, null, listOf(1 to 1, 1 to 6, 6 to 1, 6 to 6), listOf(Triple(2, 3, GemType.FROZEN), Triple(2, 4, GemType.FROZEN), Triple(5, 3, GemType.FROZEN), Triple(5, 4, GemType.FROZEN)), 4100, 8200, 12200, 1, "Difícil"),
        LevelConfig(14, "Nivel 14: Maestro Artesano", "Alcanza 13800 puntos en un máximo de 46 movimientos.", 8, 8, 13800, 46, listOf(0 to 2, 0 to 5, 7 to 2, 7 to 5, 3 to 0, 4 to 0, 3 to 7, 4 to 7), emptyList(), 4600, 9200, 13800, 1, "Difícil"),
        LevelConfig(15, "Nivel 15: Jefe del Castillo", "Llena la barra con 15500 puntos para cerrar el Capítulo 1.", 8, 8, 15500, 48, emptyList(), listOf(Triple(0, 0, GemType.DIAMOND), Triple(7, 7, GemType.DIAMOND), Triple(0, 7, GemType.AMETHYST), Triple(7, 0, GemType.AMETHYST), Triple(3, 3, GemType.CITRINE), Triple(4, 4, GemType.CITRINE)), 5200, 10400, 15500, 1, "Jefe")
    )

    private val themeTitles = mapOf(
        2 to listOf("Raíz Antigua", "Sendero Firme", "Tronco Dorado", "Puente de Jade", "Claro del Alba", "Hoja Mágica", "Sauce Susurrante", "Nido de Luz"),
        3 to listOf("Escarcha Viva", "Glaciar Oculto", "Cristal Polar", "Viento Helado", "Grieta Boreal", "Copo Brillante", "Cueva Azul", "Eco Glacial"),
        4 to listOf("Brasa Eterna", "Yunque Solar", "Crisol de Ámbar", "Chispa Real", "Fuego Templado", "Caldera Ígnea", "Llama Dorada", "Fragua Viva"),
        5 to listOf("Duna Dorada", "Espejismo Azul", "Oasis Secreto", "Palma Antigua", "Templo Arena", "Reliquia Solar", "Cúpula Turquesa", "Brisa del Sur"),
        6 to listOf("Pico Celeste", "Nube de Zafiro", "Mirador Alto", "Aurora Rosa", "Torre Flotante", "Bruma Estelar", "Arco del Alba", "Vuelo Astral"),
        7 to listOf("Muralla Carmesí", "Torre del Rubí", "Puerta Imperial", "Bastión Escarlata", "Guardia Real", "Sala del Eco", "Sello Nocturno", "Gala Lunar"),
        8 to listOf("Códice Polar", "Bóveda Arcana", "Runa de Hielo", "Tomo Eterno", "Prisma Místico", "Archivo Azul", "Sello Cristal", "Luz Boreal"),
        9 to listOf("Altar Verde", "Cámara de Jade", "Escudo Puro", "Pilar Esmeralda", "Fuerte Silvestre", "Jardín Oculto", "Flor de Gemas", "Raíz Viva"),
        10 to listOf("Luz Dorada", "Jardín Citrino", "Cúpula del Sol", "Río de Oro", "Halo Sagrado", "Trono de Ámbar", "Faro Celeste", "Sol Naciente"),
        11 to listOf("Prueba Suprema", "Corona Eterna", "Trono Celestial", "Ascenso Final", "Leyenda Viva", "Cumbre Mágica", "Sello Astral", "Gran Final")
    )

    private val chapterGems = mapOf(
        2 to GemType.EMERALD,
        3 to GemType.FROZEN,
        4 to GemType.TOPAZ,
        5 to GemType.CITRINE,
        6 to GemType.AMETHYST,
        7 to GemType.RUBY,
        8 to GemType.SAPPHIRE,
        9 to GemType.EMERALD,
        10 to GemType.CITRINE,
        11 to GemType.DIAMOND
    )

    enum class LevelArchetype(val label: String) {
        CLASSIC("Clásico"),
        FORTRESS("Fortaleza"),
        FROZEN("Hielo"),
        GEM_MINE("Gemas"),
        BLITZ("Relámpago"),
        BOSS("Jefe")
    }

    val levels: List<LevelConfig> by lazy {
        val all = ArrayList<LevelConfig>(TOTAL_LEVELS)
        all.addAll(handcraftedLevels)
        for (id in 16..TOTAL_LEVELS) {
            all.add(generateProceduralLevel(id))
        }
        all
    }

    fun getArchetype(level: LevelConfig): LevelArchetype = when {
        level.levelId % 15 == 0 || level.levelId == TOTAL_LEVELS || level.difficultyLabel == "Jefe" -> LevelArchetype.BOSS
        level.initialGems.any { it.third == GemType.FROZEN } -> LevelArchetype.FROZEN
        level.maxMoves != null && level.maxMoves <= 38 -> LevelArchetype.BLITZ
        level.initialObstacles.size >= 8 -> LevelArchetype.FORTRESS
        level.initialGems.size >= 6 -> LevelArchetype.GEM_MINE
        else -> LevelArchetype.CLASSIC
    }

    private fun generateProceduralLevel(levelId: Int): LevelConfig {
        val chapterInfo = chapters.firstOrNull { levelId in it.startLevel..it.endLevel } ?: chapters.last()
        val chapter = chapterInfo.chapterId
        val localIndex = levelId - chapterInfo.startLevel // 0..29
        val isBossLevel = (levelId % 15 == 0) || (levelId == TOTAL_LEVELS)

        // Rotating rhythm so consecutive levels never feel like copies of each other
        val archetype = when {
            isBossLevel -> LevelArchetype.BOSS
            localIndex % 6 == 1 -> LevelArchetype.GEM_MINE
            localIndex % 6 == 2 -> LevelArchetype.BLITZ
            localIndex % 6 == 3 -> LevelArchetype.FORTRESS
            localIndex % 6 == 4 -> if (chapter % 2 == 1) LevelArchetype.FROZEN else LevelArchetype.CLASSIC
            localIndex % 6 == 5 -> LevelArchetype.FROZEN
            else -> LevelArchetype.CLASSIC
        }

        // Progressive board size with occasional smaller fast-blitz stages for pacing variety
        val size = when {
            archetype == LevelArchetype.BLITZ && levelId < 140 -> 8
            levelId <= 90 -> if (archetype == LevelArchetype.CLASSIC && localIndex % 12 == 0) 7 else 8
            levelId <= 180 -> if (localIndex % 3 == 0) 8 else 9
            else -> if (localIndex % 4 == 0) 9 else 10
        }

        val step = levelId - 15
        val baseCurve = 15500.0 + step * 330.0 + (step * step) * 1.12
        val archetypeFactor = when (archetype) {
            LevelArchetype.BOSS -> 1.18
            LevelArchetype.BLITZ -> 0.86
            LevelArchetype.GEM_MINE -> 1.05
            LevelArchetype.FORTRESS -> 0.96
            LevelArchetype.FROZEN -> 1.02
            LevelArchetype.CLASSIC -> 1.00
        }
        val roundedTarget = (((baseCurve * archetypeFactor) / 100.0).roundToInt() * 100).coerceAtLeast(15500)

        // Balanced solvable move limits depending on archetype
        val estimatedMoves: Int? = when (archetype) {
            LevelArchetype.BOSS -> (48 + (chapter * 2)).coerceAtMost(68)
            LevelArchetype.BLITZ -> (34 + (chapter / 2)).coerceAtMost(38)
            LevelArchetype.FORTRESS -> if (chapter >= 5) (44 + chapter).coerceAtMost(58) else null
            LevelArchetype.FROZEN -> if (levelId % 2 == 0) (44 + chapter).coerceAtMost(58) else null
            LevelArchetype.GEM_MINE -> null
            LevelArchetype.CLASSIC -> if (chapter >= 8 && levelId % 2 == 0) (46 + chapter).coerceAtMost(60) else null
        }

        // Distinct obstacle density per archetype (CLASSIC & GEM_MINE stay refreshingly open!)
        val obstacleCountTarget = when (archetype) {
            LevelArchetype.CLASSIC -> if (chapter >= 6) 2 else 0
            LevelArchetype.GEM_MINE -> if (chapter >= 5) 4 else 0
            LevelArchetype.BLITZ -> (2 + (chapter / 4) * 2).coerceAtMost(6)
            LevelArchetype.FROZEN -> (4 + (chapter / 4) * 2).coerceAtMost(8)
            LevelArchetype.FORTRESS -> (8 + (chapter / 3) * 2).coerceAtMost(if (size >= 10) 14 else if (size == 9) 12 else 10)
            LevelArchetype.BOSS -> (6 + (chapter / 3) * 2).coerceAtMost(12)
        }

        val patternIndex = (levelId * 5 + chapter * 7 + localIndex) % 12
        val obstacles = if (obstacleCountTarget > 0) {
            buildObstaclePattern(size, patternIndex, obstacleCountTarget)
        } else {
            emptyList()
        }

        val primaryGem = chapterGems[chapter] ?: GemType.RUBY
        val secondaryGem = when (archetype) {
            LevelArchetype.FROZEN -> GemType.FROZEN
            LevelArchetype.BOSS -> GemType.DIAMOND
            else -> GemType.playableGems[(levelId + chapter) % GemType.playableGems.size]
        }

        val gemPatternIndex = (levelId * 3 + chapter * 5) % 6
        val gems = when (archetype) {
            LevelArchetype.CLASSIC -> if (localIndex % 2 == 0) emptyList() else buildGemPattern(size, gemPatternIndex, obstacles.toSet(), primaryGem, secondaryGem, 4)
            LevelArchetype.BLITZ -> buildGemPattern(size, gemPatternIndex, obstacles.toSet(), primaryGem, secondaryGem, 4)
            LevelArchetype.FORTRESS -> buildGemPattern(size, gemPatternIndex, obstacles.toSet(), primaryGem, secondaryGem, 4)
            LevelArchetype.FROZEN -> buildGemPattern(size, gemPatternIndex, obstacles.toSet(), GemType.FROZEN, primaryGem, 6)
            LevelArchetype.GEM_MINE -> buildGemPattern(size, gemPatternIndex, obstacles.toSet(), primaryGem, secondaryGem, 8)
            LevelArchetype.BOSS -> buildGemPattern(size, gemPatternIndex, obstacles.toSet(), primaryGem, secondaryGem, 8)
        }

        val titlePool = themeTitles[chapter] ?: listOf("Desafío")
        val titleSuffix = titlePool[(localIndex + chapter) % titlePool.size]
        val title = when (archetype) {
            LevelArchetype.BOSS -> "Nivel $levelId: Jefe · $titleSuffix"
            LevelArchetype.BLITZ -> "Nivel $levelId: Relámpago · $titleSuffix"
            LevelArchetype.FROZEN -> "Nivel $levelId: Helado · $titleSuffix"
            LevelArchetype.GEM_MINE -> "Nivel $levelId: Mina · $titleSuffix"
            else -> "Nivel $levelId: $titleSuffix"
        }

        val diffLabel = when {
            archetype == LevelArchetype.BOSS -> "Jefe"
            archetype == LevelArchetype.BLITZ -> "Relámpago"
            chapter <= 2 -> "Desafiante"
            chapter <= 4 -> "Difícil"
            chapter <= 6 -> "Experto"
            chapter <= 8 -> "Maestro"
            chapter <= 10 -> "Gran Maestro"
            else -> "Legendario"
        }

        val descParts = mutableListOf("Alcanza $roundedTarget pts completando líneas.")
        if (estimatedMoves != null) descParts.add("Límite: $estimatedMoves mov.")
        if (obstacles.isNotEmpty()) descParts.add("${obstacles.size} bloques de madera.")
        if (archetype == LevelArchetype.GEM_MINE) descParts.add("Tablero rico en gemas.")
        if (gems.any { it.third == GemType.FROZEN }) descParts.add("Incluye gemas heladas.")

        val star1 = ((roundedTarget * 0.35) / 50.0).roundToInt() * 50
        val star2 = ((roundedTarget * 0.68) / 50.0).roundToInt() * 50

        // Special interactive mechanics woven across the 315 levels
        val coinCoords = buildList {
            if (levelId % 2 == 0) add(0 to (size / 2))
            if (archetype == LevelArchetype.GEM_MINE || archetype == LevelArchetype.BOSS) {
                add((size - 1) to (size / 2))
            }
        }.filter { it !in obstacles.toSet() }

        val doubleIceCoords = if (archetype == LevelArchetype.FROZEN && chapter >= 3) {
            gems.filter { it.third == GemType.FROZEN }.take(2).map { it.first to it.second }
        } else emptyList()

        val bombCoords = if ((archetype == LevelArchetype.BOSS || (archetype == LevelArchetype.FORTRESS && localIndex % 6 == 3)) && chapter >= 3) {
            val mid = size / 2
            val candidate = mid to mid
            if (candidate !in obstacles.toSet()) listOf(Triple(candidate.first, candidate.second, 12)) else emptyList()
        } else emptyList()

        val gemGoal: Pair<GemType, Int>? = if (archetype == LevelArchetype.GEM_MINE && localIndex % 4 == 1) {
            primaryGem to (6 + (chapter / 2)).coerceAtMost(14)
        } else null

        if (gemGoal != null) descParts.add("Recoge ${gemGoal.second} ${gemGoal.first.label.lowercase()}.")
        if (doubleIceCoords.isNotEmpty()) descParts.add("Hielo doble (2 capas).")
        if (bombCoords.isNotEmpty()) descParts.add("¡Desactiva la bomba antes de 0!")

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
            difficultyLabel = diffLabel,
            gemGoal = gemGoal,
            doubleIceCoords = doubleIceCoords,
            coinCoords = coinCoords,
            bombCoords = bombCoords
        )
    }

    /**
     * Deterministic daily challenge shared across all players for the given UTC epochDay.
     */
    fun buildDailyChallengeLevel(epochDay: Long): LevelConfig {
        val rng = Random(epochDay * 31337L + 7919L)
        val realm = BoardTheme.entries[((epochDay % BoardTheme.entries.size) + BoardTheme.entries.size).toInt() % BoardTheme.entries.size]
        val size = if (rng.nextBoolean()) 8 else 9
        val pattern = rng.nextInt(0, 12)
        val gemPat = rng.nextInt(0, 6)
        val obstacles = buildObstaclePattern(size, pattern, if (size == 8) 6 else 8)
        val primary = GemType.playableGems[rng.nextInt(GemType.playableGems.size)]
        val secondary = GemType.FROZEN
        val gems = buildGemPattern(size, gemPat, obstacles.toSet(), primary, secondary, 6)
        val doubleIce = gems.filter { it.third == GemType.FROZEN }.take(2).map { it.first to it.second }
        val mid = size / 2
        val bombs = if (mid to mid !in obstacles.toSet()) listOf(Triple(mid, mid, 14)) else emptyList()
        val coins = listOf(0 to mid, (size - 1) to mid).filter { it !in obstacles.toSet() }
        val target = (9000 + rng.nextInt(0, 5) * 1500)

        return LevelConfig(
            levelId = 0,
            title = "Reto Diario · ${realm.label}",
            description = "Alcanza $target pts en 42 mov. y gana +150 monedas.",
            rows = size,
            cols = size,
            targetScore = target,
            maxMoves = 42,
            initialObstacles = obstacles,
            initialGems = gems,
            star1Score = (target * 0.40).roundToInt(),
            star2Score = (target * 0.72).roundToInt(),
            star3Score = target,
            chapter = 1,
            difficultyLabel = "Diario",
            gemGoal = primary to 8,
            doubleIceCoords = doubleIce,
            coinCoords = coins,
            bombCoords = bombs,
            isDailyChallenge = true,
            dailyRealm = realm
        )
    }

    private fun buildObstaclePattern(size: Int, pattern: Int, maxCount: Int): List<Pair<Int, Int>> {
        val last = size - 1
        val mid = size / 2
        val candidates: List<Pair<Int, Int>> = when (pattern) {
            // 0: Twin corners + outer anchors
            0 -> listOf(
                0 to 0, 0 to last, last to 0, last to last,
                1 to 1, 1 to (last - 1), (last - 1) to 1, (last - 1) to (last - 1),
                0 to mid, last to mid, mid to 0, mid to last,
                2 to mid, (last - 2) to mid
            )
            // 1: Symmetric diamond ring
            1 -> listOf(
                1 to mid, (last - 1) to mid, mid to 1, mid to (last - 1),
                2 to 2, 2 to (last - 2), (last - 2) to 2, (last - 2) to (last - 2),
                0 to 2, 0 to (last - 2), last to 2, last to (last - 2),
                2 to 0, (last - 2) to 0
            )
            // 2: Split pillars
            2 -> listOf(
                1 to 2, 1 to (last - 2), (last - 1) to 2, (last - 1) to (last - 2),
                3 to 1, 3 to (last - 1), (last - 3) to 1, (last - 3) to (last - 1),
                mid to 3, mid to (last - 3), 0 to 1, last to (last - 1),
                0 to (last - 1), last to 1
            )
            // 3: Diagonal fortress
            3 -> listOf(
                0 to 0, 1 to 1, last to last, (last - 1) to (last - 1),
                0 to last, 1 to (last - 1), last to 0, (last - 1) to 1,
                2 to mid, (last - 2) to mid, mid to 2, mid to (last - 2),
                3 to 3, (last - 3) to (last - 3)
            )
            // 4: Outer gate
            4 -> listOf(
                0 to 2, 0 to (last - 2), last to 2, last to (last - 2),
                2 to 0, (last - 2) to 0, 2 to last, (last - 2) to last,
                3 to 3, (last - 3) to (last - 3), 3 to (last - 3), (last - 3) to 3,
                1 to mid, (last - 1) to mid
            )
            // 5: Offset tactical scatter
            5 -> listOf(
                1 to 1, 2 to (last - 2), (last - 2) to 2, (last - 1) to (last - 1),
                0 to 3, last to (last - 3), 3 to 0, (last - 3) to last,
                2 to 3, (last - 2) to (last - 3), 3 to (last - 2), (last - 3) to 2,
                1 to (last - 1), (last - 1) to 1
            )
            // 6: Castle battlements (top & bottom notched walls)
            6 -> listOf(
                0 to 1, 0 to 3, 0 to (last - 1), last to 1, last to (last - 3), last to (last - 1),
                2 to 0, 2 to last, (last - 2) to 0, (last - 2) to last,
                mid to 2, mid to (last - 2), 1 to mid, (last - 1) to mid
            )
            // 7: Cross sanctum
            7 -> listOf(
                mid - 1 to 2, mid to 2, mid - 1 to (last - 2), mid to (last - 2),
                2 to mid - 1, 2 to mid, (last - 2) to mid - 1, (last - 2) to mid,
                0 to 0, last to last, 0 to last, last to 0,
                1 to 1, (last - 1) to (last - 1)
            )
            // 8: Hourglass chambers
            8 -> listOf(
                1 to 0, 1 to 1, 1 to (last - 1), 1 to last,
                (last - 1) to 0, (last - 1) to 1, (last - 1) to (last - 1), (last - 1) to last,
                mid to 2, mid to (last - 2), 3 to 3, (last - 3) to (last - 3),
                0 to mid, last to mid
            )
            // 9: Twin floating islands
            9 -> listOf(
                2 to 1, 2 to 2, (last - 2) to (last - 2), (last - 2) to (last - 1),
                1 to 2, (last - 1) to (last - 2),
                2 to (last - 1), (last - 2) to 1,
                0 to mid, last to mid, mid to 0, mid to last,
                3 to 0, (last - 3) to last
            )
            // 10: Hollow frame corners
            10 -> listOf(
                0 to 1, 1 to 0, 0 to (last - 1), 1 to last,
                (last - 1) to 0, last to 1, (last - 1) to last, last to (last - 1),
                3 to 3, 3 to (last - 3), (last - 3) to 3, (last - 3) to (last - 3),
                2 to mid, (last - 2) to mid
            )
            // 11: Zig-zag corridors
            else -> listOf(
                1 to 1, 1 to 3, 3 to 2, 3 to (last - 2),
                (last - 3) to 2, (last - 3) to (last - 2), (last - 1) to (last - 3), (last - 1) to (last - 1),
                0 to (last - 1), last to 1, 2 to last, (last - 2) to 0,
                mid to 0, mid to last
            )
        }
        return candidates
            .distinct()
            .filter { (r, c) -> r in 0 until size && c in 0 until size }
            .take(maxCount)
    }

    private fun buildGemPattern(
        size: Int,
        pattern: Int,
        obstacles: Set<Pair<Int, Int>>,
        primary: GemType,
        secondary: GemType,
        targetCount: Int
    ): List<Triple<Int, Int, GemType>> {
        val last = size - 1
        val mid = size / 2
        val candidates: List<Triple<Int, Int, GemType>> = when (pattern) {
            // 0: Center crystal heart
            0 -> listOf(
                Triple(mid - 1, mid - 1, primary), Triple(mid - 1, mid, secondary),
                Triple(mid, mid - 1, secondary), Triple(mid, mid, primary),
                Triple(1, mid, primary), Triple(last - 1, mid, primary),
                Triple(mid, 1, secondary), Triple(mid, last - 1, secondary)
            )
            // 1: Four corner vaults
            1 -> listOf(
                Triple(0, 0, primary), Triple(0, last, primary),
                Triple(last, 0, primary), Triple(last, last, primary),
                Triple(1, 1, secondary), Triple(1, last - 1, secondary),
                Triple(last - 1, 1, secondary), Triple(last - 1, last - 1, secondary)
            )
            // 2: Royal cross
            2 -> listOf(
                Triple(1, mid, primary), Triple(2, mid, secondary),
                Triple(last - 2, mid, secondary), Triple(last - 1, mid, primary),
                Triple(mid, 1, primary), Triple(mid, 2, secondary),
                Triple(mid, last - 2, secondary), Triple(mid, last - 1, primary)
            )
            // 3: Dual diagonals
            3 -> listOf(
                Triple(1, 1, primary), Triple(2, 2, secondary),
                Triple(last - 2, last - 2, secondary), Triple(last - 1, last - 1, primary),
                Triple(1, last - 1, primary), Triple(2, last - 2, secondary),
                Triple(last - 2, 2, secondary), Triple(last - 1, 1, primary)
            )
            // 4: Staircase ribbon
            4 -> listOf(
                Triple(0, 1, primary), Triple(1, 2, secondary), Triple(2, 3, primary), Triple(3, 4, secondary),
                Triple(last, last - 1, primary), Triple(last - 1, last - 2, secondary),
                Triple(last - 2, last - 3, primary), Triple(last - 3, last - 4, secondary)
            )
            // 5: Scattered jewel mine
            else -> listOf(
                Triple(1, 2, primary), Triple(1, last - 2, secondary),
                Triple(3, 1, secondary), Triple(3, last - 1, primary),
                Triple(last - 3, 1, primary), Triple(last - 3, last - 1, secondary),
                Triple(last - 1, 2, secondary), Triple(last - 1, last - 2, primary)
            )
        }
        return candidates
            .distinctBy { it.first to it.second }
            .filter { (r, c, _) -> r in 0 until size && c in 0 until size && (r to c) !in obstacles }
            .take(targetCount)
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
