package com.Kuliahku.data

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Handler
import android.os.Looper

object Latar {

    private const val KODE = 4242
    private const val JARAK_MS = 30L * 60L * 1000L

    private fun bikinIntent(konteks: Context): PendingIntent {
        return PendingIntent.getBroadcast(
            konteks, KODE, Intent(konteks, SinkronReceiver::class.java),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
    }

    fun jadwalkan(konteks: Context) {
        val app = konteks.applicationContext
        val alarm = app.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        alarm.setAndAllowWhileIdle(
            AlarmManager.RTC_WAKEUP,
            System.currentTimeMillis() + JARAK_MS,
            bikinIntent(app)
        )
    }
}

class SinkronReceiver : BroadcastReceiver() {

    override fun onReceive(konteks: Context, intent: Intent) {
        val app = konteks.applicationContext
        if (!Sesi.masuk()) {
            Sesi.mulai(app)
            Repo.mulai(app)
        }
        if (!Sesi.masuk()) return

        Latar.jadwalkan(app)

        val hasil = goAsync()
        var selesai = false

        fun akhiri() {
            if (!selesai) {
                selesai = true
                hasil.finish()
            }
        }

        Handler(Looper.getMainLooper()).postDelayed({ akhiri() }, 25000L)
        Repo.segarkan {
            if (!Repo.offline && Repo.terakhirBerhasil > 0L) {
                Pengingat.periksaPengumuman(app, true)
            }
            akhiri()
        }
    }
}
