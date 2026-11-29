package dev.ujhhgtg.wekit.features.items.chat

import android.content.ContentValues
import androidx.activity.ComponentActivity
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.stringResource
import dev.ujhhgtg.wekit.R
import dev.ujhhgtg.wekit.features.api.core.WeDatabaseListenerApi
import dev.ujhhgtg.wekit.features.core.ClickableFeature
import dev.ujhhgtg.wekit.features.core.FeatureCategoryIds
import dev.ujhhgtg.wekit.preferences.WePrefs
import dev.ujhhgtg.wekit.ui.content.AlertDialogContent
import dev.ujhhgtg.wekit.ui.content.Button
import dev.ujhhgtg.wekit.ui.content.TextButton
import dev.ujhhgtg.wekit.ui.utils.showComposeDialog
import dev.ujhhgtg.wekit.utils.android.showToast

object CustomUnreadCount : ClickableFeature(), WeDatabaseListenerApi.IUpdateListener {

    override val technicalId = "自定义未读数"
    override val nameRes = R.string.feature_custom_unread_count_name
    override val categoryIds = listOf(FeatureCategoryIds.CHAT)
    override val descriptionRes = R.string.feature_custom_unread_count_description

    private const val TABLE_RCONVERSATION = "rconversation"

    private var unreadCount by WePrefs.prefOption("custom_unread_count", 1)

    override fun onEnable() {
        WeDatabaseListenerApi.addListener(this)
    }

    override fun onDisable() {
        WeDatabaseListenerApi.removeListener(this)
    }

    /**
     * The long-press "标记未读" conversation menu item writes `unReadCount = 1` and `atCount = 0`
     * to rconversation through `updateWithOnConflict`. The listener runs before the statement is
     * executed, so rewriting the value in place is what the database ends up storing.
     */
    override fun onUpdate(
        table: String,
        values: ContentValues,
        whereClause: String?,
        whereArgs: Array<String>?,
        conflictAlgorithm: Int,
    ) {
        if (table != TABLE_RCONVERSATION) return
        if (values.getAsInteger("unReadCount") != 1 || values.getAsInteger("atCount") != 0) return
        values.put("unReadCount", unreadCount)
    }

    override fun onClick(context: ComponentActivity) {
        showComposeDialog(context) {
            var countInput by remember { mutableStateOf(unreadCount.toString()) }
            AlertDialogContent(
                title = { Text(stringResource(R.string.feature_custom_unread_count_name)) },
                text = {
                    TextField(
                        value = countInput,
                        onValueChange = { countInput = it.filter { c -> c.isDigit() } },
                        label = { Text(stringResource(R.string.chat_custom_unread_count_value)) })
                },
                dismissButton = {
                    TextButton(onDismiss) { Text(stringResource(R.string.dialog_cancel)) }
                },
                confirmButton = {
                    Button(onClick = {
                        val count = countInput.toIntOrNull()
                        if (count == null || count <= 0) {
                            showToast(localizedChatString(R.string.chat_custom_unread_count_invalid))
                            return@Button
                        }

                        unreadCount = count
                        onDismiss()
                    }) { Text(stringResource(R.string.dialog_confirm)) }
                })
        }
    }
}
