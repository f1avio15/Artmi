package com.example.artmi.ui.components

import androidx.compose.foundation.layout.height
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp

@Composable
fun AppBottomBar(
    currentRoute: String,
    onDashboardClick: () -> Unit,
    onUploadClick: () -> Unit,
    onProfileClick: () -> Unit,
    accentColor: Color = MaterialTheme.colorScheme.primary
) {
    NavigationBar(
        containerColor = MaterialTheme.colorScheme.surface,
        tonalElevation = 8.dp
    ) {
        val itemColors = NavigationBarItemDefaults.colors(
            selectedIconColor = accentColor,
            selectedTextColor = accentColor,
            unselectedIconColor = Color.Gray,
            unselectedTextColor = Color.Gray,
            indicatorColor = accentColor.copy(alpha = 0.1f)
        )

        NavigationBarItem(
            colors = itemColors,
            selected = currentRoute == "dashboard",
            onClick = onDashboardClick,
            icon = {
                Icon(
                    Icons.Default.Explore,
                    "Discover"
                )
            },
            label = {
                Text(text = "Discover")
            }
        )
        NavigationBarItem(
            colors = itemColors,
            selected = currentRoute == "upload_artwork",
            onClick = onUploadClick,
            icon = {
                Icon(
                    Icons.Default.CloudUpload,
                    "Upload"
                )
            },
            label = {
                Text(text = "Upload")
            }
        )
        NavigationBarItem(
            colors = itemColors,
            selected = currentRoute == "profile",
            onClick = onProfileClick,
            icon = {
                Icon(
                    Icons.Default.Person,
                    "Profile"
                )
            },
            label = {
                Text(text = "Profile")
            }
        )
    }
}
