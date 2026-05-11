package com.kinya.marketpricetracker.ui.theme.screens.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.style.TextAlign
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.kinya.marketpricetracker.Data.User
import com.kinya.marketpricetracker.Navigation.Screen
import com.kinya.marketpricetracker.models.PriceListing
import com.kinya.marketpricetracker.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(navController: NavController) {
    val db = FirebaseFirestore.getInstance()
    val auth = FirebaseAuth.getInstance()
    val uid = auth.currentUser?.uid ?: ""

    val primaryGreen = PrimaryGreen
    val secondaryGreen = SecondaryGreen
    val lightGreen = LightGreenBg

    var fullName by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var city by remember { mutableStateOf("") }
    var myListings by remember { mutableStateOf(listOf<PriceListing>()) }
    var isLoading by remember { mutableStateOf(true) }
    var errorMsg by remember { mutableStateOf("") }
    var retryTrigger by remember { mutableIntStateOf(0) }
    var showDeleteDialog by remember { mutableStateOf(false) }
    var listingToDelete by remember { mutableStateOf<PriceListing?>(null) }

    // Load user profile
    LaunchedEffect(uid, retryTrigger) {
        if (uid.isEmpty()) {
            isLoading = false
            errorMsg = "User not logged in"
            return@LaunchedEffect
        }
        
        isLoading = true
        errorMsg = ""

        db.collection("users").document(uid).get()
            .addOnSuccessListener { doc ->
                if (doc.exists()) {
                    fullName = doc.getString("fullName") ?: "Unknown User"
                    phone = doc.getString("phone") ?: "No Phone"
                    email = doc.getString("email") ?: auth.currentUser?.email ?: ""
                    city = doc.getString("city") ?: "Not Set"
                } else {
                    errorMsg = "User profile not found. Please complete registration."
                    // Fallback for UI if doc doesn't exist
                    email = auth.currentUser?.email ?: ""
                    isLoading = false
                }
            }
            .addOnFailureListener {
                errorMsg = "Profile Error: ${it.message ?: "Please check your connection"}"
                isLoading = false
            }

        // Load user's own listings
        db.collection("listings")
            .whereEqualTo("userId", uid)
            .get() // Using get() for initial load with error handling
            .addOnSuccessListener { snapshot ->
                isLoading = false
                myListings = snapshot.documents.mapNotNull {
                    it.toObject(PriceListing::class.java)?.copy(id = it.id)
                }.sortedByDescending { it.timestamp }
            }
            .addOnFailureListener { error ->
                isLoading = false
                if (errorMsg.isEmpty()) {
                    errorMsg = "Connection Error: ${error.message ?: "Failed to load listings"}"
                }
            }
    }

    // Delete confirmation dialog
    if (showDeleteDialog && listingToDelete != null) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("Delete Listing") },
            text = { Text("Are you sure you want to delete ${listingToDelete!!.productName}?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        db.collection("listings").document(listingToDelete!!.id).delete()
                        showDeleteDialog = false
                        listingToDelete = null
                    }
                ) {
                    Text("Delete", color = Color.Red, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("My Profile", fontWeight = FontWeight.ExtraBold) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = primaryGreen,
                    titleContentColor = Color.White
                )
            )
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(primaryGreen, secondaryGreen, lightGreen)
                    )
                )
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                contentPadding = PaddingValues(top = 20.dp, bottom = 40.dp)
            ) {
                // Profile Card
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(28.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        elevation = CardDefaults.cardElevation(8.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            // Avatar circle with initials
                            Surface(
                                modifier = Modifier.size(100.dp),
                                shape = CircleShape,
                                color = primaryGreen,
                                shadowElevation = 4.dp
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = if (fullName.isNotEmpty())
                                            fullName.split(" ")
                                                .take(2)
                                                .joinToString("") { it.first().uppercase() }
                                        else "?",
                                        fontSize = 36.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(16.dp))

                            Text(
                                text = fullName.ifEmpty { "Loading..." },
                                fontSize = 24.sp,
                                fontWeight = FontWeight.Bold,
                                color = primaryGreen
                            )
                            Surface(
                                color = lightGreen,
                                shape = RoundedCornerShape(20.dp),
                                modifier = Modifier.padding(top = 4.dp)
                            ) {
                                Text(
                                    text = "🌾 Verified Farmer",
                                    fontSize = 12.sp,
                                    color = primaryGreen,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                                )
                            }

                            Spacer(modifier = Modifier.height(24.dp))
                            HorizontalDivider(color = Color.LightGray.copy(alpha = 0.5f))
                            Spacer(modifier = Modifier.height(24.dp))

                            // Info Section
                            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                if (errorMsg.isNotEmpty()) {
                                    Column(
                                        modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Text(
                                            text = errorMsg,
                                            color = Color.Red,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            textAlign = TextAlign.Center
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        TextButton(onClick = { retryTrigger++ }) {
                                            Text("Retry Connection", color = primaryGreen, fontWeight = FontWeight.Bold)
                                        }
                                        if (errorMsg.contains("found")) {
                                            Button(
                                                onClick = { navController.navigate(Screen.Register.route) },
                                                colors = ButtonDefaults.buttonColors(containerColor = primaryGreen),
                                                modifier = Modifier.padding(top = 8.dp)
                                            ) {
                                                Text("Create Profile Now")
                                            }
                                        }
                                    }
                                }
                                ProfileInfoRow(icon = Icons.Default.Email, label = "Email", value = email)
                                ProfileInfoRow(icon = Icons.Default.Phone, label = "Phone", value = phone)
                                ProfileInfoRow(icon = Icons.Default.LocationOn, label = "City", value = city)
                                ProfileInfoRow(icon = Icons.Default.Inventory, label = "Listings", value = "${myListings.size} Items Posted")
                            }

                            Spacer(modifier = Modifier.height(32.dp))

                            // Logout button
                            Button(
                                onClick = {
                                    auth.signOut()
                                    navController.navigate(Screen.Login.route) {
                                        popUpTo(Screen.Home.route) { inclusive = true }
                                    }
                                },
                                modifier = Modifier.fillMaxWidth().height(50.dp),
                                shape = RoundedCornerShape(16.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD32F2F)),
                                elevation = ButtonDefaults.buttonElevation(defaultElevation = 2.dp)
                            ) {
                                Icon(Icons.Default.Logout, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Sign Out", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                // My Listings header
                item {
                    Text(
                        text = "My Price Listings",
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 20.sp,
                        color = Color.White,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                }

                // Loading or Listings
                if (isLoading) {
                    item {
                        Box(modifier = Modifier.fillMaxWidth().padding(40.dp), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator(color = Color.White)
                        }
                    }
                } else if (myListings.isEmpty()) {
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.9f))
                        ) {
                            Column(
                                modifier = Modifier.fillMaxWidth().padding(40.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text("📭", fontSize = 50.sp)
                                Spacer(modifier = Modifier.height(12.dp))
                                Text("No listings yet", fontWeight = FontWeight.Bold, color = primaryGreen)
                                Text("Share your first price to help others!", fontSize = 13.sp, color = Color.Gray)
                            }
                        }
                    }
                } else {
                    items(myListings) { item ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            elevation = CardDefaults.cardElevation(4.dp),
                            onClick = { navController.navigate(Screen.ProductDetails.createRoute(item.id)) }
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                if (item.imageUrl.isNotEmpty()) {
                                    AsyncImage(
                                        model = item.imageUrl,
                                        contentDescription = item.productName,
                                        modifier = Modifier
                                            .size(60.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                            .padding(end = 12.dp),
                                        contentScale = ContentScale.Crop
                                    )
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(item.productName, fontWeight = FontWeight.Bold, fontSize = 18.sp, color = PrimaryGreen)
                                    Text("${item.category} • ${item.market}", fontSize = 13.sp, color = Color.Gray)
                                    Text(item.city, fontSize = 12.sp, color = SecondaryGreen, fontWeight = FontWeight.Medium)
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text("KSh ${"%.2f".format(item.price)}", fontWeight = FontWeight.ExtraBold, fontSize = 19.sp, color = PrimaryGreen)
                                    Text("per ${item.unit}", fontSize = 12.sp, color = Color.Gray)
                                    Spacer(modifier = Modifier.height(8.dp))
                                    IconButton(
                                        onClick = { listingToDelete = item; showDeleteDialog = true },
                                        modifier = Modifier.size(32.dp).background(Color(0xFFFFEBEE), CircleShape)
                                    ) {
                                        Icon(Icons.Default.Delete, contentDescription = "Delete", tint = Color.Red, modifier = Modifier.size(18.dp))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ProfileInfoRow(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, modifier = Modifier.size(20.dp), tint = PrimaryGreen)
        Spacer(modifier = Modifier.width(12.dp))
        Column {
            Text(label, fontSize = 11.sp, color = Color.Gray, fontWeight = FontWeight.Medium)
            Text(value.ifEmpty { "Not Set" }, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = PrimaryDarkGreen)
        }
    }
}
