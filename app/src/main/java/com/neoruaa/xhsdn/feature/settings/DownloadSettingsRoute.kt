package com.neoruaa.xhsdn.feature.settings

import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.text.input.OutputTransformation
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import top.yukonga.miuix.kmp.preference.SwitchPreference
import top.yukonga.miuix.kmp.preference.ArrowPreference
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.neoruaa.xhsdn.R
import com.neoruaa.xhsdn.XHSApplication
import com.neoruaa.xhsdn.data.network.SessionCredentials
import com.neoruaa.xhsdn.data.settings.*
import com.neoruaa.xhsdn.data.tasks.exportRecords
import com.neoruaa.xhsdn.ui.*
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import top.yukonga.miuix.kmp.basic.*
import top.yukonga.miuix.kmp.symbol.toImageVector
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.symbol.Link
import top.yukonga.miuix.kmp.icon.symbol.FileDownloads
import top.yukonga.miuix.kmp.icon.symbol.Refresh
import top.yukonga.miuix.kmp.theme.MiuixTheme

@Composable
internal fun DownloadSettingsRoute(section: Int, onBack: () -> Unit, onOpenBrowser: () -> Unit) {
    val context = LocalContext.current
    val resources = androidx.compose.ui.platform.LocalResources.current
    val container = remember(context) { (context.applicationContext as XHSApplication).appContainer }
    val repository = container.settingsRepository
    val settings by repository.settings.collectAsStateWithLifecycle(repository.currentSettings)
    val options = settings.downloadOptions
    val authors by remember { container.taskDatabase.downloadSessionDao().observeAuthors() }.collectAsStateWithLifecycle(emptyList())
    val scope = rememberCoroutineScope()
    val layout = rememberWindowLayoutInfo()
    val scrollBehavior = MiuixScrollBehavior(rememberTopAppBarState())
    val listState = rememberLazyListState()
    val contentUnderTopBar by rememberContentUnderTopBar(listState, scrollBehavior)
    val backdrop = rememberMiuixTopBarBackdrop()
    var edit by rememberSaveable { mutableStateOf<String?>(null) }
    var showEdit by rememberSaveable { mutableStateOf(false) }
    // Do not persist credential text in saved instance state.
    val inputState = remember { TextFieldState() }
    var initialInput by remember { mutableStateOf("") }
    var saving by remember { mutableStateOf(false) }
    var sessionRevision by remember { mutableIntStateOf(0) }
    val sessionStates by produceState<Map<String, Boolean>>(emptyMap(), sessionRevision) {
        value = withContext(Dispatchers.IO) { SessionCredentials.HOSTS.associateWith { container.credentials.get(it).isNotBlank() } }
    }
    fun message(id: Int) { Toast.makeText(context, resources.getString(id), Toast.LENGTH_SHORT).show() }
    fun openEditor(key: String, value: String) {
        initialInput = value
        inputState.setTextAndPlaceCursorAtEnd(value)
        saving = false
        edit = key
        showEdit = true
    }
    fun update(transform: (DownloadOptions) -> DownloadOptions) {
        scope.launch {
            try { repository.update { state ->
                val updated = transform(state.downloadOptions)
                state.copy(downloadOptions = updated, createLivePhotos = updated.livePhotoMode == LivePhotoMode.MERGED)
            } } catch (cancelled: CancellationException) { throw cancelled }
            catch (_: Exception) { message(R.string.download_error_storage) }
        }
    }
    fun export(uri: Uri?, json: Boolean) {
        if (uri == null) return
        scope.launch {
            try {
                withContext(Dispatchers.IO) {
                    context.contentResolver.openOutputStream(uri, "w")?.use { exportRecords(container.taskDatabase.downloadSessionDao(), it, json) }
                        ?: error("Unable to open record export")
                }
                message(R.string.settings_export_success)
            } catch (cancelled: CancellationException) { throw cancelled }
            catch (_: Exception) { message(R.string.download_error_storage) }
        }
    }
    val exportJson = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { export(it, true) }
    val exportCsv = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("text/csv")) { export(it, false) }
    val title = when (section) { 0 -> R.string.settings_media_title; 1 -> R.string.settings_archive_title; else -> R.string.settings_network_title }
    val rows = when (section) {
        0 -> listOf("images", "videos", "cover", "comment_images", "image_format", "video_quality", "live", "live_format")
        1 -> listOf("skip", "author_archive", "note_archive", "note_format", "publish_time", "export_json", "export_csv")
        else -> listOf("timeout", "retries", "proxy", "proxy_media", "web_session", "login") + SessionCredentials.HOSTS.map { "cookie:$it" }
    }
    Scaffold(
        contentWindowInsets = safeWindowInsets().only(WindowInsetsSides.Top),
        topBar = { AdaptiveTopAppBar(stringResource(title), layout.isWideScreen, backdrop = backdrop,
            scrollBehavior = scrollBehavior,
            isContentScrolled = contentUnderTopBar,
            navigationIcon = {
                TopAppBarBackButton(
                    contentDescription = stringResource(R.string.back_content_description),
                    onClick = onBack
                )
            }) }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MiuixTheme.colorScheme.surface)
                .miuixBackdropSource(backdrop)
        ) {
            val listPadding = PaddingValues(
                start = layout.contentStartPadding,
                end = layout.contentEndPadding,
                top = padding.calculateTopPadding()
            )
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .fillMaxSize()
                    .miuixVerticalScrollEffects(scrollBehavior)
                    .consumeWindowInsets(listPadding),
                overscrollEffect = null,
                contentPadding = listPadding
            ) {
                item("snapshot_hint") { SmallTitle(stringResource(R.string.settings_snapshot_hint)) }
                groupedCardItems(rows, key = { "setting_$it" }) { row ->
                    when (row) {
                        "images" -> OptionSwitch(R.string.settings_download_images, checked = options.imageDownload) { update { it.copy(imageDownload = !it.imageDownload) } }
                        "videos" -> OptionSwitch(R.string.settings_download_videos, checked = options.videoDownload) { update { it.copy(videoDownload = !it.videoDownload) } }
                        "cover" -> OptionSwitch(R.string.settings_download_cover, checked = options.videoCoverDownload) { update { it.copy(videoCoverDownload = !it.videoCoverDownload) } }
                        "comment_images" -> OptionSwitch(R.string.settings_download_comment_images,
                            R.string.settings_download_comment_images_desc, options.commentImageDownload) {
                            update { it.copy(commentImageDownload = !it.commentImageDownload) }
                        }
                        "image_format" -> OptionSelector(R.string.settings_image_format, imageLabels, options.imageFormat.ordinal) { index ->
                            update { it.copy(imageFormat = ImageFormat.entries[index]) }
                        }
                        "video_quality" -> OptionSelector(R.string.settings_video_quality, videoLabels, options.videoPreference.ordinal) { index ->
                            update { it.copy(videoPreference = VideoPreference.entries[index]) }
                        }
                        "live" -> OptionSelector(R.string.settings_live_mode, liveLabels, options.livePhotoMode.ordinal) { index ->
                            update { it.copy(livePhotoMode = LivePhotoMode.entries[index]) }
                        }
                        "live_format" -> OptionSelector(R.string.settings_live_format, liveFormatLabels, options.livePhotoFormat.ordinal) { index ->
                            update { it.copy(livePhotoFormat = LivePhotoFormat.entries[index]) }
                        }
                        "skip" -> OptionSwitch(R.string.settings_skip_existing, R.string.settings_skip_hint, options.skipExisting) { update { it.copy(skipExisting = !it.skipExisting) } }
                        "author_archive" -> OptionSwitch(R.string.settings_author_archive, checked = options.authorArchive) { update { it.copy(authorArchive = !it.authorArchive) } }
                        "note_archive" -> OptionSwitch(R.string.settings_note_archive, checked = options.noteArchive) { update { it.copy(noteArchive = !it.noteArchive) } }
                        "note_format" -> OptionSelector(R.string.settings_note_format, noteLabels, options.noteFormat.ordinal) { index ->
                            update { it.copy(noteFormat = NoteFormat.entries[index]) }
                        }
                        "publish_time" -> OptionSwitch(R.string.settings_publish_time, R.string.settings_publish_time_hint, options.writePublishTime) { update { it.copy(writePublishTime = !it.writePublishTime) } }
                        "export_json" -> BasicComponent(title = stringResource(R.string.settings_export_json), summary = stringResource(R.string.settings_export_hint), onClick = { exportJson.launch("xhs-download-records.json") },
                            endActions = { ActionIconButton(remember { MiuixIcons.Symbol.FileDownloads.toImageVector() }, stringResource(R.string.settings_export_json), { exportJson.launch("xhs-download-records.json") }) })
                        "export_csv" -> BasicComponent(title = stringResource(R.string.settings_export_csv), onClick = { exportCsv.launch("xhs-download-records.csv") },
                            endActions = { ActionIconButton(remember { MiuixIcons.Symbol.FileDownloads.toImageVector() }, stringResource(R.string.settings_export_csv), { exportCsv.launch("xhs-download-records.csv") }) })
                        "timeout", "retries" -> ArrowPreference(title = stringResource(if (row == "timeout") R.string.settings_timeout else R.string.settings_retries),
                            summary = (if (row == "timeout") options.timeoutSeconds else options.maxRetries).toString(),
                            onClick = { openEditor(row, (if (row == "timeout") options.timeoutSeconds else options.maxRetries).toString()) })
                        "proxy" -> ArrowPreference(title = stringResource(R.string.settings_proxy), summary = options.proxy.ifBlank { stringResource(R.string.settings_proxy_hint) }, onClick = { openEditor(row, options.proxy) })
                        "proxy_media" -> OptionSwitch(R.string.settings_proxy_media, checked = options.proxyDownload) { update { it.copy(proxyDownload = !it.proxyDownload) } }
                        "web_session" -> OptionSwitch(R.string.settings_web_session, checked = options.useWebSession) { update { it.copy(useWebSession = !it.useWebSession) } }
                        "login" -> BasicComponent(title = stringResource(R.string.settings_open_login), onClick = onOpenBrowser,
                            endActions = { ActionIconButton(remember { MiuixIcons.Symbol.Link.toImageVector() }, stringResource(R.string.settings_open_login), onOpenBrowser) })
                        else -> if (row.startsWith("cookie:")) {
                            val host = row.substringAfter(':')
                            ArrowPreference(title = stringResource(R.string.settings_cookie, host),
                                summary = stringResource(if (sessionStates[host] == true) R.string.settings_session_saved else R.string.settings_session_empty),
                                onClick = { openEditor(row, "") })
                        }
                    }
                }
                if (section == 0) item("media_hint") {
                    Column(Modifier.padding(horizontal = 24.dp).padding(bottom = 12.dp)) {
                        listOf(R.string.settings_format_hint, R.string.settings_video_hint, R.string.settings_live_hint, R.string.settings_live_format_hint).forEach {
                            Text(stringResource(it), modifier = Modifier.padding(bottom = 8.dp), style = MiuixTheme.textStyles.body2, color = MiuixTheme.colorScheme.onSurfaceVariantSummary)
                        }
                    }
                }
                if (section == 1) {
                    item("authors_title") { SmallTitle(stringResource(R.string.settings_author_remarks)) }
                    item("authors_hint") { Text(stringResource(if (authors.isEmpty()) R.string.settings_author_empty else R.string.settings_author_remarks_hint), modifier = Modifier.padding(horizontal = 24.dp).padding(bottom = 12.dp), color = MiuixTheme.colorScheme.onSurfaceVariantSummary) }
                    groupedCardItems(authors, key = { "author_${it.id}" }) { author ->
                        ArrowPreference(title = author.remark.ifBlank { author.nickname }, summary = stringResource(R.string.settings_author_identity, author.nickname, author.id),
                            onClick = { openEditor("author:${author.id}", author.remark) })
                    }
                }
                item("bottom") { Spacer(Modifier.height(24.dp).navigationBarsPadding()) }
            }
        }
    }
    edit?.let { key ->
        val cookie = key.startsWith("cookie:")
        val label = when {
            cookie -> R.string.settings_cookie_hint
            key.startsWith("author:") -> R.string.settings_author_remarks
            key == "timeout" -> R.string.settings_timeout
            key == "retries" -> R.string.settings_retries
            else -> R.string.settings_proxy
        }
        val summary = if (cookie) stringResource(R.string.settings_cookie_hint) else when (key) {
            "timeout" -> stringResource(R.string.settings_integer_range, 5, 180)
            "retries" -> stringResource(R.string.settings_integer_range, 0, 10)
            "proxy" -> stringResource(R.string.settings_proxy_hint)
            else -> null
        }
        val cookieMask = remember {
            OutputTransformation {
                for (i in 0 until length) replace(i, i + 1, "\u2022")
            }
        }
        MiuixDialog(
            title = if (cookie) stringResource(R.string.settings_cookie, key.substringAfter(':')) else stringResource(label),
            summary = summary,
            show = showEdit,
            onDismissRequest = { if (!saving) showEdit = false },
            onDismissFinished = {
                inputState.setTextAndPlaceCursorAtEnd("")
                initialInput = ""
                saving = false
                edit = null
            }
        ) {
            Column(Modifier.heightIn(max = 500.dp)) {
                MiuixDialogTextField(
                    state = inputState,
                    readOnly = !showEdit || saving,
                    lineLimits = TextFieldLineLimits.SingleLine,
                    outputTransformation = if (cookie) cookieMask else null,
                    trailingIcon = {
                        ActionIconButton(
                            imageVector = remember { MiuixIcons.Symbol.Refresh.toImageVector() },
                            contentDescription = stringResource(R.string.common_reset_input),
                            onClick = { inputState.setTextAndPlaceCursorAtEnd(initialInput) },
                            enabled = showEdit && !saving,
                            modifier = Modifier.padding(end = 8.dp)
                        )
                    },
                    modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)
                )
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    MiuixDialogButton(
                        text = stringResource(R.string.cancel),
                        onClick = { showEdit = false },
                        modifier = Modifier.weight(1f),
                        enabled = showEdit && !saving
                    )
                    MiuixDialogButton(
                        text = stringResource(R.string.apply),
                        onClick = {
                            if (!showEdit || saving) return@MiuixDialogButton
                            val value = inputState.text.toString().trim()
                            val valid = when (key) {
                                "timeout" -> value.toIntOrNull() in 5..180
                                "retries" -> value.toIntOrNull() in 0..10
                                "proxy" -> value.isEmpty() || runCatching { java.net.URI(value).let { it.scheme in setOf("http", "socks5") && it.host != null && it.port in 1..65535 && it.userInfo == null && it.path.isNullOrEmpty() } }.getOrDefault(false)
                                else -> !value.contains('\n') && !value.contains('\r')
                            }
                            if (!valid) message(R.string.settings_invalid_value) else {
                                saving = true
                                scope.launch {
                                    try {
                                        when {
                                            cookie -> withContext(Dispatchers.IO) { container.credentials.set(key.substringAfter(':'), value) }
                                            key.startsWith("author:") -> withContext(Dispatchers.IO) {
                                                val dao = container.taskDatabase.downloadSessionDao()
                                                dao.author(key.substringAfter(':'))?.let { dao.saveAuthor(it.copy(remark = value)) }
                                            }
                                            else -> repository.update { state -> state.copy(downloadOptions = when (key) {
                                                "timeout" -> state.downloadOptions.copy(timeoutSeconds = value.toInt())
                                                "retries" -> state.downloadOptions.copy(maxRetries = value.toInt())
                                                else -> state.downloadOptions.copy(proxy = value)
                                            }) }
                                        }
                                        sessionRevision++; message(R.string.settings_saved)
                                        showEdit = false
                                    } catch (cancelled: CancellationException) { throw cancelled }
                                    catch (_: Exception) {
                                        saving = false
                                        message(R.string.download_error_storage)
                                    }
                                }
                            }
                        },
                        modifier = Modifier.weight(1f),
                        enabled = showEdit && !saving,
                        primary = true
                    )
                }
            }
        }
    }
}

