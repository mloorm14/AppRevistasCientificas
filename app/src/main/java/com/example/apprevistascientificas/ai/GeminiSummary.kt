package com.example.apprevistascientificas.ai

import android.content.Context
import com.android.volley.DefaultRetryPolicy
import com.android.volley.toolbox.JsonObjectRequest
import com.android.volley.toolbox.Volley
import com.example.apprevistascientificas.models.Publicacion
import org.json.JSONArray
import org.json.JSONObject

object GeminiSummary {
    private const val ENDPOINT =
        "https://generativelanguage.googleapis.com/v1beta/models/gemini-3.8-flash:generateContent"

    fun summarize(
        context: Context,
        apiKey: String,
        article: Publicacion,
        onSuccess: (String) -> Unit,
        onError: (String) -> Unit
    ) {
        val abstractText = android.text.Html.fromHtml(
            article.resumen, android.text.Html.FROM_HTML_MODE_COMPACT
        ).toString().trim()
        val prompt = """
            Resume en español el siguiente artículo científico en cuatro puntos breves.
            No inventes información y conserva los hallazgos y el objetivo principales.
            Título: ${article.titulo}
            Resumen del artículo:
            $abstractText
        """.trimIndent()
        val body = JSONObject().put(
            "contents", JSONArray().put(
                JSONObject().put(
                    "parts", JSONArray().put(JSONObject().put("text", prompt))
                )
            )
        )
        val request = object : JsonObjectRequest(
            Method.POST, ENDPOINT, body,
            { response ->
                val text = response.optJSONArray("candidates")
                    ?.optJSONObject(0)?.optJSONObject("content")
                    ?.optJSONArray("parts")?.optJSONObject(0)?.optString("text")
                    .orEmpty().trim()
                if (text.isBlank()) onError("La IA no devolvió un resumen.")
                else onSuccess(text)
            },
            { error ->
                val status = error.networkResponse?.statusCode
                onError(
                    when (status) {
                        400, 401, 403 -> "La API key no es válida o no tiene acceso a Gemini ($status)."
                        429 -> "Se alcanzó el límite de solicitudes de la API."
                        in 500..599 -> "Gemini no está disponible ahora ($status)."
                        else -> "No se pudo generar el resumen. Revisa tu conexión e intenta otra vez."
                    }
                )
            }
        ) {
            override fun getHeaders() = mapOf(
                "Content-Type" to "application/json",
                "x-goog-api-key" to apiKey
            )
        }
        request.retryPolicy = DefaultRetryPolicy(30000, 0, 1f)
        Volley.newRequestQueue(context.applicationContext).add(request)
    }
}
