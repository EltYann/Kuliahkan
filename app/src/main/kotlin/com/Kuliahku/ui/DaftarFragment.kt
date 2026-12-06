package com.Kuliahku.ui

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.Kuliahku.R
import com.google.android.material.chip.Chip
import com.google.android.material.chip.ChipGroup

abstract class DaftarFragment : Fragment(R.layout.fragment_daftar) {

    private val adapter = KartuAdapter { alamat -> bukaLink(alamat) }
    private lateinit var kosong: TextView

    protected abstract val judulRes: Int
    protected abstract val kosongRes: Int
    protected abstract fun labelFilter(): List<String>
    protected abstract fun buatKartu(filter: String?): List<Kartu>

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        kosong = view.findViewById(R.id.teks_kosong_kartu)
        kosong.setText(kosongRes)

        val daftar = view.findViewById<RecyclerView>(R.id.daftar_kartu)
        pasangTarikSegar(view, daftar)
        daftar.layoutManager = LinearLayoutManager(requireContext())
        daftar.adapter = adapter

        val label = labelFilter()
        val gulir = view.findViewById<View>(R.id.gulir_filter)
        val grup = view.findViewById<ChipGroup>(R.id.chip_filter)

        if (label.isEmpty()) {
            gulir.visibility = View.GONE
            muat(null)
            return
        }

        val chipSemua = tambahChip(grup, getString(R.string.hari_semua), null)
        for (nama in label) {
            tambahChip(grup, nama, nama)
        }
        grup.check(chipSemua.id)
        muat(null)

        grup.setOnCheckedStateChangeListener { induk, idTerpilih ->
            val idChip = idTerpilih.firstOrNull()
            val chip = if (idChip == null) null else induk.findViewById<Chip>(idChip)
            muat(chip?.tag as String?)
        }
    }

    override fun onStart() {
        super.onStart()
        (requireActivity() as AppCompatActivity).supportActionBar?.title = getString(judulRes)
    }

    private fun tambahChip(grup: ChipGroup, teks: String, nilai: String?): Chip {
        val chip = layoutInflater.inflate(R.layout.chip_filter, grup, false) as Chip
        chip.id = View.generateViewId()
        chip.text = teks
        chip.tag = nilai
        grup.addView(chip)
        return chip
    }

    private fun muat(filter: String?) {
        val hasil = buatKartu(filter)
        adapter.ganti(hasil)
        kosong.visibility = if (hasil.isEmpty()) View.VISIBLE else View.GONE
    }

    private fun bukaLink(alamat: String) {
        try {
            startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(alamat)))
        } catch (e: ActivityNotFoundException) {
            Toast.makeText(requireContext(), R.string.gagal_buka_link, Toast.LENGTH_SHORT).show()
        }
    }
}
