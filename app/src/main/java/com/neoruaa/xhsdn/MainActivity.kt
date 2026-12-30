package com.neoruaa.xhsdn

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.DocumentsContract
import android.provider.Settings
import android.os.Environment
import android.view.WindowManager
import android.widget.Toast
import androidx.core.view.WindowCompat
import androidx.activity.ComponentActivity
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.annotation.RequiresApi
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.expandVertically
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.Image
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.width
import com.neoruaa.xhsdn.utils.UrlUtils
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.lazy.staggeredgrid.rememberLazyStaggeredGridState
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.runtime.Composable
import com.neoruaa.xhsdn.utils.detectMediaType
import com.neoruaa.xhsdn.utils.createVideoThumbnail
import com.neoruaa.xhsdn.utils.decodeSampledBitmap
import com.neoruaa.xhsdn.utils.storedMediaExists
import androidx.compose.ui.platform.LocalContext
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import top.yukonga.miuix.kmp.nav.core.rememberNavBackStack
import top.yukonga.miuix.kmp.nav.core.NavDisplay
import top.yukonga.miuix.kmp.nav.core.NavDisplayEffects
import top.yukonga.miuix.kmp.nav.core.rememberNavSystemCornerRadius
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import top.yukonga.miuix.kmp.basic.Button
import top.yukonga.miuix.kmp.basic.Card
import top.yukonga.miuix.kmp.basic.CardDefaults
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.LinearProgressIndicator
import top.yukonga.miuix.kmp.basic.Scaffold
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.basic.TextButton
import top.yukonga.miuix.kmp.basic.TopAppBar
import top.yukonga.miuix.kmp.basic.rememberTopAppBarState
import top.yukonga.miuix.kmp.basic.ScrollBehavior
import top.yukonga.miuix.kmp.basic.MiuixScrollBehavior
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.symbol.Close
import top.yukonga.miuix.kmp.icon.symbol.Copy
import top.yukonga.miuix.kmp.icon.symbol.Delete
import top.yukonga.miuix.kmp.icon.symbol.Download
import top.yukonga.miuix.kmp.icon.symbol.File
import top.yukonga.miuix.kmp.icon.symbol.Info
import top.yukonga.miuix.kmp.icon.symbol.Link
import top.yukonga.miuix.kmp.icon.symbol.More
import top.yukonga.miuix.kmp.icon.symbol.Pause
import top.yukonga.miuix.kmp.icon.symbol.Play
import top.yukonga.miuix.kmp.icon.symbol.Refresh
import top.yukonga.miuix.kmp.icon.symbol.Search
import top.yukonga.miuix.kmp.icon.symbol.SelectAll
import top.yukonga.miuix.kmp.icon.symbol.Settings
import top.yukonga.miuix.kmp.symbol.toImageVector
import top.yukonga.miuix.kmp.theme.ColorSchemeMode
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.theme.ThemeController
import android.util.Size
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.combinedClickable
import java.io.File
import kotlin.math.roundToInt
import android.util.LruCache
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.clearText
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.input.InputMode
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalInputModeManager
import androidx.compose.runtime.withFrameNanos
import com.neoruaa.xhsdn.ui.AdaptiveTopAppBar
import com.neoruaa.xhsdn.ui.MiuixAppTheme
import com.neoruaa.xhsdn.ui.MiuixComponentHost
import com.neoruaa.xhsdn.ui.MiuixDialogTextField
import com.neoruaa.xhsdn.ui.safeWindowInsets
import com.neoruaa.xhsdn.ui.searchLayerActive
import com.neoruaa.xhsdn.ui.useMiuixOs4
import com.neoruaa.xhsdn.ui.TopAppBarIconButton
import com.neoruaa.xhsdn.ui.rememberContentUnderTopBar
import com.neoruaa.xhsdn.ui.CapsuleTabRow
import com.neoruaa.xhsdn.ui.HistorySearchOverlay
import com.neoruaa.xhsdn.ui.historySearchBarTransition
import com.neoruaa.xhsdn.ui.rememberHistorySearchBarAlpha
import com.neoruaa.xhsdn.ui.SelectableMediaWaterfall
import com.neoruaa.xhsdn.ui.miuixBackdropSource
import com.neoruaa.xhsdn.ui.miuixVerticalScrollEffects
import com.neoruaa.xhsdn.ui.rememberMiuixTopBarBackdrop
import com.neoruaa.xhsdn.ui.rememberWindowLayoutInfo
import com.neoruaa.xhsdn.ui.navigation.AppRoute
import com.neoruaa.xhsdn.viewmodels.MainUiState
import com.neoruaa.xhsdn.viewmodels.MainViewModel
import com.neoruaa.xhsdn.viewmodels.MediaItem
import com.neoruaa.xhsdn.viewmodels.MediaType
import com.neoruaa.xhsdn.viewmodels.SelectiveDownloadPhase
import com.neoruaa.xhsdn.feature.history.HistoryFilter
import com.neoruaa.xhsdn.feature.history.HistoryUiState
import com.neoruaa.xhsdn.feature.history.HistoryViewModel
import com.neoruaa.xhsdn.data.settings.SettingsRepository
import com.neoruaa.xhsdn.data.xhs.XhsUrlParser
import top.yukonga.miuix.kmp.basic.DropdownItem
import top.yukonga.miuix.kmp.basic.DropdownEntry
import top.yukonga.miuix.kmp.basic.DropdownImpl
import top.yukonga.miuix.kmp.basic.ListPopupColumn
import top.yukonga.miuix.kmp.basic.ListPopupDefaults
import top.yukonga.miuix.kmp.basic.PopupPositionProvider
import com.neoruaa.xhsdn.ui.MiuixDialog
import com.neoruaa.xhsdn.ui.MiuixDialogButton
import com.neoruaa.xhsdn.ui.LocalMiuixComponentScope
import top.yukonga.miuix.kmp.overlay.OverlayListPopup
import androidx.compose.ui.res.stringResource
import android.util.Log
import androidx.compose.ui.text.font.FontWeight
import com.neoruaa.xhsdn.ui.rememberOffsetPopupPositionProvider
import top.yukonga.miuix.kmp.basic.TextField
import top.yukonga.miuix.kmp.basic.IconButton
import top.yukonga.miuix.kmp.blur.LayerBackdrop
import top.yukonga.miuix.kmp.blur.layerBackdrop
import top.yukonga.miuix.kmp.blur.rememberLayerBackdrop
import top.yukonga.miuix.kmp.glass.GlassIconButton
import top.yukonga.miuix.kmp.glass.GlassIconDropdownMenu
import top.yukonga.miuix.kmp.glass.GlassPopup
import top.yukonga.miuix.kmp.glass.GlassPopupDefaults
import top.yukonga.miuix.kmp.glass.GlassPopupItem
import top.yukonga.miuix.kmp.glass.GlassFloatingActionButton
import top.yukonga.miuix.kmp.glass.GlassNavigationBarDefaults
import top.yukonga.miuix.kmp.glass.glassPopupAnchor
import top.yukonga.miuix.kmp.glass.glassPopupAnchorContent
import top.yukonga.miuix.kmp.glass.rememberGlassPopupAnchor
import top.yukonga.miuix.kmp.material.GlassDefaults
import top.yukonga.miuix.kmp.material.GlassShadows
import top.yukonga.miuix.kmp.material.GlassShape
import com.neoruaa.xhsdn.ui.ActionIconButton
import com.kyant.capsule.ContinuousCapsule
import com.neoruaa.xhsdn.data.TaskStatus
import com.neoruaa.xhsdn.ui.MiuixBottomSheet
import top.yukonga.miuix.kmp.squircle.squircleBackground
import top.yukonga.miuix.kmp.squircle.squircleSurface

// 缩略图内存缓存（最多缓存 50 张缩略图）
private val thumbnailCache = object : LruCache<String, ImageBitmap>(50) {}

class MainActivity : ComponentActivity() {
    private val viewModel: MainViewModel by viewModels()
    private val updateChecker get() = (application as XHSApplication).appContainer.updateChecker
    private val historyViewModel: HistoryViewModel by viewModels {
        HistoryViewModel.factory(
            (application as XHSApplication).appContainer.taskRepository
        )
    }
    private val settingsRepository: SettingsRepository by lazy {
        (application as XHSApplication).appContainer.settingsRepository
    }
    private val pendingRoute = mutableStateOf<AppRoute?>(null)
    private val _autoDownloadIntentUrl = mutableStateOf<String?>(null)
    private var context: Context =  this
    private var pendingStorageAction: (() -> Unit)? = null

    private val notificationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { }

    private val storagePermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { grants ->
        val granted = grants.isNotEmpty() && grants.values.all { it }
        showToast(
            getString(
                if (granted) {
                    R.string.storage_permission_granted_continue
                } else {
                    R.string.storage_permission_missing_unable_save
                }
            )
        )
        if (granted) {
            pendingStorageAction?.also { action ->
                pendingStorageAction = null
                action()
            }
        } else {
            pendingStorageAction = null
        }
    }

