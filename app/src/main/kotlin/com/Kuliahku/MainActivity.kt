package com.Kuliahku

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentManager
import com.Kuliahku.data.Repo
import com.Kuliahku.data.Sesi
import com.Kuliahku.ui.BerandaFragment
import com.Kuliahku.ui.JadwalFragment
import com.Kuliahku.ui.LainnyaFragment
import com.Kuliahku.ui.LoginFragment
import com.Kuliahku.ui.PelaporGalat
import com.Kuliahku.ui.MateriFragment
import com.Kuliahku.ui.TugasFragment
import com.google.android.material.bottomnavigation.BottomNavigationView

class MainActivity : AppCompatActivity() {

    private lateinit var nav: BottomNavigationView
    private var layarLogin = false
    private val pengatur = Handler(Looper.getMainLooper())
    private val pemuat = object : Runnable {
        override fun run() {
            Repo.segarkan { }
            pengatur.postDelayed(this, 90000L)
        }
    }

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

        Sesi.saatKeluar = { tampilkanLogin() }

        if (!Sesi.masuk()) {
            tampilkanLogin()
        } else {
            nav.visibility = View.VISIBLE
            if (savedInstanceState == null) {
                nav.selectedItemId = R.id.nav_beranda
            }
            Sesi.segarkanAkun { _, _ -> ulangiHalaman() }
        }

        Repo.saatBerubah = { ulangiHalaman() }
        PelaporGalat.tampilkanJikaAda(this)
        mintaIzinNotifikasi()
    }

    override fun onResume() {
        super.onResume()
        pengatur.removeCallbacks(pemuat)
        pengatur.post(pemuat)
    }

    override fun onPause() {
        pengatur.removeCallbacks(pemuat)
        super.onPause()
    }

    private fun mintaIzinNotifikasi() {
        if (Build.VERSION.SDK_INT < 33) return
        if (checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED) return
        val prefs = getSharedPreferences("kuliahku_lokal", MODE_PRIVATE)
        if (prefs.getBoolean("sudah_minta_notifikasi", false)) return
        prefs.edit().putBoolean("sudah_minta_notifikasi", true).apply()
        requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), 1)
    }

    override fun onDestroy() {
        Repo.saatBerubah = null
        Sesi.saatKeluar = null
        super.onDestroy()
    }

    fun tampilkanLogin() {
        if (isFinishing || isDestroyed) return
        layarLogin = true
        nav.visibility = View.GONE
        supportFragmentManager.popBackStack(null, FragmentManager.POP_BACK_STACK_INCLUSIVE)
        supportFragmentManager.beginTransaction()
            .replace(R.id.container, LoginFragment())
            .commitAllowingStateLoss()
    }

    fun sesudahMasuk() {
        if (isFinishing || isDestroyed) return
        layarLogin = false
        nav.visibility = View.VISIBLE
        nav.selectedItemId = R.id.nav_beranda
        tampilkan(buatHalaman(R.id.nav_beranda))
        Repo.segarkan { }
    }

    private fun ulangiHalaman() {
        if (isFinishing || isDestroyed) return
        if (layarLogin || !Sesi.masuk()) return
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
