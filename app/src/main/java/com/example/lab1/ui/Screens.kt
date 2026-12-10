package com.example.lab1.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.lab1.database.CategoryEntity
import com.example.lab1.database.ModuleEntity
import com.example.lab1.model.CategoryCarouselUiItem
import com.example.lab1.model.CategoryHeaderUiItem
import com.example.lab1.model.ModuleTaskUiItem
import com.example.lab1.viewmodel.DashboardViewModel
import kotlin.math.roundToInt

// =========================================================
// ВКЛАДКА 1: ОГЛЯД (ЛР №1 remember + ЛР №2 Навігація)
// =========================================================
@Composable
fun OverviewMainSubScreen(onOpenDetails: () -> Unit) {
    var sessionStatus by remember { mutableStateOf("Сесія не активна (remember)") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        ElevatedCard(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Панель керування TaskHub",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = sessionStatus,
                    fontSize = 15.sp,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(20.dp))
                Button(
                    onClick = { sessionStatus = "Сесію розпочато! (Скинеться при повороті)" },
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) {
                    Text("Активувати сесію", fontSize = 16.sp)
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        OutlinedButton(
            onClick = onOpenDetails,
            modifier = Modifier.width(260.dp).height(50.dp)
        ) {
            Text("Архітектура БД (ЛР №4) →", fontSize = 15.sp)
        }
    }
}

@Composable
fun OverviewDetailsSubScreen(onBack: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.Start,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column {
            Text(
                text = "Схема реляційної БД SQLite",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(12.dp))
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Таблиця 1: categories (PK: categoryId)", fontWeight = FontWeight.Bold)
                    Text("Таблиця 2: modules (PK: moduleId, FK: categoryOwnerId)", fontWeight = FontWeight.Bold)
                    Text("Зв'язок: One-to-Many із правилом onDelete = CASCADE. При видаленні категорії всі її модулі автоматично видаляються з БД.")
                }
            }
        }

        Button(
            onClick = onBack,
            modifier = Modifier.fillMaxWidth().height(52.dp)
        ) {
            Text("← Повернутися до огляду", fontSize = 16.sp)
        }
    }
}

