package com.example.hw_3.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.example.hw_3.data.datastore.FilterPreferencesManager
import com.example.hw_3.data.model.FilterPreferences
import com.example.hw_3.ui.theme.JokePrimary
import com.example.hw_3.ui.theme.JokeSecondary
import com.example.hw_3.ui.theme.JokeTertiary
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FilterScreen(
    navController: NavHostController,
    onFiltersApplied: (FilterPreferences) -> Unit
) {
    val context = LocalContext.current
    val preferencesManager = remember { FilterPreferencesManager(context) }
    val coroutineScope = rememberCoroutineScope()
    
    // Загружаем сохраненные настройки
    val savedPreferences by preferencesManager.filterPreferences.collectAsState(
        initial = FilterPreferences()
    )
    
    // Локальное состояние для формы
    var jokeType by remember { mutableStateOf(savedPreferences.jokeType) }
    var jokeCount by remember { mutableStateOf(savedPreferences.jokeCount.toString()) }
    var searchText by remember { mutableStateOf(savedPreferences.searchText) }
    
    // Обновляем локальное состояние при изменении сохраненных настроек
    LaunchedEffect(savedPreferences) {
        jokeType = savedPreferences.jokeType
        jokeCount = savedPreferences.jokeCount.toString()
        searchText = savedPreferences.searchText
    }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "🔍 Настройки фильтров",
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = "Назад"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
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
                Text(
                    text = "Настройте фильтры для поиска шуток",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color.White
                )
            }
            
            Spacer(modifier = Modifier.height(24.dp))
            
            // Карточка с настройками
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                shape = RoundedCornerShape(20.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(24.dp)
                ) {
                    // Настройка 1: Тип шутки
                    Column {
                        Text(
                            text = "Тип шутки",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(bottom = 8.dp)
                        )
                        Text(
                            text = "Выберите категорию шуток",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(bottom = 8.dp)
                        )
                        
                        val jokeTypes = listOf(
                            "all" to "Все типы",
                            "general" to "Общие",
                            "programming" to "Программирование",
                            "knock-knock" to "Knock-Knock"
                        )
                        
                        var expanded by remember { mutableStateOf(false) }
                        
                        ExposedDropdownMenuBox(
                            expanded = expanded,
                            onExpandedChange = { expanded = !expanded }
                        ) {
                            OutlinedTextField(
                                value = jokeTypes.find { it.first == jokeType }?.second ?: "Все типы",
                                onValueChange = {},
                                readOnly = true,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .menuAnchor(),
                                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedContainerColor = MaterialTheme.colorScheme.surface,
                                    unfocusedContainerColor = MaterialTheme.colorScheme.surface
                                )
                            )
                            ExposedDropdownMenu(
                                expanded = expanded,
                                onDismissRequest = { expanded = false }
                            ) {
                                jokeTypes.forEach { (type, label) ->
                                    DropdownMenuItem(
                                        text = { Text(label) },
                                        onClick = {
                                            jokeType = type
                                            expanded = false
                                        }
                                    )
                                }
                            }
                        }
                    }
                    
                    Divider()
                    
                    // Настройка 2: Количество шуток
                    Column {
                        Text(
                            text = "Количество шуток",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(bottom = 8.dp)
                        )
                        Text(
                            text = "Сколько шуток загружать (1-10)",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(bottom = 8.dp)
                        )
                        
                        OutlinedTextField(
                            value = jokeCount,
                            onValueChange = { newValue ->
                                if (newValue.isEmpty() || (newValue.all { it.isDigit() } && newValue.toIntOrNull() in 1..10)) {
                                    jokeCount = newValue
                                }
                            },
                            modifier = Modifier.fillMaxWidth(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            placeholder = { Text("5") },
                            supportingText = {
                                if (jokeCount.isEmpty() || jokeCount.toIntOrNull() !in 1..10) {
                                    Text("Введите число от 1 до 10")
                                }
                            },
                            isError = jokeCount.isNotEmpty() && jokeCount.toIntOrNull() !in 1..10
                        )
                    }
                    
                    Divider()
                    
                    // Настройка 3: Поиск по тексту
                    Column {
                        Text(
                            text = "Поиск по тексту",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(bottom = 8.dp)
                        )
                        Text(
                            text = "Поиск в тексте шутки (setup или punchline)",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(bottom = 8.dp)
                        )
                        
                        OutlinedTextField(
                            value = searchText,
                            onValueChange = { searchText = it },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            placeholder = { Text("Введите текст для поиска...") }
                        )
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(24.dp))
            
            // Кнопка "Готово"
            Button(
                onClick = {
                    val count = jokeCount.toIntOrNull() ?: 5
                    val validCount = count.coerceIn(1, 10)
                    
                    val newPreferences = FilterPreferences(
                        jokeType = jokeType,
                        jokeCount = validCount,
                        searchText = searchText.trim()
                    )
                    
                    coroutineScope.launch {
                        // Сначала сохраняем фильтры и ждем завершения
                        preferencesManager.saveFilterPreferences(newPreferences)
                        // Затем применяем их
                        onFiltersApplied(newPreferences)
                        // Возвращаемся на предыдущий экран
                        navController.popBackStack()
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .height(56.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = JokePrimary
                ),
                enabled = jokeCount.isEmpty() || jokeCount.toIntOrNull() in 1..10
            ) {
                Text(
                    text = "Готово",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

