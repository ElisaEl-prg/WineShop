package com.example.wineshop

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailsScreen(
    wine: Wine,
    isFavorite: Boolean = false,
    onFavoriteToggle: () -> Unit = {},
    onBack: () -> Unit,
    onAddToCart: () -> Unit,
    onGoToCart: () -> Unit
) {
    Scaffold(
        containerColor = Color.Transparent,
        topBar = {
            TopAppBar(
                title = {},
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                },
                actions = {
                    IconButton(onClick = onFavoriteToggle) {
                        Icon(
                            imageVector = if (isFavorite) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                            contentDescription = if (isFavorite) "Remove from Favorites" else "Add to Favorites",
                            tint = if (isFavorite) Color(0xFFFF6B9D) else Color.White
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent)
            )
        }
    ) { padding ->
        WineBackground {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
            ) {
                // Top bottles area (3-bottle look by reusing same image)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(320.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(id = wine.imageRes),
                        contentDescription = null,
                        modifier = Modifier
                            .height(190.dp)
                            .align(Alignment.CenterStart)
                            .offset(x = 22.dp),
                        contentScale = ContentScale.Fit
                    )
                    Image(
                        painter = painterResource(id = wine.imageRes),
                        contentDescription = null,
                        modifier = Modifier
                            .height(190.dp)
                            .align(Alignment.CenterEnd)
                            .offset(x = (-22).dp),
                        contentScale = ContentScale.Fit
                    )
                    Image(
                        painter = painterResource(id = wine.imageRes),
                        contentDescription = wine.name,
                        modifier = Modifier.height(250.dp),
                        contentScale = ContentScale.Fit
                    )
                }

                // Bottom white info sheet
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    shape = RoundedCornerShape(topStart = 38.dp, topEnd = 38.dp),
                    color = CardWhite
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 22.dp, vertical = 18.dp)
                    ) {
                        Text(
                            text = wine.name,
                            color = WineDark,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.SemiBold
                        )

                        Spacer(Modifier.height(10.dp))

                        Text(
                            text = "Information:",
                            color = WineDark,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold
                        )

                        Spacer(Modifier.height(8.dp))

                        Text(
                            text = wine.description,
                            color = WineDark.copy(alpha = 0.85f),
                            style = MaterialTheme.typography.bodyMedium
                        )

                        Spacer(Modifier.weight(1f))

                        Button(
                            onClick = {
                                onAddToCart()
                                onGoToCart()
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp),
                            shape = RoundedCornerShape(18.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = WineDark)
                        ) {
                            Text("Add To Cart", color = Color.White, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
        }
    }
}