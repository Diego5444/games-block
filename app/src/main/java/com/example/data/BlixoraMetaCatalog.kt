package com.example.data

import com.example.model.BlockPiece
import com.example.model.BoardCell
import com.example.model.GameMode
import com.example.model.GemType
import com.example.model.LocalGameData
import com.example.model.MissionDef
import com.example.model.PowerUpType
import org.json.JSONArray
import org.json.JSONObject

data class DailyRewardTier(
    val day: Int,
    val coins: Int,
    val bonusPowerUp: PowerUpType? = null,
    val bonusCount: Int = 0
)

data class SavedMatchData(
    val modeType: String, // "CLASSIC", "ADVENTURE", "DAILY"
    val levelId: Int,
    val epochDay: Long,
    val score: Int,
    val comboStreak: Int,
    val movesLeft: Int?,
    val gemGoalCollected: Int,
    val board: List<List<BoardCell>>,
    val trayPieces: List<BlockPiece?>,
    val holdPiece: BlockPiece?
)

object BlixoraMetaCatalog {

    fun currentEpochDay(): Long = System.currentTimeMillis() / 86_400_000L

    val dailyRewardLadder: List<DailyRewardTier> = listOf(
        DailyRewardTier(1, coins = 60),
        DailyRewardTier(2, coins = 90, bonusPowerUp = PowerUpType.REROLL, bonusCount = 1),
        DailyRewardTier(3, coins = 120, bonusPowerUp = PowerUpType.HAMMER, bonusCount = 1),
        DailyRewardTier(4, coins = 160),
        DailyRewardTier(5, coins = 200, bonusPowerUp = PowerUpType.ROW_RAY, bonusCount = 1),
        DailyRewardTier(6, coins = 260, bonusPowerUp = PowerUpType.BOMB, bonusCount = 1),
        DailyRewardTier(7, coins = 400, bonusPowerUp = PowerUpType.BOMB, bonusCount = 2)
    )

    val missions: List<MissionDef> = listOf(
        MissionDef("first_lines", "Primeros Conjuros", "Limpia 5 líneas en total", 5, 80),
        MissionDef("line_master", "Tormenta Arcana", "Limpia 40 líneas en total", 40, 180),
        MissionDef("combo_x3", "Racha Eléctrica", "Alcanza un combo x3 o mayor", 3, 120),
        MissionDef("combo_x5", "Hechicero Supremo", "Alcanza un combo x5 o mayor", 5, 240),
        MissionDef("play_5", "Aprendiz Constante", "Juega 5 partidas", 5, 90),
        MissionDef("stars_15", "Cazador de Estrellas", "Reúne 15 estrellas en Aventura", 15, 160),
        MissionDef("stars_45", "Señor de los Reinos", "Reúne 45 estrellas en Aventura", 45, 320),
        MissionDef("coins_250", "Tesoro del Gatico", "Recoge o gana 250 monedas", 250, 120),
        MissionDef("ice_12", "Rompehielos", "Rompe 12 bloques de hielo", 12, 150),
        MissionDef("powerups_5", "Alquimista Táctico", "Usa 5 potenciadores en partida", 5, 140),
        MissionDef("gems_60", "Joyero Real", "Despeja 60 gemas objetivo", 60, 160),
        MissionDef("bombs_3", "Artificiero Lunar", "Desactiva 3 bombas con cuenta", 3, 200)
    )

    fun missionProgress(mission: MissionDef, snap: LocalGameData): Int = when (mission.id) {
        "first_lines", "line_master" -> snap.totalLinesCleared
        "combo_x3", "combo_x5" -> snap.maxComboStreak
        "play_5" -> snap.gamesPlayed
        "stars_15", "stars_45" -> snap.totalStarsEarned
        "coins_250" -> snap.totalCoinsCollected
        "ice_12" -> snap.totalIceBroken
        "powerups_5" -> snap.totalPowerUpsUsed
        "gems_60" -> snap.totalGemsCollected
        "bombs_3" -> snap.totalBombsDefused
        else -> 0
    }

    fun hasClaimableMission(snap: LocalGameData): Boolean = missions.any { m ->
        m.id !in snap.claimedMissions && missionProgress(m, snap) >= m.target
    }

    fun canClaimDailyReward(snap: LocalGameData, today: Long = currentEpochDay()): Boolean =
        snap.lastDailyClaimEpochDay < today

    fun nextDailyRewardTier(snap: LocalGameData, today: Long = currentEpochDay()): DailyRewardTier {
        val nextStreak = if (snap.lastDailyClaimEpochDay == today - 1) {
            (snap.dailyStreakDay % 7) + 1
        } else {
            1
        }
        return dailyRewardLadder[(nextStreak - 1).coerceIn(0, 6)]
    }

