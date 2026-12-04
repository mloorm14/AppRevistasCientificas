package com.example.apprevistascientificas.api
import android.content.Context
import com.android.volley.*
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley
import org.json.JSONArray
object Api {
    private const val BASE = "https://revistas.uteq.edu.ec/ws/"
    private var cola: RequestQueue? = null
    private fun queue(c: Context) = cola ?: Volley.newRequestQueue(
        c.applicationContext
    ).also { cola = it }
    fun get(c: Context, tag: Any, ruta: String,
            ok: (JSONArray) -> Unit, fallo: (String) -> Unit) {
        val req = StringRequest(Request.Method.GET, BASE + ruta,
            { texto ->
                try { ok(JSONArray(texto.removePrefix("\uFEFF").trim())) }
                catch (e: Exception) { fallo("Respuesta JSON no válida") }
            }, { error -> fallo(mensaje(error)) })
        req.tag = tag
        req.retryPolicy = DefaultRetryPolicy(12000, 1, 1f)
        queue(c).add(req)
    }
    fun cancelar(c: Context, tag: Any) { queue(c).cancelAll(tag) }
    private fun mensaje(e: VolleyError): String = when (e) {
        is TimeoutError -> "Tiempo de espera agotado"
        is NoConnectionError -> "Sin conexión a Internet"
        is AuthFailureError -> "Acceso denegado (401/403)"
        is ServerError -> "Error del servidor: ${e.networkResponse?.statusCode ?: 500}"
        is ParseError -> "Respuesta no compatible"
        else -> "No se pudo consultar el servicio"
    }
}