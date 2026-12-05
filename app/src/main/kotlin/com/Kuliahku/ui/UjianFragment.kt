package com.Kuliahku.ui

import com.Kuliahku.R
import com.Kuliahku.data.DummyData
import com.Kuliahku.data.Tanggal
import java.util.Calendar

class UjianFragment : DaftarFragment() {

    override val judulRes: Int = R.string.judul_ujian
    override val kosongRes: Int = R.string.ujian_kosong

    override fun labelFilter(): List<String> = listOf("UTS", "UAS")

    override fun buatKartu(filter: String?): List<Kartu> {
        val konteks = requireContext()
        val sekarang = System.currentTimeMillis()
        val namaHari = resources.getStringArray(R.array.hari_nama)

        return DummyData.ujian
            .filter { filter == null || it.jenis == filter }
            .sortedBy { it.tanggal }
            .map { ujian ->
                val kalender = Calendar.getInstance()
                kalender.timeInMillis = ujian.tanggal
                val hari = namaHari[kalender.get(Calendar.DAY_OF_WEEK) - 1]
                val ruang = getString(R.string.format_ruang, ujian.ruangan)
                Kartu(
                    judul = getString(R.string.format_ujian_judul, ujian.jenis, ujian.matkul),
                    sub = getString(
                        R.string.format_ujian_sub,
                        hari,
                        Tanggal.format(ujian.tanggal),
                        ujian.mulai,
                        ujian.selesai
                    ),
                    isi = if (ujian.keterangan.isBlank()) ruang else ruang + "\n" + ujian.keterangan,
                    badge = Teks.sisaHari(konteks, Tanggal.selisihHari(sekarang, ujian.tanggal)),
                    tautan = emptyList()
                )
            }
    }
}
