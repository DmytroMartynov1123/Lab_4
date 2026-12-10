package com.example.lab1.database

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface TaskDao {

    // Отримання всіх категорій із вкладеними модулями в реальному часі (Flow)
    @Transaction
    @Query("SELECT * FROM categories ORDER BY categoryId ASC")
    fun getCategoriesWithModules(): Flow<List<CategoryWithModules>>

    // Отримання плоского списку категорій (для вибору у випадаючому списку при створенні модуля)
    @Query("SELECT * FROM categories ORDER BY categoryId ASC")
    fun getAllCategories(): Flow<List<CategoryEntity>>

    @Query("SELECT COUNT(*) FROM categories")
    suspend fun getCategoryCount(): Int

    // --- CREATE (Додавання) ---
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCategory(category: CategoryEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertModule(module: ModuleEntity): Long

    // --- UPDATE (Модифікація) ---
    @Update
    suspend fun updateCategory(category: CategoryEntity)

    @Update
    suspend fun updateModule(module: ModuleEntity)

    // --- DELETE (Видалення) ---
    @Delete
    suspend fun deleteCategory(category: CategoryEntity)

    @Delete
    suspend fun deleteModule(module: ModuleEntity)
}