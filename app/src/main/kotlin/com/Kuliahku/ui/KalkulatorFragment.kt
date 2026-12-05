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

    private val kode = listOf("tugas", "kuis", "uts", "uas")
    private val bobotBawaan = listOf("20", "10", "30", "40")

    private lateinit var store: StatusStore
    private lateinit var editNilai: List<EditText>
    private lateinit var editBobot: List<EditText>
    private lateinit var teksHasil: TextView
    private lateinit var teksHuruf: TextView
    private lateinit var teksPeringatan: TextView

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        store = StatusStore(requireContext())
        teksHasil = view.findViewById(R.id.teks_hasil_nilai)
        teksHuruf = view.findViewById(R.id.teks_hasil_huruf)
        teksPeringatan = view.findViewById(R.id.teks_peringatan_bobot)

        editNilai = listOf(
            view.findViewById<EditText>(R.id.edit_nilai_tugas),
            view.findViewById<EditText>(R.id.edit_nilai_kuis),
            view.findViewById<EditText>(R.id.edit_nilai_uts),
            view.findViewById<EditText>(R.id.edit_nilai_uas)
        )
        editBobot = listOf(
            view.findViewById<EditText>(R.id.edit_bobot_tugas),
            view.findViewById<EditText>(R.id.edit_bobot_kuis),
            view.findViewById<EditText>(R.id.edit_bobot_uts),
            view.findViewById<EditText>(R.id.edit_bobot_uas)
        )

        for (i in kode.indices) {
            editBobot[i].setText(store.ambilTeks("bobot_" + kode[i], bobotBawaan[i]))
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

    private fun hitung() {
        var totalBobot = 0.0
        var jumlah = 0.0

        for (i in kode.indices) {
            val nilai = angka(editNilai[i]).coerceIn(0.0, 100.0)
            val bobot = angka(editBobot[i]).coerceAtLeast(0.0)
            totalBobot += bobot
            jumlah += nilai * bobot
            store.simpanTeks("bobot_" + kode[i], editBobot[i].text.toString())
        }

        if (totalBobot <= 0.0) {
            teksPeringatan.visibility = View.VISIBLE
            teksPeringatan.setText(R.string.kalk_bobot_nol)
            teksHasil.text = "-"
            teksHuruf.text = ""
            return
        }

        if (Math.abs(totalBobot - 100.0) > 0.001) {
            teksPeringatan.visibility = View.VISIBLE
            teksPeringatan.text = getString(R.string.format_peringatan_bobot, format(totalBobot))
        } else {
            teksPeringatan.visibility = View.GONE
        }

        val akhir = jumlah / totalBobot
        teksHasil.text = String.format(Locale.forLanguageTag("id-ID"), "%.2f", akhir)
        teksHuruf.text = getString(R.string.format_huruf, huruf(akhir))
    }

    private fun format(nilai: Double): String {
        return String.format(Locale.forLanguageTag("id-ID"), "%.0f", nilai)
    }

    private fun huruf(nilai: Double): String {
        return when {
            nilai >= 85.0 -> "A"
            nilai >= 70.0 -> "B"
            nilai >= 55.0 -> "C"
            nilai >= 40.0 -> "D"
            else -> "E"
        }
    }
}
