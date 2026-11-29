package dev.ujhhgtg.wekit.features.items.chat

import dev.ujhhgtg.wekit.R
import dev.ujhhgtg.wekit.dexkit.abc.IResolveDex
import dev.ujhhgtg.wekit.dexkit.dsl.dexConstructor
import dev.ujhhgtg.wekit.dexkit.dsl.dexMethod
import dev.ujhhgtg.wekit.features.core.FeatureCategoryIds
import dev.ujhhgtg.wekit.features.core.SwitchFeature
import dev.ujhhgtg.wekit.utils.reflection.int

object ShowHiddenEmojis : SwitchFeature(), IResolveDex {

    override val technicalId = "显示隐藏表情"
    override val nameRes = R.string.feature_show_hidden_emojis_name
    override val categoryIds = listOf(FeatureCategoryIds.CHAT)
    override val descriptionRes = R.string.feature_show_hidden_emojis_description

    /**
     * Legacy QQ-style emoji that WeChat still ships the panel resources for but leaves out of
     * the smiley panel config. Values are the text codes WeChat recognizes:
     * [酷] /::+, [饥饿] /::g, [流汗] /::L, [奋斗] /:,@f, [疯了] /::8, [糗大了] /:&-(,
     * [哈欠] /::-O, [吓] /:@x, [西瓜] /:<W>, [篮球] /:basketb, [乒乓] /:oo, [饭] /:eat,
     * [闪电] /:li, [刀] /:kn, [足球] /:footb, [瓢虫] /:ladybug, [差劲] /:bad, [爱你] /:lvu,
     * [NO] /:no, [爱情] /:love, [飞吻] /:<L>, [怄火] /:<O>, [磕头] /:kotow, [回头] /:turn,
     * [跳绳] /:skip, [投降] /:oY, [激动] /:#-0, [乱舞] /:hiphot, [献吻] /:kiss, [左太极] /:<&,
     * [右太极] /:&>
     */
    private val HIDDEN_EMOJI_CODES = listOf(
        "/::+", "/::g", "/::L", "/:,@f", "/::8", "/:&-(", "/::-O", "/:@x", "/:<W>", "/:basketb",
        "/:oo", "/:eat", "/:li", "/:kn", "/:footb", "/:ladybug", "/:bad", "/:lvu", "/:no", "/:love",
        "/:<L>", "/:<O>", "/:kotow", "/:turn", "/:skip", "/:oY", "/:#-0", "/:hiphot", "/:kiss",
        "/:<&", "/:&>",
    )

    private val methodParseSmileyPanelConfig by dexMethod {
        matcher {
            usingStrings("MicroMsg.EmojiResHelper", "parseSmileyPanelConfig parseXML exception:%s")
        }
    }

    private val ctorSmileyPanelConfigInfo by dexConstructor {
        matcher {
            declaredClass = "com.tencent.mm.storage.emotion.SmileyPanelConfigInfo"
            paramTypes(int, String::class.java)
        }
    }

    override fun onEnable() {
        methodParseSmileyPanelConfig.hookAfter {
            val list = result as MutableList<Any>
            HIDDEN_EMOJI_CODES.forEachIndexed { index, code ->
                list.add(ctorSmileyPanelConfigInfo.newInstance(list.size + index, code))
            }
        }
    }
}
