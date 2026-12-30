package com.neoruaa.xhsdn.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.foundation.text.input.KeyboardActionHandler
import androidx.compose.foundation.text.input.OutputTransformation
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.GraphicsLayerScope
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.SubcomposeLayout
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import top.yukonga.miuix.kmp.basic.Button
import top.yukonga.miuix.kmp.basic.ButtonDefaults
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.basic.TextField
import top.yukonga.miuix.kmp.basic.TopAppBarDefaults
import top.yukonga.miuix.kmp.blur.Backdrop
import top.yukonga.miuix.kmp.blur.LayerBackdrop
import top.yukonga.miuix.kmp.blur.layerBackdrop
import top.yukonga.miuix.kmp.blur.rememberLayerBackdrop
import top.yukonga.miuix.kmp.glass.GlassBottomSheet
import top.yukonga.miuix.kmp.glass.GlassBottomSheetDefaults
import top.yukonga.miuix.kmp.glass.GlassDialog
import top.yukonga.miuix.kmp.glass.GlassDialogButton
import top.yukonga.miuix.kmp.glass.GlassDialogButtonRole
import top.yukonga.miuix.kmp.glass.GlassTextField
import top.yukonga.miuix.kmp.layout.BottomSheetDefaults
import top.yukonga.miuix.kmp.overlay.OverlayBottomSheet
import top.yukonga.miuix.kmp.overlay.OverlayDialog
import top.yukonga.miuix.kmp.theme.MiuixTheme

private val LocalOverlayBackdrop = staticCompositionLocalOf<Backdrop?> { null }

@Composable
fun MiuixDialog(
    show: Boolean,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    title: String? = null,
    summary: String? = null,
    onDismissFinished: () -> Unit = {},
    content: @Composable ColumnScope.() -> Unit
) {
    val scope = LocalMiuixComponentScope.current
    if (scope.useOs4) {
        val backdrop = LocalOverlayBackdrop.current ?: scope.pageBackdrop
        val dialogBackdrop = rememberLayerBackdrop()
        val nestedBackdrop = rememberOverlayBackdrop(backdrop, dialogBackdrop)
        GlassDialog(
            show = show,
            onDismissRequest = onDismissRequest,
            modifier = modifier.layerBackdrop(dialogBackdrop),
            backdrop = backdrop,
            title = title,
            summary = summary,
            renderInRootScaffold = scope.popupInRootScaffold,
            onDismissFinished = onDismissFinished
        ) {
            CompositionLocalProvider(LocalOverlayBackdrop provides nestedBackdrop) {
                Column(Modifier.fillMaxWidth(), content = content)
            }
        }
    } else {
        OverlayDialog(
            show = show,
            onDismissRequest = onDismissRequest,
            modifier = modifier,
            title = title,
            summary = summary,
            renderInRootScaffold = scope.popupInRootScaffold,
            onDismissFinished = onDismissFinished
        ) {
            Column(Modifier.fillMaxWidth(), content = content)
        }
    }
}

@Composable
fun MiuixDialogTextField(
    state: TextFieldState,
    modifier: Modifier = Modifier,
    label: String = "",
    useLabelAsPlaceholder: Boolean = false,
    enabled: Boolean = true,
    readOnly: Boolean = false,
    lineLimits: TextFieldLineLimits = TextFieldLineLimits.SingleLine,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    onKeyboardAction: KeyboardActionHandler? = null,
    trailingIcon: @Composable (() -> Unit)? = null,
    outputTransformation: OutputTransformation? = null
) {
    if (LocalMiuixComponentScope.current.useOs4) {
        GlassTextField(
            state = state,
            modifier = modifier,
            label = label,
            useLabelAsPlaceholder = useLabelAsPlaceholder,
            enabled = enabled,
            readOnly = readOnly,
            lineLimits = lineLimits,
            keyboardOptions = keyboardOptions,
            onKeyboardAction = onKeyboardAction,
            trailingIcon = trailingIcon,
            outputTransformation = outputTransformation
        )
    } else {
        TextField(
            state = state,
            modifier = modifier,
            label = label,
            useLabelAsPlaceholder = useLabelAsPlaceholder,
            enabled = enabled,
            readOnly = readOnly,
            lineLimits = lineLimits,
            keyboardOptions = keyboardOptions,
            onKeyboardAction = onKeyboardAction,
            trailingIcon = trailingIcon,
            outputTransformation = outputTransformation
        )
    }
}

