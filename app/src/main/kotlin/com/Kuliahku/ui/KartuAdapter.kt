package com.Kuliahku.ui

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.Kuliahku.R
import com.google.android.material.button.MaterialButton

class KartuAdapter(
    private val bukaLink: (String) -> Unit
) : RecyclerView.Adapter<KartuAdapter.Holder>() {

    private var daftar: List<Kartu> = emptyList()

    fun ganti(daftarBaru: List<Kartu>) {
        daftar = daftarBaru
        notifyDataSetChanged()
    }

    class Holder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val ikon: ImageView = itemView.findViewById(R.id.kartu_ikon)
        val judul: TextView = itemView.findViewById(R.id.kartu_judul)
        val badge: TextView = itemView.findViewById(R.id.kartu_badge)
        val sub: TextView = itemView.findViewById(R.id.kartu_sub)
        val isi: TextView = itemView.findViewById(R.id.kartu_isi)
        val baris: View = itemView.findViewById(R.id.baris_tautan)
        val tombol: List<MaterialButton> = listOf(
            itemView.findViewById<MaterialButton>(R.id.tautan_1),
            itemView.findViewById<MaterialButton>(R.id.tautan_2),
            itemView.findViewById<MaterialButton>(R.id.tautan_3)
        )
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Holder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_kartu, parent, false)
        return Holder(view)
    }

    override fun getItemCount(): Int = daftar.size

    override fun onBindViewHolder(holder: Holder, position: Int) {
        val item = daftar[position]

        val konteks = holder.itemView.context
        val warna = if (item.warna != 0) item.warna else Warna.untuk(item.judul)

        holder.judul.text = item.judul
        holder.sub.text = item.sub

        if (item.ikon != 0) {
            holder.ikon.visibility = View.VISIBLE
            holder.ikon.background = Warna.kotak(konteks, warna, 12)
            holder.ikon.setImageResource(item.ikon)
            holder.ikon.setColorFilter(warna)
        } else {
            holder.ikon.visibility = View.GONE
        }

        holder.badge.background = Warna.kotak(konteks, warna, 8)
        holder.badge.setTextColor(warna)

        aturTeks(holder.badge, item.badge)
        aturTeks(holder.isi, item.isi)
        aturTeks(holder.sub, item.sub)

        holder.baris.visibility = if (item.tautan.isEmpty()) View.GONE else View.VISIBLE
        for (i in holder.tombol.indices) {
            val tombol = holder.tombol[i]
            if (i < item.tautan.size) {
                val tautan = item.tautan[i]
                tombol.visibility = View.VISIBLE
                tombol.text = tautan.label
                if (tautan.ikon != 0) tombol.setIconResource(tautan.ikon)
                tombol.setOnClickListener { bukaLink(tautan.alamat) }
            } else {
                tombol.visibility = View.GONE
                tombol.setOnClickListener(null)
            }
        }
    }

    private fun aturTeks(tampilan: TextView, teks: String) {
        if (teks.isBlank()) {
            tampilan.visibility = View.GONE
        } else {
            tampilan.visibility = View.VISIBLE
            tampilan.text = teks
        }
    }
}
