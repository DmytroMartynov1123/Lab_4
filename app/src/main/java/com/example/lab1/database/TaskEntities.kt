package com.example.lab1.database

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import androidx.room.Relation

// ТАБЛИЦЯ 1 (Батьківська сутність): Категорії / Напрями модулів
@Entity(tableName = "categories")
data class CategoryEntity(
    @PrimaryKey(autoGenerate = true)
    val categoryId: Long = 0,
    val title: String,
    val tagCode: String,
    val description: String
)

// ТАБЛИЦЯ 2 (Дочірня сутність): Навчальні модулі / Завдання
// Зв'язана із таблицею categories через зовнішній ключ categoryOwnerId
@Entity(
    tableName = "modules",
    foreignKeys = [
        ForeignKey(
            entity = CategoryEntity::class,
            parentColumns = ["categoryId"],
            childColumns = ["categoryOwnerId"],
            onDelete = ForeignKey.CASCADE, // При видаленні категорії автоматично видаляються всі її модулі
            onUpdate = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["categoryOwnerId"])] // Індекс для швидкого пошуку за зовнішнім ключем
)
data class ModuleEntity(
    @PrimaryKey(autoGenerate = true)
    val moduleId: Long = 0,
    val categoryOwnerId: Long,
    val title: String,
    val deadline: String,
    val progress: Float,
    val isPriority: Boolean = false
)

// Клас для об'єднання даних із двох таблиць (JOIN-відношення One-to-Many)
data class CategoryWithModules(
    @Embedded val category: CategoryEntity,
    @Relation(
        parentColumn = "categoryId",
        entityColumn = "categoryOwnerId"
    )
    val modules: List<ModuleEntity>
)