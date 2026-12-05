package com.Kuliahku.data

import android.content.Context

class StatusStore(context: Context) {

    private val prefs = context.applicationContext
        .getSharedPreferences("kuliahku_lokal", Context.MODE_PRIVATE)

    fun ambil(idTugas: Int): Int {
        return prefs.getInt(kunci(idTugas), StatusTugas.BELUM)
    }

    fun simpan(idTugas: Int, status: Int) {
        prefs.edit().putInt(kunci(idTugas), status).apply()
    }

    private fun kunci(idTugas: Int): String = "status_tugas_" + idTugas
}
