package com.Kuliahku.ui

import android.os.Bundle
import android.text.InputType
import android.view.View
import android.widget.EditText
import android.widget.FrameLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import com.Kuliahku.R
import com.Kuliahku.data.Sesi
import com.Kuliahku.data.Versi
import com.google.android.material.button.MaterialButton
import com.google.android.material.dialog.MaterialAlertDialogBuilder

class LainnyaFragment : Fragment(R.layout.fragment_lainnya) {

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        view.findViewById<View>(R.id.menu_ujian).setOnClickListener { buka(UjianFragment()) }
        view.findViewById<View>(R.id.menu_kelompok).setOnClickListener { buka(KelompokFragment()) }
        view.findViewById<View>(R.id.menu_nilai).setOnClickListener { buka(KalkulatorFragment()) }
        view.findViewById<View>(R.id.menu_pengumuman).setOnClickListener { buka(PengumumanFragment()) }
        view.findViewById<View>(R.id.menu_koneksi).setOnClickListener { buka(KoneksiFragment()) }
        view.findViewById<View>(R.id.menu_admin).setOnClickListener { buka(AdminMenuFragment()) }
        view.findViewById<MaterialButton>(R.id.tombol_ubah_sandi).setOnClickListener { dialogUbahSandi() }
        view.findViewById<MaterialButton>(R.id.tombol_keluar_akun).setOnClickListener { dialogKeluar() }
        val konteks = requireContext()
        view.findViewById<TextView>(R.id.teks_versi).text =
            getString(R.string.format_versi_app, Versi.namaSaatIni(konteks), Versi.kodeSaatIni(konteks))
    }

    override fun onStart() {
        super.onStart()
        (requireActivity() as AppCompatActivity).supportActionBar?.title = getString(R.string.judul_lainnya)
        isiAkun(requireView())
    }

    private fun isiAkun(view: View) {
        val tombolPerbarui = view.findViewById<MaterialButton>(R.id.tombol_perbarui)
        val baru = Versi.tersedia(requireContext())
        if (baru == null) {
            tombolPerbarui.visibility = View.GONE
        } else {
            tombolPerbarui.visibility = View.VISIBLE
            tombolPerbarui.text = getString(R.string.format_tombol_perbarui, baru.nama)
            tombolPerbarui.setOnClickListener {
                buka(UpdateFragment.baru(baru.nama, baru.tautan, baru.apk, baru.catatan, false))
            }
        }
        view.findViewById<TextView>(R.id.teks_akun_nama).text = Sesi.namaTampil()
        val bagian = ArrayList<String>()
        if (Sesi.nim.isNotBlank()) bagian.add(Sesi.nim)
        if (Sesi.kelasNama.isNotBlank()) bagian.add(Sesi.kelasNama)
        bagian.add(Sesi.labelPeran())
        view.findViewById<TextView>(R.id.teks_akun_info).text = bagian.joinToString(" - ")
        view.findViewById<View>(R.id.menu_admin).visibility = if (Sesi.admin()) View.VISIBLE else View.GONE
    }

    private fun dialogKeluar() {
        MaterialAlertDialogBuilder(requireContext())
            .setTitle(R.string.akun_keluar_judul)
            .setNegativeButton(R.string.admin_batal, null)
            .setPositiveButton(R.string.akun_keluar) { _, _ -> Sesi.keluar() }
            .show()
    }

    private fun dialogUbahSandi() {
        val konteks = requireContext()
        val kotak = EditText(konteks)
        kotak.hint = getString(R.string.akun_sandi_baru)
        kotak.inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD
        val jarak = (24 * resources.displayMetrics.density).toInt()
        val bungkus = FrameLayout(konteks)
        bungkus.setPadding(jarak, jarak / 2, jarak, 0)
        bungkus.addView(kotak)

        MaterialAlertDialogBuilder(konteks)
            .setTitle(R.string.akun_ubah_sandi)
            .setView(bungkus)
            .setNegativeButton(R.string.admin_batal, null)
            .setPositiveButton(R.string.akun_simpan) { _, _ ->
                val baru = kotak.text.toString()
                if (baru.length < 6) {
                    kabar(getString(R.string.login_sandi_pendek))
                } else {
                    Sesi.ubahSandi(baru) { ok, pesan ->
                        aman { kabar(if (ok) getString(R.string.akun_sandi_ok) else pesan) }
                    }
                }
            }
            .show()
    }

    private fun buka(halaman: Fragment) {
        parentFragmentManager.beginTransaction()
            .replace(R.id.container, halaman)
            .addToBackStack(null)
            .commit()
    }
}
