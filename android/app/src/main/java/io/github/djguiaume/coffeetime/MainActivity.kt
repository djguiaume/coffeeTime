package io.github.djguiaume.coffeetime

import android.Manifest
import android.annotation.SuppressLint
import android.app.Activity
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.view.ViewGroup
import android.view.WindowInsets
import android.webkit.JavascriptInterface
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.FrameLayout
import android.window.OnBackInvokedDispatcher

/** Shows the page, the same index.html as the website, from inside the app. The app has no access to the internet. */
class MainActivity : Activity() {
    private lateinit var web: WebView
    private lateinit var store: Store
    private var inSettings = false

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(state: Bundle?) {
        super.onCreate(state)
        store = Store(this)
        web = WebView(this).apply {
            setBackgroundColor(getColor(R.color.paper))
            overScrollMode = WebView.OVER_SCROLL_NEVER
            settings.javaScriptEnabled = true
            settings.textZoom = 100   /* the page fits its writing to the screen itself */
            webViewClient = Page()
            addJavascriptInterface(Bridge(), "CoffeeApp")
            loadUrl(PAGE)
        }
        val frame = FrameLayout(this)
        frame.setBackgroundColor(getColor(R.color.paper))
        frame.addView(web, ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT)
        if (Build.VERSION.SDK_INT >= 30) {
            window.setDecorFitsSystemWindows(false)
            frame.setOnApplyWindowInsetsListener { view, insets ->
                val edge = insets.getInsets(WindowInsets.Type.systemBars() or WindowInsets.Type.displayCutout() or WindowInsets.Type.ime())
                view.setPadding(edge.left, edge.top, edge.right, edge.bottom)
                WindowInsets.CONSUMED
            }
        }
        setContentView(frame)
        if (Build.VERSION.SDK_INT >= 33) onBackInvokedDispatcher.registerOnBackInvokedCallback(OnBackInvokedDispatcher.PRIORITY_DEFAULT) { back() }
        Outside.page = { sync() }
    }

    override fun onResume() {
        super.onResume()
        web.onResume()
        val can = Outside.canNotify(this)
        if (inSettings) { inSettings = false; if (can) store.reminders = true }
        /* notifications were turned off in Android's settings: the page should not claim there are reminders */
        if (store.asked && !can && store.reminders) store.reminders = false
        sync()
        Outside.refresh(this)
    }

    override fun onPause() {
        web.onPause()
        super.onPause()
    }

    override fun onDestroy() {
        Outside.page = null
        web.destroy()
        super.onDestroy()
    }

    private fun sync() = web.evaluateJavascript("window.coffeeSync&&coffeeSync()", null)

    /** Back closes an open form first, then leaves the app. */
    private fun back() = web.evaluateJavascript("(()=>{const d=document.querySelector('dialog[open]');if(d)d.close();return !!d})()") {
        if (it != "true") moveTaskToBack(true)
    }

    @Deprecated("Used up to Android 12") override fun onBackPressed() = back()

    /** Asks for notifications the first time there is something to remind of, or when reminders are turned on again. */
    private fun allowReminders(turnedOn: Boolean) {
        if (Outside.canNotify(this)) return
        if (Build.VERSION.SDK_INT >= 33 && (!store.asked || shouldShowRequestPermissionRationale(Manifest.permission.POST_NOTIFICATIONS))) {
            requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), 1)
        } else if (turnedOn) {
            inSettings = true
            startActivity(Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).putExtra(Settings.EXTRA_APP_PACKAGE, packageName))
        }
    }

    override fun onRequestPermissionsResult(code: Int, permissions: Array<String>, results: IntArray) {
        if (results.isEmpty()) return
        store.asked = true
        if (!Outside.canNotify(this)) store.reminders = false
        sync()
        Outside.refresh(this)
    }

    private inner class Bridge {
        @JavascriptInterface fun load() = store.json

        @JavascriptInterface fun save(json: String) {
            val before = store.reminders
            store.json = json
            store.forgetUndo()   /* the page has its own undo */
            val turnedOn = store.reminders && !before
            runOnUiThread {
                Outside.refresh(this@MainActivity)
                if (turnedOn || store.reminders && store.today.plan.isNotEmpty()) allowReminders(turnedOn)
            }
        }

        @JavascriptInterface fun copy(text: String) = runOnUiThread {
            getSystemService(ClipboardManager::class.java).setPrimaryClip(ClipData.newPlainText("CoffeeTime", text))
        }
    }

    private inner class Page : WebViewClient() {
        override fun shouldInterceptRequest(view: WebView, request: WebResourceRequest): WebResourceResponse =
            if (request.url.toString() == PAGE) WebResourceResponse("text/html", "utf-8", assets.open("index.html"))
            else WebResourceResponse("text/plain", "utf-8", 404, "Not found", null, null)

        override fun shouldOverrideUrlLoading(view: WebView, request: WebResourceRequest): Boolean {
            try { startActivity(Intent(Intent.ACTION_VIEW, request.url)) } catch (e: android.content.ActivityNotFoundException) { /* no browser on this phone */ }
            return true
        }
    }

    private companion object { const val PAGE = "https://appassets.androidplatform.net/index.html" }
}
