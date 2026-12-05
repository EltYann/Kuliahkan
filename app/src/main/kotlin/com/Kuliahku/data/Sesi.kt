package com.Kuliahku.data

import android.content.Context
import android.content.SharedPreferences
import org.json.JSONArray
import org.json.JSONObject

object Sesi {

    private var prefs: SharedPreferences? = null
    private var akses: String = ""
    private var segar: String = ""
    private var kedaluwarsa: Long = 0L

    var email: String = ""
        private set
    var userId: String = ""
        private set
    var peran: String = ""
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
    }

    fun masuk(): Boolean = segar.isNotEmpty() && userId.isNotEmpty()

    fun admin(): Boolean = masuk() && (peran == "admin" || peran == "super_admin")

    fun superAdmin(): Boolean = masuk() && peran == "super_admin"

    fun labelPeran(): String {
        return when (peran) {
            "super_admin" -> "Super Admin"
            "admin" -> "Admin"
            else -> "Belum disetujui"
        }
    }

    fun keluar() {
        akses = ""
        segar = ""
        kedaluwarsa = 0L
        email = ""
        userId = ""
        peran = ""
        simpan()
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

    fun login(surel: String, sandi: String, selesai: (Boolean, String) -> Unit) {
        val badan = JSONObject().put("email", surel).put("password", sandi).toString()
        SupabaseClient.minta(
            "POST", "auth/v1/token?grant_type=password", badan, null, emptyMap(),
            { isi ->
                simpanDari(JSONObject(isi))
                cekPeran { ok, pesan -> selesai(ok, pesan) }
            },
            { kode, isi -> selesai(false, SupabaseClient.pesanError(kode, isi)) }
        )
    }

    fun daftar(surel: String, sandi: String, selesai: (Boolean, String) -> Unit) {
        val badan = JSONObject().put("email", surel).put("password", sandi).toString()
        SupabaseClient.minta(
            "POST", "auth/v1/signup", badan, null, emptyMap(),
            { _ -> selesai(true, "Akun dibuat. Jika diminta, konfirmasi lewat email, lalu minta Super Admin menyetujui akun ini sebagai admin.") },
            { kode, isi -> selesai(false, SupabaseClient.pesanError(kode, isi)) }
        )
    }

    fun cekPeran(selesai: (Boolean, String) -> Unit) {
        panggil(
            "GET", "rest/v1/admin_roles?select=role&user_id=eq." + userId, null, emptyMap(),
            { isi ->
                val data = JSONArray(isi)
                if (data.length() == 0) {
                    peran = ""
                    simpan()
                    selesai(false, "Akun ini belum disetujui sebagai admin. Hubungi Super Admin.")
                } else {
                    peran = data.getJSONObject(0).getString("role")
                    simpan()
                    selesai(true, "")
                }
            },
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
        val badan = JSONObject().put("refresh_token", segar).toString()
        SupabaseClient.minta(
            "POST", "auth/v1/token?grant_type=refresh_token", badan, null, emptyMap(),
            { isi ->
                simpanDari(JSONObject(isi))
                sukses(akses)
            },
            { kode, isi ->
                if (kode in 400..499) keluar()
                gagal(SupabaseClient.pesanError(kode, isi))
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
