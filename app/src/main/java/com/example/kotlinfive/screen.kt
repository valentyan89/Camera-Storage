package com.example.kotlinfive

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Card
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import kotlinx.coroutines.launch
import java.io.File

@Composable
fun PhotoScreen(viewModel: mediaViewModel = mediaViewModel()){
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    val cameraManager = rememberCameraLauncher(
        onResult = { success ->
            if (success) viewModel.loadPhotos(context)
        },
        onPermissionDenied = {
            scope.launch { snackbarHostState.showSnackbar("Нужно разрешение на камеру") }
        }
    )


    LaunchedEffect(Unit) { viewModel.loadPhotos(context)}

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { cameraManager.launch(viewModel.createFile(context)) }
            ) { Icon(Icons.Default.Add, "take a pic") }
        },
    ){ padding ->
        if (viewModel.photos.isEmpty()){
            EmptyStorageScreen()
        }
        else{
            LazyGrid(
                photos = viewModel.photos,
                padding = padding,
                onExport = { file ->
                    viewModel.importImageToGallery(context, file) {
                        scope.launch { snackbarHostState.showSnackbar("Экспортировано") }
                    }
                }
            )
        }
    }
}

@Composable
fun EmptyStorageScreen(){
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "У вас пока нет фото",
            fontSize = 28.sp,
            color = MaterialTheme.colorScheme.primary
        )

        Text(
            text = "Сделайте первое!",
            fontSize = 28.sp,
            color = MaterialTheme.colorScheme.primary
        )
    }
}


@Composable
fun LazyGrid(
    photos: List<File>,
    padding: PaddingValues,
    onExport: (File) -> Unit
){
    LazyVerticalGrid(
        columns = GridCells.Fixed(3),
        modifier = Modifier.padding(padding)
    ) {
        items(photos) { file ->
            Card(
                modifier = Modifier
                    .aspectRatio(1f)
                    .clickable { onExport(file) }
                    .padding(10.dp),
                shape = MaterialTheme.shapes.medium
            ) {
                AsyncImage(
                    model = file,
                    contentDescription = "img",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
            }
        }
    }
}