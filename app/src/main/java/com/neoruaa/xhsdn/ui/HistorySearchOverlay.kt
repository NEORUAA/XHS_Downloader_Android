// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package com.neoruaa.xhsdn.ui

import androidx.compose.animation.core.Easing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.updateTransition
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusGroup
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.clearText
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlurEffect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.navigationevent.NavigationEventInfo
import androidx.navigationevent.compose.NavigationBackHandler
import androidx.navigationevent.compose.rememberNavigationEventState
import com.neoruaa.xhsdn.R
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.sin
import kotlin.math.sqrt
import kotlinx.coroutines.flow.distinctUntilChanged
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.IconButton
import top.yukonga.miuix.kmp.basic.SearchClearButton
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.blur.Backdrop
import top.yukonga.miuix.kmp.blur.BlendColorEntry
import top.yukonga.miuix.kmp.blur.BlurDefaults
import top.yukonga.miuix.kmp.blur.ProgressiveBlur
import top.yukonga.miuix.kmp.blur.progressiveTextureBlur
import top.yukonga.miuix.kmp.blur.rememberLayerBackdrop
import top.yukonga.miuix.kmp.glass.GlassSearchOverlayDefaults
import top.yukonga.miuix.kmp.glass.GlassTopAppBarDefaults
import top.yukonga.miuix.kmp.glass.glass
import top.yukonga.miuix.kmp.glass.glassSearchBarTransition
import top.yukonga.miuix.kmp.glass.rememberGlassSearchBarAlpha
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.symbol.Close
import top.yukonga.miuix.kmp.icon.symbol.Search
import top.yukonga.miuix.kmp.material.EdgeStroke
import top.yukonga.miuix.kmp.material.GlassCapsule
import top.yukonga.miuix.kmp.material.GlassDefaults
import top.yukonga.miuix.kmp.material.GlassMaterial
import top.yukonga.miuix.kmp.material.GlassShadow
import top.yukonga.miuix.kmp.material.GlassShape
import top.yukonga.miuix.kmp.squircle.rememberSquircleShape
import top.yukonga.miuix.kmp.symbol.toImageVector
import top.yukonga.miuix.kmp.theme.MiuixTheme

private val SearchOverlayProgressiveGradient = ProgressiveBlur.Top.copy(curve = 0.5f)

// Map one second of spring motion onto the 400ms search transition.
private val SearchModeEasing: Easing = run {
    val omega = 2.0 * PI / 0.75f
    val stiffness = (omega * omega).toFloat()
    val damping = (0.98f * 2.0 * omega).toFloat()
    val decay = -damping / 2f
    val frequency = sqrt(-(damping.toDouble() * damping - stiffness.toDouble() * 4)).toFloat() / 2f
    val sineCoefficient = decay / frequency
    Easing { fraction ->
        (
            1.0 + exp((decay * fraction).toDouble()) *
                (-cos((frequency * fraction).toDouble()) + sineCoefficient * sin((frequency * fraction).toDouble()))
            ).toFloat()
    }
}

/** Isolates focus and accessibility semantics to whichever layer is active. */
internal fun Modifier.searchLayerActive(active: Boolean): Modifier = this
    .focusProperties {
        onEnter = {
            if (!active) cancelFocusChange()
        }
    }
    .focusGroup()
    .then(if (active) Modifier else Modifier.clearAndSetSemantics { })

/**
 * Glass search overlay aligned with miuix-skills `GlassSearchOverlay` visuals and transitions,
 * while preserving localized cancel/clear accessibility labels and active query across recreation.
 */
