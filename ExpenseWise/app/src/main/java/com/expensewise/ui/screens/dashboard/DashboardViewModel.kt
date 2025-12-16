package com.expensewise.ui.screens.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.expensewise.data.repository.BudgetRepository
import com.expensewise.data.repository.TransactionRepository
import com.expensewise.domain.model.*
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.time.YearMonth
import javax.inject.Inject

data class DashboardUiState(
    val isLoading: Boolean = true,
    val currentMonth: YearMonth = YearMonth.now(),
    val totalExpenses: Double = 0.0,
    val totalIncome: Double = 0.0,
    val budget: Budget? = null,
    val recentTransactions: List<Transaction> = emptyList(),
    val categorySpending: List<CategorySpending> = emptyList(),
    val topMerchants: List<MerchantSpending> = emptyList(),
    val error: String? = null
)

@HiltViewModel
class DashboardViewModel @Inject constructor(
    private val transactionRepository: TransactionRepository,
    private val budgetRepository: BudgetRepository
) : ViewModel() {
    
    private val _uiState = MutableStateFlow(DashboardUiState())
    val uiState: StateFlow<DashboardUiState> = _uiState.asStateFlow()
    
    private val currentMonth = MutableStateFlow(YearMonth.now())
    
    init {
        loadDashboardData()
    }
    
    private fun loadDashboardData() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            
            try {
                // Load recent transactions
                transactionRepository.getRecentTransactions(5)
                    .collect { transactions ->
                        _uiState.update { it.copy(recentTransactions = transactions) }
                    }
            } catch (e: Exception) {
                _uiState.update { it.copy(error = e.message) }
            }
        }
        
        viewModelScope.launch {
            currentMonth.collect { month ->
                loadMonthData(month)
            }
        }
    }
    
    private suspend fun loadMonthData(month: YearMonth) {
        try {
            // Load totals
            val expenses = transactionRepository.getTotalExpensesForMonth(month)
            val income = transactionRepository.getTotalIncomeForMonth(month)
            
            // Load budget
            val budget = budgetRepository.getOverallBudgetForMonth(month)?.copy(spent = expenses)
            
            // Load category spending
            val categorySpending = transactionRepository.getCategoryWiseSpendingForMonth(month)
            
            // Load top merchants
            val topMerchants = transactionRepository.getTopMerchantsForMonth(month)
            
            _uiState.update {
                it.copy(
                    isLoading = false,
                    currentMonth = month,
                    totalExpenses = expenses,
                    totalIncome = income,
                    budget = budget,
                    categorySpending = categorySpending,
                    topMerchants = topMerchants,
                    error = null
                )
            }
        } catch (e: Exception) {
            _uiState.update { it.copy(isLoading = false, error = e.message) }
        }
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
    
    fun refresh() {
        viewModelScope.launch {
            loadMonthData(currentMonth.value)
        }
    }
}
