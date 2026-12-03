package com.neoruaa.xhsdn

import android.annotation.SuppressLint
import android.app.Activity
import android.content.Intent
import android.content.res.Configuration
import android.graphics.Bitmap
import android.os.Build
import android.os.Bundle
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import android.webkit.CookieManager
import androidx.compose.runtime.LaunchedEffect
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import com.neoruaa.xhsdn.data.account.XhsWebSession
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.union
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import com.neoruaa.xhsdn.ui.MiuixComponentHost
import com.neoruaa.xhsdn.ui.LocalMiuixComponentScope
import com.neoruaa.xhsdn.ui.AdaptiveTopAppBar
import com.neoruaa.xhsdn.ui.TopAppBarBackButton
import com.neoruaa.xhsdn.ui.miuixBackdropSource
import com.neoruaa.xhsdn.ui.rememberMiuixTopBarBackdrop
import com.neoruaa.xhsdn.ui.rememberWindowLayoutInfo
import com.neoruaa.xhsdn.ui.navigation.AppRoute
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsControllerCompat
import top.yukonga.miuix.kmp.basic.Button
import top.yukonga.miuix.kmp.basic.ButtonDefaults
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.LinearProgressIndicator
import top.yukonga.miuix.kmp.basic.Scaffold
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.basic.TextField
import top.yukonga.miuix.kmp.basic.rememberTopAppBarState
import top.yukonga.miuix.kmp.theme.ColorSchemeMode
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.theme.ThemeController
import androidx.compose.ui.res.stringResource
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.draw.clip

class WebViewActivity : ComponentActivity() {
    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.auto(lightScrim = android.graphics.Color.TRANSPARENT, darkScrim = android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.auto(lightScrim = android.graphics.Color.TRANSPARENT, darkScrim = android.graphics.Color.TRANSPARENT)
        )
        WindowCompat.setDecorFitsSystemWindows(window, false)
        window.statusBarColor = android.graphics.Color.TRANSPARENT
        window.navigationBarColor = android.graphics.Color.TRANSPARENT
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            window.navigationBarDividerColor = android.graphics.Color.TRANSPARENT
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            window.isNavigationBarContrastEnforced = false
        }
        val isNightMode = (resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES
        WindowInsetsControllerCompat(window, window.decorView).isAppearanceLightNavigationBars = !isNightMode

        val initialUrl = intent?.getStringExtra("url")
        val taskId = intent?.getLongExtra("task_id", -1L) ?: -1L

        setContent {
            val controller = remember { ThemeController(ColorSchemeMode.System) }
            val localInitialUrl = initialUrl // Capture the variable in the composition scope
            val activity = this@WebViewActivity
            MiuixTheme(controller = controller) {
                MiuixComponentHost {
                    WebViewScreen(
                        initialUrl = localInitialUrl,
                        onBack = { finish() },
                        onResult = { urls, content, taskId ->
                            val resultIntent = Intent().apply {
                                putStringArrayListExtra("image_urls", ArrayList(urls))
                                putExtra("note_json", content)
                                putExtra("url", localInitialUrl ?: "")
                                taskId?.let { id -> putExtra("task_id", id) }
                            }
                            activity.setResult(RESULT_OK, resultIntent)
                            activity.finish()
                        }
                    )
                }
            }
        }
    }
}

