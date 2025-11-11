package com.example.lab4

import android.app.Application
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.lab4.navigation.NavGraph
import com.example.lab4.ui.theme.Lab4Theme
import com.example.lab4.viewmodel.PhotoViewModel
import com.example.lab4.viewmodel.PhotoViewModelFactory

class PhotoStorageApplication : Application()

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Lab4Theme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    val viewModel: PhotoViewModel = viewModel(
                        factory = PhotoViewModelFactory(application)
                    )
                    NavGraph(viewModel = viewModel)
                }
            }
        }
    }
}