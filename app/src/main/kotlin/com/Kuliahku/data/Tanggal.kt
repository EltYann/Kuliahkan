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

    fun geser(jumlahHari: Int): Long {
        val kalender = Calendar.getInstance()
        kalender.add(Calendar.DAY_OF_YEAR, jumlahHari)
        return kalender.timeInMillis
    }
}
