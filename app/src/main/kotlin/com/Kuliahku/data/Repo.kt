package com.Kuliahku.data

import android.content.Context
import android.content.SharedPreferences
import org.json.JSONArray

object Repo {

    var jadwal: List<Jadwal> = emptyList()
        private set
    var tugas: List<Tugas> = emptyList()
        private set
    var materi: List<Materi> = emptyList()
        private set
    var ujian: List<Ujian> = emptyList()
        private set
    var kelompok: List<Kelompok> = emptyList()
        private set
    var pengumuman: List<Pengumuman> = emptyList()
        private set

    var saatBerubah: (() -> Unit)? = null

    var offline: Boolean = false
        private set
    var terakhirBerhasil: Long = 0L
        private set

    private var prefs: SharedPreferences? = null
    private var konteksApp: Context? = null
    private val sumber = listOf(
        "schedules", "assignments", "materials", "exams", "groups", "group_members", "announcements"
    )
    private val cache = HashMap<String, String>()
    private var sedangMuat = false
    private var generasi = 0

    fun mulai(konteks: Context) {
        val p = konteks.applicationContext.getSharedPreferences("kuliahku_cache", Context.MODE_PRIVATE)
        prefs = p
        konteksApp = konteks.applicationContext
        terakhirBerhasil = p.getLong("terakhir_berhasil", 0L)
        for (nama in sumber) {
            cache[nama] = p.getString(nama, "[]") ?: "[]"
        }
        susun()
    }

    fun segarkan(setelah: (Boolean) -> Unit) {
        if (!SupabaseClient.siap() || !Sesi.masuk() || sedangMuat) {
            setelah(false)
            return
        }
        sedangMuat = true
        val sesiIni = generasi
        var sisa = sumber.size
        var berubah = false
        var adaGagal = false

        for (nama in sumber) {
            Sesi.panggil(
                "GET", "rest/v1/" + nama + "?select=*", null, emptyMap(),
                { isi ->
                    if (sesiIni != generasi) return@panggil
                    if (cache[nama] != isi) {
                        cache[nama] = isi
                        prefs?.edit()?.putString(nama, isi)?.apply()
                        berubah = true
                    }
                    sisa -= 1
                    selesaiSatu(sisa, berubah, adaGagal, setelah)
                },
                { _, _ ->
                    if (sesiIni != generasi) return@panggil
                    adaGagal = true
                    sisa -= 1
                    selesaiSatu(sisa, berubah, adaGagal, setelah)
                }
            )
        }
    }

    fun kosongkan() {
        generasi += 1
        for (nama in sumber) {
            cache[nama] = "[]"
        }
        prefs?.edit()?.clear()?.apply()
        terakhirBerhasil = 0L
        offline = false
        sedangMuat = false
        susun()
    }

    private fun selesaiSatu(sisa: Int, berubah: Boolean, adaGagal: Boolean, setelah: (Boolean) -> Unit) {
        if (sisa > 0) return
        sedangMuat = false
        val sebelum = offline
        offline = adaGagal
        if (!adaGagal) {
            terakhirBerhasil = System.currentTimeMillis()
            prefs?.edit()?.putLong("terakhir_berhasil", terakhirBerhasil)?.apply()
        }
        if (berubah) susun()
        if (berubah || sebelum != offline) saatBerubah?.invoke()
        setelah(berubah)
    }

    private fun larik(nama: String): JSONArray {
        return try {
            JSONArray(cache[nama] ?: "[]")
        } catch (e: Exception) {
            JSONArray()
        }
    }

    private fun jam(teks: String): String = teks.take(5)