    private val allFilesAccessLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) {
        val action = pendingStorageAction
        pendingStorageAction = null
        if (hasAllFilesAccess()) {
            action?.invoke()
        } else if (action != null) {
            showToast(getString(R.string.settings_check_existing_permission_denied))
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        updateChecker.checkOnStartup()
        _autoDownloadIntentUrl.value = consumeDownloadIntent(intent)

        if (Build.VERSION.SDK_INT >= 33) { // Android 13
            val permission = Manifest.permission.POST_NOTIFICATIONS
            if (ContextCompat.checkSelfPermission(this, permission) != PackageManager.PERMISSION_GRANTED) {
                notificationPermissionLauncher.launch(permission)
            }
        }

        enableEdgeToEdge()
        WindowCompat.setDecorFitsSystemWindows(window, false)

        setContent {
            val controller = remember { ThemeController(ColorSchemeMode.System) }
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()
            val historyUiState by historyViewModel.uiState.collectAsStateWithLifecycle()
            val appSettings by settingsRepository.settings.collectAsStateWithLifecycle(
                initialValue = settingsRepository.currentSettings
            )
            val topBarState = rememberTopAppBarState()
            val scrollBehavior = MiuixScrollBehavior(state = topBarState)

            LaunchedEffect(appSettings.keepScreenOn) {
                if (appSettings.keepScreenOn) {
                    window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
                } else {
                    window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
                }
            }
            
            // 处理自动下载
            val autoUrl by _autoDownloadIntentUrl
            LaunchedEffect(autoUrl, appSettings.selectiveDownload) {
            autoUrl?.let { url ->
                     settingsRepository.awaitReady()
                     val snapshot = settingsRepository.currentSettings
                     if (url.isNotEmpty()) {
                        viewModel.updateUrl(url)
                        ensureStoragePermission {
                            if (snapshot.selectiveDownload) {
                                viewModel.startSelectiveDownload { showToast(it) }
                            } else {
                                viewModel.startDownload { showToast(it) }
                            }
                        }
                     }
                     _autoDownloadIntentUrl.value = null // 消费完毕
                }
            }
            
            // 剪贴板检测相关状态
            context = LocalContext.current
            var detectedXhsLink by remember { mutableStateOf<String?>(null) }
            
            // 监听生命周期 ON_RESUME 和 ON_PAUSE 进行剪贴板监听器管理
            val lifecycleOwner = androidx.lifecycle.compose.LocalLifecycleOwner.current

            // 提取核心检测逻辑为可复用函数
            fun checkClipboard() {
                if (appSettings.manualInputLinks) {
                    detectedXhsLink = null
                    return
                }
                val currentAutoRead = appSettings.autoReadClipboard
                val currentShowBubble = appSettings.showClipboardBubble

                Log.d("XHS_Debug", "checkClipboard: AutoRead=$currentAutoRead, ShowBubble=$currentShowBubble, ManualInput=${appSettings.manualInputLinks}")

                // 2. Access Clipboard
                val clipboard = context.getSystemService(CLIPBOARD_SERVICE) as android.content.ClipboardManager
                if (clipboard.hasPrimaryClip()) {
                    val clipData = clipboard.primaryClip
                    if (clipData != null && clipData.itemCount > 0) {
                        val clipText = clipData.getItemAt(0).text?.toString() ?: ""
                        Log.d("XHS_Debug", "ClipText: $clipText")
                        
                        val url = UrlUtils.extractFirstUrl(clipText)
                        Log.d("XHS_Debug", "Extracted URL: $url")
                        
                        if (url != null && UrlUtils.isXhsLink(url)) {
                            // 3. Logic Branching
                            
                            if (currentAutoRead) {
                                // A. Auto Download Priority
                                viewModel.updateUrl(clipText)
                                
                                // ... (Auto download logic)
                                Log.d("XHS_Debug", "Triggering Auto Download")

                                ensureStoragePermission {
                                    // Trigger Download
                                    if (appSettings.selectiveDownload) {
                                        viewModel.startSelectiveDownload { showToast(it) }
                                    } else {
                                        viewModel.startDownload { showToast(it) }
                                    }

                                    // Show Notification with Full Content
                                    com.neoruaa.xhsdn.utils.NotificationHelper.showDownloadNotification(
                                        context,
                                        System.currentTimeMillis().toInt(),
                                        getString(R.string.preparing_download),
                                        clipText, // Full content
                                        false
                                    )

                                    // Clear Clipboard
                                    clipboard.setPrimaryClip(android.content.ClipData.newPlainText("", ""))

                                    // Ensure bubble is dismissed
                                    detectedXhsLink = null
                                }
                                
                            } else if (currentShowBubble) {
                                // B. Show Bubble
                                Log.d("XHS_Debug", "Showing Bubble")
                                detectedXhsLink = clipText 
                            } else {
                                Log.d("XHS_Debug", "Bubble disabled in settings")
                            }
                        } else {
                            // Link invalid or not detected -> Disappear
                            Log.d("XHS_Debug", "Not XHS link or null -> Hide Bubble")
                            detectedXhsLink = null
                        }
                    } else {
                        // Clipboard empty -> Disappear
                        Log.d("XHS_Debug", "Clipboard empty/null data -> Hide Bubble")
                        detectedXhsLink = null
                    }
                } else {
                    // No clipboard -> Disappear
                    Log.d("XHS_Debug", "No Primary Clip -> Hide Bubble")
                    detectedXhsLink = null
                }
            }
            
            val scope = androidx.lifecycle.compose.LocalLifecycleOwner.current.lifecycleScope
            val checkClipboardState = rememberUpdatedState(newValue = { checkClipboard() })
            
            val clipboardListener = remember {
                android.content.ClipboardManager.OnPrimaryClipChangedListener {
                     // 延迟检测，解决 listener 触发时 ClipData 可能尚未准备好的问题
                     scope.launch {
                         kotlinx.coroutines.delay(300) // 300ms 延迟
                         checkClipboardState.value()
                     }
                }
            }

            DisposableEffect(lifecycleOwner) {
                val observer = androidx.lifecycle.LifecycleEventObserver { _, event ->
                    if (event == androidx.lifecycle.Lifecycle.Event.ON_RESUME) {
                        // 注册监听器
                        val clipboard = context.getSystemService(CLIPBOARD_SERVICE) as android.content.ClipboardManager
                        clipboard.addPrimaryClipChangedListener(clipboardListener)
                        // 延迟检测：Android 10+ 需要等待窗口焦点才能访问剪贴板
                        scope.launch {
                            kotlinx.coroutines.delay(500)
                            checkClipboardState.value()
                        }
                    } else if (event == androidx.lifecycle.Lifecycle.Event.ON_PAUSE) {
                        // 移除监听器
                        val clipboard = context.getSystemService(CLIPBOARD_SERVICE) as android.content.ClipboardManager
                        clipboard.removePrimaryClipChangedListener(clipboardListener)
                    }
                }
                lifecycleOwner.lifecycle.addObserver(observer)
                onDispose {
                    val clipboard = context.getSystemService(CLIPBOARD_SERVICE) as android.content.ClipboardManager
                    clipboard.removePrimaryClipChangedListener(clipboardListener)
                    lifecycleOwner.lifecycle.removeObserver(observer)
                }
            }

            MiuixAppTheme(controller = controller) {
                MiuixComponentHost {
                    val backStack = rememberNavBackStack<AppRoute>(AppRoute.Main)
                    val navigateBack = remember(backStack) {
                        { if (backStack.size > 1) backStack.removeLastOrNull() }
                    }
                    val navigateTo = remember(backStack) {
                        { route: AppRoute ->
                            if (backStack.lastOrNull() != route) backStack.add(route)
                        }
                    }
                    val requestedRoute = pendingRoute.value
                    LaunchedEffect(requestedRoute) {
                        requestedRoute?.let {
                            if (it == AppRoute.Main) {
                                while (backStack.size > 1) backStack.removeLastOrNull()
                            } else navigateTo(it)
                            pendingRoute.value = null
                        }
                    }
                    LocalConfiguration.current
                    val systemCornerRadius = rememberNavSystemCornerRadius()
                    val cornerClipRadius = if (!isInMultiWindowMode) systemCornerRadius else 0.dp
                    val transitionEffects = remember(cornerClipRadius) {
                        NavDisplayEffects(
                            enableCornerClip = true,
                            cornerClipRadius = cornerClipRadius,
                            dimAmount = 0.5f,
                            blockInputDuringTransition = false
                        )
                    }

                    NavDisplay(
                        backStack = backStack,
                        modifier = Modifier
                            .fillMaxSize()
                            .background(MiuixTheme.colorScheme.surface),
                        onBack = navigateBack,
                        effects = transitionEffects,
                    ) {
                        entry<AppRoute.Main> {
                            var showInputDialog by remember { mutableStateOf(false) }

                            // Read observable settings inside the retained navigation content.
                            MainScreen(
                                    uiState = uiState,
                                    historyUiState = historyUiState,
                                    downloadSpeeds = viewModel.downloadSpeeds,
                                    manualInputLinks = appSettings.manualInputLinks,
                                    showInputDialog = showInputDialog,
                                    onShowInputDialogChange = { showInputDialog = it },
                                    scrollBehavior = scrollBehavior,
                                    onDownload = {
                                        if (!appSettings.manualInputLinks) {
                                            ensureStoragePermission {
                                                // 先读取剪贴板
                                                val clipboard = getSystemService(CLIPBOARD_SERVICE) as android.content.ClipboardManager
                                                val clipText = clipboard.primaryClip?.getItemAt(0)?.text?.toString() ?: ""
                                                // 提取有效链接
                                                val url = UrlUtils.extractFirstUrl(clipText)
                                                if (UrlUtils.isXhsLink(url)) {
                                                    viewModel.updateUrl(clipText)

                                                    if (appSettings.selectiveDownload) {
                                                        viewModel.startSelectiveDownload { showToast(it) }
                                                    } else {
                                                        // 先开始下载（创建任务）
                                                        viewModel.startDownload { showToast(it) }


                                                    }
                                                } else {
                                                    showToast(getString(R.string.clipboard_no_xhs_link))
                                                }
                                            }
                                        }
                                    },
                                    onCopyText = { inputLink ->
                                        viewModel.updateUrl(inputLink)
                                        ensureStoragePermission {
                                            viewModel.copyDescription({ showToast(getString(R.string.copied_description)) }, { showToast(it) })
                                        }
                                    },
                                    onOpenSettings = { navigateTo(AppRoute.Settings) },
                                    onWebCrawl = { inputLink ->
                                        val cleanUrl = UrlUtils.extractFirstUrl(inputLink)
                                        if (cleanUrl != null) {
                                            viewModel.resetWebCrawlFlag()
                                            navigateTo(AppRoute.WebView(cleanUrl))
                                            detectedXhsLink = null
                                        } else {
                                            showToast(getString(R.string.invalid_link_please_reenter))
                                        }
                                    },
                                    onMediaClick = { openFile(it) },
                                    onCopyUrl = { url ->
                                        val clipboard = getSystemService(CLIPBOARD_SERVICE) as android.content.ClipboardManager
                                        clipboard.setPrimaryClip(android.content.ClipData.newPlainText("xhs_url", url))
                                        showToast(getString(R.string.link_copied))
                                    },
                                    onBrowseUrl = { url ->
                                        lifecycleScope.launch {
                                            withContext(Dispatchers.Main) {
                                                try {
                                                    // 使用通用URL提取
                                                    val cleanUrl = UrlUtils.extractFirstUrl(url)
                                                    if (cleanUrl != null) {
                                                        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(cleanUrl))
                                                        startActivity(intent)
                                                    } else {
                                                        showToast(getString(R.string.no_valid_link_found))
                                                    }
                                                } catch (e: Exception) {
                                                    showToast(getString(R.string.unable_to_open_browser, e.message))
                                                }
                                            }
                                        }
                                    },
                                    onRetryTask = { task ->
                                        ensureStoragePermission {
                                            viewModel.retryTask(task) { showToast(it) }
                                        }
                                    },
                                    onDeleteTask = { task ->
                                        viewModel.deleteTask(task.id)
                                    },
                                    onContinueTask = { task ->
                                        ensureStoragePermission {
                                            viewModel.continueTask(task)
                                        }
                                    },
                                    onWebCrawlTask = { task ->
                                        viewModel.updateUrl(task.noteUrl)
                                        val cleanUrl = UrlUtils.extractFirstUrl(task.noteUrl)
                                        if (cleanUrl != null) {
                                            viewModel.resetWebCrawlFlag()
                                            navigateTo(AppRoute.WebView(cleanUrl, task.id))
                                        } else {
                                            showToast(getString(R.string.invalid_link_please_reenter))
                                        }
                                    },
                                    onCancelTask = { task -> viewModel.cancelTask(task.id) },
                                    onLoadMore = historyViewModel::loadMore,
                                    onSaveInfo = { inputLink ->
                                        viewModel.updateUrl(inputLink)
                                        ensureStoragePermission { viewModel.saveNoteInformation { showToast(it) } }
                                    },
                                    onStopTask = { task ->
                                        viewModel.pauseTask(task.id)
                                    },
                                    onClearHistory = { viewModel.clearHistory() },
                                    onManualInputDownload = { inputLink ->
                                        ensureStoragePermission {
                                            viewModel.updateUrl(inputLink)
                                            if (appSettings.selectiveDownload) {
                                                viewModel.startSelectiveDownload { showToast(it) }
                                            } else {
                                                viewModel.startDownload { showToast(it) }


                                            }
                                        }
                                    },
                                    detectedXhsLink = detectedXhsLink,
                                    onDismissPrompt = { detectedXhsLink = null },
                                    onCancelSelectiveDownload = viewModel::cancelSelectiveDownload,
                                    onSaveSelectedMedia = {
                                        ensureStoragePermission {
                                            viewModel.saveSelectedMedia { showToast(it) }
                                        }
                                    },
                                    onToggleSelectiveItem = viewModel::toggleSelectiveItem,
                                    onHistoryQueryChange = historyViewModel::updateQuery,
                                    onHistoryQueryClear = historyViewModel::clearQuery,
                                    onHistoryFilterChange = historyViewModel::selectFilter,
                                    onOpenDetail = { task ->
                                        navigateTo(
                                            AppRoute.Detail(
                                                taskId = task.id.toString(),
                                                taskTitle = task.displayTitle,
                                                filePaths = task.filePaths,
                                                noteContent = task.noteContent,
                                                noteUrl = task.noteUrl
                                            )
                                        )
                                    }
                                )
                        }

                        entry<AppRoute.Settings> {
                            SettingsRoute(
                                onBack = navigateBack,
                                onOpenAdvanced = { navigateTo(AppRoute.DownloadSettings(it)) },
                                onOpenAccount = {
                                    navigateTo(AppRoute.WebView(com.neoruaa.xhsdn.data.account.XhsWebSession.HOME))
                                }
                            )
                        }
                        entry<AppRoute.DownloadSettings> { route ->
                            com.neoruaa.xhsdn.feature.settings.DownloadSettingsRoute(
                                route.section,
                                onBack = navigateBack,
                                onOpenBrowser = { navigateTo(AppRoute.WebView(com.neoruaa.xhsdn.data.account.XhsWebSession.HOME)) }
                            )
                        }
                        entry<AppRoute.Detail> { route ->
                            DetailRoute(
                                route = route,
                                onBack = navigateBack,
                                onOpenWebView = { url ->
                                    backStack[backStack.lastIndex] = AppRoute.WebView(url)
                                }
                            )
                        }
                        entry<AppRoute.WebView> { route ->
                            WebViewRoute(
                                route = route,
                                onBack = navigateBack,
                                onResult = { urls, content, taskId, url ->
                                    handleWebViewResult(urls, content, taskId, url)
                                    navigateBack()
                                }
                            )
                        }
                    }
                    com.neoruaa.xhsdn.feature.update.UpdateDialog(updateChecker)
                }
            }
        }
    }
    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        consumeDownloadIntent(intent)?.let {
            pendingRoute.value = AppRoute.Main
            _autoDownloadIntentUrl.value = it
        }
    }

    private fun consumeDownloadIntent(intent: Intent): String? {
        val link = intent.getStringExtra("auto_download_url")
            ?: intent.dataString?.takeIf(UrlUtils::isXhsLink)
            ?: intent.getStringExtra(Intent.EXTRA_TEXT)?.takeIf { intent.action == Intent.ACTION_SEND }
        if (link != null) {
            // Configuration recreation must not resubmit a consumed share.
            intent.removeExtra("auto_download_url")
            intent.removeExtra(Intent.EXTRA_TEXT)
            intent.setDataAndType(null, intent.type)
        }
        return link
    }

    private fun showToast(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }

    // 供旧 Java 下载逻辑回调调用，提示用户切换到网页模式
    fun showWebCrawlOption() {
        runOnUiThread {
            viewModel.notifyWebCrawlSuggestion()
        }
    }

    private fun ensureStoragePermission(onReady: () -> Unit) {
        val customTree = settingsRepository.currentSettings.customStorageTreeUri
        if (customTree != null) {
            if (hasCustomStorageAccess(Uri.parse(customTree))) {
                if (settingsRepository.currentSettings.checkExistingFilesBeforeSave) {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R && !hasAllFilesAccess()) {
                        requestAllFilesAccess(onReady)
                        return
                    }
                    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q &&
                        !hasLegacyStoragePermission()
                    ) {
                        requestLegacyStoragePermission(onReady)
                        return
                    }
                }
                onReady()
            } else {
                showToast(getString(R.string.storage_location_access_lost_reselect))
                pendingRoute.value = AppRoute.Settings
            }
            return
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q || hasLegacyStoragePermission()) {
            onReady()
            return
        }
        requestLegacyStoragePermission(onReady)
    }

    private fun requestLegacyStoragePermission(onReady: () -> Unit) {
        pendingStorageAction = onReady
        storagePermissionLauncher.launch(
            arrayOf(
                Manifest.permission.WRITE_EXTERNAL_STORAGE,
                Manifest.permission.READ_EXTERNAL_STORAGE
            )
        )
    }

    @RequiresApi(Build.VERSION_CODES.R)
    private fun requestAllFilesAccess(onReady: () -> Unit) {
        pendingStorageAction = onReady
        val appSpecificIntent = Intent(
            Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION,
            Uri.parse("package:$packageName")
        )
        try {
            allFilesAccessLauncher.launch(appSpecificIntent)
        } catch (_: android.content.ActivityNotFoundException) {
            val globalIntent = Intent(Settings.ACTION_MANAGE_ALL_FILES_ACCESS_PERMISSION)
            try {
                allFilesAccessLauncher.launch(globalIntent)
            } catch (_: android.content.ActivityNotFoundException) {
                pendingStorageAction = null
                showToast(getString(R.string.settings_check_existing_permission_unavailable))
            }
        }
    }

    private fun hasAllFilesAccess(): Boolean =
        Build.VERSION.SDK_INT < Build.VERSION_CODES.R || Environment.isExternalStorageManager()

    private fun hasLegacyStoragePermission(): Boolean =
        ContextCompat.checkSelfPermission(this, Manifest.permission.WRITE_EXTERNAL_STORAGE) == PackageManager.PERMISSION_GRANTED &&
            ContextCompat.checkSelfPermission(this, Manifest.permission.READ_EXTERNAL_STORAGE) == PackageManager.PERMISSION_GRANTED

    private fun hasCustomStorageAccess(treeUri: Uri): Boolean {
        if (treeUri.scheme != "content" || treeUri.authority != "com.android.externalstorage.documents") {
            return false
        }
        val persisted = contentResolver.persistedUriPermissions.any { permission ->
            permission.uri == treeUri && permission.isReadPermission && permission.isWritePermission
        }
        if (!persisted) return false
        val documentUri = runCatching {
            DocumentsContract.buildDocumentUriUsingTree(
                treeUri,
                DocumentsContract.getTreeDocumentId(treeUri)
            )
        }.getOrNull() ?: return false
        return runCatching {
            contentResolver.query(
                documentUri,
                arrayOf(
                    DocumentsContract.Document.COLUMN_MIME_TYPE,
                    DocumentsContract.Document.COLUMN_FLAGS
                ),
                null,
                null,
                null
            )?.use { cursor ->
                if (!cursor.moveToFirst()) return@use false
                val mimeIndex = cursor.getColumnIndex(DocumentsContract.Document.COLUMN_MIME_TYPE)
                val flagsIndex = cursor.getColumnIndex(DocumentsContract.Document.COLUMN_FLAGS)
                val mime = if (mimeIndex >= 0) cursor.getString(mimeIndex) else null
                val flags = if (flagsIndex >= 0) cursor.getInt(flagsIndex) else 0
                mime == DocumentsContract.Document.MIME_TYPE_DIR &&
                    flags and DocumentsContract.Document.FLAG_DIR_SUPPORTS_CREATE != 0
            } ?: false
        }.getOrDefault(false)
    }

    private fun openFile(item: MediaItem) {
        if (!storedMediaExists(item.media)) {
            showToast(getString(R.string.file_does_not_exist, item.path))
            return
        }
        val mimeType = item.media.mimeType.takeUnless { it == "application/octet-stream" } ?: when (item.type) {
            MediaType.VIDEO -> "video/*"
            MediaType.IMAGE -> "image/*"
            MediaType.OTHER -> "*/*"
        }
        val uri = item.media.legacyPath?.let { path ->
            FileProvider.getUriForFile(this, "$packageName.fileprovider", File(path))
        } ?: item.media.androidUri
        val intent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, mimeType)
            clipData = android.content.ClipData.newRawUri(item.media.displayName, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        kotlin.runCatching { startActivity(intent) }.onFailure {
            showToast(getString(R.string.unable_to_open_file_error, it.message))
        }
    }

    private fun handleWebViewResult(
        urls: List<String>,
        content: String,
        taskId: Long?,
        webViewUrl: String
    ) {
        viewModel.updateUrl(webViewUrl)
        viewModel.onWebCrawlResult(emptyList(), null, taskId, content)
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun MainScreen(
    uiState: MainUiState,
    historyUiState: HistoryUiState,
    downloadSpeeds: StateFlow<Map<Long, Long>>,
    manualInputLinks: Boolean = false,
    showInputDialog: Boolean = false,
    onShowInputDialogChange: (Boolean) -> Unit,
    onDownload: () -> Unit,
    onCopyText: (String) -> Unit,
    onSaveInfo: (String) -> Unit,
    onLoadMore: () -> Unit,
    onOpenSettings: () -> Unit,
    onWebCrawl: (String) -> Unit,
    onClearHistory: () -> Unit,
    onMediaClick: (MediaItem) -> Unit,
    onCopyUrl: (String) -> Unit,
    onBrowseUrl: (String) -> Unit,
    onRetryTask: (com.neoruaa.xhsdn.data.DownloadTask) -> Unit,
    onStopTask: (com.neoruaa.xhsdn.data.DownloadTask) -> Unit,
    onCancelTask: (com.neoruaa.xhsdn.data.DownloadTask) -> Unit,
    onDeleteTask: (com.neoruaa.xhsdn.data.DownloadTask) -> Unit,
    onContinueTask: (com.neoruaa.xhsdn.data.DownloadTask) -> Unit,
    onWebCrawlTask: (com.neoruaa.xhsdn.data.DownloadTask) -> Unit,
    onManualInputDownload: (String) -> Unit,
    scrollBehavior: ScrollBehavior,
    detectedXhsLink: String?,
    onDismissPrompt: () -> Unit,
    onCancelSelectiveDownload: () -> Unit,
    onSaveSelectedMedia: () -> Unit,
    onToggleSelectiveItem: (String) -> Unit,
    onHistoryQueryChange: (String) -> Unit,
    onHistoryQueryClear: () -> Unit,
    onHistoryFilterChange: (HistoryFilter) -> Unit,
    onOpenDetail: (com.neoruaa.xhsdn.data.DownloadTask) -> Unit
) {
    val windowLayoutInfo = rememberWindowLayoutInfo()
    val topBarBackdrop = rememberMiuixTopBarBackdrop()
    val statusListState = rememberLazyListState()
    val contentUnderTopBar by rememberContentUnderTopBar(statusListState, scrollBehavior)
    var searchExpanded by rememberSaveable {
        mutableStateOf(false)
    }
    val searchTriggerFocus = remember { FocusRequester() }
    val inputModeManager = LocalInputModeManager.current
    var wasSearchExpanded by remember { mutableStateOf(false) }
    var searchClosedByNavigation by remember { mutableStateOf(false) }
    val searchBarAlpha = rememberHistorySearchBarAlpha(searchExpanded)
    val searchListState = rememberLazyListState()
    var lastSearchQuery by rememberSaveable { mutableStateOf("") }
    val closeSearch = {
        searchExpanded = false
    }
    LaunchedEffect(searchExpanded) {
        if (wasSearchExpanded && !searchExpanded) {
            val closedByNav = searchClosedByNavigation
            searchClosedByNavigation = false
            if (!closedByNav && inputModeManager.inputMode == InputMode.Keyboard) {
                withFrameNanos { }
                try {
                    searchTriggerFocus.requestFocus()
                } catch (_: IllegalStateException) {
                    // Focus target may no longer be attached after navigation.
                }
            }
        }
        wasSearchExpanded = searchExpanded
    }
    val filterLabels = listOf(
        stringResource(R.string.tab_all),
        stringResource(
            R.string.tab_waiting_for_selection,
            historyUiState.waitingCount
        ),
        stringResource(R.string.tab_failed, historyUiState.failedCount)
    )

    // 清除历史记录确认对话框状态
    var showClearHistoryDialog by remember { mutableStateOf(false) }

    val historyContent: @Composable (Dp, Boolean) -> Unit = { topPadding, searchMode ->
        HistoryPage(
            uiState = uiState,
            historyUiState = historyUiState,
            downloadSpeeds = downloadSpeeds,
            manualInputLinks = manualInputLinks,
            showInputDialog = showInputDialog,
            onShowInputDialogChange = onShowInputDialogChange,
            statusListState = if (searchMode) searchListState else statusListState,
            onDownload = onDownload,
            onManualInputDownload = onManualInputDownload,
            onCopyText = onCopyText,
            onWebCrawl = onWebCrawl,
            onRequestClearHistory = { showClearHistoryDialog = true },
            onMediaClick = onMediaClick,
            onCopyUrl = onCopyUrl,
            onBrowseUrl = onBrowseUrl,
            onRetryTask = onRetryTask,
            onContinueTask = onContinueTask,
            onWebCrawlTask = onWebCrawlTask,
            onStopTask = onStopTask,
            onCancelTask = onCancelTask,
            onLoadMore = onLoadMore,
            onSaveInfo = onSaveInfo,
            onDeleteTask = onDeleteTask,
            detectedXhsLink = detectedXhsLink,
            onDismissPrompt = onDismissPrompt,
            onOpenDetail = { task ->
                if (searchMode) {
                    searchClosedByNavigation = true
                    closeSearch()
                }
                onOpenDetail(task)
            },
            backdrop = if (searchMode) null else topBarBackdrop,
            contentStartPadding = windowLayoutInfo.contentStartPadding,
            contentEndPadding = windowLayoutInfo.contentEndPadding,
            topContentPadding = topPadding,
            modifier = Modifier
                .fillMaxSize(),
            scrollBehavior = if (searchMode) null else scrollBehavior,
            searchMode = searchMode
        )
    }

    Box(
        modifier = Modifier.fillMaxSize()
    ) {
        MiuixDialog(
            title = stringResource(R.string.clear_history_dialog_title),
            summary = stringResource(R.string.clear_history_dialog_message),
            show = showClearHistoryDialog,
            onDismissRequest = { showClearHistoryDialog = false }
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.padding(top = 8.dp)
            ) {
                MiuixDialogButton(
                    text = stringResource(R.string.cancel),
                    onClick = { showClearHistoryDialog = false },
                    modifier = Modifier.weight(1f),
                    enabled = showClearHistoryDialog
                )
                MiuixDialogButton(
                    text = stringResource(R.string.apply),
                    onClick = {
                        onClearHistory()
                        showClearHistoryDialog = false
                    },
                    modifier = Modifier.weight(1f),
                    enabled = showClearHistoryDialog,
                    destructive = true
                )
            }
        }

        Scaffold(
            modifier = Modifier
                .graphicsLayer { alpha = searchBarAlpha.value }
                .searchLayerActive(active = !searchExpanded),
            contentWindowInsets = safeWindowInsets().only(WindowInsetsSides.Top),
            topBar = {
                val title = stringResource(R.string.app_full_name)
                val useOs4 = useMiuixOs4()
                AdaptiveTopAppBar(
                    title = title,
                    isWideScreen = windowLayoutInfo.isWideScreen,
                    backdrop = topBarBackdrop,
                    scrollBehavior = scrollBehavior,
                    isContentScrolled = contentUnderTopBar,
                    contentModifier = Modifier.historySearchBarTransition(searchExpanded) { 1f },
                    actions = {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(if (useOs4) 8.dp else 0.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            TopAppBarIconButton(
                                imageVector = remember { MiuixIcons.Symbol.Search.toImageVector() },
                                contentDescription = stringResource(R.string.main_search_history),
                                modifier = Modifier.focusRequester(searchTriggerFocus),
                                onClick = { searchExpanded = true }
                            )
                            TopAppBarIconButton(
                                imageVector = remember { MiuixIcons.Symbol.Settings.toImageVector() },
                                contentDescription = stringResource(R.string.settings),
                                onClick = onOpenSettings
                            )
                        }
                    },
                    bottomContent = {
                        CapsuleTabRow(
                            tabs = filterLabels,
                            surfaceActive = contentUnderTopBar,
                            selectedIndex = historyUiState.selectedFilter.ordinal,
                            onSelect = { index ->
                                HistoryFilter.entries.getOrNull(index)?.let(onHistoryFilterChange)
                            },
                            backdrop = topBarBackdrop,
                            modifier = Modifier.fillMaxWidth().padding(
                                start = windowLayoutInfo.topBarContentStartPadding + 12.dp,
                                end = windowLayoutInfo.topBarContentEndPadding + 12.dp,
                                top = 6.dp,
                                bottom = 12.dp
                            )
                        )
                    }
                )
            }
        ) { padding ->
            historyContent(padding.calculateTopPadding(), false)
        }

        HistorySearchOverlay(
            state = searchListState,
            expanded = searchExpanded,
            onQueryChange = onHistoryQueryChange,
            onQueryClear = onHistoryQueryClear,
            onDismissRequest = closeSearch
        ) { query, topPadding ->
            LaunchedEffect(query) {
                if (lastSearchQuery != query) {
                    lastSearchQuery = query
                    searchListState.scrollToItem(0)
                }
            }
            if (query.isNotBlank() && (historyUiState.query == query || !searchExpanded)) {
                historyContent(topPadding, true)
            }
        }

        SelectiveDownloadSheet(
            uiState = uiState,
            onCancel = onCancelSelectiveDownload,
            onSave = onSaveSelectedMedia,
            onToggleItem = onToggleSelectiveItem
        )
    }
}

