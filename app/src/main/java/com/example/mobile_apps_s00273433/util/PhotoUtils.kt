package com.example.mobile_apps_s00273433.util

import android.content.Context
import android.graphics.*
import androidx.exifinterface.media.ExifInterface
import java.io.File

//photo directory for the app
fun photoDir(context: Context): File = File(context.filesDir, "photos").apply{ mkdirs() }

//creates a new file for a new photo
fun newPhotoFile(context: Context): File =
    File(photoDir(context), "photo_${System.currentTimeMillis()}.jpg")

fun loadPhoto(path: String, maxSize: Int = 1280): Bitmap? {
    if (!File(path).exists()) return null

    //reads photo size and picks sample factor for compression
    val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    BitmapFactory.decodeFile(path, bounds)
    var sample = 1
    while (bounds.outWidth / (sample * 2) >= maxSize || bounds.outHeight /
        (sample * 2) >= maxSize) {
        sample *= 2
    }

    //compressed file decoder
    val bitmap = BitmapFactory.decodeFile(path, BitmapFactory.Options().apply
    { inSampleSize = sample })
        ?: return null

    //rotates according to EXIF
    val degrees = when (
        ExifInterface(path).getAttributeInt(ExifInterface.TAG_ORIENTATION,
            ExifInterface.ORIENTATION_NORMAL)
    ) {
        ExifInterface.ORIENTATION_ROTATE_90 -> 90f
        ExifInterface.ORIENTATION_ROTATE_180 -> 180f
        ExifInterface.ORIENTATION_ROTATE_270 -> 270f
        else -> 0f
    }
    if (degrees == 0f) return bitmap
    val matrix = Matrix().apply { postRotate(degrees) }
    return Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height,
        matrix, true)
}