    private fun susun() {
        val hasilJadwal = ArrayList<Jadwal>()
        val a1 = larik("schedules")
        for (i in 0 until a1.length()) {
            try {
                val o = a1.getJSONObject(i)
                val iso = o.getInt("day_of_week")
                hasilJadwal.add(
                    Jadwal(
                        o.getString("id"), o.getString("course"), o.optString("lecturer", ""),
                        (iso % 7) + 1, jam(o.getString("start_time")), jam(o.getString("end_time")),
                        o.optString("room", ""), o.optString("notes", "")
                    )
                )
            } catch (e: Exception) {
            }
        }
        jadwal = hasilJadwal

        val hasilTugas = ArrayList<Tugas>()
        val a2 = larik("assignments")
        for (i in 0 until a2.length()) {
            try {
                val o = a2.getJSONObject(i)
                hasilTugas.add(
                    Tugas(
                        o.getString("id"), o.getString("title"), o.getString("course"),
                        o.optString("description", ""), Tanggal.dariTanggal(o.getString("given_at")),
                        Tanggal.dariIso(o.getString("deadline")), o.optString("file_url", ""),
                        o.optString("submit_url", ""),
                        if (o.isNull("remind_at")) 0L else Tanggal.dariIso(o.optString("remind_at", ""))
                    )
                )
            } catch (e: Exception) {
            }
        }
        tugas = hasilTugas

        val hasilMateri = ArrayList<Materi>()
        val a3 = larik("materials")
        for (i in 0 until a3.length()) {
            try {
                val o = a3.getJSONObject(i)
                hasilMateri.add(
                    Materi(
                        o.getString("id"), o.getString("course"), o.optInt("meeting_no", 1),
                        o.getString("title"), o.optString("description", ""), o.optString("pdf_url", ""),
                        o.optString("doc_url", ""), o.optString("video_url", "")
                    )
                )
            } catch (e: Exception) {
            }
        }
        materi = hasilMateri

        val hasilUjian = ArrayList<Ujian>()
        val a4 = larik("exams")
        for (i in 0 until a4.length()) {
            try {
                val o = a4.getJSONObject(i)
                hasilUjian.add(
                    Ujian(
                        o.getString("id"), o.getString("course"), o.getString("kind"),
                        Tanggal.dariTanggal(o.getString("exam_date")), jam(o.getString("start_time")),
                        jam(o.getString("end_time")), o.optString("room", ""), o.optString("notes", "")
                    )
                )
            } catch (e: Exception) {
            }
        }
        ujian = hasilUjian

        val peta = HashMap<String, ArrayList<String>>()
        val a5 = larik("group_members")
        for (i in 0 until a5.length()) {
            try {
                val o = a5.getJSONObject(i)
                val kunci = o.getString("group_id")
                val daftar = peta.getOrPut(kunci) { ArrayList() }
                daftar.add(o.getString("member_name"))
            } catch (e: Exception) {
            }
        }
        val hasilKelompok = ArrayList<Kelompok>()
        val a6 = larik("groups")
        for (i in 0 until a6.length()) {
            try {
                val o = a6.getJSONObject(i)
                val id = o.getString("id")
                hasilKelompok.add(
                    Kelompok(
                        id, o.getString("name"), o.optString("course", ""), o.optString("leader", ""),
                        peta[id] ?: ArrayList<String>(), o.optString("description", "")
                    )
                )
            } catch (e: Exception) {
            }
        }
        kelompok = hasilKelompok

        val hasilInfo = ArrayList<Pengumuman>()
        val a7 = larik("announcements")
        for (i in 0 until a7.length()) {
            try {
                val o = a7.getJSONObject(i)
                hasilInfo.add(
                    Pengumuman(
                        o.getString("id"), o.getString("title"), o.optString("body", ""),
                        Tanggal.dariIso(o.getString("created_at")), "Admin Kelas",
                        o.optBoolean("published", false)
                    )
                )
            } catch (e: Exception) {
            }
        }
        pengumuman = hasilInfo

        val k = konteksApp
        if (k != null) {
            try {
                Pengingat.jadwalkan(k)
            } catch (e: Exception) {
            }
        }
    }
}
