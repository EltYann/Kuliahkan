package com.Kuliahku.ui

import android.app.Activity
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.util.Log
import android.widget.Toast
import com.google.android.material.dialog.MaterialAlertDialogBuilder

object PelaporGalat {

    private const val BERKAS = "kuliahku_galat"
    private const val KUNCI = "jejak"

    fun pasang(konteks: Context) {
        val prefs = konteks.applicationContext.getSharedPreferences(BERKAS, Context.MODE_PRIVATE)
        val bawaan = Thread.getDefaultUncaughtExceptionHandler()
        Thread.setDefaultUncaughtExceptionHandler { utas, galat ->
            try {
                prefs.edit().putString(KUNCI, Log.getStackTraceString(galat)).commit()
            } catch (e: Exception) {
            }
            bawaan?.uncaughtException(utas, galat)
        }
    }

    fun tampilkanJikaAda(aktivitas: Activity) {
        val prefs = aktivitas.getSharedPreferences(BERKAS, Context.MODE_PRIVATE)
        val jejak = prefs.getString(KUNCI, null) ?: return
        prefs.edit().remove(KUNCI).apply()

        MaterialAlertDialogBuilder(aktivitas)
            .setTitle("Aplikasi tadi berhenti karena error")
            .setMessage(jejak.take(2500))
            .setNegativeButton("Tutup", null)
            .setPositiveButton("Salin") { _, _ ->
                val papan = aktivitas.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                papan.setPrimaryClip(ClipData.newPlainText("error", jejak))
                Toast.makeText(aktivitas, "Error disalin", Toast.LENGTH_SHORT).show()
            }
            .show()
    }
}
