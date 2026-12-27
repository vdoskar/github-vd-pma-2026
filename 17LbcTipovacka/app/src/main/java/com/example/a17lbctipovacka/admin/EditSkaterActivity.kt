package com.example.a17lbctipovacka.admin

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Bundle
import android.util.Base64
import android.view.View
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.a17lbctipovacka.R
import com.example.a17lbctipovacka.Ui
import com.example.a17lbctipovacka.data.Db
import com.example.a17lbctipovacka.data.Skater
import com.example.a17lbctipovacka.databinding.ActivityEditSkaterBinding
import java.io.ByteArrayOutputStream
import java.io.IOException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** Přidání, úprava a smazání hokejisty včetně fotky z galerie. */
class EditSkaterActivity : AppCompatActivity() {

    private lateinit var binding: ActivityEditSkaterBinding
    private var skaterId = ""
    private var photo = "" // fotka převedená na text

    // Systémový výběr obrázku (jako v 11ImageToApp), null = uživatel výběr zrušil
    private val getImage = registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        uri?.let { loadPhoto(it) }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityEditSkaterBinding.inflate(layoutInflater)
        setContentView(binding.root)
        skaterId = intent.getStringExtra(EXTRA_ID).orEmpty()

        binding.btnPhoto.setOnClickListener { getImage.launch("image/*") }
        binding.btnSave.setOnClickListener { save() }
        binding.btnDelete.setOnClickListener { confirmDelete() }
        binding.btnBack.setOnClickListener { finish() }
        binding.btnDelete.visibility = if (skaterId == "") View.GONE else View.VISIBLE

        if (savedInstanceState != null) {
            photo = savedInstanceState.getString(STATE_PHOTO).orEmpty()
            Ui.showPhoto(binding.ivPhoto, photo)
        } else if (skaterId != "") {
            loadSkater()
        }
    }

    private fun loadSkater() {
        Db.skaters.document(skaterId).get()
            .addOnSuccessListener(this) { document ->
                val skater = Skater.from(document)
                binding.etName.setText(skater.name)
                binding.etNumber.setText(skater.number.toString())
                photo = skater.photo
                Ui.showPhoto(binding.ivPhoto, photo)
            }
            .addOnFailureListener(this) { Ui.showError(this, R.string.load_failed, it) }
    }

    /**
     * Zmenší fotku a převede ji na text. Ukládá se přímo do dokumentu ve Firestore,
     * který smí mít nejvýš 1 MB, proto stačí malý náhled.
     */
    private fun loadPhoto(uri: Uri) {
        lifecycleScope.launch {
            try {
                val text = withContext(Dispatchers.IO) { shrink(uri) }
                if (text == null) {
                    Ui.showMessage(this@EditSkaterActivity, R.string.photo_failed)
                } else {
                    photo = text
                    Ui.showPhoto(binding.ivPhoto, photo)
                }
            } catch (e: IOException) {
                Ui.showError(this@EditSkaterActivity, R.string.photo_failed, e)
            }
        }
    }

    private fun shrink(uri: Uri): String? {
        // inSampleSize 4 načte jen čtvrtinu rozlišení, velká fotka by jinak zabrala moc paměti
        val options = BitmapFactory.Options()
        options.inSampleSize = 4
        val original = contentResolver.openInputStream(uri)?.use {
            BitmapFactory.decodeStream(it, null, options)
        } ?: return null

        val width = PHOTO_WIDTH
        val height = (original.height * width / original.width).coerceIn(1, PHOTO_WIDTH * 2)
        val small = Bitmap.createScaledBitmap(original, width, height, true)
        val output = ByteArrayOutputStream()
        small.compress(Bitmap.CompressFormat.JPEG, 80, output)
        return Base64.encodeToString(output.toByteArray(), Base64.NO_WRAP)
    }

    private fun save() {
        val name = binding.etName.text.toString().trim()
        val number = binding.etNumber.text.toString().toIntOrNull()
        if (name == "" || number == null) {
            Ui.showMessage(this, R.string.fill_everything)
            return
        }
        // document() bez ID vytvoří nový dokument s náhodným ID
        val document = if (skaterId == "") Db.skaters.document() else Db.skaters.document(skaterId)
        document.set(mapOf("name" to name, "number" to number, "photo" to photo))
            .addOnSuccessListener(this) { finish() }
            .addOnFailureListener(this) { Ui.showError(this, R.string.save_failed, it) }
    }

    private fun confirmDelete() {
        AlertDialog.Builder(this)
            .setTitle(R.string.delete_skater)
            .setMessage(R.string.delete_skater_question)
            .setPositiveButton(R.string.delete) { _, _ ->
                Db.skaters.document(skaterId).delete()
                    .addOnSuccessListener(this) { finish() }
                    .addOnFailureListener(this) { Ui.showError(this, R.string.save_failed, it) }
            }
            .setNegativeButton(R.string.cancel, null)
            .show()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putString(STATE_PHOTO, photo)
    }

    companion object {
        const val EXTRA_ID = "id"
        private const val STATE_PHOTO = "photo"
        private const val PHOTO_WIDTH = 200
    }
}
