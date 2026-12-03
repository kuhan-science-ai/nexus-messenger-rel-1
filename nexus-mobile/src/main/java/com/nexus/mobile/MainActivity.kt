package com.nexus.mobile

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.webkit.CookieManager
import android.webkit.PermissionRequest
import android.webkit.ValueCallback
import android.webkit.ConsoleMessage
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.ImageButton
import android.widget.PopupMenu
import android.widget.Toast
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat

class MainActivity : Activity() {
    private lateinit var web: WebView
    private var demoMode = false
    private var uploadCallback: ValueCallback<Array<Uri>>? = null
    private var webPermission: PermissionRequest? = null
    private var pendingResources: Array<String> = emptyArray()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        web = findViewById(R.id.webView)
        web.settings.javaScriptEnabled = true
        web.settings.domStorageEnabled = true
        web.settings.allowFileAccess = false
        web.settings.allowContentAccess = true
        web.settings.mixedContentMode = android.webkit.WebSettings.MIXED_CONTENT_NEVER_ALLOW
        web.settings.useWideViewPort = true
        web.settings.loadWithOverviewMode = true
        CookieManager.getInstance().setAcceptCookie(true)
        CookieManager.getInstance().setAcceptThirdPartyCookies(web, true)
        web.webViewClient = object : WebViewClient() {
            override fun onPageStarted(view: WebView, url: String, favicon: android.graphics.Bitmap?) {
                android.util.Log.i("NexusWeb", "Started $url")
            }

            override fun onPageFinished(view: WebView, url: String) {
                android.util.Log.i("NexusWeb", "Finished $url")
            }

            override fun onReceivedError(view: WebView, request: WebResourceRequest, error: android.webkit.WebResourceError) {
                android.util.Log.e("NexusWeb", "Load error ${error.errorCode}: ${error.description} at ${request.url}")
                if (request.isForMainFrame) {
                    runOnUiThread {
                        if (!demoMode) {
                            loadOfflinePreview("messages")
                            Toast.makeText(this@MainActivity, "Live site is unreachable. Opened the offline UI preview.", Toast.LENGTH_LONG).show()
                        }
                    }
                }
            }

            override fun shouldOverrideUrlLoading(view: WebView, request: WebResourceRequest): Boolean {
                val uri = request.url
                val host = uri.host?.lowercase()
                if (uri.scheme == "https" && host in allowedHosts) {
                    if (host == LIVE_HOST) demoMode = false
                    return false
                }
                if (uri.scheme == "mailto" || uri.scheme == "tel" || uri.scheme == "https") {
                    runCatching { startActivity(Intent(Intent.ACTION_VIEW, uri)) }
                    return true
                }
                return true
            }
        }
        web.webChromeClient = object : WebChromeClient() {
            override fun onConsoleMessage(message: ConsoleMessage): Boolean {
                android.util.Log.d("NexusWeb", "${message.message()} @${message.lineNumber()} ${message.sourceId()}")
                return true
            }
            override fun onShowFileChooser(view: WebView, callback: ValueCallback<Array<Uri>>, params: FileChooserParams): Boolean {
                uploadCallback?.onReceiveValue(null)
                uploadCallback = callback
                return try {
                    startActivityForResult(params.createIntent(), FILE_PICKER)
                    true
                } catch (_: Exception) {
                    uploadCallback = null
                    false
                }
            }

            override fun onPermissionRequest(request: PermissionRequest) {
                if (request.origin.host?.lowercase() !in allowedHosts) { request.deny(); return }
                val wanted = request.resources.filter { it == PermissionRequest.RESOURCE_AUDIO_CAPTURE || it == PermissionRequest.RESOURCE_VIDEO_CAPTURE }.toTypedArray()
                if (wanted.isEmpty()) { request.deny(); return }
                val androidPermissions = buildList {
                    if (PermissionRequest.RESOURCE_AUDIO_CAPTURE in wanted) add(Manifest.permission.RECORD_AUDIO)
                    if (PermissionRequest.RESOURCE_VIDEO_CAPTURE in wanted) add(Manifest.permission.CAMERA)
                }
                val missing = androidPermissions.filter { ContextCompat.checkSelfPermission(this@MainActivity, it) != PackageManager.PERMISSION_GRANTED }
                if (missing.isEmpty()) request.grant(wanted) else {
                    webPermission = request
                    pendingResources = wanted
                    ActivityCompat.requestPermissions(this@MainActivity, missing.toTypedArray(), MEDIA_PERMISSION)
                }
            }
        }
        findViewById<ImageButton>(R.id.messagesButton).setOnClickListener {
            if (demoMode) web.evaluateJavascript("window.nexusDemo && window.nexusDemo.show('messages')", null)
            else web.loadUrl("$BASE_URL/messaging")
        }
        findViewById<ImageButton>(R.id.friendsButton).setOnClickListener {
            if (demoMode) web.evaluateJavascript("window.nexusDemo && window.nexusDemo.show('friends')", null)
            else web.loadUrl("$BASE_URL/friends")
        }
        findViewById<ImageButton>(R.id.menuButton).setOnClickListener { showMenu(it as ImageButton) }
        // Start with an immediately usable local screen; users can connect to the live site
        // from the preview when emulator DNS/internet is working.
        loadOfflinePreview("messages")
    }

    private fun showMenu(anchor: ImageButton) {
        PopupMenu(this, anchor).apply {
            menu.add(if (demoMode) "Connect to live NEXUS" else "Reload page").setOnMenuItemClickListener {
                demoMode = false
                web.loadUrl(BASE_URL)
                true
            }
            menu.add("Clear temporary cache").setOnMenuItemClickListener {
                web.clearCache(true)
                web.reload()
                Toast.makeText(this@MainActivity, "Temporary cache cleared; sign-in is kept", Toast.LENGTH_SHORT).show()
                true
            }
            menu.add("Open NEXUS in browser").setOnMenuItemClickListener {
                startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(BASE_URL)))
                true
            }
            show()
        }
    }

    private fun loadOfflinePreview(section: String) {
        if (demoMode) return
        demoMode = true
        val page = assets.open("offline_preview.html").bufferedReader().use { it.readText() }
        web.loadDataWithBaseURL("https://nexus.local/", page, "text/html", "UTF-8", null)
        web.post { web.evaluateJavascript("window.nexusDemo && window.nexusDemo.show('$section')", null) }
    }

    @Deprecated("Activity result API retained for broad Android compatibility")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == FILE_PICKER) {
            val result = if (resultCode == RESULT_OK) WebChromeClient.FileChooserParams.parseResult(resultCode, data) else null
            uploadCallback?.onReceiveValue(result)
            uploadCallback = null
        }
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == MEDIA_PERMISSION) {
            val request = webPermission ?: return
            val granted = permissions.indices.filter { grantResults.getOrNull(it) == PackageManager.PERMISSION_GRANTED }.map { permissions[it] }.toSet()
            val resources = pendingResources.filter { resource ->
                (resource == PermissionRequest.RESOURCE_AUDIO_CAPTURE && (Manifest.permission.RECORD_AUDIO in granted || ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED)) ||
                (resource == PermissionRequest.RESOURCE_VIDEO_CAPTURE && (Manifest.permission.CAMERA in granted || ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED))
            }.toTypedArray()
            if (resources.isNotEmpty()) request.grant(resources) else request.deny()
            webPermission = null
            pendingResources = emptyArray()
        }
    }

    override fun onSaveInstanceState(outState: Bundle) { super.onSaveInstanceState(outState) }
    @Deprecated("Use system back dispatcher")
    override fun onBackPressed() { if (web.canGoBack()) web.goBack() else super.onBackPressed() }
    override fun onDestroy() { uploadCallback?.onReceiveValue(null); web.destroy(); super.onDestroy() }

    companion object {
        private const val BASE_URL = "https://nexus-iisert.pages.dev"
        private const val LIVE_HOST = "nexus-iisert.pages.dev"
        private const val FILE_PICKER = 17
        private const val MEDIA_PERMISSION = 18
        private val allowedHosts = setOf("nexus-iisert.pages.dev", "nexus-backend.kuhan200973.workers.dev")
    }
}

