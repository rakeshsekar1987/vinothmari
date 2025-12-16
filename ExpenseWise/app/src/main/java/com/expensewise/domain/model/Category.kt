package com.expensewise.domain.model

import androidx.compose.ui.graphics.Color

data class Category(
    val id: Long = 0,
    val name: String,
    val icon: String,
    val color: Long,
    val type: CategoryType = CategoryType.EXPENSE,
    val isDefault: Boolean = true,
    val parentId: Long? = null
) {
    companion object {
        val DEFAULT_CATEGORIES = listOf(
            Category(1, "Food & Dining", "🍔", 0xFFFF5722, CategoryType.EXPENSE),
            Category(2, "Transportation", "🚗", 0xFF2196F3, CategoryType.EXPENSE),
            Category(3, "Shopping", "🛒", 0xFF9C27B0, CategoryType.EXPENSE),
            Category(4, "Bills & Utilities", "📱", 0xFFFF9800, CategoryType.EXPENSE),
            Category(5, "Entertainment", "🎬", 0xFFE91E63, CategoryType.EXPENSE),
            Category(6, "Healthcare", "💊", 0xFF4CAF50, CategoryType.EXPENSE),
            Category(7, "Education", "📚", 0xFF3F51B5, CategoryType.EXPENSE),
            Category(8, "Travel", "✈️", 0xFF00BCD4, CategoryType.EXPENSE),
            Category(9, "Groceries", "🥬", 0xFF8BC34A, CategoryType.EXPENSE),
            Category(10, "Personal Care", "💅", 0xFFFF4081, CategoryType.EXPENSE),
            Category(11, "Salary", "💰", 0xFF4CAF50, CategoryType.INCOME),
            Category(12, "Investment", "📈", 0xFF009688, CategoryType.INCOME),
            Category(13, "Refund", "💵", 0xFF8BC34A, CategoryType.INCOME),
            Category(14, "Gift", "🎁", 0xFFE91E63, CategoryType.INCOME),
            Category(15, "Others", "📦", 0xFF607D8B, CategoryType.EXPENSE)
        )
        
        fun getById(id: Long): Category {
            return DEFAULT_CATEGORIES.find { it.id == id } ?: DEFAULT_CATEGORIES.last()
        }
        
        fun getExpenseCategories(): List<Category> {
            return DEFAULT_CATEGORIES.filter { it.type == CategoryType.EXPENSE }
        }
        
        fun getIncomeCategories(): List<Category> {
            return DEFAULT_CATEGORIES.filter { it.type == CategoryType.INCOME }
        }
    }
}

enum class CategoryType {
    EXPENSE,
    INCOME
}
