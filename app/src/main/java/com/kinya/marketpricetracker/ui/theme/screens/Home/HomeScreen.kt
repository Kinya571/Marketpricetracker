package com.kinya.marketpricetracker.ui.theme.screens.Home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.CompareArrows
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.kinya.marketpricetracker.Navigation.Screen
import com.kinya.marketpricetracker.models.PriceListing
import com.kinya.marketpricetracker.ui.theme.PrimaryGreen
import com.kinya.marketpricetracker.ui.theme.LightGreenBg
import com.kinya.marketpricetracker.ui.theme.SecondaryGreen

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(navController: NavController) {
    val green = PrimaryGreen
    val db = FirebaseFirestore.getInstance()
    val auth = FirebaseAuth.getInstance()
    val currentUser = auth.currentUser
    val currentUserId = currentUser?.uid ?: ""

    var userName by remember { mutableStateOf("Farmer") }
    var listings by remember { mutableStateOf(listOf<PriceListing>()) }
    var searchQuery by remember { mutableStateOf("") }
    var selectedCity by remember { mutableStateOf("All Cities") }
    var selectedCategory by remember { mutableStateOf("All") }
    var cityExpanded by remember { mutableStateOf(false) }
    var isLoading by remember { mutableStateOf(true) }

    val cities = listOf("All Cities", "Nairobi", "Mombasa", "Kisumu", "Nakuru", "Eldoret", "Thika")
    val categories = listOf("All", "Vegetables", "Fruits", "Grains", "Dairy", "Poultry", "Livestock")

    LaunchedEffect(currentUserId) {
        if (currentUserId.isNotEmpty()) {
            db.collection("users").document(currentUserId).get()
                .addOnSuccessListener { snapshot ->
                    userName = snapshot.getString("fullName")?.split(" ")?.firstOrNull() ?: "Farmer"
                }
        }
        
        db.collection("listings")
            .orderBy("timestamp", com.google.firebase.firestore.Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, _ ->
                isLoading = false
                if (snapshot != null) {
                    listings = snapshot.documents.mapNotNull {
                        it.toObject(PriceListing::class.java)?.copy(id = it.id)
                    }
                }
            }
    }

    val filtered = listings.filter { item ->
        val matchCity = selectedCity == "All Cities" || item.city == selectedCity
        val matchCategory = selectedCategory == "All" || item.category == selectedCategory
        val matchSearch = searchQuery.isBlank() ||
                item.productName.contains(searchQuery, ignoreCase = true)
        matchCity && matchCategory && matchSearch
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text("Market Tracker", fontWeight = FontWeight.ExtraBold, fontSize = 22.sp)
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = green,
                    titleContentColor = Color.White
                ),
                actions = {
                    // Icons moved to bottom navigation bar for better visibility
                }
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { navController.navigate(Screen.PostPrice.route) },
                containerColor = green,
                contentColor = Color.White,
                shape = RoundedCornerShape(16.dp),
                icon = { Icon(Icons.Default.Add, contentDescription = null) },
                text = { Text("Post Price") }
            )
        },
        bottomBar = {
            NavigationBar(
                containerColor = Color.White,
                tonalElevation = 8.dp
            ) {
                NavigationBarItem(
                    selected = true,
                    onClick = { /* Already Home */ },
                    icon = { Icon(Icons.Default.Home, contentDescription = "Home") },
                    label = { Text("Home") },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = green,
                        selectedTextColor = green,
                        unselectedIconColor = Color.Gray,
                        unselectedTextColor = Color.Gray,
                        indicatorColor = LightGreenBg
                    )
                )
                NavigationBarItem(
                    selected = false,
                    onClick = { navController.navigate(Screen.Compare.route) },
                    icon = { Icon(Icons.AutoMirrored.Filled.CompareArrows, contentDescription = "Compare") },
                    label = { Text("Compare") },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = green,
                        selectedTextColor = green,
                        unselectedIconColor = Color.Gray,
                        unselectedTextColor = Color.Gray
                    )
                )
                NavigationBarItem(
                    selected = false,
                    onClick = { navController.navigate(Screen.ChatList.route) },
                    icon = { Icon(Icons.Default.Chat, contentDescription = "Chat") },
                    label = { Text("Chat") },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = green,
                        selectedTextColor = green,
                        unselectedIconColor = Color.Gray,
                        unselectedTextColor = Color.Gray
                    )
                )
                NavigationBarItem(
                    selected = false,
                    onClick = { navController.navigate(Screen.Profile.route) },
                    icon = { Icon(Icons.Default.AccountCircle, contentDescription = "Profile") },
                    label = { Text("Profile") },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = green,
                        selectedTextColor = green,
                        unselectedIconColor = Color.Gray,
                        unselectedTextColor = Color.Gray
                    )
                )
            }
        },
        containerColor = LightGreenBg
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(bottom = 80.dp)
        ) {
            // Header Section
            item {
                HeaderSection(userName, listings.size)
            }

            // Search and Filters
            item {
                Column(modifier = Modifier.padding(16.dp)) {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = { Text("Search for crops (e.g. Maize)...") },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = green) },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = green,
                            unfocusedContainerColor = Color.White,
                            focusedContainerColor = Color.White
                        )
                    )
                    
                    Spacer(modifier = Modifier.height(12.dp))
                    
                    // Category Chips
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        contentPadding = PaddingValues(horizontal = 4.dp)
                    ) {
                        items(categories) { cat ->
                            FilterChip(
                                selected = selectedCategory == cat,
                                onClick = { selectedCategory = cat },
                                label = { Text(cat) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = green,
                                    selectedLabelColor = Color.White
                                ),
                                shape = RoundedCornerShape(12.dp)
                            )
                        }
                    }
                }
            }

            // City Filter
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Market Trends", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    TextButton(onClick = { cityExpanded = true }) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.FilterList, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(selectedCity, color = green)
                        }
                    }
                    DropdownMenu(expanded = cityExpanded, onDismissRequest = { cityExpanded = false }) {
                        cities.forEach { c ->
                            DropdownMenuItem(
                                text = { Text(c) },
                                onClick = { selectedCity = c; cityExpanded = false }
                            )
                        }
                    }
                }
            }

            if (isLoading) {
                item {
                    Box(modifier = Modifier.fillMaxWidth().height(200.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = green)
                    }
                }
            } else if (filtered.isEmpty()) {
                item {
                    Box(modifier = Modifier.fillMaxWidth().height(300.dp), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("🔍", fontSize = 48.sp)
                            Spacer(modifier = Modifier.height(8.dp))
                            Text("No listings found matching your search.", color = Color.Gray)
                        }
                    }
                }
            } else {
                items(filtered) { item ->
                    PriceCard(item, navController, currentUserId)
                }
            }
        }
    }
}

