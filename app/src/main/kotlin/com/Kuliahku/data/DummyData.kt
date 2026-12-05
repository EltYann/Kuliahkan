package com.Kuliahku.data

import java.util.Calendar

object DummyData {

    val jadwal: List<Jadwal> = listOf(
        Jadwal(1, "Struktur Data", "Dosen Pengampu A", Calendar.MONDAY, "08:00", "09:40", "R.301", "Teori"),
        Jadwal(2, "Basis Data", "Dosen Pengampu B", Calendar.MONDAY, "10:00", "11:40", "R.302", ""),
        Jadwal(3, "Pemrograman Web", "Dosen Pengampu C", Calendar.TUESDAY, "08:00", "10:30", "Lab 1", "Praktikum, bawa laptop"),
        Jadwal(4, "Bahasa Inggris", "Dosen Pengampu D", Calendar.TUESDAY, "13:00", "14:40", "R.205", ""),
        Jadwal(5, "Sistem Berkas", "Dosen Pengampu E", Calendar.WEDNESDAY, "09:00", "10:40", "R.302", "Teori"),
        Jadwal(6, "Jaringan Komputer", "Dosen Pengampu F", Calendar.THURSDAY, "08:00", "10:30", "Lab Jaringan", "Praktikum"),
        Jadwal(7, "Struktur Data", "Dosen Pengampu A", Calendar.THURSDAY, "13:00", "14:40", "Lab 2", "Praktikum"),
        Jadwal(8, "Basis Data", "Dosen Pengampu B", Calendar.FRIDAY, "08:00", "09:40", "Lab 2", "Praktikum"),
        Jadwal(9, "Sistem Berkas", "Dosen Pengampu E", Calendar.SATURDAY, "09:00", "10:40", "Lab 1", "Praktikum")
    )
}
