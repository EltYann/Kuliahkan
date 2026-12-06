package com.Kuliahku.data

import android.content.Context
import android.content.SharedPreferences
import org.json.JSONArray
import org.json.JSONObject
import org.json.JSONTokener

object Sesi {

    private const val DOMAIN = "@kuliahku.app"

    private var prefs: SharedPreferences? = null
    private var akses: String = ""
    private var segar: String = ""
    private var kedaluwarsa: Long = 0L
    private var sedangRefresh = false
    private val antrean = ArrayList<Pair<(String) -> Unit, (String) -> Unit>>()

    var saatKeluar: (() -> Unit)? = null

    var email: String = ""
        private set
    var userId: String = ""
        private set
    var peran: String = ""
        private set
    var nama: String = ""
        private set
    var nim: String = ""
        private set
    var kelasId: String = ""
        private set
    var kelasNama: String = ""
        private set

    fun mulai(konteks: Context) {
        val p = konteks.applicationContext.getSharedPreferences("kuliahku_sesi", Context.MODE_PRIVATE)
        prefs = p
        akses = p.getString("akses", "") ?: ""
        segar = p.getString("segar", "") ?: ""
        kedaluwarsa = p.getLong("kedaluwarsa", 0L)
        email = p.getString("email", "") ?: ""
        userId = p.getString("user_id", "") ?: ""
        peran = p.getString("peran", "") ?: ""
        nama = p.getString("nama", "") ?: ""
        nim = p.getString("nim", "") ?: ""
        kelasId = p.getString("kelas_id", "") ?: ""
        kelasNama = p.getString("kelas_nama", "") ?: ""
    }

    fun masuk(): Boolean = segar.isNotEmpty() && userId.isNotEmpty()

    fun admin(): Boolean = masuk() && (peran == "admin" || peran == "super_admin")

    fun superAdmin(): Boolean = masuk() && peran == "super_admin"

    fun labelPeran(): String {
        return when (peran) {
            "super_admin" -> "Super Admin"
            "admin" -> "Admin"
            else -> "Anggota"
        }
    }

    fun namaTampil(): String {
        if (nama.isNotBlank()) return nama
        return email
    }

    fun surelDari(masukan: String): String {
        val teks = masukan.trim().lowercase()
        if (teks.contains("@")) return teks
        return teks.replace(" ", "") + DOMAIN
    }

    fun keluar(beritahu: Boolean = true) {
        akses = ""
        segar = ""
        kedaluwarsa = 0L
        email = ""
        userId = ""
        peran = ""
        nama = ""
        nim = ""
        kelasId = ""
        kelasNama = ""
        simpan()
        Repo.kosongkan()
        if (beritahu) saatKeluar?.invoke()
    }

    private fun simpan() {
        val p = prefs ?: return
        p.edit()
            .putString("akses", akses)
            .putString("segar", segar)
            .putLong("kedaluwarsa", kedaluwarsa)
            .putString("email", email)
            .putString("user_id", userId)
            .putString("peran", peran)
            .putString("nama", nama)
            .putString("nim", nim)
            .putString("kelas_id", kelasId)
            .putString("kelas_nama", kelasNama)
            .apply()
    }

    private fun simpanDari(j: JSONObject) {
        akses = j.getString("access_token")
        segar = j.getString("refresh_token")
        val sekarang = System.currentTimeMillis() / 1000
        kedaluwarsa = if (j.has("expires_at")) j.getLong("expires_at") else sekarang + j.optLong("expires_in", 3600L)
        val pengguna = j.optJSONObject("user")
        if (pengguna != null) {
            userId = pengguna.optString("id", userId)
            email = pengguna.optString("email", email)
        }
        simpan()
    }

    private fun teks(o: JSONObject, kunci: String): String {
        return if (o.isNull(kunci)) "" else o.getString(kunci)
    }

    fun login(masukan: String, sandi: String, selesai: (Boolean, String) -> Unit) {
        val badan = JSONObject().put("email", surelDari(masukan)).put("password", sandi).toString()
        SupabaseClient.minta(
            "POST", "auth/v1/token?grant_type=password", badan, null, emptyMap(),
            { isi ->
                simpanDari(JSONObject(isi))
                segarkanAkun { ok, pesan -> selesai(ok, pesan) }
            },
            { kode, isi -> selesai(false, SupabaseClient.pesanError(kode, isi)) }
        )
    }

    fun daftar(masukan: String, sandi: String, namaLengkap: String, kode: String, selesai: (Boolean, String) -> Unit) {
        val kodeBersih = kode.trim()
        val cek = JSONObject().put("kode", kodeBersih).toString()
        SupabaseClient.minta(
            "POST", "rest/v1/rpc/cek_kode_kelas", cek, null, emptyMap(),
            { isi ->
                val nilai = if (isi.isBlank()) null else JSONTokener(isi).nextValue()
                if (nilai is String && nilai.isNotEmpty()) {
                    kirimDaftar(masukan, sandi, namaLengkap, kodeBersih, selesai)
                } else {
                    selesai(false, "Kode kelas tidak ditemukan. Minta kode yang benar ke admin kelasmu.")
                }
            },
            { kodeHttp, isi -> selesai(false, SupabaseClient.pesanError(kodeHttp, isi)) }
        )
    }

