package com.expensewise.ui.screens.transactions

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.expensewise.data.repository.TransactionRepository
import com.expensewise.domain.model.*
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.time.LocalDateTime
import java.time.YearMonth
import javax.inject.Inject

data class TransactionListUiState(
    val isLoading: Boolean = true,
    val transactions: List<Transaction> = emptyList(),
    val groupedTransactions: Map<String, List<Transaction>> = emptyMap(),
    val selectedMonth: YearMonth = YearMonth.now(),
    val searchQuery: String = "",
    val selectedCategory: Category? = null,
    val error: String? = null
)

data class AddTransactionUiState(
    val isLoading: Boolean = false,
    val isEditMode: Boolean = false,
    val transaction: Transaction? = null,
    val amount: String = "",
    val description: String = "",
    val selectedCategory: Category = Category.DEFAULT_CATEGORIES.first(),
    val transactionType: TransactionType = TransactionType.EXPENSE,
    val paymentMethod: PaymentMethod = PaymentMethod.UPI,
    val selectedDate: LocalDateTime = LocalDateTime.now(),
    val notes: String = "",
    val isSaved: Boolean = false,
    val error: String? = null
)

@HiltViewModel
class TransactionViewModel @Inject constructor(
    private val transactionRepository: TransactionRepository
) : ViewModel() {
    
    private val _listUiState = MutableStateFlow(TransactionListUiState())
    val listUiState: StateFlow<TransactionListUiState> = _listUiState.asStateFlow()
    
    private val _addUiState = MutableStateFlow(AddTransactionUiState())
    val addUiState: StateFlow<AddTransactionUiState> = _addUiState.asStateFlow()
    
    private val selectedMonth = MutableStateFlow(YearMonth.now())
    private val searchQuery = MutableStateFlow("")
    
    init {
        loadTransactions()
    }
    
    private fun loadTransactions() {
        viewModelScope.launch {
            combine(selectedMonth, searchQuery) { month, query -> Pair(month, query) }
                .collect { (month, query) ->
                    _listUiState.update { it.copy(isLoading = true) }
                    
                    try {
                        val flow = if (query.isNotBlank()) {
                            transactionRepository.searchTransactions(query)
                        } else {
                            transactionRepository.getTransactionsForMonth(month)
                        }
                        
                        flow.collect { transactions ->
                            val grouped = transactions.groupBy { transaction ->
                                transaction.dateTime.toLocalDate().toString()
                            }
                            
                            _listUiState.update {
                                it.copy(
                                    isLoading = false,
                                    transactions = transactions,
                                    groupedTransactions = grouped,
                                    selectedMonth = month,
                                    searchQuery = query,
                                    error = null
                                )
                            }
                        }
                    } catch (e: Exception) {
                        _listUiState.update {
                            it.copy(isLoading = false, error = e.message)
                        }
                    }
                }
        }
    }
    
    fun setSelectedMonth(month: YearMonth) {
        selectedMonth.value = month
    }
    
    fun setSearchQuery(query: String) {
        searchQuery.value = query
    }
    
    fun setSelectedCategory(category: Category?) {
        _listUiState.update { it.copy(selectedCategory = category) }
    }
    
    // Add Transaction Functions
    fun loadTransaction(transactionId: Long) {
        viewModelScope.launch {
            _addUiState.update { it.copy(isLoading = true) }
            
            try {
                val transaction = transactionRepository.getTransaction(transactionId)
                if (transaction != null) {
                    _addUiState.update {
                        it.copy(
                            isLoading = false,
                            isEditMode = true,
                            transaction = transaction,
                            amount = transaction.amount.toString(),
                            description = transaction.description,
                            selectedCategory = transaction.category,
                            transactionType = transaction.type,
                            paymentMethod = transaction.paymentMethod,
                            selectedDate = transaction.dateTime,
                            notes = transaction.notes ?: "",
                            error = null
                        )
                    }
                } else {
                    _addUiState.update { it.copy(isLoading = false, error = "Transaction not found") }
                }
            } catch (e: Exception) {
                _addUiState.update { it.copy(isLoading = false, error = e.message) }
            }
        }
    }
    
    fun updateAmount(amount: String) {
        _addUiState.update { it.copy(amount = amount) }
    }
    
    fun updateDescription(description: String) {
        _addUiState.update { it.copy(description = description) }
    }
    
    fun updateCategory(category: Category) {
        _addUiState.update { it.copy(selectedCategory = category) }
    }
    
    fun updateTransactionType(type: TransactionType) {
        _addUiState.update { it.copy(transactionType = type) }
    }
    
    fun updatePaymentMethod(method: PaymentMethod) {
        _addUiState.update { it.copy(paymentMethod = method) }
    }
    
    fun updateDate(dateTime: LocalDateTime) {
        _addUiState.update { it.copy(selectedDate = dateTime) }
    }
    
    fun updateNotes(notes: String) {
        _addUiState.update { it.copy(notes = notes) }
    }
    
    fun saveTransaction() {
        viewModelScope.launch {
            val state = _addUiState.value
            
            val amount = state.amount.toDoubleOrNull()
            if (amount == null || amount <= 0) {
                _addUiState.update { it.copy(error = "Please enter a valid amount") }
                return@launch
            }
            
            if (state.description.isBlank()) {
                _addUiState.update { it.copy(error = "Please enter a description") }
                return@launch
            }
            
            _addUiState.update { it.copy(isLoading = true) }
            
            try {
                val transaction = Transaction(
                    id = state.transaction?.id ?: 0,
                    amount = amount,
                    description = state.description.trim(),
                    category = state.selectedCategory,
                    type = state.transactionType,
                    paymentMethod = state.paymentMethod,
                    dateTime = state.selectedDate,
                    notes = state.notes.takeIf { it.isNotBlank() },
                    isAutoDetected = false,
                    sourceType = SourceType.MANUAL
                )
                
                if (state.isEditMode) {
                    transactionRepository.updateTransaction(transaction)
                } else {
                    transactionRepository.addTransaction(transaction)
                }
                
                _addUiState.update { it.copy(isLoading = false, isSaved = true) }
            } catch (e: Exception) {
                _addUiState.update { it.copy(isLoading = false, error = e.message) }
            }
        }
    }
    
    fun deleteTransaction(transactionId: Long) {
        viewModelScope.launch {
            try {
                transactionRepository.deleteTransaction(transactionId)
            } catch (e: Exception) {
                _listUiState.update { it.copy(error = e.message) }
            }
        }
    }
    
    fun resetAddState() {
        _addUiState.value = AddTransactionUiState()
    }
    
    fun clearError() {
        _addUiState.update { it.copy(error = null) }
        _listUiState.update { it.copy(error = null) }
    }
}
