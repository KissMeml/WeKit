package dev.ujhhgtg.wekit.features.items.chat

import dev.ujhhgtg.reflekt.reflekt
import dev.ujhhgtg.wekit.R
import dev.ujhhgtg.wekit.dexkit.abc.IResolveDex
import dev.ujhhgtg.wekit.dexkit.dsl.data
import dev.ujhhgtg.wekit.dexkit.dsl.dexMethod
import dev.ujhhgtg.wekit.features.api.core.WeMessageApi
import dev.ujhhgtg.wekit.features.core.FeatureCategoryIds
import dev.ujhhgtg.wekit.features.core.SwitchFeature

/**
 * WAuxiliary "ChatUrlFormatShowHook" (链接格式显示).
 *
 * Share codes (口令) pasted from other apps, e.g. a Taobao password
 * `【淘宝】https://m.tb.cn/h.xxx?tk=xxx 「商品标题」 点击链接直接打开 或者 淘宝搜索直接打开`,
 * are rewritten while the message is loaded from the database: the raw link is turned into an
 * `<a href>` tag so the bubble shows a tappable title instead of a wall of text.
 */
object FormatShareCodeMessages : SwitchFeature(), IResolveDex {

    override val technicalId = "链接格式显示"
    override val nameRes = R.string.feature_format_share_code_messages_name
    override val categoryIds = listOf(FeatureCategoryIds.CHAT)
    override val descriptionRes = R.string.feature_format_share_code_messages_description

    /** Every Taobao-style share code ends with this sentence. */
    private const val SHARE_CODE_SIGNATURE = "点击链接直接打开 或者 淘宝搜索直接打开"
    private const val TAOBAO_LABEL = "【淘宝】"
    private const val FALLBACK_URL = "https://github.com/HdShare/WAuxiliary_Public"
    private val URL_PATTERN = Regex("""https?://[\w./?=&%-]+""")
    private val TITLE_PATTERN = Regex("""「([^」]+)」""")

    /** MsgInfo type of a plain text message (WAuxiliary MsgTypeInfo.Type.TEXT). */
    private const val MSG_TYPE_TEXT = 1

    // MsgInfo.convertFrom(Cursor) is what WeChat calls for every row it reads from message
    // tables, so rewriting field_content here covers the chat list and conversation alike.
    private val methodMsgInfoConvertFromCursor by dexMethod {
        matcher {
            declaredClass(WeMessageApi.classMsgInfo.data.name)
            name = "convertFrom"
            paramTypes("android.database.Cursor")
            returnType = "void"
        }
    }

    override fun onEnable() {
        methodMsgInfoConvertFromCursor.hookAfter {
            val msgInfo = thisObject!!.reflekt()

            // only rewrite incoming messages; our own share codes stay as typed
            if (msgInfo.getField("field_isSend", true) == 1) return@hookAfter
            if (msgInfo.getField("field_type", true) != MSG_TYPE_TEXT) return@hookAfter

            val content = msgInfo.getField("field_content", true) as String
            if (!content.contains(SHARE_CODE_SIGNATURE)) return@hookAfter

            val url = URL_PATTERN.find(content)?.value ?: FALLBACK_URL
            val title = TITLE_PATTERN.find(content)?.groupValues?.get(1)
                ?: localizedChatString(R.string.chat_share_code_parse_failed)
            val formatted = content.substringBefore(":") + ":\n" +
                TAOBAO_LABEL + "\n<a href=\"" + url + "\">" + title + "</a>"
            msgInfo.setField("field_content", formatted)
        }
    }
}
