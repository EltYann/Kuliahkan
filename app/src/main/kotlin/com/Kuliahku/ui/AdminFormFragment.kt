package com.Kuliahku.ui

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.os.Bundle
import android.text.InputType
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import com.Kuliahku.R
import com.Kuliahku.data.Repo
import com.Kuliahku.data.Sesi
import com.Kuliahku.data.SupabaseClient
import com.Kuliahku.data.Tanggal
import com.google.android.material.button.MaterialButton
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.materialswitch.MaterialSwitch
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout
import java.util.Calendar
import java.util.Locale
import java.util.UUID
import org.json.JSONArray
import org.json.JSONObject

class AdminFormFragment : Fragment(R.layout.fragment_admin_form) {

    companion object {
        fun baru(kunci: String, baris: String?): AdminFormFragment {
            val halaman = AdminFormFragment()
            val paket = Bundle()
            paket.putString("entitas", kunci)
            if (baris != null) paket.putString("baris", baris)
            halaman.arguments = paket
            return halaman
        }
    }

    private lateinit var entitas: Entitas
    private var baris: JSONObject? = null
    private var idBaris = ""
    private val kotak = HashMap<String, TextInputLayout>()
    private val isian = HashMap<String, TextInputEditText>()
    private val sakelar = HashMap<String, MaterialSwitch>()
    private val nilai = HashMap<String, String>()
    private lateinit var status: TextView
    private lateinit var tombol: MaterialButton
    private var sibuk = false

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val temu = AdminSpec.semua[requireArguments().getString("entitas") ?: ""]
        if (temu == null) {
            tutupHalaman()
            return
        }
        entitas = temu

        val teksBaris = requireArguments().getString("baris")
        baris = if (teksBaris == null) null else JSONObject(teksBaris)
        idBaris = baris?.optString("id", "") ?: ""
        if (idBaris.isEmpty()) idBaris = UUID.randomUUID().toString()

        status = view.findViewById(R.id.teks_status_form)
        tombol = view.findViewById(R.id.tombol_simpan)
        val kolom = view.findViewById<LinearLayout>(R.id.kolom_form)
        for (m in entitas.medan) {
            tambahMedan(kolom, m)
        }
        tombol.setOnClickListener { simpan() }