    private fun kirimDaftar(masukan: String, sandi: String, namaLengkap: String, kode: String, selesai: (Boolean, String) -> Unit) {
        val ident = masukan.trim()
        val data = JSONObject()
            .put("nama", namaLengkap.trim())
            .put("nim", if (ident.contains("@")) "" else ident)
            .put("kode_kelas", kode)
        val badan = JSONObject()
            .put("email", surelDari(ident))
            .put("password", sandi)
            .put("data", data)
            .toString()
        SupabaseClient.minta(
            "POST", "auth/v1/signup", badan, null, emptyMap(),
            { _ -> login(ident, sandi, selesai) },
            { kodeHttp, isi -> selesai(false, SupabaseClient.pesanError(kodeHttp, isi)) }
        )
    }

    fun segarkanAkun(selesai: (Boolean, String) -> Unit) {
        panggil(
            "GET", "rest/v1/profiles?select=full_name,nim,class_id&id=eq." + userId, null, emptyMap(),
            { isiProfil ->
                val larik = JSONArray(isiProfil)
                val kelas = if (larik.length() > 0) teks(larik.getJSONObject(0), "class_id") else ""
                if (kelas.isEmpty()) {
                    selesai(false, "Akun ini belum tergabung di kelas mana pun. Hubungi admin kelasmu.")
                } else {
                    val o = larik.getJSONObject(0)
                    nama = teks(o, "full_name")
                    nim = teks(o, "nim")
                    kelasId = kelas
                    muatPeran(selesai)
                }
            },
            { kode, isi -> selesai(false, SupabaseClient.pesanError(kode, isi)) }
        )
    }

    private fun muatPeran(selesai: (Boolean, String) -> Unit) {
        panggil(
            "GET", "rest/v1/admin_roles?select=role&user_id=eq." + userId, null, emptyMap(),
            { isi ->
                val data = JSONArray(isi)
                peran = if (data.length() == 0) "" else data.getJSONObject(0).getString("role")
                muatKelas(selesai)
            },
            { kode, isi -> selesai(false, SupabaseClient.pesanError(kode, isi)) }
        )
    }

    private fun muatKelas(selesai: (Boolean, String) -> Unit) {
        panggil(
            "GET", "rest/v1/classes?select=name&id=eq." + kelasId, null, emptyMap(),
            { isi ->
                val data = JSONArray(isi)
                kelasNama = if (data.length() == 0) kelasId else teks(data.getJSONObject(0), "name")
                simpan()
                selesai(true, "")
            },
            { _, _ ->
                kelasNama = kelasId
                simpan()
                selesai(true, "")
            }
        )
    }

    fun ubahSandi(baru: String, selesai: (Boolean, String) -> Unit) {
        val badan = JSONObject().put("password", baru).toString()
        panggil(
            "PUT", "auth/v1/user", badan, emptyMap(),
            { _ -> selesai(true, "") },
            { kode, isi -> selesai(false, SupabaseClient.pesanError(kode, isi)) }
        )
    }

    fun token(sukses: (String) -> Unit, gagal: (String) -> Unit) {
        val sekarang = System.currentTimeMillis() / 1000
        if (akses.isNotEmpty() && kedaluwarsa - 60 > sekarang) {
            sukses(akses)
            return
        }
        if (segar.isEmpty()) {
            gagal("Belum masuk")
            return
        }
        antrean.add(Pair(sukses, gagal))
        if (sedangRefresh) return
        sedangRefresh = true
        val badan = JSONObject().put("refresh_token", segar).toString()
        SupabaseClient.minta(
            "POST", "auth/v1/token?grant_type=refresh_token", badan, null, emptyMap(),
            { isi ->
                sedangRefresh = false
                simpanDari(JSONObject(isi))
                val menunggu = ArrayList(antrean)
                antrean.clear()
                for (p in menunggu) p.first(akses)
            },
            { kode, isi ->
                sedangRefresh = false
                val pesan = SupabaseClient.pesanError(kode, isi)
                val menunggu = ArrayList(antrean)
                antrean.clear()
                if (kode == 400 || kode == 401 || kode == 403) keluar()
                for (p in menunggu) p.second(pesan)
            }
        )
    }

    fun panggil(
        metode: String,
        jalur: String,
        isi: String?,
        ekstra: Map<String, String>,
        sukses: (String) -> Unit,
        gagal: (Int, String) -> Unit
    ) {
        token(
            { t -> SupabaseClient.minta(metode, jalur, isi, t, ekstra, sukses, gagal) },
            { pesan -> gagal(0, pesan) }
        )
    }
}
