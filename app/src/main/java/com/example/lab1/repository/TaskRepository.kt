package com.example.lab1.repository

import com.example.lab1.database.CategoryEntity
import com.example.lab1.database.CategoryWithModules
import com.example.lab1.database.ModuleEntity
import com.example.lab1.database.TaskDao
import kotlinx.coroutines.flow.Flow

class TaskRepository(private val taskDao: TaskDao) {

    val categoriesWithModules: Flow<List<CategoryWithModules>> = taskDao.getCategoriesWithModules()
    val allCategories: Flow<List<CategoryEntity>> = taskDao.getAllCategories()

    // Початкове наповнення БД, якщо вона щойно створена
    suspend fun populateInitialDataIfEmpty() {
        if (taskDao.getCategoryCount() == 0) {
            val archCatId = taskDao.insertCategory(
                CategoryEntity(
                    title = "Архітектура Android",
                    tagCode = "ARCH",
                    description = "Room SQLite, MVVM, Coroutines та Clean Architecture"
                )
            )
            val uiCatId = taskDao.insertCategory(
                CategoryEntity(
                    title = "Jetpack Compose UI",
                    tagCode = "UI/UX",
                    description = "Декларативний інтерфейс, Material 3 та анімації"
                )
            )

            taskDao.insertModule(
                ModuleEntity(
                    categoryOwnerId = archCatId,
                    title = "Проєктування реляційної БД у Room",
                    deadline = "Сьогодні, 18:00",
                    progress = 0.90f,
                    isPriority = true
                )
            )
            taskDao.insertModule(
                ModuleEntity(
                    categoryOwnerId = archCatId,
                    title = "Зв'язки ForeignKey та Cascade Delete",
                    deadline = "Завтра, 12:00",
                    progress = 0.65f,
                    isPriority = false
                )
            )
            taskDao.insertModule(
                ModuleEntity(
                    categoryOwnerId = uiCatId,
                    title = "Оптимізація LazyColumn із гетерогенними даними",
                    deadline = "П'ятниця, 16:00",
                    progress = 1.0f,
                    isPriority = false
                )
            )
        }
    }

    // CRUD для категорій (Таблиця 1)
    suspend fun addCategory(title: String, tagCode: String, description: String) {
        taskDao.insertCategory(CategoryEntity(title = title, tagCode = tagCode, description = description))
    }

    suspend fun updateCategory(category: CategoryEntity) {
        taskDao.updateCategory(category)
    }

    suspend fun deleteCategory(category: CategoryEntity) {
        taskDao.deleteCategory(category)
    }

    // CRUD для модулів (Таблиця 2)
    suspend fun addModule(categoryId: Long, title: String, deadline: String, progress: Float, isPriority: Boolean) {
        taskDao.insertModule(
            ModuleEntity(
                categoryOwnerId = categoryId,
                title = title,
                deadline = deadline,
                progress = progress,
                isPriority = isPriority
            )
        )
    }

    suspend fun updateModule(module: ModuleEntity) {
        taskDao.updateModule(module)
    }

    suspend fun deleteModule(module: ModuleEntity) {
        taskDao.deleteModule(module)
    }
}