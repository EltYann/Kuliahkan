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
import com.Kuliahku.data.Sesi
import com.Kuliahku.data.SupabaseClient
import com.google.android.material.button.MaterialButton
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import org.json.JSONArray

class AdminDaftarFragment : Fragment(R.layout.fragment_admin_daftar) {

    companion object {
        fun baru(kunci: String): AdminDaftarFragment {
            val halaman = AdminDaftarFragment()
            val paket = Bundle()
            paket.putString("entitas", kunci)
            halaman.arguments = paket
            return halaman
        }
    }

    private lateinit var entitas: Entitas
    private lateinit var status: TextView
    private val adapter = AdminAdapter { posisi, aksi -> klik(posisi, aksi) }
    private var data = JSONArray()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val kunci = requireArguments().getString("entitas") ?: ""
        val temu = AdminSpec.semua[kunci]
        if (temu == null) {
            tutupHalaman()
            return
        }
        entitas = temu

        status = view.findViewById(R.id.teks_status_admin)
        val daftar = view.findViewById<RecyclerView>(R.id.daftar_admin)
        daftar.layoutManager = LinearLayoutManager(requireContext())
        daftar.adapter = adapter

        val tambah = view.findViewById<MaterialButton>(R.id.tombol_tambah)
        tambah.setOnClickListener { bukaHalaman(AdminFormFragment.baru(entitas.kunci, null)) }

        muat()
    }

    override fun onStart() {
        super.onStart()
        val judul = AdminSpec.semua[requireArguments().getString("entitas") ?: ""]?.judul ?: ""
        (requireActivity() as AppCompatActivity).supportActionBar?.title = judul
    }

    private fun muat() {
        status.visibility = View.VISIBLE
        status.setText(R.string.admin_memuat)
        Sesi.panggil(
            "GET", "rest/v1/" + entitas.tabel + "?select=*&order=" + entitas.urut, null, emptyMap(),
            { isi ->
                aman {
                    data = JSONArray(isi)
                    val baris = ArrayList<BarisAdmin>()
                    for (i in 0 until data.length()) {
                        val o = data.getJSONObject(i)
                        baris.add(BarisAdmin(entitas.judulBaris(o), entitas.subBaris(o), "Ubah", "Hapus"))
                    }
                    adapter.ganti(baris)
                    if (baris.isEmpty()) {
                        status.setText(R.string.admin_kosong)
                    } else {
                        status.visibility = View.GONE
                    }
                }
            },
            { kode, isi ->
                aman { status.text = "Gagal memuat: " + SupabaseClient.pesanError(kode, isi) }
            }
        )
    }

    private fun klik(posisi: Int, aksi: Int) {
        if (posisi >= data.length()) return
        val baris = data.getJSONObject(posisi)
        if (aksi == 1) {
            bukaHalaman(AdminFormFragment.baru(entitas.kunci, baris.toString()))
        } else {
            MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.admin_hapus_judul)
                .setMessage(entitas.judulBaris(baris))
                .setNegativeButton(R.string.admin_batal, null)
                .setPositiveButton(R.string.admin_hapus) { _, _ -> hapus(baris.getString("id")) }
                .show()
        }
    }

    private fun hapus(id: String) {
        Sesi.panggil(
            "DELETE", "rest/v1/" + entitas.tabel + "?id=eq." + id, null,
            mapOf("Prefer" to "return=representation"),
            { isi ->
                aman {
                    if (JSONArray(isi).length() == 0) {
                        kabar(getString(R.string.admin_hapus_ditolak))
                    } else {
                        kabar(getString(R.string.admin_terhapus))
                        Repo.segarkan { }
                    }
                    muat()
                }
            },
            { kode, isi ->
                aman { kabar("Gagal menghapus: " + SupabaseClient.pesanError(kode, isi)) }
            }
        )
    }
}
