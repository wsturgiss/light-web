package com.thelightphone.lp3Keyboard.textentry

import android.net.Uri
import androidx.annotation.DrawableRes
import com.thelightphone.lp3Keyboard.ui.R

/** Web stand-in for `TextEntryRequest.kt` without Android `Intent`/`Bundle` serialization. */
enum class TextEntryMode(val wireName: String) {
    Simple("simple"),
    Multi("multi");

    companion object {
        fun fromWireName(name: String?) = entries.firstOrNull { it.wireName == name }
    }
}

enum class TextEntryPosition(val wireName: String) {
    TopLeft("top_left"),
    TopRight("top_right"),
    BottomLeft("bottom_left"),
    BottomCenter("bottom_center"),
    BottomRight("bottom_right");

    companion object {
        fun fromWireName(name: String?) = entries.firstOrNull { it.wireName == name }
    }
}

enum class TextEntryIcon(val wireName: String, @param:DrawableRes val drawable: Int) {
    Back("back", R.drawable.text_entry_back_lp3),
    Check("check", R.drawable.check_lp3);

    companion object {
        fun fromWireName(name: String?) = entries.firstOrNull { it.wireName == name }
    }
}

data class TextEntryAction(
    val id: String,
    val position: TextEntryPosition,
    val content: Content,
    val label: String? = null,
) {
    sealed interface Content {
        data class Icon(val icon: TextEntryIcon) : Content
        data class CustomIcon(val uri: Uri) : Content
        data class Text(val text: String) : Content
    }
}

data class TextEntryRequest(
    val title: String? = null,
    val mode: TextEntryMode = TextEntryMode.Simple,
    val actions: List<TextEntryAction> = DEFAULT_ACTIONS,
    val returnActionId: String? = defaultReturnActionId(actions),
    val options: Map<String, String> = emptyMap(),
) {
    companion object {
        const val ACTION_ID_DONE = "done"
        val PASSWORD_OPTIONS = mapOf(TextEntryProtocol.OPTION_PASSWORD to true.toString())

        private fun defaultReturnActionId(actions: List<TextEntryAction>) =
            ACTION_ID_DONE.takeIf { done -> actions.any { it.id == done } }

        val DEFAULT_ACTIONS = listOf(
            TextEntryAction(
                TextEntryProtocol.ACTION_ID_CANCEL,
                TextEntryPosition.TopLeft,
                TextEntryAction.Content.Icon(TextEntryIcon.Back),
                label = "Back",
            ),
            TextEntryAction(
                ACTION_ID_DONE,
                TextEntryPosition.TopRight,
                TextEntryAction.Content.Icon(TextEntryIcon.Check),
                label = "Done",
            ),
        )
    }
}
