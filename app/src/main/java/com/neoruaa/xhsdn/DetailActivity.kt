package com.neoruaa.xhsdn

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.content.res.Configuration
import android.graphics.Color as AndroidColor
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.lazy.staggeredgrid.LazyVerticalStaggeredGrid
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridCells
import androidx.compose.foundation.lazy.staggeredgrid.LazyStaggeredGridState
import androidx.compose.foundation.lazy.staggeredgrid.rememberLazyStaggeredGridState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.only
import com.neoruaa.xhsdn.ui.MiuixAppTheme
import com.neoruaa.xhsdn.ui.MiuixDialog
import com.neoruaa.xhsdn.ui.MiuixDialogButton
import com.neoruaa.xhsdn.ui.MiuixComponentHost
import com.neoruaa.xhsdn.ui.safeWindowInsets
import com.neoruaa.xhsdn.ui.LocalMiuixComponentScope
import com.neoruaa.xhsdn.ui.useMiuixOs4
import com.neoruaa.xhsdn.ui.AdaptiveTopAppBar
import com.neoruaa.xhsdn.ui.TopAppBarBackButton
import com.neoruaa.xhsdn.ui.TopAppBarIconButton
import com.neoruaa.xhsdn.ui.DetailMediaWaterfall
import com.neoruaa.xhsdn.ui.miuixBackdropSource
import com.neoruaa.xhsdn.ui.miuixVerticalScrollEffects
import com.neoruaa.xhsdn.ui.rememberContentUnderTopBar
import com.neoruaa.xhsdn.ui.rememberMiuixTopBarBackdrop
import com.neoruaa.xhsdn.ui.rememberWindowLayoutInfo
import com.neoruaa.xhsdn.ui.navigation.AppRoute
import com.neoruaa.xhsdn.viewmodels.DetailViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import top.yukonga.miuix.kmp.basic.Card
import top.yukonga.miuix.kmp.basic.CardDefaults
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.SmallTitle
import top.yukonga.miuix.kmp.basic.Scaffold
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.basic.TopAppBar
import top.yukonga.miuix.kmp.basic.TopAppBarState
import top.yukonga.miuix.kmp.basic.rememberTopAppBarState
import top.yukonga.miuix.kmp.basic.MiuixScrollBehavior
import top.yukonga.miuix.kmp.symbol.rememberSymbolPainter
import top.yukonga.miuix.kmp.symbol.toImageVector
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.symbol.Delete
import top.yukonga.miuix.kmp.theme.ColorSchemeMode
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.theme.ThemeController
import java.io.File
import androidx.core.content.FileProvider
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridItemSpan
import androidx.compose.foundation.text.selection.SelectionContainer
import com.neoruaa.xhsdn.viewmodels.MediaItem
import com.neoruaa.xhsdn.viewmodels.MediaType
import com.neoruaa.xhsdn.utils.detectMediaType
import com.neoruaa.xhsdn.utils.decodeSampledBitmap
import com.neoruaa.xhsdn.utils.createVideoThumbnail
import com.neoruaa.xhsdn.utils.deleteStoredMedia
import com.neoruaa.xhsdn.utils.storedMediaExists
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.lifecycle.Lifecycle
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.flowOf
import top.yukonga.miuix.kmp.overlay.OverlayListPopup
import top.yukonga.miuix.kmp.basic.DropdownEntry
import top.yukonga.miuix.kmp.basic.DropdownItem
import top.yukonga.miuix.kmp.glass.GlassIconDropdownMenu
import top.yukonga.miuix.kmp.glass.GlassPopupDefaults
import top.yukonga.miuix.kmp.glass.GlassTopAppBarDefaults
import top.yukonga.miuix.kmp.glass.glassPopupAnchor
import top.yukonga.miuix.kmp.glass.glassPopupAnchorContent
import top.yukonga.miuix.kmp.glass.rememberGlassPopupAnchor
import top.yukonga.miuix.kmp.icon.symbol.More
import top.yukonga.miuix.kmp.icon.symbol.Copy
import top.yukonga.miuix.kmp.material.GlassDefaults
import top.yukonga.miuix.kmp.icon.symbol.Info
import top.yukonga.miuix.kmp.icon.symbol.MoreCircle
import top.yukonga.miuix.kmp.icon.symbol.Play
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import top.yukonga.miuix.kmp.basic.DropdownImpl
import top.yukonga.miuix.kmp.basic.ListPopupColumn
import top.yukonga.miuix.kmp.basic.PopupPositionProvider
import top.yukonga.miuix.kmp.squircle.squircleBackground
import top.yukonga.miuix.kmp.squircle.squircleSurface

