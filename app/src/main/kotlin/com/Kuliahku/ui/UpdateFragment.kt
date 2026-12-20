package com.Kuliahku.ui

import android.os.Bundle
import android.view.View
import android.widget.ProgressBar
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import com.Kuliahku.R
import com.Kuliahku.data.Pemasang
import com.Kuliahku.data.Versi
import com.google.android.material.button.MaterialButton

class UpdateFragment : Fragment(R.layout.fragment_update) {

    companion object {
        fun baru(nama: String, tautan: String, apk: String, catatan: String, wajib: Boolean): UpdateFragment {
            val f = UpdateFragment()
            val b = Bundle()
            b.putString("nama", nama)
            b.putString("tautan", tautan)
            b.putString("apk", apk)
            b.putString("catatan", catatan)
            b.putBoolean("wajib", wajib)
            f.arguments = b
            return f
        }
    }

    private lateinit var tombolUpdate: MaterialButton
    private lateinit var progres: ProgressBar
    private lateinit var pesan: TextView
    private var sibuk = false

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val nama = arguments?.getString("nama") ?: ""
        val tautan = arguments?.getString("tautan") ?: ""
        val apk = arguments?.getString("apk") ?: ""
        val catatan = arguments?.getString("catatan") ?: ""
        val wajib = arguments?.getBoolean("wajib", true) ?: true

        tombolUpdate = view.findViewById(R.id.tombol_update)
        progres = view.findViewById(R.id.progres_update)
        pesan = view.findViewById(R.id.teks_update_pesan)

        if (!wajib) {
            view.findViewById<TextView>(R.id.teks_update_judul).setText(R.string.dialog_versi_judul)
            view.findViewById<TextView>(R.id.teks_update_isi).setText(R.string.update_isi_opsional)
        }

        view.findViewById<TextView>(R.id.teks_update_versi).text =
            getString(R.string.format_update_versi, Versi.namaSaatIni(requireContext()), nama)

        val kartuCatatan = view.findViewById<View>(R.id.kartu_update_catatan)
        if (catatan.isBlank()) {
            kartuCatatan.visibility = View.GONE
        } else {
            kartuCatatan.visibility = View.VISIBLE
            view.findViewById<TextView>(R.id.teks_update_catatan).text = catatan
        }

        tombolUpdate.setOnClickListener { mulai(apk, tautan) }

        view.findViewById<MaterialButton>(R.id.tombol_browser).setOnClickListener {
            if (!Versi.bukaTautan(requireContext(), tautan)) {
                tampilkanPesan(getString(R.string.update_tautan_gagal))
            }
        }
    }

    private fun tampilkanPesan(teks: String) {
        pesan.visibility = View.VISIBLE
        pesan.text = teks
    }

    private fun selesaiSibuk() {
        sibuk = false
        tombolUpdate.isEnabled = true
        tombolUpdate.setText(R.string.update_tombol_pasang)
        progres.visibility = View.GONE
    }

    private fun mulai(apk: String, tautan: String) {
        if (sibuk) return
        val konteks = requireContext()
        if (apk.isBlank() || !apk.startsWith("https://")) {
            if (!Versi.bukaTautan(konteks, tautan)) {
                tampilkanPesan(getString(R.string.update_tautan_gagal))
            }
            return
        }
        if (!Pemasang.izinPasang(konteks)) {
            tampilkanPesan(getString(R.string.update_izin))
            Pemasang.bukaPengaturanIzin(konteks)
            return
        }

        sibuk = true
        pesan.visibility = View.GONE
        tombolUpdate.isEnabled = false
        tombolUpdate.setText(R.string.update_mengunduh)
        progres.isIndeterminate = true
        progres.visibility = View.VISIBLE

        Pemasang.unduh(
            konteks, apk,
            { persen ->
                if (view != null) {
                    progres.isIndeterminate = false
                    progres.progress = persen
                    tombolUpdate.text = getString(R.string.format_update_progres, persen)
                }
            },
            { berkas, galat ->
                if (view != null && context != null) {
                    selesaiSibuk()
                    val ctx = requireContext()
                    if (berkas == null) {
                        tampilkanPesan(getString(R.string.format_update_gagal, galat))
                    } else if (!Pemasang.apkSah(ctx, berkas)) {
                        tampilkanPesan(getString(R.string.update_berkas_salah))
                    } else if (!Pemasang.pasang(ctx, berkas)) {
                        tampilkanPesan(getString(R.string.update_pasang_gagal))
                    }
                }
            }
        )
    }

    override fun onStart() {
        super.onStart()
        (requireActivity() as AppCompatActivity).supportActionBar?.hide()
    }

    override fun onStop() {
        (requireActivity() as AppCompatActivity).supportActionBar?.show()
        super.onStop()
    }
}
