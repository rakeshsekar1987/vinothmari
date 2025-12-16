package com.expensewise.data.local.database.dao

import androidx.room.*
import com.expensewise.data.local.database.entity.BudgetEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface BudgetDao {
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(budget: BudgetEntity): Long
    
    @Update
    suspend fun update(budget: BudgetEntity)
    
    @Delete
    suspend fun delete(budget: BudgetEntity)
    
    @Query("SELECT * FROM budgets WHERE id = :id")
    suspend fun getById(id: Long): BudgetEntity?
    
    @Query("SELECT * FROM budgets WHERE year = :year AND month = :month AND isActive = 1")
    fun getBudgetsByMonth(year: Int, month: Int): Flow<List<BudgetEntity>>
    
    @Query("""
        SELECT * FROM budgets 
        WHERE year = :year AND month = :month AND categoryId IS NULL AND isActive = 1
        LIMIT 1
    """)
    suspend fun getOverallBudgetForMonth(year: Int, month: Int): BudgetEntity?
    
    @Query("""
        SELECT * FROM budgets 
        WHERE year = :year AND month = :month AND categoryId = :categoryId AND isActive = 1
        LIMIT 1
    """)
    suspend fun getCategoryBudgetForMonth(year: Int, month: Int, categoryId: Long): BudgetEntity?
    
    @Query("SELECT * FROM budgets WHERE isActive = 1 ORDER BY year DESC, month DESC")
    fun getAllActiveBudgets(): Flow<List<BudgetEntity>>
    
    @Query("""
        UPDATE budgets 
        SET isActive = 0, updatedAt = :timestamp 
        WHERE year = :year AND month = :month
    """)
    suspend fun deactivateBudgetsForMonth(year: Int, month: Int, timestamp: Long = System.currentTimeMillis())
}
