package com.example.wineshop

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchScreen(
    wines: List<Wine>,
    onWineClick: (Wine) -> Unit,
    onBack: () -> Unit,
    onRequestWine: (String) -> Unit = {}
) {
    var searchQuery by remember { mutableStateOf("") }
    var showRequestDialog by remember { mutableStateOf(false) }
    var requestedWineName by remember { mutableStateOf("") }
    val filteredWines = wines.filter { wine ->
        wine.name.contains(searchQuery, ignoreCase = true) ||
        wine.subtitle.contains(searchQuery, ignoreCase = true)
    }

    Scaffold(
        containerColor = Color.Transparent,
        topBar = {
            TopAppBar(
                title = { Text("Search Wines", color = Color.White) },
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
                // Search Input Field
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Search by name...", color = Color.White.copy(alpha = 0.5f)) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 16.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = CardWhite,
                        unfocusedBorderColor = Color.White.copy(alpha = 0.3f),
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        cursorColor = CardWhite,
                        focusedContainerColor = Color.Transparent,
                        unfocusedContainerColor = Color.Transparent
                    ),
                    textStyle = MaterialTheme.typography.bodyMedium.copy(color = Color.White),
                    singleLine = true
                )

                // Results count
                if (searchQuery.isNotEmpty()) {
                    Text(
                        text = "${filteredWines.size} result${if (filteredWines.size != 1) "s" else ""} found",
                        color = Color.White.copy(alpha = 0.7f),
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )
                }

                // Search Results
                if (filteredWines.isEmpty() && searchQuery.isNotEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(top = 40.dp),
                        contentAlignment = Alignment.TopCenter
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp)
                        ) {
                            Text(
                                text = "No wines found",
                                color = Color.White.copy(alpha = 0.5f),
                                style = MaterialTheme.typography.titleMedium
                            )
                            Spacer(Modifier.height(24.dp))
                            Text(
                                text = "Don't see what you're looking for?",
                                color = Color.White.copy(alpha = 0.7f),
                                style = MaterialTheme.typography.bodySmall
                            )
                            Spacer(Modifier.height(16.dp))
                            Button(
                                onClick = {
                                    requestedWineName = searchQuery
                                    showRequestDialog = true
                                },
                                modifier = Modifier
                                    .fillMaxWidth(0.8f)
                                    .height(48.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = WineBg)
                            ) {
                                Text(
                                    text = "Request This Wine",
                                    color = Color.White,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                } else {
                    val scrollState = rememberScrollState()
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(scrollState)
                    ) {
                        filteredWines.forEachIndexed { index, wine ->
                            SearchResultItem(
                                wine = wine,
                                onClick = { onWineClick(wine) },
                                modifier = Modifier.padding(bottom = 20.dp)
                            )
                        }
                        Spacer(Modifier.height(24.dp))
                    }
                }
            }
        }
    }

    // Request Wine Dialog
    if (showRequestDialog) {
        AlertDialog(
            onDismissRequest = { showRequestDialog = false },
            title = { Text("Request Wine", color = Color.White) },
            text = {
                Text(
                    "Request for \"$requestedWineName\" has been submitted. We'll try to stock it soon!",
                    color = Color.White.copy(alpha = 0.8f)
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onRequestWine(requestedWineName)
                        showRequestDialog = false
                        // Reset search after request
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = WineBg)
                ) {
                    Text("OK", color = Color.White)
                }
            },
            containerColor = Color(0xFF2A0015),
            tonalElevation = 10.dp
        )
    }
}

@Composable
private fun SearchResultItem(
    wine: Wine,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Wine Image Card
        Box(
            modifier = Modifier
                .size(100.dp)
                .clip(CircleShape)
        ) {
            Surface(
                modifier = Modifier.fillMaxSize(),
                color = CardWhite,
                shape = CircleShape,
                shadowElevation = 8.dp
            ) { }

            Image(
                painter = painterResource(id = wine.imageRes),
                contentDescription = wine.name,
                modifier = Modifier
                    .align(Alignment.Center)
                    .height(85.dp),
                contentScale = ContentScale.Fit
            )
        }

        // Wine Info
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight(),
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = wine.name,
                color = Color.White,
                fontWeight = FontWeight.SemiBold,
                style = MaterialTheme.typography.titleMedium
            )

            Spacer(Modifier.height(6.dp))

            Text(
                text = wine.subtitle,
                color = Color.White.copy(alpha = 0.7f),
                style = MaterialTheme.typography.bodySmall
            )

            Spacer(Modifier.height(8.dp))

            Text(
                text = "$${wine.price}",
                color = CardWhite,
                fontWeight = FontWeight.SemiBold,
                style = MaterialTheme.typography.labelMedium
            )
        }
    }
}

