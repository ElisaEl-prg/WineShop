package com.example.wineshop

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                WineApp()
            }
        }
    }
}

sealed class Route(val path: String) {
    data object Home : Route("home")
    data object Cart : Route("cart")
    data object Search : Route("search")
    data object Favorites : Route("favorites")
    data object Profile : Route("profile")
    data object Settings : Route("settings")
    data object Checkout : Route("checkout")
    data object OrderConfirm : Route("orderconfirm")
    data object Details : Route("details/{wineId}") {
        fun create(wineId: String) = "details/$wineId"
    }
}

@Composable
fun WineApp() {
    val nav = rememberNavController()
    val cartVm: CartViewModel = viewModel()
    val wines = sampleWines()

    // For badge updates
    val items by cartVm.items.collectAsState()
    val cartCount = items.sumOf { it.qty }

    NavHost(navController = nav, startDestination = Route.Home.path) {
        composable(Route.Home.path) {
            HomeScreen(
                wines = wines,
                cartCount = cartCount,
                onWineClick = { wine -> nav.navigate(Route.Details.create(wine.id)) },
                onCartClick = { nav.navigate(Route.Cart.path) },
                onSearchClick = { nav.navigate(Route.Search.path) },
                onFavoritesClick = { nav.navigate(Route.Favorites.path) },
                onProfileClick = { nav.navigate(Route.Profile.path) },
                favorites = cartVm.favorites.collectAsState().value
            )
        }

        composable(Route.Search.path) {
            SearchScreen(
                wines = wines,
                onWineClick = { wine -> nav.navigate(Route.Details.create(wine.id)) },
                onBack = { nav.popBackStack() },
                onRequestWine = { cartVm.requestWine(it) }
            )
        }

        composable(Route.Favorites.path) {
            FavoritesScreen(
                wines = wines,
                favoriteWineIds = cartVm.favorites.collectAsState().value,
                onWineClick = { wine -> nav.navigate(Route.Details.create(wine.id)) },
                onBack = { nav.popBackStack() }
            )
        }

        composable(Route.Profile.path) {
            ProfileScreen(
                wineRequests = cartVm.wineRequests.collectAsState().value,
                userPreferences = cartVm.userPreferences.collectAsState().value,
                cartTotal = cartVm.total(),
                cartItemCount = cartVm.itemCount(),
                onBack = { nav.popBackStack() },
                onSettingsClick = { nav.navigate(Route.Settings.path) }
            )
        }

        composable(Route.Settings.path) {
            val userPrefs = cartVm.userPreferences.collectAsState().value
            SettingsScreen(
                initialName = userPrefs.name,
                initialSurname = userPrefs.surname,
                initialEmail = userPrefs.email,
                onSave = { name, surname, email ->
                    cartVm.saveUserPreferences(name, surname, email)
                },
                onBack = { nav.popBackStack() }
            )
        }

        composable(
            route = Route.Details.path,
            arguments = listOf(navArgument("wineId") { type = NavType.StringType })
        ) { backStackEntry ->
            val wineId = backStackEntry.arguments?.getString("wineId") ?: return@composable
            val wine = wines.first { it.id == wineId }

            DetailsScreen(
                wine = wine,
                isFavorite = cartVm.isFavorite(wine.id),
                onFavoriteToggle = { cartVm.toggleFavorite(wine.id) },
                onBack = { nav.popBackStack() },
                onAddToCart = { cartVm.addToCart(wine) },
                onGoToCart = { nav.navigate(Route.Cart.path) }
            )
        }

        composable(Route.Cart.path) {
            CartScreen(
                cartVm = cartVm,
                onBack = { nav.popBackStack() },
                onCheckout = { nav.navigate(Route.Checkout.path) }
            )
        }

        composable(Route.Checkout.path) {
            CheckoutScreen(
                onBack = { nav.popBackStack() },
                onOrderComplete = {
                    cartVm.clear()
                    nav.navigate(Route.OrderConfirm.path) {
                        popUpTo(Route.Cart.path) { inclusive = true }
                    }
                }
            )
        }

        composable(Route.OrderConfirm.path) {
            OrderConfirmScreen(
                onBack = {
                    nav.navigate(Route.Home.path) {
                        popUpTo(Route.Home.path) { inclusive = true }
                    }
                }
            )
        }
    }
}