package com.Kuliahku.ui

import android.os.Bundle
import android.view.View
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.Kuliahku.R
import com.Kuliahku.data.Sesi
import com.Kuliahku.data.SupabaseClient
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import org.json.JSONArray
import org.json.JSONObject

class KelolaAdminFragment : Fragment(R.layout.fragment_admin_daftar) {

    private class Akun(
        val id: String,
        val email: String,
        val nama: String,
        val nim: String,
        val kelas: String,
        val peran: String
    ) {
        fun judul(): String = if (nama.isNotBlank()) nama else email
    }

    private lateinit var status: TextView
    private val adapter = AdminAdapter { posisi, aksi -> klik(posisi, aksi) }
    private var akun: List<Akun> = emptyList()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        status = view.findViewById(R.id.teks_status_admin)
        view.findViewById<View>(R.id.tombol_tambah).visibility = View.GONE
        val daftar = view.findViewById<RecyclerView>(R.id.daftar_admin)
        daftar.layoutManager = LinearLayoutManager(requireContext())
        daftar.adapter = adapter
        muat()
    }

    override fun onStart() {
        super.onStart()
        (requireActivity() as AppCompatActivity).supportActionBar?.title = getString(R.string.judul_kelola_admin)
    }

    private fun muat() {
        status.visibility = View.VISIBLE
        status.setText(R.string.admin_memuat)
        Sesi.panggil(
            "GET", "rest/v1/admin_roles?select=user_id,role", null, emptyMap(),
            { isiPeran ->
                aman {
                    val peta = HashMap<String, String>()
                    val larikPeran = JSONArray(isiPeran)
                    for (i in 0 until larikPeran.length()) {
                        val o = larikPeran.getJSONObject(i)
                        peta[o.getString("user_id")] = o.getString("role")
                    }
                    muatProfil(peta)
                }
            },
            { kode, isi ->
                aman { status.text = "Gagal memuat: " + SupabaseClient.pesanError(kode, isi) }
            }
        )
    }

    private fun muatProfil(peta: Map<String, String>) {
        Sesi.panggil(
            "GET", "rest/v1/profiles?select=id,email,full_name,nim,class_id", null, emptyMap(),
            { isi ->
                aman {
                    val larik = JSONArray(isi)
                    val hasil = ArrayList<Akun>()
                    for (i in 0 until larik.length()) {
                        val o = larik.getJSONObject(i)
                        val id = o.getString("id")
                        hasil.add(
                            Akun(
                                id,
                                teks(o, "email"),
                                teks(o, "full_name"),
                                teks(o, "nim"),
                                teks(o, "class_id"),
                                peta[id] ?: ""
                            )
                        )
                    }
                    akun = hasil.sortedWith(
                        compareBy({ urutPeran(it.peran) }, { it.kelas }, { it.judul().lowercase() })
                    )
                    tampilkan()
                }
            },
            { kode, isi ->
                aman { status.text = "Gagal memuat: " + SupabaseClient.pesanError(kode, isi) }
            }
        )
    }

    private fun teks(o: JSONObject, kunci: String): String {
        return if (o.isNull(kunci)) "" else o.getString(kunci)
    }

    private fun urutPeran(peran: String): Int {
        return when (peran) {
            "super_admin" -> 0
            "admin" -> 1
            else -> 2
        }
    }

    private fun tampilkan() {
        val baris = ArrayList<BarisAdmin>()
        for (a in akun) {
            val label = when (a.peran) {
                "super_admin" -> "Super Admin"
                "admin" -> "Admin"
                else -> "Anggota (belum admin)"
            }
            val aksi = when (a.peran) {
                "super_admin" -> ""
                "admin" -> "Cabut hak admin"
                else -> "Jadikan admin"
            }
            val hapus = if (a.peran == "super_admin") "" else "Hapus akun"
            val rincian = ArrayList<String>()
            rincian.add(label)
            if (a.nim.isNotBlank()) rincian.add(a.nim)
            rincian.add(if (a.kelas.isBlank()) "tanpa kelas" else a.kelas)
            baris.add(BarisAdmin(a.judul(), rincian.joinToString(" - "), aksi, hapus))
        }
        adapter.ganti(baris)
        if (baris.isEmpty()) {
            status.setText(R.string.kelola_kosong)
        } else {
            status.visibility = View.GONE
        }
    }

    private fun klik(posisi: Int, aksi: Int) {
        if (posisi >= akun.size) return
        val a = akun[posisi]
        if (aksi == 2) {
            if (a.peran == "super_admin") return
            MaterialAlertDialogBuilder(requireContext())
                .setTitle("Hapus akun ini?")
                .setMessage(a.judul() + "\n\nAkun akan dihapus permanen dan tidak bisa masuk lagi.")
                .setNegativeButton(R.string.admin_batal, null)
                .setPositiveButton(R.string.admin_hapus) { _, _ -> hapusAkun(a) }
                .show()
            return
        }
        if (a.peran == "admin") {
            MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.kelola_cabut_judul)
                .setMessage(a.judul())
                .setNegativeButton(R.string.admin_batal, null)
                .setPositiveButton(R.string.kelola_cabut) { _, _ -> cabut(a) }
                .show()
        } else if (a.peran.isEmpty()) {
            jadikan(a)
        }
    }

    private fun hapusAkun(a: Akun) {
        val badan = JSONObject().put("target", a.id).toString()
        Sesi.panggil(
            "POST", "rest/v1/rpc/hapus_akun", badan, emptyMap(),
            {
                aman {
                    kabar("Akun " + a.judul() + " dihapus")
                    muat()
                }
            },
            { kode, isi ->
                aman { kabar("Gagal menghapus akun: " + SupabaseClient.pesanError(kode, isi)) }
            }
        )
    }

    private fun jadikan(a: Akun) {
        val badan = JSONObject().put("user_id", a.id).put("role", "admin").toString()
        Sesi.panggil(
            "POST", "rest/v1/admin_roles", badan, mapOf("Prefer" to "return=minimal"),
            {
                aman {
                    kabar(a.judul() + " sekarang admin")
                    muat()
                }
            },
            { kode, isi ->
                aman { kabar("Gagal: " + SupabaseClient.pesanError(kode, isi)) }
            }
        )
    }

    private fun cabut(a: Akun) {
        Sesi.panggil(
            "DELETE", "rest/v1/admin_roles?user_id=eq." + a.id, null,
            mapOf("Prefer" to "return=representation"),
            { isi ->
                aman {
                    if (JSONArray(isi).length() == 0) {
                        kabar(getString(R.string.admin_hapus_ditolak))
                    } else {
                        kabar("Hak admin " + a.judul() + " dicabut")
                    }
                    muat()
                }
            },
            { kode, isi ->
                aman { kabar("Gagal: " + SupabaseClient.pesanError(kode, isi)) }
            }
        )
    }
}