        if (entitas.kunci == "kelompok" && baris != null) muatAnggota()
    }

    override fun onStart() {
        super.onStart()
        val temu = AdminSpec.semua[requireArguments().getString("entitas") ?: ""]
        val awalan = if (requireArguments().getString("baris") == null) "Tambah " else "Ubah "
        (requireActivity() as AppCompatActivity).supportActionBar?.title = awalan + (temu?.judul ?: "")
    }

    private fun awal(m: Medan): String {
        val b = baris
        if (b != null && !m.virtual && b.has(m.kunci) && !b.isNull(m.kunci)) {
            val mentah = b.get(m.kunci).toString()
            return when (m.tipe) {
                Tipe.TANGGAL -> mentah.take(10)
                Tipe.JAM -> mentah.take(5)
                Tipe.WAKTU -> Tanggal.keLokal(Tanggal.dariIso(mentah))
                else -> mentah
            }
        }
        return when (m.bawaan) {
            "hariini" -> Tanggal.tanggalIso(System.currentTimeMillis())
            "besok" -> {
                val kal = Calendar.getInstance()
                kal.add(Calendar.DAY_OF_YEAR, 1)
                kal.set(Calendar.HOUR_OF_DAY, 23)
                kal.set(Calendar.MINUTE, 59)
                Tanggal.keLokal(kal.timeInMillis)
            }
            else -> m.bawaan
        }
    }

    private fun tampil(m: Medan, v: String): String {
        if (m.tipe == Tipe.PILIHAN || m.tipe == Tipe.PILIHAN_ANGKA) {
            return m.opsi.firstOrNull { it.second == v }?.first ?: v
        }
        return v
    }

    private fun tambahMedan(induk: LinearLayout, m: Medan) {
        val jarak = (12 * resources.displayMetrics.density).toInt()
        val param = LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        )
        param.topMargin = jarak
        val nilaiAwal = awal(m)

        if (m.tipe == Tipe.BOOLEAN) {
            val saklar = MaterialSwitch(requireContext())
            saklar.text = m.label
            saklar.isChecked = nilaiAwal == "true"
            saklar.layoutParams = param
            induk.addView(saklar)
            sakelar[m.kunci] = saklar
            return
        }

        val pembungkus = TextInputLayout(requireContext())
        pembungkus.hint = m.label
        if (m.bantuan.isNotBlank()) pembungkus.helperText = m.bantuan
        pembungkus.layoutParams = param
        val isi = TextInputEditText(pembungkus.context)

        when (m.tipe) {
            Tipe.TEKS -> {
                isi.inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_CAP_SENTENCES
                isi.setText(nilaiAwal)
            }
            Tipe.PANJANG -> {
                isi.inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_MULTI_LINE or
                    InputType.TYPE_TEXT_FLAG_CAP_SENTENCES
                isi.minLines = 3
                isi.gravity = Gravity.TOP or Gravity.START
                isi.setText(nilaiAwal)
            }
            Tipe.ANGKA -> {
                isi.inputType = InputType.TYPE_CLASS_NUMBER
                isi.setText(nilaiAwal)
            }
            else -> {
                nilai[m.kunci] = nilaiAwal
                isi.setText(tampil(m, nilaiAwal))
                isi.isFocusable = false
                isi.isCursorVisible = false
                isi.setOnClickListener { pilih(m, isi) }
                if (!m.wajib && (m.tipe == Tipe.WAKTU || m.tipe == Tipe.TANGGAL || m.tipe == Tipe.JAM)) {
                    isi.setOnLongClickListener {
                        nilai[m.kunci] = ""
                        isi.setText("")
                        true
                    }
                }
            }
        }

        pembungkus.addView(
            isi,
            LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
        )
        induk.addView(pembungkus)
        kotak[m.kunci] = pembungkus
        isian[m.kunci] = isi
    }

    private fun pilih(m: Medan, kolom: TextInputEditText) {
        when (m.tipe) {
            Tipe.TANGGAL -> pilihTanggal(m.kunci, kolom, false)
            Tipe.WAKTU -> pilihTanggal(m.kunci, kolom, true)
            Tipe.JAM -> pilihJam(m.kunci, kolom)
            else -> pilihOpsi(m, kolom)
        }
    }

    private fun pilihTanggal(kunci: String, kolom: TextInputEditText, lanjutJam: Boolean) {
        val sekarang = nilai[kunci] ?: ""
        val kal = Calendar.getInstance()
        if (sekarang.length >= 10) {
            val dasar = Tanggal.dariTanggal(sekarang)
            if (dasar > 0L) kal.timeInMillis = dasar
        }
        DatePickerDialog(
            requireContext(),
            { _, tahun, bulan, hari ->
                val tanggal = String.format(Locale.US, "%04d-%02d-%02d", tahun, bulan + 1, hari)
                if (lanjutJam) {
                    val jamBawaan = if (kunci == "remind_at") "08:00" else "23:59"
                    val jamLama = if (sekarang.length >= 16) sekarang.substring(11, 16) else jamBawaan
                    pilihJamWaktu(kunci, kolom, tanggal, jamLama)
                } else {
                    nilai[kunci] = tanggal
                    kolom.setText(tanggal)
                }
            },
            kal.get(Calendar.YEAR), kal.get(Calendar.MONTH), kal.get(Calendar.DAY_OF_MONTH)
        ).show()
    }

    private fun pecahJam(teks: String): Pair<Int, Int> {
        val bagian = teks.split(":")
        val jam = if (bagian.size >= 2) bagian[0].toIntOrNull() ?: 0 else 0
        val menit = if (bagian.size >= 2) bagian[1].toIntOrNull() ?: 0 else 0
        return Pair(jam, menit)
    }

    private fun pilihJamWaktu(kunci: String, kolom: TextInputEditText, tanggal: String, jamLama: String) {
        val awalJam = pecahJam(jamLama)
        TimePickerDialog(
            requireContext(),
            { _, jam, menit ->
                val hasil = tanggal + String.format(Locale.US, " %02d:%02d", jam, menit)
                nilai[kunci] = hasil
                kolom.setText(hasil)
            },
            awalJam.first, awalJam.second, true
        ).show()
    }

    private fun pilihJam(kunci: String, kolom: TextInputEditText) {
        val awalJam = pecahJam(nilai[kunci] ?: "")
        TimePickerDialog(
            requireContext(),
            { _, jam, menit ->
                val hasil = String.format(Locale.US, "%02d:%02d", jam, menit)
                nilai[kunci] = hasil
                kolom.setText(hasil)
            },
            awalJam.first, awalJam.second, true
        ).show()
    }

    private fun pilihOpsi(m: Medan, kolom: TextInputEditText) {
        val label = m.opsi.map { it.first }.toTypedArray()
        MaterialAlertDialogBuilder(requireContext())
            .setTitle(m.label)
            .setItems(label) { _, indeks ->
                nilai[m.kunci] = m.opsi[indeks].second
                kolom.setText(label[indeks])
            }
            .show()
    }

    private fun baca(m: Medan): String {
        if (m.tipe == Tipe.BOOLEAN) {
            return (sakelar[m.kunci]?.isChecked ?: false).toString()
        }
        return when (m.tipe) {
            Tipe.TANGGAL, Tipe.JAM, Tipe.WAKTU, Tipe.PILIHAN, Tipe.PILIHAN_ANGKA -> nilai[m.kunci] ?: ""
            else -> (isian[m.kunci]?.text?.toString() ?: "").trim()
        }
    }

    private fun ubah(m: Medan, teks: String): Any {
        return when (m.tipe) {
            Tipe.ANGKA, Tipe.PILIHAN_ANGKA -> teks.toIntOrNull() ?: 0
            Tipe.BOOLEAN -> teks == "true"
            Tipe.WAKTU -> Tanggal.keIso(Tanggal.dariLokal(teks))
            else -> teks
        }
    }

    private fun atur(sedangProses: Boolean) {
        sibuk = sedangProses
        tombol.isEnabled = !sedangProses
    }

    private fun simpan() {
        if (sibuk) return
        val data = JSONObject()
        data.put("id", idBaris)
        var lengkap = true
        for (m in entitas.medan) {
            if (m.virtual) continue
            val teks = baca(m)
            val pembungkus = kotak[m.kunci]
            pembungkus?.error = null
            if (m.wajib && teks.isBlank()) {
                pembungkus?.error = "Wajib diisi"
                lengkap = false
                continue
            }
            if (!m.wajib && teks.isBlank() && m.tipe == Tipe.WAKTU) {
                data.put(m.kunci, JSONObject.NULL)
                continue
            }
            data.put(m.kunci, ubah(m, teks))
        }
        if (!lengkap) {
            status.setText(R.string.form_lengkapi)
            return
        }

        atur(true)
        status.setText(R.string.form_menyimpan)
        Sesi.panggil(
            "POST", "rest/v1/" + entitas.tabel + "?on_conflict=id", data.toString(),
            mapOf("Prefer" to "resolution=merge-duplicates,return=minimal"),
            {
                aman {
                    if (entitas.kunci == "kelompok") simpanAnggota() else selesai()
                }
            },
            { kode, isi -> aman { gagalSimpan(SupabaseClient.pesanError(kode, isi)) } }
        )
    }

    private fun gagalSimpan(pesan: String) {
        atur(false)
        status.text = "Gagal menyimpan: " + pesan
    }

    private fun selesai() {
        kabar(getString(R.string.form_tersimpan))
        Repo.segarkan { }
        tutupHalaman()
    }

    private fun simpanAnggota() {
        val nama = (isian["anggota"]?.text?.toString() ?: "")
            .lines()
            .map { it.trim() }
            .filter { it.isNotEmpty() }

        Sesi.panggil(
            "DELETE", "rest/v1/group_members?group_id=eq." + idBaris, null,
            mapOf("Prefer" to "return=minimal"),
            {
                aman {
                    if (nama.isEmpty()) selesai() else tambahAnggota(nama)
                }
            },
            { kode, isi -> aman { gagalSimpan(SupabaseClient.pesanError(kode, isi)) } }
        )
    }

    private fun tambahAnggota(nama: List<String>) {
        val larik = JSONArray()
        for (n in nama) {
            larik.put(JSONObject().put("group_id", idBaris).put("member_name", n))
        }
        Sesi.panggil(
            "POST", "rest/v1/group_members", larik.toString(),
            mapOf("Prefer" to "return=minimal"),
            { aman { selesai() } },
            { kode, isi -> aman { gagalSimpan(SupabaseClient.pesanError(kode, isi)) } }
        )
    }

    private fun muatAnggota() {
        val kolom = isian["anggota"] ?: return
        kolom.isEnabled = false
        tombol.isEnabled = false
        Sesi.panggil(
            "GET", "rest/v1/group_members?select=member_name&group_id=eq." + idBaris + "&order=created_at.asc",
            null, emptyMap(),
            { isi ->
                aman {
                    val larik = JSONArray(isi)
                    val daftar = ArrayList<String>()
                    for (i in 0 until larik.length()) {
                        daftar.add(larik.getJSONObject(i).getString("member_name"))
                    }
                    kolom.setText(daftar.joinToString("\n"))
                    kolom.isEnabled = true
                    tombol.isEnabled = true
                }
            },
            { kode, isi ->
                aman {
                    status.text = "Anggota gagal dimuat: " + SupabaseClient.pesanError(kode, isi)
                }
            }
        )
    }
}
