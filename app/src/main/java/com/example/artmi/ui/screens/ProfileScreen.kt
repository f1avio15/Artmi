package com.example.artmi.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.example.artmi.model.UserRole
import com.example.artmi.navigation.Screen
import com.example.artmi.ui.components.AppBottomBar
import com.example.artmi.ui.theme.ArtmiTheme
import com.example.artmi.viewmodel.AuthViewModel
import com.example.artmi.viewmodel.MediaState
import com.example.artmi.viewmodel.MediaViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    navController: NavController,
    authViewModel: AuthViewModel = viewModel(),
    mediaViewModel: MediaViewModel = viewModel()
) {
    val profile by authViewModel.currentProfile.collectAsState()
    val mediaState by mediaViewModel.mediaState.collectAsState()
    val isBuyer = profile?.userRole() == UserRole.BUYER
    val roleColor = if (isBuyer) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.primary
    
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    LaunchedEffect(mediaState) {
        if (mediaState is MediaState.Success) {
            scope.launch {
                snackbarHostState.showSnackbar((mediaState as MediaState.Success).message)
            }
            mediaViewModel.clearState()
        } else if (mediaState is MediaState.Error) {
            scope.launch {
                snackbarHostState.showSnackbar((mediaState as MediaState.Error).message)
            }
            mediaViewModel.clearState()
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = { Text("Profile") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        },
        bottomBar = {
            AppBottomBar(
                currentRoute = "profile",
                onDashboardClick = { navController.navigate(Screen.Dashboard.route) },
                onUploadClick = { navController.navigate(Screen.UploadArtwork.route) },
                onProfileClick = {},
                accentColor = roleColor
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Profile Header
            Box(
                modifier = Modifier
                    .size(100.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = profile?.fullname?.firstOrNull()?.toString()?.uppercase() ?: "A",
                    style = MaterialTheme.typography.displayMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = profile?.fullname ?: "User Name",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = profile?.email ?: "user@example.com",
                style = MaterialTheme.typography.bodyLarge,
                color = Color.Gray
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Role Badge
            Surface(
                color = if (isBuyer) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.primary,
                shape = RoundedCornerShape(16.dp)
            ) {
                Text(
                    text = if (isBuyer) "Buyer" else "Artist",
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                    color = Color.White,
                    style = MaterialTheme.typography.labelMedium
                )
            }

            Spacer(modifier = Modifier.height(32.dp))

            // Action List
            ProfileMenuItem(
                icon = Icons.Default.Edit,
                title = "Edit Profile",
                accentColor = roleColor,
                onClick = { navController.navigate(Screen.EditProfile.route) }
            )
            
            ProfileMenuItem(
                icon = Icons.Default.GridView,
                title = if (isBuyer) "Purchased Art" else "My Artworks",
                accentColor = roleColor,
                onClick = { 
                    if (isBuyer) navController.navigate(Screen.PurchasedArt.route)
                    else navController.navigate(Screen.MyArtworks.route)
                }
            )

            ProfileMenuItem(
                icon = Icons.Default.Settings,
                title = "Settings",
                accentColor = roleColor,
                onClick = { navController.navigate(Screen.Settings.route) }
            )

            if (!isBuyer) {
                ProfileMenuItem(
                    icon = Icons.Default.AddPhotoAlternate,
                    title = "Add Sample Artworks",
                    accentColor = roleColor,
                    onClick = {
                        profile?.let {
                            mediaViewModel.seedArtworks(it.uid, it.fullname)
                        }
                    }
                )
            }

            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

            ProfileMenuItem(
                icon = Icons.AutoMirrored.Filled.Logout,
                title = "Logout",
                titleColor = MaterialTheme.colorScheme.error,
                onClick = {
                    authViewModel.logout()
                    navController.navigate(Screen.Login.route) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }
    }
}

@Composable
fun ProfileMenuItem(
    icon: ImageVector,
    title: String,
    titleColor: Color = MaterialTheme.colorScheme.onSurface,
    accentColor: Color = MaterialTheme.colorScheme.primary,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        color = Color.Transparent
    ) {
        Row(
            modifier = Modifier
                .padding(vertical = 12.dp, horizontal = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (titleColor == MaterialTheme.colorScheme.error) titleColor else accentColor,
                modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.width(16.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge,
                color = titleColor,
                modifier = Modifier.weight(1f)
            )
            Icon(
                imageVector = Icons.Default.ChevronRight,
                contentDescription = null,
                tint = Color.Gray,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun ProfileScreenPreview() {
    ArtmiTheme {
        ProfileScreen(rememberNavController())
    }
}
