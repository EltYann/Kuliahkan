package com.Kuliahku.ui

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.Kuliahku.R
import com.google.android.material.button.MaterialButton

class BarisAdmin(
    val judul: String,
    val sub: String,
    val aksi1: String,
    val aksi2: String
)

class AdminAdapter(
    private val klik: (Int, Int) -> Unit
) : RecyclerView.Adapter<AdminAdapter.Holder>() {

    private var daftar: List<BarisAdmin> = emptyList()

    fun ganti(baru: List<BarisAdmin>) {
        daftar = baru
        notifyDataSetChanged()
    }

    class Holder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val judul: TextView = itemView.findViewById(R.id.admin_judul)
        val sub: TextView = itemView.findViewById(R.id.admin_sub)
        val aksi1: MaterialButton = itemView.findViewById(R.id.admin_aksi_1)
        val aksi2: MaterialButton = itemView.findViewById(R.id.admin_aksi_2)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Holder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_admin, parent, false)
        return Holder(view)
    }

    override fun getItemCount(): Int = daftar.size

    override fun onBindViewHolder(holder: Holder, position: Int) {
        val item = daftar[position]
        holder.judul.text = item.judul
        holder.sub.text = item.sub
        pasang(holder.aksi1, item.aksi1, holder, 1)
        pasang(holder.aksi2, item.aksi2, holder, 2)
    }

    private fun pasang(tombol: MaterialButton, teks: String, holder: Holder, nomor: Int) {
        if (teks.isEmpty()) {
            tombol.visibility = View.GONE
            tombol.setOnClickListener(null)
            return
        }
        tombol.visibility = View.VISIBLE
        tombol.text = teks
        tombol.setOnClickListener {
            val posisi = holder.bindingAdapterPosition
            if (posisi != RecyclerView.NO_POSITION) klik(posisi, nomor)
        }
    }
}