@Composable
internal fun WebViewRoute(
    route: AppRoute.WebView,
    onBack: () -> Unit,
    onResult: (List<String>, String, Long?, String) -> Unit
) {
    WebViewScreen(
        initialUrl = route.url,
        onBack = onBack,
        onResult = { urls, content, taskId ->
            onResult(urls, content, route.taskId, urls.firstOrNull() ?: route.url.orEmpty())
        }
    )
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
private fun WebViewScreen(
    initialUrl: String?,
    onBack: () -> Unit,
    onResult: (List<String>, String, Long?) -> Unit
) {
    val context = LocalContext.current
    val container = remember(context) { (context.applicationContext as XHSApplication).appContainer }
    val lifecycleOwner = LocalLifecycleOwner.current
    val accountScript = remember(context) { context.assets.open("xhs_account.js").bufferedReader().use { it.readText() } }
    var urlText by remember { mutableStateOf(TextFieldValue(initialUrl ?: "")) }
    var loading by remember { mutableStateOf(false) }
    var progress by remember { mutableStateOf(0) }

    val topBarState = rememberTopAppBarState()
    val scrollBehavior = top.yukonga.miuix.kmp.basic.MiuixScrollBehavior(state = topBarState)
    val windowLayoutInfo = rememberWindowLayoutInfo()
    val topBarBackdrop = rememberMiuixTopBarBackdrop()

    val webView = remember {
        WebView(context).apply {
            settings.javaScriptEnabled = true
            settings.domStorageEnabled = true
            settings.cacheMode = WebSettings.LOAD_DEFAULT
            settings.userAgentString = XhsWebSession.desktopUserAgent(WebSettings.getDefaultUserAgent(context))
            CookieManager.getInstance().setAcceptCookie(true)
            settings.setSupportZoom(true)
            settings.builtInZoomControls = true
            settings.displayZoomControls = false
            settings.useWideViewPort = true
            settings.loadWithOverviewMode = true
            // 允许混合内容（HTTP和HTTPS）
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
                settings.mixedContentMode = WebSettings.MIXED_CONTENT_COMPATIBILITY_MODE
            }
            // 允许明文内容
            settings.allowUniversalAccessFromFileURLs = false
            settings.allowFileAccessFromFileURLs = false
            settings.allowFileAccess = false
            settings.allowContentAccess = false
            setInitialScale(0)
        }
    }
    
    // Set to store sniffed video URLs
    val sniffedVideoUrls = remember { mutableSetOf<String>() }

    DisposableEffect(webView) {
        onDispose {
            CookieManager.getInstance().flush()
            webView.stopLoading()
            webView.destroy()
        }
    }

    fun refreshAccount() {
        val page = webView.url
        if (!XhsWebSession.isTrusted(page)) return
        webView.evaluateJavascript(accountScript) { encoded ->
            if (webView.url != page || !XhsWebSession.isTrusted(webView.url)) return@evaluateJavascript
            val result = runCatching {
                org.json.JSONObject(org.json.JSONTokener(encoded).nextValue() as String)
            }.getOrNull() ?: return@evaluateJavascript
            container.scope.launch {
                try { container.webAccount.update(result) }
                catch (cancelled: kotlinx.coroutines.CancellationException) { throw cancelled }
                catch (_: Exception) { android.util.Log.w("WebAccount", "Could not persist account display state") }
            }
        }
    }

    LaunchedEffect(webView, lifecycleOwner) {
        lifecycleOwner.lifecycle.repeatOnLifecycle(Lifecycle.State.RESUMED) {
            try {
                while (true) { refreshAccount(); delay(1_500) }
            } finally {
                CookieManager.getInstance().flush()
            }
        }
    }

    Scaffold(
        modifier = Modifier.miuixBackdropSource(LocalMiuixComponentScope.current.pageBackdrop),
        contentWindowInsets = WindowInsets.statusBars.union(WindowInsets.displayCutout),
        topBar = {
            AdaptiveTopAppBar(
                title = stringResource(R.string.webview_title),
                isWideScreen = windowLayoutInfo.isWideScreen,
                backdrop = topBarBackdrop,
                navigationIcon = {
                    TopAppBarBackButton(
                        contentDescription = stringResource(R.string.back_content_description),
                        onClick = onBack
                    )
                },
                scrollBehavior = scrollBehavior
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .miuixBackdropSource(topBarBackdrop)
                .nestedScroll(scrollBehavior.nestedScrollConnection)
                .background(MiuixTheme.colorScheme.surface)
                .padding(top = padding.calculateTopPadding())
                .navigationBarsPadding(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        start = windowLayoutInfo.contentStartPadding + 12.dp,
                        top = 12.dp,
                        end = windowLayoutInfo.contentEndPadding + 12.dp
                    ),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                TextField(
                    value = urlText,
                    onValueChange = { urlText = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = stringResource(R.string.webview_enter_url),
                    singleLine = true,
                    keyboardOptions = androidx.compose.foundation.text.KeyboardOptions.Default.copy(imeAction = ImeAction.Go),
                    keyboardActions = androidx.compose.foundation.text.KeyboardActions(onGo = { loadUrl(webView, urlText.text) })
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = { loadUrl(webView, urlText.text) },
                        modifier = Modifier.weight(1f),
                        enabled = urlText.text.isNotBlank(),
                    ) {
                        Text(
                            text = stringResource(R.string.webview_go)
                        )
                    }
                    Button(
                        onClick = {
                            extractImages(context, webView, sniffedVideoUrls, onResult)
                        },
                        modifier = Modifier.weight(1f),
                        enabled = !loading,
                        colors = ButtonDefaults.buttonColorsPrimary()
                    ) {
                        Text(
                            text = stringResource(R.string.webview_crawl),
                            color = MiuixTheme.colorScheme.onPrimary
                        )
                    }
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(
                        start = windowLayoutInfo.contentStartPadding + 12.dp,
                        end = windowLayoutInfo.contentEndPadding + 12.dp,
                        bottom = 12.dp
                    )
                    // WebView's Vulkan draw functor crashes inside the squircle shader-mask
                    // offscreen layer on some Android 16 devices; use a plain canvas clip.
                    .clip(RoundedCornerShape(18.dp))
                    .background(MiuixTheme.colorScheme.background)
            ) {


                if (loading) {
                    LinearProgressIndicator(
                        progress = progress / 100f,
                        modifier = Modifier
                            .fillMaxWidth()
                            .align(Alignment.TopCenter)
                    )
                } else {
                    androidx.compose.ui.viewinterop.AndroidView(
                        factory = { webView.apply { layoutParams = android.view.ViewGroup.LayoutParams(android.view.ViewGroup.LayoutParams.MATCH_PARENT, android.view.ViewGroup.LayoutParams.MATCH_PARENT) } },
                        modifier = Modifier.fillMaxSize(),

                        update = { }
                    )
                }
            }
        }
    }

    DisposableEffect(Unit) {
        webView.webViewClient = object : WebViewClient() {
            override fun onPageStarted(view: WebView?, url: String?, favicon: Bitmap?) {
                loading = true
                url?.let { urlText = TextFieldValue(it) }
                // Clear sniffed URLs on new page load
                sniffedVideoUrls.clear()
            }

            override fun onPageFinished(view: WebView?, url: String?) {
                loading = false
                CookieManager.getInstance().flush()
                refreshAccount()
            }

            override fun shouldOverrideUrlLoading(
                view: WebView?,
                request: WebResourceRequest?
            ): Boolean {
                // Let WebView retain redirects, POST bodies and navigation history.
                return request?.url?.scheme !in setOf("http", "https")
            }

            override fun onLoadResource(view: WebView?, url: String?) {
                super.onLoadResource(view, url)
                url?.let {
                    // Sniff XHS video URLs
                    if ((it.contains("sns-video") && it.contains("xhscdn.com")) || 
                        it.endsWith(".mp4") || 
                        it.contains("masterUrl")) {
                        
                        // Avoid duplicates
                        if (!sniffedVideoUrls.contains(it)) {
                            sniffedVideoUrls.add(it)
                            android.util.Log.d("WebViewActivity", "Sniffed video URL: $it")
                        }
                    }
                }
            }
        }

        webView.webChromeClient = object : WebChromeClient() {
            override fun onProgressChanged(view: WebView?, newProgress: Int) {
                progress = newProgress
            }
        }
        
        if (!initialUrl.isNullOrBlank()) {
            loadUrl(webView, initialUrl)
        } else {
            webView.loadUrl("about:blank")
        }
        onDispose { }
    }
}

private fun loadUrl(webView: WebView, raw: String) {
    var url = raw.trim()
    if (url.isEmpty()) return
    if (!url.startsWith("http://") && !url.startsWith("https://")) {
        url = "https://$url"
    }
    webView.loadUrl(url)
}

private fun applyDefaultZoom(webView: WebView) {
    val targetScale = 0.8f
    webView.post {
        runCatching { webView.setInitialScale((targetScale * 100).toInt()) }
        // 通过放大 viewport 宽度来实现 50% 视觉缩放，同时保持内容铺满
        val js = """
            (function() {
                try {
                    var scale = $targetScale;
                    var width = Math.floor(window.innerWidth / scale);
                    var meta = document.querySelector('meta[name="viewport"]');
                    var content = 'width=' + width + ', initial-scale=1.0, maximum-scale=1.0, minimum-scale=1.0, user-scalable=no';
                    if (meta) {
                        meta.setAttribute('content', content);
                    } else {
                        meta = document.createElement('meta');
                        meta.name = 'viewport';
                        meta.content = content;
                        document.head.appendChild(meta);
                    }
                    // 清理之前的 transform/zoom 以防冲突
                    var reset = function(el) {
                        el.style.transform = '';
                        el.style.transformOrigin = '';
                        el.style.width = '';
                        el.style.height = '';
                        el.style.zoom = '';
                        el.style.margin = '';
                        el.style.padding = '';
                    };
                    reset(document.documentElement);
                    reset(document.body);
                } catch (e) {}
            })();
        """.trimIndent()
        webView.evaluateJavascript(js, null)
    }
}

private fun extractImages(
    context: android.content.Context,
    webView: WebView,
    sniffedUrls: Set<String>,
    onResult: (List<String>, String, Long?) -> Unit
) {
    val pageUrl = webView.url.orEmpty()
    if (!com.neoruaa.xhsdn.data.xhs.XhsUrlParser.isSupportedUrl(pageUrl)) {
        Toast.makeText(context, context.getString(R.string.download_error_invalid), Toast.LENGTH_SHORT).show()
        return
    }
    val script = readAssetFile(context, "xhs_extractor.js") ?: return
    webView.evaluateJavascript(script) { encoded ->
        try {
            val decoded = org.json.JSONTokener(encoded).nextValue() as? String ?: error("Missing result")
            val result = org.json.JSONObject(decoded)
            requireNotNull(result.optJSONObject("note")) { "Missing note state" }
            val url = result.optString("url", pageUrl)
            com.neoruaa.xhsdn.data.xhs.XhsNoteParser().parseDetail(result, url, com.neoruaa.xhsdn.data.xhs.XhsUrlParser.extractPostId(pageUrl))
            onResult(listOf(url), result.toString(), null)
        } catch (_: Exception) {
            Toast.makeText(context, context.getString(R.string.download_error_web), Toast.LENGTH_LONG).show()
        }
    }
}

private fun readAssetFile(context: android.content.Context, fileName: String): String? {
    return try {
        context.assets.open(fileName).bufferedReader().use { it.readText() }
    } catch (_: Exception) {
        null
    }
}
