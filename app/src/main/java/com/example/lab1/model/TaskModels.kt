package com.example.lab1.model

import com.example.lab1.database.CategoryEntity
import com.example.lab1.database.ModuleEntity

// Спільний інтерфейс для виведення записів із різних таблиць БД у спільному списку (Пункт 4)
sealed interface DashboardItem {
    val uniqueKey: String
}

// Елемент із таблиці 1 (Categories) + лічильник пов'язаних модулів
data class CategoryHeaderUiItem(
    val category: CategoryEntity,
    val modulesCount: Int
) : DashboardItem {
    override val uniqueKey: String = "cat_${category.categoryId}"
}

// Елемент із таблиці 2 (Modules) із назвою батьківської категорії
data class ModuleTaskUiItem(
    val module: ModuleEntity,
    val categoryName: String
) : DashboardItem {
    override val uniqueKey: String = "mod_${module.moduleId}"
}

// Горизонтальний блок навігації по категоріях (LazyRow із ЛР №3)
data class CategoryCarouselUiItem(
    val categories: List<CategoryEntity>
) : DashboardItem {
    override val uniqueKey: String = "carousel_categories"
}