@Composable
internal fun SelectiveDownloadSheet(
    uiState: MainUiState,
    onCancel: () -> Unit,
    onSave: () -> Unit,
    onToggleItem: (String) -> Unit
) {
    val selectiveState = uiState.selectiveDownload
    val useOs4 = useMiuixOs4()
    val gridState = key(selectiveState.items.firstOrNull()?.path) {
        rememberLazyStaggeredGridState()
    }
    val commentNotice = selectiveState.commentNotice
    val canSave = selectiveState.phase == SelectiveDownloadPhase.Ready &&
        selectiveState.selectedPaths.isNotEmpty()
    MiuixBottomSheet(
        show = selectiveState.show,
        title = stringResource(R.string.selective_download_title,
            selectiveState.selectedPaths.size, selectiveState.items.size),
        allowDismiss = true,
        onDismissRequest = onCancel,
        scrollOffset = {
            (gridState.scrollIndicatorState?.scrollOffset ?: gridState.firstVisibleItemScrollOffset).toFloat()
        },
        startAction = {
            TopAppBarIconButton(
                imageVector = remember { MiuixIcons.Symbol.Close.toImageVector() },
                contentDescription = stringResource(R.string.cancel),
                onClick = onCancel
            )
        },
        endAction = {
            Row(horizontalArrangement = Arrangement.spacedBy(if (useOs4) 8.dp else 0.dp)) {
                TopAppBarIconButton(
                    imageVector = remember { MiuixIcons.Symbol.SelectAll.toImageVector() },
                    contentDescription = stringResource(R.string.download_select_all),
                    onClick = {
                        val all = selectiveState.selectedPaths.size == selectiveState.items.size
                        selectiveState.items.filter { all || it.path !in selectiveState.selectedPaths }
                            .forEach { onToggleItem(it.path) }
                    }
                )
                TopAppBarIconButton(
                    imageVector = remember { MiuixIcons.Symbol.Download.toImageVector() },
                    contentDescription = stringResource(R.string.download_button),
                    onClick = onSave,
                    enabled = canSave
                )
            }
        }
    ) { contentPadding ->
        com.neoruaa.xhsdn.ui.SelectableMediaWaterfall(
            items = selectiveState.items,
            selectedPaths = selectiveState.selectedPaths,
            onToggle = onToggleItem,
            state = gridState,
            contentPadding = contentPadding,
            header = if (commentNotice == null) null else {
                {
                    Text(
                        text = stringResource(commentNotice),
                        color = MiuixTheme.colorScheme.onSurfaceVariantSummary
                    )
                }
            }
        )
    }
}

