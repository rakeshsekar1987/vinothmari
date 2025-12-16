package com.expensewise.domain.model

data class Insight(
    val id: String,
    val type: InsightType,
    val title: String,
    val description: String,
    val value: Double? = null,
    val percentage: Float? = null,
    val trend: TrendDirection? = null,
    val categoryId: Long? = null,
    val merchantName: String? = null,
    val priority: InsightPriority = InsightPriority.NORMAL
)

enum class InsightType {
    SPENDING_INCREASE,
    SPENDING_DECREASE,
    BUDGET_WARNING,
    BUDGET_EXCEEDED,
    TOP_CATEGORY,
    TOP_MERCHANT,
    UNUSUAL_TRANSACTION,
    SAVINGS_OPPORTUNITY,
    TREND_ANALYSIS,
    MONTHLY_SUMMARY
}

enum class TrendDirection {
    UP,
    DOWN,
    STABLE
}

enum class InsightPriority {
    LOW,
    NORMAL,
    HIGH,
    CRITICAL
}

data class CategorySpending(
    val category: Category,
    val totalAmount: Double,
    val transactionCount: Int,
    val percentage: Float
)

data class MerchantSpending(
    val merchantName: String,
    val totalAmount: Double,
    val transactionCount: Int,
    val category: Category?
)

data class SpendingTrend(
    val period: String,
    val amount: Double,
    val transactionCount: Int
)

data class MonthlyOverview(
    val totalExpense: Double,
    val totalIncome: Double,
    val netSavings: Double,
    val budgetUtilization: Float,
    val topCategories: List<CategorySpending>,
    val topMerchants: List<MerchantSpending>,
    val insights: List<Insight>,
    val dailyTrends: List<SpendingTrend>
)
