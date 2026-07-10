package com.example.artmi.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.artmi.navigation.Screen
import com.example.artmi.viewmodel.AuthViewModel
import com.example.artmi.viewmodel.MediaViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MyArtworksScreen(
    navController: NavController,
    authViewModel: AuthViewModel = viewModel(),
    mediaViewModel: MediaViewModel = viewModel()
) {
    val myMedia by mediaViewModel.myMedia.collectAsState()
    val profile by authViewModel.currentProfile.collectAsState()
    val roleColor = if (profile?.role?.lowercase() == "buyer") 
        MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.primary

    LaunchedEffect(Unit) {
        mediaViewModel.loadMyMedia()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("My Artworks") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, "Back")
                    }
                }
            )
        }
    ) { padding ->
        if (myMedia.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentAlignment = Alignment.Center
            ) {
                Text("You haven't uploaded any artworks yet.")
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                items(myMedia) { item ->
                    MediaListCard(
                        item = item,
                        accentColor = roleColor,
                        onClick = {
                            navController.navigate(Screen.ArtworkDetail.passArtworkId(item.id))
                        }
                    )
                }
            }
        }
    }
}
