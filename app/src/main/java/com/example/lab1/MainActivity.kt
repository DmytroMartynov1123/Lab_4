package com.example.lab1

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController

sealed interface FeedItem {
    val id: Int
}

data class PostItem(
    override val id: Int,
    val title: String,
    val description: String,
    val date: String
) : FeedItem

data class BannerItem(
    override val id: Int,
    val alertText: String,
    val badge: String
) : FeedItem

data class HorizontalGalleryItem(
    override val id: Int,
    val sectionTitle: String,
    val tags: List<String>
) : FeedItem

class FeedRepository {
    fun getFeedData(): List<FeedItem> {
        return listOf(
            BannerItem(id = 1, alertText = "Лабораторна робота №3 успішно підключена!", badge = "ВАЖЛИВО"),
            PostItem(id = 2, title = "Вивчаємо LazyColumn", description = "LazyColumn рендерить лише ті елементи, які зараз видно на екрані, що економить пам'ять.", date = "Сьогодні, 10:15"),
            HorizontalGalleryItem(
                id = 3,
                sectionTitle = "Горизонтальний список (LazyRow):",
                tags = listOf("Kotlin", "Jetpack Compose", "Android Studio", "Material 3", "ViewModel", "Navigation", "LazyList")
            ),
            PostItem(id = 4, title = "Різні типи елементів", description = "Один список може відображати різні картки залежно від класу моделі даних.", date = "Сьогодні, 11:30"),
            BannerItem(id = 5, alertText = "Не забудьте зафіксувати використання ШІ у файлі README.md", badge = "НАГАДУВАННЯ"),
            PostItem(id = 6, title = "Архітектура MVVM", description = "Дані для списку зберігаються у ViewModel та завантажуються через Repository.", date = "Вчора, 18:45"),
            PostItem(id = 7, title = "Прокрутка списку", description = "Спробуйте прогорнути цей список вниз та вгору, щоб перевірити плавність роботи.", date = "Вчора, 14:20")
        )
    }
}

class FeedViewModel : ViewModel() {
    private val repository = FeedRepository()

    var itemsList by mutableStateOf<List<FeedItem>>(emptyList())
        private set

    init {
        loadItems()
    }

    private fun loadItems() {
        itemsList = repository.getFeedData()
    }
}
enum class AppDestinations(
    val label: String,
    val badge: String
) {
    MAIN("Головна", "1"),
    PROFILE("Профіль", "2"),
    SETTINGS("Налаштування", "3")
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                MainAppScreen()
            }
        }
    }
}

@Composable
fun MainAppScreen() {
    var currentDestination by rememberSaveable { mutableStateOf(AppDestinations.PROFILE) }

    Scaffold(
        bottomBar = {
            NavigationBar {
                AppDestinations.entries.forEach { destination ->
                    NavigationBarItem(
                        selected = currentDestination == destination,
                        onClick = { currentDestination = destination },
                        icon = { Text(text = destination.badge, fontSize = 18.sp) },
                        label = { Text(destination.label) }
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(modifier = Modifier.padding(innerPadding).fillMaxSize()) {
            when (currentDestination) {
                AppDestinations.MAIN -> MainNavigationContainer()
                AppDestinations.PROFILE -> ProfileScreen()
                AppDestinations.SETTINGS -> SettingsScreen()
            }
        }
    }
}
@Composable
fun ProfileScreen(feedViewModel: FeedViewModel = viewModel()) {
    var profileText by rememberSaveable { mutableStateOf("Мій профіль (Список елементів)") }
    val feedItems = feedViewModel.itemsList

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.Start
    ) {
        Text(text = profileText, fontSize = 20.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(12.dp))
        Button(
            onClick = { profileText = "Статус: Онлайн (Список активний)" },
            modifier = Modifier.fillMaxWidth().height(48.dp)
        ) {
            Text("Оновити статус", fontSize = 16.sp)
        }

        Spacer(modifier = Modifier.height(16.dp))

        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(items = feedItems, key = { it.id }) { item ->
                when (item) {
                    is PostItem -> PostItemCard(post = item)
                    is BannerItem -> BannerItemCard(banner = item)
                    is HorizontalGalleryItem -> HorizontalGalleryCard(gallery = item)
                }
            }
        }
    }
}

@Composable
fun PostItemCard(post: PostItem) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(text = post.title, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                Text(text = post.date, fontSize = 12.sp, color = Color.Gray)
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = post.description, fontSize = 14.sp)
        }
    }
}