data class DetailUiState(
    val mediaItems: List<MediaItem> = emptyList(),
    val taskTitle: String = "",
    val isDownloading: Boolean = false,
    val noteContent: String? = null,
    val downloadCards: List<com.neoruaa.xhsdn.feature.detail.DetailMediaCard> = emptyList(),
    val taskId: Long? = null,
)

class DetailActivity : ComponentActivity() {
    companion object {
        private const val EXTRA_TASK_ID = "task_id"
        private const val EXTRA_TASK_TITLE = "task_title"
        private const val EXTRA_FILE_PATHS = "file_paths"
        private const val EXTRA_NOTE_CONTENT = "note_content"
        private const val EXTRA_NOTE_URL = "note_url"

        fun newIntent(context: Context, taskId: String, taskTitle: String, filePaths: List<String>, noteContent: String? = null, noteUrl: String? = null): Intent {
            return Intent(context, DetailActivity::class.java).apply {
                putExtra(EXTRA_TASK_ID, taskId)
                putExtra(EXTRA_TASK_TITLE, taskTitle)
                putStringArrayListExtra(EXTRA_FILE_PATHS, ArrayList(filePaths))
                putExtra(EXTRA_NOTE_CONTENT, noteContent)
                putExtra(EXTRA_NOTE_URL, noteUrl)
            }
        }

        fun newIntent(context: Context, taskId: Long, taskTitle: String, filePaths: List<String>, noteContent: String? = null, noteUrl: String? = null): Intent {
            return newIntent(context, taskId.toString(), taskTitle, filePaths, noteContent, noteUrl)
        }
    }

