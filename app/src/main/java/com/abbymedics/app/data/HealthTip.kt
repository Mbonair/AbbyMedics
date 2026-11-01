package com.abbymedics.app.data

data class HealthTip(
    val id: String,
    val title: String,
    val category: String, // e.g. "Hydration", "Nutrition", "Sleep", "Fitness", "Mental Well-being"
    val shortSummary: String,
    val keyPoints: List<String>,
    val sourceName: String,
    val sourceUrl: String,
    val reviewedAt: String,
    val dateKey: String
)
