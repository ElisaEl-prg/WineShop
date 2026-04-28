package com.example.wineshop

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CartScreen(
    cartVm: CartViewModel,
    onBack: () -> Unit,
    onCheckout: () -> Unit = {}
) {
    val items by cartVm.items.collectAsState()
    val total = cartVm.total()

    Scaffold(
        containerColor = Color.Transparent,
        topBar = {
            TopAppBar(
                title = { Text("Shopping Cart", color = Color.White, fontWeight = FontWeight.SemiBold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                },
                actions = {
                    if (items.isNotEmpty()) {
                        TextButton(onClick = { cartVm.clear() }) { Text("Clear", color = Color.White) }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent)
            )
        },
        bottomBar = { CartTotalBar(total = total, onCheckout = onCheckout) }
    ) { padding ->
        WineBackground {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(horizontal = 16.dp)
            ) {
                Spacer(Modifier.height(10.dp))

                if (items.isEmpty()) {
                    Text("Cart is empty.", color = Color.White.copy(alpha = 0.9f))
                } else {
                    items.forEach { item ->
                        CartItemCard(
                            item = item,
                            onMinus = { cartVm.decrease(item.wine.id) },
                            onPlus = { cartVm.increase(item.wine.id) },
                            onRemove = { cartVm.remove(item.wine.id) }
                        )
                        Spacer(Modifier.height(12.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun CartItemCard(
    item: CartItem,
    onMinus: () -> Unit,
    onPlus: () -> Unit,
    onRemove: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = CardWhite,
        shadowElevation = 10.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = Color.White,
                modifier = Modifier.size(72.dp)
            ) {
                Image(
                    painter = painterResource(id = item.wine.imageRes),
                    contentDescription = item.wine.name,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.padding(8.dp)
                )
            }

            Spacer(Modifier.width(12.dp))

            Column(Modifier.weight(1f)) {
                Text(item.wine.name, fontWeight = FontWeight.SemiBold, color = WineDark)
                Text(
                    item.wine.subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = WineDark.copy(alpha = 0.7f)
                )

                Spacer(Modifier.height(10.dp))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    OutlinedButton(
                        onClick = onMinus,
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp)
                    ) { Text("−", color = WineDark, fontWeight = FontWeight.Bold) }

                    Spacer(Modifier.width(10.dp))

                    Text(item.qty.toString(), fontWeight = FontWeight.SemiBold, color = WineDark)

                    Spacer(Modifier.width(10.dp))

                    OutlinedButton(
                        onClick = onPlus,
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp)
                    ) { Text("+", color = WineDark, fontWeight = FontWeight.Bold) }
                }
            }

            Column(horizontalAlignment = Alignment.End) {
                IconButton(onClick = onRemove) {
                    Icon(Icons.Default.Delete, contentDescription = "Remove", tint = WineDark)
                }
                Text(
                    text = String.format("%.2f$", item.wine.price * item.qty),
                    fontWeight = FontWeight.SemiBold,
                    color = WineDark
                )
            }
        }
    }
}

@Composable
private fun CartTotalBar(total: Double, onCheckout: () -> Unit = {}) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
    ) {
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = WineDark,
            shadowElevation = 12.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(onClick = onCheckout) {
                    Text("Next", color = Color.White)
                }
                Spacer(Modifier.weight(1f))
                Text(
                    text = "Total  ${String.format("%.2f$", total)}",
                    color = Color.White,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}