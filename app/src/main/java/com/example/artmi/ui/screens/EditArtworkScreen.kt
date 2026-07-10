package com.example.artmi.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.artmi.model.MediaItem
import com.example.artmi.model.UserRole
import com.example.artmi.viewmodel.AuthViewModel
import com.example.artmi.viewmodel.MediaState
import com.example.artmi.viewmodel.MediaViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditArtworkScreen(
    navController: NavController,
    artworkId: String,
    authViewModel: AuthViewModel = viewModel(),
    mediaViewModel: MediaViewModel = viewModel()
) {
    val profile by authViewModel.currentProfile.collectAsState()
    val publicMedia by mediaViewModel.publicMedia.collectAsState()
    val myMedia by mediaViewModel.myMedia.collectAsState()
    val allMedia by mediaViewModel.allMedia.collectAsState()
    
    val item = (allMedia + myMedia + publicMedia)
        .distinctBy { it.id }
        .find { it.id == artworkId } ?: MediaItem()

    var title by remember { mutableStateOf(item.title) }
    var description by remember { mutableStateOf(item.description) }
    var price by remember { mutableStateOf(item.price.toString()) }
    var category by remember { mutableStateOf(item.category) }
    var isPublic by remember { mutableStateOf(item.isPublic == "Public") }

    val categories = listOf("Painted artwork", "Metal artwork", "Recycled artwork")
    val mediaState by mediaViewModel.mediaState.collectAsState()
    val isLoading = mediaState is MediaState.Loading
    val isBuyer = profile?.userRole() == UserRole.BUYER
    val roleColor = if (isBuyer) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.primary

    LaunchedEffect(mediaState) {
        if (mediaState is MediaState.Success) {
            mediaViewModel.clearState()
            navController.popBackStack()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Edit Artwork") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, "Back")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("Title") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            )

            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                label = { Text("Description") },
                minLines = 3,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            )

            OutlinedTextField(
                value = price,
                onValueChange = { price = it },
                label = { Text("Price (KES)") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            )

            Text("Category", style = MaterialTheme.typography.labelSmall, color = roleColor)
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    categories.take(2).forEach { cat ->
                        FilterChip(
                            selected = category == cat,
                            onClick = { category = cat },
                            label = { Text(cat) }
                        )
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    categories.drop(2).forEach { cat ->
                        FilterChip(
                            selected = category == cat,
                            onClick = { category = cat },
                            label = { Text(cat) }
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(if (isPublic) "Public" else "Private", modifier = Modifier.weight(1f))
                Switch(checked = isPublic, onCheckedChange = { isPublic = it })
            }

            Spacer(modifier = Modifier.weight(1f))

            Button(
                onClick = {
                    val updatedItem = item.copy(
                        title = title,
                        description = description,
                        category = category,
                        isPublic = if (isPublic) "Public" else "Private",
                        price = price.toDoubleOrNull() ?: 0.0
                    )
                    mediaViewModel.updateMedia(updatedItem)
                },
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = roleColor),
                enabled = title.isNotBlank() && description.isNotBlank() && !isLoading
            ) {
                if (isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        color = Color.White,
                        strokeWidth = 2.dp
                    )
                } else {
                    Text("Update Artwork")
                }
            }
        }
    }
}
