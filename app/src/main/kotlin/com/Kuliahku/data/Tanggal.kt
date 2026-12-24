package com.Kuliahku.data

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

object Tanggal {

    private val formatTanggal = SimpleDateFormat("d MMM yyyy", Locale.forLanguageTag("id-ID"))

    fun awalHari(millis: Long): Long {
        val kalender = Calendar.getInstance()
        kalender.timeInMillis = millis
        kalender.set(Calendar.HOUR_OF_DAY, 0)
        kalender.set(Calendar.MINUTE, 0)
        kalender.set(Calendar.SECOND, 0)
        kalender.set(Calendar.MILLISECOND, 0)
        return kalender.timeInMillis
    }

    fun selisihHari(dari: Long, ke: Long): Int {
        val selisih = awalHari(ke) - awalHari(dari)
        return Math.round(selisih / 86400000.0).toInt()
    }

    fun format(millis: Long): String = formatTanggal.format(Date(millis))

    fun formatWaktu(millis: Long): String {
        return SimpleDateFormat("d MMM, HH:mm", Locale.forLanguageTag("id-ID")).format(Date(millis))
    }

    fun geser(jumlahHari: Int): Long {
        val kalender = Calendar.getInstance()
        kalender.add(Calendar.DAY_OF_YEAR, jumlahHari)
        return kalender.timeInMillis
    }

    fun dariIso(teks: String): Long {
        val bersih = teks.replace(Regex("\\.\\d+"), "").replace("Z", "+00:00")
        val pola = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ssXXX", Locale.US)
        return try {
            pola.parse(bersih)?.time ?: 0L
        } catch (e: Exception) {
            0L
        }
    }

    fun keIso(millis: Long): String {
        val pola = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ssXXX", Locale.US)
        return pola.format(Date(millis))
    }

    fun dariTanggal(teks: String): Long {
        val pola = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        return try {
            pola.parse(teks.take(10))?.time ?: 0L
        } catch (e: Exception) {
            0L
        }
    }

    fun tanggalIso(millis: Long): String {
        return SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date(millis))
    }

    fun dariLokal(teks: String): Long {
        val pola = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US)
        return try {
            pola.parse(teks)?.time ?: 0L
        } catch (e: Exception) {
            0L
        }
    }

    fun keLokal(millis: Long): String {
        return SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US).format(Date(millis))
    }
}
