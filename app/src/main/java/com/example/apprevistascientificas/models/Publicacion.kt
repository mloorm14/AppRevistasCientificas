package com.example.apprevistascientificas.models

import org.json.JSONObject

data class Publicacion(
    val titulo: String,
    val seccion: String,
    val autores: String,
    val fecha: String,
    val doi: String,
    val resumen: String,
    val pdf: String,
    val html: String
) {
    companion object {
        fun desde(j: JSONObject): Publicacion {
            val lista = j.optJSONArray("authors")
            val autores = (0 until (lista?.length() ?: 0))
                .mapNotNull { lista?.optJSONObject(it)?.optString("nombres")?.trim() }
                .filter { it.isNotBlank() }
                .joinToString(", ")
            return Publicacion(
                j.optString("title").trim(),
                j.optString("section").trim(),
                autores,
                j.optString("date_published").trim(),
                j.optString("doi").trim(),
                j.optString("abstract").trim(),
                formato(j, "PDF"),
                formato(j, "HTML")
            )
        }

        private fun formato(j: JSONObject, tipo: String): String {
            val g = j.optJSONArray("galeys") ?: return ""
            for (i in 0 until g.length()) {
                val item = g.optJSONObject(i) ?: continue
                val url = item.optString("UrlViewGalley").trim()
                if (item.optString("label").equals(tipo, true) && Enlaces.seguro(url)) {
                    return url
                }
            }
            return ""
        }
    }
}
