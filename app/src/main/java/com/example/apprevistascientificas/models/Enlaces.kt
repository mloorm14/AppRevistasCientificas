package com.example.apprevistascientificas.models

import android.net.Uri

object Enlaces {
    private const val HOST = "revistas.uteq.edu.ec"

    fun seguro(url: String): Boolean {
        val uri = runCatching { Uri.parse(url) }.getOrNull() ?: return false
        return uri.scheme == "https" && uri.host == HOST
    }
}
