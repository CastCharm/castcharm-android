package com.castcharm.android.ui.dashboard

import org.junit.Assert.assertEquals
import org.junit.Test

class HomeCardsTest {

    @Test
    fun outOfTheBoxEveryCardShowsInTheDefaultOrder() {
        val cards = HomeCards.parse(null)
        assertEquals(
            listOf(HomeCard.STATS, HomeCard.FEED_HEALTH, HomeCard.CONTINUE_LISTENING,
                   HomeCard.GET_CAUGHT_UP, HomeCard.SUGGESTED, HomeCard.TOP_BACKLOG),
            cards.map { it.card }
        )
        assertEquals(HomeCard.entries.size, cards.count { it.shown })
    }

    @Test
    fun aSavedChoiceRoundTrips() {
        val choice = listOf(
            HomeCardSetting(HomeCard.TOP_BACKLOG, shown = true),
            HomeCardSetting(HomeCard.STATS, shown = false),
        ) + HomeCard.entries.filter { it != HomeCard.TOP_BACKLOG && it != HomeCard.STATS }
            .map { HomeCardSetting(it, shown = true) }
        assertEquals(choice, HomeCards.parse(HomeCards.format(choice)))
    }

    @Test
    fun unknownKeysDropAndNewCardsAppearAtTheEnd() {
        // Saved by a build that had a "radio" card and didn't have Suggested yet.
        val cards = HomeCards.parse("backlog,radio,-stats,continue,catch_up,health")
        assertEquals(
            listOf(HomeCard.TOP_BACKLOG, HomeCard.STATS, HomeCard.CONTINUE_LISTENING,
                   HomeCard.GET_CAUGHT_UP, HomeCard.FEED_HEALTH, HomeCard.SUGGESTED),
            cards.map { it.card }
        )
        assertEquals(listOf(HomeCard.STATS), cards.filter { !it.shown }.map { it.card })
    }
}
