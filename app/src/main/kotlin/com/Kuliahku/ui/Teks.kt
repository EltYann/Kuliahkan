package com.Kuliahku.ui

import android.content.Context
import com.Kuliahku.R

object Teks {

    fun sisaHari(konteks: Context, sisa: Int): String {
        return when {
            sisa == 0 -> konteks.getString(R.string.sisa_hari_ini)
            sisa == 1 -> konteks.getString(R.string.sisa_besok)
            sisa > 1 -> konteks.getString(R.string.format_sisa_hari, sisa)
            else -> konteks.getString(R.string.format_terlambat, -sisa)
        }
    }
}
