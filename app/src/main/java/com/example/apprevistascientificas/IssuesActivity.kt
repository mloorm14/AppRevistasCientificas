package com.example.apprevistascientificas

import android.content.Intent
import android.os.Bundle
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.example.apprevistascientificas.adapters.IssueAdapter
import com.example.apprevistascientificas.api.Api
import com.example.apprevistascientificas.models.Issue
import java.net.URLEncoder

class IssuesActivity : AppCompatActivity() {
    private val datos = mutableListOf<Issue>()
    private lateinit var adaptador: IssueAdapter
    private val tag = Any()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        adaptador = IssueAdapter(datos) { issue ->
            startActivity(Intent(this, PubsActivity::class.java).apply {
                putExtra("issue_id", issue.id)
                putExtra("titulo", issue.tituloVisible)
            })
        }
        configurarLista(
            intent.getStringExtra("titulo") ?: "Ediciones",
            adaptador,
            mostrarVolver = true
        ) { cargar() }
        cargar()
    }

    private fun cargar() {
        val estado = findViewById<TextView>(R.id.estado)
        estado.text = "Cargando ediciones…"
        Api.cancelar(this, tag)
        val journalId = intent.getStringExtra("journal_id").orEmpty()
        val encoded = URLEncoder.encode(journalId, Charsets.UTF_8.name())
        Api.get(this, tag, "issues.php?j_id=$encoded", { arr ->
            datos.clear()
            for (index in 0 until arr.length()) {
                arr.optJSONObject(index)?.let { datos.add(Issue.desde(it)) }
            }
            adaptador.notifyDataSetChanged()
            estado.text = if (datos.isEmpty()) "No hay ediciones · Toca para actualizar"
            else "${datos.size} ediciones · Toca para actualizar"
        }, { estado.text = "$it · Toca para reintentar" })
    }

    override fun onDestroy() {
        Api.cancelar(this, tag)
        super.onDestroy()
    }
}
