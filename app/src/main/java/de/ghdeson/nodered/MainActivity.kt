package de.ghdeson.nodered

import android.annotation.SuppressLint
import android.app.Activity
import android.content.Intent
import android.graphics.Bitmap
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import android.view.WindowManager
import android.webkit.WebChromeClient
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.TextView

class MainActivity : Activity() {
    private lateinit var webView: WebView
    private lateinit var status: TextView
    private val handler = Handler(Looper.getMainLooper())
    private var retryScheduled = false

    companion object {
        private const val DASHBOARD_URL = "http://node-red.fritz.box:1880/ui"
        private const val RETRY_DELAY_MS = 5_000L
    }

    private val retryRunnable = Runnable {
        retryScheduled = false
        if (::webView.isInitialized && !isFinishing) webView.reload()
    }

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        hideSystemUi()
        setContentView(R.layout.activity_main)

        webView = findViewById(R.id.webview)
        status = findViewById(R.id.status)
        webView.settings.javaScriptEnabled = true
        webView.settings.domStorageEnabled = true
        webView.settings.loadWithOverviewMode = true
        webView.settings.useWideViewPort = true
        webView.webChromeClient = WebChromeClient()
        webView.webViewClient = object : WebViewClient() {
            override fun onPageStarted(view: WebView?, url: String?, favicon: Bitmap?) {
                handler.removeCallbacks(retryRunnable)
                retryScheduled = false
                status.visibility = View.VISIBLE
                status.text = "Verbinde mit Node-RED …"
                status.setOnClickListener(null)
            }

            override fun onPageFinished(view: WebView?, url: String?) {
                handler.removeCallbacks(retryRunnable)
                retryScheduled = false
                status.visibility = View.GONE
            }

            override fun onReceivedError(
                view: WebView?,
                request: WebResourceRequest?,
                error: WebResourceError?
            ) {
                if (request?.isForMainFrame == true) {
                    status.visibility = View.VISIBLE
                    status.text = "Keine Verbindung – neuer Versuch in 5 Sekunden (tippen zum sofortigen Neuladen)"
                    status.setOnClickListener {
                        handler.removeCallbacks(retryRunnable)
                        retryScheduled = false
                        webView.reload()
                    }
                    scheduleRetry()
                }
            }
        }

        if (savedInstanceState != null && webView.restoreState(savedInstanceState) == null) {
            webView.loadUrl(DASHBOARD_URL)
        } else if (savedInstanceState == null) {
            webView.loadUrl(DASHBOARD_URL)
        }
    }

    private fun scheduleRetry() {
        if (!retryScheduled && !isFinishing) {
            retryScheduled = true
            handler.postDelayed(retryRunnable, RETRY_DELAY_MS)
        }
    }

    private fun hideSystemUi() {
        window.decorView.systemUiVisibility = (
            View.SYSTEM_UI_FLAG_FULLSCREEN
                or View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                or View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                or View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                or View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                or View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
            )
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) hideSystemUi()
    }

    override fun onDestroy() {
        handler.removeCallbacks(retryRunnable)
        super.onDestroy()
    }

    @Deprecated("Deprecated in Java")
    override fun onBackPressed() {
        if (::webView.isInitialized && webView.canGoBack()) webView.goBack() else super.onBackPressed()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        if (::webView.isInitialized) webView.saveState(outState)
        super.onSaveInstanceState(outState)
    }
}
