package com.example.apprevistascientificas

import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.ImageButton
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.activity.OnBackPressedCallback
import androidx.appcompat.app.AppCompatActivity
import com.example.apprevistascientificas.models.Enlaces

class HtmlActivity : AppCompatActivity() {
    private lateinit var webView: WebView
    private lateinit var progreso: ProgressBar

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        configurarBarrasSistema()
        setContentView(R.layout.activity_html)

        findViewById<TextView>(R.id.encabezado).text =
            intent.getStringExtra("titulo")?.takeIf { it.isNotBlank() } ?: "Artículo HTML"
        findViewById<ImageButton>(R.id.volver).setOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }

        progreso = findViewById(R.id.progreso)
        webView = findViewById(R.id.web)
        aplicarInsetsBarraSuperior(findViewById(R.id.barra_superior), webView)

        val url = intent.getStringExtra("url").orEmpty()
        if (!Enlaces.seguro(url)) {
            finish()
            return
        }

        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                if (webView.canGoBack()) webView.goBack()
                else {
                    isEnabled = false
                    onBackPressedDispatcher.onBackPressed()
                }
            }
        })

        webView.apply {
            settings.javaScriptEnabled = false
            settings.builtInZoomControls = true
            settings.displayZoomControls = false
            settings.loadWithOverviewMode = true
            settings.useWideViewPort = true
            webViewClient = object : WebViewClient() {
                override fun onPageStarted(view: WebView, url: String?, favicon: Bitmap?) {
                    progreso.visibility = View.VISIBLE
                }

                override fun onPageFinished(view: WebView, url: String?) {
                    progreso.visibility = View.GONE
                }

                override fun onReceivedError(
                    view: WebView,
                    request: WebResourceRequest,
                    error: WebResourceError
                ) {
                    if (request.isForMainFrame) {
                        progreso.visibility = View.GONE
                        Toast.makeText(
                            this@HtmlActivity,
                            "No se pudo cargar el artículo HTML",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }

                override fun shouldOverrideUrlLoading(
                    view: WebView,
                    request: WebResourceRequest
                ): Boolean {
                    val target = request.url.toString()
                    if (Enlaces.seguro(target)) return false
                    runCatching { startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(target))) }
                    return true
                }
            }
            loadUrl(url)
        }
    }

    override fun onDestroy() {
        findViewById<WebView?>(R.id.web)?.apply {
            stopLoading()
            destroy()
        }
        super.onDestroy()
    }
}
