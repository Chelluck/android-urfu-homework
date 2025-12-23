package com.example.hw_3.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.hw_3.api.RetrofitClient
import com.example.hw_3.data.Joke
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class JokeViewModel : ViewModel() {
    // Приватный изменяемый поток для списка шуток
    private val _jokes = MutableStateFlow<List<Joke>>(emptyList())
    // Преобразует MutableStateFlow в StateFlow, предотвращая изменение извне
    val jokes: StateFlow<List<Joke>> = _jokes.asStateFlow()

    // Флаг загрузки (true - идет загрузка, false - завершена)
    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    // Хранит сообщение об ошибке или null если ошибок нет
    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    // Загружает одну случайную шутку
    fun fetchRandomJoke() {
        _isLoading.value = true
        _error.value = null

        viewModelScope.launch(Dispatchers.IO) {
            try {
                val response = RetrofitClient.jokeApiService.getRandomJoke()
                if (response.isSuccessful) {
                    response.body()?.let { joke ->
                        // Добавляем новую шутку в список, избегая дубликатов
                        val currentJokes = _jokes.value.toMutableList()
                        if (!currentJokes.any { it.id == joke.id }) {
                            currentJokes.add(0, joke) // Добавляем в начало списка
                            withContext(Dispatchers.Main) {
                                _jokes.value = currentJokes
                            }
                        }
                    }
                } else {
                    withContext(Dispatchers.Main) {
                        _error.value = "Не удалось загрузить шутку. Код ошибки: ${response.code()}"
                    }
                }
            } catch (e: java.net.ConnectException) {
                android.util.Log.e("JokeViewModel", "Connection error: ${e.message}", e)
                withContext(Dispatchers.Main) {
                    _error.value = "Ошибка подключения к серверу. Проверьте интернет-соединение."
                }
            } catch (e: java.net.SocketTimeoutException) {
                android.util.Log.e("JokeViewModel", "Timeout error: ${e.message}", e)
                withContext(Dispatchers.Main) {
                    _error.value = "Превышено время ожидания. Проверьте интернет-соединение."
                }
            } catch (e: Exception) {
                android.util.Log.e("JokeViewModel", "Error loading joke: ${e.message}", e)
                withContext(Dispatchers.Main) {
                    _error.value = "Ошибка: ${e.message ?: "Неизвестная ошибка"}"
                }
            } finally {
                withContext(Dispatchers.Main) {
                    _isLoading.value = false
                }
            }
        }
    }

    // Загружает несколько шуток
    fun fetchMultipleJokes(count: Int = 10) {
        _isLoading.value = true
        _error.value = null

        viewModelScope.launch(Dispatchers.IO) {
            try {
                val newJokes = mutableListOf<Joke>()
                val existingIds = _jokes.value.map { it.id }.toMutableSet()
                var successCount = 0
                var errorCount = 0

                repeat(count) { index ->
                    try {
                        val response = RetrofitClient.jokeApiService.getRandomJoke()
                        if (response.isSuccessful) {
                            response.body()?.let { joke ->
                                // Добавляем только если такой шутки еще нет
                                if (!existingIds.contains(joke.id) && !newJokes.any { it.id == joke.id }) {
                                    newJokes.add(joke)
                                    existingIds.add(joke.id)
                                    successCount++
                                    android.util.Log.d("JokeViewModel", "Successfully loaded joke ${index + 1}: ID=${joke.id}")
                                    
                                    // Обновляем UI постепенно
                                    if (newJokes.size % 2 == 0 || newJokes.size == count) {
                                        val currentJokes = _jokes.value.toMutableList()
                                        currentJokes.addAll(0, newJokes.takeLast(2))
                                        withContext(Dispatchers.Main) {
                                            _jokes.value = currentJokes
                                        }
                                        newJokes.clear()
                                    }
                                }
                            }
                        } else {
                            errorCount++
                            android.util.Log.w("JokeViewModel", "Response not successful: ${response.code()}")
                        }
                        // Небольшая задержка между запросами
                        kotlinx.coroutines.delay(300)
                    } catch (e: Exception) {
                        errorCount++
                        android.util.Log.e("JokeViewModel", "Error loading joke ${index + 1}: ${e.message}", e)
                        // Продолжаем попытки даже при ошибках
                    }
                }

                // Добавляем оставшиеся шутки
                if (newJokes.isNotEmpty()) {
                    val currentJokes = _jokes.value.toMutableList()
                    currentJokes.addAll(0, newJokes)
                    withContext(Dispatchers.Main) {
                        _jokes.value = currentJokes
                    }
                }

                // Обновляем финальное состояние
                withContext(Dispatchers.Main) {
                    if (_jokes.value.isEmpty()) {
                        _error.value = "Не удалось загрузить шутки. Проверьте интернет-соединение."
                    } else if (errorCount > 0) {
                        _error.value = "Загружено ${successCount} из $count шуток. Некоторые запросы не удались."
                    } else {
                        _error.value = null
                    }
                }
            } catch (e: Exception) {
                android.util.Log.e("JokeViewModel", "Fatal error: ${e.message}", e)
                withContext(Dispatchers.Main) {
                    _error.value = "Ошибка подключения: ${e.message}. Проверьте интернет-соединение."
                }
            } finally {
                withContext(Dispatchers.Main) {
                    _isLoading.value = false
                }
            }
        }
    }

    // Очищает список шуток
    fun clearJokes() {
        _jokes.value = emptyList()
    }

    // Удаляет конкретную шутку
    fun removeJoke(jokeId: Int) {
        _jokes.value = _jokes.value.filter { it.id != jokeId }
    }
}

