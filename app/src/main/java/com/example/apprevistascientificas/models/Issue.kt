package com.example.apprevistascientificas.models

import org.json.JSONObject

data class Issue(
    val id: String,
    val titulo: String,
    val volumen: String,
    val numero: String,
    val anio: String,
    val fecha: String,
    val doi: String,
    val portada: String
) {
    val tituloVisible: String
        get() = titulo.trim().ifBlank { "Vol. $volumen · Núm. $numero ($anio)" }

    val fechaVisible: String
        get() = fecha.trim().substringBefore(" ")

    companion object {
        fun desde(j: JSONObject) = Issue(
            j.optString("issue_id").trim(),
            j.optString("title").trim(),
            j.optString("volume").trim(),
            j.optString("number").trim(),
            j.optString("year").trim(),
            j.optString("date_published").trim(),
            j.optString("doi").trim(),
            j.optString("cover").trim()
        )
    }
}
