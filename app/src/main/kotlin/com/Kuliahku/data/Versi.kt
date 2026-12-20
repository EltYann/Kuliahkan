package com.Kuliahku.data

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import org.json.JSONObject

object Versi {

    class Info(
        val minimal: Int,
        val terbaru: Int,
        val nama: String,
        val tautan: String,
        val catatan: String,
        val apk: String
    )

    private const val BERKAS = "kuliahku_versi"

    @Suppress("DEPRECATION")
    fun kodeSaatIni(konteks: Context): Int {
        return try {
            val info = konteks.packageManager.getPackageInfo(konteks.packageName, 0)
            if (Build.VERSION.SDK_INT >= 28) info.longVersionCode.toInt() else info.versionCode
        } catch (e: Exception) {
            0
        }
    }

    fun namaSaatIni(konteks: Context): String {
        return try {
            konteks.packageManager.getPackageInfo(konteks.packageName, 0).versionName ?: ""
        } catch (e: Exception) {
            ""
        }
    }

    fun tersedia(konteks: Context): Info? {
        val info = tersimpan(konteks) ?: return null
        return if (info.terbaru > kodeSaatIni(konteks)) info else null
    }

    fun wajib(konteks: Context, info: Info): Boolean {
        return info.minimal > kodeSaatIni(konteks)
    }

    fun tersimpan(konteks: Context): Info? {
        val p = konteks.applicationContext.getSharedPreferences(BERKAS, Context.MODE_PRIVATE)
        if (!p.contains("minimal")) return null
        return Info(
            p.getInt("minimal", 0),
            p.getInt("terbaru", 0),
            p.getString("nama", "") ?: "",
            p.getString("tautan", "") ?: "",
            p.getString("catatan", "") ?: "",
            p.getString("apk", "") ?: ""
        )
    }

    private fun simpan(konteks: Context, info: Info) {
        konteks.applicationContext.getSharedPreferences(BERKAS, Context.MODE_PRIVATE).edit()
            .putInt("minimal", info.minimal)
            .putInt("terbaru", info.terbaru)
            .putString("nama", info.nama)
            .putString("tautan", info.tautan)
            .putString("catatan", info.catatan)
            .putString("apk", info.apk)
            .apply()
    }

    private fun urai(isi: String): Info? {
        return try {
            val j = JSONObject(isi)
            Info(
                j.getInt("versi_minimal"),
                j.getInt("versi_terbaru"),
                j.optString("nama_versi", ""),
                j.optString("tautan", ""),
                j.optString("catatan", ""),
                j.optString("tautan_apk", "")
            )
        } catch (e: Exception) {
            null
        }
    }

    fun cek(konteks: Context, selesai: (Info?) -> Unit) {
        if (!SupabaseClient.siap()) {
            selesai(null)
            return
        }
        SupabaseClient.minta(
            "POST", "rest/v1/rpc/cek_versi", "{}", null, emptyMap(),
            { isi ->
                val info = urai(isi)
                if (info != null) simpan(konteks, info)
                selesai(info)
            },
            { _, _ -> selesai(null) }
        )
    }

    fun bukaTautan(konteks: Context, tautan: String): Boolean {
        val alamat = tautan.trim()
        if (!alamat.startsWith("https://") && !alamat.startsWith("http://")) return false
        return try {
            konteks.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(alamat)))
            true
        } catch (e: Exception) {
            false
        }
    }
}
