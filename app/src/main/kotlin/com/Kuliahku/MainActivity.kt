package com.Kuliahku

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentManager
import com.Kuliahku.ui.BerandaFragment
import com.Kuliahku.ui.JadwalFragment
import com.Kuliahku.ui.LainnyaFragment
import com.Kuliahku.ui.MateriFragment
import com.Kuliahku.ui.TugasFragment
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
            .commit()
    }
}
