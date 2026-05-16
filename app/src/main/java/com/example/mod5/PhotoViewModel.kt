package com.example.mod5

import android.app.Application
import android.content.Context
import android.content.Intent
import android.os.Environment
import androidx.core.content.FileProvider
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class PhotoViewModel(application: Application) : AndroidViewModel(application) {
    private val photosDir: File? =
        application.getExternalFilesDir(Environment.DIRECTORY_PICTURES)
    private val _photos = MutableStateFlow<List<File>>(emptyList())
    val photos: StateFlow<List<File>> = _photos.asStateFlow()

    init {
        loadPhotos()
    }

    fun loadPhotos() {
        viewModelScope.launch(Dispatchers.IO) {
            val files = photosDir
                ?.listFiles { file -> file.extension.equals("jpg", ignoreCase = true) }
                ?: emptyArray()
            _photos.value = files.sortedByDescending { it.lastModified() }
        }
    }

    fun addPhoto(file: File) {
        _photos.value = listOf(file) + _photos.value
    }

    fun createPhotoFile(): File? {
        val timestamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault())
            .format(Date())
        return photosDir?.let { dir ->
            File(dir, "IMG_${timestamp}.jpg")
        }
    }

    fun sharePhoto(context: Context, file: File) {
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.provider",
            file
        )
        val intent = Intent(Intent.ACTION_SEND).apply {
            putExtra(Intent.EXTRA_STREAM, uri)
            type = "image/jpeg"
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(intent, "Поделиться фото"))
    }
}