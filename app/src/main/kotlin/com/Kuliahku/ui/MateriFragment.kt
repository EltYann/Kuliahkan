package com.Kuliahku.ui

import com.Kuliahku.R
import com.Kuliahku.data.Repo

class MateriFragment : DaftarFragment() {

    override val judulRes: Int = R.string.judul_materi
    override val kosongRes: Int = R.string.materi_kosong

    override fun labelFilter(): List<String> {
        return Repo.materi.map { it.matkul }.distinct()
    }

    override fun buatKartu(filter: String?): List<Kartu> {
        return Repo.materi
            .filter { filter == null || it.matkul == filter }
            .sortedWith(compareBy({ it.matkul }, { it.pertemuan }))
            .map { materi ->
                val tautan = ArrayList<Tautan>()
                if (materi.linkPdf.isNotBlank()) {
                    tautan.add(Tautan(getString(R.string.tautan_pdf), materi.linkPdf, R.drawable.ic_i_berkas))
                }
                if (materi.linkDokumen.isNotBlank()) {
                    tautan.add(Tautan(getString(R.string.tautan_dokumen), materi.linkDokumen, R.drawable.ic_i_berkas))
                }
                if (materi.linkVideo.isNotBlank()) {
                    tautan.add(Tautan(getString(R.string.tautan_video), materi.linkVideo, R.drawable.ic_i_video))
                }
                Kartu(
                    judul = getString(R.string.format_pertemuan, materi.pertemuan, materi.judul),
                    sub = materi.matkul,
                    isi = materi.deskripsi,
                    badge = "",
                    tautan = tautan,
                    ikon = R.drawable.ic_i_buku,
                    warna = Warna.untuk(materi.matkul)
                )
            }
    }
}
