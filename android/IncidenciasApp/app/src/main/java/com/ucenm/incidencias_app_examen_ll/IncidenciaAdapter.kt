package com.ucenm.incidencias_app_examen_ll

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.ucenm.incidencias_app_examen_ll.databinding.ItemIncidenciaBinding
import com.ucenm.incidencias_app_examen_ll.network.IncidenciaDto

class IncidenciaAdapter(
    private var items: List<IncidenciaDto>,
    private val onEditClick: (IncidenciaDto) -> Unit,
    private val onStatusClick: (IncidenciaDto) -> Unit,
    private val onDeleteClick: (IncidenciaDto) -> Unit
) : RecyclerView.Adapter<IncidenciaAdapter.ViewHolder>() {

    inner class ViewHolder(val binding: ItemIncidenciaBinding) : RecyclerView.ViewHolder(binding.root)

    fun submitList(newItems: List<IncidenciaDto>) {
        items = newItems
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        val binding = ItemIncidenciaBinding.inflate(inflater, parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = items[position]
        with(holder.binding) {
            tvItemTitulo.text = item.titulo.orEmpty()
            tvItemDescripcion.text = item.descripcion.orEmpty()
            tvItemEstado.text = "Estado: ${item.estado.orEmpty()}"

            btnEditarItem.setOnClickListener { onEditClick(item) }
            btnEstadoItem.setOnClickListener { onStatusClick(item) }
            btnEliminarItem.setOnClickListener { onDeleteClick(item) }
        }
    }

    override fun getItemCount(): Int = items.size
}
