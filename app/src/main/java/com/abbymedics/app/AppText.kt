package com.abbymedics.app

import android.content.Context
import androidx.compose.foundation.text.InlineTextContent
import androidx.compose.material3.Text as MaterialText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.sp
import java.util.Locale

internal enum class AppLanguage {
    ENGLISH,
    SWAHILI
}

internal object AppLanguagePreferences {
    private const val PREFS_NAME = "abby_medics_settings"
    private const val LANGUAGE_KEY = "app_language"
    private const val WELCOME_COMPLETED_KEY = "welcome_completed"

    fun load(context: Context): AppLanguage {
        val saved = context.applicationContext
            .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(LANGUAGE_KEY, AppLanguage.ENGLISH.name)
        return runCatching { AppLanguage.valueOf(saved ?: AppLanguage.ENGLISH.name) }
            .getOrDefault(AppLanguage.ENGLISH)
    }

    fun save(context: Context, language: AppLanguage) {
        context.applicationContext
            .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(LANGUAGE_KEY, language.name)
            .apply()
    }

    fun hasCompletedWelcome(context: Context): Boolean = context.applicationContext
        .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        .getBoolean(WELCOME_COMPLETED_KEY, false)

    fun markWelcomeCompleted(context: Context) {
        context.applicationContext
            .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(WELCOME_COMPLETED_KEY, true)
            .apply()
    }
}

internal val LocalAppLanguage = compositionLocalOf { AppLanguage.ENGLISH }

private val swahiliText = mapOf(
    "Home" to "Nyumbani",
    "Medicines" to "Dawa",
    "History" to "Historia",
    "Profile" to "Wasifu",
    "Understand. Remember. Complete." to "Elewa. Kumbuka. Kamilisha.",
    "A simple place to follow a medication plan." to "Mahali rahisi pa kufuatilia mpango wa dawa.",
    "Get started" to "Anza",
    "Today's overview" to "Muhtasari wa leo",
    "Your medication activity at a glance." to "Muhtasari wa shughuli za dawa zako.",
    "Next unrecorded slot" to "Muda unaofuata wa dozi",
    "Later today" to "Baadaye leo",
    "Past unrecorded slots" to "Nyakati za dozi zilizopita",
    "Scheduled time passed • no entry yet" to "Muda uliopangwa umepita • bado haijachukuliwa",
    "Today's unrecorded slots" to "Nyakati za dozi za leo",
    "No slots are configured for today's active plans." to "Hakuna nyakati zilizowekwa kwa mipango inayotumika leo.",
    "Next 7 days — Medication schedule" to "Ratiba ya siku 7 zijazo",
    "Counts future unrecorded times." to "Huhesabu nyakati za dozi zijazo.",
    "Schedule preview from your saved plans." to "Muhtasari wa ratiba kutoka mipango yako iliyohifadhiwa.",
    "No slots scheduled" to "Hakuna nyakati zilizopangwa",
    "Today's slots all have saved entries." to "Nyakati zote za leo zimekamilika.",
    "No later slots remain today. Past unrecorded slots are listed below." to "Hakuna dozi nyingine leo. Nyakati zilizopita zimeorodheshwa hapa chini.",
    "Today's adherence progress" to "Maendeleo ya matumizi ya dawa leo",
    "%1\$d of %2\$d active entries recorded" to "Dozi %1\$d kati ya %2\$d zimekamilika",
    "Counts include only the times in active plans." to "Inajumuisha nyakati katika mipango inayotumika pekee.",
    "No active medication plans" to "Hakuna mipango inayotumika",
    "Add a medication plan in Medicines to explore the tracker." to "Ongeza mpango kwenye Dawa ili kuanza kufuatilia.",
    "Manage Plans" to "Dhibiti Mipango",
    "Manage medication plans" to "Dhibiti mipango ya dawa",
    "TODAY'S PLAN" to "MPANGO WA LEO",
    "CURRENT PLAN" to "MPANGO WA SASA",
    "UPCOMING PLAN" to "MPANGO UJAO",
    "COMPLETED PLAN" to "MPANGO ULIOKAMILIKA",
    "Remove entry?" to "Uondoe rekodi hii?",
    "Remove entry" to "Ondoa rekodi",
    "Keep entry" to "Hifadhi rekodi",
    "Recorded at %1\$s" to "Imehifadhiwa saa %1\$s",
    "Not recorded yet" to "Bado haijachukuliwa",
    "Mark taken" to "Weka kuwa imetumika",
    "Record not taken" to "Rekodi kuwa haijatumika",
    "Remind me in 5 minutes" to "Nikumbushe baada ya dakika 5",
    "Remind me later" to "Nikumbushe baadaye",
    "Choose when to receive the next reminder." to "Chagua wakati wa kupokea kikumbusho kinachofuata.",
    "5 minutes" to "Dakika 5",
    "10 minutes" to "Dakika 10",
    "15 minutes" to "Dakika 15",
    "30 minutes" to "Dakika 30",
    "45 minutes" to "Dakika 45",
    "60 minutes" to "Dakika 60",
    "Reminder scheduled." to "Kikumbusho kimepangwa.",
    "Dose recorded in local history." to "Dozi imerekodiwa.",
    "Couldn't take it" to "Sikuweza kutumia dozi hii",
    "Outcome saved as not taken." to "Matokeo yamehifadhiwa kuwa haikutumika.",
    "Slot saved as skipped." to "Muda umehifadhiwa kuwa umerukwa.",
    "The dose could not be updated. Open the app to check." to "Dozi haikuweza kusasishwa. Fungua programu uangalie.",
    "Reminder set for 5 minutes." to "Kikumbusho kimepangwa baada ya dakika 5.",
    "Marked taken" to "Imerekodiwa kuwa imetumika",
    "Marked not taken" to "Imerekodiwa kuwa haijatumika",
    "Marked skipped" to "Imewekewa alama kuwa imerukwa",
    "Skip this dose" to "Ruka dozi hii",
    "Skip this slot" to "Ruka dozi hii",
    "Save as skipped" to "Hifadhi kuwa imerukwa",
    "Taken" to "Imetumika",
    "Not taken" to "Haijatumika",
    "Skipped" to "Imerukwa",
    "Skipped only" to "Zilizorukwa pekee",
    "This day's outcomes" to "Matokeo ya siku hii",
    "Undo" to "Tendua",
    "Medication plans" to "Mipango ya dawa",
    "Add a medication plan" to "Ongeza mpango wa dawa",
    "Edit medication plan" to "Hariri mpango wa dawa",
    "Medication name" to "Jina la dawa",
    "Dosage Amount" to "Kiasi cha dozi",
    "Dosage Form" to "Aina ya dawa",
    "Administration Route" to "Njia ya matumizi",
    "Dose Schedule Times" to "Nyakati za dozi",
    "Course activity" to "Shughuli za kozi",
    "Entries recorded" to "Rekodi zilizowekwa",
    "No entry" to "Hakuna rekodi",
    "Active Patient Plan" to "Mpango wa dawa wa mgonjwa",
    "Every day" to "Kila siku",
    "Save changes" to "Hifadhi mabadiliko",
    "Cancel editing" to "Ghairi uhariri",
    "Hide archived" to "Ficha zilizowekwa kwenye kumbukumbu",
    "Show archived" to "Onyesha zilizowekwa kwenye kumbukumbu",
    "Archived" to "Imewekwa kwenye kumbukumbu",
    "Edit" to "Hariri",
    "Restore" to "Rejesha",
    "Archive" to "Weka kwenye kumbukumbu",
    "Weekly history" to "Historia ya wiki",
    "All plans" to "Mipango yote",
    "Filter plans" to "Chuja mipango ya dawa",
    "All unarchived plans" to "Mipango yote ya sasa",
    "Current courses" to "Kozi zinazoendelea",
    "Upcoming courses" to "Kozi zijazo",
    "Completed courses" to "Kozi zilizokamilika",
    "Archived plans" to "Mipango iliyowekwa kwenye kumbukumbu",
    "Search by plan name or strength" to "Tafuta kwa jina la mpango au nguvu ya dawa",
    "Show outcomes" to "Onyesha matokeo",
    "All outcomes" to "Matokeo yote",
    "Taken only" to "Zilizotumika pekee",
    "Not taken only" to "Zisizotumika pekee",
    "Search history" to "Tafuta kwenye historia",
    "Search by medicine name or time" to "Tafuta kwa jina la dawa au muda",
    "This week" to "Wiki hii",
    "Past week" to "Wiki iliyopita",
    "‹ Previous" to "‹ Iliyotangulia",
    "Next ›" to "Ijayo ›",
    "Clear history" to "Futa historia ya dozi",
    "Clear dose history?" to "Ufute historia ya dozi?",
    "Dose history cleared." to "Historia ya dozi imefutwa."
)

