package com.Kuliahku.ui

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.EditText
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import com.Kuliahku.R
import com.Kuliahku.data.StatusStore
import java.util.Locale

class KalkulatorFragment : Fragment(R.layout.fragment_kalkulator) {

    private val kode = listOf("absen", "tugas", "uts", "uas")
    private val bobotBawaan = listOf("10", "20", "30", "40")

    private lateinit var store: StatusStore
    private lateinit var editHadir: EditText
    private lateinit var editTotal: EditText
    private lateinit var editNilai: List<EditText>
    private lateinit var editBobot: List<EditText>
    private lateinit var teksAbsen: TextView
    private lateinit var teksHasil: TextView
    private lateinit var teksHuruf: TextView
    private lateinit var teksRincian: TextView
    private lateinit var teksPeringatan: TextView

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        store = StatusStore(requireContext())
        teksAbsen = view.findViewById(R.id.teks_absen_hasil)
        teksHasil = view.findViewById(R.id.teks_hasil_nilai)
        teksHuruf = view.findViewById(R.id.teks_hasil_huruf)
        teksRincian = view.findViewById(R.id.teks_rincian)
        teksPeringatan = view.findViewById(R.id.teks_peringatan_bobot)

        editHadir = view.findViewById(R.id.edit_hadir)
        editTotal = view.findViewById(R.id.edit_total_absen)

        editNilai = listOf(
            view.findViewById<EditText>(R.id.edit_hadir),
            view.findViewById<EditText>(R.id.edit_nilai_tugas),
            view.findViewById<EditText>(R.id.edit_nilai_uts),
            view.findViewById<EditText>(R.id.edit_nilai_uas)
        )
        editBobot = listOf(
            view.findViewById<EditText>(R.id.edit_bobot_absen),
            view.findViewById<EditText>(R.id.edit_bobot_tugas),
            view.findViewById<EditText>(R.id.edit_bobot_uts),
            view.findViewById<EditText>(R.id.edit_bobot_uas)
        )

        for (i in kode.indices) {
            editBobot[i].setText(store.ambilTeks("bobotv2_" + kode[i], bobotBawaan[i]))
        }

        val pengamat = object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) {
                hitung()
            }
        }
        for (edit in editNilai) edit.addTextChangedListener(pengamat)
        for (edit in editBobot) edit.addTextChangedListener(pengamat)
        editTotal.addTextChangedListener(pengamat)

        hitung()
    }

    override fun onStart() {
        super.onStart()
        (requireActivity() as AppCompatActivity).supportActionBar?.title = getString(R.string.judul_nilai)
    }

    private fun angka(edit: EditText): Double {
        val teks = edit.text.toString().trim().replace(',', '.')
        return teks.toDoubleOrNull() ?: 0.0
    }

    private fun nilaiAbsen(): Double {
        val hadir = angka(editHadir).coerceAtLeast(0.0)
        val total = angka(editTotal)
        if (total <= 0.0) return 0.0
        return Math.min(hadir, total) / total * 100.0
    }

    private fun hitung() {
        val skor = DoubleArray(4)
        skor[0] = nilaiAbsen()
        skor[1] = angka(editNilai[1]).coerceIn(0.0, 100.0)
        skor[2] = angka(editNilai[2]).coerceIn(0.0, 100.0)
        skor[3] = angka(editNilai[3]).coerceIn(0.0, 100.0)

        if (angka(editTotal) > 0.0) {
            teksAbsen.text = getString(
                R.string.format_absen_hasil,
                format(skor[0], 2),
                format(Math.min(angka(editHadir).coerceAtLeast(0.0), angka(editTotal)), 0),
                format(angka(editTotal), 0)
            )
        } else {
            teksAbsen.setText(R.string.kalk_absen_kosong)
        }

        var totalBobot = 0.0
        var jumlah = 0.0
        val poin = DoubleArray(4)

        for (i in kode.indices) {
            val bobot = angka(editBobot[i]).coerceAtLeast(0.0)
            totalBobot += bobot
            jumlah += skor[i] * bobot
            poin[i] = skor[i] * bobot / 100.0
            store.simpanTeks("bobotv2_" + kode[i], editBobot[i].text.toString())
        }

        if (totalBobot <= 0.0) {
            teksPeringatan.visibility = View.VISIBLE
            teksPeringatan.setText(R.string.kalk_bobot_nol)
            teksHasil.text = "-"
            teksHuruf.text = ""
            teksRincian.text = ""
            return
        }

        if (Math.abs(totalBobot - 100.0) > 0.001) {
            teksPeringatan.visibility = View.VISIBLE
            teksPeringatan.text = getString(R.string.format_peringatan_bobot, format(totalBobot, 0))
        } else {
            teksPeringatan.visibility = View.GONE
        }

        val akhir = jumlah / totalBobot
        teksHasil.text = format(akhir, 2)
        val mutu = skala(akhir)
        teksHuruf.text = getString(R.string.format_huruf, mutu[0], mutu[1], mutu[2])
        teksRincian.text = getString(
            R.string.format_rincian,
            format(poin[0], 2), format(poin[1], 2), format(poin[2], 2), format(poin[3], 2)
        )
    }

    private fun format(nilai: Double, desimal: Int): String {
        return String.format(Locale.forLanguageTag("id-ID"), "%." + desimal + "f", nilai)
    }

    private fun skala(nilai: Double): Array<String> {
        return when {
            nilai >= 86.0 -> arrayOf("A", "4,00", "Unggul")
            nilai >= 80.0 -> arrayOf("A-", "3,67", "Sangat Baik")
            nilai >= 75.0 -> arrayOf("B+", "3,33", "Baik")
            nilai >= 70.0 -> arrayOf("B", "3,00", "Cukup Baik")
            nilai >= 60.0 -> arrayOf("C+", "2,50", "Cukup")
            nilai >= 50.0 -> arrayOf("C", "2,00", "Rendah")
            nilai >= 41.0 -> arrayOf("D", "1,00", "Sangat Rendah")
            else -> arrayOf("E", "0,00", "Gagal")
        }
    }
}
