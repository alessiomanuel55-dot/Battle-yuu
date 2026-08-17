package com.example.game

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun StumbleStoreView(
    gemsCount: Int,
    onBuyGems: (Int) -> Unit,
    onClose: () -> Unit
) {
    val coroutineScope = rememberCoroutineScope()
    var showProcessingDialog by remember { mutableStateOf(false) }

    if (showProcessingDialog) {
        AlertDialog(
            onDismissRequest = {},
            containerColor = Color(0xFF1E1E2E),
            title = {
                Text(
                    text = "Google Play",
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    CircularProgressIndicator(color = Color(0xFF00E676))
                    Spacer(modifier = Modifier.width(16.dp))
                    Text(
                        text = "Procesando compra...",
                        color = Color.White
                    )
                }
            },
            confirmButton = {}
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0D0D1A))
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFF1A1A2E))
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.ShoppingCart,
                        contentDescription = "Tienda",
                        tint = Color.White,
                        modifier = Modifier.size(32.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = "TIENDA IN-APP",
                        color = Color.White,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Black
                    )
                }

                // Close Button
                IconButton(onClick = onClose) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Cerrar",
                        tint = Color.White
                    )
                }
            }

            // Current Gems
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 16.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = Color(0xFF2A2A40),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.5.dp, Color(0xFF00E676))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Diamond,
                            contentDescription = "Gemas",
                            tint = Color(0xFF00E676),
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "$gemsCount GEMAS",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp
                        )
                    }
                }
            }

            // Store Items
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                contentPadding = PaddingValues(16.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.weight(1f)
            ) {
                item {
                    StoreItemCard(
                        amount = 250,
                        price = "US$ 1.99",
                        bonusText = "Starter",
                        onBuy = {
                            coroutineScope.launch {
                                showProcessingDialog = true
                                delay(1500)
                                showProcessingDialog = false
                                onBuyGems(250)
                            }
                        }
                    )
                }
                item {
                    StoreItemCard(
                        amount = 800,
                        price = "US$ 4.99",
                        bonusText = "+50 Gratis!",
                        isPopular = true,
                        onBuy = {
                            coroutineScope.launch {
                                showProcessingDialog = true
                                delay(1500)
                                showProcessingDialog = false
                                onBuyGems(800)
                            }
                        }
                    )
                }
                item {
                    StoreItemCard(
                        amount = 1500,
                        price = "US$ 8.99",
                        bonusText = "+250 Gratis!",
                        onBuy = {
                            coroutineScope.launch {
                                showProcessingDialog = true
                                delay(1500)
                                showProcessingDialog = false
                                onBuyGems(1500)
                            }
                        }
                    )
                }
                item {
                    StoreItemCard(
                        amount = 5000,
                        price = "US$ 19.99",
                        bonusText = "MEJOR VALOR",
                        isPremium = true,
                        onBuy = {
                            coroutineScope.launch {
                                showProcessingDialog = true
                                delay(1500)
                                showProcessingDialog = false
                                onBuyGems(5000)
                            }
                        }
                    )
                }
            }
            
            Text(
                text = "Compras simuladas de demostración (No se realizarán cobros reales)",
                color = Color.Gray,
                fontSize = 11.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp)
            )
        }
    }
}

@Composable
fun StoreItemCard(
    amount: Int,
    price: String,
    bonusText: String,
    isPopular: Boolean = false,
    isPremium: Boolean = false,
    onBuy: () -> Unit
) {
    val bgColor = if (isPremium) Color(0xFF38006B) else Color(0xFF1E1E2E)
    val borderColor = if (isPopular) Color(0xFFFFD700) else if (isPremium) Color(0xFFD500F9) else Color(0xFF2A2A40)
    
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = bgColor),
        border = BorderStroke(if (isPopular || isPremium) 2.dp else 1.dp, borderColor),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onBuy)
    ) {
        Box {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    imageVector = Icons.Default.Diamond,
                    contentDescription = "Gemas",
                    tint = Color(0xFF00E676),
                    modifier = Modifier.size(if (isPremium) 64.dp else 48.dp)
                )
                
                Spacer(modifier = Modifier.height(8.dp))
                
                Text(
                    text = "$amount",
                    color = Color.White,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Black
                )
                
                Text(
                    text = "GEMAS",
                    color = Color.White.copy(alpha = 0.7f),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
                
                Spacer(modifier = Modifier.height(12.dp))
                
                Text(
                    text = bonusText,
                    color = if (isPopular) Color(0xFFFFD700) else Color(0xFF00E676),
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Black
                )
                
                Spacer(modifier = Modifier.height(12.dp))
                
                Button(
                    onClick = onBuy,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isPopular) Color(0xFFFFD700) else Color(0xFF00E676)
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = price,
                        color = Color.Black,
                        fontWeight = FontWeight.Black
                    )
                }
            }
            
            if (isPopular) {
                Surface(
                    color = Color(0xFFFF1744),
                    shape = RoundedCornerShape(bottomStart = 8.dp, topEnd = 16.dp),
                    modifier = Modifier.align(Alignment.TopEnd)
                ) {
                    Text(
                        text = "POPULAR",
                        color = Color.White,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Black,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }
        }
    }
}
