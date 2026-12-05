package com.Kuliahku.ui

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.Kuliahku.R
import com.Kuliahku.data.Jadwal

class JadwalAdapter : RecyclerView.Adapter<JadwalAdapter.Holder>() {

    private var daftar: List<Jadwal> = emptyList()
    private var hariIni: Int = 0

    fun ganti(daftarBaru: List<Jadwal>, hariSekarang: Int) {
        daftar = daftarBaru
        hariIni = hariSekarang
        notifyDataSetChanged()
    }

    class Holder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val matkul: TextView = itemView.findViewById(R.id.teks_matkul)
        val badge: TextView = itemView.findViewById(R.id.teks_badge)
        val waktu: TextView = itemView.findViewById(R.id.teks_waktu)
        val dosen: TextView = itemView.findViewById(R.id.teks_dosen)
        val ruang: TextView = itemView.findViewById(R.id.teks_ruang)
        val keterangan: TextView = itemView.findViewById(R.id.teks_ket)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Holder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_jadwal, parent, false)
        return Holder(view)
    }

    override fun getItemCount(): Int = daftar.size

    override fun onBindViewHolder(holder: Holder, position: Int) {
        val item = daftar[position]
        val konteks = holder.itemView.context
        val namaHari = konteks.resources.getStringArray(R.array.hari_nama)[item.hari - 1]

        holder.matkul.text = item.matkul
        holder.badge.visibility = if (item.hari == hariIni) View.VISIBLE else View.GONE
        holder.waktu.text = konteks.getString(R.string.format_waktu, namaHari, item.mulai, item.selesai)
        holder.dosen.text = konteks.getString(R.string.format_dosen, item.dosen)
        holder.ruang.text = konteks.getString(R.string.format_ruang, item.ruangan)

        if (item.keterangan.isBlank()) {
            holder.keterangan.visibility = View.GONE
        } else {
            holder.keterangan.visibility = View.VISIBLE
            holder.keterangan.text = item.keterangan
        }
    }
}
