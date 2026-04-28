package com.example.wineshop

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update

data class CartItem(val wine: Wine, val qty: Int)
data class WineRequest(val id: String = "", val wineName: String = "", val timestamp: Long = System.currentTimeMillis())
data class UserPreferences(val name: String = "", val surname: String = "", val email: String = "")

class CartViewModel : ViewModel() {

    private val _items = MutableStateFlow<List<CartItem>>(emptyList())
    val items: StateFlow<List<CartItem>> = _items

    private val _favorites = MutableStateFlow<List<String>>(emptyList())
    val favorites: StateFlow<List<String>> = _favorites

    private val _wineRequests = MutableStateFlow<List<WineRequest>>(emptyList())
    val wineRequests: StateFlow<List<WineRequest>> = _wineRequests

    private val _userPreferences = MutableStateFlow(UserPreferences())
    val userPreferences: StateFlow<UserPreferences> = _userPreferences

    fun addToCart(wine: Wine) {
        _items.update { current ->
            val existing = current.firstOrNull { it.wine.id == wine.id }
            if (existing == null) current + CartItem(wine, 1)
            else current.map { if (it.wine.id == wine.id) it.copy(qty = it.qty + 1) else it }
        }
    }

    fun increase(wineId: String) {
        _items.update { current ->
            current.map { if (it.wine.id == wineId) it.copy(qty = it.qty + 1) else it }
        }
    }

    fun decrease(wineId: String) {
        _items.update { current ->
            current.mapNotNull {
                if (it.wine.id != wineId) it
                else {
                    val newQty = it.qty - 1
                    if (newQty <= 0) null else it.copy(qty = newQty)
                }
            }
        }
    }

    fun remove(wineId: String) {
        _items.update { current -> current.filterNot { it.wine.id == wineId } }
    }

    fun clear() {
        _items.value = emptyList()
    }

    fun toggleFavorite(wineId: String) {
        _favorites.update { current ->
            if (current.contains(wineId)) current - wineId else current + wineId
        }
    }

    fun isFavorite(wineId: String): Boolean = _favorites.value.contains(wineId)

    fun requestWine(wineName: String) {
        _wineRequests.update { current ->
            current + WineRequest(wineName = wineName)
        }
    }

    fun saveUserPreferences(name: String, surname: String, email: String) {
        _userPreferences.value = UserPreferences(name = name, surname = surname, email = email)
    }

    fun total(): Double = _items.value.sumOf { it.wine.price * it.qty }

    fun itemCount(): Int = _items.value.sumOf { it.qty }
}