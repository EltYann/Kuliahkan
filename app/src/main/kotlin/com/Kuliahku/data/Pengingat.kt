package com.Kuliahku.data

import android.Manifest
import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import com.Kuliahku.MainActivity
import com.Kuliahku.R
import java.util.Calendar

object Pengingat {

    private const val SALURAN = "pengingat_kuliahku"
    private const val BERKAS = "kuliahku_pengingat"
    private const val BATAS_ALARM = 120
    private const val SALURAN_PENGUMUMAN = "pengumuman_kuliahku"
    private const val BERKAS_KABAR = "kuliahku_kabar"
    private const val JARAK_MAKSIMAL_MS = 60L * 24L * 60L * 60L * 1000L

    private fun bikinIntent(konteks: Context, kode: Int, jenis: String, id: String, judul: String, isi: String): PendingIntent {
        val intent = Intent(konteks, PengingatReceiver::class.java)
        intent.putExtra("jenis", jenis)
        intent.putExtra("id", id)
        intent.putExtra("judul", judul)
        intent.putExtra("isi", isi)
        intent.putExtra("kode", kode)
        return PendingIntent.getBroadcast(
            konteks, kode, intent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
    }

    private fun jamDelapanSebelum(millis: Long): Long {
        val kal = Calendar.getInstance()
        kal.timeInMillis = millis
        kal.add(Calendar.DAY_OF_YEAR, -1)
        kal.set(Calendar.HOUR_OF_DAY, 8)
        kal.set(Calendar.MINUTE, 0)
        kal.set(Calendar.SECOND, 0)
        kal.set(Calendar.MILLISECOND, 0)
        return kal.timeInMillis
    }

    fun jadwalkan(konteks: Context) {
        val app = konteks.applicationContext
        val alarm = app.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val prefs = app.getSharedPreferences(BERKAS, Context.MODE_PRIVATE)

        val lama = prefs.getStringSet("kode", emptySet()) ?: emptySet<String>()
        for (kode in lama) {
            val angka = kode.toIntOrNull() ?: continue
            alarm.cancel(bikinIntent(app, angka, "", "", "", ""))
        }

        val sekarang = System.currentTimeMillis()
        val baru = HashSet<String>()

        fun pasang(kunci: String, waktu: Long, jenis: String, id: String, judul: String, isi: String) {
            if (waktu <= sekarang) return
            if (waktu - sekarang > JARAK_MAKSIMAL_MS) return
            if (baru.size >= BATAS_ALARM) return
            val kode = kunci.hashCode()
            val pi = bikinIntent(app, kode, jenis, id, judul, isi)
            alarm.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, waktu, pi)
            baru.add(kode.toString())
        }

        for (t in Repo.tugas) {
            val isi = t.judul + " (" + t.matkul + ")"
            pasang("t1:" + t.id, jamDelapanSebelum(t.deadline), "tugas", t.id, "Deadline tugas besok", isi)
            if (t.pengingat > 0L) {
                val isiManual = isi + ", deadline " + Tanggal.formatWaktu(t.deadline)
                pasang("t3:" + t.id, t.pengingat, "tugas", t.id, "Pengingat tugas", isiManual)
            } else {
                pasang("t2:" + t.id, t.deadline - 3L * 60L * 60L * 1000L, "tugas", t.id, "Deadline tugas 3 jam lagi", isi)
            }
        }
        for (u in Repo.ujian) {
            val isi = u.jenis + " " + u.matkul + ", pukul " + u.mulai + ", " + u.ruangan
            pasang("u1:" + u.id, jamDelapanSebelum(u.tanggal), "ujian", u.id, "Ujian besok", isi)
        }

        prefs.edit().putStringSet("kode", baru).apply()
    }

    fun periksaPengumuman(konteks: Context, tampil: Boolean) {
        val app = konteks.applicationContext
        val prefs = app.getSharedPreferences(BERKAS_KABAR, Context.MODE_PRIVATE)
        val awal = !prefs.contains("diketahui")
        val diketahui = HashSet<String>(prefs.getStringSet("diketahui", emptySet()) ?: emptySet<String>())
        val sekarang = System.currentTimeMillis()
        var berubah = false
        for (p in Repo.pengumuman) {
            if (!p.terbit) continue
            if (diketahui.contains(p.id)) continue
            diketahui.add(p.id)
            berubah = true
            val baru = sekarang - p.tanggal < 3L * 24L * 60L * 60L * 1000L
            if (tampil && !awal && baru) {
                val isi = if (p.isi.isBlank()) p.judul else p.isi
                tampilkanPengumuman(app, "Pengumuman: " + p.judul, isi, p.id.hashCode())
            }
        }
        if (berubah || awal) {
            prefs.edit().putStringSet("diketahui", diketahui).apply()
        }
    }

    private fun tampilkanPengumuman(konteks: Context, judul: String, isi: String, kode: Int) {
        if (Build.VERSION.SDK_INT >= 33 &&
            konteks.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) {
            return
        }
        val pengelola = konteks.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        if (Build.VERSION.SDK_INT >= 26) {
            val saluran = NotificationChannel(SALURAN_PENGUMUMAN, "Pengumuman kelas", NotificationManager.IMPORTANCE_HIGH)
            pengelola.createNotificationChannel(saluran)
        }
        val buka = PendingIntent.getActivity(
            konteks, 0, Intent(konteks, MainActivity::class.java),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        val notifikasi = NotificationCompat.Builder(konteks, SALURAN_PENGUMUMAN)
            .setSmallIcon(R.drawable.ic_i_lonceng)
            .setContentTitle(judul)
            .setContentText(isi)
            .setStyle(NotificationCompat.BigTextStyle().bigText(isi))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(buka)
            .setAutoCancel(true)
            .build()
        pengelola.notify(kode, notifikasi)
    }

    fun tampilkan(konteks: Context, judul: String, isi: String, kode: Int) {
        if (Build.VERSION.SDK_INT >= 33 &&
            konteks.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) {
            return
        }
        val pengelola = konteks.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        if (Build.VERSION.SDK_INT >= 26) {
            val saluran = NotificationChannel(SALURAN, "Pengingat deadline dan ujian", NotificationManager.IMPORTANCE_DEFAULT)
            pengelola.createNotificationChannel(saluran)
        }
        val buka = PendingIntent.getActivity(
            konteks, 0, Intent(konteks, MainActivity::class.java),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        val notifikasi = NotificationCompat.Builder(konteks, SALURAN)
            .setSmallIcon(R.drawable.ic_nav_tugas)
            .setContentTitle(judul)
            .setContentText(isi)
            .setStyle(NotificationCompat.BigTextStyle().bigText(isi))
            .setContentIntent(buka)
            .setAutoCancel(true)
            .build()
        pengelola.notify(kode, notifikasi)
    }
}

class PengingatReceiver : BroadcastReceiver() {

    override fun onReceive(konteks: Context, intent: Intent) {
        val jenis = intent.getStringExtra("jenis") ?: return
        val id = intent.getStringExtra("id") ?: ""
        val judul = intent.getStringExtra("judul") ?: return
        val isi = intent.getStringExtra("isi") ?: ""
        val kode = intent.getIntExtra("kode", 0)

        if (jenis == "tugas" && StatusStore(konteks).ambil(id) == StatusTugas.SELESAI) return
        Pengingat.tampilkan(konteks, judul, isi, kode)
    }
}

class BootReceiver : BroadcastReceiver() {

    override fun onReceive(konteks: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED) {
            Sesi.mulai(konteks)
            Repo.mulai(konteks)
            if (Sesi.masuk()) Latar.jadwalkan(konteks)
        }
    }
}
