// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package com.neoruaa.xhsdn.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.ScrollableState
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.captionBar
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.State
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.disabled
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.IconButton
import top.yukonga.miuix.kmp.basic.ScrollBehavior
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.basic.TopAppBar
import top.yukonga.miuix.kmp.basic.TopAppBarDefaults
import top.yukonga.miuix.kmp.blur.LayerBackdrop
import top.yukonga.miuix.kmp.glass.GlassIconButton
import top.yukonga.miuix.kmp.glass.GlassTopAppBar
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.symbol.Back
import top.yukonga.miuix.kmp.icon.symbol.ChevronBackward
import top.yukonga.miuix.kmp.symbol.toImageVector
import top.yukonga.miuix.kmp.theme.MiuixTheme

@Immutable
data class WindowLayoutInfo(
    val isWideScreen: Boolean,
    val contentStartPadding: Dp,
    val contentEndPadding: Dp,
    val topBarContentStartPadding: Dp,
    val topBarContentEndPadding: Dp
)

@Composable
internal fun safeWindowInsets(): WindowInsets =
    WindowInsets.systemBars
        .union(WindowInsets.captionBar)
        .union(WindowInsets.displayCutout)

@Composable
fun rememberWindowLayoutInfo(
    maxContentWidth: Dp = 840.dp
): WindowLayoutInfo {
    val configuration = LocalConfiguration.current
    val density = LocalDensity.current
    val containerSize = LocalWindowInfo.current.containerSize
    val layoutDirection = LocalLayoutDirection.current
    val horizontalInsets = safeWindowInsets().asPaddingValues()
    val windowWidth = if (containerSize.width > 0) {
        with(density) { containerSize.width.toDp() }
    } else {
        configuration.screenWidthDp.dp
    }
    val windowHeight = if (containerSize.height > 0) {
        with(density) { containerSize.height.toDp() }
    } else {
        configuration.screenHeightDp.dp
    }
    val startInset = horizontalInsets.calculateStartPadding(layoutDirection)
    val endInset = horizontalInsets.calculateEndPadding(layoutDirection)
    val availableWidth = (windowWidth - startInset - endInset).coerceAtLeast(0.dp)
    val centeredPadding = ((windowWidth - maxContentWidth) / 2).coerceAtLeast(0.dp)
    val startPadding = maxOf(centeredPadding, startInset)
    val endPadding = maxOf(centeredPadding, endInset)
    val topBarStartPadding = (startPadding - startInset).coerceAtLeast(0.dp)
    val topBarEndPadding = (endPadding - endInset).coerceAtLeast(0.dp)
    val isWideScreen = availableWidth >= 600.dp &&
        (windowWidth >= 840.dp || windowHeight < windowWidth * 1.2f)

    return remember(
        isWideScreen,
        startPadding,
        endPadding,
        topBarStartPadding,
        topBarEndPadding
    ) {
        WindowLayoutInfo(
            isWideScreen = isWideScreen,
            contentStartPadding = startPadding,
            contentEndPadding = endPadding,
            topBarContentStartPadding = topBarStartPadding,
            topBarContentEndPadding = topBarEndPadding
        )
    }
}

@Composable
internal fun rememberContentUnderTopBar(
    scrollableState: ScrollableState,
    scrollBehavior: ScrollBehavior
): State<Boolean> = remember(scrollableState, scrollBehavior) {
    derivedStateOf { scrollableState.canScrollBackward || scrollBehavior.state.overscrollOffset < -1f }
}

@Composable
fun AdaptiveTopAppBar(
    title: String,
    isWideScreen: Boolean,
    modifier: Modifier = Modifier,
    backdrop: LayerBackdrop? = null,
    navigationIcon: @Composable () -> Unit = {},
    actions: @Composable RowScope.() -> Unit = {},
    bottomContent: @Composable () -> Unit = {},
    scrollBehavior: ScrollBehavior? = null,
    contentModifier: Modifier = Modifier,
    defaultWindowInsetsPadding: Boolean = true,
    isContentScrolled: Boolean? = null
) {
    if (useMiuixOs4()) {
        val scrolled by remember(scrollBehavior, isContentScrolled) {
            derivedStateOf {
                isContentScrolled ?: scrollBehavior?.state?.let {
                    it.contentOffset < -1f || it.overscrollOffset < -1f
                } ?: true
            }
        }
        GlassTopAppBar(
            title = title,
            modifier = modifier,
            contentModifier = contentModifier,
            expandable = !isWideScreen,
            isContentScrolled = scrolled,
            progressiveBlur = backdrop != null,
            backdrop = backdrop,
            scrollBehavior = scrollBehavior,
            defaultWindowInsetsPadding = defaultWindowInsetsPadding,
            navigationIcon = navigationIcon,
            actions = actions,
            bottomContent = bottomContent
        )
    } else {
        TopAppBar(
            title = title,
            modifier = modifier.then(contentModifier).miuixTopBarBlur(backdrop),
            expandable = !isWideScreen,
            color = backdrop.miuixTopBarColor(),
            navigationIcon = navigationIcon,
            actions = actions,
            bottomContent = bottomContent,
            scrollBehavior = scrollBehavior,
            defaultWindowInsetsPadding = defaultWindowInsetsPadding
        )
    }
}

