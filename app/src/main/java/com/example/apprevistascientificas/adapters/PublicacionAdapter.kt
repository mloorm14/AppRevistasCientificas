package com.example.apprevistascientificas.adapters

import android.content.Intent
import android.net.Uri
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import android.widget.Toast
import androidx.core.text.HtmlCompat
import androidx.recyclerview.widget.RecyclerView
import com.example.apprevistascientificas.HtmlActivity
import com.example.apprevistascientificas.R
import com.example.apprevistascientificas.models.Enlaces
import com.example.apprevistascientificas.models.Publicacion
import com.google.android.material.button.MaterialButton

class PublicacionAdapter(
    private val datos: List<Publicacion>,
    private val alResumir: (Publicacion) -> Unit,
    private val alConfigurarApiKey: () -> Unit
) : RecyclerView.Adapter<PublicacionAdapter.Holder>() {
    class Holder(view: View) : RecyclerView.ViewHolder(view) {
        val seccion: TextView = view.findViewById(R.id.seccion)
        val titulo: TextView = view.findViewById(R.id.titulo)
        val autores: TextView = view.findViewById(R.id.autores)
        val fecha: TextView = view.findViewById(R.id.fecha)
        val doi: TextView = view.findViewById(R.id.doi)
        val pdf: MaterialButton = view.findViewById(R.id.pdf)
        val html: MaterialButton = view.findViewById(R.id.html)
        val resumen: MaterialButton = view.findViewById(R.id.resumen)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) = Holder(
        LayoutInflater.from(parent.context).inflate(R.layout.item_pub, parent, false)
    )

    override fun getItemCount() = datos.size

    override fun onBindViewHolder(holder: Holder, position: Int) {
        val publicacion = datos[position]
        val tituloLimpio = HtmlCompat.fromHtml(
            publicacion.titulo, HtmlCompat.FROM_HTML_MODE_LEGACY
        ).toString().trim()

        holder.seccion.text = publicacion.seccion.ifBlank { "Artículo" }
        holder.titulo.text = tituloLimpio
        holder.autores.text = publicacion.autores.ifBlank { "Autoría no disponible" }
        holder.fecha.text = publicacion.fecha
        holder.fecha.visibility = if (publicacion.fecha.isBlank()) View.GONE else View.VISIBLE
        holder.doi.text = publicacion.doi
        holder.doi.visibility = if (publicacion.doi.isBlank()) View.GONE else View.VISIBLE

        holder.pdf.isEnabled = Enlaces.seguro(publicacion.pdf)
        holder.html.isEnabled = Enlaces.seguro(publicacion.html)
        holder.resumen.isEnabled = publicacion.resumen.isNotBlank()

        holder.pdf.setOnClickListener { abrirExterno(it, publicacion.pdf) }
        holder.html.setOnClickListener { abrirHtmlInterno(it, tituloLimpio, publicacion.html) }
        holder.resumen.setOnClickListener { alResumir(publicacion) }
        holder.resumen.setOnLongClickListener {
            alConfigurarApiKey()
            true
        }
    }

    private fun abrirHtmlInterno(view: View, titulo: String, url: String) {
        if (!Enlaces.seguro(url)) return
        val intent = Intent(view.context, HtmlActivity::class.java).apply {
            putExtra("titulo", titulo)
            putExtra("url", url)
        }
        view.context.startActivity(intent)
    }

    private fun abrirExterno(view: View, url: String) {
        if (!Enlaces.seguro(url)) return
        runCatching {
            view.context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
        }.onFailure {
            Toast.makeText(
                view.context,
                "No se encontró una aplicación para abrir el PDF",
                Toast.LENGTH_SHORT
            ).show()
        }
    }
}
