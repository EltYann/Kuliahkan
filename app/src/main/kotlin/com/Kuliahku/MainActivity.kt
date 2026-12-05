package com.Kuliahku

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import com.Kuliahku.ui.HalamanFragment
import com.google.android.material.bottomnavigation.BottomNavigationView

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val nav = findViewById<BottomNavigationView>(R.id.bottom_nav)
        nav.setOnItemSelectedListener { item ->
            tampilkan(buatHalaman(item.itemId))
            true
        }

        if (savedInstanceState == null) {
            nav.selectedItemId = R.id.nav_beranda
        }
    }

    private fun buatHalaman(idMenu: Int): Fragment {
        return when (idMenu) {
            R.id.nav_jadwal -> HalamanFragment.baru(
                getString(R.string.judul_jadwal),
                getString(R.string.isi_jadwal)
            )
            R.id.nav_tugas -> HalamanFragment.baru(
                getString(R.string.judul_tugas),
                getString(R.string.isi_tugas)
            )
            R.id.nav_materi -> HalamanFragment.baru(
                getString(R.string.judul_materi),
                getString(R.string.isi_materi)
            )
            R.id.nav_lainnya -> HalamanFragment.baru(
                getString(R.string.judul_lainnya),
                getString(R.string.isi_lainnya)
            )
            else -> HalamanFragment.baru(
                getString(R.string.judul_beranda),
                getString(R.string.isi_beranda)
            )
        }
    }

    private fun tampilkan(fragment: Fragment) {
        supportFragmentManager.beginTransaction()
            .replace(R.id.container, fragment)
            .commit()
    }
}
