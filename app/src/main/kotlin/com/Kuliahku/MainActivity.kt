package com.Kuliahku

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentManager
import com.Kuliahku.data.Repo
import com.Kuliahku.data.Sesi
import com.Kuliahku.ui.BerandaFragment
import com.Kuliahku.ui.JadwalFragment
import com.Kuliahku.ui.LainnyaFragment
import com.Kuliahku.ui.PelaporGalat
import com.Kuliahku.ui.MateriFragment
import com.Kuliahku.ui.TugasFragment
import com.google.android.material.bottomnavigation.BottomNavigationView

class MainActivity : AppCompatActivity() {

    private lateinit var nav: BottomNavigationView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        PelaporGalat.pasang(this)
        Sesi.mulai(this)
        Repo.mulai(this)

        nav = findViewById(R.id.bottom_nav)
        nav.setOnItemSelectedListener { item ->
            tampilkan(buatHalaman(item.itemId))
            Repo.segarkan { }
            true
        }

        if (savedInstanceState == null) {
            nav.selectedItemId = R.id.nav_beranda
        }

        Repo.saatBerubah = { ulangiHalaman() }
        PelaporGalat.tampilkanJikaAda(this)
        Repo.segarkan { }
    }

    override fun onDestroy() {
        Repo.saatBerubah = null
        super.onDestroy()
    }

    private fun ulangiHalaman() {
        if (isFinishing || isDestroyed) return
        if (supportFragmentManager.backStackEntryCount > 0) return
        tampilkan(buatHalaman(nav.selectedItemId))
    }

    private fun buatHalaman(idMenu: Int): Fragment {
        return when (idMenu) {
            R.id.nav_jadwal -> JadwalFragment()
            R.id.nav_tugas -> TugasFragment()
            R.id.nav_materi -> MateriFragment()
            R.id.nav_lainnya -> LainnyaFragment()
            else -> BerandaFragment()
        }
    }

    private fun tampilkan(fragment: Fragment) {
        supportFragmentManager.popBackStack(null, FragmentManager.POP_BACK_STACK_INCLUSIVE)
        supportFragmentManager.beginTransaction()
            .replace(R.id.container, fragment)
            .commitAllowingStateLoss()
    }
}
