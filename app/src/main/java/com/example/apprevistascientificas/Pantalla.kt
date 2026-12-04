package com.example.apprevistascientificas
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
fun AppCompatActivity.configurarLista(
    titulo: String, adaptador: RecyclerView.Adapter<*>, recargar: () -> Unit
) {
    setContentView(R.layout.activity_lista)
    findViewById<TextView>(R.id.encabezado).text = titulo
    findViewById<TextView>(R.id.estado).setOnClickListener { recargar() }
    findViewById<RecyclerView>(R.id.lista).apply {
        layoutManager = LinearLayoutManager(this@configurarLista)
        adapter = adaptador
    }
    ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.raiz)) { v, w ->
        val i = w.getInsets(WindowInsetsCompat.Type.systemBars())
        v.setPadding(i.left, i.top, i.right, i.bottom)
        w
    }
}
