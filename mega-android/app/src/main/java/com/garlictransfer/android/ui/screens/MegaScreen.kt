package com.garlictransfer.android.ui.screens

import android.annotation.SuppressLint
import android.app.DownloadManager
import android.content.Context
import android.net.Uri
import android.os.Environment
import android.webkit.CookieManager
import android.webkit.URLUtil
import android.webkit.ValueCallback
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SmallFloatingActionButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.garlictransfer.android.R

private const val PREFS = "mega_prefs"
private const val KEY_URL = "mega_url"

/** Endereço padrão do Mega Transfer (site com todos os editores); o usuário pode trocar pelo botão. */
const val DEFAULT_MEGA_URL = "https://pc-wes.tail4a9c64.ts.net"

private fun loadUrl(ctx: Context): String =
    ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString(KEY_URL, null)?.takeIf { it.startsWith("http") }
        ?: DEFAULT_MEGA_URL

private fun saveUrl(ctx: Context, url: String) {
    ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putString(KEY_URL, url).apply()
}

/**
 * Tela "Mega": abre o site do Mega Transfer Online (editores, histórico, envio de saves) dentro do app.
 * Os editores continuam no site; o envio direto ao PS5 fica nas outras abas (núcleo nativo).
 */
@SuppressLint("SetJavaScriptEnabled")
@Composable
fun MegaScreen() {
    val ctx = LocalContext.current
    var url by remember { mutableStateOf(loadUrl(ctx)) }
    var editing by remember { mutableStateOf(false) }
    var webView by remember { mutableStateOf<WebView?>(null) }
    var pending by remember { mutableStateOf<ValueCallback<Array<Uri>>?>(null) }

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.GetMultipleContents()) { uris ->
        pending?.onReceiveValue(uris.toTypedArray())
        pending = null
    }

    BackHandler(enabled = webView?.canGoBack() == true) { webView?.goBack() }

    Box(Modifier.fillMaxSize()) {
        AndroidView(
            modifier = Modifier.fillMaxSize(),
            factory = { c ->
                WebView(c).apply {
                    settings.javaScriptEnabled = true
                    settings.domStorageEnabled = true
                    settings.mixedContentMode = WebSettings.MIXED_CONTENT_NEVER_ALLOW
                    settings.allowFileAccess = false
                    settings.allowContentAccess = true
                    CookieManager.getInstance().setAcceptCookie(true)
                    webViewClient = object : WebViewClient() {
                        override fun shouldOverrideUrlLoading(view: WebView, request: WebResourceRequest): Boolean = false
                    }
                    webChromeClient = object : WebChromeClient() {
                        override fun onShowFileChooser(
                            view: WebView,
                            callback: ValueCallback<Array<Uri>>,
                            params: FileChooserParams,
                        ): Boolean {
                            pending?.onReceiveValue(null)
                            pending = callback
                            picker.launch("*/*")
                            return true
                        }
                    }
                    setDownloadListener { dlUrl, userAgent, disposition, mime, _ ->
                        val name = URLUtil.guessFileName(dlUrl, disposition, mime)
                        val req = DownloadManager.Request(Uri.parse(dlUrl))
                            .setMimeType(mime)
                            .addRequestHeader("User-Agent", userAgent)
                            .addRequestHeader("Cookie", CookieManager.getInstance().getCookie(dlUrl) ?: "")
                            .setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
                            .setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS, name)
                        (c.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager).enqueue(req)
                    }
                    loadUrl(url)
                    webView = this
                }
            },
            update = { wv -> if (wv.url == null) wv.loadUrl(url) },
        )
        SmallFloatingActionButton(
            onClick = { editing = true },
            modifier = Modifier.align(Alignment.BottomEnd).padding(12.dp),
        ) { Icon(Icons.Filled.Edit, contentDescription = stringResource(R.string.mega_url_edit)) }
    }

    if (editing) {
        var text by remember { mutableStateOf(url) }
        AlertDialog(
            onDismissRequest = { editing = false },
            title = { Text(stringResource(R.string.mega_url_title)) },
            text = {
                Column {
                    OutlinedTextField(
                        value = text,
                        onValueChange = { text = it },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    val clean = text.trim()
                    if (clean.startsWith("https://")) {
                        url = clean
                        saveUrl(ctx, clean)
                        webView?.loadUrl(clean)
                    }
                    editing = false
                }) { Text(stringResource(R.string.mega_url_save)) }
            },
            dismissButton = {
                TextButton(onClick = { editing = false }) { Text(stringResource(R.string.mega_url_cancel)) }
            },
        )
    }
}
