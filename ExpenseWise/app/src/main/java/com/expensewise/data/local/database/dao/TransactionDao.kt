package com.expensewise.data.local.database.dao

import androidx.room.*
import com.expensewise.data.local.database.entity.TransactionEntity
import com.expensewise.domain.model.TransactionType
import kotlinx.coroutines.flow.Flow

@Dao
interface TransactionDao {
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(transaction: TransactionEntity): Long
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(transactions: List<TransactionEntity>)
    
    @Update
    suspend fun update(transaction: TransactionEntity)
    
    @Delete
    suspend fun delete(transaction: TransactionEntity)
    
    @Query("DELETE FROM transactions WHERE id = :id")
    suspend fun deleteById(id: Long)
    
    @Query("SELECT * FROM transactions WHERE id = :id")
    suspend fun getById(id: Long): TransactionEntity?
    
    @Query("SELECT * FROM transactions ORDER BY dateTime DESC")
    fun getAllTransactions(): Flow<List<TransactionEntity>>
    
    @Query("SELECT * FROM transactions ORDER BY dateTime DESC LIMIT :limit")
    fun getRecentTransactions(limit: Int): Flow<List<TransactionEntity>>
    
    @Query("""
        SELECT * FROM transactions 
        WHERE dateTime >= :startDate AND dateTime <= :endDate 
        ORDER BY dateTime DESC
    """)
    fun getTransactionsByDateRange(startDate: Long, endDate: Long): Flow<List<TransactionEntity>>
    
    @Query("""
        SELECT * FROM transactions 
        WHERE dateTime >= :startDate AND dateTime <= :endDate 
        AND type = :type
        ORDER BY dateTime DESC
    """)
    fun getTransactionsByDateRangeAndType(
        startDate: Long, 
        endDate: Long, 
        type: TransactionType
    ): Flow<List<TransactionEntity>>
    
    @Query("SELECT * FROM transactions WHERE categoryId = :categoryId ORDER BY dateTime DESC")
    fun getTransactionsByCategory(categoryId: Long): Flow<List<TransactionEntity>>
    
    @Query("""
        SELECT SUM(amount) FROM transactions 
        WHERE type = :type 
        AND dateTime >= :startDate AND dateTime <= :endDate
    """)
    suspend fun getTotalByTypeAndDateRange(
        type: TransactionType, 
        startDate: Long, 
        endDate: Long
    ): Double?
    
    @Query("""
        SELECT categoryId, SUM(amount) as total 
        FROM transactions 
        WHERE type = 'EXPENSE' 
        AND dateTime >= :startDate AND dateTime <= :endDate 
        GROUP BY categoryId 
        ORDER BY total DESC
    """)
    suspend fun getCategoryWiseSpending(startDate: Long, endDate: Long): List<CategorySpendingResult>
    
    @Query("""
        SELECT merchant, SUM(amount) as total, COUNT(*) as count
        FROM transactions 
        WHERE type = 'EXPENSE' 
        AND merchant IS NOT NULL 
        AND dateTime >= :startDate AND dateTime <= :endDate 
        GROUP BY merchant 
        ORDER BY total DESC 
        LIMIT :limit
    """)
    suspend fun getTopMerchants(startDate: Long, endDate: Long, limit: Int): List<MerchantSpendingResult>
    
    @Query("""
        SELECT strftime('%Y-%m-%d', dateTime/1000, 'unixepoch') as date, 
               SUM(amount) as total, 
               COUNT(*) as count
        FROM transactions 
        WHERE type = 'EXPENSE' 
        AND dateTime >= :startDate AND dateTime <= :endDate 
        GROUP BY date 
        ORDER BY date
    """)
    suspend fun getDailySpending(startDate: Long, endDate: Long): List<DailySpendingResult>
    
    @Query("SELECT COUNT(*) FROM transactions")
    suspend fun getTransactionCount(): Int
    
    @Query("""
        SELECT * FROM transactions 
        WHERE description LIKE '%' || :query || '%' 
        OR merchant LIKE '%' || :query || '%'
        ORDER BY dateTime DESC
    """)
    fun searchTransactions(query: String): Flow<List<TransactionEntity>>
}

data class CategorySpendingResult(
    val categoryId: Long,
    val total: Double
)

data class MerchantSpendingResult(
    val merchant: String,
    val total: Double,
    val count: Int
)

data class DailySpendingResult(
    val date: String,
    val total: Double,
    val count: Int
)
