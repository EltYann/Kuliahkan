package com.Kuliahku.ui

import com.Kuliahku.R
import com.Kuliahku.data.Repo
import com.Kuliahku.data.Tanggal

class PengumumanFragment : DaftarFragment() {

    override val judulRes: Int = R.string.judul_pengumuman
    override val kosongRes: Int = R.string.pengumuman_kosong

    override fun labelFilter(): List<String> = emptyList()

    override fun buatKartu(filter: String?): List<Kartu> {
        return Repo.pengumuman
            .filter { it.terbit }
            .sortedByDescending { it.tanggal }
            .map { info ->
                Kartu(
                    judul = info.judul,
                    sub = getString(R.string.format_pengumuman_sub, Tanggal.format(info.tanggal), info.pembuat),
                    isi = info.isi,
                    badge = "",
                    tautan = emptyList(),
                    ikon = R.drawable.ic_i_lonceng,
                    warna = Warna.BIRU
                )
            }
    }
}
