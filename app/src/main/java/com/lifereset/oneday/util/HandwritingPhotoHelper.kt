package com.lifereset.oneday.util

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.core.content.FileProvider
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object HandwritingPhotoHelper {

    fun createPhotoFileAndUri(context: Context, prefix: String = "note"): Pair<File, Uri> {
        val dir = File(context.filesDir, "handwriting").apply {
            if (!exists()) mkdirs()
        }
        val stamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
        val file = File(dir, "${prefix}_${stamp}.jpg")
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )
        return file to uri
    }

    fun decodeSampledBitmap(filePath: String, maxSizePx: Int = 800): Bitmap? {
        val file = File(filePath)
        if (!file.exists()) return null
        val options = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeFile(filePath, options)
        var sampleSize = 1
        while (options.outWidth / sampleSize > maxSizePx || options.outHeight / sampleSize > maxSizePx) {
            sampleSize *= 2
        }
        val decodeOptions = BitmapFactory.Options().apply { inSampleSize = sampleSize }
        return BitmapFactory.decodeFile(filePath, decodeOptions)
    }
}
