package com.expensewise.ui.screens.insights

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.expensewise.data.repository.TransactionRepository
import com.expensewise.domain.model.*
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.time.YearMonth
import javax.inject.Inject

data class InsightsUiState(
    val isLoading: Boolean = true,
    val currentMonth: YearMonth = YearMonth.now(),
    val totalExpenses: Double = 0.0,
    val totalIncome: Double = 0.0,
    val categorySpending: List<CategorySpending> = emptyList(),
    val topMerchants: List<MerchantSpending> = emptyList(),
    val dailySpending: List<SpendingTrend> = emptyList(),
    val insights: List<Insight> = emptyList(),
    val previousMonthExpenses: Double = 0.0,
    val error: String? = null
)

@HiltViewModel
class InsightsViewModel @Inject constructor(
    private val transactionRepository: TransactionRepository
) : ViewModel() {
    
    private val _uiState = MutableStateFlow(InsightsUiState())
    val uiState: StateFlow<InsightsUiState> = _uiState.asStateFlow()
    
    private val currentMonth = MutableStateFlow(YearMonth.now())
    
    init {
        viewModelScope.launch {
            currentMonth.collect { month ->
                loadInsights(month)
            }
        }
    }
    
    private suspend fun loadInsights(month: YearMonth) {
        _uiState.update { it.copy(isLoading = true) }
        
        try {
            // Load current month data
            val expenses = transactionRepository.getTotalExpensesForMonth(month)
            val income = transactionRepository.getTotalIncomeForMonth(month)
            val categorySpending = transactionRepository.getCategoryWiseSpendingForMonth(month)
            val topMerchants = transactionRepository.getTopMerchantsForMonth(month, 5)
            val dailySpending = transactionRepository.getDailySpendingForMonth(month)
            
            // Load previous month for comparison
            val previousMonth = month.minusMonths(1)
            val previousExpenses = transactionRepository.getTotalExpensesForMonth(previousMonth)
            
            // Generate insights
            val insights = generateInsights(
                currentExpenses = expenses,
                previousExpenses = previousExpenses,
                categorySpending = categorySpending,
                topMerchants = topMerchants
            )
            
            _uiState.update {
                it.copy(
                    isLoading = false,
                    currentMonth = month,
                    totalExpenses = expenses,
                    totalIncome = income,
                    categorySpending = categorySpending,
                    topMerchants = topMerchants,
                    dailySpending = dailySpending,
                    insights = insights,
                    previousMonthExpenses = previousExpenses,
                    error = null
                )
            }
        } catch (e: Exception) {
            _uiState.update { it.copy(isLoading = false, error = e.message) }
        }
    }
    
    private fun generateInsights(
        currentExpenses: Double,
        previousExpenses: Double,
        categorySpending: List<CategorySpending>,
        topMerchants: List<MerchantSpending>
    ): List<Insight> {
        val insights = mutableListOf<Insight>()
        
        // Month-over-month comparison
        if (previousExpenses > 0) {
            val percentChange = ((currentExpenses - previousExpenses) / previousExpenses * 100)
            
            if (percentChange > 10) {
                insights.add(
                    Insight(
                        id = "spending_increase",
                        type = InsightType.SPENDING_INCREASE,
                        title = "Spending Increased",
                        description = "Your spending is ${String.format("%.1f", percentChange)}% higher than last month",
                        percentage = percentChange.toFloat(),
                        trend = TrendDirection.UP,
                        priority = InsightPriority.HIGH
                    )
                )
            } else if (percentChange < -10) {
                insights.add(
                    Insight(
                        id = "spending_decrease",
                        type = InsightType.SPENDING_DECREASE,
                        title = "Great Job!",
                        description = "Your spending is ${String.format("%.1f", -percentChange)}% lower than last month",
                        percentage = percentChange.toFloat(),
                        trend = TrendDirection.DOWN,
                        priority = InsightPriority.NORMAL
                    )
                )
            }
        }
        
        // Top category insight
        categorySpending.firstOrNull()?.let { topCategory ->
            insights.add(
                Insight(
                    id = "top_category_${topCategory.category.id}",
                    type = InsightType.TOP_CATEGORY,
                    title = "Top Spending Category",
                    description = "${topCategory.category.name} accounts for ${topCategory.percentage.toInt()}% of your spending",
                    value = topCategory.totalAmount,
                    percentage = topCategory.percentage,
                    categoryId = topCategory.category.id,
                    priority = InsightPriority.NORMAL
                )
            )
        }
        
        // Top merchant insight
        topMerchants.firstOrNull()?.let { topMerchant ->
            insights.add(
                Insight(
                    id = "top_merchant_${topMerchant.merchantName}",
                    type = InsightType.TOP_MERCHANT,
                    title = "Frequent Merchant",
                    description = "You've spent the most at ${topMerchant.merchantName} (${topMerchant.transactionCount} transactions)",
                    value = topMerchant.totalAmount,
                    merchantName = topMerchant.merchantName,
                    priority = InsightPriority.NORMAL
                )
            )
        }
        
        return insights
    }
    
    fun navigateToMonth(month: YearMonth) {
        currentMonth.value = month
    }
    
    fun goToPreviousMonth() {
        currentMonth.value = currentMonth.value.minusMonths(1)
    }
    
    fun goToNextMonth() {
        val next = currentMonth.value.plusMonths(1)
        if (!next.isAfter(YearMonth.now())) {
            currentMonth.value = next
        }
    }
}
