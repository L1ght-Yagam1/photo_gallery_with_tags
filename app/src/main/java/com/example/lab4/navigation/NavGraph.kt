package com.example.lab4.navigation

import androidx.compose.runtime.*
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.lab4.ui.camera.CameraScreen
import com.example.lab4.ui.photodetail.PhotoDetailScreen
import com.example.lab4.ui.photolist.PhotoListScreen
import kotlinx.coroutines.launch

sealed class Screen(val route: String) {
    object PhotoList : Screen("photo_list")
    object Camera : Screen("camera")
    object PhotoDetail : Screen("photo_detail/{photoId}") {
        fun createRoute(photoId: Long) = "photo_detail/$photoId"
    }
}

@Composable
fun NavGraph(
    navController: NavHostController = rememberNavController(),
    viewModel: com.example.lab4.viewmodel.PhotoViewModel
) {
    val photos by viewModel.photos.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val selectedPhoto by viewModel.selectedPhoto.collectAsState()
    val scope = rememberCoroutineScope()
    
    NavHost(
        navController = navController,
        startDestination = Screen.PhotoList.route
    ) {
        composable(Screen.PhotoList.route) {
            PhotoListScreen(
                photos = photos,
                searchQuery = searchQuery,
                onSearchQueryChange = { viewModel.setSearchQuery(it) },
                onPhotoClick = { photo ->
                    viewModel.selectPhoto(photo)
                    navController.navigate(Screen.PhotoDetail.createRoute(photo.id))
                },
                onAddPhotoClick = {
                    navController.navigate(Screen.Camera.route)
                }
            )
        }
        
        composable(Screen.Camera.route) {
            CameraScreen(
                onNavigateBack = { navController.popBackStack() },
                onPhotoTaken = { uri ->
                    scope.launch {
                        val photoId = viewModel.savePhotoFromUri(uri)
                        if (photoId > 0) {
                            // Небольшая задержка для обновления списка
                            kotlinx.coroutines.delay(200)
                            navController.navigate(Screen.PhotoDetail.createRoute(photoId)) {
                                popUpTo(Screen.Camera.route) { inclusive = true }
                            }
                        } else {
                            navController.popBackStack()
                        }
                    }
                }
            )
        }
        
        composable(Screen.PhotoDetail.route) { backStackEntry ->
            val photoId = backStackEntry.arguments?.getString("photoId")?.toLongOrNull()
            
            LaunchedEffect(photoId) {
                if (photoId != null && photos.none { it.id == photoId }) {
                    viewModel.getPhotoById(photoId)
                }
            }
            
            val photo = remember(photoId, photos, selectedPhoto) {
                if (photoId != null) {
                    photos.find { it.id == photoId } ?: selectedPhoto
                } else {
                    selectedPhoto
                }
            }
            
            PhotoDetailScreen(
                photo = photo,
                onNavigateBack = { navController.popBackStack() },
                onUpdatePhoto = { viewModel.updatePhoto(it) },
                onDeletePhoto = { viewModel.deletePhoto(it) }
            )
        }
    }
}

