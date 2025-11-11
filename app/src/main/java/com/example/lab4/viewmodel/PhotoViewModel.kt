package com.example.lab4.viewmodel

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.lab4.data.Photo
import com.example.lab4.data.PhotoDatabase
import com.example.lab4.repository.PhotoRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.io.FileOutputStream

class PhotoViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: PhotoRepository
    
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()
    
    val photos: StateFlow<List<Photo>> = _searchQuery
        .flatMapLatest { query ->
            if (query.isEmpty()) {
                repository.allPhotos
            } else {
                repository.searchPhotos(query)
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )
    
    private val _selectedPhoto = MutableStateFlow<Photo?>(null)
    val selectedPhoto: StateFlow<Photo?> = _selectedPhoto.asStateFlow()
    
    init {
        val database = PhotoDatabase.getDatabase(application)
        repository = PhotoRepository(database.photoDao())
    }
    
    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }
    
    suspend fun savePhotoFromUri(uri: Uri, title: String = "", description: String = "", tags: String = ""): Long {
        return try {
            val context = getApplication<Application>()
            val photoFile: java.io.File
            
            // Если URI указывает на файл, используем его напрямую
            if (uri.scheme == "file") {
                photoFile = java.io.File(uri.path ?: return -1L)
            } else {
                // Иначе копируем файл в директорию приложения
                photoFile = com.example.lab4.util.FileUtils.createPhotoFile(context)
                context.contentResolver.openInputStream(uri)?.use { inputStream ->
                    FileOutputStream(photoFile).use { outputStream ->
                        inputStream.copyTo(outputStream)
                    }
                } ?: return -1L
            }
            
            val photo = Photo(
                filePath = photoFile.absolutePath,
                title = title,
                description = description,
                tags = tags
            )
            repository.insertPhoto(photo)
        } catch (e: Exception) {
            e.printStackTrace()
            -1L
        }
    }
    
    fun updatePhoto(photo: Photo) {
        viewModelScope.launch {
            repository.updatePhoto(photo)
        }
    }
    
    fun deletePhoto(photo: Photo) {
        viewModelScope.launch {
            repository.deletePhoto(photo)
            // Удаляем файл с диска
            com.example.lab4.util.FileUtils.deletePhotoFile(photo.filePath)
        }
    }
    
    fun selectPhoto(photo: Photo?) {
        _selectedPhoto.value = photo
    }
    
    fun getPhotoById(id: Long) {
        viewModelScope.launch {
            _selectedPhoto.value = repository.getPhotoById(id)
        }
    }
}

