package com.cikal.bkksmkn6.util

import android.text.method.LinkMovementMethod
import android.widget.ImageView
import android.widget.TextView
import androidx.core.text.HtmlCompat
import coil.load
import com.cikal.bkksmkn6.R
import org.w3c.dom.Text
import java.io.IOException
import java.time.LocalDate
import java.time.OffsetTime
import java.time.format.DateTimeFormatter
import java.util.Locale
import retrofit2.HttpException
import java.time.OffsetDateTime

object ApiError {
    fun message(e: Throwable):  String = when (e) {
        is HttpException -> when (e.code()) {
            401 -> "Kunci API tidak valid atau sudah dinonaktifkan."
            404 -> "Data tidak ditemukan."
            429 -> "Terlalu banyak permintaan. Tunggu sebentar lalu coba lagi."
            else -> "Terjadi kesalahan di server (kode ${e.code()})."
        }
        is IOException -> "Tidak ada koneksi intenet."
        else -> "Terjadi kesalahan: ${e.message}"
    }
}

private val localeId = Locale("id", "ID")
fun String?.tanggalIndo(): String? {
    if (this.isNullOrBlank()) return null
    val fmt = DateTimeFormatter.ofPattern("d MM yyyy", localeId)
    return try {
        OffsetDateTime.parse(this).format(fmt)
    } catch (e: Exception) {
        try {
            LocalDate.parse(this.take(10)).format(fmt)
        } catch (e2: Exception) {
            this
        }
    }
}

fun String?.isBeritaBaru(): Boolean {
    if (this.isNullOrBlank()) return false
    val tanggal = try {
        OffsetDateTime.parse(this).toLocalDate()
    } catch (_: Exception) {
        try {
            LocalDate.parse(this.take(10))
        } catch (_: Exception) {
            return false
        }
    }
    val hariIni = LocalDate.now()
    return !tanggal.isAfter(hariIni) && !tanggal.isBefore(hariIni.minusDays(7))
}

fun ImageView.loadImage(url: String?) {
    if (url.isNullOrBlank()) {
        setImageResource(R.drawable.bg_placeholder)
    } else {
        load(url) {
            crossfade(true)
            placeholder(R.drawable.bg_placeholder)
            error(R.drawable.bg_placeholder)
        }
    }
}

fun TextView.setTextOrHide(value: String?) {
    if (value.isNullOrBlank()) {
        visibility = android.view.View.GONE
    } else {
        visibility = android.view.View.VISIBLE
        text = value
    }
}

fun TextView.setRichText(html: String?, plain: String?) {
    when {
        !html.isNullOrBlank() -> {
            visibility = android.view.View.VISIBLE
            text = HtmlCompat.fromHtml(html, HtmlCompat.FROM_HTML_MODE_COMPACT).trimEnd()
            movementMethod = LinkMovementMethod.getInstance()
        }
        !plain.isNullOrBlank() -> {
            visibility = android.view.View.VISIBLE
            text = plain.trim()
        }
        else -> visibility = android.view.View.GONE
    }
}
