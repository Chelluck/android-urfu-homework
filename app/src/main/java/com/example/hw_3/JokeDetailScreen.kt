package com.example.hw_3

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.example.hw_3.domain.model.JokeDomain
import com.example.hw_3.presentation.viewmodel.FavoritesViewModel
import com.example.hw_3.presentation.viewmodel.FavoritesViewModelFactory
import com.example.hw_3.presentation.viewmodel.JokeViewModel
import com.example.hw_3.ui.theme.JokePrimary
import com.example.hw_3.ui.theme.JokeSecondary
import com.example.hw_3.ui.theme.JokeTertiary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun JokeDetailScreen(
    jokeIndex: Int,
    navController: NavHostController,
    viewModel: JokeViewModel
) {
    val jokes by viewModel.jokes.collectAsState()

    val joke = if (jokeIndex >= 0 && jokeIndex < jokes.size) {
        jokes[jokeIndex]
    } else {
        null
    }

    // Анимация для иконки
    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val scale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "scale"
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "😄 Детали шутки",
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(
                            Icons.Default.ArrowBack,
                            contentDescription = "Назад",
                            tint = JokePrimary
                        )
                    }
                },
                actions = {
                    if (joke != null) {
                        FavoriteButton(joke = joke)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    titleContentColor = MaterialTheme.colorScheme.onSurface
                )
            )
        }
    ) { paddingValues ->
        if (joke == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        "😕",
                        fontSize = 64.sp
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        "Шутка не найдена",
                        style = MaterialTheme.typography.headlineSmall,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "Индекс: $jokeIndex",
                        style = MaterialTheme.typography.bodyMedium,
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(24.dp))
                    Button(
                        onClick = { navController.popBackStack() },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = JokePrimary
                        ),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Назад")
                    }
                }
            }
        } else {
            JokeDetailContent(
                joke = joke,
                index = jokeIndex,
                modifier = Modifier.padding(paddingValues),
                scale = scale
            )
        }
    }
}

@Composable
fun JokeDetailContent(
    joke: JokeDomain,
    index: Int,
    modifier: Modifier = Modifier,
    scale: Float = 1f
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        MaterialTheme.colorScheme.background,
                        JokePrimary.copy(alpha = 0.05f)
                    )
                )
            )
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Иконка с анимацией
        Box(
            modifier = Modifier
                .size(100.dp)
                .scale(scale)
                .clip(CircleShape)
                .background(
                    brush = Brush.radialGradient(
                        colors = listOf(JokePrimary, JokeSecondary)
                    )
                ),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "😄",
                fontSize = 50.sp
            )
        }

        Spacer(modifier = Modifier.height(32.dp))

        // Основная карточка с шуткой
        Card(
            modifier = Modifier.fillMaxWidth(),
            elevation = CardDefaults.cardElevation(defaultElevation = 12.dp),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface
            )
        ) {
            Column(
                modifier = Modifier
                    .padding(28.dp)
                    .fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Тип шутки
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = when (index % 3) {
                        0 -> JokePrimary
                        1 -> JokeSecondary
                        else -> JokeTertiary
                    },
                    modifier = Modifier.padding(bottom = 20.dp)
                ) {
                    Text(
                        text = joke.type.uppercase(),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                    )
                }

                // Setup
                Text(
                    text = "❓",
                    fontSize = 32.sp,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
                Text(
                    text = joke.setup,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Medium,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(bottom = 24.dp),
                    lineHeight = 32.sp
                )

                Divider(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 16.dp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.2f)
                )

                // Punchline
                Text(
                    text = "💡",
                    fontSize = 32.sp,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = when (index % 3) {
                        0 -> JokePrimary.copy(alpha = 0.15f)
                        1 -> JokeSecondary.copy(alpha = 0.15f)
                        else -> JokeTertiary.copy(alpha = 0.15f)
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = joke.punchline,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(20.dp),
                        color = when (index % 3) {
                            0 -> JokePrimary
                            1 -> JokeSecondary
                            else -> JokeTertiary
                        },
                        lineHeight = 28.sp
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Информационная карточка
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant
            ),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
            shape = RoundedCornerShape(20.dp)
        ) {
            Column(
                modifier = Modifier
                    .padding(24.dp)
                    .fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "ℹ️ Информация",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(bottom = 20.dp),
                    textAlign = TextAlign.Center
                )

                CenteredInfoRow("Номер шутки", "#${index + 1}")
                Spacer(modifier = Modifier.height(12.dp))
                CenteredInfoRow("ID", "${joke.id}")
                Spacer(modifier = Modifier.height(12.dp))
                CenteredInfoRow("Тип", joke.type.uppercase())
                Spacer(modifier = Modifier.height(12.dp))
                CenteredInfoRow("Длина setup", "${joke.setup.length} символов")
                Spacer(modifier = Modifier.height(12.dp))
                CenteredInfoRow("Длина punchline", "${joke.punchline.length} символов")
            }
        }
    }
}

@Composable
fun CenteredInfoRow(label: String, value: String) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
fun FavoriteButton(joke: JokeDomain) {
    val context = LocalContext.current
    val favoritesViewModel: FavoritesViewModel = viewModel(
        factory = FavoritesViewModelFactory(context)
    )
    val isFavorite by favoritesViewModel.isFavorite(joke.id).collectAsState(initial = false)
    
    IconButton(
        onClick = {
            if (isFavorite) {
                favoritesViewModel.removeFromFavorites(joke.id)
            } else {
                favoritesViewModel.addToFavorites(joke)
            }
        }
    ) {
        Icon(
            imageVector = if (isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
            contentDescription = if (isFavorite) "Удалить из избранного" else "Добавить в избранное",
            tint = if (isFavorite) JokePrimary else MaterialTheme.colorScheme.onSurface
        )
    }
}

