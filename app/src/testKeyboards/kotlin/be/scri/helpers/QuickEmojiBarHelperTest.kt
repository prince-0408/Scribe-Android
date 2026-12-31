// SPDX-License-Identifier: GPL-3.0-or-later

package be.scri.helpers

import android.text.InputType.TYPE_CLASS_NUMBER
import android.text.InputType.TYPE_CLASS_TEXT
import android.text.InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS
import android.text.InputType.TYPE_TEXT_VARIATION_FILTER
import android.text.InputType.TYPE_TEXT_VARIATION_NORMAL
import android.text.InputType.TYPE_TEXT_VARIATION_WEB_EMAIL_ADDRESS
import be.scri.models.ScribeState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class QuickEmojiBarHelperTest {
    @Test
    fun shouldShowQuickEmojiBar_normalTextFieldIdle_returnsTrue() {
        assertTrue(
            QuickEmojiBarHelper.shouldShowQuickEmojiBar(
                currentState = ScribeState.IDLE,
                isSearchBar = false,
                isNumericKeyboardActive = false,
                isSensitiveInput = false,
                hasLanguageData = true,
            ),
        )
    }

    @Test
    fun shouldShowQuickEmojiBar_searchBar_returnsFalse() {
        assertFalse(
            QuickEmojiBarHelper.shouldShowQuickEmojiBar(
                currentState = ScribeState.IDLE,
                isSearchBar = true,
                isNumericKeyboardActive = false,
                isSensitiveInput = false,
                hasLanguageData = true,
            ),
        )
    }

    @Test
    fun shouldShowQuickEmojiBar_numericKeyboard_returnsFalse() {
        assertFalse(
            QuickEmojiBarHelper.shouldShowQuickEmojiBar(
                currentState = ScribeState.IDLE,
                isSearchBar = false,
                isNumericKeyboardActive = true,
                isSensitiveInput = false,
                hasLanguageData = true,
            ),
        )
    }

    @Test
    fun shouldShowQuickEmojiBar_sensitiveInput_returnsFalse() {
        assertFalse(
            QuickEmojiBarHelper.shouldShowQuickEmojiBar(
                currentState = ScribeState.IDLE,
                isSearchBar = false,
                isNumericKeyboardActive = false,
                isSensitiveInput = true,
                hasLanguageData = true,
            ),
        )
    }

    @Test
    fun shouldShowQuickEmojiBar_noLanguageData_returnsFalse() {
        assertFalse(
            QuickEmojiBarHelper.shouldShowQuickEmojiBar(
                currentState = ScribeState.IDLE,
                isSearchBar = false,
                isNumericKeyboardActive = false,
                isSensitiveInput = false,
                hasLanguageData = false,
            ),
        )
    }

    @Test
    fun shouldShowQuickEmojiBar_nonIdleState_returnsFalse() {
        assertFalse(
            QuickEmojiBarHelper.shouldShowQuickEmojiBar(
                currentState = ScribeState.SELECT_COMMAND,
                isSearchBar = false,
                isNumericKeyboardActive = false,
                isSensitiveInput = false,
                hasLanguageData = true,
            ),
        )
    }

    @Test
    fun resolveQuickEmojis_emptyRecent_returnsDefaults() {
        assertEquals(
            QuickEmojiBarHelper.DEFAULT_QUICK_EMOJIS,
            QuickEmojiBarHelper.resolveQuickEmojis(emptyList()),
        )
    }

    @Test
    fun resolveQuickEmojis_deduplicatesAndLimitsRecent() {
        val result =
            QuickEmojiBarHelper.resolveQuickEmojis(
                recentEmojis = listOf("🔥", "", "🎉", "🔥", "😀", "❤️"),
                maxCount = 3,
            )
        assertEquals(listOf("🔥", "🎉", "😀"), result)
    }

    @Test
    fun resolveQuickEmojis_padsShortRecentListWithDefaults() {
        val result =
            QuickEmojiBarHelper.resolveQuickEmojis(
                recentEmojis = listOf("😑", "😐", "✋", "😄", "😹"),
                maxCount = 10,
            )
        assertEquals(10, result.size)
        assertEquals(listOf("😑", "😐", "✋", "😄", "😹"), result.take(5))
        assertEquals(result.distinct().size, result.size)
    }

    @Test
    fun resolveQuickEmojis_moreThanTenRecent_keepsAllUpToMaxForScrolling() {
        val many = (1..35).map { "e$it" }
        val result = QuickEmojiBarHelper.resolveQuickEmojis(many)
        assertEquals(QuickEmojiBarHelper.MAX_QUICK_EMOJIS, result.size)
        assertEquals("e1", result.first())
        assertEquals("e30", result.last())
    }

    @Test
    fun resolveQuickEmojis_maxCountLessThanMinCount_respectsMaxCount() {
        val result =
            QuickEmojiBarHelper.resolveQuickEmojis(
                recentEmojis = listOf("🔥"),
                maxCount = 4,
                minCount = 10,
            )
        assertEquals(4, result.size)
        assertEquals("🔥", result.first())
    }

    @Test
    fun resolveQuickEmojis_deduplicatesLongListWithDuplicates() {
        val manyWithDupes = (1..12).map { "e$it" } + listOf("e1", "e5", "e13")
        val result = QuickEmojiBarHelper.resolveQuickEmojis(manyWithDupes)
        assertEquals(13, result.size)
        assertEquals(result.distinct().size, result.size)
    }

    @Test
    fun shouldShowQuickEmojiBar_disabledByRemoveRow_returnsFalse() {
        assertFalse(
            QuickEmojiBarHelper.shouldShowQuickEmojiBar(
                currentState = ScribeState.IDLE,
                isSearchBar = false,
                isNumericKeyboardActive = false,
                isSensitiveInput = false,
                hasLanguageData = true,
                isQuickEmojiBarEnabled = false,
            ),
        )
    }

    @Test
    fun isUnsupportedInputType_excludesEmailAndFilterFields() {
        assertTrue(QuickEmojiBarHelper.isUnsupportedInputType(TYPE_CLASS_TEXT or TYPE_TEXT_VARIATION_EMAIL_ADDRESS))
        assertTrue(QuickEmojiBarHelper.isUnsupportedInputType(TYPE_CLASS_TEXT or TYPE_TEXT_VARIATION_WEB_EMAIL_ADDRESS))
        assertTrue(QuickEmojiBarHelper.isUnsupportedInputType(TYPE_CLASS_TEXT or TYPE_TEXT_VARIATION_FILTER))
        assertFalse(QuickEmojiBarHelper.isUnsupportedInputType(TYPE_CLASS_TEXT or TYPE_TEXT_VARIATION_NORMAL))
        assertFalse(QuickEmojiBarHelper.isUnsupportedInputType(TYPE_CLASS_NUMBER))
    }

    @Test
    fun shouldShowQuickEmojiBar_unsupportedInputType_returnsFalse() {
        assertFalse(
            QuickEmojiBarHelper.shouldShowQuickEmojiBar(
                currentState = ScribeState.IDLE,
                isSearchBar = false,
                isNumericKeyboardActive = false,
                isSensitiveInput = false,
                hasLanguageData = true,
                isUnsupportedInputType = true,
            ),
        )
    }
}