    private val viewModel: DetailViewModel by lazy {
        ViewModelProvider(this)[DetailViewModel::class.java]
    }
    private var taskId: Long? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        WindowCompat.setDecorFitsSystemWindows(window, false)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            window.isNavigationBarContrastEnforced = false
        }

        // 获取传递的数据
        val filePaths = intent.getStringArrayListExtra(EXTRA_FILE_PATHS) ?: arrayListOf()
        taskId = intent.getStringExtra(EXTRA_TASK_ID)?.toLongOrNull()
        val noteContent = intent.getStringExtra(EXTRA_NOTE_CONTENT)
        val noteUrl = intent.getStringExtra(EXTRA_NOTE_URL) // Get the note URL

        // 构建媒体项列表
        val mediaItems = filePaths.map { path -> MediaItem(path, detectMediaType(path)) }
        taskId?.let { id -> lifecycleScope.launch {
            val container = (application as XHSApplication).appContainer
            container.initialization.await()
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                container.taskRepository.observeTask(id).collect { task ->
                    task?.let { viewModel.updateState(DetailUiState(it.mediaRefs.map(::MediaItem), getString(R.string.download_detail_title), it.isActive, it.noteContent)) }
                }
            }
        } }

        // 更新UI状态
        viewModel.updateState(
            DetailUiState(
                mediaItems = mediaItems,
                taskTitle = getString(R.string.download_detail_title), // Use context to get string resource
                isDownloading = false,
                noteContent = noteContent
            )
        )

        setContent {
            val controller = remember { ThemeController(ColorSchemeMode.System) }
            val uiState by viewModel.state.collectAsStateWithLifecycle()
            val topBarState = rememberTopAppBarState()
            val container = (application as XHSApplication).appContainer
            val cards by remember(taskId) {
                taskId?.let { com.neoruaa.xhsdn.feature.detail.observeDetailMediaCards(container.taskRepository, container.taskDatabase.downloadSessionDao(), it) }
                    ?: flowOf(emptyList())
            }.collectAsStateWithLifecycle(initialValue = emptyList())
            MiuixAppTheme(controller = controller) {
                MiuixComponentHost {
                    DetailScreen(
                        uiState = uiState.copy(downloadCards = cards, taskId = taskId),
                        onBack = { finish() },
                        onMediaClick = { openFile(it) },
                        onDeleteMedia = { mediaItem ->
                            if (deleteStoredMedia(mediaItem.media)) {
                                taskId?.let { id -> lifecycleScope.launch { (application as XHSApplication).appContainer.taskRepository.removeMediaRef(id, mediaItem.path) } }
                                viewModel.removeMediaItem(mediaItem)
                            } else {
                                showToast(getString(R.string.delete_file_failed, mediaItem.media.displayName))
                            }
                        },
                        onCopyUrl = {
                            if (!noteUrl.isNullOrEmpty()) {
                                val clipboard = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                clipboard.setPrimaryClip(ClipData.newPlainText("xhs_url", noteUrl))
                                Toast.makeText(this, R.string.link_copied, Toast.LENGTH_SHORT).show()
                            }
                        },
                        onWebCrawl = {
                            if (!noteUrl.isNullOrEmpty()) {
                                val cleanUrl = com.neoruaa.xhsdn.utils.UrlUtils.extractFirstUrl(noteUrl)
                                if (cleanUrl != null) {
                                    startActivity(
                                        Intent(this, WebViewActivity::class.java).apply {
                                            putExtra("url", cleanUrl)
                                        }
                                    )
                                    finish()
                                } else {
                                    Toast.makeText(this, R.string.no_valid_link_found, Toast.LENGTH_SHORT).show()
                                }
                            }
                        },
                        topBarState = topBarState
                    )
                }
            }
        }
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
            clipData = ClipData.newRawUri(item.media.displayName, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        kotlin.runCatching { startActivity(intent) }.onFailure {
            showToast(getString(R.string.unable_to_open_file_error, it.message))
        }
    }

    private fun showToast(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }

}

@Composable
internal fun DetailRoute(
    route: AppRoute.Detail,
    onBack: () -> Unit,
    onOpenWebView: (String) -> Unit
) {
    val context = LocalContext.current
    val resources = androidx.compose.ui.platform.LocalResources.current
    val detailTitle = stringResource(R.string.download_detail_title)
    val taskId = remember(route.taskId) { route.taskId.toLongOrNull() }
    val repository = remember(context) { (context.applicationContext as XHSApplication).appContainer.taskRepository }
    val task by remember(taskId) { taskId?.let(repository::observeTask) ?: flowOf(null) }.collectAsStateWithLifecycle(initialValue = null)
    val scope = androidx.compose.runtime.rememberCoroutineScope()
    val initialMediaItems = remember(route) { route.filePaths.map { path -> MediaItem(path, detectMediaType(path)) } }
    var uiState by remember(route) {
        mutableStateOf(
            DetailUiState(
                mediaItems = initialMediaItems,
                taskTitle = detailTitle,
                isDownloading = false,
                noteContent = route.noteContent
            )
        )
    }
    androidx.compose.runtime.LaunchedEffect(task) {
        task?.let { uiState = uiState.copy(mediaItems = it.mediaRefs.map(::MediaItem), isDownloading = it.isActive, noteContent = it.noteContent) }
    }
    val topBarState = rememberTopAppBarState()
    val container = remember(context) { (context.applicationContext as XHSApplication).appContainer }
    val cards by remember(taskId) {
        taskId?.let { com.neoruaa.xhsdn.feature.detail.observeDetailMediaCards(repository, container.taskDatabase.downloadSessionDao(), it) }
            ?: flowOf(emptyList())
    }.collectAsStateWithLifecycle(initialValue = emptyList())

    DetailScreen(
        uiState = uiState.copy(downloadCards = cards, taskId = taskId),
        onBack = onBack,
        onMediaClick = { item -> openRouteMedia(context, item) },
        onDeleteMedia = { mediaItem ->
            if (context.deleteStoredMedia(mediaItem.media)) {
                taskId?.let { id -> scope.launch { repository.removeMediaRef(id, mediaItem.path) } }
                uiState = uiState.copy(
                    mediaItems = uiState.mediaItems.filter { it.path != mediaItem.path }
                )
            } else {
                Toast.makeText(
                    context,
                    resources.getString(R.string.delete_file_failed, mediaItem.media.displayName),
                    Toast.LENGTH_SHORT
                ).show()
            }
        },
        onCopyUrl = {
            route.noteUrl?.takeIf { it.isNotBlank() }?.let { url ->
                val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                clipboard.setPrimaryClip(ClipData.newPlainText("xhs_url", url))
                Toast.makeText(context, R.string.link_copied, Toast.LENGTH_SHORT).show()
            }
        },
        onWebCrawl = {
            val cleanUrl = route.noteUrl?.let(com.neoruaa.xhsdn.utils.UrlUtils::extractFirstUrl)
            if (cleanUrl != null) {
                onOpenWebView(cleanUrl)
            } else {
                Toast.makeText(context, R.string.no_valid_link_found, Toast.LENGTH_SHORT).show()
            }
        },
        topBarState = topBarState
    )
}

