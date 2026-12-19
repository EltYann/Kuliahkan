package com.Kuliahku.ui

import android.os.Bundle
import android.view.View
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import com.Kuliahku.R
import com.Kuliahku.data.Versi
import com.google.android.material.button.MaterialButton

class UpdateFragment : Fragment(R.layout.fragment_update) {

    companion object {
        fun baru(nama: String, tautan: String, catatan: String): UpdateFragment {
            val f = UpdateFragment()
            val b = Bundle()
            b.putString("nama", nama)
            b.putString("tautan", tautan)
            b.putString("catatan", catatan)
            f.arguments = b
            return f
        }
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val nama = arguments?.getString("nama") ?: ""
        val tautan = arguments?.getString("tautan") ?: ""
        val catatan = arguments?.getString("catatan") ?: ""

        view.findViewById<TextView>(R.id.teks_update_versi).text =
            getString(R.string.format_update_versi, Versi.namaSaatIni(requireContext()), nama)

        val kartuCatatan = view.findViewById<View>(R.id.kartu_update_catatan)
        if (catatan.isBlank()) {
            kartuCatatan.visibility = View.GONE
        } else {
            kartuCatatan.visibility = View.VISIBLE
            view.findViewById<TextView>(R.id.teks_update_catatan).text = catatan
        }

        val pesan = view.findViewById<TextView>(R.id.teks_update_pesan)
        view.findViewById<MaterialButton>(R.id.tombol_update).setOnClickListener {
            if (Versi.bukaTautan(requireContext(), tautan)) {
                pesan.visibility = View.GONE
            } else {
                pesan.visibility = View.VISIBLE
                pesan.setText(R.string.update_tautan_gagal)
            }
        }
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
