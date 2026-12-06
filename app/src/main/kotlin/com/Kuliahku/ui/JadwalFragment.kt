package com.Kuliahku.ui

import android.os.Bundle
import android.view.View
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.Kuliahku.R
import com.Kuliahku.data.Repo
import com.google.android.material.chip.Chip
import com.google.android.material.chip.ChipGroup
import java.util.Calendar

class JadwalFragment : Fragment(R.layout.fragment_jadwal) {

    private val adapter = JadwalAdapter()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val hariIni = Calendar.getInstance().get(Calendar.DAY_OF_WEEK)
        val namaHari = resources.getStringArray(R.array.hari_nama)
        val kosong = view.findViewById<TextView>(R.id.teks_kosong)
        val grup = view.findViewById<ChipGroup>(R.id.chip_hari)

        val daftar = view.findViewById<RecyclerView>(R.id.daftar_jadwal)
        pasangTarikSegar(view, daftar)
        daftar.layoutManager = LinearLayoutManager(requireContext())
        daftar.adapter = adapter

        for ((idChip, hari) in PETA_CHIP) {
            val chip = view.findViewById<Chip>(idChip)
            chip.text = if (hari == hariIni) {
                getString(R.string.format_chip_hari_ini, namaHari[hari - 1])
            } else {
                namaHari[hari - 1]
            }
        }

        val chipAwal = PETA_CHIP.entries.firstOrNull { it.value == hariIni }?.key ?: R.id.chip_semua
        grup.check(chipAwal)
        tampilkan(chipAwal, hariIni, kosong)

        grup.setOnCheckedStateChangeListener { _, idTerpilih ->
            val idChip = idTerpilih.firstOrNull() ?: R.id.chip_semua
            tampilkan(idChip, hariIni, kosong)
        }
    }

    override fun onStart() {
        super.onStart()
        (requireActivity() as AppCompatActivity).supportActionBar?.title = getString(R.string.judul_jadwal)
    }

    private fun tampilkan(idChip: Int, hariIni: Int, kosong: TextView) {
        val hariDipilih = PETA_CHIP[idChip]
        val semua = Repo.jadwal
        val hasil = if (hariDipilih == null) semua else semua.filter { it.hari == hariDipilih }
        adapter.ganti(hasil.sortedWith(compareBy({ it.hari }, { it.mulai })), hariIni)
        kosong.visibility = if (hasil.isEmpty()) View.VISIBLE else View.GONE
    }

    companion object {
        private val PETA_CHIP = linkedMapOf(
            R.id.chip_senin to Calendar.MONDAY,
            R.id.chip_selasa to Calendar.TUESDAY,
            R.id.chip_rabu to Calendar.WEDNESDAY,
            R.id.chip_kamis to Calendar.THURSDAY,
            R.id.chip_jumat to Calendar.FRIDAY,
            R.id.chip_sabtu to Calendar.SATURDAY
        )
    }
}
