package com.expensewise.domain.model

import java.time.YearMonth

data class Budget(
    val id: Long = 0,
    val categoryId: Long? = null, // null means overall budget
    val amount: Double,
    val spent: Double = 0.0,
    val month: YearMonth = YearMonth.now(),
    val isActive: Boolean = true
) {
    val remaining: Double get() = amount - spent
    val percentage: Float get() = if (amount > 0) (spent / amount * 100).toFloat() else 0f
    val isOverBudget: Boolean get() = spent > amount
    
    fun getStatus(): BudgetStatus {
        return when {
            percentage >= 100 -> BudgetStatus.EXCEEDED
            percentage >= 80 -> BudgetStatus.WARNING
            percentage >= 50 -> BudgetStatus.ON_TRACK
            else -> BudgetStatus.GOOD
        }
    }
}

enum class BudgetStatus {
    GOOD,
    ON_TRACK,
    WARNING,
    EXCEEDED
}
