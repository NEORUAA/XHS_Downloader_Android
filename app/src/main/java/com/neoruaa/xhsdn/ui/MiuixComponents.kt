package com.neoruaa.xhsdn.ui

import android.app.Activity
import android.app.ActivityManager
import android.content.Context
import android.content.ContextWrapper
import android.os.Build
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.core.view.WindowCompat
import top.yukonga.miuix.kmp.basic.DropdownEntry
import top.yukonga.miuix.kmp.basic.DropdownItem
import top.yukonga.miuix.kmp.basic.Scaffold
import top.yukonga.miuix.kmp.blur.LayerBackdrop
import top.yukonga.miuix.kmp.blur.rememberLayerBackdrop
import top.yukonga.miuix.kmp.glass.GlassDropdownPreference
import top.yukonga.miuix.kmp.material.isRuntimeShaderSupported
import top.yukonga.miuix.kmp.preference.OverlayDropdownPreference
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.theme.ThemeController

internal data class MiuixComponentScope(
    val useOs4: Boolean = false,
    val pageBackdrop: LayerBackdrop? = null,
    val popupInRootScaffold: Boolean = true
)

internal val LocalMiuixComponentScope = staticCompositionLocalOf { MiuixComponentScope() }

@Composable
fun useMiuixOs4(): Boolean = isRuntimeShaderSupported()

/** Applies [MiuixTheme] and syncs system bar icon contrast and recents TaskDescription. */
@Composable
fun MiuixAppTheme(
    controller: ThemeController,
    content: @Composable () -> Unit
) {
    val context = LocalContext.current
    val activity = remember(context) { context.findActivity() }
    MiuixTheme(controller = controller) {
        val surface = MiuixTheme.colorScheme.surface
        val light = surface.luminance() >= 0.5f
        val surfaceArgb = surface.toArgb()
        if (activity != null) {
            val window = activity.window
            val controllerCompat = remember(window) {
                WindowCompat.getInsetsController(window, window.decorView)
            }
            SideEffect {
                controllerCompat.isAppearanceLightStatusBars = light
                controllerCompat.isAppearanceLightNavigationBars = light
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                LaunchedEffect(activity, surfaceArgb) {
                    activity.setTaskDescription(
                        ActivityManager.TaskDescription.Builder()
                            .setPrimaryColor(surfaceArgb)
                            .setBackgroundColor(surfaceArgb)
                            .setStatusBarColor(surfaceArgb)
                            .setNavigationBarColor(surfaceArgb)
                            .build()
                    )
                }
            }
        }
        content()
    }
}

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

/** Keeps root popup host rendering outside the single full-page backdrop recording. */
@Composable
fun MiuixComponentHost(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val useOs4 = useMiuixOs4()
    val pageBackdrop = if (useOs4) rememberLayerBackdrop() else null
    val scope = remember(useOs4, pageBackdrop) {
        MiuixComponentScope(useOs4 = useOs4, pageBackdrop = pageBackdrop)
    }
    CompositionLocalProvider(LocalMiuixComponentScope provides scope) {
        Scaffold(
            modifier = modifier,
            containerColor = Color.Transparent,
            contentWindowInsets = WindowInsets(0)
        ) {
            Box(Modifier.fillMaxSize().miuixBackdropSource(pageBackdrop)) {
                content()
            }
        }
    }
}

@Composable
internal fun rememberMiuixBackdrop(enabled: Boolean): LayerBackdrop? {
    if (!enabled) return null
    return rememberLayerBackdrop(backgroundColor = MiuixTheme.colorScheme.surface)
}

@Composable
fun MiuixSpinnerPreference(
    title: String,
    items: List<DropdownItem>,
    selectedIndex: Int,
    onSelectedIndexChange: (Int) -> Unit,
    modifier: Modifier = Modifier,
    summary: String? = null
) {
    val scope = LocalMiuixComponentScope.current
    val plainOptions = items.all {
        it.enabled && it.icon == null && it.summary == null && it.children.isNullOrEmpty()
    }
    if (scope.useOs4) {
        if (plainOptions) {
            GlassDropdownPreference(
                items = items.map { it.text },
                selectedIndex = selectedIndex,
                title = title,
                onSelectedIndexChange = { index ->
                    onSelectedIndexChange(index)
                    items[index].onClick?.invoke()
                },
                modifier = modifier,
                summary = summary,
                backdrop = scope.pageBackdrop,
                renderInRootScaffold = scope.popupInRootScaffold
            )
        } else {
            val entry = remember(items, selectedIndex) {
                DropdownEntry(
                    items = items.mapIndexed { index, item ->
                        item.copy(
                            selected = index == selectedIndex,
                            onClick = {
                                onSelectedIndexChange(index)
                                item.onClick?.invoke()
                            }
                        )
                    }
                )
            }
            GlassDropdownPreference(
                entry = entry,
                title = title,
                backdrop = scope.pageBackdrop,
                modifier = modifier,
                summary = summary,
                renderInRootScaffold = scope.popupInRootScaffold,
                collapseOnSelection = true
            )
        }
    } else if (plainOptions) {
        OverlayDropdownPreference(
            items = items.map { it.text },
            selectedIndex = selectedIndex,
            title = title,
            onSelectedIndexChange = { index ->
                onSelectedIndexChange(index)
                items[index].onClick?.invoke()
            },
            modifier = modifier,
            summary = summary,
            renderInRootScaffold = scope.popupInRootScaffold
        )
    } else {
        val entry = remember(items, selectedIndex) {
            DropdownEntry(
                items = items.mapIndexed { index, item ->
                    item.copy(
                        selected = index == selectedIndex,
                        onClick = {
                            onSelectedIndexChange(index)
                            item.onClick?.invoke()
                        }
                    )
                }
            )
        }
        OverlayDropdownPreference(
            entry = entry,
            title = title,
            modifier = modifier,
            summary = summary,
            renderInRootScaffold = scope.popupInRootScaffold,
            collapseOnSelection = true
        )
    }
}
