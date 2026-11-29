package dev.ujhhgtg.wekit.features.items.profile

import android.view.View
import android.widget.TextView
import dev.ujhhgtg.reflekt.reflekt
import dev.ujhhgtg.wekit.R
import dev.ujhhgtg.wekit.constants.PackageNames
import dev.ujhhgtg.wekit.dexkit.abc.IResolveDex
import dev.ujhhgtg.wekit.dexkit.dsl.dexMethod
import dev.ujhhgtg.wekit.features.core.FeatureCategoryIds
import dev.ujhhgtg.wekit.features.core.SwitchFeature

object HideQrCardText : SwitchFeature(), IResolveDex {

    override val technicalId = "隐藏名片文本"
    override val nameRes = R.string.feature_hide_qr_card_text_name
    override val categoryIds = listOf(FeatureCategoryIds.PROFILE)
    override val descriptionRes = R.string.feature_hide_qr_card_text_description

    // The "我的二维码" card UI: the nickname / WeChat ID captions next to the QR code are
    // TextViews kept as instance fields of the activity.
    private val methodQrCodeCardOnCreateAfter by dexMethod {
        searchPackages("${PackageNames.WECHAT}.plugin.setting.ui.setting")
        matcher {
            name = "onCreateAfter"
            usingStrings("MicroMsg.Setting.ColorSelfQRCodeGradientFgWhiteBgUIC")
        }
    }

    override fun onEnable() {
        methodQrCodeCardOnCreateAfter.hookAfter {
            thisObject!!.reflekt()
                .fields { superclass() }
                .map { it.get() }
                .filterIsInstance<TextView>()
                .forEach { it.visibility = View.GONE }
        }
    }
}
