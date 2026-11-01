package com.abbymedics.app.data

import android.content.Context
import org.json.JSONObject

internal data class StgQuickReferenceChapter(
    val number: Int,
    val title: String,
    val startPage: Int,
    val endPage: Int,
    val entryCount: Int
)

internal data class StgQuickReferencePage(
    val number: Int,
    val chapterNumber: Int?,
    val chapterTitle: String,
    val text: String
)

internal data class StgQuickReferenceCatalog(
    val title: String,
    val edition: String,
    val publisher: String,
    val sourceFile: String,
    val pageCount: Int,
    val chapterCount: Int,
    val entryCount: Int,
    val safetyNotice: String,
    val chapters: List<StgQuickReferenceChapter>,
    val pages: List<StgQuickReferencePage>
)

internal object StgQuickReferenceRepository {
    private const val INDEX_ASSET =
        "stg/stg_nemlit_2026_quick_reference_index.json"

    @Volatile
    private var cachedCatalog: StgQuickReferenceCatalog? = null

    fun load(context: Context): StgQuickReferenceCatalog {
        cachedCatalog?.let { return it }
        return synchronized(this) {
            cachedCatalog ?: parseCatalog(context).also { cachedCatalog = it }
        }
    }

    private fun parseCatalog(context: Context): StgQuickReferenceCatalog {
        val jsonText = context.assets.open(INDEX_ASSET).bufferedReader(Charsets.UTF_8).use {
            it.readText()
        }
        val root = JSONObject(jsonText)
        val chaptersJson = root.getJSONArray("chapters")
        val chapters = (0 until chaptersJson.length()).map { index ->
            val chapter = chaptersJson.getJSONObject(index)
            StgQuickReferenceChapter(
                number = chapter.getInt("number"),
                title = chapter.getString("title"),
                startPage = chapter.getInt("startPage"),
                endPage = chapter.getInt("endPage"),
                entryCount = chapter.getInt("entryCount")
            )
        }
        val pagesJson = root.getJSONArray("pages")
        val pages = (0 until pagesJson.length()).map { index ->
            val page = pagesJson.getJSONObject(index)
            val pageNumber = page.getInt("number")
            val chapter = chapters.firstOrNull {
                pageNumber in it.startPage..it.endPage
            }
            StgQuickReferencePage(
                number = pageNumber,
                chapterNumber = chapter?.number,
                chapterTitle = chapter?.title ?: "Using this reference",
                text = page.getString("text")
            )
        }

        return StgQuickReferenceCatalog(
            title = root.getString("title"),
            edition = root.getString("edition"),
            publisher = root.getString("publisher"),
            sourceFile = root.getString("sourceFile"),
            pageCount = root.getInt("pageCount"),
            chapterCount = root.getInt("chapterCount"),
            entryCount = root.getInt("entryCount"),
            safetyNotice = root.getString("safetyNotice"),
            chapters = chapters,
            pages = pages
        )
    }
}