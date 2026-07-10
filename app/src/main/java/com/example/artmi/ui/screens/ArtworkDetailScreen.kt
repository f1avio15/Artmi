package com.example.artmi.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.example.artmi.model.MediaItem
import com.example.artmi.navigation.Screen
import com.example.artmi.viewmodel.AuthViewModel
import com.example.artmi.viewmodel.MediaState
import com.example.artmi.viewmodel.MediaViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ArtworkDetailScreen(
    navController: NavController,
    mediaId: String,
    authViewModel: AuthViewModel = viewModel(),
    mediaViewModel: MediaViewModel = viewModel()
) {
    val profile by authViewModel.currentProfile.collectAsState()
    val publicMedia by mediaViewModel.publicMedia.collectAsState()
    val myMedia by mediaViewModel.myMedia.collectAsState()
    val allMedia by mediaViewModel.allMedia.collectAsState()
    val mediaState by mediaViewModel.mediaState.collectAsState()
    val isLoading = mediaState is MediaState.Loading

    var showDeleteDialog by remember { mutableStateOf(false) }

    val item = (allMedia + myMedia + publicMedia)
        .distinctBy { it.id }
        .find { it.id == mediaId } ?: MediaItem()

    val isOwner = profile?.uid == item.ownerId

    LaunchedEffect(profile) {
        if (profile != null) {
            mediaViewModel.loadPublicMedia()
            mediaViewModel.loadMyMedia()
            val isBuyer = profile?.role?.lowercase() == "buyer"
            if (isBuyer) mediaViewModel.loadAllMedia()
        }
    }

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
                        Icon(Icons.Default.ArrowBack, "Back")
                    }
                },
                actions = {
                    if (isOwner) {
                        IconButton(onClick = {
                            navController.navigate(Screen.EditArtwork.passArtworkId(mediaId))
                        }) {
                            Icon(Icons.Default.Edit, "Edit")
                        }
                        IconButton(onClick = { showDeleteDialog = true }) {
                            Icon(Icons.Default.Delete, "Delete")
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        Box(modifier = Modifier.fillMaxSize().padding(padding)) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
            ) {
                val isImageArtwork = item.category in listOf("Image", "Metal artwork", "Recycled artwork", "Painted artwork")

                if (isImageArtwork) {
                    AsyncImage(
                        model = item.imageUrl,
                        contentDescription = item.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxWidth().height(280.dp)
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
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                item.title,
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                item.category,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }

                        Row {
                            IconButton(onClick = { /* TODO */ }) {
                                Icon(Icons.Default.FavoriteBorder, "Like")
                            }
                            IconButton(onClick = { /* TODO */ }) {
                                Icon(Icons.Default.Share, "Share")
                            }
                        }
                    }

                    Spacer(Modifier.height(16.dp))

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
                        ),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .background(MaterialTheme.colorScheme.primary, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    item.ownerName.take(1).uppercase(),
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            Spacer(Modifier.width(12.dp))

                            Column(Modifier.weight(1f)) {
                                Text(item.ownerName, fontWeight = FontWeight.Bold)
                                Text("Artist", style = MaterialTheme.typography.labelSmall)
                            }

                            if (!isOwner) {
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Button(
                                        onClick = { /* TODO: Follow */ },
                                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                                        modifier = Modifier.height(32.dp)
                                    ) {
                                        Icon(Icons.Default.PersonAdd, null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("Follow", style = MaterialTheme.typography.labelSmall)
                                    }

                                    OutlinedButton(
                                        onClick = {
                                            val id = item.ownerId.ifEmpty { "unknown" }
                                            val name = item.ownerName.ifEmpty { "Artist" }
                                            navController.navigate(Screen.ChatDetail.passChatInfo(id, name))
                                        },
                                        enabled = item.ownerId.isNotEmpty(),
                                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                                        modifier = Modifier.height(32.dp)
                                    ) {
                                        Icon(Icons.Default.ChatBubbleOutline, null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("Message", style = MaterialTheme.typography.labelSmall)
                                    }
                                }
                            }
                        }
                    }

                    Spacer(Modifier.height(16.dp))
                    Text(item.description, style = MaterialTheme.typography.bodyLarge)
                    Spacer(Modifier.height(16.dp))

                    if (item.price > 0) {
                        Text(
                            "Price: KES ${item.price}",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.height(16.dp))
                    }

                    if (!isOwner && profile?.role?.lowercase() == "buyer") {
                        Button(
                            onClick = {
                                navController.navigate(
                                    Screen.MpesaPayment.passPaymentDetails(
                                        item.id,
                                        item.price.toString()
                                    )
                                )
                            },
                            modifier = Modifier.fillMaxWidth().height(52.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFF4CAF50)
                            )
                        ) {
                            Text("Buy Now with M-Pesa", color = Color.White)
                        }
                        Spacer(Modifier.height(24.dp))
                    }

                    Text(
                        if (item.isPublic == "Public") "PUBLIC MEDIA" else "PRIVATE MEDIA",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.Gray
                    )

                    Spacer(Modifier.height(24.dp))

                    Text("Comments", fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(8.dp))
                    
                    Text("No comments yet.", style = MaterialTheme.typography.bodyMedium, color = Color.Gray)

                    Spacer(Modifier.height(16.dp))

                    OutlinedTextField(
                        value = "",
                        onValueChange = {},
                        placeholder = { Text("Write a comment...") },
                        modifier = Modifier.fillMaxWidth(),
                        trailingIcon = {
                            IconButton(onClick = { /* TODO */ }) {
                                Icon(Icons.Default.ChatBubbleOutline, null)
                            }
                        },
                        shape = RoundedCornerShape(24.dp)
                    )
                }
            }

            if (isLoading) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            }
        }
    }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("Delete Media") },
            text = { Text("Delete \"${item.title}\"? This is not reversible.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteDialog = false
                        mediaViewModel.deleteMedia(item)
                    }
                ) {
                    Text("Delete", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}
