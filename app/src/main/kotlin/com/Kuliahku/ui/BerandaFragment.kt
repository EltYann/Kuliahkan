package com.Kuliahku.ui

import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.LinearLayout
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
        pasangTarikSegar(view, view.findViewById(R.id.gulir_beranda))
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

        val menitSekarang = jam * 60 + kalender.get(Calendar.MINUTE)
        val jadwalHariIni = Repo.jadwal
            .filter { it.hari == hariIni }
            .sortedBy { it.mulai }
        val jadwal = jadwalHariIni.map {
            val berlangsung = menitSekarang >= menit(it.mulai) && menitSekarang < menit(it.selesai)
            BarisB(
                tile = it.mulai,
                ikon = 0,
                judul = it.matkul,
                sub = it.mulai + " - " + it.selesai + (if (it.ruangan.isBlank()) "" else "  |  " + it.ruangan),
                badge = if (berlangsung) "Berlangsung" else "",
                warna = if (berlangsung) Warna.HIJAU else Warna.untuk(it.matkul)
            )
        }
        tulis(view, R.id.isi_beranda_jadwal, jadwal, R.string.beranda_jadwal_kosong)

        val store = StatusStore(konteks)
        val tugasAktif = Repo.tugas
            .filter { store.ambil(it.id) != StatusTugas.SELESAI }
            .sortedBy { it.deadline }
        val tugas = tugasAktif.take(3).map {
            val sisa = Tanggal.selisihHari(sekarang, it.deadline)
            val warna = when {
                sisa < 0 -> Warna.MERAH
                sisa <= 2 -> Warna.KUNING
                else -> Warna.TOSCA
            }
            BarisB(
                tile = if (sisa < 0) "Lewat" else "H-" + sisa,
                ikon = 0,
                judul = it.judul,
                sub = it.matkul,
                badge = "",
                warna = warna
            )
        }
        tulis(view, R.id.isi_beranda_tugas, tugas, R.string.beranda_tugas_kosong)

        val ujianAkan = Repo.ujian
            .filter { Tanggal.selisihHari(sekarang, it.tanggal) >= 0 }
            .sortedBy { it.tanggal }
        val ujian = ujianAkan.take(2).map {
            val sisa = Tanggal.selisihHari(sekarang, it.tanggal)
            val warna = when {
                sisa <= 3 -> Warna.MERAH
                sisa <= 7 -> Warna.KUNING
                else -> Warna.BIRU
            }
            BarisB(
                tile = it.jenis,
                ikon = 0,
                judul = it.matkul,
                sub = Tanggal.format(it.tanggal),
                badge = Teks.sisaHari(konteks, sisa),
                warna = warna
            )
        }
        tulis(view, R.id.isi_beranda_ujian, ujian, R.string.beranda_ujian_kosong)

        val info = Repo.pengumuman
            .filter { it.terbit }
            .sortedByDescending { it.tanggal }
            .take(2)
            .map {
                BarisB(
                    tile = "",
                    ikon = R.drawable.ic_i_lonceng,
                    judul = it.judul,
                    sub = Tanggal.format(it.tanggal),
                    badge = "",
                    warna = Warna.TOSCA
                )
            }
        tulis(view, R.id.isi_beranda_pengumuman, info, R.string.beranda_pengumuman_kosong)

        view.findViewById<TextView>(R.id.stat_jadwal).text = jadwalHariIni.size.toString()
        view.findViewById<TextView>(R.id.stat_tugas).text = tugasAktif.size.toString()
        view.findViewById<TextView>(R.id.stat_ujian).text = ujianAkan.size.toString()
    }

    private class BarisB(
        val tile: String,
        val ikon: Int,
        val judul: String,
        val sub: String,
        val badge: String,
        val warna: Int
    )

    private fun menit(jamTeks: String): Int {
        val bagian = jamTeks.split(":")
        val j = bagian.getOrNull(0)?.trim()?.toIntOrNull() ?: 0
        val m = bagian.getOrNull(1)?.trim()?.toIntOrNull() ?: 0
        return j * 60 + m
    }

    private fun tulis(view: View, idWadah: Int, baris: List<BarisB>, kosongRes: Int) {
        val wadah = view.findViewById<LinearLayout>(idWadah)
        wadah.removeAllViews()
        val konteks = requireContext()
        if (baris.isEmpty()) {
            val kosong = TextView(konteks)
            kosong.setText(kosongRes)
            kosong.setPadding(0, Warna.dp(konteks, 4), 0, Warna.dp(konteks, 4))
            wadah.addView(kosong)
            return
        }
        for (b in baris) {
            val item = layoutInflater.inflate(R.layout.item_baris, wadah, false)
            val tile = item.findViewById<View>(R.id.baris_tile)
            val teksTile = item.findViewById<TextView>(R.id.baris_tile_teks)
            val ikonTile = item.findViewById<ImageView>(R.id.baris_tile_ikon)
            tile.background = Warna.kotak(konteks, b.warna, 12)
            if (b.ikon != 0) {
                teksTile.visibility = View.GONE
                ikonTile.visibility = View.VISIBLE
                ikonTile.setImageResource(b.ikon)
                ikonTile.setColorFilter(b.warna)
            } else {
                ikonTile.visibility = View.GONE
                teksTile.visibility = View.VISIBLE
                teksTile.text = b.tile
                teksTile.setTextColor(b.warna)
            }
            item.findViewById<TextView>(R.id.baris_judul).text = b.judul
            item.findViewById<TextView>(R.id.baris_sub).text = b.sub
            val badge = item.findViewById<TextView>(R.id.baris_badge)
            if (b.badge.isBlank()) {
                badge.visibility = View.GONE
            } else {
                badge.visibility = View.VISIBLE
                badge.text = b.badge
                badge.setTextColor(b.warna)
                badge.background = Warna.kotak(konteks, b.warna, 8)
            }
            wadah.addView(item)
        }
    }
}
