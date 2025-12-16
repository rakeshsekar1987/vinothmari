package com.expensewise.domain.model

import java.time.LocalDateTime

data class Transaction(
    val id: Long = 0,
    val amount: Double,
    val description: String,
    val category: Category,
    val type: TransactionType,
    val paymentMethod: PaymentMethod,
    val merchant: String? = null,
    val dateTime: LocalDateTime = LocalDateTime.now(),
    val notes: String? = null,
    val isAutoDetected: Boolean = false,
    val sourceType: SourceType = SourceType.MANUAL,
    val tags: List<String> = emptyList()
)

enum class TransactionType {
    EXPENSE,
    INCOME
}

enum class PaymentMethod {
    CASH,
    UPI,
    DEBIT_CARD,
    CREDIT_CARD,
    NET_BANKING,
    WALLET,
    OTHER
}

enum class SourceType {
    MANUAL,
    SMS,
    OCR_IMAGE,
    OCR_PDF
}