@Composable
private fun OptionSelector(title: Int, labels: List<Int>, selectedIndex: Int, onSelect: (Int) -> Unit) {
    MiuixSpinnerPreference(
        title = stringResource(title),
        items = labels.map { DropdownItem(text = stringResource(it)) },
        selectedIndex = selectedIndex,
        onSelectedIndexChange = onSelect,
    )
}

@Composable
private fun OptionSwitch(title: Int, summary: Int? = null, checked: Boolean, onToggle: () -> Unit) {
    SwitchPreference(
        title = stringResource(title),
        summary = summary?.let { stringResource(it) },
        checked = checked,
        onCheckedChange = { onToggle() },
    )
}

private val imageLabels = listOf(R.string.settings_image_auto, R.string.settings_format_jpeg, R.string.settings_format_png, R.string.settings_format_webp, R.string.settings_format_heic, R.string.settings_format_avif)
private val videoLabels = listOf(R.string.settings_quality_resolution, R.string.settings_quality_bitrate, R.string.settings_quality_size, R.string.settings_quality_compatibility)
private val liveLabels = listOf(R.string.settings_live_merged, R.string.settings_live_separate, R.string.settings_live_still)
private val liveFormatLabels = listOf(R.string.settings_live_auto, R.string.settings_live_standard, R.string.settings_live_xiaomi,
    R.string.settings_live_oplus, R.string.settings_live_samsung, R.string.settings_live_vivo, R.string.settings_live_vivo_legacy, R.string.settings_live_huawei)
private val noteLabels = listOf(R.string.settings_format_none, R.string.settings_format_txt, R.string.settings_format_md, R.string.settings_format_both)
