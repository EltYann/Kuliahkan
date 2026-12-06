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
import com.Kuliahku.data.Tanggal
import org.json.JSONArray
import org.json.JSONObject

class RiwayatFragment : Fragment(R.layout.fragment_admin_daftar) {

    private lateinit var status: TextView
    private val adapter = AdminAdapter { _, _ -> }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        status = view.findViewById(R.id.teks_status_admin)
        view.findViewById<View>(R.id.tombol_tambah).visibility = View.GONE
        val daftar = view.findViewById<RecyclerView>(R.id.daftar_admin)
        daftar.layoutManager = LinearLayoutManager(requireContext())
        daftar.adapter = adapter
        muatProfil()
    }

    override fun onStart() {
        super.onStart()
        (requireActivity() as AppCompatActivity).supportActionBar?.title = getString(R.string.judul_riwayat)
    }

    private fun muatProfil() {
        status.visibility = View.VISIBLE
        status.setText(R.string.admin_memuat)
        Sesi.panggil(
            "GET", "rest/v1/profiles?select=id,email", null, emptyMap(),
            { isi ->
                aman {
                    val peta = HashMap<String, String>()
                    val larik = JSONArray(isi)
                    for (i in 0 until larik.length()) {
                        val o = larik.getJSONObject(i)
                        peta[o.getString("id")] = o.optString("email", "")
                    }
                    muatLog(peta)
                }
            },
            { kode, isi ->
                aman { status.text = "Gagal memuat: " + SupabaseClient.pesanError(kode, isi) }
            }
        )
    }

    private fun muatLog(peta: Map<String, String>) {
        Sesi.panggil(
            "GET", "rest/v1/audit_logs?select=*&order=created_at.desc&limit=100", null, emptyMap(),
            { isi ->
                aman {
                    val larik = JSONArray(isi)
                    val baris = ArrayList<BarisAdmin>()
                    for (i in 0 until larik.length()) {
                        val o = larik.getJSONObject(i)
                        val pelaku = peta[o.optString("user_id", "")] ?: "sistem"
                        val waktu = Tanggal.keLokal(Tanggal.dariIso(o.optString("created_at", "")))
                        baris.add(BarisAdmin(judul(o), pelaku + ", " + waktu, "", ""))
                    }
                    adapter.ganti(baris)
                    if (baris.isEmpty()) {
                        status.setText(R.string.riwayat_kosong)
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

    private fun judul(o: JSONObject): String {
        val aksi = when (o.optString("action")) {
            "INSERT" -> "Tambah"
            "UPDATE" -> "Ubah"
            "DELETE" -> "Hapus"
            else -> o.optString("action")
        }
        val tabel = when (o.optString("table_name")) {
            "schedules" -> "Jadwal"
            "assignments" -> "Tugas"
            "materials" -> "Materi"
            "exams" -> "UTS/UAS"
            "groups" -> "Kelompok"
            "group_members" -> "Anggota kelompok"
            "announcements" -> "Pengumuman"
            "app_settings" -> "Pengaturan"
            "admin_roles" -> "Hak admin"
            else -> o.optString("table_name")
        }
        var nama = ""
        val detail = o.optJSONObject("detail")
        if (detail != null) {
            for (kunci in listOf("title", "course", "name", "member_name")) {
                val teks = detail.optString(kunci, "")
                if (teks.isNotBlank()) {
                    nama = teks
                    break
                }
            }
        }
        return if (nama.isEmpty()) aksi + " " + tabel else aksi + " " + tabel + ": " + nama
    }
}
