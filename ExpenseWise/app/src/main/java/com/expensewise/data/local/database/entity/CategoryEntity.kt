package com.expensewise.data.local.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.expensewise.domain.model.CategoryType

@Entity(tableName = "categories")
data class CategoryEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    val icon: String,
    val color: Long,
    val type: CategoryType,
    val isDefault: Boolean,
    val parentId: Long?,
    val createdAt: Long = System.currentTimeMillis()
)
