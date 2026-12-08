package com.example.apprevistascientificas.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.apprevistascientificas.R
import com.example.apprevistascientificas.models.Issue

class IssueAdapter(
    private val datos: List<Issue>,
    private val alSeleccionar: (Issue) -> Unit
) : RecyclerView.Adapter<IssueAdapter.Holder>() {
    class Holder(view: View) : RecyclerView.ViewHolder(view) {
        val titulo: TextView = view.findViewById(R.id.titulo)
        val meta: TextView = view.findViewById(R.id.meta)
        val fecha: TextView = view.findViewById(R.id.fecha)
        val doi: TextView = view.findViewById(R.id.doi)
        val portada: ImageView = view.findViewById(R.id.portada)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) = Holder(
        LayoutInflater.from(parent.context).inflate(R.layout.item_issue, parent, false)
    )

    override fun getItemCount() = datos.size

    override fun onBindViewHolder(holder: Holder, position: Int) {
        val issue = datos[position]
        holder.titulo.text = issue.tituloVisible
        holder.meta.text = "Vol. ${issue.volumen} · Núm. ${issue.numero} · ${issue.anio}"
        holder.fecha.text = issue.fechaVisible
        holder.fecha.visibility = if (issue.fechaVisible.isBlank()) View.GONE else View.VISIBLE
        holder.doi.text = issue.doi
        holder.doi.visibility = if (issue.doi.isBlank()) View.GONE else View.VISIBLE
        Glide.with(holder.portada).load(issue.portada)
            .placeholder(android.R.drawable.ic_menu_gallery)
            .error(android.R.drawable.ic_menu_gallery)
            .into(holder.portada)
        holder.itemView.setOnClickListener { alSeleccionar(issue) }
    }
}
