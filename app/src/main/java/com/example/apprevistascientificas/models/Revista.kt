package com.example.apprevistascientificas.models
import org.json.JSONObject
data class Revista(
    val id: String, val nombre: String, val sigla: String,
    val portada: String, val descripcion: String
) {
    companion object {
        fun desde(j: JSONObject) = Revista(
            j.optString("journal_id"), j.optString("name"),
            j.optString("abbreviation"), j.optString("portada"),
            j.optString("description")
        )
    }
}
