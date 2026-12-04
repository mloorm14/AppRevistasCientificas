package com.example.apprevistascientificas.models
import org.json.JSONObject
data class Issue(
    val id: String, val titulo: String, val volumen: String,
    val numero: String, val anio: String, val fecha: String,
    val doi: String, val portada: String
) {
    companion object {
        fun desde(j: JSONObject) = Issue(
            j.optString("issue_id"), j.optString("title"),
            j.optString("volume"), j.optString("number"),
            j.optString("year"), j.optString("date_published"),
            j.optString("doi"), j.optString("cover")
        )
    }
}