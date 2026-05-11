package com.kinya.marketpricetracker.ui.theme.screens.Compare

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.google.firebase.firestore.FirebaseFirestore
import com.kinya.marketpricetracker.Navigation.Screen
import com.kinya.marketpricetracker.models.PriceListing
import com.kinya.marketpricetracker.ui.theme.PrimaryGreen

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ComparePricesScreen(navController: NavController) {
    val green = PrimaryGreen
    val db = FirebaseFirestore.getInstance()

    var searchProduct by remember { mutableStateOf("") }
    var allListings by remember { mutableStateOf(listOf<PriceListing>()) }
    var results by remember { mutableStateOf(listOf<PriceListing>()) }
    var isLoading by remember { mutableStateOf(false) }
    var searched by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        db.collection("listings").addSnapshotListener { snapshot, _ ->
            if (snapshot != null) {
                allListings = snapshot.documents.mapNotNull {
                    it.toObject(PriceListing::class.java)?.copy(id = it.id)
                }
            }
        }
    }

    fun search() {
        if (searchProduct.isBlank()) return
        isLoading = true
        results = allListings.filter {
            it.productName.contains(searchProduct, ignoreCase = true)
        }.sortedBy { it.price }
        isLoading = false
        searched = true
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Compare Prices", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color(0xFF1565C0),
                    titleContentColor = Color.White
                )
            )
        },
        containerColor = Color(0xFFE3F2FD)
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
        ) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Compare prices across Kenya", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color(0xFF1565C0))
                    Text("Enter a product to see prices from all cities", fontSize = 13.sp, color = Color.Gray)
                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedTextField(
                        value = searchProduct,
                        onValueChange = { searchProduct = it },
                        label = { Text("Product e.g. Tomatoes") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp)
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Button(
                        onClick = { search() },
                        modifier = Modifier.fillMaxWidth().height(48.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1565C0))
                    ) {
                        Text("Compare Now ⚖", fontWeight = FontWeight.Bold)
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (isLoading) {
                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = Color(0xFF1565C0))
                }
            } else if (searched && results.isEmpty()) {
                Text("No results found for \"$searchProduct\"", color = Color.Gray, fontSize = 14.sp)
            } else if (results.isNotEmpty()) {
                Text(
                    "${results.size} results for \"$searchProduct\" — sorted cheapest first",
                    fontSize = 13.sp, color = Color.Gray
                )
                Spacer(modifier = Modifier.height(10.dp))

                val cheapest = results.first()

                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(results) { item ->
                        val isBest = item.id == cheapest.id
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = if (isBest) Color(0xFFE8F5E9) else Color.White
                            ),
                            border = if (isBest) CardDefaults.outlinedCardBorder() else null,
                            elevation = CardDefaults.cardElevation(2.dp),
                            onClick = { navController.navigate(Screen.ProductDetails.createRoute(item.id)) }
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                if (item.imageUrl.isNotEmpty()) {
                                    AsyncImage(
                                        model = item.imageUrl,
                                        contentDescription = item.productName,
                                        modifier = Modifier
                                            .size(50.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                            .padding(end = 10.dp),
                                        contentScale = ContentScale.Crop
                                    )
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(item.city, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                        if (isBest) {
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Surface(
                                                color = PrimaryGreen,
                                                shape = RoundedCornerShape(20.dp)
                                            ) {
                                                Text(
                                                    "BEST PRICE",
                                                    color = Color.White,
                                                    fontSize = 10.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                                                )
                                            }
                                        }
                                    }
                                    Text("${item.market} · ${item.farmerName}", fontSize = 12.sp, color = Color.Gray)
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text(
                                        "KSh ${"%.2f".format(item.price)}",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 18.sp,
                                        color = if (isBest) green else Color(0xFF1565C0)
                                    )
                                    Text("per ${item.unit}", fontSize = 12.sp, color = Color.Gray)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}