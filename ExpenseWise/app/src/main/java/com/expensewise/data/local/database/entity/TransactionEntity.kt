package com.expensewise.data.local.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.expensewise.domain.model.PaymentMethod
import com.expensewise.domain.model.SourceType
import com.expensewise.domain.model.TransactionType

@Entity(tableName = "transactions")
data class TransactionEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val amount: Double,
    val description: String,
    val categoryId: Long,
    val type: TransactionType,
    val paymentMethod: PaymentMethod,
    val merchant: String?,
    val dateTime: Long, // Unix timestamp
    val notes: String?,
    val isAutoDetected: Boolean,
    val sourceType: SourceType,
    val tags: String?, // Comma-separated tags
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)
