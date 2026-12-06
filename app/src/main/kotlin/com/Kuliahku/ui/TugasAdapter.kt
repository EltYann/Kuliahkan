package com.Kuliahku.ui

import android.content.res.ColorStateList
import android.graphics.Paint
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.Kuliahku.R
import com.Kuliahku.data.StatusStore
import com.Kuliahku.data.StatusTugas
import com.Kuliahku.data.Tanggal
import com.Kuliahku.data.Tugas
import com.google.android.material.button.MaterialButton
import com.google.android.material.button.MaterialButtonToggleGroup

class TugasAdapter(
    private val store: StatusStore,
    private val bukaLink: (String) -> Unit,
    private val statusBerubah: () -> Unit
) : RecyclerView.Adapter<TugasAdapter.Holder>() {

    private var daftar: List<Tugas> = emptyList()

    fun ganti(daftarBaru: List<Tugas>) {
        daftar = daftarBaru
        notifyDataSetChanged()
    }

    class Holder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val strip: View = itemView.findViewById(R.id.strip_tugas)
        val badgeSisa: TextView = itemView.findViewById(R.id.badge_sisa)
        val judul: TextView = itemView.findViewById(R.id.teks_judul_tugas)
        val matkul: TextView = itemView.findViewById(R.id.teks_matkul_tugas)
        val deskripsi: TextView = itemView.findViewById(R.id.teks_deskripsi_tugas)
        val diberikan: TextView = itemView.findViewById(R.id.teks_diberikan)
        val deadline: TextView = itemView.findViewById(R.id.teks_deadline)
        val warnaAsli: ColorStateList = deadline.textColors
        val grupStatus: MaterialButtonToggleGroup = itemView.findViewById(R.id.grup_status)
        val tombolKumpul: MaterialButton = itemView.findViewById(R.id.tombol_kumpul)
        val tombolFile: MaterialButton = itemView.findViewById(R.id.tombol_file)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Holder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_tugas, parent, false)
        return Holder(view)
    }

    override fun getItemCount(): Int = daftar.size

    override fun onBindViewHolder(holder: Holder, position: Int) {
        val item = daftar[position]
        val konteks = holder.itemView.context
        val status = store.ambil(item.id)
        val sisa = Tanggal.selisihHari(System.currentTimeMillis(), item.deadline)
        val terlambat = sisa < 0 && status != StatusTugas.SELESAI

        val warnaMatkul = Warna.untuk(item.matkul)
        val warnaStatus = when {
            status == StatusTugas.SELESAI -> Warna.HIJAU
            sisa < 0 -> Warna.MERAH
            sisa <= 2 -> Warna.KUNING
            else -> Warna.TOSCA
        }
        val teksSisa = when {
            status == StatusTugas.SELESAI -> "Selesai"
            else -> Teks.sisaHari(konteks, sisa)
        }

        holder.strip.setBackgroundColor(warnaMatkul)
        holder.badgeSisa.text = teksSisa
        holder.badgeSisa.setTextColor(warnaStatus)
        holder.badgeSisa.background = Warna.kotak(konteks, warnaStatus, 8)
        holder.judul.text = item.judul
        if (status == StatusTugas.SELESAI) {
            holder.judul.paintFlags = holder.judul.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG
            holder.itemView.alpha = 0.75f
        } else {
            holder.judul.paintFlags = holder.judul.paintFlags and Paint.STRIKE_THRU_TEXT_FLAG.inv()
            holder.itemView.alpha = 1f
        }
        holder.matkul.text = item.matkul
        holder.deskripsi.text = item.deskripsi
        holder.diberikan.text = konteks.getString(R.string.format_diberikan, Tanggal.format(item.diberikan))

        val keteranganSisa = when {
            sisa == 0 -> konteks.getString(R.string.sisa_hari_ini)
            sisa == 1 -> konteks.getString(R.string.sisa_besok)
            sisa > 1 -> konteks.getString(R.string.format_sisa_hari, sisa)
            else -> konteks.getString(R.string.format_terlambat, -sisa)
        }
        holder.deadline.text = konteks.getString(
            R.string.format_deadline,
            Tanggal.format(item.deadline),
            keteranganSisa
        )
        if (terlambat) {
            holder.deadline.setTextColor(konteks.getColor(R.color.terlambat))
        } else {
            holder.deadline.setTextColor(holder.warnaAsli)
        }

        holder.grupStatus.clearOnButtonCheckedListeners()
        holder.grupStatus.check(idTombol(status))
        holder.grupStatus.addOnButtonCheckedListener { _, idTerpilih, terpilih ->
            if (terpilih) {
                store.simpan(item.id, statusDariId(idTerpilih))
                statusBerubah()
            }
        }

        aturTombol(holder.tombolKumpul, item.linkKumpul)
        aturTombol(holder.tombolFile, item.linkFile)
    }

    private fun aturTombol(tombol: MaterialButton, alamat: String) {
        if (alamat.isBlank()) {
            tombol.visibility = View.GONE
            tombol.setOnClickListener(null)
        } else {
            tombol.visibility = View.VISIBLE
            tombol.setOnClickListener { bukaLink(alamat) }
        }
    }

    private fun idTombol(status: Int): Int {
        return when (status) {
            StatusTugas.SEDANG -> R.id.status_sedang
            StatusTugas.SELESAI -> R.id.status_selesai
            else -> R.id.status_belum
        }
    }

    private fun statusDariId(idTombol: Int): Int {
        return when (idTombol) {
            R.id.status_sedang -> StatusTugas.SEDANG
            R.id.status_selesai -> StatusTugas.SELESAI
            else -> StatusTugas.BELUM
        }
    }
}
