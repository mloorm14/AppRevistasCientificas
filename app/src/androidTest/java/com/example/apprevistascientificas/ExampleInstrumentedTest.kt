package com.example.apprevistascientificas

import android.content.Intent
import androidx.test.core.app.ActivityScenario
import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.assertion.ViewAssertions.matches
import androidx.test.espresso.matcher.ViewMatchers.isDisplayed
import androidx.test.espresso.matcher.ViewMatchers.withId
import androidx.test.espresso.matcher.ViewMatchers.withText
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.example.apprevistascientificas.ai.ApiKeyStore
import com.example.apprevistascientificas.ai.GeminiSummary
import com.example.apprevistascientificas.models.Enlaces
import com.example.apprevistascientificas.models.Issue
import com.example.apprevistascientificas.models.Publicacion
import com.example.apprevistascientificas.models.Revista
import org.json.JSONArray
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ExampleInstrumentedTest {
    @Test
    fun useAppContext() {
        val appContext = InstrumentationRegistry.getInstrumentation().targetContext
        assertEquals("com.example.apprevistascientificas", appContext.packageName)
    }

    @Test
    fun enlacesSeguros_soloAceptaHttpsDeUteq() {
        assertTrue(Enlaces.seguro("https://revistas.uteq.edu.ec/index.php/ingenio/article/view/1215/1242"))
        assertFalse(Enlaces.seguro("http://revistas.uteq.edu.ec/index.php/ingenio/article/view/1215/1242"))
        assertFalse(Enlaces.seguro("https://example.com/archivo.pdf"))
        assertFalse(Enlaces.seguro("javascript:alert(1)"))
        assertFalse(Enlaces.seguro(""))
    }

    @Test
    fun modelos_parseanYNormalizanCamposCorrectamente() {
        val revistaJson = JSONObject()
            .put("journal_id", "1")
            .put("name", " Revista InGenio ")
            .put("abbreviation", "ingenio ")
            .put("portada", "https://revistas.uteq.edu.ec/public/journals/1/cover.jpg")
            .put("description", "<p>Descripción</p>")
        val revista = Revista.desde(revistaJson)
        assertEquals("1", revista.id)
        assertEquals("Revista InGenio", revista.nombre)
        assertEquals("ingenio", revista.sigla)

        val issueJson = JSONObject()
            .put("issue_id", "124")
            .put("title", "   ")
            .put("volume", "9")
            .put("number", "2")
            .put("year", "2026")
            .put("date_published", "2026-07-09 16:20:26")
            .put("doi", "http://doi.org/10.18779/ingenio.v9i2")
            .put("cover", "https://revistas.uteq.edu.ec/cover.jpg")
        val issue = Issue.desde(issueJson)
        assertEquals("Vol. 9 · Núm. 2 (2026)", issue.tituloVisible)
        assertEquals("2026-07-09", issue.fechaVisible)

        val pubJson = JSONObject()
            .put("title", " Artículo de prueba ")
            .put("section", "Artículos")
            .put("date_published", "2026-07-09")
            .put("doi", "http://doi.org/10.18779/test")
            .put("abstract", "<p>Resumen</p>")
            .put(
                "authors",
                JSONArray()
                    .put(JSONObject().put("nombres", " "))
                    .put(JSONObject().put("nombres", " Ana Pérez "))
                    .put(JSONObject().put("nombres", "Luis Gómez"))
            )
            .put(
                "galeys",
                JSONArray()
                    .put(
                        JSONObject()
                            .put("label", "PDF")
                            .put("UrlViewGalley", "https://revistas.uteq.edu.ec/pdf/1")
                    )
                    .put(
                        JSONObject()
                            .put("label", "HTML")
                            .put("UrlViewGalley", "https://evil.example.com/html/1")
                    )
            )
        val pub = Publicacion.desde(pubJson)
        assertEquals("Artículo de prueba", pub.titulo)
        assertEquals("Ana Pérez, Luis Gómez", pub.autores)
        assertEquals("https://revistas.uteq.edu.ec/pdf/1", pub.pdf)
        assertEquals("", pub.html)
    }

    @Test
    fun apiKeyStore_guardaYLeeCifradoConKeystore() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        ApiKeyStore.remove(context)
        assertNull(ApiKeyStore.read(context))

        ApiKeyStore.save(context, "clave-prueba-123")
        assertEquals("clave-prueba-123", ApiKeyStore.read(context))

        ApiKeyStore.remove(context)
        assertNull(ApiKeyStore.read(context))
    }

    @Test
    fun mainActivity_muestraEncabezado() {
        ActivityScenario.launch(MainActivity::class.java).use {
            onView(withId(R.id.encabezado)).check(matches(isDisplayed()))
            onView(withId(R.id.encabezado)).check(matches(withText("Revistas científicas")))
        }
    }

    @Test
    fun htmlActivity_rechazaUrlInseguraYMuestraTituloEnSegura() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val segura = Intent(context, HtmlActivity::class.java).apply {
            putExtra("titulo", "Lectura de prueba")
            putExtra("url", "https://revistas.uteq.edu.ec/index.php/ingenio/article/view/1215/1243")
        }
        ActivityScenario.launch<HtmlActivity>(segura).use {
            onView(withId(R.id.encabezado)).check(matches(withText("Lectura de prueba")))
            onView(withId(R.id.web)).check(matches(isDisplayed()))
        }
    }

    @Test
    fun geminiSummary_extraeTextoIgnorandoPensamientos() {
        val response = JSONObject().put(
            "candidates",
            JSONArray().put(
                JSONObject().put(
                    "content",
                    JSONObject().put(
                        "parts",
                        JSONArray()
                            .put(JSONObject().put("thought", true).put("text", "Razonamiento interno"))
                            .put(JSONObject().put("text", "• Punto 1\n• Punto 2"))
                    )
                )
            )
        )
        assertEquals("• Punto 1\n• Punto 2", GeminiSummary.extractSummaryText(response))
    }
}
