package com.neoruaa.xhsdn.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.input.nestedscroll.nestedScroll
import top.yukonga.miuix.kmp.basic.ScrollBehavior
import top.yukonga.miuix.kmp.blur.BlendColorEntry
import top.yukonga.miuix.kmp.blur.BlurColors
import top.yukonga.miuix.kmp.blur.LayerBackdrop
import top.yukonga.miuix.kmp.blur.layerBackdrop
import top.yukonga.miuix.kmp.blur.textureBlur
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.utils.overScrollVertical
import top.yukonga.miuix.kmp.utils.scrollEndHaptic

/** Creates an independent page-body backdrop so transitioning routes never collide. */
@Composable
fun rememberMiuixTopBarBackdrop(): LayerBackdrop? = rememberMiuixBackdrop(useMiuixOs4())

@Composable
fun Modifier.miuixTopBarBlur(backdrop: LayerBackdrop?): Modifier {
    if (backdrop == null) return this
    return then(
        Modifier.textureBlur(
            backdrop = backdrop,
            shape = RectangleShape,
            blurRadius = 25f,
            colors = BlurColors(
                blendColors = listOf(
                    BlendColorEntry(
                        color = MiuixTheme.colorScheme.surface.copy(alpha = 0.8f)
                    )
                )
            )
        )
    )
}

@Composable
fun LayerBackdrop?.miuixTopBarColor(): Color =
    if (this == null) MiuixTheme.colorScheme.surface else Color.Transparent

fun Modifier.miuixBackdropSource(backdrop: LayerBackdrop?): Modifier =
    backdrop?.let { then(Modifier.layerBackdrop(it)) } ?: this

@Composable
fun Modifier.miuixVerticalScrollEffects(scrollBehavior: ScrollBehavior? = null): Modifier {
    val state = scrollBehavior?.state
    val onOffsetChanged: ((Float) -> Unit)? = remember(state) {
        state?.let { bar -> { offset -> bar.overscrollOffset = offset } }
    }
    val effects = scrollEndHaptic().overScrollVertical(onOffsetChanged = onOffsetChanged)
    return if (scrollBehavior != null) effects.nestedScroll(scrollBehavior.nestedScrollConnection) else effects
}
