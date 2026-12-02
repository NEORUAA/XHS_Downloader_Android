// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package com.neoruaa.xhsdn.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.updateTransition
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.changedToUp
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.layout
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.kyant.capsule.ContinuousCapsule
import kotlin.math.abs
import kotlin.math.roundToInt
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.blur.Backdrop
import top.yukonga.miuix.kmp.glass.GlassMotion
import top.yukonga.miuix.kmp.glass.GlassSegmentedTabRowDefaults
import top.yukonga.miuix.kmp.glass.glass
import top.yukonga.miuix.kmp.glass.glassPressScale
import top.yukonga.miuix.kmp.material.EdgeStroke
import top.yukonga.miuix.kmp.material.GlassDefaults
import top.yukonga.miuix.kmp.material.GlassMaterial
import top.yukonga.miuix.kmp.material.GlassShadow
import top.yukonga.miuix.kmp.material.GlassShadows
import top.yukonga.miuix.kmp.material.GlassShape
import top.yukonga.miuix.kmp.theme.MiuixTheme

/** The bloom, shadow, fill and blur share the continuous silhouette used by our capsule controls. */
@Composable
internal fun CapsuleSurface(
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
        label = "capsuleMaterial"
    )
    val visible by remember { derivedStateOf { progress.value > 0.001f } }
    val rectangle = remember { GlassShape(0.dp) }
    Box(
        modifier = modifier
            .dropShadow(ContinuousCapsule) {
                val scale = density / GlassDefaults.SourceDensity
                radius = shadow.radius * scale
                offset = Offset(shadow.offsetX * scale, shadow.offsetY * scale)
                color = shadow.color
                alpha = progress.value
            }
            .clip(ContinuousCapsule)
            .background(fill)
    ) {
        if (visible && backdrop != null) {
            Box(
                modifier = Modifier.matchParentSize()
                    .graphicsLayer { alpha = progress.value }
                    .glass(
                        backdrop = backdrop,
                        shape = rectangle,
                        material = material,
                        shading = false
                    )
                    .border(stroke.width, stroke.color, ContinuousCapsule)
            )
        }
        content()
    }
}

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
    val selectedTab = selectedIndex.coerceIn(tabs.indices)
    val onSelectState by rememberUpdatedState(onSelect)
    val direction = LocalLayoutDirection.current
    val density = LocalDensity.current
    val gap = with(density) { GlassSegmentedTabRowDefaults.TabGap.toPx() }
    var trackWidth by remember { mutableIntStateOf(0) }
    val slotWidth = ((trackWidth - gap * (tabs.size - 1)) / tabs.size).coerceAtLeast(0f)
    val slotStep = slotWidth + gap
    var pressedTab by remember(tabs.size) { mutableIntStateOf(-1) }
    var dragLeft by remember(tabs.size) { mutableStateOf<Float?>(null) }
    val indicatorTarget = (pressedTab.takeIf { it >= 0 } ?: selectedTab) * slotStep
    val targetLeft = dragLeft ?: indicatorTarget
    val slide = key(trackWidth, gap, tabs.size) {
        updateTransition(targetLeft, label = "tabIndicator")
    }
    val leftEdge = slide.animateFloat(
        transitionSpec = {
            if (dragLeft != null) GlassMotion.navDragFollow() else GlassMotion.edgeSpring(targetState <= initialState)
        },
        label = "tabIndicatorStart"
    ) { it }
    val rightEdge = slide.animateFloat(
        transitionSpec = {
            if (dragLeft != null) GlassMotion.navDragFollow() else GlassMotion.edgeSpring(targetState > initialState)
        },
        label = "tabIndicatorEnd"
    ) { it + slotWidth }
    val innerHeight = GlassSegmentedTabRowDefaults.Height - GlassSegmentedTabRowDefaults.TrackPadding * 2
    val pressedScale = with(density) { glassPressScale(innerHeight.toPx(), this.density) }
    val indicatorScale = animateFloatAsState(
        if (pressedTab >= 0) pressedScale else 1f,
        animationSpec = if (pressedTab >= 0) GlassMotion.pressDown() else GlassMotion.pressUp(),
        label = "tabIndicatorPress"
    )
    val indicatorColor = animateColorAsState(
        if (pressedTab >= 0) GlassSegmentedTabRowDefaults.indicatorPressedColor()
        else GlassSegmentedTabRowDefaults.indicatorColor(),
        animationSpec = if (pressedTab >= 0) GlassMotion.navPressEnter() else GlassMotion.navPressExit(),
        label = "tabIndicatorColor"
    )
    CapsuleSurface(
        backdrop = backdrop.takeIf { useMiuixOs4() },
        active = surfaceActive,
        fill = GlassSegmentedTabRowDefaults.restingTrackColor(),
        material = GlassSegmentedTabRowDefaults.material(),
        stroke = GlassSegmentedTabRowDefaults.stroke(),
        shadow = GlassShadows.Float,
        modifier = modifier.height(GlassSegmentedTabRowDefaults.Height)
    ) {
        Box(
            modifier = Modifier.fillMaxHeight()
                .padding(GlassSegmentedTabRowDefaults.TrackPadding)
                .onSizeChanged { trackWidth = it.width }
                .pointerInput(tabs.size, gap, direction) {
                    awaitEachGesture {
                        val down = awaitFirstDown(requireUnconsumed = false)
                        val width = size.width.toFloat()
                        val slot = (width - gap * (tabs.size - 1)) / tabs.size
                        if (slot <= 0f) return@awaitEachGesture
                        fun logicalX(x: Float) = if (direction == LayoutDirection.Ltr) x else width - x
                        fun tabAt(x: Float) = (x / (slot + gap)).toInt().coerceIn(tabs.indices)
                        val start = logicalX(down.position.x)
                        val grabOffset = start - tabAt(start) * (slot + gap)
                        pressedTab = tabAt(start)
                        try {
                            while (true) {
                                val change = awaitPointerEvent().changes.firstOrNull { it.id == down.id } ?: break
                                if (change.isConsumed) break
                                val x = logicalX(change.position.x)
                                if (!change.pressed) {
                                    // The child handles taps inside its tab. The track handles gaps and drags.
                                    if (change.changedToUp()) {
                                        change.consume()
                                        onSelectState(tabAt(x))
                                    }
                                    break
                                }
                                if (dragLeft == null && abs(x - start) <= viewConfiguration.touchSlop) continue
                                dragLeft = (x - grabOffset).coerceIn(0f, width - slot)
                                pressedTab = tabAt(x)
                                change.consume()
                            }
                        } finally {
                            pressedTab = -1
                            dragLeft = null
                        }
                    }
                }
        ) {
            Box(
                modifier = Modifier.fillMaxHeight()
                    .layout { measurable, constraints ->
                        val initialSlot = ((constraints.maxWidth - gap * (tabs.size - 1)) / tabs.size).coerceAtLeast(0f)
                        val initialLeft = selectedTab * (initialSlot + gap)
                        val initial = rightEdge.value <= leftEdge.value
                        val left = if (initial) initialLeft else leftEdge.value
                        val right = if (initial) initialLeft + initialSlot else rightEdge.value
                        val start = left.roundToInt().coerceIn(0, constraints.maxWidth)
                        val end = right.roundToInt().coerceIn(start, constraints.maxWidth)
                        val placeable = measurable.measure(constraints.copy(minWidth = end - start, maxWidth = end - start))
                        layout(constraints.maxWidth, placeable.height) { placeable.placeRelative(start, 0) }
                    }
                    .graphicsLayer {
                        val shrink = (1f - indicatorScale.value) * size.height
                        scaleX = if (size.width > 0f) (1f - shrink / size.width).coerceIn(0f, 1f) else 1f
                        scaleY = indicatorScale.value
                    }
                    .background(indicatorColor.value, ContinuousCapsule)
            )
            Row(
                modifier = Modifier.fillMaxHeight().selectableGroup(),
                horizontalArrangement = Arrangement.spacedBy(GlassSegmentedTabRowDefaults.TabGap)
            ) {
                tabs.forEachIndexed { index, label ->
                    key(index) {
                        val selected = index == selectedTab
                        Box(
                            modifier = Modifier.weight(1f).fillMaxHeight()
                                .clip(ContinuousCapsule)
                                .selectable(
                                    selected = selected, role = Role.Tab, interactionSource = null, indication = null,
                                    onClick = { onSelect(index) }
                                )
                                .graphicsLayer { alpha = if (pressedTab == index) 0.6f else 1f }
                                .padding(horizontal = GlassSegmentedTabRowDefaults.TabPaddingHorizontal),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = label,
                                style = if (selected) MiuixTheme.textStyles.subtitle else MiuixTheme.textStyles.body2,
                                color = if (selected && MiuixTheme.isDynamicColor) MiuixTheme.colorScheme.primary else MiuixTheme.colorScheme.onSurface,
                                textAlign = TextAlign.Center, maxLines = 1, overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
    }
}
