package com.example.apprevistascientificas

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.apprevistascientificas.models.Enlaces

class HtmlActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_html)
        findViewById<TextView>(R.id.encabezado).text =
            intent.getStringExtra("titulo") ?: "Artículo HTML"
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.raiz)) { view, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            view.setPadding(bars.left, bars.top, bars.right, bars.bottom)
            insets
        }
        val url = intent.getStringExtra("url").orEmpty()
        if (!Enlaces.seguro(url)) {
            finish()
            return
        }
        findViewById<WebView>(R.id.web).apply {
            settings.javaScriptEnabled = false
            webViewClient = object : WebViewClient() {
                override fun shouldOverrideUrlLoading(
                    view: WebView, request: WebResourceRequest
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
