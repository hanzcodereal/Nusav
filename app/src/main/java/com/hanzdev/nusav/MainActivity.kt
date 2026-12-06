package com.hanzdev.nusav

import android.annotation.SuppressLint
import android.content.ClipData
import android.content.ClipboardManager
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.os.Message
import android.provider.MediaStore
import android.view.ViewGroup
import android.webkit.CookieManager
import android.webkit.JavascriptInterface
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Cookie
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.DataObject
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.DesktopWindows
import androidx.compose.material.icons.rounded.Error
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarOutline
import androidx.compose.ui.draw.clip
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout
import com.hanzdev.nusav.BuildConfig
import com.hanzdev.nusav.ui.AboutDialog
import com.hanzdev.nusav.ui.theme.NusavTheme
import com.hanzdev.nusav.update.UpdateChecker
import com.hanzdev.nusav.update.UpdateResult
import org.json.JSONTokener
import java.io.OutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : ComponentActivity() {

    companion object {
        const val HOME_URL = "https://google.com"
        const val DESKTOP_UA =
            "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/125.0.0.0 Safari/537.36"
        const val DEFAULT_UA =
            "Mozilla/5.0 (Linux; Android 14; K) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/125.0.0.0 Mobile Safari/537.36"
        const val IPHONE_UA =
            "Mozilla/5.0 (iPhone; CPU iPhone OS 17_5 like Mac OS X) AppleWebKit/605.1.15 (KHTML, like Gecko) Version/17.4 Mobile/15E148 Safari/604.1"
        const val GOOGLEBOT_UA =
            "Mozilla/5.0 (compatible; Googlebot/2.1; +http://www.google.com/bot.html)"
    }

    private lateinit var bookmarkStore: BookmarkStore
    private lateinit var historyStore: HistoryStore
    private val tabManager = TabManager()

    private var mainWebView: WebView? = null
    private var swipeRefreshLayout: SwipeRefreshLayout? = null

    private var currentUrl by mutableStateOf(HOME_URL)
    private var urlInput by mutableStateOf(HOME_URL)
    private var isUrlFocused by mutableStateOf(false)
    private var isLoading by mutableStateOf(false)
    private var loadProgress by mutableIntStateOf(0)
    private var canGoBack by mutableStateOf(false)
    private var canGoForward by mutableStateOf(false)
    private var isDesktopMode by mutableStateOf(false)
    private var customUserAgent by mutableStateOf<String?>(null)
    private var showAboutDialog by mutableStateOf(false)
    private var updateResult by mutableStateOf<UpdateResult>(UpdateResult.Idle)
    private var isDevToolsOpen by mutableStateOf(false)
    private var currentTabId by mutableStateOf("tab_0")
    private var tabCount by mutableIntStateOf(1)
    private var isBookmarked by mutableStateOf(false)

    private var oauthState by mutableStateOf(OAuthState.NONE)
    private var oauthDetail by mutableStateOf("")
    private var popupWebView by mutableStateOf<WebView?>(null)

    private var showToolsSheet by mutableStateOf(false)
    private var showScraperSheet by mutableStateOf(false)
    private var showTabsSheet by mutableStateOf(false)
    private var showBookmarksSheet by mutableStateOf(false)
    private var showHistorySheet by mutableStateOf(false)
    private var showUserAgentDialog by mutableStateOf(false)
    private var showCustomUaDialog by mutableStateOf(false)
    private var showSelectorDialog by mutableStateOf(false)
    private var showFindBar by mutableStateOf(false)
    private var findQuery by mutableStateOf("")
    private var resultDialogTitle by mutableStateOf<String?>(null)
    private var resultDialogData by mutableStateOf("")
    private var fallbackDialogData by mutableStateOf<FallbackDialogState?>(null)

    data class FallbackDialogState(
        val title: String,
        val message: String,
        val fallbackUrl: String?,
        val rawLink: String
    )

    inner class AndroidBridge {
        @JavascriptInterface
        fun onDevToolsStateChanged(isOpen: Boolean) {
            runOnUiThread {
                isDevToolsOpen = isOpen
            }
        }

        @JavascriptInterface
        fun onOAuthDetected(status: String, detail: String) {
            runOnUiThread {
                oauthState = when (status.uppercase(Locale.US)) {
                    "IN_PROGRESS" -> OAuthState.IN_PROGRESS
                    "AUTHORIZED" -> OAuthState.AUTHORIZED
                    "ERROR" -> OAuthState.ERROR
                    else -> OAuthState.NONE
                }
                oauthDetail = detail
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        bookmarkStore = BookmarkStore(this)
        historyStore = HistoryStore(this)

        setContent {
            NusavTheme {
                BrowserApp()
            }
        }
    }

    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    private fun BrowserApp() {
        val focusManager = LocalFocusManager.current

        BackHandler(enabled = popupWebView != null || canGoBack || showFindBar) {
            when {
                popupWebView != null -> closePopupWebView()
                showFindBar -> {
                    showFindBar = false
                    mainWebView?.clearMatches()
                }
                mainWebView?.canGoBack() == true -> mainWebView?.goBack()
            }
        }

        Scaffold(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .imePadding(),
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            topBar = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.surface)
                        .statusBarsPadding()
                ) {
                    TopBrowserBar(
                        onNavigate = { raw ->
                            focusManager.clearFocus()
                            loadUrlFromInput(raw)
                        }
                    )

                    if (isLoading) {
                        LinearProgressIndicator(
                            progress = { (loadProgress.coerceIn(0, 100)) / 100f },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(3.dp),
                            color = MaterialTheme.colorScheme.primary
                        )
                    }

                    AnimatedVisibility(visible = oauthState != OAuthState.NONE) {
                        OAuthStatusBanner()
                    }

                    AnimatedVisibility(visible = showFindBar) {
                        FindInPageBar()
                    }
                }
            },
            bottomBar = {
                BottomActionDock()
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                WebViewContainer()
            }
        }

        popupWebView?.let { popup ->
            Dialog(
                onDismissRequest = { closePopupWebView() },
                properties = DialogProperties(usePlatformDefaultWidth = false)
            ) {
                Surface(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(12.dp),
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface
                ) {
                    Column(modifier = Modifier.fillMaxSize()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Rounded.AccountCircle,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Google OAuth / Popup",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                            IconButton(onClick = { closePopupWebView() }) {
                                Icon(Icons.Rounded.Close, contentDescription = "Close Popup")
                            }
                        }
                        HorizontalDivider()
                        AndroidView(
                            factory = { popup },
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f)
                        )
                    }
                }
            }
        }

        if (showToolsSheet) {
            ModalBottomSheet(onDismissRequest = { showToolsSheet = false }) {
                ToolsSheetContent()
            }
        }

        if (showScraperSheet) {
            ModalBottomSheet(onDismissRequest = { showScraperSheet = false }) {
                ScraperSheetContent()
            }
        }

        if (showTabsSheet) {
            ModalBottomSheet(onDismissRequest = { showTabsSheet = false }) {
                TabsSheetContent()
            }
        }

        if (showBookmarksSheet) {
            ModalBottomSheet(onDismissRequest = { showBookmarksSheet = false }) {
                BookmarksSheetContent()
            }
        }

        if (showHistorySheet) {
            ModalBottomSheet(onDismissRequest = { showHistorySheet = false }) {
                HistorySheetContent()
            }
        }

        if (showUserAgentDialog) {
            UserAgentPickerDialog()
        }

        if (showCustomUaDialog) {
            CustomUaDialog()
        }

        if (showSelectorDialog) {
            CssSelectorDialog()
        }

        if (showAboutDialog) {
            AboutDialog(
                updateResult = updateResult,
                onCheckUpdate = { checkForUpdates() },
                onOpenLink = { openExternal(it) },
                onDismiss = { showAboutDialog = false }
            )
        }

        resultDialogTitle?.let { title ->
            ResultViewerDialog(title = title, data = resultDialogData) {
                resultDialogTitle = null
            }
        }

        fallbackDialogData?.let { fb ->
            AlertDialog(
                onDismissRequest = { fallbackDialogData = null },
                title = { Text(fb.title) },
                text = { Text(fb.message) },
                confirmButton = {
                    if (fb.fallbackUrl != null) {
                        TextButton(onClick = {
                            mainWebView?.loadUrl(fb.fallbackUrl)
                            fallbackDialogData = null
                        }) { Text("Open Fallback") }
                    }
                },
                dismissButton = {
                    Row {
                        TextButton(onClick = {
                            copyToClipboard("Link", fb.rawLink)
                            fallbackDialogData = null
                        }) { Text("Copy") }
                        TextButton(onClick = {
                            shareText(fb.rawLink)
                            fallbackDialogData = null
                        }) { Text("Share") }
                    }
                }
            )
        }
    }

    private fun checkForUpdates() {
        updateResult = UpdateResult.Checking
        Thread {
            val result = try {
                UpdateChecker.check(BuildConfig.VERSION_NAME)
            } catch (e: Exception) {
                UpdateResult.Failed(e.message ?: "Periksa koneksi internet")
            }
            runOnUiThread { updateResult = result }
        }.start()
    }

    private fun openExternal(url: String) {
        try {
            startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
        } catch (e: Exception) {
            Toast.makeText(this, "Tidak ada aplikasi untuk membuka tautan", Toast.LENGTH_SHORT).show()
        }
    }

    @Composable
    private fun TopBrowserBar(onNavigate: (String) -> Unit) {
        Surface(
            color = MaterialTheme.colorScheme.surface
        ) {
            Column {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .height(40.dp),
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
                        border = BorderStroke(
                            1.dp,
                            if (isUrlFocused) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
                        )
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(start = 10.dp, end = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = if (currentUrl.startsWith("https://")) Icons.Rounded.Lock else Icons.Rounded.Public,
                                contentDescription = null,
                                modifier = Modifier.size(14.dp),
                                tint = if (currentUrl.startsWith("https://")) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            BasicTextField(
                                value = urlInput,
                                onValueChange = { urlInput = it },
                                singleLine = true,
                                textStyle = TextStyle(
                                    color = MaterialTheme.colorScheme.onSurface,
                                    fontSize = 13.sp,
                                    fontFamily = FontFamily.Monospace
                                ),
                                cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                                keyboardOptions = KeyboardOptions(
                                    keyboardType = KeyboardType.Uri,
                                    imeAction = ImeAction.Go
                                ),
                                keyboardActions = KeyboardActions(
                                    onGo = { onNavigate(urlInput) }
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .onFocusChanged { isUrlFocused = it.isFocused },
                                decorationBox = { innerTextField ->
                                    if (urlInput.isEmpty()) {
                                        Text(
                                            text = "Search or enter URL",
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            fontSize = 13.sp,
                                            maxLines = 1
                                        )
                                    }
                                    innerTextField()
                                }
                            )
                            if (isUrlFocused && urlInput.isNotEmpty()) {
                                IconButton(
                                    onClick = { urlInput = "" },
                                    modifier = Modifier.size(30.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Close,
                                        contentDescription = "Clear",
                                        modifier = Modifier.size(15.dp),
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            } else {
                                IconButton(
                                    onClick = {
                                        if (isLoading) mainWebView?.stopLoading() else mainWebView?.reload()
                                    },
                                    modifier = Modifier.size(30.dp)
                                ) {
                                    Icon(
                                        imageVector = if (isLoading) Icons.Rounded.Close else Icons.Rounded.Refresh,
                                        contentDescription = if (isLoading) "Stop" else "Reload",
                                        modifier = Modifier.size(16.dp),
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.width(4.dp))

                    IconButton(
                        onClick = { toggleBookmark() },
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(
                            imageVector = if (isBookmarked) Icons.Rounded.Star else Icons.Rounded.StarOutline,
                            contentDescription = "Bookmark",
                            tint = if (isBookmarked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    IconButton(
                        onClick = { showToolsSheet = true },
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.MoreVert,
                            contentDescription = "Menu",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))
            }
        }
    }

    @Composable
    private fun BottomActionDock() {
        Surface(
            color = MaterialTheme.colorScheme.surface
        ) {
            Column(modifier = Modifier.navigationBarsPadding()) {
                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    IconButton(
                        onClick = { if (mainWebView?.canGoBack() == true) mainWebView?.goBack() },
                        enabled = canGoBack,
                        modifier = Modifier.size(38.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Back",
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    IconButton(
                        onClick = { if (mainWebView?.canGoForward() == true) mainWebView?.goForward() },
                        enabled = canGoForward,
                        modifier = Modifier.size(38.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = "Forward",
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    Surface(
                        onClick = { toggleNativeDevTools() },
                        shape = RoundedCornerShape(10.dp),
                        color = if (isDevToolsOpen) MaterialTheme.colorScheme.primaryContainer
                        else MaterialTheme.colorScheme.surfaceVariant,
                        border = BorderStroke(
                            1.dp,
                            if (isDevToolsOpen) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
                        )
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (isDevToolsOpen) {
                                Box(
                                    modifier = Modifier
                                        .size(6.dp)
                                        .clip(CircleShape)
                                        .background(MaterialTheme.colorScheme.primary)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                            }
                            Icon(
                                imageVector = Icons.Rounded.Code,
                                contentDescription = "DevTools",
                                modifier = Modifier.size(17.dp),
                                tint = if (isDevToolsOpen) MaterialTheme.colorScheme.onPrimaryContainer
                                else MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (isDevToolsOpen) "DevTools ON" else "DevTools",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Medium,
                                color = if (isDevToolsOpen) MaterialTheme.colorScheme.onPrimaryContainer
                                else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }

                    IconButton(
                        onClick = { showScraperSheet = true },
                        modifier = Modifier.size(38.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.DataObject,
                            contentDescription = "Scraper",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    Surface(
                        onClick = { showTabsSheet = true },
                        shape = RoundedCornerShape(6.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        modifier = Modifier.size(26.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = tabCount.toString(),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
        }
    }

    @Composable
    private fun OAuthStatusBanner() {
        val (label, icon, containerColor) = when (oauthState) {
            OAuthState.IN_PROGRESS -> Triple(
                "Google OAuth: Signing in...",
                Icons.Rounded.AccountCircle,
                MaterialTheme.colorScheme.primaryContainer
            )
            OAuthState.AUTHORIZED -> Triple(
                "Google OAuth: Authenticated",
                Icons.Rounded.CheckCircle,
                MaterialTheme.colorScheme.tertiary.copy(alpha = 0.2f)
            )
            OAuthState.ERROR -> Triple(
                "Google OAuth: Error ${oauthDetail.take(30)}",
                Icons.Rounded.Error,
                MaterialTheme.colorScheme.error.copy(alpha = 0.2f)
            )
            OAuthState.NONE -> Triple("", Icons.Rounded.AccountCircle, MaterialTheme.colorScheme.surface)
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(containerColor)
                .padding(horizontal = 12.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                Icon(icon, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            TextButton(
                onClick = { oauthState = OAuthState.NONE },
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp),
                modifier = Modifier.height(24.dp)
            ) {
                Text("Dismiss", fontSize = 11.sp)
            }
        }
    }

    @Composable
    private fun FindInPageBar() {
        Surface(
            color = MaterialTheme.colorScheme.surfaceVariant,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = findQuery,
                    onValueChange = {
                        findQuery = it
                        if (it.isNotEmpty()) mainWebView?.findAllAsync(it)
                        else mainWebView?.clearMatches()
                    },
                    placeholder = { Text("Cari di halaman...", fontSize = 13.sp) },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                IconButton(onClick = { mainWebView?.findNext(false) }) {
                    Icon(Icons.Rounded.KeyboardArrowUp, contentDescription = "Prev")
                }
                IconButton(onClick = { mainWebView?.findNext(true) }) {
                    Icon(Icons.Rounded.KeyboardArrowDown, contentDescription = "Next")
                }
                IconButton(onClick = {
                    showFindBar = false
                    findQuery = ""
                    mainWebView?.clearMatches()
                }) {
                    Icon(Icons.Rounded.Close, contentDescription = "Close")
                }
            }
        }
    }

    @SuppressLint("SetJavaScriptEnabled", "JavascriptInterface")
    @Composable
    private fun WebViewContainer() {
        AndroidView(
            modifier = Modifier.fillMaxSize(),
            factory = { ctx ->
                val srl = SwipeRefreshLayout(ctx).apply {
                    layoutParams = ViewGroup.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT
                    )
                }
                val wv = WebView(ctx).apply {
                    layoutParams = ViewGroup.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT
                    )
                    configureWebView(this, isMain = true)
                    loadUrl(HOME_URL)
                }
                srl.addView(wv)
                srl.setOnChildScrollUpCallback { _, _ ->
                    isDevToolsOpen || wv.scrollY > 0
                }
                srl.setOnRefreshListener {
                    wv.reload()
                }
                mainWebView = wv
                swipeRefreshLayout = srl
                srl
            }
        )
    }

    @SuppressLint("SetJavaScriptEnabled", "JavascriptInterface")
    private fun configureWebView(wv: WebView, isMain: Boolean) {
        val settings = wv.settings
        settings.javaScriptEnabled = true
        settings.domStorageEnabled = true
        settings.databaseEnabled = true
        settings.loadWithOverviewMode = true
        settings.useWideViewPort = true
        settings.builtInZoomControls = true
        settings.displayZoomControls = false
        settings.allowFileAccess = true
        settings.allowContentAccess = true
        settings.mixedContentMode = WebSettings.MIXED_CONTENT_ALWAYS_ALLOW
        settings.userAgentString = if (isDesktopMode) DESKTOP_UA else (customUserAgent ?: DEFAULT_UA)
        settings.cacheMode = WebSettings.LOAD_DEFAULT
        settings.setSupportMultipleWindows(true)
        settings.javaScriptCanOpenWindowsAutomatically = true

        CookieManager.getInstance().setAcceptCookie(true)
        CookieManager.getInstance().setAcceptThirdPartyCookies(wv, true)
        WebView.setWebContentsDebuggingEnabled(true)

        if (isMain) {
            wv.addJavascriptInterface(AndroidBridge(), "AndroidBridge")
        }

        wv.webViewClient = object : WebViewClient() {
            override fun onPageStarted(view: WebView?, url: String?, favicon: Bitmap?) {
                super.onPageStarted(view, url, favicon)
                isLoading = true
                if (isMain && url != null) {
                    currentUrl = url
                    if (!isUrlFocused) urlInput = url
                    isBookmarked = bookmarkStore.isBookmarked(url)
                    tabManager.updateTab(currentTabId, url)
                    historyStore.addEntry(url, view?.title ?: "")
                    isDevToolsOpen = false
                    updateOAuthStateFromUrlAndCookies(url)
                }
                canGoBack = view?.canGoBack() ?: false
                canGoForward = view?.canGoForward() ?: false
            }

            override fun onPageFinished(view: WebView?, url: String?) {
                super.onPageFinished(view, url)
                isLoading = false
                swipeRefreshLayout?.isRefreshing = false
                CookieManager.getInstance().flush()
                if (isMain && url != null) {
                    currentUrl = url
                    if (!isUrlFocused) urlInput = url
                    canGoBack = view?.canGoBack() ?: false
                    canGoForward = view?.canGoForward() ?: false
                    injectScraperBridge()
                    updateOAuthStateFromUrlAndCookies(url)
                }
            }

            override fun shouldOverrideUrlLoading(view: WebView?, request: WebResourceRequest?): Boolean {
                return handleUrlLoading(view, request?.url?.toString())
            }
        }

        wv.webChromeClient = object : WebChromeClient() {
            override fun onProgressChanged(view: WebView?, newProgress: Int) {
                if (isMain) loadProgress = newProgress
            }

            override fun onReceivedTitle(view: WebView?, title: String?) {
                super.onReceivedTitle(view, title)
                if (isMain && title != null) {
                    tabManager.updateTabTitle(currentTabId, title)
                }
            }

            override fun onCreateWindow(
                view: WebView?,
                isDialog: Boolean,
                isUserGesture: Boolean,
                resultMsg: Message?
            ): Boolean {
                val transport = resultMsg?.obj as? WebView.WebViewTransport ?: return false
                val newPopup = WebView(this@MainActivity).apply {
                    layoutParams = ViewGroup.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT
                    )
                    configureWebView(this, isMain = false)
                }
                popupWebView = newPopup
                transport.webView = newPopup
                resultMsg.sendToTarget()
                oauthState = OAuthState.IN_PROGRESS
                oauthDetail = "Popup OAuth window opened"
                return true
            }

            override fun onCloseWindow(window: WebView?) {
                super.onCloseWindow(window)
                closePopupWebView()
            }
        }
    }

    private fun closePopupWebView() {
        popupWebView?.destroy()
        popupWebView = null
        CookieManager.getInstance().flush()
        updateOAuthStateFromUrlAndCookies(currentUrl)
    }

    private fun updateOAuthStateFromUrlAndCookies(url: String) {
        val nativeDetected = NativeBridge.safeDetectOAuthState(url)
        when (nativeDetected) {
            "ERROR" -> {
                oauthState = OAuthState.ERROR
                oauthDetail = url
                return
            }
            "AUTHORIZED" -> {
                oauthState = OAuthState.AUTHORIZED
                oauthDetail = "Callback received"
                return
            }
            "IN_PROGRESS" -> {
                oauthState = OAuthState.IN_PROGRESS
                oauthDetail = url
                return
            }
        }

        val googleCookies = CookieManager.getInstance().getCookie("https://accounts.google.com") ?: ""
        val hasGoogleSession = googleCookies.contains("SID=") ||
            googleCookies.contains("__Secure-1PSID=") ||
            googleCookies.contains("SAPISID=")
        if (hasGoogleSession && (url.contains("google.com") || oauthState == OAuthState.IN_PROGRESS)) {
            oauthState = OAuthState.AUTHORIZED
            oauthDetail = "Google session active"
        }
    }

    private fun loadUrlFromInput(raw: String) {
        var url = raw.trim()
        if (url.isNotEmpty()) {
            if (!url.startsWith("http://") && !url.startsWith("https://")) {
                url = if (url.contains(".") && !url.contains(" ")) "https://$url"
                else "https://www.google.com/search?q=${Uri.encode(url)}"
            }
            mainWebView?.loadUrl(url)
        }
    }

    private fun handleUrlLoading(view: WebView?, url: String?): Boolean {
        if (url == null) return false
        if (url.startsWith("http://") || url.startsWith("https://")) return false

        if (url.startsWith("intent://")) {
            try {
                val intent = Intent.parseUri(url, Intent.URI_INTENT_SCHEME)
                if (intent != null) {
                    if (packageManager.resolveActivity(intent, 0) != null) {
                        startActivity(intent)
                        return true
                    }
                    val fallbackUrl = intent.getStringExtra("browser_fallback_url")
                    if (!fallbackUrl.isNullOrEmpty()) {
                        view?.loadUrl(fallbackUrl)
                        return true
                    }
                    val packageName = intent.`package`
                    if (!packageName.isNullOrEmpty()) {
                        fallbackDialogData = FallbackDialogState(
                            "App Not Installed",
                            "App '$packageName' not installed.",
                            "https://play.google.com/store/apps/details?id=$packageName",
                            url
                        )
                        return true
                    }
                }
            } catch (_: Exception) {
            }
            fallbackDialogData = FallbackDialogState("Open External Link", "Could not process intent.", null, url)
            return true
        }

        return try {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
            if (packageManager.resolveActivity(intent, 0) != null) {
                startActivity(intent)
                true
            } else {
                fallbackDialogData = FallbackDialogState("App Required", "No app for: $url", null, url)
                true
            }
        } catch (_: Exception) {
            fallbackDialogData = FallbackDialogState("Scheme Error", "Failed to launch link.", null, url)
            true
        }
    }

    private fun readAssetText(path: String): String =
        assets.open(path).bufferedReader().use { it.readText() }

    private fun injectScraperBridge() {
        try {
            val js = readAssetText("scraper_bridge.js")
            mainWebView?.evaluateJavascript(js, null)
        } catch (_: Exception) {
        }
    }

    private fun toggleNativeDevTools() {
        try {
            val js = readAssetText("native_devtools/devtools_core.js")
            mainWebView?.evaluateJavascript(js, null)
        } catch (_: Exception) {
            Toast.makeText(this, "Failed to inject DevTools", Toast.LENGTH_SHORT).show()
        }
    }

    private fun runScraperJS(jsExpression: String, title: String) {
        injectScraperBridge()
        mainWebView?.evaluateJavascript(jsExpression) { value ->
            val result = unescapeJSString(value)
            resultDialogTitle = title
            resultDialogData = result.ifEmpty { "No data" }
        }
    }

    private fun unescapeJSString(raw: String?): String {
        if (raw == null || raw == "null") return ""
        return try {
            val parsed = JSONTokener(raw).nextValue()
            parsed?.toString() ?: raw
        } catch (_: Exception) {
            raw
        }
    }

    private fun toggleBookmark() {
        val url = mainWebView?.url ?: return
        val title = mainWebView?.title ?: url
        if (bookmarkStore.isBookmarked(url)) {
            bookmarkStore.remove(url)
            isBookmarked = false
            Toast.makeText(this, "Bookmark removed", Toast.LENGTH_SHORT).show()
        } else {
            bookmarkStore.add(url, title)
            isBookmarked = true
            Toast.makeText(this, "Bookmark ditambahkan", Toast.LENGTH_SHORT).show()
        }
    }

    private fun copyAllCookies() {
        val url = mainWebView?.url ?: HOME_URL
        val cookies = CookieManager.getInstance().getCookie(url)
        if (cookies.isNullOrEmpty()) {
            Toast.makeText(this, "Tidak ada cookie", Toast.LENGTH_SHORT).show()
            return
        }
        copyToClipboard("Cookies", cookies)
    }

    private fun copyToClipboard(label: String, text: String) {
        val clipboard = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        clipboard.setPrimaryClip(ClipData.newPlainText(label, text))
        Toast.makeText(this, "Disalin ke clipboard", Toast.LENGTH_SHORT).show()
    }

    private fun shareText(text: String) {
        val sendIntent = Intent().apply {
            action = Intent.ACTION_SEND
            putExtra(Intent.EXTRA_TEXT, text)
            type = "text/plain"
        }
        startActivity(Intent.createChooser(sendIntent, "Share via"))
    }

    private fun takeScreenshot() {
        val wv = mainWebView ?: return
        if (wv.width <= 0 || wv.height <= 0) return
        try {
            val bitmap = Bitmap.createBitmap(wv.width, wv.height, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(bitmap)
            wv.draw(canvas)

            val fileName = "DevTools_${SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())}.png"
            val values = ContentValues().apply {
                put(MediaStore.Images.Media.DISPLAY_NAME, fileName)
                put(MediaStore.Images.Media.MIME_TYPE, "image/png")
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    put(MediaStore.Images.Media.RELATIVE_PATH, Environment.DIRECTORY_PICTURES + "/Nusav")
                }
            }
            val uri = contentResolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
            if (uri != null) {
                val out: OutputStream? = contentResolver.openOutputStream(uri)
                out?.use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
                Toast.makeText(this, "Screenshot saved: $fileName", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(this, "Failed to save screenshot", Toast.LENGTH_SHORT).show()
            }
        } catch (e: Exception) {
            Toast.makeText(this, "Screenshot error: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }

    @Composable
    private fun ToolsSheetContent() {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
                .padding(bottom = 28.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = "Nusav",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = if (NativeBridge.isAvailable()) "C++17 Native Engine" else "Standard Engine",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                AssistChip(
                    onClick = {
                        showToolsSheet = false
                        updateOAuthStateFromUrlAndCookies(currentUrl)
                        if (oauthState == OAuthState.NONE) {
                            Toast.makeText(this@MainActivity, "OAuth: No active Google session", Toast.LENGTH_SHORT).show()
                        }
                    },
                    label = { Text(if (oauthState == OAuthState.AUTHORIZED) "OAuth OK" else "Check OAuth") },
                    leadingIcon = {
                        Icon(
                            Icons.Rounded.AccountCircle,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                            tint = if (oauthState == OAuthState.AUTHORIZED) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                )
            }

            Surface(
                onClick = {
                    showToolsSheet = false
                    toggleNativeDevTools()
                },
                shape = RoundedCornerShape(10.dp),
                color = if (isDevToolsOpen) MaterialTheme.colorScheme.primaryContainer
                else MaterialTheme.colorScheme.surfaceVariant,
                border = BorderStroke(
                    1.dp,
                    if (isDevToolsOpen) MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.Code,
                            contentDescription = null,
                            tint = if (isDevToolsOpen) MaterialTheme.colorScheme.onPrimaryContainer
                            else MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = if (isDevToolsOpen) "DevTools Inspector Active" else "Open DevTools Inspector",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = if (isDevToolsOpen) MaterialTheme.colorScheme.onPrimaryContainer
                                else MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Elements · Console · Network · Storage",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (isDevToolsOpen) MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.75f)
                                else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Text(
                        text = if (isDevToolsOpen) "Hide" else "Open",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = if (isDevToolsOpen) MaterialTheme.colorScheme.onPrimaryContainer
                        else MaterialTheme.colorScheme.primary
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CompactToggleChip(
                    label = if (isDesktopMode) "Desktop" else "Mobile",
                    icon = Icons.Rounded.DesktopWindows,
                    active = isDesktopMode,
                    modifier = Modifier.weight(1f)
                ) {
                    showToolsSheet = false
                    isDesktopMode = !isDesktopMode
                    mainWebView?.settings?.userAgentString = if (isDesktopMode) DESKTOP_UA else (customUserAgent ?: DEFAULT_UA)
                    mainWebView?.reload()
                }
                CompactToggleChip(
                    label = "About",
                    icon = Icons.Rounded.Info,
                    active = false,
                    modifier = Modifier.weight(1f)
                ) {
                    showToolsSheet = false
                    showAboutDialog = true
                }
                CompactToggleChip(
                    label = "Capture",
                    icon = Icons.Rounded.CameraAlt,
                    active = false,
                    modifier = Modifier.weight(1f)
                ) {
                    showToolsSheet = false
                    takeScreenshot()
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "Inspection and data",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(start = 4.dp, bottom = 6.dp)
            )

            OutlinedCard(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
            ) {
                val inspectItems = listOf(
                    Triple("Scraper Tools", Icons.Rounded.DataObject) { showScraperSheet = true },
                    Triple("Copy All Cookies", Icons.Rounded.Cookie) { copyAllCookies() },
                    Triple("Change User-Agent", Icons.Rounded.Public) { showUserAgentDialog = true },
                    Triple("Native C++ Engine Info", Icons.Rounded.Memory) {
                        resultDialogTitle = "C++ Native Engine"
                        resultDialogData = NativeBridge.safeEngineInfo()
                    }
                )
                inspectItems.forEachIndexed { idx, (title, icon, action) ->
                    ListItem(
                        leadingContent = {
                            Icon(
                                imageVector = icon,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(20.dp)
                            )
                        },
                        headlineContent = { Text(title, style = MaterialTheme.typography.bodyMedium) },
                        modifier = Modifier.clickable {
                            showToolsSheet = false
                            action()
                        }
                    )
                    if (idx < inspectItems.lastIndex) {
                        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = "Browser",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(start = 4.dp, bottom = 6.dp)
            )

            OutlinedCard(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
            ) {
                val browserItems = listOf(
                    Triple("Find in Page", Icons.Rounded.Search) { showFindBar = true },
                    Triple("Bookmarks (${bookmarkStore.getAll().size})", Icons.Rounded.Bookmark) { showBookmarksSheet = true },
                    Triple("Browsing History", Icons.Rounded.History) { showHistorySheet = true },
                    Triple("Go to Home", Icons.Rounded.Home) { mainWebView?.loadUrl(HOME_URL) }
                )
                browserItems.forEachIndexed { idx, (title, icon, action) ->
                    ListItem(
                        leadingContent = {
                            Icon(
                                imageVector = icon,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(20.dp)
                            )
                        },
                        headlineContent = { Text(title, style = MaterialTheme.typography.bodyMedium) },
                        modifier = Modifier.clickable {
                            showToolsSheet = false
                            action()
                        }
                    )
                    if (idx < browserItems.lastIndex) {
                        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))
                    }
                }
            }
        }
    }

    @Composable
    private fun CompactToggleChip(
        label: String,
        icon: androidx.compose.ui.graphics.vector.ImageVector,
        active: Boolean,
        modifier: Modifier = Modifier,
        onClick: () -> Unit
    ) {
        Surface(
            onClick = onClick,
            modifier = modifier,
            shape = RoundedCornerShape(8.dp),
            color = if (active) MaterialTheme.colorScheme.primaryContainer
            else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
            border = BorderStroke(
                1.dp,
                if (active) MaterialTheme.colorScheme.primary
                else MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
            )
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 9.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (active) MaterialTheme.colorScheme.onPrimaryContainer
                    else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Medium,
                    color = if (active) MaterialTheme.colorScheme.onPrimaryContainer
                    else MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }

    @Composable
    private fun ScraperSheetContent() {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(bottom = 24.dp)
        ) {
            Text(
                text = "Scraper Tools",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)
            )
            val actions = listOf(
                "Page Metadata" to { runScraperJS("ScraperBridge.getMetaData()", "Page Metadata") },
                "All Links (JSON)" to { runScraperJS("ScraperBridge.getAllLinks()", "Extracted Links") },
                "All Media" to { runScraperJS("ScraperBridge.getAllMedia()", "Extracted Media") },
                "HTML Tables (JSON)" to { runScraperJS("ScraperBridge.getTables()", "Extracted Tables") },
                "Cookies + Storage" to { runScraperJS("ScraperBridge.getStorageAndCookies()", "Storage & Cookies") },
                "Clean Page Text" to { runScraperJS("ScraperBridge.getText()", "Clean Text") },
                "Raw HTML Source" to { runScraperJS("ScraperBridge.getHTML()", "HTML Source") },
                "CSS Selector Query" to { showSelectorDialog = true },
                "Performance Metrics" to { runScraperJS("ScraperBridge.getPerformanceMetrics()", "Performance") },
                "All Forms & Inputs" to { runScraperJS("ScraperBridge.getAllForms()", "Forms & Inputs") }
            )
            actions.forEach { (label, fn) ->
                ListItem(
                    headlineContent = { Text(label) },
                    modifier = Modifier.clickable {
                        showScraperSheet = false
                        fn()
                    }
                )
            }
        }
    }

    @Composable
    private fun TabsSheetContent() {
        val tabs = tabManager.getAllTabs()
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 24.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Tabs (${tabs.size})",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Button(onClick = {
                    val newTab = tabManager.addTab(HOME_URL, "New Tab")
                    currentTabId = newTab.id
                    tabCount = tabManager.getAllTabs().size
                    mainWebView?.loadUrl(HOME_URL)
                    showTabsSheet = false
                }) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("New Tab")
                }
            }
            LazyColumn(
                modifier = Modifier
                    .heightIn(max = 380.dp)
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(tabs, key = { it.id }) { tab ->
                    val isSelected = tab.id == currentTabId
                    OutlinedCard(
                        onClick = {
                            currentTabId = tab.id
                            mainWebView?.loadUrl(tab.url)
                            showTabsSheet = false
                        },
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(
                            width = if (isSelected) 1.5.dp else 1.dp,
                            color = if (isSelected) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
                        ),
                        colors = CardDefaults.outlinedCardColors(
                            containerColor = if (isSelected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.25f)
                            else MaterialTheme.colorScheme.surface
                        )
                    ) {
                        ListItem(
                            headlineContent = {
                                Text(
                                    text = tab.title.ifEmpty { "Untitled" },
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            },
                            supportingContent = {
                                Text(tab.url, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            },
                            trailingContent = {
                                IconButton(onClick = {
                                    tabManager.removeTab(tab.id)
                                    val remaining = tabManager.getAllTabs()
                                    if (remaining.isEmpty()) {
                                        val fallback = tabManager.addTab(HOME_URL, "Google")
                                        currentTabId = fallback.id
                                        mainWebView?.loadUrl(HOME_URL)
                                    } else if (isSelected) {
                                        currentTabId = remaining.first().id
                                        mainWebView?.loadUrl(remaining.first().url)
                                    }
                                    tabCount = tabManager.getAllTabs().size
                                }) {
                                    Icon(Icons.Rounded.Close, contentDescription = "Close Tab")
                                }
                            }
                        )
                    }
                }
            }
        }
    }

    @Composable
    private fun BookmarksSheetContent() {
        val bookmarks = bookmarkStore.getAll()
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 24.dp)
        ) {
            Text(
                text = "Bookmarks (${bookmarks.size})",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)
            )
            if (bookmarks.isEmpty()) {
                Text(
                    text = "No bookmarks yet",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(20.dp)
                )
            } else {
                LazyColumn(modifier = Modifier.heightIn(max = 360.dp)) {
                    items(bookmarks, key = { it.url }) { item ->
                        ListItem(
                            headlineContent = { Text(item.title, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                            supportingContent = { Text(item.url, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                            trailingContent = {
                                IconButton(onClick = {
                                    bookmarkStore.remove(item.url)
                                    if (item.url == currentUrl) isBookmarked = false
                                    showBookmarksSheet = false
                                    showBookmarksSheet = true
                                }) {
                                    Icon(Icons.Rounded.Delete, contentDescription = "Remove")
                                }
                            },
                            modifier = Modifier.clickable {
                                mainWebView?.loadUrl(item.url)
                                showBookmarksSheet = false
                            }
                        )
                    }
                }
            }
        }
    }

    @Composable
    private fun HistorySheetContent() {
        val history = historyStore.getAll()
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 24.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "History (${history.size})",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                if (history.isNotEmpty()) {
                    TextButton(onClick = {
                        historyStore.clear()
                        showHistorySheet = false
                    }) {
                        Text("Clear All")
                    }
                }
            }
            if (history.isEmpty()) {
                Text(
                    text = "No browsing history",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(20.dp)
                )
            } else {
                LazyColumn(modifier = Modifier.heightIn(max = 360.dp)) {
                    items(history) { item ->
                        ListItem(
                            headlineContent = {
                                Text(item.title.ifEmpty { item.url }, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            },
                            supportingContent = { Text(item.url, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                            modifier = Modifier.clickable {
                                mainWebView?.loadUrl(item.url)
                                showHistorySheet = false
                            }
                        )
                    }
                }
            }
        }
    }

    @Composable
    private fun UserAgentPickerDialog() {
        val options = listOf(
            "Android Chrome (Default)" to DEFAULT_UA,
            "Windows Chrome Desktop" to DESKTOP_UA,
            "iPhone Safari" to IPHONE_UA,
            "Googlebot" to GOOGLEBOT_UA
        )
        AlertDialog(
            onDismissRequest = { showUserAgentDialog = false },
            title = { Text("Select User-Agent") },
            text = {
                Column {
                    options.forEach { (label, ua) ->
                        ListItem(
                            headlineContent = { Text(label) },
                            modifier = Modifier.clickable {
                                customUserAgent = ua
                                isDesktopMode = ua == DESKTOP_UA
                                mainWebView?.settings?.userAgentString = ua
                                mainWebView?.reload()
                                showUserAgentDialog = false
                            }
                        )
                    }
                    ListItem(
                        headlineContent = { Text("Custom User-Agent...") },
                        modifier = Modifier.clickable {
                            showUserAgentDialog = false
                            showCustomUaDialog = true
                        }
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { showUserAgentDialog = false }) { Text("Close") }
            }
        )
    }

    @Composable
    private fun CustomUaDialog() {
        var uaInput by remember { mutableStateOf(mainWebView?.settings?.userAgentString ?: DEFAULT_UA) }
        AlertDialog(
            onDismissRequest = { showCustomUaDialog = false },
            title = { Text("Custom User-Agent") },
            text = {
                OutlinedTextField(
                    value = uaInput,
                    onValueChange = { uaInput = it },
                    label = { Text("User-Agent") },
                    singleLine = false,
                    maxLines = 4
                )
            },
            confirmButton = {
                Button(onClick = {
                    val trimmed = uaInput.trim()
                    if (trimmed.isNotEmpty()) {
                        customUserAgent = trimmed
                        mainWebView?.settings?.userAgentString = trimmed
                        mainWebView?.reload()
                    }
                    showCustomUaDialog = false
                }) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = { showCustomUaDialog = false }) { Text("Cancel") }
            }
        )
    }

    @Composable
    private fun CssSelectorDialog() {
        var selector by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showSelectorDialog = false },
            title = { Text("CSS Selector Query") },
            text = {
                OutlinedTextField(
                    value = selector,
                    onValueChange = { selector = it },
                    label = { Text("e.g. div.product-title") },
                    singleLine = true
                )
            },
            confirmButton = {
                Button(onClick = {
                    val trimmed = selector.trim()
                    if (trimmed.isNotEmpty()) {
                        val safeSel = NativeBridge.safeEscapeJs(trimmed)
                        runScraperJS("ScraperBridge.querySelectorAllData('$safeSel')", "Result: $trimmed")
                    }
                    showSelectorDialog = false
                }) { Text("Scrape") }
            },
            dismissButton = {
                TextButton(onClick = { showSelectorDialog = false }) { Text("Cancel") }
            }
        )
    }

    @Composable
    private fun ResultViewerDialog(title: String, data: String, onDismiss: () -> Unit) {
        AlertDialog(
            onDismissRequest = onDismiss,
            title = {
                Column {
                    Text(title, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(
                        text = "${data.length} chars",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            },
            text = {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
                ) {
                    SelectionContainer {
                        Text(
                            text = data,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 11.sp,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp)
                                .heightIn(max = 360.dp)
                                .verticalScroll(rememberScrollState())
                        )
                    }
                }
            },
            confirmButton = {
                Button(onClick = { copyToClipboard(title, data) }) {
                    Icon(Icons.Rounded.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Copy")
                }
            },
            dismissButton = {
                Row {
                    TextButton(onClick = { shareText(data) }) { Text("Share") }
                    TextButton(onClick = onDismiss) { Text("Close") }
                }
            }
        )
    }
}