private fun openRouteMedia(context: Context, item: MediaItem) {
    if (!context.storedMediaExists(item.media)) {
        Toast.makeText(
            context,
            context.getString(R.string.file_does_not_exist, item.path),
            Toast.LENGTH_SHORT
        ).show()
        return
    }
    val mimeType = item.media.mimeType.takeUnless { it == "application/octet-stream" } ?: when (item.type) {
        MediaType.VIDEO -> "video/*"
        MediaType.IMAGE -> "image/*"
        MediaType.OTHER -> "*/*"
    }
    val uri = item.media.legacyPath?.let { path ->
        FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", File(path))
    } ?: item.media.androidUri
    val intent = Intent(Intent.ACTION_VIEW).apply {
        setDataAndType(uri, mimeType)
        clipData = ClipData.newRawUri(item.media.displayName, uri)
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }
    runCatching { context.startActivity(intent) }.onFailure {
        Toast.makeText(
            context,
            context.getString(R.string.unable_to_open_file_error, it.message),
            Toast.LENGTH_SHORT
        ).show()
    }
}

@Composable
private fun DetailScreen(
    uiState: DetailUiState,
    onBack: () -> Unit,
    onMediaClick: (MediaItem) -> Unit,
    onDeleteMedia: (MediaItem) -> Unit,
    onCopyUrl: () -> Unit,
    onWebCrawl: () -> Unit,
    topBarState: TopAppBarState
) {
    val scrollBehavior = MiuixScrollBehavior(state = topBarState)
    val gridState = rememberLazyStaggeredGridState()
    val contentUnderTopBar by rememberContentUnderTopBar(gridState, scrollBehavior)
    val windowLayoutInfo = rememberWindowLayoutInfo()
    val topBarBackdrop = rememberMiuixTopBarBackdrop()

    val componentScope = LocalMiuixComponentScope.current
    val useOs4 = useMiuixOs4()
    val menuBackdrop = rememberMiuixTopBarBackdrop()
    val menuAnchor = rememberGlassPopupAnchor()
    val moreIcon = remember(useOs4) {
        (if (useOs4) MiuixIcons.Symbol.More else MiuixIcons.Symbol.MoreCircle).toImageVector()
    }
    var menuExpanded by remember { mutableStateOf(false) }
    var mediaToDelete by remember { mutableStateOf<MediaItem?>(null) }
    var showDeleteDialog by remember { mutableStateOf(false) }
    var confirmDeleteAfterDismiss by remember { mutableStateOf(false) }
    val copyLabel = stringResource(R.string.copy_link)
    val menuEntries = listOf(DropdownEntry(items = listOf(
        DropdownItem(
            text = copyLabel,
            icon = { modifier -> Icon(rememberSymbolPainter(MiuixIcons.Symbol.Copy), null, modifier = modifier) },
            onClick = {
                menuExpanded = false
                onCopyUrl()
            }
        )
    )))

    Box(Modifier.fillMaxSize()) {
        Scaffold(
            modifier = Modifier.miuixBackdropSource(menuBackdrop),
            contentWindowInsets = safeWindowInsets().only(WindowInsetsSides.Top),
            topBar = {
                AdaptiveTopAppBar(
                    title = uiState.taskTitle,
                    isWideScreen = windowLayoutInfo.isWideScreen,
                    backdrop = topBarBackdrop,
                    isContentScrolled = contentUnderTopBar,
                    navigationIcon = {
                        TopAppBarBackButton(
                            contentDescription = stringResource(R.string.back_content_description),
                            onClick = onBack
                        )
                    },
                    actions = {
                        Box(contentAlignment = Alignment.Center) {
                            TopAppBarIconButton(
                                imageVector = moreIcon,
                                contentDescription = stringResource(R.string.more_options),
                                onClick = { menuExpanded = true },
                                modifier = if (useOs4) Modifier.glassPopupAnchor(
                                    anchor = menuAnchor,
                                    cornerRadius = GlassTopAppBarDefaults.ButtonSize / 2,
                                    floating = contentUnderTopBar
                                ) else Modifier,
                                iconModifier = if (useOs4) Modifier.glassPopupAnchorContent(menuAnchor) else Modifier
                            )
                            if (!useOs4) {
                                OverlayListPopup(
                                    show = menuExpanded,
                                    alignment = PopupPositionProvider.Align.TopEnd,
                                    renderInRootScaffold = componentScope.popupInRootScaffold,
                                    onDismissRequest = { menuExpanded = false }
                                ) {
                                    ListPopupColumn {
                                        DropdownImpl(
                                            text = copyLabel,
                                            optionSize = 1,
                                            isSelected = false,
                                            onSelectedIndexChange = {
                                                menuExpanded = false
                                                onCopyUrl()
                                            },
                                            index = 0
                                        )
                                    }
                                }
                            }
                        }
                    },
                    scrollBehavior = scrollBehavior
                )
            }
        ) { padding ->
            Box(Modifier.fillMaxSize().background(MiuixTheme.colorScheme.surface).miuixBackdropSource(topBarBackdrop)) {
                FilesPage(
                    gridState = gridState,
                    uiState = uiState,
                    onMediaClick = onMediaClick,
                    onDeleteMedia = { item ->
                        mediaToDelete = item
                        confirmDeleteAfterDismiss = false
                        showDeleteDialog = true
                    },
                    topPadding = padding.calculateTopPadding(),
                    contentStartPadding = windowLayoutInfo.contentStartPadding,
                    contentEndPadding = windowLayoutInfo.contentEndPadding,
                    modifier = Modifier.fillMaxSize()
                        .miuixVerticalScrollEffects(scrollBehavior)
                )
            }
        }
        if (useOs4) {
            GlassIconDropdownMenu(
                show = menuExpanded,
                onDismissRequest = { menuExpanded = false },
                anchor = menuAnchor,
                anchorContent = {
                    Icon(moreIcon, stringResource(R.string.more_options), modifier = Modifier.size(28.dp))
                },
                entries = menuEntries,
                backdrop = menuBackdrop,
                visuals = GlassPopupDefaults.visuals(style = GlassDefaults.style(isSystemInDarkTheme()))
            )
        }
    }

    mediaToDelete?.let { item ->
        val fileName = item.media.displayName.ifBlank { File(item.path).name }
        MiuixDialog(
            title = stringResource(R.string.delete_file_dialog_title),
            summary = stringResource(R.string.delete_file_dialog_message, fileName),
            show = showDeleteDialog,
            onDismissRequest = { showDeleteDialog = false },
            onDismissFinished = {
                val target = mediaToDelete
                val confirmed = confirmDeleteAfterDismiss
                confirmDeleteAfterDismiss = false
                mediaToDelete = null
                if (confirmed && target != null) {
                    onDeleteMedia(target)
                }
            }
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.padding(top = 8.dp)
            ) {
                MiuixDialogButton(
                    text = stringResource(R.string.cancel),
                    onClick = { showDeleteDialog = false },
                    modifier = Modifier.weight(1f),
                    enabled = showDeleteDialog
                )
                MiuixDialogButton(
                    text = stringResource(R.string.apply),
                    onClick = {
                        confirmDeleteAfterDismiss = true
                        showDeleteDialog = false
                    },
                    modifier = Modifier.weight(1f),
                    enabled = showDeleteDialog,
                    destructive = true
                )
            }
        }
    }
}

