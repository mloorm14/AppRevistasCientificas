package com.example.apprevistascientificas

import android.graphics.Color
import android.view.View
import android.widget.ImageButton
import android.widget.TextView
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

fun AppCompatActivity.configurarBarrasSistema() {
    enableEdgeToEdge(
        statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
        navigationBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
    )
    WindowCompat.getInsetsController(window, window.decorView).apply {
        isAppearanceLightStatusBars = false
        isAppearanceLightNavigationBars = true
    }
}

fun AppCompatActivity.aplicarInsetsBarraSuperior(barra: View, contenidoInferior: View) {
    val topBase = barra.paddingTop
    val bottomBase = contenidoInferior.paddingBottom
    val leftBase = contenidoInferior.paddingLeft
    val rightBase = contenidoInferior.paddingRight
    ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.raiz)) { _, insets ->
        val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
        barra.setPadding(barra.paddingLeft, topBase + bars.top, barra.paddingRight, barra.paddingBottom)
        contenidoInferior.setPadding(
            leftBase + bars.left,
            contenidoInferior.paddingTop,
            rightBase + bars.right,
            bottomBase + bars.bottom
        )
        insets
    }
}

fun AppCompatActivity.configurarLista(
    titulo: String,
    adaptador: RecyclerView.Adapter<*>,
    mostrarVolver: Boolean = false,
    recargar: () -> Unit
) {
    configurarBarrasSistema()
    setContentView(R.layout.activity_lista)
    findViewById<TextView>(R.id.encabezado).text = titulo
    findViewById<ImageButton>(R.id.volver).apply {
        visibility = if (mostrarVolver) View.VISIBLE else View.GONE
        setOnClickListener { onBackPressedDispatcher.onBackPressed() }
    }
    findViewById<TextView>(R.id.estado).setOnClickListener { recargar() }
    val lista = findViewById<RecyclerView>(R.id.lista).apply {
        layoutManager = LinearLayoutManager(this@configurarLista)
        adapter = adaptador
    }
    aplicarInsetsBarraSuperior(findViewById(R.id.barra_superior), lista)
}
