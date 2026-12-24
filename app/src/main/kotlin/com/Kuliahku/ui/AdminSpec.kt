package com.Kuliahku.ui

import com.Kuliahku.data.Tanggal
import org.json.JSONObject

enum class Tipe { TEKS, PANJANG, ANGKA, TANGGAL, JAM, WAKTU, PILIHAN, PILIHAN_ANGKA, BOOLEAN }

class Medan(
    val kunci: String,
    val label: String,
    val tipe: Tipe,
    val wajib: Boolean = true,
    val opsi: List<Pair<String, String>> = emptyList(),
    val bawaan: String = "",
    val virtual: Boolean = false,
    val bantuan: String = ""
)

class Entitas(
    val kunci: String,
    val tabel: String,
    val judul: String,
    val urut: String,
    val medan: List<Medan>,
    val judulBaris: (JSONObject) -> String,
    val subBaris: (JSONObject) -> String
)

object AdminSpec {

    val namaHari = listOf("Senin", "Selasa", "Rabu", "Kamis", "Jumat", "Sabtu", "Minggu")

    private val opsiHari = namaHari.mapIndexed { i, nama -> Pair(nama, (i + 1).toString()) }
    private val opsiUjian = listOf(Pair("UTS", "UTS"), Pair("UAS", "UAS"))

    private val daftar = listOf(
        Entitas(
            "jadwal", "schedules", "Jadwal Kuliah", "day_of_week.asc,start_time.asc",
            listOf(
                Medan("course", "Mata kuliah", Tipe.TEKS),
                Medan("lecturer", "Dosen", Tipe.TEKS, false),
                Medan("day_of_week", "Hari", Tipe.PILIHAN_ANGKA, true, opsiHari),
                Medan("start_time", "Jam mulai", Tipe.JAM, true, emptyList(), "08:00"),
                Medan("end_time", "Jam selesai", Tipe.JAM, true, emptyList(), "09:40"),
                Medan("room", "Ruangan", Tipe.TEKS, false),
                Medan("notes", "Keterangan", Tipe.PANJANG, false)
            ),
            { it.optString("course") },
            {
                namaHari.getOrElse(it.optInt("day_of_week", 1) - 1) { "-" } + ", " +
                    it.optString("start_time").take(5) + " - " + it.optString("end_time").take(5)
            }
        ),
        Entitas(
            "tugas", "assignments", "Tugas", "deadline.asc",
            listOf(
                Medan("title", "Judul tugas", Tipe.TEKS),
                Medan("course", "Mata kuliah", Tipe.TEKS),
                Medan("description", "Deskripsi", Tipe.PANJANG, false),
                Medan("given_at", "Tanggal diberikan", Tipe.TANGGAL, true, emptyList(), "hariini"),
                Medan("deadline", "Deadline", Tipe.WAKTU, true, emptyList(), "besok"),
                Medan(
                    "remind_at", "Waktu pengingat (opsional)", Tipe.WAKTU, false, emptyList(), "", false,
                    "Jam notifikasi ke semua anggota. Kosong = otomatis 3 jam sebelum deadline. Tekan lama untuk mengosongkan."
                ),
                Medan("file_url", "Link file pendukung", Tipe.TEKS, false),
                Medan("submit_url", "Link pengumpulan", Tipe.TEKS, false)
            ),
            { it.optString("title") },
            {
                it.optString("course") + ", deadline " +
                    Tanggal.format(Tanggal.dariIso(it.optString("deadline")))
            }
        ),
        Entitas(
            "materi", "materials", "Materi", "course.asc,meeting_no.asc",
            listOf(
                Medan("course", "Mata kuliah", Tipe.TEKS),
                Medan("meeting_no", "Pertemuan ke", Tipe.ANGKA, true, emptyList(), "1"),
                Medan("title", "Judul materi", Tipe.TEKS),
                Medan("description", "Deskripsi", Tipe.PANJANG, false),
                Medan("pdf_url", "Link PDF", Tipe.TEKS, false),
                Medan("doc_url", "Link dokumen", Tipe.TEKS, false),
                Medan("video_url", "Link video", Tipe.TEKS, false)
            ),
            { it.optString("title") },
            { it.optString("course") + ", pertemuan " + it.optInt("meeting_no", 1) }
        ),
        Entitas(
            "ujian", "exams", "UTS dan UAS", "exam_date.asc",
            listOf(
                Medan("course", "Mata kuliah", Tipe.TEKS),
                Medan("kind", "Jenis ujian", Tipe.PILIHAN, true, opsiUjian, "UTS"),
                Medan("exam_date", "Tanggal ujian", Tipe.TANGGAL, true, emptyList(), "hariini"),
                Medan("start_time", "Jam mulai", Tipe.JAM, true, emptyList(), "08:00"),
                Medan("end_time", "Jam selesai", Tipe.JAM, true, emptyList(), "09:40"),
                Medan("room", "Ruangan", Tipe.TEKS, false),
                Medan("notes", "Keterangan", Tipe.PANJANG, false)
            ),
            { it.optString("kind") + " " + it.optString("course") },
            {
                Tanggal.format(Tanggal.dariTanggal(it.optString("exam_date"))) + ", " +
                    it.optString("start_time").take(5) + " - " + it.optString("end_time").take(5)
            }
        ),
        Entitas(
            "kelompok", "groups", "Kelompok", "name.asc",
            listOf(
                Medan("name", "Nama kelompok", Tipe.TEKS),
                Medan("course", "Mata kuliah", Tipe.TEKS, false),
                Medan("leader", "Ketua", Tipe.TEKS, false),
                Medan("description", "Tugas kelompok", Tipe.PANJANG, false),
                Medan("anggota", "Anggota (satu nama per baris)", Tipe.PANJANG, false, emptyList(), "", true)
            ),
            { it.optString("name") },
            { it.optString("course") + ", ketua " + it.optString("leader") }
        ),
        Entitas(
            "pengumuman", "announcements", "Pengumuman", "created_at.desc",
            listOf(
                Medan("title", "Judul pengumuman", Tipe.TEKS),
                Medan("body", "Isi pengumuman", Tipe.PANJANG, false),
                Medan("published", "Terbitkan (terlihat oleh mahasiswa)", Tipe.BOOLEAN, false, emptyList(), "false")
            ),
            { it.optString("title") },
            { if (it.optBoolean("published", false)) "Terbit" else "Draf (belum terbit)" }
        )
    )

    val semua: Map<String, Entitas> = daftar.associateBy { it.kunci }

    val urutan: List<Entitas> = daftar
}
