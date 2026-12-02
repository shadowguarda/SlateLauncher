package com.slate.launcher.core.data.categorizer

import android.content.pm.ApplicationInfo
import com.slate.launcher.core.model.AppCategory
import org.junit.Assert.assertEquals
import org.junit.Test

class AppCategorizerTest {

    private val categorizer = AppCategorizer()

    @Test
    fun `classifies communication packages accurately`() {
        val info = ApplicationInfo()
        assertEquals(
            AppCategory.COMMUNICATION,
            categorizer.classify("org.telegram.messenger", "Telegram", info),
        )
        assertEquals(
            AppCategory.COMMUNICATION,
            categorizer.classify("com.google.android.gm", "Gmail", info),
        )
    }

    @Test
    fun `classifies browsers into internet`() {
        val info = ApplicationInfo()
        assertEquals(
            AppCategory.INTERNET,
            categorizer.classify("org.mozilla.firefox", "Firefox", info),
        )
    }

    @Test
    fun `uses ApplicationInfo category when package heuristic does not match`() {
        val info = ApplicationInfo().apply {
            category = ApplicationInfo.CATEGORY_GAME
        }
        assertEquals(
            AppCategory.GAMES,
            categorizer.classify("com.example.puzzle", "Monument", info),
        )
    }
}