/** Sheet titles keep their count visible, fitting between the controls when space is tight. */
@Composable
internal fun FixedSmallTopAppBar(
    title: String,
    modifier: Modifier = Modifier,
    color: Color = MiuixTheme.colorScheme.surface,
    navigationIcon: @Composable () -> Unit = {},
    actions: @Composable RowScope.() -> Unit = {},
    navigationIconPadding: Dp,
    actionIconPadding: Dp,
    centerHeight: Dp = TopAppBarDefaults.SmallTopAppBarCenterHeight
) {
    val titleFontSize = MiuixTheme.textStyles.title3.fontSize
    val titleAutoSize = remember(titleFontSize) {
        TextAutoSize.StepBased(minFontSize = 14.sp, maxFontSize = titleFontSize)
    }
    Layout(
        content = {
            Box(Modifier.padding(start = navigationIconPadding)) { navigationIcon() }
            Box(Modifier.padding(horizontal = 8.dp)) {
                Text(
                    text = title,
                    color = MiuixTheme.colorScheme.onSurface,
                    maxLines = 1,
                    fontSize = titleFontSize,
                    autoSize = titleAutoSize,
                    fontWeight = FontWeight.Medium,
                    overflow = TextOverflow.StartEllipsis,
                    softWrap = false
                )
            }
            Row(
                modifier = Modifier.padding(end = actionIconPadding),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically,
                content = actions
            )
        },
        modifier = modifier
            .background(color)
            .pointerInput(Unit) { detectTapGestures { } }
    ) { measurables, constraints ->
        val looseConstraints = constraints.copy(minWidth = 0, minHeight = 0)
        val navigation = measurables[0].measure(looseConstraints)
        val actionsPlaceable = measurables[2].measure(looseConstraints)
        val availableTitleWidth = if (constraints.hasBoundedWidth) {
            (constraints.maxWidth - navigation.width - actionsPlaceable.width).coerceAtLeast(0)
        } else Constraints.Infinity
        val titlePlaceable = measurables[1].measure(looseConstraints.copy(maxWidth = availableTitleWidth))
        val width = if (constraints.hasBoundedWidth) constraints.maxWidth else {
            (navigation.width + titlePlaceable.width + actionsPlaceable.width).coerceAtLeast(constraints.minWidth)
        }
        val centerY = centerHeight.roundToPx() / 2
        val titleY = centerY - titlePlaceable.height / 2
        val contentTop = maxOf(TopAppBarDefaults.CollapsedHeight.roundToPx(), titleY + titlePlaceable.height)
        layout(width, contentTop) {
            navigation.placeRelative(0, centerY - navigation.height / 2)
            actionsPlaceable.placeRelative(width - actionsPlaceable.width, centerY - actionsPlaceable.height / 2)
            val leadingWidth = if (layoutDirection == LayoutDirection.Ltr) navigation.width else actionsPlaceable.width
            val trailingWidth = if (layoutDirection == LayoutDirection.Ltr) actionsPlaceable.width else navigation.width
            var titleX = (width - titlePlaceable.width) / 2
            if (titleX < leadingWidth) {
                titleX = leadingWidth
            } else if (titleX + titlePlaceable.width > width - trailingWidth) {
                titleX = width - trailingWidth - titlePlaceable.width
            }
            titlePlaceable.place(titleX, titleY)
        }
    }
}

@Composable
internal fun TopAppBarBackButton(
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val os4 = useMiuixOs4()
    val direction = LocalLayoutDirection.current
    val imageVector = remember(os4) {
        (if (os4) MiuixIcons.Symbol.ChevronBackward else MiuixIcons.Symbol.Back).toImageVector()
    }
    TopAppBarIconButton(
        imageVector = imageVector,
        contentDescription = contentDescription,
        onClick = onClick,
        modifier = modifier,
        iconModifier = Modifier.graphicsLayer {
            scaleX = if (direction == LayoutDirection.Rtl) -1f else 1f
        }
    )
}

@Composable
fun TopAppBarIconButton(
    imageVector: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    iconModifier: Modifier = Modifier
) {
    val useOs4 = useMiuixOs4()
    if (useOs4) {
        // GlassIconButton has no enabled parameter in 0.9.5-rc08. Block input before its clickable.
        val disabledModifier = if (enabled) Modifier else Modifier
            .clearAndSetSemantics {
                this.contentDescription = contentDescription
                role = Role.Button
                disabled()
                this.onClick { false }
            }
            .focusProperties { canFocus = false }
            .onPreviewKeyEvent { true }
            .pointerInput(Unit) {
                awaitPointerEventScope {
                    while (true) {
                        awaitPointerEvent(PointerEventPass.Initial).changes.forEach { it.consume() }
                    }
                }
            }
        GlassIconButton(
            onClick = { if (enabled) onClick() },
            modifier = modifier.then(disabledModifier)
        ) {
            Icon(
                imageVector = imageVector,
                contentDescription = contentDescription,
                modifier = Modifier.size(28.dp).then(iconModifier),
                tint = if (enabled) MiuixTheme.colorScheme.onSurface else MiuixTheme.colorScheme.disabledOnSurface
            )
        }
        return
    }
    IconButton(
        onClick = onClick,
        modifier = if (enabled) modifier else modifier.clearAndSetSemantics {
            this.contentDescription = contentDescription
            role = Role.Button
            disabled()
            this.onClick { false }
        },
        enabled = enabled,
        minHeight = 35.dp,
        minWidth = 35.dp
    ) {
        Icon(
            imageVector = imageVector,
            contentDescription = contentDescription,
            modifier = Modifier.size(24.dp).then(iconModifier),
            tint = if (enabled) {
                MiuixTheme.colorScheme.onSurface
            } else {
                MiuixTheme.colorScheme.disabledOnSurface
            }
        )
    }
}

@Composable
fun ActionIconButton(
    imageVector: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    tint: Color = MiuixTheme.colorScheme.onSecondaryContainer
) {
    IconButton(
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        minHeight = 35.dp,
        minWidth = 35.dp,
        backgroundColor = MiuixTheme.colorScheme.secondaryContainer
    ) {
        Icon(
            imageVector = imageVector,
            contentDescription = contentDescription,
            tint = tint,
            modifier = Modifier.size(20.dp)
        )
    }
}
