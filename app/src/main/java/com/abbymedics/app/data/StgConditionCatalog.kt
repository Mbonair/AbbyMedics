package com.abbymedics.app.data

import android.content.Context
import org.json.JSONObject

internal data class StgConditionTopic(
    val code: String,
    val title: String,
    val chapterNumber: Int,
    val chapterTitle: String,
    val printedPage: Int,
    val pdfPage: Int
)

internal object StgConditionCatalog {
    private const val INDEX_ASSET = "stg/stg_conditions_index.json"

    @Volatile
    private var cachedTopics: List<StgConditionTopic>? = null

    fun load(context: Context): List<StgConditionTopic> {
        cachedTopics?.let { return it }
        return synchronized(this) {
            cachedTopics ?: parseTopics(context).also { cachedTopics = it }
        }
    }

    private fun parseTopics(context: Context): List<StgConditionTopic> {
        val jsonText = context.assets.open(INDEX_ASSET).bufferedReader(Charsets.UTF_8).use {
            it.readText()
        }
        val topicsJson = JSONObject(jsonText).getJSONArray("topics")
        return (0 until topicsJson.length()).map { index ->
            val topic = topicsJson.getJSONObject(index)
            StgConditionTopic(
                code = topic.getString("code"),
                title = topic.getString("title"),
                chapterNumber = topic.getInt("chapterNumber"),
                chapterTitle = topic.getString("chapterTitle"),
                printedPage = topic.getInt("printedPage"),
                pdfPage = topic.getInt("pdfPage")
            )
        }
    }
}
