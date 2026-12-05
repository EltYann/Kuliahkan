package com.Kuliahku.data

import android.content.Context

class StatusStore(context: Context) {

    private val prefs = context.applicationContext
        .getSharedPreferences("kuliahku_lokal", Context.MODE_PRIVATE)

    fun ambil(idTugas: String): Int {
        return prefs.getInt(kunci(idTugas), StatusTugas.BELUM)
    }

    fun simpan(idTugas: String, status: Int) {
        prefs.edit().putInt(kunci(idTugas), status).apply()
    }

    fun ambilTeks(kunciTeks: String, bawaan: String): String {
        return prefs.getString(kunciTeks, bawaan) ?: bawaan
    }

    fun simpanTeks(kunciTeks: String, nilai: String) {
        prefs.edit().putString(kunciTeks, nilai).apply()
    }

    private fun kunci(idTugas: String): String = "status_tugas_" + idTugas
}
