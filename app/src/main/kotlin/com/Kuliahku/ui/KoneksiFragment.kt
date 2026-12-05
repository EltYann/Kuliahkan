package com.Kuliahku.ui

import android.os.Bundle
import android.view.View
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import com.Kuliahku.R
import com.Kuliahku.data.SupabaseClient
import com.google.android.material.button.MaterialButton
import org.json.JSONArray

class KoneksiFragment : Fragment(R.layout.fragment_koneksi) {

    private lateinit var hasil: TextView
    private val baris = arrayOf("", "", "")

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        hasil = view.findViewById(R.id.teks_hasil_koneksi)
        view.findViewById<MaterialButton>(R.id.tombol_uji).setOnClickListener { mulai() }
    }

    override fun onStart() {
        super.onStart()
        (requireActivity() as AppCompatActivity).supportActionBar?.title = getString(R.string.judul_koneksi)
    }

    private fun mulai() {
        if (!SupabaseClient.siap()) {
            hasil.setText(R.string.koneksi_belum_isi)
            return
        }

        val menguji = getString(R.string.koneksi_menguji)
        baris[0] = getString(R.string.format_baris_tes, getString(R.string.koneksi_jadwal), menguji)
        baris[1] = getString(R.string.format_baris_tes, getString(R.string.koneksi_pengumuman), menguji)
        baris[2] = getString(R.string.format_baris_tes, getString(R.string.koneksi_audit), menguji)
        tampilkan()

        SupabaseClient.ambil(
            "schedules?select=id&limit=50",
            { isi ->
                aman {
                    val jumlah = JSONArray(isi).length()
                    isiBaris(0, R.string.koneksi_jadwal, getString(R.string.koneksi_ok_jumlah, jumlah))
                }
            },
            { kode, isi ->
                aman { isiBaris(0, R.string.koneksi_jadwal, getString(R.string.koneksi_gagal, pesan(kode, isi))) }
            }
        )

        SupabaseClient.ambil(
            "announcements?select=title,published",
            { isi ->
                aman {
                    val data = JSONArray(isi)
                    var bocor = false
                    for (i in 0 until data.length()) {
                        if (!data.getJSONObject(i).optBoolean("published", false)) bocor = true
                    }
                    val teks = if (bocor) {
                        getString(R.string.koneksi_bocor)
                    } else {
                        getString(R.string.koneksi_ok_jumlah, data.length())
                    }
                    isiBaris(1, R.string.koneksi_pengumuman, teks)
                }
            },
            { kode, isi ->
                aman { isiBaris(1, R.string.koneksi_pengumuman, getString(R.string.koneksi_gagal, pesan(kode, isi))) }
            }
        )

        SupabaseClient.ambil(
            "audit_logs?select=id&limit=1",
            { isi ->
                aman {
                    val jumlah = JSONArray(isi).length()
                    val teks = if (jumlah == 0) {
                        getString(R.string.koneksi_ditolak, "kosong")
                    } else {
                        getString(R.string.koneksi_audit_bocor)
                    }
                    isiBaris(2, R.string.koneksi_audit, teks)
                }
            },
            { kode, _ ->
                aman { isiBaris(2, R.string.koneksi_audit, getString(R.string.koneksi_ditolak, "HTTP " + kode)) }
            }
        )
    }

    private fun aman(blok: () -> Unit) {
        if (isAdded && view != null) blok()
    }

    private fun pesan(kode: Int, isi: String): String {
        return if (kode == 0) isi else "HTTP " + kode + " " + isi.take(200)
    }

    private fun isiBaris(indeks: Int, labelRes: Int, teks: String) {
        baris[indeks] = getString(R.string.format_baris_tes, getString(labelRes), teks)
        tampilkan()
    }

    private fun tampilkan() {
        hasil.text = baris.joinToString("\n\n")
    }
}
