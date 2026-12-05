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

    val ujian: List<Ujian> = listOf(
        Ujian(1, "Struktur Data", "UTS", Tanggal.geser(10), "08:00", "09:40", "R.301", "Tertulis"),
        Ujian(2, "Basis Data", "UTS", Tanggal.geser(11), "10:00", "11:40", "R.302", "Tertulis"),
        Ujian(3, "Pemrograman Web", "UTS", Tanggal.geser(12), "08:00", "10:30", "Lab 1", "Praktik, bawa laptop"),
        Ujian(4, "Struktur Data", "UAS", Tanggal.geser(40), "08:00", "09:40", "R.301", "Tertulis"),
        Ujian(5, "Jaringan Komputer", "UAS", Tanggal.geser(42), "13:00", "15:00", "Lab Jaringan", "Praktik")
    )

    val kelompok: List<Kelompok> = listOf(
        Kelompok(
            1, "Kelompok 1", "Pemrograman Web", "Mahasiswa A",
            listOf("Mahasiswa A", "Mahasiswa B", "Mahasiswa C", "Mahasiswa D"),
            "Membuat website profil kelas."
        ),
        Kelompok(
            2, "Kelompok 2", "Pemrograman Web", "Mahasiswa E",
            listOf("Mahasiswa E", "Mahasiswa F", "Mahasiswa G", "Mahasiswa H"),
            "Membuat website katalog sederhana."
        ),
        Kelompok(
            3, "Kelompok A", "Basis Data", "Mahasiswa I",
            listOf("Mahasiswa I", "Mahasiswa J", "Mahasiswa K"),
            "Merancang basis data sistem perpustakaan."
        )
    )

    val pengumuman: List<Pengumuman> = listOf(
        Pengumuman(
            1, "Perubahan ruang kuliah Basis Data",
            "Mulai pekan depan kuliah Basis Data pindah ke R.302.",
            Tanggal.geser(-1), "Admin Kelas", true
        ),
        Pengumuman(
            2, "Pengumpulan tugas Struktur Data",
            "Laporan praktikum dikumpulkan lewat link yang tertera di halaman Tugas.",
            Tanggal.geser(-3), "Admin Kelas", true
        ),
        Pengumuman(
            3, "Kuliah pengganti Bahasa Inggris",
            "Kuliah pengganti dilaksanakan hari Sabtu pukul 13.00 secara daring.",
            Tanggal.geser(-6), "Admin Kelas", true
        ),
        Pengumuman(
            4, "Draf pengumuman",
            "Pengumuman ini belum diterbitkan dan tidak tampil bagi mahasiswa.",
            Tanggal.geser(0), "Admin Kelas", false
        )
    )

    val materi: List<Materi> = listOf(
        Materi(
            1, "Struktur Data", 1, "Pengantar Struktur Data",
            "Konsep dasar struktur data dan algoritma.",
            "https://example.com/materi/sd1.pdf", "", ""
        ),
        Materi(
            2, "Struktur Data", 2, "Array dan Linked List",
            "Operasi dasar pada array dan linked list.",
            "https://example.com/materi/sd2.pdf", "https://example.com/materi/sd2.docx", "https://example.com/video/sd2"
        ),
        Materi(
            3, "Struktur Data", 3, "Stack dan Queue",
            "Konsep LIFO dan FIFO beserta contoh penerapannya.",
            "https://example.com/materi/sd3.pdf", "", "https://example.com/video/sd3"
        ),
        Materi(
            4, "Basis Data", 1, "Pengantar Basis Data",
            "Konsep basis data, DBMS, dan model data.",
            "https://example.com/materi/bd1.pdf", "", ""
        ),
        Materi(
            5, "Basis Data", 2, "Entity Relationship Diagram",
            "Entitas, atribut, dan relasi pada ERD.",
            "https://example.com/materi/bd2.pdf", "https://example.com/materi/bd2.docx", ""
        ),
        Materi(
            6, "Pemrograman Web", 1, "HTML Dasar",
            "Struktur dokumen HTML dan elemen umum.",
            "", "https://example.com/materi/web1.docx", "https://example.com/video/web1"
        ),
        Materi(
            7, "Pemrograman Web", 2, "CSS dan Tata Letak",
            "Selektor CSS, flexbox, dan desain responsif.",
            "https://example.com/materi/web2.pdf", "", "https://example.com/video/web2"
        ),
        Materi(
            8, "Sistem Berkas", 1, "Organisasi Berkas",
            "Jenis organisasi berkas dan karakteristiknya.",
            "https://example.com/materi/sb1.pdf", "", ""
        )
    )
}
