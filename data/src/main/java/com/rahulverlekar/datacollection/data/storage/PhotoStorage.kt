package com.rahulverlekar.datacollection.data.storage

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.net.Uri
import androidx.exifinterface.media.ExifInterface
import java.io.File
import java.io.IOException
import java.util.UUID

internal class PhotoStorage(private val context: Context) {
    private val resolver get() = context.contentResolver

    fun save(uri: Uri): File {
        val directory = File(context.filesDir, "photos")
        if (!directory.isDirectory && !directory.mkdirs()) throw IOException("Cannot create photo directory")
        val output = File(directory, "${UUID.randomUUID()}.jpg")
        val image = resize(uri)
        try {
            output.outputStream().use {
                if (!image.compress(Bitmap.CompressFormat.JPEG, 80, it)) throw IOException("JPEG encoding failed")
            }
            return output
        } catch (failure: Exception) {
            output.delete()
            throw failure
        } finally {
            image.recycle()
        }
    }

    private fun resize(uri: Uri): Bitmap {
        fun open() = resolver.openInputStream(uri) ?: throw IOException("Photo unavailable")
        val exif = open().use { ExifInterface(it) }
        val options = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        open().use { BitmapFactory.decodeStream(it, null, options) }
        val longest = maxOf(options.outWidth, options.outHeight)
        if (longest <= 0) throw IOException("Invalid photo")
        options.inJustDecodeBounds = false
        options.inSampleSize = 1
        while (longest / options.inSampleSize >= 2560) {
            options.inSampleSize = options.inSampleSize * 2
        }
        val source = open().use { BitmapFactory.decodeStream(it, null, options) }
            ?: throw IOException("Cannot decode photo")
        val scale = minOf(1f, 1280f / maxOf(source.width, source.height))
        val transform = Matrix().apply {
            setScale(if (exif.isFlipped) -scale else scale, scale)
            postRotate(exif.rotationDegrees.toFloat())
        }
        val result = Bitmap.createBitmap(source, 0, 0, source.width, source.height, transform, true)
        if (result !== source) source.recycle()
        return result
    }
}
