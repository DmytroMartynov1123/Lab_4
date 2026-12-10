package com.example.lab1.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.lab1.database.AppDatabase
import com.example.lab1.database.CategoryEntity
import com.example.lab1.database.ModuleEntity
import com.example.lab1.model.CategoryCarouselUiItem
import com.example.lab1.model.CategoryHeaderUiItem
import com.example.lab1.model.DashboardItem
import com.example.lab1.model.ModuleTaskUiItem
import com.example.lab1.repository.TaskRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class DashboardViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: TaskRepository

    // Фільтр за обраною категорією (null = показати всі)
    private val _selectedCategoryId = MutableStateFlow<Long?>(null)
    val selectedCategoryId: StateFlow<Long?> = _selectedCategoryId

    val categories: StateFlow<List<CategoryEntity>>

    // Спільний реактивний потік даних з обох таблиць БД для LazyColumn (Пункт 4)
    val dashboardFeed: StateFlow<List<DashboardItem>>

    init {
        val dao = AppDatabase.getDatabase(application).taskDao()
        repository = TaskRepository(dao)

        viewModelScope.launch {
            repository.populateInitialDataIfEmpty()
        }

        categories = repository.allCategories.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

        // Об'єднуємо дані з БД та активний фільтр в єдиний список UI-елементів
        dashboardFeed = combine(
            repository.categoriesWithModules,
            _selectedCategoryId
        ) { relations, filterId ->
            val feed = mutableListOf<DashboardItem>()

            // 1. Горизонтальна карусель категорій (LazyRow)
            if (relations.isNotEmpty()) {
                feed.add(CategoryCarouselUiItem(relations.map { it.category }))
            }

            // 2. Записи з обох таблиць у спільному списку
            val filteredRelations = if (filterId == null) {
                relations
            } else {
                relations.filter { it.category.categoryId == filterId }
            }

            filteredRelations.forEach { relation ->
                // Додаємо заголовок категорії (Таблиця 1)
                feed.add(
                    CategoryHeaderUiItem(
                        category = relation.category,
                        modulesCount = relation.modules.size
                    )
                )
                // Додаємо всі її модулі (Таблиця 2)
                relation.modules.forEach { module ->
                    feed.add(
                        ModuleTaskUiItem(
                            module = module,
                            categoryName = relation.category.title
                        )
                    )
                }
            }
            feed
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )
    }

    fun selectCategoryFilter(categoryId: Long?) {
        _selectedCategoryId.value = if (_selectedCategoryId.value == categoryId) null else categoryId
    }

    // --- Методи CRUD ---
    fun addCategory(title: String, tagCode: String, description: String) {
        viewModelScope.launch {
            repository.addCategory(title, tagCode, description)
        }
    }

    fun updateCategory(category: CategoryEntity) {
        viewModelScope.launch {
            repository.updateCategory(category)
        }
    }

    fun deleteCategory(category: CategoryEntity) {
        viewModelScope.launch {
            if (_selectedCategoryId.value == category.categoryId) {
                _selectedCategoryId.value = null
            }
            repository.deleteCategory(category)
        }
    }

    fun addModule(categoryId: Long, title: String, deadline: String, progress: Float, isPriority: Boolean) {
        viewModelScope.launch {
            repository.addModule(categoryId, title, deadline, progress, isPriority)
        }
    }

    fun updateModule(module: ModuleEntity) {
        viewModelScope.launch {
            repository.updateModule(module)
        }
    }

    fun deleteModule(module: ModuleEntity) {
        viewModelScope.launch {
            repository.deleteModule(module)
        }
    }
}