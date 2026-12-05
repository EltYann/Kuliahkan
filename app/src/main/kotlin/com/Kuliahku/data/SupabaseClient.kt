package com.Kuliahku.data

import android.os.Handler
import android.os.Looper
import java.net.HttpURLConnection
import java.net.URL

object SupabaseClient {

    private val utama = Handler(Looper.getMainLooper())

    fun siap(): Boolean {
        return SupabaseConfig.ALAMAT.isNotBlank() && SupabaseConfig.KUNCI_ANON.isNotBlank()
    }

    fun ambil(
        jalur: String,
        sukses: (String) -> Unit,
        gagal: (Int, String) -> Unit
    ) {
        Thread {
            try {
                val alamat = SupabaseConfig.ALAMAT.trimEnd('/') + "/rest/v1/" + jalur
                val koneksi = URL(alamat).openConnection() as HttpURLConnection
                koneksi.requestMethod = "GET"
                koneksi.connectTimeout = 10000
                koneksi.readTimeout = 10000
                koneksi.setRequestProperty("apikey", SupabaseConfig.KUNCI_ANON)
                if (SupabaseConfig.KUNCI_ANON.startsWith("eyJ")) {
                    koneksi.setRequestProperty("Authorization", "Bearer " + SupabaseConfig.KUNCI_ANON)
                }
                koneksi.setRequestProperty("Accept", "application/json")

                val kode = koneksi.responseCode
                val aliran = if (kode in 200..299) koneksi.inputStream else koneksi.errorStream
                val isi = aliran?.bufferedReader()?.use { it.readText() } ?: ""
                koneksi.disconnect()

                utama.post {
                    if (kode in 200..299) sukses(isi) else gagal(kode, isi)
                }
            } catch (e: Exception) {
                val pesan = e.message ?: e.javaClass.simpleName
                utama.post { gagal(0, pesan) }
            }
        }.start()
    }
}
