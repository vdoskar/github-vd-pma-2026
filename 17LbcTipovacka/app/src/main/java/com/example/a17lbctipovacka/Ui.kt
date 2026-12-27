package com.example.a17lbctipovacka

import android.app.Activity
import android.graphics.BitmapFactory
import android.util.Base64
import android.util.Log
import android.view.View
import android.widget.ArrayAdapter
import android.widget.ImageView
import android.widget.Spinner
import android.widget.Toast
import java.text.ParseException
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** Drobné funkce, které používá víc obrazovek. */
object Ui {
    // Datum se zobrazuje i zadává ve stejném tvaru, například 27.12.2026 18:00
    private const val DATE_FORMAT = "dd.MM.yyyy HH:mm"

    fun formatDate(date: Date): String =
        SimpleDateFormat(DATE_FORMAT, Locale.getDefault()).format(date)

    /** Převede text na datum, null = text není ve správném tvaru. */
    fun parseDate(text: String): Date? {
        val format = SimpleDateFormat(DATE_FORMAT, Locale.getDefault())
        format.isLenient = false // odmítne třeba 32. den v měsíci
        return try {
            format.parse(text.trim())
        } catch (_: ParseException) {
            null
        }
    }

    /** Naplní Spinner texty a vybere položku na pozici [selected]. */
    fun fillSpinner(spinner: Spinner, items: List<String>, selected: Int) {
        val adapter = ArrayAdapter(spinner.context, android.R.layout.simple_spinner_item, items)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinner.adapter = adapter
        if (selected in items.indices) spinner.setSelection(selected)
    }

    /** Zobrazí fotku uloženou jako text, bez fotky ImageView schová. */
    fun showPhoto(imageView: ImageView, photo: String) {
        if (photo == "") {
            imageView.visibility = View.GONE
            return
        }
        val bytes = Base64.decode(photo, Base64.DEFAULT)
        imageView.setImageBitmap(BitmapFactory.decodeByteArray(bytes, 0, bytes.size))
        imageView.visibility = View.VISIBLE
    }

    fun showMessage(activity: Activity, message: Int) {
        Toast.makeText(activity, message, Toast.LENGTH_LONG).show()
    }

    /** Podrobnosti chyby patří do Logcatu, uživateli stačí srozumitelná zpráva. */
    fun showError(activity: Activity, message: Int, error: Exception) {
        Log.w("LbcTipovacka", activity.getString(message), error)
        showMessage(activity, message)
    }
}
