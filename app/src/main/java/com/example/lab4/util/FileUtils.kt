package com.example.lab4.util

import android.content.Context
import android.os.Environment
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object FileUtils {
    fun getPhotoDirectory(context: Context): File {
        val mediaDir = context.getExternalFilesDir(Environment.DIRECTORY_PICTURES)
        val photoDir = File(mediaDir, "PhotoStorage")
        if (!photoDir.exists()) {
            photoDir.mkdirs()
        }
        return photoDir
    }
    
    fun createPhotoFile(context: Context): File {
        val timeStamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
        val photoDir = getPhotoDirectory(context)
        return File(photoDir, "IMG_${timeStamp}.jpg")
    }
    
    fun deletePhotoFile(filePath: String): Boolean {
        return try {
            val file = File(filePath)
            file.exists() && file.delete()
        } catch (e: Exception) {
            false
        }
    }
}

