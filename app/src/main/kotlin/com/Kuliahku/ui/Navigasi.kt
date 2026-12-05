package com.Kuliahku.ui

import android.widget.Toast
import androidx.fragment.app.Fragment
import com.Kuliahku.R

fun Fragment.bukaHalaman(halaman: Fragment) {
    parentFragmentManager.beginTransaction()
        .replace(R.id.container, halaman)
        .addToBackStack(null)
        .commit()
}

fun Fragment.tutupHalaman() {
    parentFragmentManager.popBackStack()
}

fun Fragment.kabar(teks: String) {
    val konteks = context ?: return
    Toast.makeText(konteks, teks, Toast.LENGTH_LONG).show()
}

fun Fragment.aman(blok: () -> Unit) {
    if (isAdded && view != null) blok()
}
