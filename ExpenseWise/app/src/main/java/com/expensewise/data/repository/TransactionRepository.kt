package com.expensewise.data.repository

import com.expensewise.data.local.database.dao.TransactionDao
import com.expensewise.data.local.database.entity.TransactionEntity
import com.expensewise.domain.model.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.Instant
import java.time.LocalDateTime
import java.time.YearMonth
import java.time.ZoneId
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TransactionRepository @Inject constructor(
    private val transactionDao: TransactionDao
) {
    
    fun getAllTransactions(): Flow<List<Transaction>> {
        return transactionDao.getAllTransactions().map { entities ->
            entities.map { it.toDomain() }
        }
    }
    
    fun getRecentTransactions(limit: Int = 10): Flow<List<Transaction>> {
        return transactionDao.getRecentTransactions(limit).map { entities ->
            entities.map { it.toDomain() }
        }
    }
    
    fun getTransactionsForMonth(yearMonth: YearMonth): Flow<List<Transaction>> {
        val startOfMonth = yearMonth.atDay(1).atStartOfDay()
        val endOfMonth = yearMonth.atEndOfMonth().atTime(23, 59, 59)
        
        return transactionDao.getTransactionsByDateRange(
            startOfMonth.toEpochMillis(),
            endOfMonth.toEpochMillis()
        ).map { entities ->
            entities.map { it.toDomain() }
        }
    }
    
    fun getExpensesForMonth(yearMonth: YearMonth): Flow<List<Transaction>> {
        val startOfMonth = yearMonth.atDay(1).atStartOfDay()
        val endOfMonth = yearMonth.atEndOfMonth().atTime(23, 59, 59)
        
        return transactionDao.getTransactionsByDateRangeAndType(
            startOfMonth.toEpochMillis(),
            endOfMonth.toEpochMillis(),
            TransactionType.EXPENSE
        ).map { entities ->
            entities.map { it.toDomain() }
        }
    }
    
    fun getTransactionsByCategory(categoryId: Long): Flow<List<Transaction>> {
        return transactionDao.getTransactionsByCategory(categoryId).map { entities ->
            entities.map { it.toDomain() }
        }
    }
    
    fun searchTransactions(query: String): Flow<List<Transaction>> {
        return transactionDao.searchTransactions(query).map { entities ->
            entities.map { it.toDomain() }
        }
    }
    
    suspend fun addTransaction(transaction: Transaction): Long {
        return transactionDao.insert(transaction.toEntity())
    }
    
    suspend fun addTransactions(transactions: List<Transaction>) {
        transactionDao.insertAll(transactions.map { it.toEntity() })
    }
    
    suspend fun updateTransaction(transaction: Transaction) {
        transactionDao.update(transaction.toEntity())
    }
    
    suspend fun deleteTransaction(id: Long) {
        transactionDao.deleteById(id)
    }
    
    suspend fun getTransaction(id: Long): Transaction? {
        return transactionDao.getById(id)?.toDomain()
    }
    
    suspend fun getTotalExpensesForMonth(yearMonth: YearMonth): Double {
        val startOfMonth = yearMonth.atDay(1).atStartOfDay()
        val endOfMonth = yearMonth.atEndOfMonth().atTime(23, 59, 59)
        
        return transactionDao.getTotalByTypeAndDateRange(
            TransactionType.EXPENSE,
            startOfMonth.toEpochMillis(),
            endOfMonth.toEpochMillis()
        ) ?: 0.0
    }
    
    suspend fun getTotalIncomeForMonth(yearMonth: YearMonth): Double {
        val startOfMonth = yearMonth.atDay(1).atStartOfDay()
        val endOfMonth = yearMonth.atEndOfMonth().atTime(23, 59, 59)
        
        return transactionDao.getTotalByTypeAndDateRange(
            TransactionType.INCOME,
            startOfMonth.toEpochMillis(),
            endOfMonth.toEpochMillis()
        ) ?: 0.0
    }
    
    suspend fun getCategoryWiseSpendingForMonth(yearMonth: YearMonth): List<CategorySpending> {
        val startOfMonth = yearMonth.atDay(1).atStartOfDay()
        val endOfMonth = yearMonth.atEndOfMonth().atTime(23, 59, 59)
        
        val results = transactionDao.getCategoryWiseSpending(
            startOfMonth.toEpochMillis(),
            endOfMonth.toEpochMillis()
        )
        
        val totalSpending = results.sumOf { it.total }
        
        return results.map { result ->
            CategorySpending(
                category = Category.getById(result.categoryId),
                totalAmount = result.total,
                transactionCount = 0, // Would need another query for this
                percentage = if (totalSpending > 0) (result.total / totalSpending * 100).toFloat() else 0f
            )
        }
    }
    
    suspend fun getTopMerchantsForMonth(yearMonth: YearMonth, limit: Int = 5): List<MerchantSpending> {
        val startOfMonth = yearMonth.atDay(1).atStartOfDay()
        val endOfMonth = yearMonth.atEndOfMonth().atTime(23, 59, 59)
        
        return transactionDao.getTopMerchants(
            startOfMonth.toEpochMillis(),
            endOfMonth.toEpochMillis(),
            limit
        ).map { result ->
            MerchantSpending(
                merchantName = result.merchant,
                totalAmount = result.total,
                transactionCount = result.count,
                category = null
            )
        }
    }
    
    suspend fun getDailySpendingForMonth(yearMonth: YearMonth): List<SpendingTrend> {
        val startOfMonth = yearMonth.atDay(1).atStartOfDay()
        val endOfMonth = yearMonth.atEndOfMonth().atTime(23, 59, 59)
        
        return transactionDao.getDailySpending(
            startOfMonth.toEpochMillis(),
            endOfMonth.toEpochMillis()
        ).map { result ->
            SpendingTrend(
                period = result.date,
                amount = result.total,
                transactionCount = result.count
            )
        }
    }
    
    // Mappers
    private fun TransactionEntity.toDomain(): Transaction {
        return Transaction(
            id = id,
            amount = amount,
            description = description,
            category = Category.getById(categoryId),
            type = type,
            paymentMethod = paymentMethod,
            merchant = merchant,
            dateTime = LocalDateTime.ofInstant(
                Instant.ofEpochMilli(dateTime),
                ZoneId.systemDefault()
            ),
            notes = notes,
            isAutoDetected = isAutoDetected,
            sourceType = sourceType,
            tags = tags?.split(",")?.filter { it.isNotBlank() } ?: emptyList()
        )
    }
    
    private fun Transaction.toEntity(): TransactionEntity {
        return TransactionEntity(
            id = id,
            amount = amount,
            description = description,
            categoryId = category.id,
            type = type,
            paymentMethod = paymentMethod,
            merchant = merchant,
            dateTime = dateTime.toEpochMillis(),
            notes = notes,
            isAutoDetected = isAutoDetected,
            sourceType = sourceType,
            tags = tags.joinToString(",")
        )
    }
    
    private fun LocalDateTime.toEpochMillis(): Long {
        return this.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
    }
}
