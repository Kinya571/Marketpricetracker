package com.kinya.marketpricetracker.ui.theme.screens.PostPrice

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

import com.kinya.marketpricetracker.ui.theme.PrimaryGreen
import com.kinya.marketpricetracker.ui.theme.SecondaryGreen
import com.kinya.marketpricetracker.ui.theme.LightGreenBg

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PostPriceScreen(navController: NavController) {
    val db = FirebaseFirestore.getInstance()
    val auth = FirebaseAuth.getInstance()
    val uid = auth.currentUser?.uid ?: ""

    val primaryGreen = PrimaryGreen
    val secondaryGreen = SecondaryGreen
    val lightGreen = LightGreenBg

    var productName by remember { mutableStateOf("") }
    var price by remember { mutableStateOf("") }
    var unit by remember { mutableStateOf("kg") }
    var category by remember { mutableStateOf("") }
    var market by remember { mutableStateOf("") }
    var city by remember { mutableStateOf("") }
    var farmerName by remember { mutableStateOf("") }
    var farmerPhone by remember { mutableStateOf("") }

    var isLoading by remember { mutableStateOf(false) }
    var errorMsg by remember { mutableStateOf("") }

    var unitExpanded by remember { mutableStateOf(false) }
    var cityExpanded by remember { mutableStateOf(false) }
    var categoryExpanded by remember { mutableStateOf(false) }

    val units = listOf("kg", "g", "ton", "litre", "piece", "dozen", "bag", "crate")
    val cities = listOf("Nairobi", "Mombasa", "Kisumu", "Nakuru", "Eldoret", "Thika", "Other")
    val categories = listOf("Vegetables", "Fruits", "Grains", "Dairy", "Poultry", "Livestock", "Other")

    // Pre-load farmer name
    LaunchedEffect(uid) {
        if (uid.isNotEmpty()) {
            db.collection("users").document(uid).get()
                .addOnSuccessListener { snapshot ->
                    farmerName = snapshot.getString("fullName") ?: ""
                    farmerPhone = snapshot.getString("phone") ?: ""
                }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Post a Price", fontWeight = FontWeight.ExtraBold) },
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
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(8.dp)
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(24.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Text("Listing Details", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = primaryGreen)

                        if (errorMsg.isNotEmpty()) {
                            Text(errorMsg, color = Color.Red, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                        }

                        OutlinedTextField(
                            value = productName, onValueChange = { productName = it },
                            label = { Text("Product Name *") },
                            placeholder = { Text("e.g. Tomatoes, Maize, Milk") },
                            leadingIcon = { Icon(Icons.Default.ShoppingCart, contentDescription = null, tint = primaryGreen) },
                            modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp), singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = primaryGreen, focusedLabelColor = primaryGreen)
                        )

                        OutlinedTextField(
                            value = price, onValueChange = { price = it.filter { c -> c.isDigit() || c == '.' } },
                            label = { Text("Price (KSh) *") }, placeholder = { Text("e.g. 150") },
                            leadingIcon = { Icon(Icons.Default.AttachMoney, contentDescription = null, tint = primaryGreen) },
                            modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp), singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = primaryGreen, focusedLabelColor = primaryGreen)
                        )

                        ExposedDropdownMenuBox(expanded = unitExpanded, onExpandedChange = { unitExpanded = !unitExpanded }) {
                            OutlinedTextField(value = unit, onValueChange = {}, readOnly = true, label = { Text("Unit *") },
                                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = unitExpanded) },
                                modifier = Modifier.menuAnchor().fillMaxWidth(), shape = RoundedCornerShape(12.dp),
                                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = primaryGreen, focusedLabelColor = primaryGreen))
                            ExposedDropdownMenu(expanded = unitExpanded, onDismissRequest = { unitExpanded = false }) {
                                units.forEach { u -> DropdownMenuItem(text = { Text(u) }, onClick = { unit = u; unitExpanded = false }) }
                            }
                        }

                        ExposedDropdownMenuBox(expanded = categoryExpanded, onExpandedChange = { categoryExpanded = !categoryExpanded }) {
                            OutlinedTextField(value = category, onValueChange = {}, readOnly = true, label = { Text("Category *") },
                                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = categoryExpanded) },
                                modifier = Modifier.menuAnchor().fillMaxWidth(), shape = RoundedCornerShape(12.dp),
                                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = primaryGreen, focusedLabelColor = primaryGreen))
                            ExposedDropdownMenu(expanded = categoryExpanded, onDismissRequest = { categoryExpanded = false }) {
                                categories.forEach { cat -> DropdownMenuItem(text = { Text(cat) }, onClick = { category = cat; categoryExpanded = false }) }
                            }
                        }

                        OutlinedTextField(
                            value = market, onValueChange = { market = it },
                            label = { Text("Market Name *") }, placeholder = { Text("e.g. Wakulima Market") },
                            leadingIcon = { Icon(Icons.Default.Store, contentDescription = null, tint = primaryGreen) },
                            modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp), singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = primaryGreen, focusedLabelColor = primaryGreen)
                        )

                        ExposedDropdownMenuBox(expanded = cityExpanded, onExpandedChange = { cityExpanded = !cityExpanded }) {
                            OutlinedTextField(value = city, onValueChange = {}, readOnly = true, label = { Text("City *") },
                                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = cityExpanded) },
                                modifier = Modifier.menuAnchor().fillMaxWidth(), shape = RoundedCornerShape(12.dp),
                                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = primaryGreen, focusedLabelColor = primaryGreen))
                            ExposedDropdownMenu(expanded = cityExpanded, onDismissRequest = { cityExpanded = false }) {
                                cities.forEach { c -> DropdownMenuItem(text = { Text(c) }, onClick = { city = c; cityExpanded = false }) }
                            }
                        }


                        Button(
                            onClick = {
                                if (productName.isBlank() || price.isBlank() || category.isBlank() || market.isBlank() || city.isBlank()) {
                                    errorMsg = "Please fill in all required fields."
                                    return@Button
                                }
                                if (uid.isEmpty()) {
                                    errorMsg = "You must be logged in."
                                    return@Button
                                }

                                isLoading = true
                                errorMsg = ""

                                val listing = hashMapOf(
                                    "productName" to productName.trim(),
                                    "price" to (price.toDoubleOrNull() ?: 0.0),
                                    "unit" to unit,
                                    "category" to category,
                                    "market" to market.trim(),
                                    "city" to city,
                                    "imageUrl" to "",
                                    "farmerName" to farmerName,
                                    "farmerPhone" to farmerPhone,
                                    "userId" to uid,
                                    "timestamp" to System.currentTimeMillis()
                                )

                                db.collection("listings").add(listing)
                                    .addOnSuccessListener {
                                        isLoading = false
                                        navController.popBackStack()
                                    }
                                    .addOnFailureListener { e ->
                                        isLoading = false
                                        errorMsg = "Firestore Error: ${e.localizedMessage}"
                                    }
                            },
                            modifier = Modifier.fillMaxWidth().height(54.dp),
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = primaryGreen),
                            enabled = !isLoading
                        ) {
                            if (isLoading) {
                                CircularProgressIndicator(color = Color.White, modifier = Modifier.size(22.dp), strokeWidth = 2.dp)
                            } else {
                                Icon(Icons.Default.CloudUpload, contentDescription = null, modifier = Modifier.size(20.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Post Price", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                            }
                        }
                    }
                }
            }
        }
    }
}
