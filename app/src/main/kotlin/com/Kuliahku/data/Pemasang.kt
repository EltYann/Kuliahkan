package com.Kuliahku.data

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import androidx.core.content.FileProvider
import java.io.File
import java.net.HttpURLConnection
import java.net.URL

object Pemasang {

    private const val OTORITAS = "com.Kuliahku.berkas"
    private val utama = Handler(Looper.getMainLooper())

    private fun folder(konteks: Context): File {
        val f = File(konteks.cacheDir, "unduhan")
        f.mkdirs()
        return f
    }

    fun bersihkan(konteks: Context) {
        try {
            File(folder(konteks), "Kuliahku.apk").delete()
        } catch (e: Exception) {
        }
    }

    fun izinPasang(konteks: Context): Boolean {
        if (Build.VERSION.SDK_INT < 26) return true
        return konteks.packageManager.canRequestPackageInstalls()
    }

    fun bukaPengaturanIzin(konteks: Context) {
        try {
            val intent = Intent(
                Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                Uri.parse("package:" + konteks.packageName)
            )
            konteks.startActivity(intent)
        } catch (e: Exception) {
        }
    }

    fun unduh(
        konteks: Context,
        alamat: String,
        kemajuan: (Int) -> Unit,
        selesai: (File?, String) -> Unit
    ) {
        val app = konteks.applicationContext
        Thread {
            var pesan = ""
            var hasil: File? = null
            try {
                val tujuan = File(folder(app), "Kuliahku.apk")
                if (tujuan.exists()) tujuan.delete()
                val koneksi = URL(alamat).openConnection() as HttpURLConnection
                koneksi.connectTimeout = 15000
                koneksi.readTimeout = 30000
                val kode = koneksi.responseCode
                if (kode !in 200..299) {
                    pesan = "HTTP " + kode
                } else {
                    val total = koneksi.contentLengthLong
                    koneksi.inputStream.use { masuk ->
                        tujuan.outputStream().use { keluar ->
                            val penampung = ByteArray(16384)
                            var jumlah = 0L
                            var terakhir = -1
                            while (true) {
                                val terbaca = masuk.read(penampung)
                                if (terbaca < 0) break
                                keluar.write(penampung, 0, terbaca)
                                jumlah += terbaca
                                if (total > 0) {
                                    val persen = (jumlah * 100L / total).toInt()
                                    if (persen != terakhir) {
                                        terakhir = persen
                                        utama.post { kemajuan(persen) }
                                    }
                                }
                            }
                        }
                    }
                    hasil = tujuan
                }
                koneksi.disconnect()
            } catch (e: Exception) {
                hasil = null
                pesan = e.message ?: e.javaClass.simpleName
            }
            utama.post { selesai(hasil, pesan) }
        }.start()
    }

    @Suppress("DEPRECATION")
    fun apkSah(konteks: Context, berkas: File): Boolean {
        return try {
            val info = konteks.packageManager.getPackageArchiveInfo(berkas.absolutePath, 0) ?: return false
            if (info.packageName != konteks.packageName) return false
            val kode = if (Build.VERSION.SDK_INT >= 28) info.longVersionCode.toInt() else info.versionCode
            kode > Versi.kodeSaatIni(konteks)
        } catch (e: Exception) {
            false
        }
    }

    fun pasang(konteks: Context, berkas: File): Boolean {
        return try {
            val uri = FileProvider.getUriForFile(konteks, OTORITAS, berkas)
            val intent = Intent(Intent.ACTION_VIEW)
            intent.setDataAndType(uri, "application/vnd.android.package-archive")
            intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            konteks.startActivity(intent)
            true
        } catch (e: Exception) {
            false
        }
    }
}
