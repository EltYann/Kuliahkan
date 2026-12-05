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

    val tugas: List<Tugas> = listOf(
        Tugas(
            1, "Laporan Praktikum Struktur Data", "Struktur Data",
            "Kerjakan laporan praktikum modul 3 tentang stack dan queue.",
            Tanggal.geser(-5), Tanggal.geser(2),
            "https://example.com/file/modul3.pdf", "https://example.com/kumpul/1"
        ),
        Tugas(
            2, "Rancangan ERD Basis Data", "Basis Data",
            "Buat ERD untuk sistem perpustakaan sederhana.",
            Tanggal.geser(-3), Tanggal.geser(5),
            "", "https://example.com/kumpul/2"
        ),
        Tugas(
            3, "Landing Page Pemrograman Web", "Pemrograman Web",
            "Buat satu halaman landing page responsif dengan HTML dan CSS.",
            Tanggal.geser(-2), Tanggal.geser(9),
            "https://example.com/file/ketentuan.pdf", "https://example.com/kumpul/3"
        ),
        Tugas(
            4, "Esai Bahasa Inggris", "Bahasa Inggris",
            "Tulis esai 300 kata tentang teknologi dalam pendidikan.",
            Tanggal.geser(-8), Tanggal.geser(-1),
            "", "https://example.com/kumpul/4"
        ),
        Tugas(
            5, "Ringkasan Organisasi Berkas", "Sistem Berkas",
            "Ringkas materi organisasi berkas pertemuan 4 sampai 6.",
            Tanggal.geser(-1), Tanggal.geser(14),
            "", ""
        ),
        Tugas(
            6, "Konfigurasi VLAN", "Jaringan Komputer",
            "Kumpulkan hasil konfigurasi VLAN dalam bentuk berkas topologi.",
            Tanggal.geser(-6), Tanggal.geser(0),
            "https://example.com/file/topologi.pdf", "https://example.com/kumpul/6"
        )
    )
}
