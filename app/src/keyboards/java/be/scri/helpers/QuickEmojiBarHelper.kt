// SPDX-License-Identifier: GPL-3.0-or-later

package be.scri.helpers

import android.text.InputType.TYPE_CLASS_TEXT
import android.text.InputType.TYPE_MASK_CLASS
import android.text.InputType.TYPE_MASK_VARIATION
import android.text.InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS
import android.text.InputType.TYPE_TEXT_VARIATION_FILTER
import android.text.InputType.TYPE_TEXT_VARIATION_WEB_EMAIL_ADDRESS
import be.scri.models.ScribeState

/**
 * Decides when to show the quick emoji strip above the command bar and which emojis to display.
 * Mirrors Gboard's behavior: shown on normal text fields in idle state, hidden on search/address bars,
 * email/filter fields, password fields, numeric keyboards, and when dismissed via "Remove row".
 */
object QuickEmojiBarHelper {
    const val VISIBLE_SLOT_COUNT = 10
    const val MAX_QUICK_EMOJIS = 30

    val DEFAULT_QUICK_EMOJIS: List<String> =
        listOf("😂", "😘", "😀", "❤️", "😭", "😳", "🙏", "😢", "😊", "👍")

    /**
     * Returns true for text input variations that generally should not show an emoji strip
     * (email addresses and filter boxes).
     */
    fun isUnsupportedInputType(inputType: Int): Boolean {
        if ((inputType and TYPE_MASK_CLASS) != TYPE_CLASS_TEXT) return false
        return when (inputType and TYPE_MASK_VARIATION) {
            TYPE_TEXT_VARIATION_EMAIL_ADDRESS,
            TYPE_TEXT_VARIATION_WEB_EMAIL_ADDRESS,
            TYPE_TEXT_VARIATION_FILTER,
            -> true
            else -> false
        }
    }

    /**
     * Returns true when the quick emoji strip should be visible above the command bar.
     */
    fun shouldShowQuickEmojiBar(
        currentState: ScribeState,
        isSearchBar: Boolean,
        isNumericKeyboardActive: Boolean,
        isSensitiveInput: Boolean,
        hasLanguageData: Boolean,
        isQuickEmojiBarEnabled: Boolean = true,
        isUnsupportedInputType: Boolean = false,
    ): Boolean =
        isQuickEmojiBarEnabled &&
            currentState == ScribeState.IDLE &&
            hasLanguageData &&
            !isSearchBar &&
            !isNumericKeyboardActive &&
            !isSensitiveInput &&
            !isUnsupportedInputType

    /**
     * Returns up to [maxCount] unique recent emojis, padded with [DEFAULT_QUICK_EMOJIS]
     * so at least [minCount] emojis fill the visible row cleanly when history is short.
     */
    fun resolveQuickEmojis(
        recentEmojis: List<String>,
        maxCount: Int = MAX_QUICK_EMOJIS,
        minCount: Int = VISIBLE_SLOT_COUNT,
    ): List<String> {
        val recentUnique = recentEmojis.filter { it.isNotBlank() }.distinct()
        return if (recentUnique.size >= minCount) {
            recentUnique.take(maxCount)
        } else {
            (recentUnique + DEFAULT_QUICK_EMOJIS)
                .distinct()
                .take(minCount.coerceAtMost(maxCount))
        }
    }
}
