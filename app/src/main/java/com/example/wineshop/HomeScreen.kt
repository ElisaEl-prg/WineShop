package com.example.wineshop

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    wines: List<Wine>,
    cartCount: Int,
    onWineClick: (Wine) -> Unit,
    onCartClick: () -> Unit,
    onSearchClick: () -> Unit = {},
    onFavoritesClick: () -> Unit = {},
    onProfileClick: () -> Unit = {},
    favorites: List<String> = emptyList()
) {
    val wTop = wines.getOrNull(0)
    val wRight = wines.getOrNull(1)
    val screenWidth = LocalConfiguration.current.screenWidthDp.dp
    val compact = screenWidth < 360.dp
    val cardSize = if (compact) 148.dp else 170.dp
    val horizontalInset = if (compact) 14.dp else 18.dp

    Scaffold(
        containerColor = Color.Transparent,
        topBar = {
            TopAppBar(
                title = {},
                navigationIcon = {
                    IconButton(onClick = { }) {
                        Icon(Icons.Default.Menu, contentDescription = "Menu", tint = Color.White)
                    }
                },
                actions = {
                    IconButton(onClick = onFavoritesClick) {
                        Icon(Icons.Outlined.FavoriteBorder, contentDescription = "Favorites", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent)
            )
        },
        bottomBar = {
            BottomNavBar(cartCount = cartCount, onCart = onCartClick, onSearch = onSearchClick, onProfile = onProfileClick)
        }
    ) { padding ->
        WineBackground {
            val scrollState = rememberScrollState()

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .verticalScroll(scrollState)
                    .padding(vertical = 24.dp)
            ) {
                // Brand Header - Elegant ELGRIS CO.
                Text(
                    text = "ELGRIS CO.",
                    color = Color.White,
                    fontWeight = FontWeight.Light,
                    fontSize = 30.sp,
                    fontFamily = FontFamily.Serif,
                    modifier = Modifier
                        .align(Alignment.CenterHorizontally)
                        .padding(bottom = 32.dp),
                    letterSpacing = 4.sp
                )
                
                wines.forEachIndexed { index, wine ->
                    if (index % 2 == 0) {
                        // Left side: Circle card, Right side: Text
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = horizontalInset)
                                .padding(bottom = 32.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            CircleWineCard(
                                wine = wine,
                                modifier = Modifier,
                                onClick = { onWineClick(wine) },
                                cardSize = cardSize
                            )

                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(start = 16.dp)
                                    .widthIn(max = 180.dp),
                                verticalArrangement = Arrangement.Center
                            )  {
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
                                .padding(horizontal = horizontalInset)
                                .padding(bottom = 32.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(end = 16.dp)
                                    .widthIn(max = 180.dp),
                                verticalArrangement = Arrangement.Center
                            )  {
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
                                cardSize = cardSize,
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


@Composable
private fun BottomNavBar(cartCount: Int, onCart: () -> Unit, onSearch: () -> Unit = {}, onProfile: () -> Unit = {}) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 18.dp, vertical = 16.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = CardWhite,
            shadowElevation = 10.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 22.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Filled.Home, contentDescription = "Home", tint = WineDark)

                IconButton(onClick = onSearch) {
                    Icon(Icons.Outlined.Search, contentDescription = "Search", tint = WineDark)
                }

                IconButton(onClick = onCart) {
                    BadgedBox(
                        badge = {
                            if (cartCount > 0) {
                                val badgeText = if (cartCount > 99) "99+" else cartCount.toString()
                                Badge { Text(badgeText) }
                            }
                        }
                    ) {
                        Icon(Icons.Filled.ShoppingCart, contentDescription = "Cart", tint = WineDark)
                    }
                }

                IconButton(onClick = onProfile) {
                    Icon(Icons.Filled.Person, contentDescription = "Profile", tint = WineDark)
                }
            }
        }
    }
}

private fun Wine.homeDescription(maxLines: Int = 3): String =
    description
        .lineSequence()
        .map { it.trim() }
        .filter { it.isNotEmpty() }
        .take(maxLines)
        .joinToString("\n")

private fun Wine.alcoholPercent(): String {
    val alcRegex = Regex("Alc\\.\\s*([0-9.]+)%")
    val match = alcRegex.find(description)
    return if (match != null) {
        "Alc. ${match.groupValues[1]}%"
    } else {
        ""
    }
}

