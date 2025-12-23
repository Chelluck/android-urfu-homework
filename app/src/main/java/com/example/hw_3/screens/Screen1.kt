package com.example.hw_3.screens

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavHostController
import com.example.hw_3.Routes
import com.example.hw_3.data.datastore.FilterPreferencesManager
import com.example.hw_3.domain.model.JokeDomain
import com.example.hw_3.presentation.viewmodel.JokeViewModel
import com.example.hw_3.presentation.viewmodel.JokeViewModelFactory
import com.example.hw_3.presentation.viewmodel.FavoritesViewModel
import com.example.hw_3.presentation.viewmodel.FavoritesViewModelFactory
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.hw_3.ui.theme.JokePrimary
import com.example.hw_3.ui.theme.JokeSecondary
import com.example.hw_3.ui.theme.JokeTertiary
import kotlinx.coroutines.launch

@Composable
fun Screen1(
    navController: NavHostController,
    viewModel: JokeViewModel = viewModel(factory = JokeViewModelFactory())
) {
    val context = LocalContext.current
    val preferencesManager = remember { FilterPreferencesManager(context) }
    val coroutineScope = rememberCoroutineScope()
    
    // ViewModel для избранного
    val favoritesViewModel: FavoritesViewModel = viewModel(
        factory = FavoritesViewModelFactory(context)
    )
    
    val jokes by viewModel.jokes.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val error by viewModel.error.collectAsState()
    
    // Отслеживаем активные фильтры для показа индикатора
    val savedFilters by preferencesManager.filterPreferences.collectAsState(
        initial = com.example.hw_3.data.model.FilterPreferences()
    )
    val hasActiveFilters = savedFilters.jokeType != "all" || 
                          savedFilters.jokeCount != 5 || 
                          savedFilters.searchText.isNotBlank()

    // Загружаем сохраненные фильтры и применяем их при первом открытии экрана
    var hasLoadedInitialFilters by remember { mutableStateOf(false) }
    
    LaunchedEffect(Unit) {
        if (!hasLoadedInitialFilters && !isLoading) {
            val savedFilters = preferencesManager.getFilterPreferences()
            viewModel.applyFilters(savedFilters)
            hasLoadedInitialFilters = true
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Заголовок с градиентом
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    brush = Brush.horizontalGradient(
                        colors = listOf(JokePrimary, JokeSecondary, JokeTertiary)
                    )
                )
                .padding(20.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "😄 Шутки",
                        fontSize = 32.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Text(
                        text = "${jokes.size} шуток",
                        fontSize = 14.sp,
                        color = Color.White.copy(alpha = 0.9f)
                    )
                }
                
                // Кнопка фильтрации
                Box {
                    IconButton(
                        onClick = {
                            navController.navigate(Routes.FilterScreen.route)
                        },
                        modifier = Modifier
                            .background(
                                Color.White.copy(alpha = 0.2f),
                                shape = CircleShape
                            )
                    ) {
                        Icon(
                            imageVector = Icons.Default.FilterList,
                            contentDescription = "Фильтры",
                            tint = Color.White,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    // Индикатор активных фильтров
                    if (hasActiveFilters) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .size(8.dp)
                                .background(
                                    Color.Red,
                                    shape = CircleShape
                                )
                        )
                    }
                }
            }
        }

        // Контент
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {
            when {
                isLoading && jokes.isEmpty() -> {
                    // Первая загрузка
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(64.dp),
                            color = JokePrimary,
                            strokeWidth = 4.dp
                        )
                        Spacer(modifier = Modifier.height(24.dp))
                        Text(
                            text = "Загрузка шуток...",
                            fontSize = 18.sp,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                    }
                }
                error != null && jokes.isEmpty() -> {
                    // Ошибка при первой загрузке
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = "😕",
                            fontSize = 64.sp
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = error!!,
                            color = MaterialTheme.colorScheme.error,
                            fontSize = 16.sp,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(horizontal = 32.dp)
                        )
                        Spacer(modifier = Modifier.height(24.dp))
                        Button(
                            onClick = { viewModel.fetchMultipleJokes(5) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = JokePrimary
                            ),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Refresh,
                                contentDescription = null,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Попробовать снова")
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Убедитесь, что у вас есть интернет-соединение",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f),
                            textAlign = TextAlign.Center
                        )
                    }
                }
                jokes.isEmpty() -> {
                    // Пустой список
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = "😴",
                            fontSize = 64.sp
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "Нет шуток",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Нажмите кнопку выше, чтобы загрузить первую шутку!",
                            fontSize = 14.sp,
                            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f),
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(horizontal = 32.dp)
                        )
                    }
                }
                else -> {
                    // Список шуток
                    Column {
                        LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(16.dp),
                            contentPadding = PaddingValues(vertical = 8.dp)
                        ) {
                            itemsIndexed(jokes) { index, joke ->
                                var showDialog by remember { mutableStateOf(false) }
                                
                                JokeItem(
                                    joke = joke,
                                    index = index,
                                    onJokeClick = {
                                        navController.navigate(Routes.JokeDetail.createRoute(index))
                                    },
                                    onLongPress = {
                                        showDialog = true
                                    }
                                )
                                
                                if (showDialog) {
                                    AddToFavoritesDialog(
                                        joke = joke,
                                        onDismiss = { showDialog = false },
                                        onConfirm = {
                                            favoritesViewModel.addToFavorites(joke)
                                            showDialog = false
                                        }
                                    )
                                }
                            }

                            // Индикатор загрузки внизу списка
                            if (isLoading) {
                                item {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(16.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(32.dp),
                                            color = JokePrimary,
                                            strokeWidth = 3.dp
                                        )
                                    }
                                }
                            }
                        }
                        
                        // Показываем ошибку если есть (даже когда есть шутки)
                        if (error != null && !isLoading) {
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                shape = RoundedCornerShape(12.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = MaterialTheme.colorScheme.errorContainer
                                )
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(16.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "⚠️ $error",
                                            color = MaterialTheme.colorScheme.onErrorContainer,
                                            fontSize = 14.sp
                                        )
                                    }
                                    IconButton(
                                        onClick = { viewModel.fetchMultipleJokes(5) }
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Refresh,
                                            contentDescription = "Повторить",
                                            tint = MaterialTheme.colorScheme.onErrorContainer
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun JokeItem(joke: JokeDomain, index: Int, onJokeClick: () -> Unit, onLongPress: () -> Unit = {}) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .combinedClickable(
                onClick = onJokeClick,
                onLongClick = onLongPress
            ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 6.dp,
            pressedElevation = 2.dp
        ),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = when (index % 3) {
                0 -> JokePrimary.copy(alpha = 0.1f)
                1 -> JokeSecondary.copy(alpha = 0.1f)
                else -> JokeTertiary.copy(alpha = 0.1f)
            }
        )
    ) {
        Column(
            modifier = Modifier.padding(20.dp)
        ) {
            // Заголовок с типом шутки
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = when (index % 3) {
                        0 -> JokePrimary
                        1 -> JokeSecondary
                        else -> JokeTertiary
                    },
                    modifier = Modifier.padding(bottom = 12.dp)
                ) {
                    Text(
                        text = joke.type.uppercase(),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
                Text(
                    text = "#${index + 1}",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontWeight = FontWeight.Bold
                )
            }

            // Setup (вопрос/начало шутки)
            Text(
                text = "❓ ${joke.setup}",
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.padding(bottom = 12.dp),
                lineHeight = 24.sp
            )

            // Punchline (ответ/концовка)
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = when (index % 3) {
                    0 -> JokePrimary.copy(alpha = 0.2f)
                    1 -> JokeSecondary.copy(alpha = 0.2f)
                    else -> JokeTertiary.copy(alpha = 0.2f)
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "💡 ${joke.punchline}",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(12.dp),
                    color = when (index % 3) {
                        0 -> JokePrimary
                        1 -> JokeSecondary
                        else -> JokeTertiary
                    }
                )
            }
        }
    }
}
