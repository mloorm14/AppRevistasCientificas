package com.example.apprevistascientificas

import android.app.AlertDialog
import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.text.InputType
import android.view.ViewGroup
import android.widget.CheckBox
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.example.apprevistascientificas.adapters.PublicacionAdapter
import com.example.apprevistascientificas.ai.ApiKeyStore
import com.example.apprevistascientificas.ai.GeminiSummary
import com.example.apprevistascientificas.api.Api
import com.example.apprevistascientificas.models.Publicacion
import java.net.URLEncoder
import java.util.Locale

class PubsActivity : AppCompatActivity(), TextToSpeech.OnInitListener {
    private val datos = mutableListOf<Publicacion>()
    private lateinit var adaptador: PublicacionAdapter
    private var tts: TextToSpeech? = null
    private var vozDisponible = false
    private val tag = Any()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        tts = TextToSpeech(this, this)
        adaptador = PublicacionAdapter(
            datos,
            alResumir = ::resumir,
            alConfigurarApiKey = { configurarApiKey() }
        )
        configurarLista(intent.getStringExtra("titulo") ?: "Artículos", adaptador) { cargar() }
        cargar()
    }

    override fun onInit(status: Int) {
        vozDisponible = status == TextToSpeech.SUCCESS &&
            (tts?.setLanguage(Locale("es", "EC")) ?: TextToSpeech.LANG_MISSING_DATA) >=
            TextToSpeech.LANG_AVAILABLE
    }

    private fun cargar() {
        val estado = findViewById<TextView>(R.id.estado)
        estado.text = "Cargando artículos…"
        Api.cancelar(this, tag)
        val issueId = URLEncoder.encode(
            intent.getStringExtra("issue_id").orEmpty(), Charsets.UTF_8.name()
        )
        Api.get(this, tag, "pubs.php?i_id=$issueId", { arr ->
            datos.clear()
            for (index in 0 until arr.length()) {
                arr.optJSONObject(index)?.let { datos.add(Publicacion.desde(it)) }
            }
            adaptador.notifyDataSetChanged()
            estado.text = if (datos.isEmpty()) "No hay artículos · Toca para actualizar"
            else "${datos.size} artículos · Toca para actualizar"
        }, { estado.text = "$it · Toca para reintentar" })
    }

    private fun resumir(publicacion: Publicacion) {
        val apiKey = ApiKeyStore.read(this)
        if (apiKey.isNullOrBlank()) {
            configurarApiKey { guardar, key ->
                if (guardar) ApiKeyStore.save(this, key)
                generarResumen(publicacion, key)
            }
        } else {
            generarResumen(publicacion, apiKey)
        }
    }

    private fun configurarApiKey(alCompletar: ((Boolean, String) -> Unit)? = null) {
        val input = EditText(this).apply {
            hint = "API key de Google AI Studio"
            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD
            setSingleLine(true)
        }
        val recordar = CheckBox(this).apply {
            text = "Guardar cifrada en este dispositivo"
            isChecked = true
        }
        val contenedor = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(24, 8, 24, 0)
            addView(input, LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
            ))
            addView(recordar)
        }
        val dialogo = AlertDialog.Builder(this)
            .setTitle("Configurar resumen con IA")
            .setMessage("Pega tu propia API key de Gemini. La clave se envía a Google para generar el resumen.")
            .setView(contenedor)
            .setNegativeButton("Cancelar", null)
            .setPositiveButton("Continuar", null)
            .create()
        dialogo.setOnShowListener {
            dialogo.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
                val key = input.text?.toString()?.trim().orEmpty()
                if (key.isBlank()) {
                    input.error = "Ingresa tu API key"
                    return@setOnClickListener
                }
                dialogo.dismiss()
                if (alCompletar != null) alCompletar(recordar.isChecked, key)
                else if (recordar.isChecked) ApiKeyStore.save(this, key)
            }
        }
        dialogo.show()
        if (ApiKeyStore.read(this) != null) {
            dialogo.setButton(AlertDialog.BUTTON_NEUTRAL, "Eliminar clave") { _, _ ->
                ApiKeyStore.remove(this)
            }
        }
    }

    private fun generarResumen(publicacion: Publicacion, apiKey: String) {
        val cargando = AlertDialog.Builder(this)
            .setMessage("Generando resumen…")
            .setCancelable(false)
            .create()
        cargando.show()
        GeminiSummary.summarize(this, apiKey, publicacion, { resumen ->
            if (isFinishing || isDestroyed) return@summarize
            cargando.dismiss()
            AlertDialog.Builder(this)
                .setTitle("Resumen con IA")
                .setMessage(resumen)
                .setNegativeButton("Cerrar", null)
                .setPositiveButton(if (vozDisponible) "Escuchar resumen" else "Voz no disponible") { _, _ ->
                    if (vozDisponible) tts?.speak(resumen, TextToSpeech.QUEUE_FLUSH, null, "resumen_articulo")
                }
                .show()
        }, { error ->
            if (isFinishing || isDestroyed) return@summarize
            cargando.dismiss()
            AlertDialog.Builder(this)
                .setTitle("No se pudo generar el resumen")
                .setMessage(error)
                .setPositiveButton("Aceptar", null)
                .setNeutralButton("Cambiar API key") { _, _ -> configurarApiKey() }
                .show()
        })
    }

    override fun onDestroy() {
        Api.cancelar(this, tag)
        tts?.stop()
        tts?.shutdown()
        super.onDestroy()
    }
}
