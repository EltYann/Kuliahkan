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
import com.Kuliahku.data.Latar
import com.Kuliahku.data.Pemasang
import com.Kuliahku.data.Repo
import com.Kuliahku.data.Sesi
import com.Kuliahku.data.Versi
import com.Kuliahku.ui.BerandaFragment
import com.Kuliahku.ui.JadwalFragment
import com.Kuliahku.ui.LainnyaFragment
import com.Kuliahku.ui.LoginFragment
import com.Kuliahku.ui.PelaporGalat
import com.Kuliahku.ui.MateriFragment
import com.Kuliahku.ui.TugasFragment
import com.Kuliahku.ui.UpdateFragment
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.bottomnavigation.BottomNavigationView

class MainActivity : AppCompatActivity() {

    private lateinit var nav: BottomNavigationView
    private var layarLogin = false
    private var layarUpdate = false
    private var tertunda = false
    private var terakhirCekVersi = 0L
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
        Pemasang.bersihkan(this)
        Sesi.mulai(this)
        Repo.mulai(this)
        if (Sesi.masuk()) Latar.jadwalkan(this)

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

        val simpanan = Versi.tersimpan(this)
        if (simpanan != null && Versi.wajib(this, simpanan)) {
            tampilkanUpdate(simpanan)
        }
        mintaIzinNotifikasi()
    }

    override fun onResume() {
        super.onResume()
        pengatur.removeCallbacks(pemuat)
        pengatur.post(pemuat)
        if (tertunda) {
            tertunda = false
            ulangiHalaman()
        }
        periksaVersi()
    }

    private fun kosongkanTumpukan() {
        if (!supportFragmentManager.isStateSaved) {
            supportFragmentManager.popBackStack(null, FragmentManager.POP_BACK_STACK_INCLUSIVE)
        }
    }

    private fun periksaVersi() {
        val sekarang = System.currentTimeMillis()
        if (!layarUpdate && sekarang - terakhirCekVersi < 30L * 60L * 1000L) return
        terakhirCekVersi = sekarang
        Versi.cek(this) { info ->
            if (info == null || isFinishing || isDestroyed) return@cek
            if (Versi.wajib(this, info)) {
                if (!layarUpdate) tampilkanUpdate(info)
            } else if (layarUpdate) {
                layarUpdate = false
                recreate()
            } else if (info.terbaru > Versi.kodeSaatIni(this)) {
                tawarkanUpdate(info)
            }
        }
    }

    private fun tampilkanUpdate(info: Versi.Info) {
        if (isFinishing || isDestroyed) return
        layarUpdate = true
        layarLogin = false
        nav.visibility = View.GONE
        kosongkanTumpukan()
        supportFragmentManager.beginTransaction()
            .replace(R.id.container, UpdateFragment.baru(info.nama, info.tautan, info.apk, info.catatan, true))
            .commitAllowingStateLoss()
    }

    private fun tawarkanUpdate(info: Versi.Info) {
        val prefs = getSharedPreferences("kuliahku_lokal", MODE_PRIVATE)
        val sekarang = System.currentTimeMillis()
        val sama = prefs.getInt("versi_ditawarkan", 0) == info.terbaru
        if (sama && sekarang - prefs.getLong("waktu_ditawarkan", 0L) < 12L * 60L * 60L * 1000L) return
        prefs.edit()
            .putInt("versi_ditawarkan", info.terbaru)
            .putLong("waktu_ditawarkan", sekarang)
            .apply()
        MaterialAlertDialogBuilder(this)
            .setTitle(R.string.dialog_versi_judul)
            .setMessage(getString(R.string.format_dialog_versi, info.nama, info.catatan))
            .setNegativeButton(R.string.dialog_nanti, null)
            .setPositiveButton(R.string.dialog_unduh) { _, _ ->
                supportFragmentManager.beginTransaction()
                    .replace(R.id.container, UpdateFragment.baru(info.nama, info.tautan, info.apk, info.catatan, false))
                    .addToBackStack(null)
                    .commitAllowingStateLoss()
            }
            .show()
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
        if (isFinishing || isDestroyed || layarUpdate) return
        layarLogin = true
        nav.visibility = View.GONE
        kosongkanTumpukan()
        supportFragmentManager.beginTransaction()
            .replace(R.id.container, LoginFragment())
            .commitAllowingStateLoss()
    }

    fun sesudahMasuk() {
        if (isFinishing || isDestroyed || layarUpdate) return
        layarLogin = false
        Latar.jadwalkan(this)
        nav.visibility = View.VISIBLE
        nav.selectedItemId = R.id.nav_beranda
        tampilkan(buatHalaman(R.id.nav_beranda))
        Repo.segarkan { }
    }

    private fun ulangiHalaman() {
        if (isFinishing || isDestroyed) return
        if (layarLogin || layarUpdate || !Sesi.masuk()) return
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
        if (layarUpdate) return
        if (supportFragmentManager.isStateSaved) {
            tertunda = true
            return
        }
        kosongkanTumpukan()
        supportFragmentManager.beginTransaction()
            .replace(R.id.container, fragment)
            .commitAllowingStateLoss()
    }
}
