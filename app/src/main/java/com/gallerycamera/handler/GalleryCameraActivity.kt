package com.gallerycamera.handler

import android.app.Activity
import android.content.Intent
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Bundle
import android.provider.MediaStore
import android.widget.Toast
import java.io.FileNotFoundException

/**
 * Camera-intent handler that lets the user choose an existing image.
 * If the caller supplies MediaStore.EXTRA_OUTPUT, the chosen image is copied there.
 * Otherwise a small bitmap is returned in the conventional "data" extra.
 */
class GalleryCameraActivity : Activity() {
    private var outputUri: Uri? = null
    private var pickerLaunched = false

    @Suppress("DEPRECATION")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        outputUri = intent.getParcelableExtra(MediaStore.EXTRA_OUTPUT)
        launchPicker()
    }

    private fun launchPicker() {
        if (pickerLaunched) return
        pickerLaunched = true
        val pick = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
            addCategory(Intent.CATEGORY_OPENABLE)
            type = "image/*"
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        try {
            startActivityForResult(pick, REQUEST_PICK)
        } catch (_: Exception) {
            // Fallback for devices without the document picker.
            val fallback = Intent(Intent.ACTION_GET_CONTENT).apply {
                type = "image/*"
                addCategory(Intent.CATEGORY_OPENABLE)
            }
            try {
                startActivityForResult(fallback, REQUEST_PICK)
            } catch (_: Exception) {
                Toast.makeText(this, "Não foi possível abrir a galeria.", Toast.LENGTH_LONG).show()
                setResult(RESULT_CANCELED)
                finish()
            }
        }
    }

    @Deprecated("Legacy activity result is retained for broad camera-app compatibility")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode != REQUEST_PICK) return
        if (resultCode != RESULT_OK || data?.data == null) {
            setResult(RESULT_CANCELED)
            finish()
            return
        }

        val selectedUri = data.data!!
        try {
            val destination = outputUri
            if (destination != null) {
                copyToOutput(selectedUri, destination)
                val result = Intent().apply {
                    setData(destination)
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                    clipData = android.content.ClipData.newUri(contentResolver, "selected-image", destination)
                }
                setResult(RESULT_OK, result)
            } else {
                // The standard no-EXTRA_OUTPUT camera contract returns a thumbnail bitmap.
                val options = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                contentResolver.openInputStream(selectedUri)?.use {
                    BitmapFactory.decodeStream(it, null, options)
                }
                options.inSampleSize = calculateSampleSize(options, 512, 512)
                options.inJustDecodeBounds = false
                val bitmap = contentResolver.openInputStream(selectedUri)?.use {
                    BitmapFactory.decodeStream(it, null, options)
                }
                if (bitmap == null) throw FileNotFoundException("Não foi possível ler a imagem")
                setResult(RESULT_OK, Intent().putExtra("data", bitmap))
            }
        } catch (e: Exception) {
            Toast.makeText(this, "Erro ao devolver a imagem: ${e.localizedMessage ?: "falha ao ler arquivo"}", Toast.LENGTH_LONG).show()
            setResult(RESULT_CANCELED)
        }
        finish()
    }

    private fun copyToOutput(source: Uri, destination: Uri) {
        val input = contentResolver.openInputStream(source)
            ?: throw FileNotFoundException("Não foi possível abrir a imagem escolhida")
        val output = contentResolver.openOutputStream(destination, "w")
            ?: throw FileNotFoundException("O aplicativo solicitante não liberou o destino da imagem")
        input.use { src -> output.use { dst -> src.copyTo(dst) } }
    }

    private fun calculateSampleSize(options: BitmapFactory.Options, reqWidth: Int, reqHeight: Int): Int {
        var sample = 1
        var width = options.outWidth
        var height = options.outHeight
        while (width / 2 >= reqWidth && height / 2 >= reqHeight) {
            width /= 2
            height /= 2
            sample *= 2
        }
        return sample
    }

    companion object { private const val REQUEST_PICK = 4102 }
}