// =========================================================
// ВКЛАДКА 2: МОДУЛІ ТА БД ROOM (ЛР №3 + ЛР №4 CRUD)
// =========================================================
@Composable
fun ModulesScreen(viewModel: DashboardViewModel = viewModel()) {
    val feedItems by viewModel.dashboardFeed.collectAsState()
    val categories by viewModel.categories.collectAsState()
    val selectedFilterId by viewModel.selectedCategoryId.collectAsState()

    // Стани діалогових вікон для CRUD-операцій
    var showAddCategoryDialog by remember { mutableStateOf(false) }
    var editingCategory by remember { mutableStateOf<CategoryEntity?>(null) }

    var showAddModuleDialog by remember { mutableStateOf(false) }
    var editingModule by remember { mutableStateOf<ModuleEntity?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.Start
    ) {
        // Панель керування БД (Додавання у Таблицю 1 та Таблицю 2)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilledTonalButton(
                onClick = { showAddCategoryDialog = true },
                modifier = Modifier.weight(1f).height(46.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Категорія", fontSize = 14.sp)
            }

            Button(
                onClick = { showAddModuleDialog = true },
                enabled = categories.isNotEmpty(),
                modifier = Modifier.weight(1f).height(46.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Модуль", fontSize = 14.sp)
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Спільний список даних із двох таблиць БД на весь вільний простір (ЛР №3 + ЛР №4 п.4)
        if (feedItems.isEmpty()) {
            Box(modifier = Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
                Text("База даних порожня. Додайте першу категорію!", color = MaterialTheme.colorScheme.outline)
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(items = feedItems, key = { it.uniqueKey }) { item ->
                    when (item) {
                        is CategoryCarouselUiItem -> CategoryFilterCarousel(
                            categories = item.categories,
                            selectedCategoryId = selectedFilterId,
                            onSelectCategory = { viewModel.selectCategoryFilter(it) }
                        )

                        is CategoryHeaderUiItem -> CategoryHeaderCard(
                            item = item,
                            onEdit = { editingCategory = item.category },
                            onDelete = { viewModel.deleteCategory(item.category) }
                        )

                        is ModuleTaskUiItem -> ModuleTaskCard(
                            item = item,
                            onEdit = { editingModule = item.module },
                            onDelete = { viewModel.deleteModule(item.module) }
                        )
                    }
                }
            }
        }
    }

    // --- ДІАЛОГИ ДОДАВАННЯ ТА РЕДАГУВАННЯ ---
    if (showAddCategoryDialog) {
        CategoryFormDialog(
            initialCategory = null,
            onDismiss = { showAddCategoryDialog = false },
            onConfirm = { title, tag, desc ->
                viewModel.addCategory(title, tag, desc)
                showAddCategoryDialog = false
            }
        )
    }

    editingCategory?.let { cat ->
        CategoryFormDialog(
            initialCategory = cat,
            onDismiss = { editingCategory = null },
            onConfirm = { title, tag, desc ->
                viewModel.updateCategory(cat.copy(title = title, tagCode = tag, description = desc))
                editingCategory = null
            }
        )
    }

    if (showAddModuleDialog && categories.isNotEmpty()) {
        ModuleFormDialog(
            categories = categories,
            initialModule = null,
            onDismiss = { showAddModuleDialog = false },
            onConfirm = { catId, title, deadline, progress, isPriority ->
                viewModel.addModule(catId, title, deadline, progress, isPriority)
                showAddModuleDialog = false
            }
        )
    }

    editingModule?.let { mod ->
        ModuleFormDialog(
            categories = categories,
            initialModule = mod,
            onDismiss = { editingModule = null },
            onConfirm = { catId, title, deadline, progress, isPriority ->
                viewModel.updateModule(
                    mod.copy(
                        categoryOwnerId = catId,
                        title = title,
                        deadline = deadline,
                        progress = progress,
                        isPriority = isPriority
                    )
                )
                editingModule = null
            }
        )
    }
}

// Горизонтальний список фільтрації категорій (LazyRow)
@Composable
fun CategoryFilterCarousel(
    categories: List<CategoryEntity>,
    selectedCategoryId: Long?,
    onSelectCategory: (Long?) -> Unit
) {
    LazyRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.fillMaxWidth().padding(bottom = 4.dp)
    ) {
        item {
            FilterChip(
                selected = selectedCategoryId == null,
                onClick = { onSelectCategory(null) },
                label = { Text("Усі (${categories.size})") }
            )
        }
        items(categories, key = { it.categoryId }) { cat ->
            FilterChip(
                selected = selectedCategoryId == cat.categoryId,
                onClick = { onSelectCategory(cat.categoryId) },
                label = { Text("${cat.tagCode}: ${cat.title}") }
            )
        }
    }
}

// Картка запису з Таблиці 1 (Categories)
@Composable
fun CategoryHeaderCard(
    item: CategoryHeaderUiItem,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        color = MaterialTheme.colorScheme.secondary,
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Text(
                            text = item.category.tagCode,
                            color = MaterialTheme.colorScheme.onSecondary,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "${item.category.title} (${item.modulesCount})",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                }
                if (item.category.description.isNotBlank()) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = item.category.description,
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.8f)
                    )
                }
            }

            Row {
                IconButton(onClick = onEdit, modifier = Modifier.size(36.dp)) {
                    Icon(Icons.Default.Edit, contentDescription = "Редагувати категорію", modifier = Modifier.size(18.dp))
                }
                IconButton(onClick = onDelete, modifier = Modifier.size(36.dp)) {
                    Icon(
                        Icons.Default.Delete,
                        contentDescription = "Видалити категорію",
                        tint = MaterialTheme.colorScheme.error,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

// Картка запису з Таблиці 2 (Modules)
@Composable
fun ModuleTaskCard(
    item: ModuleTaskUiItem,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    ElevatedCard(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 12.dp), // Візуальна ієрархія підлеглості категорії
        shape = RoundedCornerShape(14.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    if (item.module.isPriority) {
                        Surface(
                            color = MaterialTheme.colorScheme.errorContainer,
                            shape = RoundedCornerShape(6.dp)
                        ) {
                            Text(
                                text = "ПРІОРИТЕТ",
                                color = MaterialTheme.colorScheme.onErrorContainer,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(6.dp))
                    }
                    Text(
                        text = item.categoryName,
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Medium
                    )
                }

                Row {
                    IconButton(onClick = onEdit, modifier = Modifier.size(32.dp)) {
                        Icon(Icons.Default.Edit, contentDescription = "Редагувати модуль", modifier = Modifier.size(17.dp))
                    }
                    IconButton(onClick = onDelete, modifier = Modifier.size(32.dp)) {
                        Icon(
                            Icons.Default.Delete,
                            contentDescription = "Видалити модуль",
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(17.dp)
                        )
                    }
                }
            }

            Text(text = item.module.title, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
            Spacer(modifier = Modifier.height(6.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(text = "Дедлайн: ${item.module.deadline}", fontSize = 12.sp, color = MaterialTheme.colorScheme.outline)
                Text(
                    text = "${(item.module.progress * 100).roundToInt()}%",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            LinearProgressIndicator(
                progress = { item.module.progress },
                modifier = Modifier.fillMaxWidth().height(6.dp)
            )
        }
    }
}

// =========================================================
// ДІАЛОГОВІ ФОРМИ ДЛЯ СТВОРЕННЯ ТА МОДИФІКАЦІЇ ЗАПИСІВ БД
// =========================================================

@Composable
fun CategoryFormDialog(
    initialCategory: CategoryEntity?,
    onDismiss: () -> Unit,
    onConfirm: (title: String, tagCode: String, description: String) -> Unit
) {
    var title by remember { mutableStateOf(initialCategory?.title ?: "") }
    var tagCode by remember { mutableStateOf(initialCategory?.tagCode ?: "") }
    var description by remember { mutableStateOf(initialCategory?.description ?: "") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initialCategory == null) "Нова категорія (Таблиця 1)" else "Редагувати категорію") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Назва категорії") },
                    singleLine = true
                )
                OutlinedTextField(
                    value = tagCode,
                    onValueChange = { tagCode = it.take(8).uppercase() },
                    label = { Text("Код тегу (напр. DB, API)") },
                    singleLine = true
                )
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Короткий опис") },
                    maxLines = 2
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (title.isNotBlank()) {
                        onConfirm(title.trim(), tagCode.ifBlank { "GEN" }, description.trim())
                    }
                }
            ) {
                Text("Зберегти")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Скасувати") }
        }
    )
}