@Composable
fun BannerItemCard(banner: BannerItem) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                color = MaterialTheme.colorScheme.primary,
                shape = RoundedCornerShape(6.dp)
            ) {
                Text(
                    text = banner.badge,
                    color = MaterialTheme.colorScheme.onPrimary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = banner.alertText,
                fontSize = 15.sp,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
        }
    }
}

@Composable
fun HorizontalGalleryCard(gallery: HorizontalGalleryItem) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.4f),
                shape = RoundedCornerShape(12.dp)
            )
            .padding(vertical = 12.dp)
    ) {
        Text(
            text = gallery.sectionTitle,
            fontSize = 16.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(horizontal = 16.dp)
        )
        Spacer(modifier = Modifier.height(8.dp))

        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(gallery.tags) { tag ->
                SuggestionChip(
                    onClick = { },
                    label = { Text(text = tag) }
                )
            }
        }
    }
}
@Composable
fun MainNavigationContainer() {
    val navController = rememberNavController()
    NavHost(navController = navController, startDestination = "subscreen_first") {
        composable(route = "subscreen_first") {
            MainFirstSubScreen(onNavigateToSecond = { navController.navigate("subscreen_second") })
        }
        composable(route = "subscreen_second") {
            MainSecondSubScreen(onNavigateBack = { navController.popBackStack() })
        }
    }
}

@Composable
fun MainFirstSubScreen(onNavigateToSecond: () -> Unit) {
    var labelText by remember { mutableStateOf("Головна сторінка (Підекран 1)") }
    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(text = labelText, fontSize = 22.sp)
        Spacer(modifier = Modifier.height(16.dp))
        Button(
            onClick = { labelText = "Текст змінено!" },
            modifier = Modifier.width(260.dp).height(50.dp)
        ) {
            Text("Змінити текст", fontSize = 16.sp)
        }
        Spacer(modifier = Modifier.height(16.dp))
        OutlinedButton(
            onClick = onNavigateToSecond,
            modifier = Modifier.width(260.dp).height(50.dp)
        ) {
            Text("Перейти на Підекран 2 →", fontSize = 16.sp)
        }
    }
}

@Composable
fun MainSecondSubScreen(onNavigateBack: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceEvenly
    ) {
        Text(text = "Це другий підекран!", fontSize = 26.sp)
        Text(
            text = "Ви можете повернутися назад кнопкою нижче або системною кнопкою «Назад» / свайпом з краю екрана.",
            fontSize = 16.sp
        )
        Button(
            onClick = onNavigateBack,
            modifier = Modifier.width(240.dp).height(50.dp)
        ) {
            Text("← Повернутися назад", fontSize = 16.sp)
        }
    }
}

@Composable
fun SettingsScreen() {
    var settingsText by rememberSaveable { mutableStateOf("Налаштування") }
    Column(
        modifier = Modifier.fillMaxSize().padding(20.dp),
        horizontalAlignment = Alignment.End,
        verticalArrangement = Arrangement.Bottom
    ) {
        Text(text = settingsText, fontSize = 26.sp)
        Spacer(modifier = Modifier.height(12.dp))
        Button(
            onClick = { settingsText = "Параметри збережено!" },
            modifier = Modifier.width(200.dp).height(45.dp)
        ) {
            Text("Зберегти", fontSize = 14.sp)
        }
    }
}