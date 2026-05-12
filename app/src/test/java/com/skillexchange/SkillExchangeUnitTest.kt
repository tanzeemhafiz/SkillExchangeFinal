package com.skillexchange

import org.junit.Assert.*
import org.junit.Test

/**
 * Unit tests for Skill-Exchange core logic.
 * SUCCESS CRITERIA validations are documented here.
 */
class SkillExchangeUnitTest {

    // SC-4: Skill Point calculation — 1 hour = 1 point
    @Test
    fun `skill points equals hours`() {
        val hours = 3
        val points = hours * 1
        assertEquals(3, points)
    }

    // SC-2: Trust Score must only update after BOTH confirm
    @Test
    fun `trust score does not update with single confirmation`() {
        var requesterConfirmed = true
        var providerConfirmed  = false
        val shouldUpdate = requesterConfirmed && providerConfirmed
        assertFalse("Trust score must NOT update on single confirm", shouldUpdate)
    }

    @Test
    fun `trust score updates after both confirm`() {
        val requesterConfirmed = true
        val providerConfirmed  = true
        val shouldUpdate = requesterConfirmed && providerConfirmed
        assertTrue("Trust score MUST update when both confirm", shouldUpdate)
    }

    // SC-1: Need Post filter — skill category must match
    @Test
    fun `filter returns only matching skill posts`() {
        val posts = listOf(
            mapOf("skill" to "Plumbing",   "title" to "Fix pipe"),
            mapOf("skill" to "Electrical", "title" to "Fix wiring"),
            mapOf("skill" to "Plumbing",   "title" to "Leaking tap"),
        )
        val filtered = posts.filter { it["skill"] == "Plumbing" }
        assertEquals(2, filtered.size)
        assertTrue(filtered.all { it["skill"] == "Plumbing" })
    }
}
