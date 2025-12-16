package com.expensewise.data.repository

import com.expensewise.data.local.database.dao.BudgetDao
import com.expensewise.data.local.database.entity.BudgetEntity
import com.expensewise.domain.model.Budget
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.YearMonth
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class BudgetRepository @Inject constructor(
    private val budgetDao: BudgetDao
) {
    
    fun getBudgetsForMonth(yearMonth: YearMonth): Flow<List<Budget>> {
        return budgetDao.getBudgetsByMonth(yearMonth.year, yearMonth.monthValue).map { entities ->
            entities.map { it.toDomain() }
        }
    }
    
    fun getAllActiveBudgets(): Flow<List<Budget>> {
        return budgetDao.getAllActiveBudgets().map { entities ->
            entities.map { it.toDomain() }
        }
    }
    
    suspend fun getOverallBudgetForMonth(yearMonth: YearMonth): Budget? {
        return budgetDao.getOverallBudgetForMonth(
            yearMonth.year,
            yearMonth.monthValue
        )?.toDomain()
    }
    
    suspend fun getCategoryBudgetForMonth(yearMonth: YearMonth, categoryId: Long): Budget? {
        return budgetDao.getCategoryBudgetForMonth(
            yearMonth.year,
            yearMonth.monthValue,
            categoryId
        )?.toDomain()
    }
    
    suspend fun addBudget(budget: Budget): Long {
        return budgetDao.insert(budget.toEntity())
    }
    
    suspend fun updateBudget(budget: Budget) {
        budgetDao.update(budget.toEntity())
    }
    
    suspend fun deleteBudget(budget: Budget) {
        budgetDao.delete(budget.toEntity())
    }
    
    suspend fun deactivateBudgetsForMonth(yearMonth: YearMonth) {
        budgetDao.deactivateBudgetsForMonth(yearMonth.year, yearMonth.monthValue)
    }
    
    // Mappers
    private fun BudgetEntity.toDomain(): Budget {
        return Budget(
            id = id,
            categoryId = categoryId,
            amount = amount,
            month = YearMonth.of(year, month),
            isActive = isActive
        )
    }
    
    private fun Budget.toEntity(): BudgetEntity {
        return BudgetEntity(
            id = id,
            categoryId = categoryId,
            amount = amount,
            year = month.year,
            month = month.monthValue,
            isActive = isActive
        )
    }
}
