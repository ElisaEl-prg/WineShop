package com.example.wineshop

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.text.style.TextAlign

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FavoritesScreen(
    wines: List<Wine>,
    favoriteWineIds: List<String>,
    onWineClick: (Wine) -> Unit,
    onBack: () -> Unit
) {
    val favoriteWines = wines.filter { favoriteWineIds.contains(it.id) }

    Scaffold(
        containerColor = Color.Transparent,
        topBar = {
            TopAppBar(
                title = { Text("My Favorites", color = Color.White) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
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
                    .padding(horizontal = 18.dp)
            ) {
                if (favoriteWines.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Favorite,
                                contentDescription = "No Favorites",
                                modifier = Modifier.size(64.dp),
                                tint = Color.White.copy(alpha = 0.3f)
                            )
                            Spacer(Modifier.height(16.dp))
                            Text(
                                text = "No Favorites Yet",
                                color = Color.White.copy(alpha = 0.7f),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                            Spacer(Modifier.height(8.dp))
                            Text(
                                text = "Add wines to your favorites by tapping the heart icon",
                                color = Color.White.copy(alpha = 0.5f),
                                style = MaterialTheme.typography.bodySmall,
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center
                            )
                        }
                    }
                } else {
                    val scrollState = rememberScrollState()
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(scrollState)
                            .padding(vertical = 24.dp)
                    ) {
                        favoriteWines.forEachIndexed { index, wine ->
                            if (index % 2 == 0) {
                                // Left side: Circle card, Right side: Text
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(bottom = 32.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    CircleWineCard(
                                        wine = wine,
                                        modifier = Modifier,
                                        onClick = { onWineClick(wine) },
                                        cardSize = 150.dp
                                    )

                                    Column(
                                        modifier = Modifier
                                            .weight(1f)
                                            .padding(start = 16.dp)
                                            .widthIn(max = 180.dp)
                                    ) {
                                        Text(
                                            text = wine.name,
                                            color = Color.White,
                                            fontWeight = FontWeight.SemiBold,
                                            style = MaterialTheme.typography.titleMedium
                                        )
                                        Spacer(Modifier.height(12.dp))
                                        Text(
                                            text = wine.alcoholPercent(),
                                            color = Color.White.copy(alpha = 0.75f),
                                            style = MaterialTheme.typography.bodySmall
                                        )
                                        Spacer(Modifier.height(12.dp))
                                        Text(
                                            text = "$${wine.price}",
                                            color = CardWhite,
                                            fontWeight = FontWeight.SemiBold,
                                            style = MaterialTheme.typography.labelMedium
                                        )
                                    }
                                }
                            } else {
                                // Left side: Text, Right side: Circle card
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(bottom = 32.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .weight(1f)
                                            .padding(end = 16.dp)
                                            .widthIn(max = 180.dp)
                                    ) {
                                        Text(
                                            text = wine.name,
                                            color = Color.White,
                                            fontWeight = FontWeight.SemiBold,
                                            style = MaterialTheme.typography.titleMedium
                                        )
                                        Spacer(Modifier.height(12.dp))
                                        Text(
                                            text = wine.alcoholPercent(),
                                            color = Color.White.copy(alpha = 0.75f),
                                            style = MaterialTheme.typography.bodySmall
                                        )
                                        Spacer(Modifier.height(12.dp))
                                        Text(
                                            text = "$${wine.price}",
                                            color = CardWhite,
                                            fontWeight = FontWeight.SemiBold,
                                            style = MaterialTheme.typography.labelMedium
                                        )
                                    }

                                    CircleWineCard(
                                        wine = wine,
                                        modifier = Modifier,
                                        onClick = { onWineClick(wine) },
                                        cardSize = 150.dp,
                                        smallDotTopRight = true
                                    )
                                }
                            }
                        }

                        Spacer(Modifier.height(24.dp))
                    }
                }
            }
        }
    }
}

private fun Wine.alcoholPercent(): String {
    val alcRegex = Regex("Alc\\.\\s*([0-9.]+)%")
    val match = alcRegex.find(description)
    return if (match != null) {
        "Alc. ${match.groupValues[1]}%"
    } else {
        ""
    }
}

@Composable
private fun CircleWineCard(
    wine: Wine,
    modifier: Modifier,
    onClick: () -> Unit,
    smallDotTopRight: Boolean = false,
    cardSize: Dp = 170.dp
) {
    Box(
        modifier = modifier
            .size(cardSize)
            .clip(CircleShape)
            .clickable(onClick = onClick)
    ) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = CardWhite,
            shape = CircleShape,
            shadowElevation = 10.dp
        ) { }

        Box(
            modifier = Modifier
                .size(26.dp)
                .align(if (smallDotTopRight) Alignment.TopEnd else Alignment.TopStart)
                .padding(4.dp)
                .clip(CircleShape)
        ) {
            Surface(color = WineBg, shape = CircleShape) { }
        }

        Image(
            painter = painterResource(id = wine.imageRes),
            contentDescription = wine.name,
            modifier = Modifier
                .align(Alignment.Center)
                .height(cardSize * 0.82f),
            contentScale = ContentScale.Fit
        )
    }
}

