package com.example.hw_3.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.hw_3.domain.model.JokeDomain
import com.example.hw_3.domain.usecase.GetRandomJokeUseCase
import com.example.hw_3.domain.usecase.GetRandomJokesUseCase
import com.example.hw_3.domain.usecase.GetJokeByTypeUseCase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

// Состояние UI
sealed class JokeUiState {
    object Loading : JokeUiState()
    data class Success(val jokes: List<JokeDomain>) : JokeUiState()
    data class Error(val message: String) : JokeUiState()
}

class JokeViewModel(
    private val getRandomJokeUseCase: GetRandomJokeUseCase,
    private val getRandomJokesUseCase: GetRandomJokesUseCase,
    private val getJokeByTypeUseCase: GetJokeByTypeUseCase
) : ViewModel() {
    // Приватный изменяемый поток для списка шуток
    private val _jokes = MutableStateFlow<List<JokeDomain>>(emptyList())
    // Преобразует MutableStateFlow в StateFlow, предотвращая изменение извне
    val jokes: StateFlow<List<JokeDomain>> = _jokes.asStateFlow()

    // Состояние UI
    private val _uiState = MutableStateFlow<JokeUiState>(JokeUiState.Success(emptyList()))
    val uiState: StateFlow<JokeUiState> = _uiState.asStateFlow()

    // Флаг загрузки (true - идет загрузка, false - завершена)
    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    // Хранит сообщение об ошибке или null если ошибок нет
    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    // Загружает одну случайную шутку
    fun fetchRandomJoke() {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            _uiState.value = JokeUiState.Loading

            getRandomJokeUseCase().fold(
                onSuccess = { joke ->
                    // Добавляем новую шутку в список, избегая дубликатов
                    val currentJokes = _jokes.value.toMutableList()
                    if (!currentJokes.any { it.id == joke.id }) {
                        currentJokes.add(0, joke) // Добавляем в начало списка
                        _jokes.value = currentJokes
                        _uiState.value = JokeUiState.Success(currentJokes)
                    }
                    _isLoading.value = false
                },
                onFailure = { exception ->
                    val errorMessage = when (exception) {
                        is java.net.ConnectException -> 
                            "Ошибка подключения к серверу. Проверьте интернет-соединение."
                        is java.net.SocketTimeoutException -> 
                            "Превышено время ожидания. Проверьте интернет-соединение."
                        else -> 
                            exception.message ?: "Неизвестная ошибка"
                    }
                    _error.value = errorMessage
                    _uiState.value = JokeUiState.Error(errorMessage)
                    _isLoading.value = false
                }
            )
        }
    }

    // Загружает несколько шуток
    fun fetchMultipleJokes(count: Int = 10) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            _uiState.value = JokeUiState.Loading

            getRandomJokesUseCase(count).fold(
                onSuccess = { newJokes ->
                    val currentJokes = _jokes.value.toMutableList()
                    val existingIds = currentJokes.map { it.id }.toSet()
                    val uniqueJokes = newJokes.filter { !existingIds.contains(it.id) }
                    currentJokes.addAll(0, uniqueJokes)
                    _jokes.value = currentJokes
                    _uiState.value = JokeUiState.Success(currentJokes)
                    _isLoading.value = false
                },
                onFailure = { exception ->
                    val errorMessage = when (exception) {
                        is java.net.ConnectException -> 
                            "Ошибка подключения к серверу. Проверьте интернет-соединение."
                        is java.net.SocketTimeoutException -> 
                            "Превышено время ожидания. Проверьте интернет-соединение."
                        else -> 
                            exception.message ?: "Неизвестная ошибка"
                    }
                    _error.value = errorMessage
                    _uiState.value = JokeUiState.Error(errorMessage)
                    _isLoading.value = false
                }
            )
        }
    }

    // Загружает шутку по типу (query параметр)
    fun fetchJokeByType(type: String) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            _uiState.value = JokeUiState.Loading

            getJokeByTypeUseCase(type).fold(
                onSuccess = { joke ->
                    val currentJokes = _jokes.value.toMutableList()
                    if (!currentJokes.any { it.id == joke.id }) {
                        currentJokes.add(0, joke)
                        _jokes.value = currentJokes
                        _uiState.value = JokeUiState.Success(currentJokes)
                    }
                    _isLoading.value = false
                },
                onFailure = { exception ->
                    val errorMessage = when (exception) {
                        is java.net.ConnectException -> 
                            "Ошибка подключения к серверу. Проверьте интернет-соединение."
                        is java.net.SocketTimeoutException -> 
                            "Превышено время ожидания. Проверьте интернет-соединение."
                        else -> 
                            exception.message ?: "Неизвестная ошибка"
                    }
                    _error.value = errorMessage
                    _uiState.value = JokeUiState.Error(errorMessage)
                    _isLoading.value = false
                }
            )
        }
    }

    // Очищает список шуток
    fun clearJokes() {
        _jokes.value = emptyList()
        _uiState.value = JokeUiState.Success(emptyList())
    }

    // Удаляет конкретную шутку
    fun removeJoke(jokeId: Int) {
        val updatedJokes = _jokes.value.filter { it.id != jokeId }
        _jokes.value = updatedJokes
        _uiState.value = JokeUiState.Success(updatedJokes)
    }
}

