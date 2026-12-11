package com.castcharm.android.ui.dashboard

// Which cards the Home tab shows, and in what order. Chosen under Settings →
// Home tab and kept on this phone.
//
// Stored as one DataStore string: every card's key in display order, a hidden
// card's prefixed with "-" (e.g. "continue,catch_up,-stats,health,..."). A key
// this build doesn't know is dropped, and a card added in a later version that
// the saved list doesn't mention yet appears at the end, shown.

import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import com.castcharm.android.CastCharmApp
import com.castcharm.android.dataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

// Declared in the default order.
enum class HomeCard(val key: String, val title: String) {
    STATS("stats", "Podcasts and storage"),
    FEED_HEALTH("health", "Feed Health"),
    CONTINUE_LISTENING("continue", "Continue Listening"),
    GET_CAUGHT_UP("catch_up", "Get Caught Up"),
    SUGGESTED("suggested", "Suggested Listening"),
    TOP_BACKLOG("backlog", "Top Backlog"),
}

data class HomeCardSetting(val card: HomeCard, val shown: Boolean)

object HomeCards {
    private val KEY = stringPreferencesKey("home_cards")

    /** Out of the box: every card, in the order HomeCard declares them. */
    val DEFAULT: List<HomeCardSetting> = HomeCard.entries.map { HomeCardSetting(it, shown = true) }

    fun parse(saved: String?): List<HomeCardSetting> {
        if (saved.isNullOrBlank()) return DEFAULT
        val byKey = HomeCard.entries.associateBy { it.key }
        val listed = saved.split(",").mapNotNull { entry ->
            val hidden = entry.startsWith("-")
            byKey[entry.removePrefix("-")]?.let { HomeCardSetting(it, shown = !hidden) }
        }.distinctBy { it.card }
        val missing = HomeCard.entries.filter { card -> listed.none { it.card == card } }
        return listed + missing.map { HomeCardSetting(it, shown = true) }
    }

    fun format(settings: List<HomeCardSetting>): String =
        settings.joinToString(",") { (if (it.shown) "" else "-") + it.card.key }

    val settings: Flow<List<HomeCardSetting>>
        get() = CastCharmApp.instance.dataStore.data.map { parse(it[KEY]) }

    suspend fun save(settings: List<HomeCardSetting>) {
        CastCharmApp.instance.dataStore.edit {
            if (settings == DEFAULT) it.remove(KEY) else it[KEY] = format(settings)
        }
    }
}
