package com.example.artmi.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.example.artmi.model.UserProfile
import com.example.artmi.model.UserRole

@Composable
fun AppDrawer(
    profile: UserProfile?,
    currentRoute: String?,
    onDashboardClick: () -> Unit,
    onUploadClick: () -> Unit,
    onProfileClick: () -> Unit,
    onMessagesClick: () -> Unit = {},
    onLogoutClick: () -> Unit,
){
    //role references
    val isBuyer = profile?.userRole() == UserRole.BUYER
    val roleColor = if (isBuyer) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.primary
    
    //container for drawer
    ModalDrawerSheet(
        drawerContainerColor = MaterialTheme.colorScheme.surface,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(roleColor)
                .padding(20.dp)
        ){
            Box(
                modifier = Modifier
                    .size(100.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary),
                contentAlignment = Alignment.Center
            ){
                Text(
                    profile?.fullname?.firstOrNull()?.uppercase() ?: "User",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onPrimary
                )
            }
            Spacer(Modifier.height(12.dp))
            Text(
                profile?.fullname ?: "ArtMi",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onPrimary
            )
            Text(
                if (isBuyer) "Buyer" else "Artist",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.8f)
            )
        }
        Spacer(Modifier.height(8.dp))
        NavigationDrawerItem(
            label = {Text("Discover")},
            icon = {Icon(Icons.Default.Explore,null)},
            selected = currentRoute == "dashboard",
            onClick = onDashboardClick,
            modifier = Modifier.padding(horizontal = 12.dp)
        )
        NavigationDrawerItem(
            label = {Text("Upload Media")},
            icon = {Icon(Icons.Default.CloudUpload,null)},
            selected = currentRoute == "upload_media",
            onClick = onUploadClick,
            modifier = Modifier.padding(horizontal = 12.dp)
        )
        NavigationDrawerItem(
            label = {Text("Messages")},
            icon = {Icon(Icons.Default.Mail,null)},
            selected = currentRoute == "chat_list",
            onClick = onMessagesClick,
            modifier = Modifier.padding(horizontal = 12.dp)
        )
        NavigationDrawerItem(
            label = {Text("Profile")},
            icon = {Icon(Icons.Default.Person,null)},
            selected = currentRoute == "profile",
            onClick = onProfileClick,
            modifier = Modifier.padding(horizontal = 12.dp)
        )
        Spacer(Modifier.weight(1f))
        Divider(
            modifier = Modifier.padding(horizontal = 12.dp),
            color = MaterialTheme.colorScheme.onSurface.copy(0.1f)
        )
        NavigationDrawerItem(
            label = {Text("Logout")},
            icon = {Icon(Icons.Default.Logout,null)},
            selected = false,
            onClick = onLogoutClick,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
            colors = NavigationDrawerItemDefaults.colors(
                unselectedTextColor = MaterialTheme.colorScheme.error,
                unselectedIconColor = MaterialTheme.colorScheme.error,
            )
        )
    }
}