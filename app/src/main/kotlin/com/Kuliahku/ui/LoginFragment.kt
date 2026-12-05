package com.Kuliahku.ui

import android.os.Bundle
import android.view.View
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import com.Kuliahku.R
import com.Kuliahku.data.Sesi
import com.Kuliahku.data.SupabaseClient
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText

class LoginFragment : Fragment(R.layout.fragment_login) {

    private lateinit var editEmail: TextInputEditText
    private lateinit var editSandi: TextInputEditText
    private lateinit var tombolMasuk: MaterialButton
    private lateinit var tombolDaftar: MaterialButton
    private lateinit var pesan: TextView
    private var sibuk = false

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        editEmail = view.findViewById(R.id.edit_email)
        editSandi = view.findViewById(R.id.edit_sandi)
        tombolMasuk = view.findViewById(R.id.tombol_masuk)
        tombolDaftar = view.findViewById(R.id.tombol_daftar)
        pesan = view.findViewById(R.id.teks_pesan_login)

        tombolMasuk.setOnClickListener { proses(false) }
        tombolDaftar.setOnClickListener { proses(true) }
    }

    override fun onStart() {
        super.onStart()
        (requireActivity() as AppCompatActivity).supportActionBar?.title = getString(R.string.judul_login)
    }

    private fun atur(sedangProses: Boolean) {
        sibuk = sedangProses
        tombolMasuk.isEnabled = !sedangProses
        tombolDaftar.isEnabled = !sedangProses
    }

    private fun proses(daftar: Boolean) {
        if (sibuk) return
        if (!SupabaseClient.siap()) {
            pesan.setText(R.string.koneksi_belum_isi)
            return
        }
        val surel = editEmail.text.toString().trim()
        val sandi = editSandi.text.toString()
        if (surel.isEmpty() || sandi.isEmpty()) {
            pesan.setText(R.string.login_kosong)
            return
        }
        if (daftar && sandi.length < 6) {
            pesan.setText(R.string.login_sandi_pendek)
            return
        }

        atur(true)
        pesan.setText(R.string.login_memproses)

        if (daftar) {
            Sesi.daftar(surel, sandi) { ok, teks ->
                aman {
                    atur(false)
                    pesan.text = teks
                    if (ok) editSandi.setText("")
                }
            }
        } else {
            Sesi.login(surel, sandi) { ok, teks ->
                aman {
                    atur(false)
                    if (ok) {
                        tutupHalaman()
                        bukaHalaman(AdminMenuFragment())
                    } else {
                        if (Sesi.masuk() && !Sesi.admin()) Sesi.keluar()
                        pesan.text = teks
                    }
                }
            }
        }
    }
}
