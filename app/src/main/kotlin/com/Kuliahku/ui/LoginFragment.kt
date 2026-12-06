package com.Kuliahku.ui

import android.os.Bundle
import android.view.View
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import com.Kuliahku.MainActivity
import com.Kuliahku.R
import com.Kuliahku.data.Sesi
import com.Kuliahku.data.SupabaseClient
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText

class LoginFragment : Fragment(R.layout.fragment_login) {

    private lateinit var editNama: TextInputEditText
    private lateinit var editEmail: TextInputEditText
    private lateinit var editSandi: TextInputEditText
    private lateinit var editKode: TextInputEditText
    private lateinit var kolomNama: View
    private lateinit var kolomKode: View
    private lateinit var info: TextView
    private lateinit var tombolMasuk: MaterialButton
    private lateinit var tombolMode: MaterialButton
    private lateinit var pesan: TextView
    private var sibuk = false
    private var modeDaftar = false

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        editNama = view.findViewById(R.id.edit_nama)
        editEmail = view.findViewById(R.id.edit_email)
        editSandi = view.findViewById(R.id.edit_sandi)
        editKode = view.findViewById(R.id.edit_kode)
        kolomNama = view.findViewById(R.id.kolom_nama)
        kolomKode = view.findViewById(R.id.kolom_kode)
        info = view.findViewById(R.id.teks_info_login)
        tombolMasuk = view.findViewById(R.id.tombol_masuk)
        tombolMode = view.findViewById(R.id.tombol_mode)
        pesan = view.findViewById(R.id.teks_pesan_login)

        tombolMasuk.setOnClickListener { proses() }
        tombolMode.setOnClickListener {
            if (sibuk) return@setOnClickListener
            modeDaftar = !modeDaftar
            aturMode()
        }
        aturMode()
    }

    override fun onStart() {
        super.onStart()
        (requireActivity() as AppCompatActivity).supportActionBar?.hide()
    }

    override fun onStop() {
        (requireActivity() as AppCompatActivity).supportActionBar?.show()
        super.onStop()
    }

    private fun aturMode() {
        val tampil = if (modeDaftar) View.VISIBLE else View.GONE
        kolomNama.visibility = tampil
        kolomKode.visibility = tampil
        info.setText(if (modeDaftar) R.string.login_info_daftar else R.string.login_info)
        tombolMasuk.setText(if (modeDaftar) R.string.login_tombol_daftar else R.string.login_masuk)
        tombolMode.setText(if (modeDaftar) R.string.login_ke_masuk else R.string.login_daftar)
        pesan.text = ""
    }

    private fun atur(sedangProses: Boolean) {
        sibuk = sedangProses
        tombolMasuk.isEnabled = !sedangProses
        tombolMode.isEnabled = !sedangProses
    }

    private fun proses() {
        if (sibuk) return
        if (!SupabaseClient.siap()) {
            pesan.setText(R.string.koneksi_belum_isi)
            return
        }
        val ident = editEmail.text.toString().trim()
        val sandi = editSandi.text.toString()
        val nama = editNama.text.toString().trim()
        val kode = editKode.text.toString().trim()

        if (ident.isEmpty() || sandi.isEmpty()) {
            pesan.setText(R.string.login_kosong)
            return
        }
        if (modeDaftar && (nama.isEmpty() || kode.isEmpty())) {
            pesan.setText(R.string.login_kosong_daftar)
            return
        }
        if (modeDaftar && sandi.length < 6) {
            pesan.setText(R.string.login_sandi_pendek)
            return
        }

        atur(true)
        pesan.setText(R.string.login_memproses)

        val hasil: (Boolean, String) -> Unit = { ok, teks ->
            aman {
                atur(false)
                if (ok) {
                    (requireActivity() as MainActivity).sesudahMasuk()
                } else {
                    if (Sesi.masuk()) Sesi.keluar(false)
                    pesan.text = teks
                }
            }
        }

        if (modeDaftar) {
            Sesi.daftar(ident, sandi, nama, kode, hasil)
        } else {
            Sesi.login(ident, sandi, hasil)
        }
    }
}
