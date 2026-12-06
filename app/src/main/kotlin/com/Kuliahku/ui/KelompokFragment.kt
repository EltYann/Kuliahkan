package com.Kuliahku.ui

import com.Kuliahku.R
import com.Kuliahku.data.Repo

class KelompokFragment : DaftarFragment() {

    override val judulRes: Int = R.string.judul_kelompok
    override val kosongRes: Int = R.string.kelompok_kosong

    override fun labelFilter(): List<String> {
        return Repo.kelompok.map { it.matkul }.distinct()
    }

    override fun buatKartu(filter: String?): List<Kartu> {
        return Repo.kelompok
            .filter { filter == null || it.matkul == filter }
            .map { kelompok ->
                val baris = ArrayList<String>()
                baris.add(getString(R.string.format_ketua, kelompok.ketua))
                baris.add(getString(R.string.format_anggota, kelompok.anggota.joinToString(", ")))
                if (kelompok.deskripsi.isNotBlank()) {
                    baris.add(getString(R.string.format_tugas_kelompok, kelompok.deskripsi))
                }
                Kartu(
                    judul = kelompok.nama,
                    sub = kelompok.matkul,
                    isi = baris.joinToString("\n"),
                    badge = "",
                    tautan = emptyList(),
                    ikon = R.drawable.ic_i_grup,
                    warna = Warna.untuk(kelompok.matkul)
                )
            }
    }
}
