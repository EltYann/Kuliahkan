package com.Kuliahku.ui

import android.content.Context
import android.util.AttributeSet
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.ViewConfiguration
import android.widget.FrameLayout
import com.google.android.material.progressindicator.CircularProgressIndicator
import kotlin.math.abs

class TarikSegar @JvmOverloads constructor(
    konteks: Context,
    atribut: AttributeSet? = null
) : FrameLayout(konteks, atribut) {

    var sasaran: View? = null
    var saatSegar: (() -> Unit)? = null

    private val indikator = CircularProgressIndicator(konteks)
    private val geserMinimal = ViewConfiguration.get(konteks).scaledTouchSlop
    private val ambang = Warna.dp(konteks, 64).toFloat()
    private val batas = Warna.dp(konteks, 120).toFloat()
    private val setengahIndikator = Warna.dp(konteks, 20).toFloat()
    private var isi: View? = null
    private var awalX = 0f
    private var awalY = 0f
    private var menarik = false
    private var sedangSegar = false

    override fun onFinishInflate() {
        super.onFinishInflate()
        isi = if (childCount > 0) getChildAt(0) else null
        indikator.isIndeterminate = true
        indikator.visibility = View.INVISIBLE
        val param = LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT)
        param.gravity = Gravity.TOP or Gravity.CENTER_HORIZONTAL
        addView(indikator, 0, param)
    }

    private fun bisaTarik(): Boolean {
        if (sedangSegar) return false
        val s = sasaran
        return s == null || !s.canScrollVertically(-1)
    }

    override fun onInterceptTouchEvent(ev: MotionEvent): Boolean {
        when (ev.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                awalX = ev.x
                awalY = ev.y
                menarik = false
            }
            MotionEvent.ACTION_MOVE -> {
                if (!menarik) {
                    if (bisaTarik()) {
                        val dy = ev.y - awalY
                        val dx = abs(ev.x - awalX)
                        if (dy > geserMinimal && dy > dx) {
                            menarik = true
                            awalY = ev.y
                        }
                    } else {
                        awalY = ev.y
                    }
                }
            }
            MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> menarik = false
        }
        return menarik
    }

    override fun onTouchEvent(ev: MotionEvent): Boolean {
        if (!menarik) return super.onTouchEvent(ev)
        when (ev.actionMasked) {
            MotionEvent.ACTION_MOVE -> {
                val jarak = ((ev.y - awalY) * 0.5f).coerceIn(0f, batas)
                geser(jarak)
            }
            MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                menarik = false
                val jarak = isi?.translationY ?: 0f
                if (jarak >= ambang && saatSegar != null) {
                    mulaiSegar()
                } else {
                    kembali()
                }
            }
        }
        return true
    }

    private fun geser(jarak: Float) {
        isi?.translationY = jarak
        indikator.visibility = View.VISIBLE
        indikator.alpha = (jarak / ambang).coerceIn(0f, 1f)
        indikator.translationY = jarak / 2f - setengahIndikator
    }

    private fun mulaiSegar() {
        sedangSegar = true
        isi?.animate()?.translationY(ambang)?.setDuration(150)?.start()
        indikator.alpha = 1f
        indikator.translationY = ambang / 2f - setengahIndikator
        saatSegar?.invoke()
    }

    private fun kembali() {
        isi?.animate()?.translationY(0f)?.setDuration(150)?.start()
        indikator.visibility = View.INVISIBLE
    }

    fun selesai() {
        sedangSegar = false
        kembali()
    }
}
