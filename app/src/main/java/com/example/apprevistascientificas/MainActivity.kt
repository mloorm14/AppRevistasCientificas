package com.example.apprevistascientificas

import android.os.Bundle
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.apprevistascientificas.adapters.RevistaAdapter
import com.example.apprevistascientificas.api.Api
import com.example.apprevistascientificas.models.Revista

class MainActivity : AppCompatActivity() {
    private val datos = mutableListOf<Revista>()
    private val adaptador = RevistaAdapter(datos)
    override fun onCreate(b: Bundle?) {
        super.onCreate(b)
        configurarLista("Revistas científicas", adaptador) { cargar() }
        cargar()
    }
    private fun cargar() {
        val estado = findViewById<TextView>(R.id.estado)
        estado.text = "Cargando revistas…"
        Api.cancelar(this, this)
        Api.get(this, this, "journals.php", { arr ->
            datos.clear()
            for (i in 0 until arr.length())
                arr.optJSONObject(i)?.let { datos.add(Revista.desde(it)) }
            adaptador.notifyDataSetChanged()
            estado.text = if (datos.isEmpty()) "Sin revistas · Tocar para actualizar"
            else "${datos.size} revistas · Tocar para actualizar"
        }, { estado.text = "$it · Tocar para reintentar" })
    }
    override fun onDestroy() {
        Api.cancelar(this, this)
        super.onDestroy()
    }
}