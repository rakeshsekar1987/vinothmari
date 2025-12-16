package com.expensewise.data.local.database

import androidx.room.TypeConverter
import com.expensewise.domain.model.CategoryType
import com.expensewise.domain.model.PaymentMethod
import com.expensewise.domain.model.SourceType
import com.expensewise.domain.model.TransactionType

class Converters {
    
    @TypeConverter
    fun fromTransactionType(type: TransactionType): String = type.name
    
    @TypeConverter
    fun toTransactionType(value: String): TransactionType = TransactionType.valueOf(value)
    
    @TypeConverter
    fun fromPaymentMethod(method: PaymentMethod): String = method.name
    
    @TypeConverter
    fun toPaymentMethod(value: String): PaymentMethod = PaymentMethod.valueOf(value)
    
    @TypeConverter
    fun fromSourceType(source: SourceType): String = source.name
    
    @TypeConverter
    fun toSourceType(value: String): SourceType = SourceType.valueOf(value)
    
    @TypeConverter
    fun fromCategoryType(type: CategoryType): String = type.name
    
    @TypeConverter
    fun toCategoryType(value: String): CategoryType = CategoryType.valueOf(value)
}
