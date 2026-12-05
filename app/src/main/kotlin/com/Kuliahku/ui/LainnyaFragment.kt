package com.Kuliahku.ui

import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import com.Kuliahku.R
import com.Kuliahku.data.Sesi

class LainnyaFragment : Fragment(R.layout.fragment_lainnya) {

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        view.findViewById<View>(R.id.menu_ujian).setOnClickListener { buka(UjianFragment()) }
        view.findViewById<View>(R.id.menu_kelompok).setOnClickListener { buka(KelompokFragment()) }
        view.findViewById<View>(R.id.menu_nilai).setOnClickListener { buka(KalkulatorFragment()) }
        view.findViewById<View>(R.id.menu_pengumuman).setOnClickListener { buka(PengumumanFragment()) }
        view.findViewById<View>(R.id.menu_koneksi).setOnClickListener { buka(KoneksiFragment()) }
        view.findViewById<View>(R.id.menu_admin).setOnClickListener {
            if (Sesi.masuk()) buka(AdminMenuFragment()) else buka(LoginFragment())
        }
    }

    override fun onStart() {
        super.onStart()
        (requireActivity() as AppCompatActivity).supportActionBar?.title = getString(R.string.judul_lainnya)
    }

    private fun buka(halaman: Fragment) {
        parentFragmentManager.beginTransaction()
            .replace(R.id.container, halaman)
            .addToBackStack(null)
            .commit()
    }
}