@Composable
fun HeaderSection(userName: String, totalListings: Int) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(PrimaryGreen, SecondaryGreen)
                ),
                shape = RoundedCornerShape(bottomStart = 32.dp, bottomEnd = 32.dp)
            )
            .padding(24.dp)
            .padding(bottom = 16.dp)
    ) {
        Column {
            Text("Jambo, $userName! 👋", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
            Text(
                "Check the latest market prices across Kenya today.",
                color = Color.White.copy(alpha = 0.8f),
                fontSize = 14.sp
            )
            
            Spacer(modifier = Modifier.height(20.dp))
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                SummaryCard("Live Prices", totalListings.toString(), Icons.Default.TrendingUp, Modifier.weight(1f))
                SummaryCard("Active Cities", "7+", Icons.Default.Map, Modifier.weight(1f))
            }
        }
    }
}

@Composable
fun SummaryCard(label: String, value: String, icon: ImageVector, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.2f))
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Column {
                Text(value, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Text(label, color = Color.White.copy(alpha = 0.7f), fontSize = 11.sp)
            }
        }
    }
}

@Composable
fun PriceCard(item: PriceListing, navController: NavController, currentUserId: String) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(2.dp),
        onClick = { navController.navigate(Screen.ProductDetails.createRoute(item.id)) }
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Icon Representing Category
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .background(LightGreenBg, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                val icon = when(item.category) {
                    "Vegetables" -> "🥦"
                    "Fruits" -> "🍎"
                    "Grains" -> "🌽"
                    "Dairy" -> "🥛"
                    "Poultry" -> "🐔"
                    "Livestock" -> "🐄"
                    else -> "📦"
                }
                Text(icon, fontSize = 28.sp)
            }
            
            Spacer(modifier = Modifier.width(16.dp))
            
            Column(modifier = Modifier.weight(1f)) {
                Text(item.productName, fontWeight = FontWeight.Bold, fontSize = 18.sp, color = Color.DarkGray)
                Text("📍 ${item.market}, ${item.city}", fontSize = 13.sp, color = Color.Gray)
                
                Spacer(modifier = Modifier.height(4.dp))
                
                Surface(
                    color = PrimaryGreen.copy(alpha = 0.1f),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        item.category,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                        fontSize = 11.sp,
                        color = PrimaryGreen,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
            
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    "KSh ${"%.0f".format(item.price)}",
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 20.sp,
                    color = PrimaryGreen
                )
                Text("per ${item.unit}", color = Color.Gray, fontSize = 12.sp)
                
                Spacer(modifier = Modifier.height(8.dp))
                
                if (item.userId != currentUserId) {
                    IconButton(
                        onClick = { navController.navigate(Screen.Chat.createRoute(item.userId, item.farmerName)) },
                        modifier = Modifier.size(32.dp).background(PrimaryGreen, CircleShape)
                    ) {
                        Icon(Icons.Default.Chat, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                    }
                }
            }
        }
    }
}