private enum class LinkInputAction(val labelRes: Int, val actionLabelRes: Int) {
    DOWNLOAD(R.string.download_button, R.string.common_download),
    COPY_TEXT(R.string.copy_description, R.string.copy_text_button),
    WEB_CRAWL(R.string.web_crawl_option, R.string.webview_crawl),
    SAVE_INFO(R.string.download_info_only, R.string.common_save_info)
}

@Composable
private fun HistoryPage(
    uiState: MainUiState,
    historyUiState: HistoryUiState,
    downloadSpeeds: StateFlow<Map<Long, Long>>,
    modifier: Modifier = Modifier,
    manualInputLinks: Boolean = false,
    showInputDialog: Boolean = false,
    onShowInputDialogChange: (Boolean) -> Unit,
    statusListState: androidx.compose.foundation.lazy.LazyListState,
    onDownload: () -> Unit,
    onManualInputDownload: (String) -> Unit,
    onCopyText: (String) -> Unit,
    onSaveInfo: (String) -> Unit,
    onLoadMore: () -> Unit,
    onWebCrawl: (String) -> Unit,
    onRequestClearHistory: () -> Unit,
    onMediaClick: (MediaItem) -> Unit,
    onCopyUrl: (String) -> Unit,
    onBrowseUrl: (String) -> Unit,

    onRetryTask: (com.neoruaa.xhsdn.data.DownloadTask) -> Unit,
    onContinueTask: (com.neoruaa.xhsdn.data.DownloadTask) -> Unit,
    onWebCrawlTask: (com.neoruaa.xhsdn.data.DownloadTask) -> Unit,
    onStopTask: (com.neoruaa.xhsdn.data.DownloadTask) -> Unit,
    onCancelTask: (com.neoruaa.xhsdn.data.DownloadTask) -> Unit,
    onDeleteTask: (com.neoruaa.xhsdn.data.DownloadTask) -> Unit,
    detectedXhsLink: String?,
    onDismissPrompt: () -> Unit,
    onOpenDetail: (com.neoruaa.xhsdn.data.DownloadTask) -> Unit,
    backdrop: LayerBackdrop?,
    contentStartPadding: androidx.compose.ui.unit.Dp,
    contentEndPadding: androidx.compose.ui.unit.Dp,
    topContentPadding: androidx.compose.ui.unit.Dp,
    scrollBehavior: ScrollBehavior? = null,
    searchMode: Boolean = false
) {
    val useOs4 = useMiuixOs4()
    val isDark = isSystemInDarkTheme()
    val menuBackdrop = if (useOs4) {
        rememberLayerBackdrop(backgroundColor = MiuixTheme.colorScheme.surface)
    } else null
    val menuAnchor = rememberGlassPopupAnchor()
    var taskMenuTarget by remember { mutableStateOf<com.neoruaa.xhsdn.data.DownloadTask?>(null) }
    var taskMenuBounds by remember { mutableStateOf(Rect.Zero) }
    var showTaskMenu by remember { mutableStateOf(false) }
    val tasks = historyUiState.allTasks
    val filteredTasks = historyUiState.filteredTasks
    val firstFilteredTask = filteredTasks.firstOrNull()
    val firstFilteredTaskId = firstFilteredTask?.id
    val navPadding = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val activeTask = tasks.firstOrNull {
        it.status == com.neoruaa.xhsdn.data.TaskStatus.DOWNLOADING || it.status == com.neoruaa.xhsdn.data.TaskStatus.QUEUED
    }
    val linkActions = listOf(LinkInputAction.COPY_TEXT, LinkInputAction.WEB_CRAWL, LinkInputAction.SAVE_INFO)
    val menuItems = linkActions.map { stringResource(it.labelRes) } + stringResource(R.string.clear_history)
    var menuExpanded by remember { mutableStateOf(false) }
    var pendingMenuIndex by remember { mutableStateOf<Int?>(null) }
    var inputAction by remember { mutableStateOf(LinkInputAction.DOWNLOAD) }
    var submittedLink by remember { mutableStateOf<String?>(null) }
    var lastScrollQuery by rememberSaveable { mutableStateOf(historyUiState.query) }
    var lastScrollFilterOrdinal by rememberSaveable {
        mutableStateOf(historyUiState.selectedFilter.ordinal)
    }
    var lastFirstFilteredTaskId by rememberSaveable {
        mutableStateOf(firstFilteredTaskId)
    }
    val newlyInsertedTaskId = firstFilteredTask
        ?.takeIf {
            it.id != lastFirstFilteredTaskId &&
                historyUiState.query == lastScrollQuery &&
                historyUiState.selectedFilter.ordinal == lastScrollFilterOrdinal &&
                System.currentTimeMillis() - it.createdAt in 0..5_000L
        }
        ?.id
    var lastDetectedXhsLink by remember { mutableStateOf(detectedXhsLink) }
    LaunchedEffect(detectedXhsLink) {
        detectedXhsLink?.let { lastDetectedXhsLink = it }
    }
    var taskToDelete by remember { mutableStateOf<com.neoruaa.xhsdn.data.DownloadTask?>(null) }
    var showDeleteTaskDialog by remember { mutableStateOf(false) }
    var confirmDeleteTask by remember { mutableStateOf(false) }

    MiuixDialog(
        title = stringResource(R.string.delete_task_dialog_title),
        summary = stringResource(R.string.delete_task_dialog_message),
        show = showDeleteTaskDialog,
        onDismissRequest = { showDeleteTaskDialog = false },
        onDismissFinished = {
            val target = taskToDelete
            val confirmed = confirmDeleteTask
            confirmDeleteTask = false
            taskToDelete = null
            if (confirmed && target != null) onDeleteTask(target)
        }
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.padding(top = 8.dp)
        ) {
            MiuixDialogButton(
                text = stringResource(R.string.cancel),
                onClick = { showDeleteTaskDialog = false },
                modifier = Modifier.weight(1f),
                enabled = showDeleteTaskDialog
            )
            MiuixDialogButton(
                text = stringResource(R.string.apply),
                onClick = {
                    confirmDeleteTask = true
                    showDeleteTaskDialog = false
                },
                modifier = Modifier.weight(1f),
                enabled = showDeleteTaskDialog,
                destructive = true
            )
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Box(
            modifier = Modifier.fillMaxSize()
                .then(menuBackdrop?.let { Modifier.layerBackdrop(it) } ?: Modifier)
        ) {
            Card(
                modifier = modifier.miuixBackdropSource(backdrop),
                cornerRadius = 18.dp,
                colors = CardDefaults.defaultColors(
                    color = MiuixTheme.colorScheme.surface
                )
            ) {
                LaunchedEffect(
                    historyUiState.query,
                    historyUiState.selectedFilter,
                    firstFilteredTaskId
                ) {
                    val scrollTriggerChanged =
                        lastScrollQuery != historyUiState.query ||
                            lastScrollFilterOrdinal != historyUiState.selectedFilter.ordinal ||
                            lastFirstFilteredTaskId != firstFilteredTaskId

                    lastScrollQuery = historyUiState.query
                    lastScrollFilterOrdinal = historyUiState.selectedFilter.ordinal
                    lastFirstFilteredTaskId = firstFilteredTaskId

                    if (scrollTriggerChanged && firstFilteredTaskId != null) {
                        statusListState.animateScrollToItem(0)
                    }
                }
                val listPadding = PaddingValues(top = topContentPadding)
                LazyColumn(
                    state = statusListState,
                    overscrollEffect = null,
                    contentPadding = listPadding,
                    modifier = Modifier
                        .fillMaxSize()
                        .miuixVerticalScrollEffects(scrollBehavior)
                        .consumeWindowInsets(listPadding)
                ) {
                        if (filteredTasks.isEmpty()) {
                            item(key = "history_empty") {
                                val hasNoHistory = tasks.isEmpty() && !historyUiState.hasActiveSearch
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(
                                            start = contentStartPadding + 12.dp,
                                            end = contentEndPadding + 12.dp
                                        )
                                        .squircleBackground(
                                            color = MiuixTheme.colorScheme.surfaceVariant,
                                            cornerRadius = 18.dp
                                        )
                                        .padding(32.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Icon(
                                        imageVector = remember { MiuixIcons.Symbol.Info.toImageVector() },
                                        contentDescription = stringResource(
                                            if (hasNoHistory) {
                                                R.string.no_downloaded_files
                                            } else {
                                                R.string.main_search_no_results
                                            }
                                        ),
                                        modifier = Modifier.size(48.dp),
                                        tint = MiuixTheme.colorScheme.onSurfaceVariantSummary
                                    )
                                    Spacer(modifier = Modifier.height(16.dp))
                                    Text(
                                        text = stringResource(
                                            if (hasNoHistory) {
                                                R.string.no_downloaded_files
                                            } else {
                                                R.string.main_search_no_results
                                            }
                                        ),
                                        fontWeight = FontWeight.Medium,
                                        fontSize = MiuixTheme.textStyles.headline1.fontSize,
                                        color = MiuixTheme.colorScheme.onSurfaceVariantSummary
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        text = stringResource(
                                            if (hasNoHistory) {
                                                R.string.ready_to_download
                                            } else {
                                                R.string.main_search_adjust_query
                                            }
                                        ),
                                        fontSize = MiuixTheme.textStyles.body2.fontSize,
                                        color = MiuixTheme.colorScheme.onSurfaceVariantSummary
                                    )
                                }
                            }
                        } else {
                            itemsIndexed(filteredTasks, key = { _, task -> task.id }) { _, task ->
                                val creationVisibility = remember(task.id) {
                                    MutableTransitionState(task.id != newlyInsertedTaskId).apply {
                                        targetState = true
                                    }
                                }
                                AnimatedVisibility(
                                    visibleState = creationVisibility,
                                    enter = fadeIn(
                                        animationSpec = tween(
                                            durationMillis = 180,
                                            delayMillis = 30
                                        )
                                    ) + scaleIn(
                                        animationSpec = spring(
                                            dampingRatio = 0.58f,
                                            stiffness = 420f
                                        ),
                                        initialScale = 0.86f
                                    ) + expandVertically(
                                        animationSpec = spring(
                                            dampingRatio = 0.82f,
                                            stiffness = 460f
                                        ),
                                        expandFrom = Alignment.Top,
                                        clip = false
                                    ),
                                    exit = fadeOut(animationSpec = tween(durationMillis = 120))
                                ) {
                                    TaskCell(
                                        task = task,
                                        downloadSpeeds = downloadSpeeds,
                                        // 只有正在下载的任务才使用 uiState.mediaItems
                                        mediaItems = if (task.mediaRefs.isNotEmpty()) {
                                            task.mediaRefs.map(::MediaItem)
                                        } else if (task.status == com.neoruaa.xhsdn.data.TaskStatus.DOWNLOADING && uiState.mediaItems.isNotEmpty()) {
                                            uiState.mediaItems
                                        } else {
                                            emptyList()
                                        },

                                        onShowActions = if (useOs4) {
                                            { bounds ->
                                                taskMenuTarget = task
                                                taskMenuBounds = bounds
                                                showTaskMenu = true
                                            }
                                        } else null,
                                        onCopyUrl = { onCopyUrl(task.noteUrl) },
                                        onBrowseUrl = { onBrowseUrl(task.noteUrl) },
                                        onRetry = { onRetryTask(task) },
                                        onContinue = { onContinueTask(task) },
                                        onWebCrawl = { onWebCrawlTask(task) },
                                        onStop = { onStopTask(task) },
                                        onCancel = { onCancelTask(task) },
                                        onDelete = {
                                            taskToDelete = task
                                            confirmDeleteTask = false
                                            showDeleteTaskDialog = true
                                        },
                                        onMediaClick = onMediaClick,
                                        onClick = {
                                            onOpenDetail(task)
                                        },
                                        modifier = Modifier.padding(
                                            start = contentStartPadding + 12.dp,
                                            end = contentEndPadding + 12.dp,
                                            bottom = 12.dp
                                        )
                                    )
                                }
                            }
                        }

                        if (historyUiState.canLoadMore) item(key = "history_load_more") {
                            TextButton(text = stringResource(R.string.history_load_more), onClick = onLoadMore,
                                modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp))
                        }
                        item(key = "history_bottom_spacer") {
                            Spacer(
                                modifier = Modifier
                                    .height(if (searchMode) 24.dp else 116.dp)
                                    .navigationBarsPadding()
                            )
                        }
                    }
                }

            if (!searchMode) {
                // Floating bottom actions
                Row(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .zIndex(1f)
                        .padding(
                            start = contentStartPadding + 24.dp,
                            end = contentEndPadding + 24.dp,
                            bottom = navPadding + 16.dp
                        )
                        .fillMaxWidth()
                        .height(IntrinsicSize.Min),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val onDownloadClick = {
                        if (manualInputLinks) {
                            inputAction = LinkInputAction.DOWNLOAD
                            onShowInputDialogChange(true)
                        } else onDownload()
                    }
                    val downloadContent: @Composable () -> Unit = {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(all = 16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = remember(manualInputLinks) {
                                        (if (manualInputLinks) MiuixIcons.Symbol.Link else MiuixIcons.Symbol.File).toImageVector()
                                    },
                                    contentDescription = null,
                                    modifier = Modifier.padding(end = 8.dp),
                                    tint = MiuixTheme.colorScheme.onPrimary
                                )
                                Text(
                                    text = if (manualInputLinks) {
                                        stringResource(R.string.manual_input_links)
                                    } else {
                                        stringResource(R.string.start_download_from_clipboard)
                                    },
                                    maxLines = 1,
                                    overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                                    color = MiuixTheme.colorScheme.onPrimary,
                                    fontWeight = FontWeight.Medium
                                )
                            }

                        }
                    }
                    val primaryColor = MiuixTheme.colorScheme.primary
                    if (useOs4) {
                        GlassFloatingActionButton(
                            onClick = onDownloadClick,
                            modifier = Modifier.weight(1f).fillMaxHeight(),
                            backdrop = backdrop,
                            shape = GlassShape(18.dp)
                        ) {
                            downloadContent()
                        }
                    } else {
                        Card(
                            modifier = Modifier.weight(1f).fillMaxHeight(),
                            onClick = onDownloadClick,
                            cornerRadius = 18.dp,
                            colors = CardDefaults.defaultColors(color = primaryColor)
                        ) {
                            downloadContent()
                        }
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .aspectRatio(1f),
                        contentAlignment = Alignment.Center
                    ) {
                        if (useOs4) {
                            GlassIconButton(
                                onClick = { menuExpanded = !menuExpanded },
                                modifier = Modifier.fillMaxSize().glassPopupAnchor(
                                    anchor = menuAnchor,
                                    cornerRadius = 28.dp,
                                    floating = true
                                ),
                                backdrop = backdrop,
                                style = GlassDefaults.style(isDark),
                                material = GlassNavigationBarDefaults.material(),
                                stroke = GlassNavigationBarDefaults.stroke(),
                                shadow = GlassShadows.Float,
                                size = 56.dp
                            ) {
                                Icon(
                                    imageVector = remember { MiuixIcons.Symbol.More.toImageVector() },
                                    contentDescription = stringResource(R.string.more_options),
                                    modifier = Modifier.size(28.dp).glassPopupAnchorContent(menuAnchor),
                                    tint = MiuixTheme.colorScheme.onSurface
                                )
                            }
                        } else {
                            Card(
                                modifier = Modifier.fillMaxSize(),
                                onClick = { menuExpanded = !menuExpanded },
                                cornerRadius = 999.dp,
                                colors = CardDefaults.defaultColors(
                                    color = MiuixTheme.colorScheme.primary
                                )
                            ) {
                                Box(
                                    modifier = Modifier.fillMaxSize(),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = remember { MiuixIcons.Symbol.More.toImageVector() },
                                        contentDescription = stringResource(R.string.more_options),
                                        modifier = Modifier.fillMaxSize(0.4f),
                                        tint = MiuixTheme.colorScheme.onPrimary
                                    )
                                }
                            }

                            OverlayListPopup(
                                show = menuExpanded,
                                popupPositionProvider = rememberOffsetPopupPositionProvider(
                                    base = ListPopupDefaults.ContextMenuPositionProvider,
                                    y = (-8).dp
                                ),
                                alignment = PopupPositionProvider.Align.BottomEnd,
                                renderInRootScaffold = LocalMiuixComponentScope.current.popupInRootScaffold,
                                onDismissRequest = { menuExpanded = false },
                                onDismissFinished = {
                                    val selectedIndex = pendingMenuIndex
                                    pendingMenuIndex = null
                                    selectedIndex?.let { index ->
                                        if (index in linkActions.indices) {
                                            inputAction = linkActions[index]
                                            onShowInputDialogChange(true)
                                        } else {
                                            onRequestClearHistory()
                                        }
                                    }
                                }
                            ) {
                                ListPopupColumn {
                                    menuItems.forEachIndexed { index, item ->
                                        if (index == linkActions.size) {
                                            top.yukonga.miuix.kmp.basic.HorizontalDivider(
                                                modifier = Modifier.padding(horizontal = 20.dp, vertical = 4.dp),
                                                thickness = 1.5.dp
                                            )
                                        }
                                        DropdownImpl(
                                            item = DropdownItem(
                                                text = item,
                                                icon = if (index == linkActions.size) {
                                                    { Icon(remember { MiuixIcons.Symbol.Delete.toImageVector() }, contentDescription = null, modifier = it) }
                                                } else null
                                            ),
                                            optionSize = menuItems.size,
                                            isSelected = false,
                                            hasSubmenu = index in linkActions.indices,
                                            onSelectedIndexChange = {
                                                pendingMenuIndex = index
                                                menuExpanded = false
                                            },
                                            index = index
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // 剪贴板检测提示气泡（叠加层，靠近底部按钮）
                val displayedXhsLink = detectedXhsLink ?: lastDetectedXhsLink
                AnimatedVisibility(
                    visible = detectedXhsLink != null && !uiState.isDownloading && !manualInputLinks,
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.BottomCenter)
                        .padding(
                            start = contentStartPadding + 24.dp,
                            end = contentEndPadding + 24.dp,
                            bottom = navPadding + 76.dp
                        ),
                    enter = fadeIn(animationSpec = tween(160)) +
                        slideInVertically(
                            animationSpec = spring(dampingRatio = 0.72f, stiffness = 420f),
                            initialOffsetY = { it / 3 }
                        ) +
                        scaleIn(
                            animationSpec = spring(dampingRatio = 0.72f, stiffness = 420f),
                            initialScale = 0.92f,
                            transformOrigin = TransformOrigin(0.5f, 1f)
                        ),
                    exit = fadeOut(animationSpec = tween(140)) +
                        slideOutVertically(
                            animationSpec = tween(180),
                            targetOffsetY = { it / 4 }
                        ) +
                        scaleOut(
                            animationSpec = tween(180),
                            targetScale = 0.96f,
                            transformOrigin = TransformOrigin(0.5f, 1f)
                        )
                ) {
                    val promptColor = MiuixTheme.colorScheme.tertiaryContainer
                    Column(
                        modifier = Modifier
                            .fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            onClick = onDismissPrompt,
                            cornerRadius = 18.dp,
                            colors = CardDefaults.defaultColors(
                                color = promptColor
                            )
                        ) {
                            Row(
                                modifier = Modifier.padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Icon(
                                    imageVector = remember { MiuixIcons.Symbol.Info.toImageVector() },
                                    contentDescription = null,
                                    tint = MiuixTheme.colorScheme.onTertiaryContainer,
                                    modifier = Modifier.size(24.dp)
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = stringResource(R.string.clipboard_xhs_link_detected),
                                        fontWeight = FontWeight.Bold,
                                        color = MiuixTheme.colorScheme.onTertiaryContainer
                                    )
                                    Text(
                                        text = displayedXhsLink.orEmpty(),
                                        fontSize = 12.sp,
                                        color = MiuixTheme.colorScheme.onTertiaryContainer.copy(alpha = 0.7f),
                                        maxLines = 2,
                                        overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                                    )
                                }
                                Icon(
                                    imageVector = remember { MiuixIcons.Symbol.Close.toImageVector() },
                                    contentDescription = stringResource(R.string.common_dismiss),
                                    tint = MiuixTheme.colorScheme.onTertiaryContainer,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                        // 三角形指针（紧贴卡片底部）
                        androidx.compose.foundation.Canvas(
                            modifier = Modifier.size(24.dp, 10.dp)
                        ) {
                            val path = androidx.compose.ui.graphics.Path().apply {
                                moveTo(0f, 0f)
                                lineTo(size.width, 0f)
                                lineTo(size.width / 2, size.height)
                                close()
                            }
                            drawPath(
                                path = path,
                                color = promptColor
                            )
                        }
                    }
                }
            }

        }

        if (useOs4) {
            GlassIconDropdownMenu(
                show = menuExpanded,
                onDismissRequest = { menuExpanded = false },
                anchor = menuAnchor,
                anchorContent = {
                    Icon(
                        imageVector = remember { MiuixIcons.Symbol.More.toImageVector() },
                        contentDescription = stringResource(R.string.more_options),
                        modifier = Modifier.size(28.dp),
                        tint = MiuixTheme.colorScheme.onSurface
                    )
                },
                entries = listOf(
                    DropdownEntry(items = linkActions.map { action ->
                        DropdownItem(
                            text = stringResource(action.labelRes),
                            onClick = {
                                inputAction = action
                                onShowInputDialogChange(true)
                            }
                        )
                    }),
                    DropdownEntry(items = listOf(
                        DropdownItem(
                            text = stringResource(R.string.clear_history),
                            onClick = onRequestClearHistory
                        )
                    ))
                ),
                backdrop = menuBackdrop,
                visuals = GlassPopupDefaults.visuals(style = GlassDefaults.style(isDark)),
                collapseOnSelection = true
            )
            GlassPopup(
                show = showTaskMenu,
                onDismissRequest = { showTaskMenu = false },
                anchorBounds = taskMenuBounds,
                backdrop = menuBackdrop,
                visuals = GlassPopupDefaults.visuals(style = GlassDefaults.style(isDark))
            ) {
                GlassPopupItem(
                    text = stringResource(R.string.common_copy_link),
                    icon = remember { MiuixIcons.Symbol.Copy.toImageVector() },
                    onClick = {
                        taskMenuTarget?.let { onCopyUrl(it.noteUrl) }
                        showTaskMenu = false
                    }
                )
                GlassPopupItem(
                    text = stringResource(R.string.delete_content_description),
                    icon = remember { MiuixIcons.Symbol.Delete.toImageVector() },
                    onClick = {
                        taskToDelete = taskMenuTarget
                        confirmDeleteTask = false
                        showDeleteTaskDialog = true
                        showTaskMenu = false
                    }
                )
            }
        }

        // Keep the dialog composed until miuix finishes its exit animation.
        val context = LocalContext.current
        val manualInputTitle = stringResource(R.string.manual_input_links)
        val inputSummary = stringResource(
            if (inputAction == LinkInputAction.WEB_CRAWL) R.string.webview_enter_url else R.string.enter_xhs_url
        )
        val cancelText = stringResource(R.string.cancel)
        val confirmText = stringResource(inputAction.actionLabelRes)
        val pleaseEnterUrl = stringResource(R.string.please_enter_url)
        val invalidLink = stringResource(R.string.invalid_link_please_reenter)

        val inputLinkState = rememberTextFieldState()

        MiuixDialog(
            title = manualInputTitle,
            show = showInputDialog,
            summary = inputSummary,
            onDismissRequest = { onShowInputDialogChange(false) },
            onDismissFinished = {
                val link = submittedLink
                submittedLink = null
                inputLinkState.clearText()
                // Navigation may remove this page, so dispatch only after the dialog closes.
                link?.let {
                    when (inputAction) {
                        LinkInputAction.DOWNLOAD -> onManualInputDownload(it)
                        LinkInputAction.COPY_TEXT -> onCopyText(it)
                        LinkInputAction.WEB_CRAWL -> onWebCrawl(it)
                        LinkInputAction.SAVE_INFO -> onSaveInfo(it)
                    }
                }
            }
        ) {
            Column {
                MiuixDialogTextField(
                    state = inputLinkState,
                    readOnly = !showInputDialog,
                    label = stringResource(
                        if (inputAction == LinkInputAction.WEB_CRAWL) R.string.enter_url_hint else R.string.main_url_example
                    ),
                    useLabelAsPlaceholder = true,
                    lineLimits = TextFieldLineLimits.MultiLine(maxHeightInLines = 4),
                    modifier = Modifier.fillMaxWidth(),
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.padding(top = 16.dp)
                ) {
                    MiuixDialogButton(
                        text = cancelText,
                        onClick = {
                            onShowInputDialogChange(false)
                        },
                        modifier = Modifier.weight(1f),
                        enabled = showInputDialog
                    )
                    MiuixDialogButton(
                        text = confirmText,
                        onClick = {
                            if (!showInputDialog) return@MiuixDialogButton
                            val input = inputLinkState.text.toString().trim()
                            val hasLink = if (inputAction == LinkInputAction.WEB_CRAWL) {
                                UrlUtils.extractFirstUrl(input) != null
                            } else {
                                XhsUrlParser.extractLinks(input).isNotEmpty()
                            }
                            when {
                                input.isEmpty() -> Toast.makeText(context, pleaseEnterUrl, Toast.LENGTH_SHORT).show()
                                !hasLink -> Toast.makeText(context, invalidLink, Toast.LENGTH_SHORT).show()
                                else -> {
                                    submittedLink = input
                                    onShowInputDialogChange(false)
                                }
                            }
                        },
                        modifier = Modifier.weight(1f),
                        enabled = showInputDialog,
                        primary = true
                    )
                }
            }
        }

    }
}

/**
 * 任务 Cell 组件
 */
@Composable
private fun TaskCell(
    task: com.neoruaa.xhsdn.data.DownloadTask,
    downloadSpeeds: StateFlow<Map<Long, Long>>,
    modifier: Modifier = Modifier,
    mediaItems: List<MediaItem> = emptyList(),
    onCopyUrl: () -> Unit,
    onBrowseUrl: () -> Unit,
    onRetry: () -> Unit,
    onContinue: () -> Unit,
    onWebCrawl: () -> Unit,
    onStop: () -> Unit,
    onCancel: () -> Unit,
    onDelete: () -> Unit,
    onMediaClick: (MediaItem) -> Unit = {},
    onClick: (() -> Unit)? = null,
    onShowActions: ((Rect) -> Unit)? = null
) {
    var actionBounds by remember(task.id) { mutableStateOf(Rect.Zero) }
    var cardCoordinates by remember(task.id) { mutableStateOf<LayoutCoordinates?>(null) }
    var pointerPosition by remember(task.id) { mutableStateOf<Offset?>(null) }
    var menuPosition by remember(task.id) { mutableStateOf(Offset.Zero) }
    val menuPositionProvider = remember(menuPosition) {
        object : PopupPositionProvider {
            override fun calculatePosition(
                anchorBounds: IntRect,
                windowBounds: IntRect,
                layoutDirection: LayoutDirection,
                popupContentSize: IntSize,
                popupMargin: IntRect,
                alignment: PopupPositionProvider.Align
            ): IntOffset {
                val x = menuPosition.x.roundToInt()
                val y = menuPosition.y.roundToInt()
                return ListPopupDefaults.ContextMenuPositionProvider.calculatePosition(
                    anchorBounds = IntRect(x, y, x, y),
                    windowBounds = windowBounds,
                    layoutDirection = layoutDirection,
                    popupContentSize = popupContentSize,
                    popupMargin = popupMargin,
                    alignment = alignment
                )
            }

            override fun getMargins(): PaddingValues =
                ListPopupDefaults.ContextMenuPositionProvider.getMargins()
        }
    }
    val statusColor = when (task.status) {
        TaskStatus.FAILED, TaskStatus.PARTIAL -> MiuixTheme.colorScheme.error
        TaskStatus.COMPLETED, TaskStatus.SKIPPED -> MiuixTheme.colorScheme.primary
        else -> MiuixTheme.colorScheme.onSurfaceVariantSummary
    }
    var showActions by remember(task.id) { mutableStateOf(false) }
    var deleteAfterMenuDismiss by remember(task.id) { mutableStateOf(false) }
    val statusText = stringResource(when (task.status) {
        TaskStatus.QUEUED -> R.string.task_status_queued
        TaskStatus.RESOLVING -> R.string.download_resolving
        TaskStatus.DOWNLOADING -> R.string.task_status_downloading
        TaskStatus.COMPLETED -> R.string.task_status_completed
        TaskStatus.FAILED -> R.string.task_status_failed
        TaskStatus.WAITING_FOR_USER -> R.string.download_select
        TaskStatus.PAUSED -> R.string.download_paused
        TaskStatus.PARTIAL -> R.string.download_partial
        TaskStatus.CANCELLED -> R.string.download_cancelled
        TaskStatus.SKIPPED -> R.string.download_skipped
    })

    val typeText = when (// Check if this is a web crawl task (created from WebViewActivity)
        task.noteType) {
        com.neoruaa.xhsdn.data.NoteType.UNKNOWN if (UrlUtils.isXhsLink(task.noteUrl) ||
                task.noteUrl.startsWith("http") && task.totalFiles > 0) -> stringResource(R.string.note_type_web_crawl)
        com.neoruaa.xhsdn.data.NoteType.IMAGE -> stringResource(R.string.note_type_image)
        com.neoruaa.xhsdn.data.NoteType.VIDEO -> stringResource(R.string.note_type_video)
        com.neoruaa.xhsdn.data.NoteType.UNKNOWN -> stringResource(R.string.note_type_unknown)
    }
    
    Column(
        modifier = modifier
            .fillMaxWidth()
            .onGloballyPositioned {
                cardCoordinates = it
                actionBounds = it.boundsInWindow()
            }
            .squircleSurface(
                color = MiuixTheme.colorScheme.surfaceVariant,
                cornerRadius = 18.dp
            )
            .animateContentSize(
                animationSpec = spring(
                    dampingRatio = 0.9f,
                    stiffness = 560f
                ),
                alignment = Alignment.TopStart
            )
            .pointerInput(task.id) {
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
                    val coordinates = cardCoordinates?.takeIf { it.isAttached }
                    pointerPosition = coordinates?.localToWindow(down.position) ?: actionBounds.topLeft + down.position
                    try {
                        while (true) {
                            val event = awaitPointerEvent(PointerEventPass.Initial)
                            val change = event.changes.firstOrNull { it.id == down.id }
                            if (change != null && change.pressed) {
                                val currentCoordinates = cardCoordinates?.takeIf { it.isAttached }
                                pointerPosition = currentCoordinates?.localToWindow(change.position)
                                    ?: actionBounds.topLeft + change.position
                            }
                            if (event.changes.none { it.pressed }) break
                        }
                    } finally {
                        pointerPosition = null
                    }
                }
            }
            .combinedClickable(
                onClick = { onClick?.invoke() },
                onLongClickLabel = stringResource(R.string.more_options),
                onLongClick = {
                    val position = pointerPosition ?: actionBounds.center
                    if (onShowActions != null) {
                        onShowActions(Rect(position.x, position.y, position.x, position.y))
                    } else {
                        menuPosition = position
                        showActions = true
                    }
                }
            )
            .padding(vertical = 16.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
        ) {
            // 顶部：时间 + 状态标签
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // 创建时间
                Text(
                    text = formatTime(task.createdAt),
                    fontSize = MiuixTheme.textStyles.body2.fontSize,
                    fontWeight = FontWeight.Medium,
                    color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                    modifier = Modifier.padding(start = 2.dp)
                )

                // 状态标签
                Box(
                    modifier = Modifier
                        .background(statusColor.copy(alpha = 0.1f), ContinuousCapsule)
                        .padding(horizontal = 8.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = statusText,
                        fontSize = 11.sp,
                        color = statusColor,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // 标题（最多两行）
            Text(
                text = task.displayTitle,
                fontSize = MiuixTheme.textStyles.body2.fontSize,
                fontWeight = FontWeight.Medium,
                maxLines = 2,
                overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(4.dp))

            // 类型 + 文件数量
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.task_info_format, typeText, task.totalFiles),
                    fontSize = MiuixTheme.textStyles.body2.fontSize,
                    color = MiuixTheme.colorScheme.onSurfaceVariantSummary
                )

                if (task.failedFiles > 0) {
                    Text(
                        text = stringResource(R.string.failed_files_format, task.failedFiles),
                        fontSize = MiuixTheme.textStyles.body2.fontSize,
                        color = MiuixTheme.colorScheme.error
                    )
                }
            }

            // 进度条（仅下载中显示）
            if (task.totalFiles > 0 && task.status == com.neoruaa.xhsdn.data.TaskStatus.DOWNLOADING) {
                Spacer(modifier = Modifier.height(8.dp))
                Column {
                    // 进度文本
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = stringResource(R.string.files_completed_format, task.completedFiles, task.totalFiles),
                            fontSize = 11.sp,
                            color = MiuixTheme.colorScheme.onSurfaceVariantSummary
                        )
                        Text(
                            text = stringResource(R.string.progress_format, (task.progress * 100).toInt()),
                            fontSize = 11.sp,
                            color = MiuixTheme.colorScheme.onSurfaceVariantSummary
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    // 进度条
                    LinearProgressIndicator(
                        progress = task.progress,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(3.dp))
                    )
                }
            }
        }

        // Keep the scroll viewport edge-to-edge and its content inset aligned with the text.
        if (mediaItems.isNotEmpty()) {
            val previewScroll = rememberScrollState()
            val cardColor = MiuixTheme.colorScheme.surfaceVariant
            val isRtl = LocalLayoutDirection.current == LayoutDirection.Rtl
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 16.dp)
                    .drawWithCache {
                        val edgeWidth = 16.dp.toPx().coerceAtMost(size.width / 2)
                        val edgeSize = androidx.compose.ui.geometry.Size(edgeWidth, size.height)
                        val transparent = cardColor.copy(alpha = 0f)
                        val leftFade = Brush.horizontalGradient(listOf(cardColor, transparent), endX = edgeWidth)
                        val rightStart = size.width - edgeWidth
                        val rightFade = Brush.horizontalGradient(listOf(transparent, cardColor), startX = rightStart, endX = size.width)
                        onDrawWithContent {
                            drawContent()
                            val before = previewScroll.value.toFloat()
                            val after = (previewScroll.maxValue - previewScroll.value).toFloat()
                            val leftOverflow = if (isRtl) after else before
                            val rightOverflow = if (isRtl) before else after
                            if (leftOverflow > 0) drawRect(leftFade, size = edgeSize,
                                alpha = (leftOverflow / edgeWidth).coerceIn(0f, 1f))
                            if (rightOverflow > 0) drawRect(rightFade, topLeft = Offset(rightStart, 0f), size = edgeSize,
                                alpha = (rightOverflow / edgeWidth).coerceIn(0f, 1f))
                        }
                    }
                    .horizontalScroll(previewScroll)
                    .padding(horizontal = 16.dp)
            ) {
                mediaItems.forEach { item ->
                    Box(
                        modifier = Modifier
                            .size(60.dp)
                            .squircleSurface(
                                color = MiuixTheme.colorScheme.surface,
                                cornerRadius = 8.dp
                            )
                            .clickable { onMediaClick(item) }
                    ) {
                        val bitmap = rememberThumbnail(item)
                        bitmap?.let {
                            Image(
                                bitmap = it,
                                contentDescription = null,
                                contentScale = androidx.compose.ui.layout.ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                    }
                }
            }
        }

        val statusMessage = task.errorMessage?.takeIf(String::isNotBlank)
        val hasTaskActions = task.status != TaskStatus.COMPLETED && task.status != TaskStatus.SKIPPED
        if (statusMessage != null || hasTaskActions) {
            Row(
                modifier = Modifier.fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .padding(top = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (task.status == TaskStatus.DOWNLOADING) {
                    TaskDownloadSpeed(task.id, downloadSpeeds, Modifier.weight(1f))
                } else if (statusMessage != null) {
                    Text(
                        text = statusMessage,
                        modifier = Modifier.weight(1f),
                        fontSize = 12.sp,
                        color = MiuixTheme.colorScheme.onSurfaceVariantSummary
                    )
                } else {
                    Spacer(Modifier.weight(1f))
                }
                if (hasTaskActions) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (task.isActive || task.status == TaskStatus.PAUSED) {
                            ActionIconButton(imageVector = remember { MiuixIcons.Symbol.Close.toImageVector() }, contentDescription = stringResource(R.string.download_cancel), onClick = onCancel)
                        }
                        if (task.status in setOf(TaskStatus.QUEUED, TaskStatus.RESOLVING, TaskStatus.DOWNLOADING)) {
                            ActionIconButton(imageVector = remember { MiuixIcons.Symbol.Pause.toImageVector() }, contentDescription = stringResource(R.string.download_pause), onClick = onStop)
                        }
                        if (task.status in setOf(TaskStatus.PAUSED, TaskStatus.WAITING_FOR_USER)) {
                            ActionIconButton(imageVector = if (task.status == TaskStatus.WAITING_FOR_USER) {
                                    remember { MiuixIcons.Symbol.SelectAll.toImageVector() }
                                } else {
                                    remember { MiuixIcons.Symbol.Play.toImageVector() }
                                },
                                contentDescription = stringResource(if (task.status == TaskStatus.WAITING_FOR_USER) R.string.download_select else R.string.download_resume), onClick = onContinue)
                        }
                        if (task.status in setOf(TaskStatus.FAILED, TaskStatus.PARTIAL, TaskStatus.CANCELLED)) {
                            ActionIconButton(imageVector = remember { MiuixIcons.Symbol.Refresh.toImageVector() }, contentDescription = stringResource(R.string.retry), onClick = onRetry)
                            ActionIconButton(imageVector = remember { MiuixIcons.Symbol.Link.toImageVector() }, contentDescription = stringResource(R.string.web_crawl_option), onClick = onWebCrawl)
                        }
                    }
                }
            }
        }
        OverlayListPopup(
            show = showActions,
            popupPositionProvider = menuPositionProvider,
            alignment = PopupPositionProvider.Align.End,
            renderInRootScaffold = LocalMiuixComponentScope.current.popupInRootScaffold,
            onDismissRequest = { showActions = false },
            onDismissFinished = {
                if (deleteAfterMenuDismiss) {
                    deleteAfterMenuDismiss = false
                    onDelete()
                }
            }
        ) {
            ListPopupColumn {
                val actions = listOf(
                    DropdownItem(
                        text = stringResource(R.string.common_copy_link),
                        icon = { Icon(remember { MiuixIcons.Symbol.Copy.toImageVector() }, contentDescription = null, modifier = it) }
                    ),
                    DropdownItem(
                        text = stringResource(R.string.delete_content_description),
                        icon = { Icon(remember { MiuixIcons.Symbol.Delete.toImageVector() }, contentDescription = null, modifier = it) }
                    )
                )
                actions.forEachIndexed { index, action ->
                    DropdownImpl(
                        item = action,
                        optionSize = actions.size,
                        isSelected = false,
                        index = index,
                        onSelectedIndexChange = {
                            showActions = false
                            if (index == 0) onCopyUrl() else deleteAfterMenuDismiss = true
                        }
                    )
                }
            }
        }

    }
}