@Composable
internal fun HistorySearchOverlay(
    expanded: Boolean,
    onQueryChange: (String) -> Unit,
    onQueryClear: () -> Unit,
    onDismissRequest: () -> Unit,
    state: LazyListState,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.(String, Dp) -> Unit,
) {
    val label = stringResource(R.string.main_search_history)
    val windowLayout = rememberWindowLayoutInfo()
    val transition = updateTransition(expanded, label = "glassSearch")
    val progress = transition.animateFloat(
        transitionSpec = { tween(400, easing = SearchModeEasing) },
        label = "glassSearchGeometry",
    ) { if (it) 1f else 0f }
    val cancelAlpha = transition.animateFloat(
        transitionSpec = { tween(150, delayMillis = if (targetState) 100 else 0, easing = LinearEasing) },
        label = "glassSearchCancelMaterial",
    ) { if (it) 1f else 0f }

    var savedQuery by rememberSaveable { mutableStateOf("") }
    var exitQuery by remember { mutableStateOf<String?>(null) }
    val queryState = rememberTextFieldState(initialText = savedQuery)
    val focusRequester = remember { FocusRequester() }
    val focusManager = LocalFocusManager.current
    val keyboard = LocalSoftwareKeyboardController.current
    val direction = LocalLayoutDirection.current
    val density = LocalDensity.current
    val topSafeInsets = safeWindowInsets().only(WindowInsetsSides.Top)
    val topInsetPx = topSafeInsets.getTop(density)
    val active = expanded || transition.currentState || transition.isRunning

    LaunchedEffect(queryState, expanded) {
        if (!expanded) return@LaunchedEffect
        snapshotFlow { queryState.text.toString() }
            .distinctUntilChanged()
            .collect { text ->
                savedQuery = text
                onQueryChange(text)
            }
    }

    LaunchedEffect(expanded) {
        if (expanded) {
            exitQuery = null
            if (savedQuery.isNotEmpty() && queryState.text.toString() != savedQuery) {
                queryState.setTextAndPlaceCursorAtEnd(savedQuery)
            }
            focusRequester.requestFocus()
            keyboard?.show()
        } else {
            val snapshot = queryState.text.toString()
            if (active) {
                exitQuery = snapshot
                focusManager.clearFocus()
                keyboard?.hide()
            } else {
                onQueryClear()
            }
            savedQuery = ""
            queryState.clearText()
        }
    }

    LaunchedEffect(active) {
        if (!active) {
            if (exitQuery != null) {
                exitQuery = null
                onQueryClear()
            }
        }
    }

    if (!active) return

    NavigationBackHandler(
        state = rememberNavigationEventState(currentInfo = NavigationEventInfo.None),
        isBackEnabled = expanded,
        onBackCompleted = onDismissRequest,
    )

    val colors = MiuixTheme.colorScheme
    val blurEnabled = useMiuixOs4()
    val backdrop = if (blurEnabled) rememberLayerBackdrop() else null
    val resultTopPadding = with(density) { topInsetPx.toDp() } + GlassSearchOverlayDefaults.BarHeight +
        GlassSearchOverlayDefaults.VerticalPadding * 2
    val glassThreshold = with(density) { (GlassSearchOverlayDefaults.VerticalPadding + 12.dp).toPx() }
    val displayedQuery = if (expanded) queryState.text.toString() else (exitQuery ?: "")
    val offset = remember(state) {
        {
            when {
                state.layoutInfo.totalItemsCount == 0 -> 0f
                state.firstVisibleItemIndex > 0 -> Float.MAX_VALUE
                else -> state.firstVisibleItemScrollOffset.toFloat()
            }
        }
    }
    val hasOverlap by remember(displayedQuery, offset, glassThreshold) {
        derivedStateOf { displayedQuery.isNotBlank() && offset() > glassThreshold }
    }
    val material = GlassSearchOverlayDefaults.material()
    val stroke = GlassSearchOverlayDefaults.stroke()
    val shadow = GlassSearchOverlayDefaults.shadow()
    val mutedColor = if (MiuixTheme.isDynamicColor) colors.onSurfaceVariantSummary else colors.disabledOnSurface
    val searchIcon = remember { MiuixIcons.Symbol.Search.toImageVector() }
    val closeIcon = remember { MiuixIcons.Symbol.Close.toImageVector() }

    Box(
        modifier = modifier
            .fillMaxSize()
            .searchLayerActive(active = expanded)
            .onPreviewKeyEvent {
                if (it.key == Key.Escape && it.type == KeyEventType.KeyUp) {
                    onDismissRequest()
                    true
                } else {
                    false
                }
            },
    ) {
        // Block input through the faded bar and its padding until exit completes.
        Box(
            modifier = Modifier
                .matchParentSize()
                .drawBehind { drawRect(colors.surface.copy(alpha = progress.value.coerceIn(0f, 1f))) }
                .clickable(interactionSource = null, indication = null) { keyboard?.hide() },
        )
        Box(Modifier.fillMaxSize().graphicsLayer { alpha = progress.value }.imePadding()) {
            Column(Modifier.fillMaxSize().miuixBackdropSource(backdrop).background(colors.surface)) {
                content(displayedQuery, resultTopPadding)
            }
            val ramp = with(density) { GlassTopAppBarDefaults.ProgressiveBlurRampDistance.toPx() }
            val bandModifier = Modifier.fillMaxWidth()
                .height(resultTopPadding + GlassSearchOverlayDefaults.ProgressiveBlurOverhang)
                .graphicsLayer { alpha = if (displayedQuery.isBlank()) 0f else (offset() / ramp).coerceIn(0f, 1f) }
            if (backdrop != null) {
                val blend = remember(colors.surface) { listOf(BlendColorEntry(colors.surface.copy(alpha = 0.3f))) }
                val bandActive by remember(displayedQuery, offset) {
                    derivedStateOf { displayedQuery.isNotBlank() && offset() > 0f }
                }
                Box(
                    bandModifier.progressiveTextureBlur(
                        backdrop = backdrop,
                        shape = RectangleShape,
                        gradient = SearchOverlayProgressiveGradient,
                        blurRadius = GlassTopAppBarDefaults.ProgressiveBlurRadius.value,
                        colors = BlurDefaults.blurColors(blendColors = blend),
                        enabled = bandActive
                    )
                )
            } else {
                Box(
                    bandModifier.background(
                        Brush.verticalGradient(
                            0f to colors.surface,
                            0.82f to colors.surface.copy(alpha = 0.85f),
                            1f to Color.Transparent
                        )
                    )
                )
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .windowInsetsPadding(topSafeInsets)
                    .padding(
                        start = windowLayout.contentStartPadding + GlassSearchOverlayDefaults.HorizontalPadding,
                        end = windowLayout.contentEndPadding + GlassSearchOverlayDefaults.HorizontalPadding,
                        top = GlassSearchOverlayDefaults.VerticalPadding,
                        bottom = GlassSearchOverlayDefaults.VerticalPadding,
                    )
                    .graphicsLayer { translationY = -topInsetPx * (1f - progress.value) },
            ) {
                BasicTextField(
                    state = queryState,
                    enabled = expanded,
                    lineLimits = TextFieldLineLimits.SingleLine,
                    textStyle = MiuixTheme.textStyles.body1.copy(color = colors.onSurface),
                    cursorBrush = SolidColor(colors.primary),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                    onKeyboardAction = { keyboard?.hide() },
                    modifier = Modifier
                        .fillMaxWidth()
                        .layout { measurable, constraints ->
                            val endSpace = (54.dp.toPx() * progress.value).toInt()
                            val width = (constraints.maxWidth - endSpace).coerceAtLeast(0)
                            val placeable = measurable.measure(constraints.copy(minWidth = width, maxWidth = width))
                            layout(constraints.maxWidth, placeable.height) {
                                placeable.placeRelative(0, 0)
                            }
                        }
                        .height(GlassSearchOverlayDefaults.BarHeight)
                        .focusRequester(focusRequester)
                        .semantics { contentDescription = label },
                    decorator = { field ->
                        SearchPillSurface(
                            backdrop = backdrop,
                            active = expanded && hasOverlap,
                            fill = colors.surfaceContainerHigh,
                            material = material,
                            stroke = stroke,
                            shadow = shadow,
                            modifier = Modifier.fillMaxSize()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(horizontal = 16.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Icon(searchIcon, contentDescription = null, modifier = Modifier.size(28.dp), tint = mutedColor)
                                Box(Modifier.weight(1f)) {
                                    if (queryState.text.isEmpty()) {
                                        Text(
                                            label,
                                            color = mutedColor,
                                            style = MiuixTheme.textStyles.body1,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    field()
                                }
                                if (queryState.text.isNotEmpty()) {
                                    SearchClearButton(
                                        onClick = {
                                            savedQuery = ""
                                            queryState.clearText()
                                            onQueryClear()
                                            focusRequester.requestFocus()
                                        },
                                        modifier = Modifier.size(24.dp),
                                        contentDescription = stringResource(R.string.common_clear_search)
                                    )
                                }
                            }
                        }
                    },
                )
                Box(
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .graphicsLayer {
                            val fraction = progress.value
                            translationX = 66.dp.toPx() * (1f - fraction) * if (direction == LayoutDirection.Ltr) 1f else -1f
                            scaleX = fraction
                            scaleY = fraction
                            alpha = cancelAlpha.value
                            val blur = 50f * (1f - cancelAlpha.value)
                            renderEffect = if (blurEnabled && blur > 0.5f) BlurEffect(blur, blur, TileMode.Decal) else null
                        },
                ) {
                    SearchPillSurface(
                        backdrop = backdrop,
                        active = expanded && hasOverlap,
                        fill = colors.surfaceContainerHigh,
                        material = material,
                        stroke = stroke,
                        shadow = shadow,
                        modifier = Modifier.size(GlassSearchOverlayDefaults.BarHeight)
                    ) {
                        IconButton(onClick = onDismissRequest, enabled = expanded, modifier = Modifier.fillMaxSize()) {
                            Icon(
                                closeIcon,
                                contentDescription = stringResource(R.string.cancel),
                                modifier = Modifier.size(28.dp),
                                tint = colors.onSurface
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SearchPillSurface(
    backdrop: Backdrop?,
    active: Boolean,
    fill: Color,
    material: GlassMaterial,
    stroke: EdgeStroke,
    shadow: GlassShadow,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val progress = animateFloatAsState(
        targetValue = if (active && backdrop != null) 1f else 0f,
        animationSpec = tween(450, easing = LinearEasing),
        label = "searchPillMaterial"
    )
    val visible by remember { derivedStateOf { progress.value > 0.001f } }
    val pillShape = rememberSquircleShape(GlassCapsule)
    val glassShape = remember { GlassShape(GlassSearchOverlayDefaults.BarHeight / 2) }
    Box(
        modifier = modifier
            .dropShadow(pillShape) {
                val scale = density / GlassDefaults.SourceDensity
                radius = shadow.radius * scale
                offset = Offset(shadow.offsetX * scale, shadow.offsetY * scale)
                color = shadow.color
                alpha = progress.value
            }
            .clip(pillShape)
            .background(fill)
    ) {
        if (visible && backdrop != null) {
            Box(
                modifier = Modifier.matchParentSize()
                    .graphicsLayer { alpha = progress.value }
                    .glass(
                        backdrop = backdrop,
                        shape = glassShape,
                        material = material,
                        shading = false
                    )
                    .border(stroke.width, stroke.color, pillShape)
            )
        }
        content()
    }
}

@Composable
internal fun rememberHistorySearchBarAlpha(expanded: Boolean): State<Float> =
    rememberGlassSearchBarAlpha(expanded)

@Composable
internal fun Modifier.historySearchBarTransition(expanded: Boolean, barAlpha: () -> Float): Modifier =
    glassSearchBarTransition(expanded, blurEnabled = useMiuixOs4(), barAlpha = barAlpha)
