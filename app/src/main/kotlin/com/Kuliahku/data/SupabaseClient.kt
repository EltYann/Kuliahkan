package com.Kuliahku.data

import android.os.Handler
import android.os.Looper
import java.net.HttpURLConnection
import java.net.URL
import org.json.JSONObject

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
        minta("GET", "rest/v1/" + jalur, null, null, emptyMap(), sukses, gagal)
    }

    fun minta(
        metode: String,
        jalur: String,
        isi: String?,
        token: String?,
        ekstra: Map<String, String>,
        sukses: (String) -> Unit,
        gagal: (Int, String) -> Unit
    ) {
        Thread {
            var kode = 0
            var balasan = ""
            var galatJaringan: String? = null
            try {
                val alamat = SupabaseConfig.ALAMAT.trimEnd('/') + "/" + jalur
                val koneksi = URL(alamat).openConnection() as HttpURLConnection
                koneksi.requestMethod = metode
                koneksi.connectTimeout = 10000
                koneksi.readTimeout = 15000
                koneksi.setRequestProperty("apikey", SupabaseConfig.KUNCI_ANON)
                koneksi.setRequestProperty("Accept", "application/json")
                if (token != null) {
                    koneksi.setRequestProperty("Authorization", "Bearer " + token)
                } else if (SupabaseConfig.KUNCI_ANON.startsWith("eyJ")) {
                    koneksi.setRequestProperty("Authorization", "Bearer " + SupabaseConfig.KUNCI_ANON)
                }
                for ((nama, nilai) in ekstra) {
                    koneksi.setRequestProperty(nama, nilai)
                }
                if (isi != null) {
                    koneksi.doOutput = true
                    koneksi.setRequestProperty("Content-Type", "application/json")
                    koneksi.outputStream.use { it.write(isi.toByteArray(Charsets.UTF_8)) }
                }

                kode = koneksi.responseCode
                val aliran = if (kode in 200..299) koneksi.inputStream else koneksi.errorStream
                balasan = aliran?.bufferedReader()?.use { it.readText() } ?: ""
                koneksi.disconnect()
            } catch (e: Exception) {
                galatJaringan = e.message ?: e.javaClass.simpleName
            }

            utama.post {
                if (galatJaringan != null) {
                    gagal(0, galatJaringan)
                } else if (kode in 200..299) {
                    try {
                        sukses(balasan)
                    } catch (e: Exception) {
                        gagal(0, "Respons tidak bisa diproses: " + (e.message ?: e.javaClass.simpleName))
                    }
                } else {
                    gagal(kode, balasan)
                }
            }
        }.start()
    }

    fun pesanError(kode: Int, isi: String): String {
        if (kode == 0) return isi
        var pesan = isi.take(200)
        try {
            val j = JSONObject(isi)
            val kandidat = listOf("msg", "message", "error_description", "hint")
            for (nama in kandidat) {
                val teks = j.optString(nama, "")
                if (teks.isNotBlank()) {
                    pesan = teks
                    break
                }
            }
        } catch (e: Exception) {
            pesan = isi.take(200)
        }
        return "HTTP " + kode + ": " + pesan
    }
}