internal fun localizedText(language: AppLanguage, englishText: String): String {
    if (language == AppLanguage.ENGLISH) return englishText
    return swahiliText[englishText] ?: englishText
}

@Composable
internal fun Text(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = Color.Unspecified,
    fontSize: TextUnit = TextUnit.Unspecified,
    fontStyle: FontStyle? = null,
    fontWeight: FontWeight? = null,
    fontFamily: FontFamily? = null,
    letterSpacing: TextUnit = TextUnit.Unspecified,
    textDecoration: TextDecoration? = null,
    textAlign: TextAlign? = null,
    lineHeight: TextUnit = TextUnit.Unspecified,
    overflow: TextOverflow = TextOverflow.Clip,
    softWrap: Boolean = true,
    maxLines: Int = Int.MAX_VALUE,
    minLines: Int = 1,
    onTextLayout: ((TextLayoutResult) -> Unit)? = null,
    style: TextStyle = TextStyle.Default
) {
    val language = LocalAppLanguage.current
    val translated = localizedText(language, text)
    MaterialText(
        text = translated,
        modifier = modifier,
        color = color,
        fontSize = fontSize,
        fontStyle = fontStyle,
        fontWeight = fontWeight,
        fontFamily = fontFamily,
        letterSpacing = letterSpacing,
        textDecoration = textDecoration,
        textAlign = textAlign,
        lineHeight = lineHeight,
        overflow = overflow,
        softWrap = softWrap,
        maxLines = maxLines,
        minLines = minLines,
        onTextLayout = onTextLayout,
        style = style
    )
}
