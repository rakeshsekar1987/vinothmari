package com.expensewise.ui.theme

import androidx.compose.ui.graphics.Color

// Primary Colors
val Blue500 = Color(0xFF1E88E5)
val Blue600 = Color(0xFF1976D2)
val Blue700 = Color(0xFF1565C0)
val Blue100 = Color(0xFFBBDEFB)

// Secondary Colors
val Teal500 = Color(0xFF26A69A)
val Teal600 = Color(0xFF00897B)
val Teal100 = Color(0xFFB2DFDB)

// Neutral Colors
val Gray50 = Color(0xFFFAFAFA)
val Gray100 = Color(0xFFF5F5F5)
val Gray200 = Color(0xFFEEEEEE)
val Gray300 = Color(0xFFE0E0E0)
val Gray400 = Color(0xFFBDBDBD)
val Gray500 = Color(0xFF9E9E9E)
val Gray600 = Color(0xFF757575)
val Gray700 = Color(0xFF616161)
val Gray800 = Color(0xFF424242)
val Gray900 = Color(0xFF212121)

// Category Colors
val CategoryFood = Color(0xFFFF5722)
val CategoryTransport = Color(0xFF2196F3)
val CategoryShopping = Color(0xFF9C27B0)
val CategoryBills = Color(0xFFFF9800)
val CategoryEntertainment = Color(0xFFE91E63)
val CategoryHealthcare = Color(0xFF4CAF50)
val CategoryEducation = Color(0xFF3F51B5)
val CategoryTravel = Color(0xFF00BCD4)
val CategoryGroceries = Color(0xFF8BC34A)
val CategoryPersonalCare = Color(0xFFFF4081)
val CategoryIncome = Color(0xFF4CAF50)
val CategoryOthers = Color(0xFF607D8B)

// Status Colors
val Success = Color(0xFF4CAF50)
val Warning = Color(0xFFFF9800)
val Error = Color(0xFFF44336)
val Info = Color(0xFF2196F3)

// Expense/Income Colors
val ExpenseColor = Color(0xFFE53935)
val IncomeColor = Color(0xFF43A047)

// Chart Colors
val ChartColors = listOf(
    Color(0xFF1E88E5),
    Color(0xFFFF5722),
    Color(0xFF4CAF50),
    Color(0xFF9C27B0),
    Color(0xFFFF9800),
    Color(0xFF00BCD4),
    Color(0xFFE91E63),
    Color(0xFF607D8B)
)

// Dark Theme Colors
val DarkBackground = Color(0xFF121212)
val DarkSurface = Color(0xFF1E1E1E)
val DarkSurfaceVariant = Color(0xFF2C2C2C)

fun getCategoryColor(categoryId: Long): Color {
    return when (categoryId) {
        1L -> CategoryFood
        2L -> CategoryTransport
        3L -> CategoryShopping
        4L -> CategoryBills
        5L -> CategoryEntertainment
        6L -> CategoryHealthcare
        7L -> CategoryEducation
        8L -> CategoryTravel
        9L -> CategoryGroceries
        10L -> CategoryPersonalCare
        11L, 12L, 13L, 14L -> CategoryIncome
        else -> CategoryOthers
    }
}
