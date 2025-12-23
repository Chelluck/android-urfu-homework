package com.example.hw_3.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.hw_3.data.model.FilterPreferences
import com.example.hw_3.domain.model.JokeDomain
import com.example.hw_3.domain.usecase.GetRandomJokeUseCase
import com.example.hw_3.domain.usecase.GetRandomJokesUseCase
import com.example.hw_3.domain.usecase.GetJokeByTypeUseCase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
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
                    val errorMessage = when {
                        exception is java.net.ConnectException -> 
                            "Не удалось подключиться к серверу. Проверьте интернет-соединение."
                        exception is java.net.SocketTimeoutException -> 
                            "Превышено время ожидания. Проверьте интернет-соединение."
                        exception is java.net.UnknownHostException -> 
                            "Не удалось найти сервер. Проверьте интернет-соединение."
                        exception.message?.contains("Failed to connect", ignoreCase = true) == true ->
                            "Не удалось подключиться к серверу. Проверьте интернет-соединение."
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
                    val errorMessage = when {
                        exception is java.net.ConnectException -> 
                            "Не удалось подключиться к серверу. Проверьте интернет-соединение."
                        exception is java.net.SocketTimeoutException -> 
                            "Превышено время ожидания. Проверьте интернет-соединение."
                        exception is java.net.UnknownHostException -> 
                            "Не удалось найти сервер. Проверьте интернет-соединение."
                        exception.message?.contains("Failed to connect", ignoreCase = true) == true ->
                            "Не удалось подключиться к серверу. Проверьте интернет-соединение."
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
                    val errorMessage = when {
                        exception is java.net.ConnectException -> 
                            "Не удалось подключиться к серверу. Проверьте интернет-соединение."
                        exception is java.net.SocketTimeoutException -> 
                            "Превышено время ожидания. Проверьте интернет-соединение."
                        exception is java.net.UnknownHostException -> 
                            "Не удалось найти сервер. Проверьте интернет-соединение."
                        exception.message?.contains("Failed to connect", ignoreCase = true) == true ->
                            "Не удалось подключиться к серверу. Проверьте интернет-соединение."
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
    
    // Применяет фильтры и загружает шутки
    fun applyFilters(preferences: FilterPreferences) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            _uiState.value = JokeUiState.Loading
            
            // Очищаем текущий список
            _jokes.value = emptyList()
            
            try {
                val loadedJokes = mutableListOf<JokeDomain>()
                
                // Загружаем шутки в зависимости от типа
                if (preferences.jokeType == "all") {
                    // Загружаем несколько случайных шуток
                    getRandomJokesUseCase(preferences.jokeCount).fold(
                        onSuccess = { jokes -> loadedJokes.addAll(jokes) },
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
                            return@launch
                        }
                    )
                } else {
                    // Загружаем шутки определенного типа
                    var loadedCount = 0
                    var attempts = 0
                    val maxAttempts = preferences.jokeCount * 5 // Увеличиваем максимум попыток
                    
                    // Нормализуем тип для сравнения (API может возвращать разные форматы)
                    val normalizedType = preferences.jokeType.lowercase().replace("-", "").replace("_", "")
                    
                    while (loadedCount < preferences.jokeCount && attempts < maxAttempts) {
                        attempts++
                        getJokeByTypeUseCase(preferences.jokeType).fold(
                            onSuccess = { joke ->
                                // Нормализуем тип загруженной шутки для сравнения
                                val jokeTypeNormalized = joke.type.lowercase().replace("-", "").replace("_", "")
                                
                                // Проверяем, что тип шутки соответствует выбранному типу
                                // (API может вернуть шутку другого типа или в другом формате)
                                if (jokeTypeNormalized == normalizedType) {
                                    // Избегаем дубликатов
                                    if (!loadedJokes.any { it.id == joke.id }) {
                                        loadedJokes.add(joke)
                                        loadedCount++
                                    }
                                }
                                // Если тип не совпадает, продолжаем попытки
                            },
                            onFailure = { exception ->
                                // Продолжаем загрузку даже если одна шутка не загрузилась
                            }
                        )
                        // Небольшая задержка между запросами
                        if (loadedCount < preferences.jokeCount) {
                            delay(300)
                        }
                    }
                }
                
                // Применяем фильтр по типу (дополнительная проверка на клиенте)
                var filteredJokes = if (preferences.jokeType != "all") {
                    val normalizedType = preferences.jokeType.lowercase().replace("-", "").replace("_", "")
                    loadedJokes.filter { joke ->
                        val jokeTypeNormalized = joke.type.lowercase().replace("-", "").replace("_", "")
                        jokeTypeNormalized == normalizedType
                    }
                } else {
                    loadedJokes
                }
                
                // Применяем фильтр по тексту поиска (клиентская фильтрация)
                if (preferences.searchText.isNotBlank()) {
                    filteredJokes = filteredJokes.filter { joke ->
                        joke.setup.contains(preferences.searchText, ignoreCase = true) ||
                        joke.punchline.contains(preferences.searchText, ignoreCase = true)
                    }
                }
                
                _jokes.value = filteredJokes
                _uiState.value = JokeUiState.Success(filteredJokes)
                _isLoading.value = false
                
                // Показываем сообщение, если ничего не найдено
                if (filteredJokes.isEmpty()) {
                    if (preferences.searchText.isNotBlank()) {
                        _error.value = "Не найдено шуток по запросу \"${preferences.searchText}\""
                    } else if (preferences.jokeType != "all") {
                        val typeName = when (preferences.jokeType) {
                            "general" -> "общие"
                            "programming" -> "программирование"
                            "knock-knock" -> "knock-knock"
                            else -> preferences.jokeType
                        }
                        _error.value = "Не удалось загрузить шутки типа \"$typeName\". Попробуйте другой тип или увеличьте количество попыток."
                    } else {
                        _error.value = "Не удалось загрузить шутки"
                    }
                } else {
                    _error.value = null
                }
            } catch (e: Exception) {
                val errorMessage = e.message ?: "Неизвестная ошибка"
                _error.value = errorMessage
                _uiState.value = JokeUiState.Error(errorMessage)
                _isLoading.value = false
            }
        }
    }
}