/**
 * 格式化时间戳为可读字符串
 */
private fun formatTime(timestamp: Long): String {
    val sdf = java.text.SimpleDateFormat("MM-dd HH:mm", java.util.Locale.getDefault())
    return sdf.format(java.util.Date(timestamp))
}

@Composable
private fun TaskDownloadSpeed(
    taskId: Long,
    downloadSpeeds: StateFlow<Map<Long, Long>>,
    modifier: Modifier = Modifier
) {
    val bytesPerSecond by remember(taskId, downloadSpeeds) {
        downloadSpeeds.map { it[taskId] ?: 0L }.distinctUntilChanged()
    }.collectAsStateWithLifecycle(initialValue = 0L)
    Text(
        text = stringResource(R.string.task_download_speed,
            android.text.format.Formatter.formatShortFileSize(LocalContext.current, bytesPerSecond)),
        modifier = modifier,
        fontSize = 12.sp,
        color = MiuixTheme.colorScheme.onSurfaceVariantSummary
    )
}

@Composable
private fun rememberThumbnail(item: MediaItem): ImageBitmap? {
    val context = LocalContext.current
    // 先检查缓存
    val cachedBitmap = thumbnailCache.get(item.path)
    if (cachedBitmap != null) {
        return cachedBitmap
    }
    
    val state = produceState<ImageBitmap?>(initialValue = null, key1 = item.path) {
        value = withContext(Dispatchers.IO) {
            // 再次检查缓存（可能在等待期间被其他协程加载）
            thumbnailCache.get(item.path)?.let { return@withContext it }
            
            val bitmap = runCatching {
                when (item.type) {
                    MediaType.IMAGE -> context.decodeSampledBitmap(item.media, 200, 200)?.asImageBitmap()
                    MediaType.VIDEO -> context.createVideoThumbnail(item.media, 200, 200)?.asImageBitmap()
                    MediaType.OTHER -> null
                }
            }.getOrNull()
            
            // 存入缓存
            bitmap?.let { thumbnailCache.put(item.path, it) }
            bitmap
        }
    }
    return state.value
}


