package com.example.apprevistascientificas.ai

import android.content.Context
import androidx.core.text.HtmlCompat
import com.android.volley.DefaultRetryPolicy
import com.android.volley.RequestQueue
import com.android.volley.toolbox.JsonObjectRequest
import com.android.volley.toolbox.Volley
import com.example.apprevistascientificas.models.Publicacion
import org.json.JSONArray
import org.json.JSONObject

object GeminiSummary {
    private val MODELS = listOf(
        "gemini-3.8-flash",
        "gemini-4-hydrogen",
        "gemini-3.6-flash",
        "gemini-2.5-flash"
    )

    private fun endpointFor(model: String) =
        "https://generativelanguage.googleapis.com/v1beta/models/$model:generateContent"

    private var queue: RequestQueue? = null

    private fun requestQueue(context: Context): RequestQueue =
        queue ?: Volley.newRequestQueue(context.applicationContext).also { queue = it }

    fun buildPrompt(article: Publicacion, plainAbstract: String): String = """
        Resume en español el siguiente artículo científico en cuatro puntos breves.
        No inventes información y conserva los hallazgos y el objetivo principales.
        Título: ${article.titulo}
        Resumen del artículo:
        $plainAbstract
    """.trimIndent()

    fun extractSummaryText(response: JSONObject): String {
        val parts = response.optJSONArray("candidates")
            ?.optJSONObject(0)
            ?.optJSONObject("content")
            ?.optJSONArray("parts") ?: return ""
        val visible = (0 until parts.length())
            .mapNotNull { parts.optJSONObject(it) }
            .filter { !it.optBoolean("thought", false) }
            .mapNotNull { it.optString("text").trim().takeIf(String::isNotBlank) }
        if (visible.isNotEmpty()) return visible.joinToString("\n\n")
        return parts.optJSONObject(0)?.optString("text").orEmpty().trim()
    }

    fun mapHttpError(status: Int?): String = when (status) {
        400, 401, 403 -> "La API key no es válida o no tiene acceso a Gemini ($status)."
        404 -> "El modelo de Gemini no está disponible ($status)."
        429 -> "Se alcanzó el límite de solicitudes de la API."
        in 500..599 -> "Gemini no está disponible ahora ($status)."
        else -> "No se pudo generar el resumen. Revisa tu conexión e intenta otra vez."
    }

    fun cancel(context: Context, tag: Any) {
        requestQueue(context).cancelAll(tag)
    }

    fun summarize(
        context: Context,
        tag: Any,
        apiKey: String,
        article: Publicacion,
        onSuccess: (String) -> Unit,
        onError: (String) -> Unit
    ) {
        val abstractText = HtmlCompat.fromHtml(
            article.resumen, HtmlCompat.FROM_HTML_MODE_COMPACT
        ).toString().trim()
        val prompt = buildPrompt(article, abstractText)
        val body = JSONObject().put(
            "contents", JSONArray().put(
                JSONObject().put(
                    "parts", JSONArray().put(JSONObject().put("text", prompt))
                )
            )
        )
        sendWithFallback(context, tag, apiKey, body, 0, onSuccess, onError)
    }

    private fun sendWithFallback(
        context: Context,
        tag: Any,
        apiKey: String,
        body: JSONObject,
        modelIndex: Int,
        onSuccess: (String) -> Unit,
        onError: (String) -> Unit
    ) {
        val model = MODELS[modelIndex]
        val request = object : JsonObjectRequest(
            Method.POST, endpointFor(model), body,
            { response ->
                val text = extractSummaryText(response)
                if (text.isBlank()) onError("La IA no devolvió un resumen.")
                else onSuccess(text)
            },
            { error ->
                val status = error.networkResponse?.statusCode
                if (status == 404 && modelIndex + 1 < MODELS.size) {
                    sendWithFallback(context, tag, apiKey, body, modelIndex + 1, onSuccess, onError)
                } else {
                    onError(mapHttpError(status))
                }
            }
        ) {
            override fun getHeaders() = mapOf(
                "Content-Type" to "application/json",
                "x-goog-api-key" to apiKey
            )
        }
        request.tag = tag
        request.retryPolicy = DefaultRetryPolicy(30000, 0, 1f)
        requestQueue(context).add(request)
    }
}