@Composable
fun MiuixDialogButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    primary: Boolean = false,
    destructive: Boolean = false
) {
    val textStyle = MiuixTheme.textStyles.button
    val autoSize = remember(textStyle.fontSize) {
        TextAutoSize.StepBased(minFontSize = 14.sp, maxFontSize = textStyle.fontSize)
    }
    if (LocalMiuixComponentScope.current.useOs4) {
        val role = when {
            destructive -> GlassDialogButtonRole.Destructive
            primary -> GlassDialogButtonRole.Primary
            else -> GlassDialogButtonRole.Normal
        }
        GlassDialogButton(
            onClick = onClick,
            modifier = modifier,
            enabled = enabled,
            role = role
        ) {
            Text(
                text = text,
                style = textStyle,
                autoSize = autoSize,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis
            )
        }
    } else {
        val colors = if (primary && !destructive) {
            ButtonDefaults.buttonColorsPrimary()
        } else {
            ButtonDefaults.buttonColors()
        }
        val textColor = when {
            destructive && enabled -> MiuixTheme.colorScheme.error
            destructive -> MiuixTheme.colorScheme.error.copy(alpha = 0.3f)
            else -> Color.Unspecified
        }
        Button(
            onClick = onClick,
            modifier = modifier,
            enabled = enabled,
            colors = colors
        ) {
            Text(
                text = text,
                style = textStyle,
                color = textColor,
                autoSize = autoSize,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun MiuixBottomSheet(
    show: Boolean,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    title: String? = null,
    allowDismiss: Boolean = true,
    startAction: @Composable (() -> Unit)? = null,
    endAction: @Composable (() -> Unit)? = null,
    onDismissFinished: () -> Unit = {},
    scrollOffset: (() -> Float)? = null,
    content: @Composable (PaddingValues) -> Unit
) {
    val scope = LocalMiuixComponentScope.current
    val horizontalPadding = BottomSheetDefaults.insideMargin.width
    val buttonSize = GlassBottomSheetDefaults.ButtonSize
    val cornerRadius = horizontalPadding + buttonSize / 2
    val bottomSafePadding = WindowInsets.systemBars
        .union(WindowInsets.displayCutout)
        .only(WindowInsetsSides.Bottom)
        .asPaddingValues()
        .calculateBottomPadding() + 16.dp
    if (scope.useOs4) {
        val backdrop = LocalOverlayBackdrop.current ?: scope.pageBackdrop
        val sheetBackdrop = rememberLayerBackdrop()
        val nestedBackdrop = rememberOverlayBackdrop(backdrop, sheetBackdrop)
        GlassBottomSheet(
            show = show,
            onDismissRequest = onDismissRequest,
            modifier = modifier.layerBackdrop(sheetBackdrop),
            backdrop = backdrop,
            progressiveBlur = true,
            scrollOffset = scrollOffset,
            cornerRadius = cornerRadius,
            allowDismiss = allowDismiss,
            insideMargin = DpSize.Zero,
            renderInRootScaffold = scope.popupInRootScaffold,
            onDismissFinished = onDismissFinished,
            headerBottomContent = {
                // The native 24.dp drag handle supplies the top inset for this concentric row.
                FixedSmallTopAppBar(
                    title = title.orEmpty(),
                    modifier = Modifier.consumeWindowInsets(WindowInsets.systemBars.only(WindowInsetsSides.Top)),
                    color = Color.Transparent,
                    navigationIconPadding = horizontalPadding,
                    actionIconPadding = horizontalPadding,
                    centerHeight = buttonSize,
                    navigationIcon = { startAction?.invoke() },
                    actions = { endAction?.invoke() }
                )
            }
        ) { innerPadding ->
            CompositionLocalProvider(LocalOverlayBackdrop provides nestedBackdrop) {
                content(
                    PaddingValues(
                        start = horizontalPadding,
                        top = innerPadding.calculateTopPadding(),
                        end = horizontalPadding,
                        bottom = bottomSafePadding
                    )
                )
            }
        }
    } else {
        var sheetCoordinates by remember { mutableStateOf<LayoutCoordinates?>(null) }
        OverlayBottomSheet(
            show = show,
            onDismissRequest = onDismissRequest,
            modifier = modifier.onGloballyPositioned { sheetCoordinates = it },
            title = null,
            cornerRadius = cornerRadius,
            allowDismiss = allowDismiss,
            insideMargin = DpSize(0.dp, 0.dp),
            backgroundColor = MiuixTheme.colorScheme.surface,
            renderInRootScaffold = scope.popupInRootScaffold,
            onDismissFinished = onDismissFinished
        ) {
            OverlaySheetContent(
                title = title,
                startAction = startAction,
                endAction = endAction,
                cornerRadius = cornerRadius,
                bottomPadding = bottomSafePadding,
                sheetCoordinates = sheetCoordinates,
                content = content
            )
        }
    }
}

/** Measures the fixed header first, then lets the scroll viewport extend underneath it. */
@Composable
private fun OverlaySheetContent(
    title: String?,
    startAction: @Composable (() -> Unit)?,
    endAction: @Composable (() -> Unit)?,
    cornerRadius: Dp,
    bottomPadding: Dp,
    sheetCoordinates: LayoutCoordinates?,
    modifier: Modifier = Modifier,
    content: @Composable (PaddingValues) -> Unit
) {
    var reservedChromeHeight by remember { mutableIntStateOf(0) }

    SubcomposeLayout(
        modifier = modifier.fillMaxWidth()
            // Keep the native drag handle above the scrolling content.
            .zIndex(-1f)
            .consumeWindowInsets(WindowInsets.systemBars.only(WindowInsetsSides.Top))
            .onGloballyPositioned { coordinates ->
                if (sheetCoordinates?.isAttached == true) {
                    reservedChromeHeight = sheetCoordinates.localPositionOf(coordinates, Offset.Zero)
                        .y.toInt().coerceAtLeast(0)
                }
            }
    ) { constraints ->
        // Reuse native chrome space while keeping the full scroll viewport and hit targets.
        val maxHeight = if (constraints.hasBoundedHeight) {
            constraints.maxHeight + reservedChromeHeight
        } else constraints.maxHeight
        val childConstraints = constraints.copy(minHeight = 0, maxHeight = maxHeight)
        val header = subcompose("sheet_header") {
            FixedSmallTopAppBar(
                title = title.orEmpty(),
                modifier = Modifier.padding(top = cornerRadius - TopAppBarDefaults.SmallTopAppBarCenterHeight / 2),
                navigationIconPadding = BottomSheetDefaults.insideMargin.width,
                actionIconPadding = BottomSheetDefaults.insideMargin.width,
                navigationIcon = { startAction?.invoke() },
                actions = { endAction?.invoke() }
            )
        }.single().measure(childConstraints)
        val contentPadding = PaddingValues(
            start = BottomSheetDefaults.insideMargin.width,
            top = header.height.toDp(),
            end = BottomSheetDefaults.insideMargin.width,
            bottom = bottomPadding
        )
        val body = subcompose("sheet_body") {
            Box(Modifier.fillMaxWidth()) { content(contentPadding) }
        }.single().measure(childConstraints)
        val height = (maxOf(header.height, body.height) - reservedChromeHeight).coerceAtLeast(0)
        layout(constraints.maxWidth, height) {
            body.placeRelative(0, -reservedChromeHeight)
            header.placeRelative(0, -reservedChromeHeight)
        }
    }
}

/** A child overlay samples its parent panel, with its own root popup kept outside the recording. */
@Composable
private fun rememberOverlayBackdrop(page: Backdrop?, panel: LayerBackdrop): Backdrop =
    remember(page, panel) {
        object : Backdrop {
            override val isCoordinatesDependent = true
            override val offsetResidualX: Float get() = page?.offsetResidualX ?: 0f
            override val offsetResidualY: Float get() = page?.offsetResidualY ?: 0f

            override fun DrawScope.drawBackdrop(
                density: Density,
                coordinates: LayoutCoordinates?,
                layerBlock: (GraphicsLayerScope.() -> Unit)?,
                downscaleFactor: Float
            ) {
                page?.let { with(it) { drawBackdrop(density, coordinates, layerBlock, downscaleFactor) } }
                with(panel) { drawBackdrop(density, coordinates, layerBlock, downscaleFactor) }
            }
        }
    }
