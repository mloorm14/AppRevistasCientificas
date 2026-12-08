package com.example.apprevistascientificas.models

import org.json.JSONObject

data class Revista(
    val id: String,
    val nombre: String,
    val sigla: String,
    val portada: String,
    val descripcion: String
) {
    companion object {
        fun desde(j: JSONObject) = Revista(
            j.optString("journal_id").trim(),
            j.optString("name").trim(),
            j.optString("abbreviation").trim(),
            j.optString("portada").trim(),
            j.optString("description").trim()
        )
    }
}
