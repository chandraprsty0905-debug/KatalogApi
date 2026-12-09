package com.pointsindonesia.katalog

import android.content.Context
import android.graphics.Canvas
import android.graphics.DashPathEffect
import android.graphics.Paint
import android.graphics.RectF
import android.util.AttributeSet
import android.util.TypedValue
import android.view.View

// Mockup sederhana: 4 persegi panjang (depan, belakang, lengan kiri, lengan kanan)
class MockupSablonView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null
) : View(context, attrs) {

    private class Zona(val bidang: Int, val x0: Float, val y0: Float, val x1: Float, val y1: Float)

    private companion object {
        const val DEPAN = 0
        const val BELAKANG = 1
        const val LENGAN_KIRI = 2
        const val LENGAN_KANAN = 3
    }

    private var penanda: Map<PosisiSablon, ElemenSablon> = emptyMap()
    private var tampilLengan = true

    private val jarak = dp(12f)
    private val jarakBaris = dp(12f)
    private val labelTinggi = dp(20f)
    private val radius = dp(12f)

    private val kuasBadan = Paint(Paint.ANTI_ALIAS_FLAG)
    private val kuasGaris = Paint(Paint.ANTI_ALIAS_FLAG)
    private val kuasPanduan = Paint(Paint.ANTI_ALIAS_FLAG)
    private val kuasIsi = Paint(Paint.ANTI_ALIAS_FLAG)
    private val kuasJudul = Paint(Paint.ANTI_ALIAS_FLAG)
    private val kuasTeks = Paint(Paint.ANTI_ALIAS_FLAG)
    private val kuasTeksPanduan = Paint(Paint.ANTI_ALIAS_FLAG)

    private val bidangRect = RectF()
    private val zonaRect = RectF()

    // Posisi tiap zona sebagai pecahan dari persegi panjangnya
    private val zona = mapOf(
        PosisiSablon.DADA_KANAN to Zona(DEPAN, 0.08f, 0.10f, 0.46f, 0.26f),
        PosisiSablon.DADA_KIRI to Zona(DEPAN, 0.54f, 0.10f, 0.92f, 0.26f),
        PosisiSablon.DEPAN_TENGAH to Zona(DEPAN, 0.20f, 0.34f, 0.80f, 0.74f),
        PosisiSablon.BELAKANG_ATAS to Zona(BELAKANG, 0.25f, 0.08f, 0.75f, 0.22f),
        PosisiSablon.BELAKANG_TENGAH to Zona(BELAKANG, 0.20f, 0.32f, 0.80f, 0.68f),
        PosisiSablon.BELAKANG_BAWAH to Zona(BELAKANG, 0.25f, 0.78f, 0.75f, 0.92f),
        PosisiSablon.LENGAN_KIRI to Zona(LENGAN_KIRI, 0.15f, 0.22f, 0.85f, 0.78f),
        PosisiSablon.LENGAN_KANAN to Zona(LENGAN_KANAN, 0.15f, 0.22f, 0.85f, 0.78f)
    )

    private val judul = mapOf(
        DEPAN to "DEPAN",
        BELAKANG to "BELAKANG",
        LENGAN_KIRI to "LENGAN KIRI",
        LENGAN_KANAN to "LENGAN KANAN"
    )

    init {
        kuasBadan.style = Paint.Style.FILL
        kuasBadan.color = 0xFFFFFFFF.toInt()

        kuasGaris.style = Paint.Style.STROKE
        kuasGaris.strokeWidth = dp(1f)
        kuasGaris.color = 0xFFD9E1EE.toInt()

        kuasPanduan.style = Paint.Style.STROKE
        kuasPanduan.strokeWidth = dp(1f)
        kuasPanduan.color = 0xFFC9D1DB.toInt()
        kuasPanduan.pathEffect = DashPathEffect(floatArrayOf(dp(4f), dp(3f)), 0f)

        kuasIsi.style = Paint.Style.FILL

        kuasJudul.color = 0xFF8A94A6.toInt()
        kuasJudul.textSize = sp(10f)
        kuasJudul.textAlign = Paint.Align.CENTER
        kuasJudul.isFakeBoldText = true

        kuasTeks.textSize = sp(9f)
        kuasTeks.textAlign = Paint.Align.CENTER

        kuasTeksPanduan.color = 0xFFA7B0BF.toInt()
        kuasTeksPanduan.textSize = sp(9f)
        kuasTeksPanduan.textAlign = Paint.Align.CENTER

        contentDescription = "Ilustrasi penempatan sablon atau bordir pada depan, belakang, dan lengan baju"
    }

    // ===== Pengaturan dari luar =====
    fun setPenanda(peta: Map<PosisiSablon, ElemenSablon>) {
        penanda = HashMap(peta)
        invalidate()
    }

    fun setTampilLengan(ya: Boolean) {
        if (tampilLengan != ya) {
            tampilLengan = ya
            requestLayout()
        }
        invalidate()
    }

    // ===== Ukuran =====
    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        val lebar = MeasureSpec.getSize(widthMeasureSpec)
        setMeasuredDimension(lebar, tinggiUntuk(lebar.toFloat()).toInt())
    }

    private fun tinggiUntuk(lebar: Float): Float {
        val bw = (lebar - jarak) / 2f
        val bh = bw * 4f / 3f
        val sh = bw * 0.5f
        val baris1 = labelTinggi + bh
        return if (tampilLengan) baris1 + jarakBaris + labelTinggi + sh else baris1
    }

    private fun petakBidang(bidang: Int, lebar: Float, hasil: RectF) {
        val bw = (lebar - jarak) / 2f
        val bh = bw * 4f / 3f
        val sh = bw * 0.5f
        val kiri = if (bidang == DEPAN || bidang == LENGAN_KIRI) 0f else bw + jarak
        if (bidang == DEPAN || bidang == BELAKANG) {
            hasil.set(kiri, labelTinggi, kiri + bw, labelTinggi + bh)
        } else {
            val atas = labelTinggi + bh + jarakBaris + labelTinggi
            hasil.set(kiri, atas, kiri + bw, atas + sh)
        }
    }

    // ===== Gambar =====
    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val lebar = width.toFloat()

        val daftarBidang = if (tampilLengan) {
            listOf(DEPAN, BELAKANG, LENGAN_KIRI, LENGAN_KANAN)
        } else {
            listOf(DEPAN, BELAKANG)
        }
        for (b in daftarBidang) {
            petakBidang(b, lebar, bidangRect)
            canvas.drawText(judul[b] ?: "", bidangRect.centerX(), bidangRect.top - dp(6f), kuasJudul)
            canvas.drawRoundRect(bidangRect, radius, radius, kuasBadan)
            canvas.drawRoundRect(bidangRect, radius, radius, kuasGaris)
        }

        for ((pos, z) in zona) {
            val bidangLengan = z.bidang == LENGAN_KIRI || z.bidang == LENGAN_KANAN
            if (!tampilLengan && bidangLengan) continue

            petakBidang(z.bidang, lebar, bidangRect)
            val bw = bidangRect.width()
            val bh = bidangRect.height()
            zonaRect.set(
                bidangRect.left + z.x0 * bw,
                bidangRect.top + z.y0 * bh,
                bidangRect.left + z.x1 * bw,
                bidangRect.top + z.y1 * bh
            )

            val elemen = penanda[pos]
            if (elemen == null) gambarPanduan(canvas, pos) else gambarPenanda(canvas, pos, elemen)
        }
    }

    private fun gambarPanduan(canvas: Canvas, pos: PosisiSablon) {
        val r = dp(6f)
        canvas.drawRoundRect(zonaRect, r, r, kuasPanduan)
        val fm = kuasTeksPanduan.fontMetrics
        val y = zonaRect.centerY() - (fm.ascent + fm.descent) / 2f
        canvas.drawText(pos.pendek, zonaRect.centerX(), y, kuasTeksPanduan)
    }

    private fun gambarPenanda(canvas: Canvas, pos: PosisiSablon, elemen: ElemenSablon) {
        val r = dp(6f)
        kuasIsi.color = elemen.warna
        canvas.drawRoundRect(zonaRect, r, r, kuasIsi)

        kuasTeks.color = elemen.warnaTeks
        val fm = kuasTeks.fontMetrics
        val geser = (fm.ascent + fm.descent) / 2f
        val cy = zonaRect.centerY()

        if (zonaRect.height() >= dp(24f)) {
            // Dua baris: nama elemen dan label posisi (Kiri/Kanan/Atas/dst)
            val jarakBaris2 = kuasTeks.textSize * 1.2f
            kuasTeks.isFakeBoldText = true
            canvas.drawText(elemen.label, zonaRect.centerX(), cy - jarakBaris2 / 2f - geser, kuasTeks)
            kuasTeks.isFakeBoldText = false
            canvas.drawText(pos.pendek, zonaRect.centerX(), cy + jarakBaris2 / 2f - geser, kuasTeks)
        } else {
            kuasTeks.isFakeBoldText = true
            canvas.drawText("${elemen.label} ${pos.pendek}", zonaRect.centerX(), cy - geser, kuasTeks)
            kuasTeks.isFakeBoldText = false
        }
    }

    private fun dp(n: Float): Float =
        TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, n, resources.displayMetrics)

    private fun sp(n: Float): Float =
        TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_SP, n, resources.displayMetrics)
}