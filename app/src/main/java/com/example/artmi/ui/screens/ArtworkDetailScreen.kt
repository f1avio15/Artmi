package com.example.artmi.ui.screens


import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.example.artmi.model.MediaItem
import com.example.artmi.navigation.Screen
import com.example.artmi.ui.components.MediaPlayer
import com.example.artmi.ui.components.openInBrowser
import com.example.artmi.viewmodel.AuthViewModel
import com.example.artmi.viewmodel.MediaState
import com.example.artmi.viewmodel.MediaViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ArtworkDetailScreen(navController: NavController,
                      mediaId: String,
                      authViewModel: AuthViewModel = viewModel(),
                      mediaViewModel: MediaViewModel = viewModel()
) {
    val profile by authViewModel.currentProfile.collectAsState()
    // fire store firebase references
    val publicMedia by mediaViewModel.publicMedia.collectAsState()
    val myMedia  by mediaViewModel.myMedia.collectAsState()
    val allMedia by mediaViewModel.allMedia.collectAsState()
    val mediaState by mediaViewModel.mediaState.collectAsState()
    val isLoading = mediaState is MediaState.Loading
    //reference for a delete dialog
    var showDeleteDialog by remember { mutableStateOf(
        false) }
    // resolve the category of current item
    val item = (allMedia + myMedia + publicMedia)
        .distinctBy { it.id  }
        .find { it.id == mediaId } ?: MediaItem()

    val isOwner = profile?.uid == item.ownerId
    //navigate back to listing on successful delete
    LaunchedEffect(mediaState) {
        if (mediaState is MediaState.Success) {
            mediaViewModel.clearState()
            navController.popBackStack()
        }
    }
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Art Detail") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack,
                            "back")
                    } },
                actions = {
                    if (isOwner){
                        IconButton(onClick = {
                            navController.navigate(Screen.EditArtwork.passArtworkId(
                                mediaId
                            ))
                        }) {
                            Icon(Icons.Default.Edit,
                                "Edit")
                        }
                        IconButton(
                            onClick = {
                                showDeleteDialog = true
                            }
                        ) {
                            Icon(Icons.Default.Delete,
                                "Delete")}


                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )


            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) {padding ->
        Box(modifier = Modifier.fillMaxSize().padding(padding)){
            Column(modifier = Modifier.fillMaxSize()
                .verticalScroll(rememberScrollState())){
//category specific presentations
                val isImageArtwork = item.category in listOf("Image", "Metal artwork", "Recycled artwork", "Painted artwork")
                
                if (isImageArtwork) {
                    AsyncImage(
                        model = item.imageUrl,
                        contentDescription = item.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize().height(280.dp)
                    )
                } else {
                    Box(
                        modifier = Modifier.fillMaxWidth().height(200.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Default.Category,
                            item.category,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(64.dp)
                        )
                    }
                }
                Column(Modifier.padding(20.dp)) {

                    Text(item.title)
                    Spacer(Modifier.height(16.dp))
                    Text(item.category)
                    Spacer(Modifier.height(16.dp))
                    Text(item.ownerName)
                    Spacer(Modifier.height(16.dp))
                    Text(item.description)
                    Spacer(Modifier.height(16.dp))
                    Text(if (item.isPublic == "Public") "PUBLIC MEDIA" else "PRIVATE MEDIA")

                }
            }
            //Loading indicator for delete process
            if(isLoading){
                Box(modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center){
                    CircularProgressIndicator()
                }
            }

        }

    }
    //alert dialog for delete
    if(showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = {Text("Delete Media")},
            text = {Text("Delete \"${item.title}\"? This is not reversible.")},
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteDialog = false
                        mediaViewModel.deleteMedia(item)
                    }
                ) { Text("Delete",
                    color = MaterialTheme.colorScheme.error)}
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

}