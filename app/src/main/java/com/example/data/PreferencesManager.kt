package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "raqim_settings")

data class AppPreferences(
    val activeSchoolId: Long = 1L,
    val useArabicNumerals: Boolean = true,
    val paperTintHex: String = "#0F5C4D",
    val skipBlankPages: Boolean = true,
    val compressedPdf: Boolean = true,
    val pageRangeText: String = "الكل",
    val isLandscapePrint: Boolean = false,
    val showWatermark: Boolean = true
)

class PreferencesManager(private val context: Context) {
    private object Keys {
        val ACTIVE_SCHOOL_ID = longPreferencesKey("active_school_id")
        val USE_ARABIC_NUMERALS = booleanPreferencesKey("use_arabic_numerals")
        val PAPER_TINT_HEX = stringPreferencesKey("paper_tint_hex")
        val SKIP_BLANK_PAGES = booleanPreferencesKey("skip_blank_pages")
        val COMPRESSED_PDF = booleanPreferencesKey("compressed_pdf")
        val PAGE_RANGE_TEXT = stringPreferencesKey("page_range_text")
        val IS_LANDSCAPE_PRINT = booleanPreferencesKey("is_landscape_print")
        val SHOW_WATERMARK = booleanPreferencesKey("show_watermark")
    }

    val preferencesFlow: Flow<AppPreferences> = context.dataStore.data.map { prefs ->
        AppPreferences(
            activeSchoolId = prefs[Keys.ACTIVE_SCHOOL_ID] ?: 1L,
            useArabicNumerals = prefs[Keys.USE_ARABIC_NUMERALS] ?: true,
            paperTintHex = prefs[Keys.PAPER_TINT_HEX] ?: "#0F5C4D",
            skipBlankPages = prefs[Keys.SKIP_BLANK_PAGES] ?: true,
            compressedPdf = prefs[Keys.COMPRESSED_PDF] ?: true,
            pageRangeText = prefs[Keys.PAGE_RANGE_TEXT] ?: "الكل",
            isLandscapePrint = prefs[Keys.IS_LANDSCAPE_PRINT] ?: false,
            showWatermark = prefs[Keys.SHOW_WATERMARK] ?: true
        )
    }

    suspend fun setActiveSchoolId(id: Long) {
        context.dataStore.edit { it[Keys.ACTIVE_SCHOOL_ID] = id }
    }

    suspend fun setUseArabicNumerals(enabled: Boolean) {
        context.dataStore.edit { it[Keys.USE_ARABIC_NUMERALS] = enabled }
    }

    suspend fun setPaperTintHex(hex: String) {
        context.dataStore.edit { it[Keys.PAPER_TINT_HEX] = hex }
    }

    suspend fun setSkipBlankPages(enabled: Boolean) {
        context.dataStore.edit { it[Keys.SKIP_BLANK_PAGES] = enabled }
    }

    suspend fun setCompressedPdf(enabled: Boolean) {
        context.dataStore.edit { it[Keys.COMPRESSED_PDF] = enabled }
    }

    suspend fun setPageRangeText(text: String) {
        context.dataStore.edit { it[Keys.PAGE_RANGE_TEXT] = text }
    }

    suspend fun setLandscapePrint(landscape: Boolean) {
        context.dataStore.edit { it[Keys.IS_LANDSCAPE_PRINT] = landscape }
    }

    suspend fun setShowWatermark(show: Boolean) {
        context.dataStore.edit { it[Keys.SHOW_WATERMARK] = show }
    }
}
