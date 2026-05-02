package com.example.mod5

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.io.File

class EntriesViewModel(application: Application) : AndroidViewModel(application) {
    private val filesDir: File = application.filesDir
    private val _entries = MutableStateFlow<List<Entry>>(emptyList())
    val entries: StateFlow<List<Entry>> = _entries.asStateFlow()

    init {
        viewModelScope.launch(Dispatchers.IO) {
            val files = filesDir.listFiles { file -> file.extension == "txt" }
                ?: emptyArray()

            val loaded = files
                .sortedByDescending { it.name }
                .mapNotNull { parseFile(it) }

            _entries.value = loaded
        }
    }

    fun saveEntry(title: String, text: String) {
        viewModelScope.launch(Dispatchers.IO) {
            val timestamp = System.currentTimeMillis()
            val safeTitle = title.trim()
                .replace(Regex("[^\\w\\u0400-\\u04FF]"), "_")
                .take(50)
            val fileName = if (safeTitle.isNotEmpty()) {
                "${timestamp}_${safeTitle}.txt"
            } else {
                "${timestamp}.txt"
            }

            val file = File(filesDir, fileName)
            file.writeText("${title.trim()}\n${text.trim()}", Charsets.UTF_8)

            val newEntry = Entry(
                fileName = fileName,
                title = title.trim(),
                text = text.trim(),
                timestamp = timestamp
            )

            _entries.value = listOf(newEntry) + _entries.value
        }
    }

    fun updateEntry(entry: Entry, newTitle: String, newText: String) {
        viewModelScope.launch(Dispatchers.IO) {
            val file = File(filesDir, entry.fileName)
            file.writeText("${newTitle.trim()}\n${newText.trim()}", Charsets.UTF_8)

            val updated = entry.copy(title = newTitle.trim(), text = newText.trim())
            _entries.value = _entries.value.map {
                if (it.fileName == entry.fileName) updated else it
            }
        }
    }

    fun deleteEntry(entry: Entry) {
        viewModelScope.launch(Dispatchers.IO) {
            File(filesDir, entry.fileName).delete()
            _entries.value = _entries.value.filter { it.fileName != entry.fileName }
        }
    }

    private fun parseFile(file: File): Entry? {
        return try {
            val lines = file.readLines(Charsets.UTF_8)
            val title = lines.firstOrNull().orEmpty()
            val text = lines.drop(1).joinToString("\n")
            val timestamp = file.name.substringBefore("_").toLongOrNull()
                ?: file.lastModified()
            Entry(
                fileName = file.name,
                title = title,
                text = text,
                timestamp = timestamp
            )
        } catch (e: Exception) {
            null
        }
    }
}