package com.jfajen.tablacue.storage

import android.content.Context
import com.jfajen.tablacue.core.model.Tempo
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

/**
 * Simple JSON file storage for the current solo's tempos.
 *
 * Storage format:
 * ```json
 * {
 *   "tempos": [
 *     {"bpm": 70, "label": "Peshkar"},
 *     {"bpm": 85, "label": "Kaida"}
 *   ]
 * }
 * ```
 */
object SoloStorage {
    private const val FILENAME = "solo.json"

    /**
     * Default tempos used on first launch or if file is missing/corrupt.
     */
    val DEFAULT_TEMPOS = listOf(
        Tempo(bpm = 70, label = "Peshkar"),
        Tempo(bpm = 85, label = "Kaida"),
        Tempo(bpm = 110, label = "Rela"),
        Tempo(bpm = 170, label = "Tihai")
    )

    /**
     * Save tempos to JSON file.
     */
    fun save(context: Context, tempos: List<Tempo>) {
        val json = JSONObject().apply {
            put("tempos", JSONArray().apply {
                tempos.forEach { tempo ->
                    put(JSONObject().apply {
                        put("bpm", tempo.bpm)
                        put("label", tempo.label)
                    })
                }
            })
        }
        getFile(context).writeText(json.toString(2))
    }

    /**
     * Load tempos from JSON file.
     * Returns default tempos if file is missing or corrupt.
     */
    fun load(context: Context): List<Tempo> {
        val file = getFile(context)
        if (!file.exists()) {
            return DEFAULT_TEMPOS
        }

        return try {
            val json = JSONObject(file.readText())
            val temposArray = json.getJSONArray("tempos")
            (0 until temposArray.length()).map { i ->
                val tempoJson = temposArray.getJSONObject(i)
                Tempo(
                    bpm = tempoJson.getInt("bpm"),
                    label = tempoJson.optString("label", "")
                )
            }.ifEmpty { DEFAULT_TEMPOS }
        } catch (e: Exception) {
            // Corrupt file - return defaults
            DEFAULT_TEMPOS
        }
    }

    private fun getFile(context: Context): File {
        return File(context.filesDir, FILENAME)
    }
}
