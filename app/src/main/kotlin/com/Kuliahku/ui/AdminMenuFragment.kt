package com.Kuliahku.ui

import android.os.Bundle
import android.view.View
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import com.Kuliahku.R
import com.Kuliahku.data.Sesi
import com.google.android.material.button.MaterialButton

class AdminMenuFragment : Fragment(R.layout.fragment_admin_menu) {

    private lateinit var akun: TextView
    private lateinit var kartuKelola: View
    private lateinit var kartuRiwayat: View

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        akun = view.findViewById(R.id.teks_akun_admin)
        kartuKelola = view.findViewById(R.id.admin_kelola)
        kartuRiwayat = view.findViewById(R.id.admin_riwayat)

        pasang(view, R.id.admin_jadwal, "jadwal")
        pasang(view, R.id.admin_tugas, "tugas")
        pasang(view, R.id.admin_materi, "materi")
        pasang(view, R.id.admin_ujian, "ujian")
        pasang(view, R.id.admin_kelompok, "kelompok")
        pasang(view, R.id.admin_pengumuman, "pengumuman")
        kartuKelola.setOnClickListener { bukaHalaman(KelolaAdminFragment()) }
        kartuRiwayat.setOnClickListener { bukaHalaman(RiwayatFragment()) }

        view.findViewById<MaterialButton>(R.id.tombol_keluar).setOnClickListener {
            Sesi.keluar()
            tutupHalaman()
        }

        tampilkanAkun()

        Sesi.cekPeran { ok, pesan ->
            aman {
                if (!ok && Sesi.peran.isEmpty()) {
                    Sesi.keluar()
                    kabar(pesan)
                    tutupHalaman()
                } else {
                    tampilkanAkun()
                }
            }
        }
    }

    override fun onStart() {
        super.onStart()
        (requireActivity() as AppCompatActivity).supportActionBar?.title = getString(R.string.judul_panel_admin)
    }

    private fun tampilkanAkun() {
        akun.text = Sesi.email + " (" + Sesi.labelPeran() + ")"
        val tampilSuper = if (Sesi.superAdmin()) View.VISIBLE else View.GONE
        kartuKelola.visibility = tampilSuper
        kartuRiwayat.visibility = tampilSuper
    }

    private fun pasang(view: View, idKartu: Int, kunci: String) {
        view.findViewById<View>(idKartu).setOnClickListener {
            bukaHalaman(AdminDaftarFragment.baru(kunci))
        }
    }
}