    fun serializeMatch(
        mode: GameMode,
        score: Int,
        comboStreak: Int,
        movesLeft: Int?,
        gemGoalCollected: Int,
        board: List<List<BoardCell>>,
        trayPieces: List<BlockPiece?>,
        holdPiece: BlockPiece?
    ): String {
        val root = JSONObject()
        val (modeType, lvlId, day) = when (mode) {
            is GameMode.Classic -> Triple("CLASSIC", 0, 0L)
            is GameMode.Adventure -> Triple("ADVENTURE", mode.levelId, 0L)
            is GameMode.DailyChallenge -> Triple("DAILY", 0, mode.epochDay)
        }
        root.put("modeType", modeType)
        root.put("levelId", lvlId)
        root.put("epochDay", day)
        root.put("score", score)
        root.put("comboStreak", comboStreak)
        root.put("hasMovesLeft", movesLeft != null)
        root.put("movesLeft", movesLeft ?: 0)
        root.put("gemGoalCollected", gemGoalCollected)

        val rowsArr = JSONArray()
        for (row in board) {
            val colsArr = JSONArray()
            for (cell in row) {
                val cObj = JSONObject()
                cObj.put("o", cell.occupied)
                cObj.put("g", cell.gemType?.name ?: "")
                cObj.put("ob", cell.isObstacle)
                cObj.put("tg", cell.isTargetGoal)
                cObj.put("il", cell.iceLayers)
                cObj.put("hc", cell.hasCoin)
                cObj.put("bc", cell.bombCountdown ?: -1)
                colsArr.put(cObj)
            }
            rowsArr.put(colsArr)
        }
        root.put("board", rowsArr)

        val trayArr = JSONArray()
        for (p in trayPieces) {
            trayArr.put(if (p != null) encodePiece(p) else JSONObject.NULL)
        }
        root.put("tray", trayArr)
        root.put("hold", if (holdPiece != null) encodePiece(holdPiece) else JSONObject.NULL)
        return root.toString()
    }

    fun deserializeMatch(raw: String): SavedMatchData? {
        if (raw.isBlank()) return null
        return try {
            val root = JSONObject(raw)
            val modeType = root.optString("modeType", "CLASSIC")
            val levelId = root.optInt("levelId", 0)
            val epochDay = root.optLong("epochDay", 0L)
            val score = root.optInt("score", 0)
            val comboStreak = root.optInt("comboStreak", 0)
            val movesLeft = if (root.optBoolean("hasMovesLeft", false)) root.optInt("movesLeft", 0) else null
            val gemGoalCollected = root.optInt("gemGoalCollected", 0)

            val rowsArr = root.getJSONArray("board")
            val board = List(rowsArr.length()) { r ->
                val colsArr = rowsArr.getJSONArray(r)
                List(colsArr.length()) { c ->
                    val cObj = colsArr.getJSONObject(c)
                    val gName = cObj.optString("g", "")
                    val gem = GemType.entries.firstOrNull { it.name == gName }
                    val bc = cObj.optInt("bc", -1)
                    BoardCell(
                        occupied = cObj.optBoolean("o", false),
                        gemType = gem,
                        isObstacle = cObj.optBoolean("ob", false),
                        isTargetGoal = cObj.optBoolean("tg", false),
                        iceLayers = cObj.optInt("il", 0),
                        hasCoin = cObj.optBoolean("hc", false),
                        bombCountdown = if (bc >= 0) bc else null
                    )
                }
            }

            val trayArr = root.getJSONArray("tray")
            val tray = List(trayArr.length()) { i ->
                if (trayArr.isNull(i)) null else decodePiece(trayArr.getJSONObject(i))
            }
            val holdObj = root.optJSONObject("hold")
            val hold = if (holdObj != null) decodePiece(holdObj) else null

            SavedMatchData(
                modeType = modeType,
                levelId = levelId,
                epochDay = epochDay,
                score = score,
                comboStreak = comboStreak,
                movesLeft = movesLeft,
                gemGoalCollected = gemGoalCollected,
                board = board,
                trayPieces = tray,
                holdPiece = hold
            )
        } catch (_: Exception) {
            null
        }
    }

    private fun encodePiece(piece: BlockPiece): JSONObject {
        val obj = JSONObject()
        obj.put("id", piece.id)
        obj.put("g", piece.gemType.name)
        val mArr = JSONArray()
        for (row in piece.matrix) {
            val rArr = JSONArray()
            for (v in row) rArr.put(v)
            mArr.put(rArr)
        }
        obj.put("m", mArr)
        return obj
    }

    private fun decodePiece(obj: JSONObject): BlockPiece {
        val gem = GemType.entries.firstOrNull { it.name == obj.optString("g") } ?: GemType.RUBY
        val mArr = obj.getJSONArray("m")
        val matrix = List(mArr.length()) { r ->
            val rArr = mArr.getJSONArray(r)
            List(rArr.length()) { c -> rArr.optBoolean(c, false) }
        }
        return BlockPiece(
            id = obj.optString("id").ifBlank { java.util.UUID.randomUUID().toString() },
            matrix = matrix,
            gemType = gem
        )
    }
}