@Composable
private fun FilesPage(
    gridState: LazyStaggeredGridState,
    uiState: DetailUiState,
    onMediaClick: (MediaItem) -> Unit,
    onDeleteMedia: (MediaItem) -> Unit,
    topPadding: androidx.compose.ui.unit.Dp,
    contentStartPadding: androidx.compose.ui.unit.Dp,
    contentEndPadding: androidx.compose.ui.unit.Dp,
    modifier: Modifier = Modifier
) {
    val gridPadding = PaddingValues(
        top = topPadding,
        start = contentStartPadding + 12.dp,
        end = contentEndPadding + 12.dp
    )
    LazyVerticalStaggeredGrid(
        state = gridState,
        columns = StaggeredGridCells.Fixed(2),
        verticalItemSpacing = 10.dp,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        contentPadding = gridPadding,
        modifier = modifier.consumeWindowInsets(gridPadding),
        overscrollEffect = null
    ) {

        // ===== 笔记文案（单列 / 满行）=====
        if (uiState.noteContent != null) {
            item(
                key = "note_content_title",
                span = StaggeredGridItemSpan.FullLine
            ) {
                SmallTitle(
                    text = stringResource(R.string.notes_content_title),
                    insideMargin = PaddingValues(horizontal = 16.dp, vertical = 8.dp)
                )
            }
            item(
                key = "note_content",
                span = StaggeredGridItemSpan.FullLine
            ) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 10.dp),
                    cornerRadius = 18.dp,
                    colors = CardDefaults.defaultColors(
                        color = MiuixTheme.colorScheme.background
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        SelectionContainer {
                            Text(
                                text = uiState.noteContent.replace("[话题]", ""),
                                fontSize = MiuixTheme.textStyles.headline1.fontSize,
                                fontWeight = FontWeight.Medium,
                                color = MiuixTheme.colorScheme.onBackground
                            )
                        }
                    }
                }
            }
        }

        // ===== 已下载文件标题（单列 / 满行）=====
        item(
            key = "downloaded_files_title",
            span = StaggeredGridItemSpan.FullLine
        ) {
            SmallTitle(
                text = stringResource(if (uiState.downloadCards.any { it.stored == null }) R.string.detail_media_files else R.string.downloaded_files_title_lower),
                insideMargin = PaddingValues(horizontal = 16.dp, vertical = 8.dp)
            )
        }

        // ===== 空态（单列 / 满行）=====
        if (uiState.mediaItems.isEmpty() && uiState.downloadCards.isEmpty()) {
            item(
                key = "downloaded_files_empty",
                span = StaggeredGridItemSpan.FullLine
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .squircleBackground(
                            color = MiuixTheme.colorScheme.surfaceVariant,
                            cornerRadius = 18.dp
                        )
                ) {
                    Text(
                        text = stringResource(R.string.no_downloaded_files),
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }
        } else {
            item(
                key = "downloaded_files",
                span = StaggeredGridItemSpan.FullLine
            ) {
                DetailMediaWaterfall(
                    mediaItems = uiState.mediaItems,
                    onMediaClick = onMediaClick,
                    onDeleteMedia = onDeleteMedia,
                    cards = uiState.downloadCards,
                    taskId = uiState.taskId,
                )
            }
        }

        item(
            key = "detail_bottom_spacer",
            span = StaggeredGridItemSpan.FullLine
        ) {
            Spacer(
                modifier = Modifier
                    .height(24.dp)
                    .navigationBarsPadding()
            )
        }
    }
}
