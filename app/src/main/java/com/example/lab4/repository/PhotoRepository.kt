package com.example.lab4.repository

import com.example.lab4.data.Photo
import com.example.lab4.data.PhotoDao
import kotlinx.coroutines.flow.Flow

class PhotoRepository(private val photoDao: PhotoDao) {
    val allPhotos: Flow<List<Photo>> = photoDao.getAllPhotos()
    
    fun searchPhotos(query: String): Flow<List<Photo>> = photoDao.searchPhotos(query)
    
    suspend fun getPhotoById(id: Long): Photo? = photoDao.getPhotoById(id)
    
    suspend fun insertPhoto(photo: Photo): Long = photoDao.insertPhoto(photo)
    
    suspend fun updatePhoto(photo: Photo) = photoDao.updatePhoto(photo)
    
    suspend fun deletePhoto(photo: Photo) = photoDao.deletePhoto(photo)
}

