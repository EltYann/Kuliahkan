package com.Kuliahku.ui

import android.widget.Toast
import androidx.fragment.app.Fragment
import android.view.View
import com.Kuliahku.R
import com.Kuliahku.data.Repo

fun Fragment.bukaHalaman(halaman: Fragment) {
    parentFragmentManager.beginTransaction()
        .replace(R.id.container, halaman)
        .addToBackStack(null)
        .commitAllowingStateLoss()
}

fun Fragment.tutupHalaman() {
    if (!parentFragmentManager.isStateSaved) {
        parentFragmentManager.popBackStack()
    }
}

fun Fragment.kabar(teks: String) {
    val konteks = context ?: return
    Toast.makeText(konteks, teks, Toast.LENGTH_LONG).show()
}

fun Fragment.aman(blok: () -> Unit) {
    if (isAdded && view != null) blok()
}

fun Fragment.pasangTarikSegar(root: View, sasaran: View) {
    val tarik = root.findViewById<TarikSegar>(R.id.tarik_segar) ?: return
    tarik.sasaran = sasaran
    tarik.saatSegar = {
        Repo.segarkan { _ ->
            aman {
                tarik.selesai()
                if (Repo.offline) kabar(getString(R.string.segar_gagal))
            }
        }
    }
}
