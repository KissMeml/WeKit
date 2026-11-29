package dev.ujhhgtg.wekit.features.items.system

import android.app.ActivityOptions
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.LocaleList
import dev.ujhhgtg.wekit.R
import dev.ujhhgtg.wekit.features.api.ui.WeStartActivityApi
import dev.ujhhgtg.wekit.features.core.FeatureCategoryIds
import dev.ujhhgtg.wekit.features.core.SwitchFeature
import dev.ujhhgtg.wekit.utils.HookParam
import dev.ujhhgtg.wekit.utils.HostInfo
import dev.ujhhgtg.wekit.utils.WeLogger

/**
 * WAuxiliary "SystemBrowserHook" (致敬经典模块 '去你大爷的内置浏览器').
 *
 * When WeChat is about to open an http(s) link in its built-in WebView, cancel that launch and
 * hand the URL to the system browser instead. The outgoing intent carries the Custom Tabs
 * extras so browsers open it as a custom tab, exactly like WAuxiliary does.
 */
object OpenLinksInSystemBrowser : SwitchFeature(), WeStartActivityApi.IStartActivityListener {

    override val technicalId = "系统浏览器"
    override val nameRes = R.string.feature_open_links_in_system_browser_name
    override val categoryIds = listOf(FeatureCategoryIds.SYSTEM_PRIVACY)
    override val descriptionRes = R.string.feature_open_links_in_system_browser_description

    private const val TAG = "OpenLinksInSystemBrowser"

    // WAuxiliary only ships white-list mode (SystemBrowserHook.ValMode = WHITE) with these hosts:
    // links whose host ends with one of them stay inside WeChat's WebView.
    private val WECHAT_INTERNAL_HOSTS = setOf(
        "weixin.com",
        "qq.com",
        "weixin.qq.com.cn",
        "wechatpay.cn",
        "tenpay.com",
        "weixinbridge.com",
    )

    override fun onEnable() {
        WeStartActivityApi.addListener(this)
    }

    override fun onDisable() {
        WeStartActivityApi.removeListener(this)
    }

    override fun onStartActivity(param: HookParam, intent: Intent) {
        // LinkExternalAppJump already asks the user how to open the link, let it own the intent
        if (LinkExternalAppJump.isEnabled) return
        // LinkExternalAppJump's "open inside WeChat" choice re-launches the intent with this extra
        if (intent.getBooleanExtra("skip_link_hook", false)) return

        val rawUrl = intent.getStringExtra("rawUrl") ?: return
        if (rawUrl.isEmpty()) return
        if (!rawUrl.startsWith("http://") && !rawUrl.startsWith("https://")) return

        val host = rawUrl.substringAfter("://").substringBefore("/")
        if (WECHAT_INTERNAL_HOSTS.any { host.endsWith(it) }) return

        // WAuxiliary matches "MMWebViewUI"; current hosts launch WebViewUI, which the former contains
        val shortClassName = intent.component?.shortClassName ?: return
        if (!shortClassName.contains("WebViewUI")) return

        val browserIntent = Intent(Intent.ACTION_VIEW).apply {
            data = Uri.parse(rawUrl)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)

            // Custom Tabs session: a null binder marks an anonymous session
            putExtras(Bundle().apply {
                putBinder("android.support.customtabs.extra.SESSION", null)
            })
            putExtra("android.support.customtabs.extra.EXTRA_ENABLE_INSTANT_APPS", true)
            putExtra("androidx.browser.customtabs.extra.SHARE_STATE", 0)

            val adjustedDefault = LocaleList.getAdjustedDefault()
            val languageTag = if (adjustedDefault.size() > 0) adjustedDefault.get(0).toLanguageTag() else null
            if (!languageTag.isNullOrEmpty()) {
                val headers = getBundleExtra("com.android.browser.headers") ?: Bundle()
                if (!headers.containsKey("Accept-Language")) {
                    headers.putString("Accept-Language", languageTag)
                    putExtra("com.android.browser.headers", headers)
                }
            }
        }

        // ActivityOptions the same way CustomTabsIntent builds them on new Android versions
        val activityOptions = when {
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.BAKLAVA ->
                ActivityOptions.makeBasic().apply {
                    setShareIdentityEnabled(false)
                    setAllowPassThroughOnTouchOutside(true)
                }
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE ->
                ActivityOptions.makeBasic().apply { setShareIdentityEnabled(false) }
            else -> null
        }

        HostInfo.application.startActivity(browserIntent, activityOptions?.toBundle())
        param.result = null
        WeLogger.d(TAG, "opened $rawUrl in system browser")
    }
}
