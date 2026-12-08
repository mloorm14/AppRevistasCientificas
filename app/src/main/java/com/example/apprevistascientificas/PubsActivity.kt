package com.example.apprevistascientificas

import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.text.InputType
import android.view.ViewGroup
import android.widget.CheckBox
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.example.apprevistascientificas.adapters.PublicacionAdapter
import com.example.apprevistascientificas.ai.ApiKeyStore
import com.example.apprevistascientificas.ai.GeminiSummary
import com.example.apprevistascientificas.api.Api
import com.example.apprevistascientificas.models.Publicacion
import com.google.android.material.dialog.MaterialAlertDialogBuilder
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
        val titulo = intent.getStringExtra("titulo")?.takeIf { it.isNotBlank() } ?: "Artículos"
        configurarLista(titulo, adaptador, mostrarVolver = true) { cargar() }
        cargar()
    }

    override fun onInit(status: Int) {
        if (status != TextToSpeech.SUCCESS) {
            vozDisponible = false
            return
        }
        val candidatos = listOf(
            Locale.forLanguageTag("es-EC"),
            Locale.forLanguageTag("es-ES"),
            Locale.forLanguageTag("es")
        )
        vozDisponible = candidatos.any { locale ->
            val resultado = tts?.setLanguage(locale) ?: TextToSpeech.LANG_MISSING_DATA
            resultado != TextToSpeech.LANG_MISSING_DATA &&
                resultado != TextToSpeech.LANG_NOT_SUPPORTED
        }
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
        val dp = resources.displayMetrics.density
        val padH = (24 * dp).toInt()
        val padTop = (8 * dp).toInt()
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
            setPadding(padH, padTop, padH, 0)
            addView(
                input,
                LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
                )
            )
            addView(recordar)
        }
        val builder = MaterialAlertDialogBuilder(this)
            .setTitle("Configurar resumen con IA")
            .setMessage("Pega tu propia API key de Gemini. La clave se envía a Google para generar el resumen.")
            .setView(contenedor)
            .setNegativeButton("Cancelar", null)
            .setPositiveButton("Continuar", null)

        if (ApiKeyStore.read(this) != null) {
            builder.setNeutralButton("Eliminar clave") { _, _ ->
                ApiKeyStore.remove(this)
                Toast.makeText(this, "API key eliminada", Toast.LENGTH_SHORT).show()
            }
        }

        val dialogo = builder.create()
        dialogo.setOnShowListener {
            dialogo.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
                val key = input.text?.toString()?.trim().orEmpty()
                if (key.isBlank()) {
                    input.error = "Ingresa tu API key"
                    return@setOnClickListener
                }
                dialogo.dismiss()
                if (alCompletar != null) {
                    alCompletar(recordar.isChecked, key)
                } else {
                    if (recordar.isChecked) ApiKeyStore.save(this, key)
                    Toast.makeText(this, "API key configurada", Toast.LENGTH_SHORT).show()
                }
            }
        }
        dialogo.show()
    }

    private fun generarResumen(publicacion: Publicacion, apiKey: String) {
        val cargando = MaterialAlertDialogBuilder(this)
            .setMessage("Generando resumen con Gemini…")
            .setCancelable(false)
            .create()
        cargando.show()
        GeminiSummary.summarize(this, tag, apiKey, publicacion, { resumen ->
            if (isFinishing || isDestroyed) return@summarize
            cargando.dismiss()
            mostrarResumen(resumen)
        }, { error ->
            if (isFinishing || isDestroyed) return@summarize
            cargando.dismiss()
            MaterialAlertDialogBuilder(this)
                .setTitle("No se pudo generar el resumen")
                .setMessage(error)
                .setPositiveButton("Aceptar", null)
                .setNeutralButton("Cambiar API key") { _, _ -> configurarApiKey() }
                .show()
        })
    }

    private fun mostrarResumen(resumen: String) {
        val builder = MaterialAlertDialogBuilder(this)
            .setTitle("Resumen con IA")
            .setMessage(resumen)
            .setNegativeButton("Cerrar", null)

        if (vozDisponible) {
            builder.setPositiveButton("Escuchar resumen", null)
        } else {
            builder.setNeutralButton("Voz no disponible") { _, _ ->
                Toast.makeText(
                    this,
                    "No hay síntesis de voz en español disponible en este dispositivo",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }

        val dialogo = builder.create()
        dialogo.setOnDismissListener { tts?.stop() }
        if (vozDisponible) {
            dialogo.setOnShowListener {
                val botonVoz = dialogo.getButton(AlertDialog.BUTTON_POSITIVE)
                var leyendo = false
                tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                    override fun onStart(utteranceId: String?) {}
                    override fun onDone(utteranceId: String?) {
                        runOnUiThread {
                            leyendo = false
                            botonVoz.text = "Escuchar resumen"
                        }
                    }

                    @Deprecated("Deprecated in Java")
                    override fun onError(utteranceId: String?) {
                        runOnUiThread {
                            leyendo = false
                            botonVoz.text = "Escuchar resumen"
                        }
                    }
                })
                botonVoz.setOnClickListener {
                    if (leyendo) {
                        tts?.stop()
                        leyendo = false
                        botonVoz.text = "Escuchar resumen"
                    } else {
                        val iniciado = tts?.speak(
                            resumen,
                            TextToSpeech.QUEUE_FLUSH,
                            null,
                            "resumen_articulo"
                        ) == TextToSpeech.SUCCESS
                        if (iniciado) {
                            leyendo = true
                            botonVoz.text = "Detener lectura"
                        }
                    }
                }
            }
        }
        dialogo.show()
    }

    override fun onDestroy() {
        Api.cancelar(this, tag)
        GeminiSummary.cancel(this, tag)
        tts?.stop()
        tts?.shutdown()
        super.onDestroy()
    }
}