private fun decodeSampledBitmap(path: String, reqWidth: Int, reqHeight: Int): android.graphics.Bitmap? {
    val options = android.graphics.BitmapFactory.Options().apply { inJustDecodeBounds = true }
    android.graphics.BitmapFactory.decodeFile(path, options)
    if (options.outWidth <= 0 || options.outHeight <= 0) return null
    options.inSampleSize = calculateInSampleSize(options, reqWidth, reqHeight)
    options.inJustDecodeBounds = false
    return android.graphics.BitmapFactory.decodeFile(path, options)
}

private fun calculateInSampleSize(options: android.graphics.BitmapFactory.Options, reqWidth: Int, reqHeight: Int): Int {
    val (height: Int, width: Int) = options.run { outHeight to outWidth }
    var inSampleSize = 1
    if (height > reqHeight || width > reqWidth) {
        val halfHeight: Int = height / 2
        val halfWidth: Int = width / 2
        while (halfHeight / inSampleSize >= reqHeight && halfWidth / inSampleSize >= reqWidth) {
            inSampleSize *= 2
        }
    }
    return inSampleSize
}

private fun createVideoThumbnail(file: File): android.graphics.Bitmap? {
    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
        android.media.ThumbnailUtils.createVideoThumbnail(
            file,
            Size(640, 360),
            null
        )
    } else {
        @Suppress("DEPRECATION")
        android.media.ThumbnailUtils.createVideoThumbnail(
            file.path,
            android.provider.MediaStore.Video.Thumbnails.MINI_KIND
        )
    }
}
