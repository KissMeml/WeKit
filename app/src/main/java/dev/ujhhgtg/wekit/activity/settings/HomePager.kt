package dev.ujhhgtg.wekit.activity.settings

import android.os.Build
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.composables.icons.materialsymbols.MaterialSymbols
import com.composables.icons.materialsymbols.outlined.Check_circle
import dev.ujhhgtg.wekit.BuildConfig
import dev.ujhhgtg.wekit.R
import dev.ujhhgtg.wekit.activity.openLsposedManager
import dev.ujhhgtg.wekit.activity.openRootManager
import dev.ujhhgtg.wekit.loader.entry.zygisk.ZygiskLoaderService
import dev.ujhhgtg.wekit.loader.startup.StartupInfo
import dev.ujhhgtg.wekit.ui.content.miuix.BaseWidget
import dev.ujhhgtg.wekit.ui.content.miuix.MiuixListScaffold
import dev.ujhhgtg.wekit.ui.content.miuix.MiuixMessageDialog
import dev.ujhhgtg.wekit.ui.content.miuix.SegmentedColumn
import dev.ujhhgtg.wekit.utils.HostInfo
import dev.ujhhgtg.wekit.utils.formatEpoch
import top.yukonga.miuix.kmp.basic.BasicComponent
import top.yukonga.miuix.kmp.basic.BasicComponentDefaults
import top.yukonga.miuix.kmp.basic.Card
import top.yukonga.miuix.kmp.basic.CardDefaults
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.theme.MiuixTheme


// ---------------------------------------------------------------------------
//  Page 0 — Home
// ---------------------------------------------------------------------------

@Composable
fun HomePager() {
    MiuixListScaffold(title = stringResource(R.string.app_name)) {
        item {
            Column(
                modifier = Modifier.padding(top = 12.dp),
            ) {
                StatusCard()
                DeviceInformation()
                LearnMore()
                Spacer(Modifier.height(CONTENT_BOTTOM_INSET))
            }
        }
    }
}

@Composable
private fun StatusCard() {
    val context = LocalContext.current
    val activity = LocalComponentActivity.current
    var showNoRootManager by remember { mutableStateOf(false) }
    val colorScheme = MiuixTheme.colorScheme
    val contentColor = colorScheme.onSecondaryContainer
    val statusTitle = stringResource(R.string.home_module_activated)
    val hookBridgeName = StartupInfo.hookBridge?.hookBridgeName
        ?: stringResource(R.string.common_not_provided)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        colors = CardDefaults.defaultColors(
            color = colorScheme.secondaryContainer,
            contentColor = contentColor,
        ),
        onClick = {
            if (StartupInfo.loaderService is ZygiskLoaderService) {
                showNoRootManager = !openRootManager(context)
            } else {
                openLsposedManager(activity)
            }
        },
    ) {
        val colors = BasicComponentDefaults.titleColor(color = contentColor)
        BasicComponent(
            insideMargin = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            titleColor = colors,
            summaryColor = BasicComponentDefaults.summaryColor(color = contentColor),
            startAction = {
                Icon(
                    imageVector = MaterialSymbols.Outlined.Check_circle,
                    contentDescription = statusTitle,
                )
            },
            title = statusTitle,
            summary = "${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})",
            endActions = {
                StatusTag(
                    label = hookBridgeName,
                    backgroundColor = colorScheme.primary,
                    contentColor = colorScheme.onPrimary,
                )
            },
        )
    }

    MiuixMessageDialog(
        show = showNoRootManager,
        title = stringResource(R.string.manager_launch_failed_title),
        message = stringResource(R.string.manager_launch_no_root_manager),
        confirmLabel = stringResource(R.string.dialog_confirm),
        onConfirm = { showNoRootManager = false },
        dismissLabel = null,
        onDismiss = { showNoRootManager = false },
    )
}

@Composable
private fun StatusTag(label: String, backgroundColor: Color, contentColor: Color) {
    Box(
        modifier = Modifier
            .padding(end = 4.dp)
            .background(
                color = backgroundColor,
                shape = RoundedCornerShape(4.dp),
            )
    ) {
        Text(
            text = label,
            modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp),
            style = MiuixTheme.textStyles.footnote2,
            color = contentColor,
        )
    }
}

@Composable
private fun DeviceInformation() {
    val loaderName = StartupInfo.loaderService.loaderName
    SegmentedColumn(title = stringResource(R.string.home_device_info_title)) {
        item {
            BaseWidget(
                iconPlaceholder = false,
                title = stringResource(R.string.home_wechat_version),
                description = stringResource(R.string.home_version_value, HostInfo.versionName, HostInfo.versionCode),
            )
        }
        item {
            BaseWidget(
                iconPlaceholder = false,
                title = stringResource(R.string.home_module_version),
                description = stringResource(
                    R.string.home_version_value,
                    BuildConfig.VERSION_NAME,
                    BuildConfig.VERSION_CODE,
                ),
            )
        }
        item {
            BaseWidget(
                iconPlaceholder = false,
                title = stringResource(R.string.home_build_time),
                description = formatEpoch(BuildConfig.BUILD_TIMESTAMP, true),
            )
        }
        item {
            BaseWidget(
                iconPlaceholder = false,
                title = stringResource(R.string.home_device_model),
                description = stringResource(R.string.home_device_model_value, Build.MANUFACTURER, Build.MODEL),
            )
        }
        item {
            BaseWidget(
                iconPlaceholder = false,
                title = stringResource(R.string.home_android_version),
                description = stringResource(
                    R.string.home_android_version_value,
                    Build.VERSION.RELEASE,
                    Build.VERSION.SDK_INT,
                ),
            )
        }
        item {
            BaseWidget(
                iconPlaceholder = false,
                title = stringResource(R.string.home_loading_environment),
                description = stringResource(
                    R.string.home_loading_environment_value,
                    loaderName,
                    StartupInfo.hookBridge?.hookBridgeName ?: stringResource(R.string.common_not_provided),
                ),
            )
        }
    }
}

@Composable
private fun LearnMore() {
    val uriHandler = LocalUriHandler.current
    SegmentedColumn(title = stringResource(R.string.home_learn_more_title)) {
        item {
            BaseWidget(
                iconPlaceholder = false,
                title = stringResource(R.string.home_learn_more_item_title),
                description = stringResource(R.string.home_learn_more_item_summary),
                onClick = { uriHandler.openUri("https://docs.wekit.ujhhgtg.dev") },
            )
        }
    }
}
