package com.example.miagendaproyectoandroid
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
class ContactoAdapter(
    private var contactos: List<Contacto>,
    private val onContactoClick: (Contacto) -> Unit,
    private val onContactoLongClick: (Contacto, View) -> Unit
) : RecyclerView.Adapter<ContactoAdapter.ContactoViewHolder>() {
    class ContactoViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvNombre: TextView = itemView.findViewById(R.id.tvNombre)
        val tvTelefono: TextView = itemView.findViewById(R.id.tvTelefono)
        val tvCategoria: TextView = itemView.findViewById(R.id.tvCategoria)
    }
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ContactoViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_contacto, parent, false)
        return ContactoViewHolder(view)
    }
    override fun getItemCount(): Int = contactos.size
    override fun onBindViewHolder(holder: ContactoViewHolder, position: Int) {
        val contacto = contactos[position]
        holder.tvNombre.text = if (contacto.favorito) "★ ${contacto.nombre}" else contacto.nombre
        holder.tvTelefono.text = contacto.telefono
        holder.tvCategoria.text = contacto.categoria
        holder.itemView.setOnClickListener { onContactoClick(contacto) }
        holder.itemView.setOnLongClickListener {
            onContactoLongClick(contacto, holder.itemView)
            true
        }
    }
    fun actualizar(nuevaLista: List<Contacto>) {
        contactos = nuevaLista
        notifyDataSetChanged()
    }
}