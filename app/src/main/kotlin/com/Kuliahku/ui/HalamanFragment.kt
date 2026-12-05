package com.Kuliahku.ui

import android.os.Bundle
import android.view.View
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import com.Kuliahku.R

class HalamanFragment : Fragment(R.layout.fragment_halaman) {

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        view.findViewById<TextView>(R.id.teks_judul).text = arguments?.getString(ARG_JUDUL).orEmpty()
        view.findViewById<TextView>(R.id.teks_isi).text = arguments?.getString(ARG_ISI).orEmpty()
    }

    override fun onStart() {
        super.onStart()
        val judul = arguments?.getString(ARG_JUDUL).orEmpty()
        (requireActivity() as AppCompatActivity).supportActionBar?.title = judul
    }

    companion object {
        private const val ARG_JUDUL = "judul"
        private const val ARG_ISI = "isi"

        fun baru(judul: String, isi: String): HalamanFragment {
            val fragment = HalamanFragment()
            val data = Bundle()
            data.putString(ARG_JUDUL, judul)
            data.putString(ARG_ISI, isi)
            fragment.arguments = data
            return fragment
        }
    }
}
