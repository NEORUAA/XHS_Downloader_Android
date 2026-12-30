package com.neoruaa.xhsdn.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import top.yukonga.miuix.kmp.basic.TabRowWithContour
import top.yukonga.miuix.kmp.blur.Backdrop
import top.yukonga.miuix.kmp.blur.rememberLayerBackdrop
import top.yukonga.miuix.kmp.glass.GlassSegmentedTabRow

@Composable
fun CapsuleTabRow(
    tabs: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    backdrop: Backdrop? = null,
    surfaceActive: Boolean = false
) {
    if (tabs.isEmpty()) return
    if (useMiuixOs4()) {
        val resolvedBackdrop = backdrop ?: rememberLayerBackdrop()
        GlassSegmentedTabRow(
            tabs = tabs,
            selectedIndex = selectedIndex,
            onSelect = onSelect,
            backdrop = resolvedBackdrop,
            modifier = modifier,
            surfaceAlpha = if (surfaceActive && backdrop != null) 1f else 0f
        )
    } else {
        TabRowWithContour(
            tabs = tabs,
            selectedTabIndex = selectedIndex,
            onTabSelected = onSelect,
            modifier = modifier
        )
    }
}