@Composable
fun ModuleFormDialog(
    categories: List<CategoryEntity>,
    initialModule: ModuleEntity?,
    onDismiss: () -> Unit,
    onConfirm: (categoryId: Long, title: String, deadline: String, progress: Float, isPriority: Boolean) -> Unit
) {
    var selectedCategoryId by remember {
        mutableLongStateOf(initialModule?.categoryOwnerId ?: categories.first().categoryId)
    }
    var title by remember { mutableStateOf(initialModule?.title ?: "") }
    var deadline by remember { mutableStateOf(initialModule?.deadline ?: "Завтра, 18:00") }
    var progress by remember { mutableFloatStateOf(initialModule?.progress ?: 0.2f) }
    var isPriority by remember { mutableStateOf(initialModule?.isPriority ?: false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initialModule == null) "Новий модуль (Таблиця 2)" else "Модифікація модуля") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Батьківська категорія (ForeignKey):", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(categories) { cat ->
                        FilterChip(
                            selected = selectedCategoryId == cat.categoryId,
                            onClick = { selectedCategoryId = cat.categoryId },
                            label = { Text(cat.title) }
                        )
                    }
                }

                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Назва завдання / модуля") },
                    singleLine = true
                )
                OutlinedTextField(
                    value = deadline,
                    onValueChange = { deadline = it },
                    label = { Text("Термін виконання") },
                    singleLine = true
                )

                Column {
                    Text("Прогрес виконання: ${(progress * 100).roundToInt()}%", fontSize = 13.sp)
                    Slider(
                        value = progress,
                        onValueChange = { progress = it }
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = isPriority, onCheckedChange = { isPriority = it })
                    Text("Високий пріоритет", fontSize = 14.sp)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (title.isNotBlank()) {
                        onConfirm(
                            selectedCategoryId,
                            title.trim(),
                            deadline.ifBlank { "Без терміну" },
                            progress,
                            isPriority
                        )
                    }
                }
            ) {
                Text("Зберегти")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Скасувати") }
        }
    )
}

// =========================================================
// ВКЛАДКА 3: ПРОФІЛЬ (Демонстрація rememberSaveable - ЛР №1)
// =========================================================
@Composable
fun WorkspaceSettingsScreen() {
    var syncMessage by rememberSaveable { mutableStateOf("Локальна БД Room: Підключено") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.End,
        verticalArrangement = Arrangement.Bottom
    ) {
        Text(text = syncMessage, fontSize = 18.sp, fontWeight = FontWeight.Medium)
        Spacer(modifier = Modifier.height(14.dp))
        Button(
            onClick = { syncMessage = "Цілісність SQLite перевірено!" },
            modifier = Modifier.width(240.dp).height(48.dp)
        ) {
            Text("Перевірити БД", fontSize = 15.sp)
        }
    }
}