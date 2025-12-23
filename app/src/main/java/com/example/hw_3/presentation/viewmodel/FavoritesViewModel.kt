package com.example.hw_3.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.hw_3.data.local.FavoriteJokeRepository
import com.example.hw_3.domain.model.JokeDomain
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class FavoritesViewModel(
    private val favoriteJokeRepository: FavoriteJokeRepository
) : ViewModel() {
    
    val favorites: Flow<List<JokeDomain>> = favoriteJokeRepository.getAllFavorites()
    
    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()
    
    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()
    
    fun isFavorite(jokeId: Int) = favoriteJokeRepository.isFavorite(jokeId)
    
    fun addToFavorites(joke: JokeDomain) {
        viewModelScope.launch {
            try {
                favoriteJokeRepository.addToFavorites(joke)
                _error.value = null
            } catch (e: Exception) {
                _error.value = "Не удалось добавить в избранное: ${e.message}"
            }
        }
    }
    
    fun removeFromFavorites(jokeId: Int) {
        viewModelScope.launch {
            try {
                favoriteJokeRepository.removeFromFavorites(jokeId)
                _error.value = null
            } catch (e: Exception) {
                _error.value = "Не удалось удалить из избранного: ${e.message}"
            }
        }
    }
    
    fun removeFromFavorites(joke: JokeDomain) {
        removeFromFavorites(joke.id)
    }
    
    fun clearAllFavorites() {
        viewModelScope.launch {
            try {
                favoriteJokeRepository.clearAllFavorites()
                _error.value = null
            } catch (e: Exception) {
                _error.value = "Не удалось очистить избранное: ${e.message}"
            }
        }
    }
}

