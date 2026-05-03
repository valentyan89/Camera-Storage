package com.example.kotlinfive

import android.content.ContentValues
import android.content.Context
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class mediaViewModel : ViewModel() {
    var photos by mutableStateOf<List<File>>(emptyList())

    fun loadPhotos(context: Context) {
        viewModelScope.launch(Dispatchers.IO) {
            val dir = context.getExternalFilesDir(Environment.DIRECTORY_PICTURES)
            photos = dir?.listFiles { it.extension.lowercase() == "jpg" }?.sortedByDescending { it.lastModified() } ?: emptyList()
        }
    }

    fun createFile(context: Context): File{
        val nameFile = "IMG_${SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())}.jpg"
        return File(context.getExternalFilesDir(Environment.DIRECTORY_PICTURES), nameFile)
    }

    fun importImageToGallery(context: Context, sourceFile: File, onResult: () -> Unit) {
        viewModelScope.launch(Dispatchers.IO) {
            val resolver = context.contentResolver

            val contentValues = ContentValues().apply {
                put(MediaStore.Images.Media.DISPLAY_NAME, sourceFile.name)
                put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg")

                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    put(MediaStore.Images.Media.RELATIVE_PATH, Environment.DIRECTORY_PICTURES + "/MyGalleryApp")
                    put(MediaStore.Images.Media.IS_PENDING, 1)
                }
            }

            val uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, contentValues)

            uri?.let { targetUri ->
                resolver.openOutputStream(targetUri)?.use { output ->
                    sourceFile.inputStream().use { input ->
                        input.copyTo(output)
                    }
                }

                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    contentValues.clear()
                    contentValues.put(MediaStore.Images.Media.IS_PENDING, 0)
                    resolver.update(targetUri, contentValues, null, null)
                }

                viewModelScope.launch(Dispatchers.Main) {
                    onResult()
                }
            }
        }
    }
}