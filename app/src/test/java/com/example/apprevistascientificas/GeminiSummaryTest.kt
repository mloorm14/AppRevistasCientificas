package com.example.apprevistascientificas

import com.example.apprevistascientificas.ai.GeminiSummary
import com.example.apprevistascientificas.models.Publicacion
import org.junit.Assert.assertTrue
import org.junit.Test

class GeminiSummaryTest {
    @Test
    fun buildPrompt_includesTitleAndAbstract() {
        val article = Publicacion(
            titulo = "Redes 5G en Portoviejo",
            seccion = "Artículos",
            autores = "Autor Prueba",
            fecha = "2026-07-09",
            doi = "http://doi.org/10.18779/ingenio.v9i2.1215",
            resumen = "<p>Objetivo del estudio</p>",
            pdf = "",
            html = ""
        )

        val prompt = GeminiSummary.buildPrompt(article, "Objetivo del estudio")

        assertTrue(prompt.contains("Redes 5G en Portoviejo"))
        assertTrue(prompt.contains("Objetivo del estudio"))
        assertTrue(prompt.contains("cuatro puntos breves"))
    }

    @Test
    fun mapHttpError_handlesCommonStatusCodes() {
        assertTrue(GeminiSummary.mapHttpError(401).contains("API key"))
        assertTrue(GeminiSummary.mapHttpError(403).contains("API key"))
        assertTrue(GeminiSummary.mapHttpError(404).contains("404"))
        assertTrue(GeminiSummary.mapHttpError(429).contains("límite"))
        assertTrue(GeminiSummary.mapHttpError(503).contains("503"))
        assertTrue(GeminiSummary.mapHttpError(null).contains("conexión"))
    }
}
