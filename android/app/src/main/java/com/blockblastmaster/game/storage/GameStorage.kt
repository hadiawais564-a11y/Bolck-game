package com.blockblastmaster.game.storage

import android.content.Context
import com.blockblastmaster.game.engine.BlockColor
import com.blockblastmaster.game.engine.GRID_SIZE
import com.blockblastmaster.game.engine.GameEngine
import com.blockblastmaster.game.engine.TRAY_SIZE
import com.blockblastmaster.game.engine.TrayPiece
import org.json.JSONArray
import org.json.JSONObject

data class SavedGameSession(
    val board: List<List<BlockColor?>>,
    val tray: List<TrayPiece?>,
    val score: Int,
    val combo: Int,
    val linesClearedTotal: Int,
    val bestCombo: Int
)

class GameStorage(context: Context) {
    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun loadHighScore(): Int = prefs.getInt(KEY_HIGH_SCORE, 0).coerceAtLeast(0)

    fun saveHighScore(score: Int) {
        if (score > loadHighScore()) {
            prefs.edit().putInt(KEY_HIGH_SCORE, score).apply()
        }
    }

    fun loadSoundEnabled(): Boolean = prefs.getBoolean(KEY_SOUND_ENABLED, true)

    fun saveSoundEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_SOUND_ENABLED, enabled).apply()
    }

    fun loadMusicEnabled(): Boolean = prefs.getBoolean(KEY_MUSIC_ENABLED, true)

    fun saveMusicEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_MUSIC_ENABLED, enabled).apply()
    }

    fun saveSession(session: SavedGameSession) {
        try {
            val root = JSONObject().apply {
                put("score", session.score)
                put("combo", session.combo)
                put("linesClearedTotal", session.linesClearedTotal)
                put("bestCombo", session.bestCombo)

                val boardArr = JSONArray()
                for (row in session.board) {
                    val rowArr = JSONArray()
                    for (cell in row) {
                        rowArr.put(cell?.name ?: JSONObject.NULL)
                    }
                    boardArr.put(rowArr)
                }
                put("board", boardArr)

                val trayArr = JSONArray()
                for (piece in session.tray) {
                    if (piece == null) {
                        trayArr.put(JSONObject.NULL)
                    } else {
                        val obj = JSONObject().apply {
                            put("instanceId", piece.instanceId)
                            put("shapeId", piece.shape.id)
                            put("color", piece.shape.color.name)
                        }
                        trayArr.put(obj)
                    }
                }
                put("tray", trayArr)
            }
            prefs.edit().putString(KEY_SAVED_SESSION, root.toString()).apply()
        } catch (_: Exception) {
            // Ignore malformed serialization gracefully
        }
    }

    fun loadSession(): SavedGameSession? {
        val raw = prefs.getString(KEY_SAVED_SESSION, null) ?: return null
        return try {
            val root = JSONObject(raw)
            val boardArr = root.getJSONArray("board")
            if (boardArr.length() != GRID_SIZE) return null

            val board = List(GRID_SIZE) { r ->
                val rowArr = boardArr.getJSONArray(r)
                if (rowArr.length() != GRID_SIZE) return null
                List(GRID_SIZE) { c ->
                    if (rowArr.isNull(c)) null else BlockColor.valueOf(rowArr.getString(c))
                }
            }

            val trayArr = root.getJSONArray("tray")
            if (trayArr.length() != TRAY_SIZE) return null
            val shapeMap = GameEngine.shapeCatalog.associateBy { it.id }

            val tray = List(TRAY_SIZE) { idx ->
                if (trayArr.isNull(idx)) {
                    null
                } else {
                    val obj = trayArr.getJSONObject(idx)
                    val shape = shapeMap[obj.getString("shapeId")] ?: return null
                    val color = BlockColor.valueOf(obj.getString("color"))
                    TrayPiece(
                        instanceId = obj.getString("instanceId"),
                        shape = shape.copy(color = color)
                    )
                }
            }

            SavedGameSession(
                board = board,
                tray = tray,
                score = root.getInt("score"),
                combo = root.getInt("combo"),
                linesClearedTotal = root.optInt("linesClearedTotal", 0),
                bestCombo = root.optInt("bestCombo", 1)
            )
        } catch (_: Exception) {
            null
        }
    }

    fun clearSession() {
        prefs.edit().remove(KEY_SAVED_SESSION).apply()
    }

    companion object {
        private const val PREFS_NAME = "block_blast_master_prefs"
        private const val KEY_HIGH_SCORE = "high_score"
        private const val KEY_SOUND_ENABLED = "sound_enabled"
        private const val KEY_MUSIC_ENABLED = "music_enabled"
        private const val KEY_SAVED_SESSION = "saved_session"
    }
}
