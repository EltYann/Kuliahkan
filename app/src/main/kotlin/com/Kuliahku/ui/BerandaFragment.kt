package com.Kuliahku.ui

import android.os.Bundle
import android.view.View
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import com.Kuliahku.R
import com.Kuliahku.data.Repo
import com.Kuliahku.data.Sesi
import com.Kuliahku.data.StatusStore
import com.Kuliahku.data.StatusTugas
import com.Kuliahku.data.Tanggal
import java.util.Calendar

class BerandaFragment : Fragment(R.layout.fragment_beranda) {

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
    }

    override fun onStart() {
        super.onStart()
        (requireActivity() as AppCompatActivity).supportActionBar?.title = getString(R.string.judul_beranda)
        isi(requireView())
    }

    private fun isi(view: View) {
        val konteks = requireContext()
        val sekarang = System.currentTimeMillis()
        val kalender = Calendar.getInstance()
        val jam = kalender.get(Calendar.HOUR_OF_DAY)
        val hariIni = kalender.get(Calendar.DAY_OF_WEEK)
        val namaHari = resources.getStringArray(R.array.hari_nama)

        val sapaan = when (jam) {
            in 4..10 -> R.string.sapaan_pagi
            in 11..14 -> R.string.sapaan_siang
            in 15..17 -> R.string.sapaan_sore
            else -> R.string.sapaan_malam
        }
        val depan = Sesi.nama.trim().split(" ").firstOrNull().orEmpty()
        val panggilan = if (depan.isBlank()) "Mahasiswa" else depan.lowercase().replaceFirstChar { it.uppercase() }
        view.findViewById<TextView>(R.id.teks_sapaan).text =
            getString(R.string.format_sapaan, getString(sapaan), panggilan)
        view.findViewById<TextView>(R.id.teks_tanggal).text =
            getString(R.string.format_tanggal_lengkap, namaHari[hariIni - 1], Tanggal.format(sekarang))

        val waktuData = if (Repo.terakhirBerhasil > 0L) Tanggal.keLokal(Repo.terakhirBerhasil) else "-"
        val teksStatus = if (Repo.offline) {
            getString(R.string.status_offline, waktuData)
        } else {
            getString(R.string.status_terbaru, waktuData)
        }
        view.findViewById<TextView>(R.id.teks_status_data).text = teksStatus

        val jadwal = Repo.jadwal
            .filter { it.hari == hariIni }
            .sortedBy { it.mulai }
            .map { getString(R.string.format_baris_jadwal, it.mulai, it.selesai, it.matkul, it.ruangan) }
        tulis(view, R.id.isi_beranda_jadwal, jadwal, R.string.beranda_jadwal_kosong)

        val store = StatusStore(konteks)
        val tugas = Repo.tugas
            .filter { store.ambil(it.id) != StatusTugas.SELESAI }
            .sortedBy { it.deadline }
            .take(3)
            .map {
                getString(
                    R.string.format_baris_tugas,
                    it.judul,
                    it.matkul,
                    Teks.sisaHari(konteks, Tanggal.selisihHari(sekarang, it.deadline))
                )
            }
        tulis(view, R.id.isi_beranda_tugas, tugas, R.string.beranda_tugas_kosong)

        val ujian = Repo.ujian
            .filter { Tanggal.selisihHari(sekarang, it.tanggal) >= 0 }
            .sortedBy { it.tanggal }
            .take(2)
            .map {
                getString(
                    R.string.format_baris_ujian,
                    it.jenis,
                    it.matkul,
                    Tanggal.format(it.tanggal),
                    Teks.sisaHari(konteks, Tanggal.selisihHari(sekarang, it.tanggal))
                )
            }
        tulis(view, R.id.isi_beranda_ujian, ujian, R.string.beranda_ujian_kosong)

        val info = Repo.pengumuman
            .filter { it.terbit }
            .sortedByDescending { it.tanggal }
            .take(2)
            .map { getString(R.string.format_baris_pengumuman, it.judul, Tanggal.format(it.tanggal)) }
        tulis(view, R.id.isi_beranda_pengumuman, info, R.string.beranda_pengumuman_kosong)
    }

    private fun tulis(view: View, idTeks: Int, baris: List<String>, kosongRes: Int) {
        val teks = view.findViewById<TextView>(idTeks)
        teks.text = if (baris.isEmpty()) getString(kosongRes) else baris.joinToString("\n")
    }
}
