package com.example.artmi.ui.screens

import androidx.compose.foundation.background

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Brush
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.ChatBubbleOutline
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Mail
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import coil.compose.AsyncImage
import com.example.artmi.ui.theme.ArtmiTheme
import com.example.artmi.model.MediaItem
import com.example.artmi.model.UserRole
import com.example.artmi.navigation.Screen
import com.example.artmi.ui.components.AppBottomBar
import com.example.artmi.ui.components.AppDrawer
import com.example.artmi.viewmodel.AuthViewModel
import com.example.artmi.viewmodel.MediaViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(navController: NavController,
                    authViewModel: AuthViewModel = viewModel(),
                    mediaViewModel: MediaViewModel = viewModel()

){
    val authState by authViewModel.authState.collectAsState()
    val profile by authViewModel.currentProfile.collectAsState()
    val isBuyer = profile?.userRole() == UserRole.BUYER
    //call the methods for the fire store fetch
    LaunchedEffect(profile) {
        if(profile != null) {
            mediaViewModel.loadPublicMedia()
            mediaViewModel.loadMyMedia()
            if (isBuyer) mediaViewModel.loadAllMedia()
        }
    }

    // fire store firebase references
    val publicMedia by mediaViewModel.publicMedia.collectAsState()
    val myMedia  by mediaViewModel.myMedia.collectAsState()
    val allMedia by mediaViewModel.allMedia.collectAsState()
    val mediaState by mediaViewModel.mediaState.collectAsState()
    
    // Theme color based on role
    val roleColor = if (isBuyer) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.primary
    val lightBackgroundColor = if (isBuyer) Color(0xFFF5F8FF) else Color(0xFFFFF5F8)
    
    // filtering for assets
    var selectedTab by remember { mutableStateOf(0) }
    var search by remember { mutableStateOf("") }
    
    // initial state of our drawer
    val drawerScope = rememberDrawerState(
        initialValue = DrawerValue.Closed)
    // to make updates to our drawer scope
    val scope = rememberCoroutineScope()
    // available media tabs based off role
    val tabs = if (isBuyer)
        listOf("All Media","Public","My Uploads")
     else
        listOf("Public","My Files")
    // tagging tab view by list position == start is 0
    val initialList = when {
        isBuyer && selectedTab == 0 -> allMedia
        isBuyer && selectedTab == 1 -> publicMedia
        isBuyer && selectedTab == 2 -> myMedia
        !isBuyer && selectedTab == 0 -> publicMedia
        else -> myMedia
    }
    
    val displayList = initialList.filter {
        it.title.contains(search, ignoreCase = true) ||
        it.category.contains(search, ignoreCase = true) ||
        it.ownerName.contains(search, ignoreCase = true)
    }
    
    ModalNavigationDrawer(
        drawerState = drawerScope,
        drawerContent = {
            AppDrawer(
                profile = profile,
                "dashboard",
                onDashboardClick = {scope.launch { drawerScope.close() }},
                onUploadClick = {scope.launch { drawerScope.close() }
                    navController.navigate(Screen.UploadArtwork.route)},
                onProfileClick = {
                    scope.launch { drawerScope.close() }
                    navController.navigate(Screen.Profile.route)
                },
                onMessagesClick = {
                    scope.launch { drawerScope.close() }
                    navController.navigate(Screen.ChatList.route)
                },
                onLogoutClick ={
                    scope.launch { drawerScope.close() }
                    authViewModel.logout()
                    navController.navigate(Screen.Login.route) {
                        popUpTo(0) {inclusive  = true}
                    }
                }
            )
        }
    ){
        // scaffold : allows definition of diff. parts of the UI
        Scaffold(
            // top bar place click for menu to open
            topBar = {
                TopAppBar(
                    title = {Text("ArtMi")},
                    navigationIcon = { IconButton(
                        onClick = {scope.launch { drawerScope.open() }}
                    ){ Icon(Icons.Default.Menu,
                        "Menu") } },
                    actions = {
                        IconButton(onClick = { navController.navigate(Screen.ChatList.route) }) {
                            Icon(Icons.Default.Mail, "Messages")
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    )
                )
            },
            bottomBar = {
                // bottom nav goes here
                AppBottomBar(
                    "dashboard",
                    onDashboardClick = {},
                    onUploadClick = {navController.navigate(
                        Screen.UploadArtwork.route
                    )},
                    onProfileClick = {navController.navigate(
                        Screen.Profile.route
                    )},
                    accentColor = roleColor
                )
            },
            floatingActionButton = {
                FloatingActionButton(
                    onClick = { navController.navigate(Screen.UploadArtwork.route) },
                    containerColor = roleColor,
                    contentColor = Color.White
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Upload Artwork")
                }
            },
            containerColor = lightBackgroundColor
        ){ padding ->
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item {
                    Text(
                        text = "Welcome to ArtMi 👋",
                        style = MaterialTheme.typography.headlineMedium,
                        color = roleColor,
                        fontWeight = FontWeight.Bold
                    )
                }

                item {
                    // Role badge
                    Row(
                        modifier = Modifier.fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(MaterialTheme.colorScheme.surface)
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Default.Brush,
                            null,
                            tint = roleColor,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            "Hi ${profile?.fullname ?: ""}. " +
                                    if (isBuyer) "Buyer" else "Artist",
                            style = MaterialTheme.typography.labelSmall,
                            color = roleColor
                        )
                    }
                }

                item {
                    OutlinedTextField(
                        value = search,
                        onValueChange = { search = it },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Search artwork...") },
                        leadingIcon = {
                            Icon(Icons.Default.Search, contentDescription = null, tint = roleColor)
                        },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = roleColor,
                            focusedLabelColor = roleColor,
                            cursorColor = roleColor
                        ),
                        shape = RoundedCornerShape(15.dp)
                    )
                }

                item {
                    TabRow(
                        selectedTabIndex = selectedTab,
                        containerColor = Color.Transparent,
                        contentColor = roleColor,
                        indicator = { tabPositions ->
                            TabRowDefaults.SecondaryIndicator(
                                Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                                color = roleColor
                            )
                        },
                        divider = {}
                    ) {
                        tabs.forEachIndexed { index, string ->
                            Tab(
                                selected = selectedTab == index,
                                onClick = { selectedTab = index },
                                text = { Text(string) },
                                selectedContentColor = roleColor,
                                unselectedContentColor = Color.Gray
                            )
                        }
                    }
                }

                if (displayList.isEmpty()) {
                    item {
                        Box(
                            modifier = Modifier.fillMaxWidth().height(200.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                "No media items to display",
                                color = roleColor
                            )
                        }
                    }
                } else {
                    items(displayList) { item ->
                        MediaListCard(
                            item = item,
                            accentColor = roleColor,
                            onClick = {
                                navController.navigate(
                                    Screen.ArtworkDetail.passArtworkId(
                                        item.id
                                    )
                                )
                            }
                        )
                    }
                }
                
                item {
                    Spacer(modifier = Modifier.height(80.dp))
                }
            }
        }
    }
}
// creating a new composable for our media item card
// our card has to display the media, desc, isPublic,...
// to use this composable pass the media Item and a click
// functionality
@Composable
fun MediaListCard(item: MediaItem, accentColor: Color = MaterialTheme.colorScheme.primary, onClick: () -> Unit){
    Card(
        modifier=Modifier.fillMaxWidth().clickable{onClick()}  ,
        shape= RoundedCornerShape(18.dp),
        colors= CardDefaults.cardColors(
            containerColor=MaterialTheme.colorScheme.surface
        ), elevation = CardDefaults.cardElevation(6.dp)
    ) {
        Column(
            modifier=Modifier.padding(16.dp)
        ) {
            //thumbnail or placeholder depending on category
            if(item.category in listOf("Painted artwork", "Metal artwork", "Recycled artwork", "Image")){
                AsyncImage(
                    model = item.imageUrl,
                    contentDescription = item.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxWidth().height(200.dp)
                        .clip(RoundedCornerShape(12.dp))
                )
            }
            else {
                Box(contentAlignment = Alignment.Center,
                    modifier=Modifier.fillMaxWidth().height(150.dp)
                        .background(accentColor.copy(0.1f), RoundedCornerShape(12.dp))
                ){
                    Icon(
                        Icons.Default.Category,
                        contentDescription = item.category,
                        tint = accentColor,
                        modifier = Modifier.size(48.dp)
                    )
                }
            }


            Spacer(Modifier.height(12.dp))
            
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier=Modifier.weight(1f)){
                    Text(
                        item.title,
                        style= MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color= accentColor,
                        maxLines = 1,
                        overflow= TextOverflow.Ellipsis
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        item.category,
                        style= MaterialTheme.typography.bodyMedium,
                        color= Color.Gray
                    )
                    if (item.price > 0) {
                        Text(
                            "KES ${item.price}",
                            style = MaterialTheme.typography.titleMedium,
                            color = accentColor,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                
                Surface(
                    color=if(item.isPublic == "Public") accentColor
                    else MaterialTheme.colorScheme.error,
                    shape= RoundedCornerShape(20.dp)
                ) {
                    Text(
                        if(item.isPublic == "Public") "Public" else "Private",
                        style= MaterialTheme.typography.labelSmall,
                        modifier=Modifier.padding(horizontal = 10.dp,
                            vertical = 4.dp),
                        color=MaterialTheme.colorScheme.onPrimary
                    )
                }
            }

            Spacer(Modifier.height(12.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .background(accentColor, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = (item.ownerName.firstOrNull() ?: 'A').uppercaseChar().toString(),
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }

                Spacer(Modifier.width(10.dp))

                Column {
                    Text(
                        text = item.ownerName,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Artist",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.Gray
                    )
                }
            }
            
            Spacer(Modifier.height(16.dp))
            
            // Interaction Row (Like, Comment, Share)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = { /* TODO: Like */ }) {
                        Icon(Icons.Default.FavoriteBorder, "Like", tint = Color.Gray)
                    }
                    Text("24", style = MaterialTheme.typography.labelMedium, color = Color.Gray)
                    
                    Spacer(Modifier.width(16.dp))
                    
                    IconButton(onClick = { /* TODO: Comment */ }) {
                        Icon(Icons.Default.ChatBubbleOutline, "Comment", tint = Color.Gray)
                    }
                    Text("12", style = MaterialTheme.typography.labelMedium, color = Color.Gray)
                }
                
                IconButton(onClick = { /* TODO: Share */ }) {
                    Icon(Icons.Default.Share, "Share", tint = Color.Gray)
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun DashboardScreenPreview(){
    ArtmiTheme{
        DashboardScreen(rememberNavController())
    }
}