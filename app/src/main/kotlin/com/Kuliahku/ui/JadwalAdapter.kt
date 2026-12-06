package com.Kuliahku.ui

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.content.res.ColorStateList
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.Kuliahku.R
import com.Kuliahku.data.Jadwal
import com.google.android.material.card.MaterialCardView

class JadwalAdapter : RecyclerView.Adapter<JadwalAdapter.Holder>() {

    private var daftar: List<Jadwal> = emptyList()
    private var hariIni: Int = 0

    fun ganti(daftarBaru: List<Jadwal>, hariSekarang: Int) {
        daftar = daftarBaru
        hariIni = hariSekarang
        notifyDataSetChanged()
    }

    class Holder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val kartu: MaterialCardView = itemView.findViewById(R.id.kartu_jadwal)
        val strokeAsli: ColorStateList? = kartu.strokeColorStateList
        val lebarAsli: Int = kartu.strokeWidth
        val mulai: TextView = itemView.findViewById(R.id.teks_mulai)
        val selesai: TextView = itemView.findViewById(R.id.teks_selesai)
        val garis: View = itemView.findViewById(R.id.garis_jadwal)
        val barisDosen: View = itemView.findViewById(R.id.baris_dosen)
        val barisRuang: View = itemView.findViewById(R.id.baris_ruang)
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

        val warna = Warna.untuk(item.matkul)
        val hariIniKartu = item.hari == hariIni

        holder.matkul.text = item.matkul
        holder.badge.visibility = if (hariIniKartu) View.VISIBLE else View.GONE
        holder.waktu.text = namaHari
        holder.mulai.text = item.mulai
        holder.mulai.setTextColor(warna)
        holder.selesai.text = item.selesai
        holder.garis.setBackgroundColor(warna)

        if (item.dosen.isBlank()) {
            holder.barisDosen.visibility = View.GONE
        } else {
            holder.barisDosen.visibility = View.VISIBLE
            holder.dosen.text = item.dosen
        }
        if (item.ruangan.isBlank()) {
            holder.barisRuang.visibility = View.GONE
        } else {
            holder.barisRuang.visibility = View.VISIBLE
            holder.ruang.text = item.ruangan
        }

        if (hariIniKartu) {
            holder.kartu.strokeColor = warna
            holder.kartu.strokeWidth = Warna.dp(konteks, 2)
        } else {
            holder.strokeAsli?.let { holder.kartu.setStrokeColor(it) }
            holder.kartu.strokeWidth = holder.lebarAsli
        }

        if (item.keterangan.isBlank()) {
            holder.keterangan.visibility = View.GONE
        } else {
            holder.keterangan.visibility = View.VISIBLE
            holder.keterangan.text = item.keterangan
        }
    }
}
