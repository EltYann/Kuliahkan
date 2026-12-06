package com.Kuliahku.ui

import android.content.Context
import android.graphics.drawable.GradientDrawable

object Warna {

    private val palet = intArrayOf(
        0xFF3F7DD6.toInt(),
        0xFF7A6CD0.toInt(),
        0xFFE0605E.toInt(),
        0xFF2FA37A.toInt(),
        0xFFD99A1E.toInt(),
        0xFF2E9E9C.toInt()
    )

    val BIRU = 0xFF3F7DD6.toInt()
    val UNGU = 0xFF7A6CD0.toInt()
    val MERAH = 0xFFE0605E.toInt()
    val HIJAU = 0xFF2FA37A.toInt()
    val KUNING = 0xFFD99A1E.toInt()
    val TOSCA = 0xFF2E9E9C.toInt()
    val ABU = 0xFF6B7E96.toInt()

    fun untuk(teks: String): Int {
        var h = 0
        for (c in teks.lowercase()) {
            h = (h * 31 + c.code) and 0x7fffffff
        }
        return palet[h % palet.size]
    }

    fun tipis(warna: Int): Int = (warna and 0x00FFFFFF) or 0x2B000000

    fun dp(konteks: Context, nilai: Int): Int {
        return (nilai * konteks.resources.displayMetrics.density).toInt()
    }

    fun kotak(konteks: Context, warna: Int, radiusDp: Int): GradientDrawable {
        val g = GradientDrawable()
        g.shape = GradientDrawable.RECTANGLE
        g.cornerRadius = dp(konteks, radiusDp).toFloat()
        g.setColor(tipis(warna))
        return g
    }

    fun inisial(teks: String): String {
        val kata = teks.trim().split(" ").filter { it.isNotBlank() }
        if (kata.isEmpty()) return "?"
        if (kata.size == 1) return kata[0].take(2).uppercase()
        return (kata[0].take(1) + kata[1].take(1)).uppercase()
    }
}
