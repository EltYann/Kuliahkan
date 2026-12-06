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
import com.Kuliahku.data.Repo
import com.Kuliahku.data.StatusStore
import com.Kuliahku.data.StatusTugas
import com.google.android.material.chip.ChipGroup

class TugasFragment : Fragment(R.layout.fragment_tugas) {

    private lateinit var store: StatusStore
    private lateinit var adapter: TugasAdapter
    private lateinit var grup: ChipGroup
    private lateinit var kosong: TextView

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        store = StatusStore(requireContext())
        grup = view.findViewById(R.id.chip_status)
        kosong = view.findViewById(R.id.teks_kosong_tugas)

        val daftar = view.findViewById<RecyclerView>(R.id.daftar_tugas)
        pasangTarikSegar(view, daftar)
        adapter = TugasAdapter(
            store,
            { alamat -> bukaLink(alamat) },
            { daftar.post { muat() } }
        )
        daftar.layoutManager = LinearLayoutManager(requireContext())
        daftar.adapter = adapter

        grup.setOnCheckedStateChangeListener { _, _ -> muat() }
        muat()
    }

    override fun onStart() {
        super.onStart()
        (requireActivity() as AppCompatActivity).supportActionBar?.title = getString(R.string.judul_tugas)
    }

    private fun muat() {
        val statusFilter: Int? = when (grup.checkedChipId) {
            R.id.chip_t_belum -> StatusTugas.BELUM
            R.id.chip_t_sedang -> StatusTugas.SEDANG
            R.id.chip_t_selesai -> StatusTugas.SELESAI
            else -> null
        }

        val hasil = Repo.tugas
            .filter { statusFilter == null || store.ambil(it.id) == statusFilter }
            .sortedWith(
                compareBy({ store.ambil(it.id) == StatusTugas.SELESAI }, { it.deadline })
            )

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
